package com.Nxer.TwistSpaceTechnology.client.render;

import static com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology.LOG;
import static com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology.RESOURCE_ROOT_ID;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.BARRIER_RADIUS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.MAX_RINGS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.RING_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.SIDE_COUNT;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.barrierMatrix;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.barrierVertices;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.tubeAxis;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.tubeBase;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.tubeLength;
import static tectech.thing.casing.TTCasingsContainer.sBlockCasingsTT;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.MinecraftForgeClient;

import org.apache.commons.lang3.tuple.Pair;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

import com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry;
import com.Nxer.TwistSpaceTechnology.common.tile.TileMiracleTopRender;
import com.gtnewhorizon.gtnhlib.client.renderer.DirectTessellator;
import com.gtnewhorizon.gtnhlib.client.renderer.TessellatorManager;
import com.gtnewhorizon.gtnhlib.client.renderer.shader.ShaderProgram;
import com.gtnewhorizon.gtnhlib.client.renderer.vao.IVertexArrayObject;
import com.gtnewhorizon.gtnhlib.client.renderer.vao.VertexBufferType;
import com.gtnewhorizon.gtnhlib.client.renderer.vertex.VertexFormat;
import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.GTMod;
import gregtech.common.render.RenderInit;
import gregtech.common.render.shader.RenderState;
import gregtech.common.render.shader.ShaderHandle;
import gregtech.common.render.shader.ShaderRecipe;
import gregtech.common.render.shader.Uniform;
import gregtech.common.render.shader.VertexAttribute;
import gtPlusPlus.core.block.ModBlocks;
import tectech.thing.block.BlockQuantumGlass;
import tectech.util.FaceCulledRenderBlocks;
import tectech.util.FaceVisibility;

/**
 * Client-side TESR for {@link TileMiracleTopRender}: draws every virtualised outer ring of the TST_MiracleTop_Exp
 * as a spinning ghost of the real blocks, and the force field that replaces the quantum glass around the centre
 * column of the shaft.
 * <p>
 * The mesh of a ring is baked per facing straight in world space, resting exactly where StructureLib places the real
 * blocks, so the spin of {@link MiracleTopRingGeometry#spinMatrix} is a plain rotation about the machine axis. Casing
 * and coil are kept apart from the glass: the solids are drawn opaque in the first render pass and everything blended
 * waits for the second one, behind the translucent terrain. In that second pass the ring glass is split in two around
 * the force field by the shader, which tells by {@link MiracleTopRingGeometry#sightEntersTube} whether a fragment lies
 * behind the tube: that part goes first, then the tube, then the glass in front of it.
 */
@SideOnly(Side.CLIENT)
public class MiracleTopExpRenderer extends TileEntitySpecialRenderer {

    private static final ShaderRecipe FADE_BYPASS = ShaderRecipe.of(RESOURCE_ROOT_ID, "fadebypass")
        .required("u_Tint", "u_UVScale", "u_AlphaCutoff", "u_TubeBase", "u_TubeAxis", "u_TubeSpan", "u_GlassSide")
        // Only the core profile has the view folded into its one model matrix. There the shader is handed the model
        // matrix once more, since it needs to know where in the world a fragment ended up.
        .coreOnly("u_WorldMatrix")
        .sampler("u_Texture", 0)
        .modelUniform("u_ModelMatrix")
        .attribute("a_Position", VertexAttribute.POSITION)
        .attribute("a_UV", VertexAttribute.UV);
    private static final Uniform TINT = FADE_BYPASS.uniform("u_Tint");
    private static final Uniform UV_SCALE = FADE_BYPASS.uniform("u_UVScale");
    private static final Uniform ALPHA_CUTOFF = FADE_BYPASS.uniform("u_AlphaCutoff");
    private static final Uniform TUBE_BASE = FADE_BYPASS.uniform("u_TubeBase");
    private static final Uniform TUBE_AXIS = FADE_BYPASS.uniform("u_TubeAxis");
    private static final Uniform TUBE_SPAN = FADE_BYPASS.uniform("u_TubeSpan");
    private static final Uniform GLASS_SIDE = FADE_BYPASS.uniform("u_GlassSide");
    private static final Uniform WORLD_MATRIX = FADE_BYPASS.uniform("u_WorldMatrix");

    /** What a draw keeps of the ring glass: all of it, the part behind the force field tube, or the part in front. */
    private static final float GLASS_ALL = 0F, GLASS_BEHIND_TUBE = 1F, GLASS_IN_FRONT_OF_TUBE = 2F;
    /** Scratch for handing a matrix to the shader; filled anew on every use. */
    private static final FloatBuffer MATRIX_BUFFER = BufferUtils.createFloatBuffer(16);
    /**
     * Texels below this share of alpha are thrown away rather than blended. For the rings it is the cut-out of a block
     * texture; for the force field only what is fully transparent, so the soft edge of its lines survives.
     */
    private static final float RING_ALPHA_CUTOFF = 0.1F;
    private static final float BARRIER_ALPHA_CUTOFF = 0.004F;

    /** Ring blocks that fully hide whatever is behind them; every other non-air block goes into the blended pass. */
    private static final Set<Character> SOLID_BLOCKS = new HashSet<>(Arrays.asList('A', 'D'));

    /**
     * Texture of the force field: a hex lattice drawn with alpha. It stands alone instead of being stitched into the
     * block atlas, so it is free to repeat along the tube.
     */
    private static final ResourceLocation BARRIER_TEXTURE = new ResourceLocation(
        RESOURCE_ROOT_ID,
        "textures/fx/miracle_top_force_field.png");

    /**
     * A texture of a single plain white texel. With it bound the shader has nothing of its own to add to
     * {@code u_Tint}, which is how the film between the lines of the lattice is drawn untextured, the way the shell
     * of the Star That Never Was is.
     */
    private static ResourceLocation membraneTexture;
    /**
     * Colour of that film. A clear blue rather than a pale one: against a bright sky a pale tint all but vanishes,
     * which is why the shell of the Star That Never Was is a deeper blue.
     */
    private static final float MEMBRANE_RED = 0.45F, MEMBRANE_GREEN = 0.75F, MEMBRANE_BLUE = 1F;

    private static ShaderHandle fadeBypassShader;
    /** One mesh per facing, baked on first use because the rest pose is world-aligned and depends on it. */
    private static final RingMesh[] MESHES = new RingMesh[ExtendedFacing.STATES_COUNT];
    /** One tube per ring count, baked on first use: the length of the machine is the only thing that varies. */
    private static final IVertexArrayObject[] BARRIERS = new IVertexArrayObject[MAX_RINGS + 1];
    /** Textures of the ring that Angelica has to be reminded of every frame, see {@link AngelicaAccess}. */
    private static final List<IIcon> SPRITES = new ArrayList<>();
    private static boolean initialized = false;
    private static boolean failedInit = false;
    /** The tube alone could not be baked. The rings carry on; a missing tube is no reason to hide them too. */
    private static boolean barrierFailed = false;
    /** GL name of the barrier texture mipmaps were built for, or -1 to build them on its next use. */
    private static int mipmappedBarrier = -1;
    private static boolean barrierMipmaps = false;

    public static void register() {
        ClientRegistry.bindTileEntitySpecialRenderer(TileMiracleTopRender.class, new MiracleTopExpRenderer());
        // Nothing is baked here on purpose: GregTech chooses its shader profile during its own init, which may run
        // after this mod's init. The atlas hook fires once that has happened, and rendering bakes lazily on top.
        RenderInit.onAtlasStitched(MiracleTopExpRenderer::reload);
    }

    /** Bakes the shader and drops the meshes so they are rebuilt on next use. Render thread only. */
    public static void reload() {
        initialized = false;
        failedInit = false;
        release();
        try {
            fadeBypassShader = FADE_BYPASS.bake();
        } catch (RuntimeException e) {
            LOG.error("MiracleTopExpRenderer: failed to bake the fadebypass shader; dynamic rings are disabled.", e);
            failedInit = true;
            return;
        }
        if (!fadeBypassShader.isValid()) {
            LOG.error("MiracleTopExpRenderer: fadebypass shader failed to bake; dynamic rings are disabled.");
            release();
            failedInit = true;
            return;
        }
        initialized = true;
    }

    private static void release() {
        for (int i = 0; i < MESHES.length; i++) {
            if (MESHES[i] != null) {
                MESHES[i].delete();
                MESHES[i] = null;
            }
        }
        for (int i = 0; i < BARRIERS.length; i++) {
            if (BARRIERS[i] != null) {
                BARRIERS[i].delete();
                BARRIERS[i] = null;
            }
        }
        barrierFailed = false;
        mipmappedBarrier = -1;
        barrierMipmaps = false;
        SPRITES.clear();
        if (fadeBypassShader != null) {
            fadeBypassShader.release();
            fadeBypassShader = null;
        }
    }

    private static RingMesh meshFor(ExtendedFacing facing) {
        RingMesh mesh = MESHES[facing.ordinal()];
        if (mesh == null) {
            try {
                mesh = bake(facing, fadeBypassShader.vertexFormat());
            } catch (Exception e) {
                LOG.error("MiracleTopExpRenderer: failed to bake a dynamic ring mesh.", e);
                failedInit = true;
                return null;
            }
            MESHES[facing.ordinal()] = mesh;
        }
        return mesh;
    }

    private static RingMesh bake(ExtendedFacing facing, VertexFormat format) {
        int[][][] sides = MiracleTopRingGeometry.visibleSides(RING_SHAPE, SOLID_BLOCKS);
        IVertexArrayObject solid = bakePass(facing, sides, format, true);
        IVertexArrayObject glass;
        try {
            glass = bakePass(facing, sides, format, false);
        } catch (RuntimeException | Error e) {
            if (solid != null) solid.delete();
            throw e;
        }
        rememberSprites();
        return new RingMesh(solid, glass);
    }

    /** Captures one render pass into an immutable mesh, or returns null when the pass would stay empty. */
    private static IVertexArrayObject bakePass(ExtendedFacing facing, int[][][] sides, VertexFormat format,
        boolean solidPass) {
        if (!hasFaces(sides, solidPass)) return null;

        final DirectTessellator tess = DirectTessellator.startCapturing(format);
        boolean stopped = false;
        try {
            FaceCulledRenderBlocks renderer = new FaceCulledRenderBlocks(Minecraft.getMinecraft().theWorld);
            renderer.enableAO = false;
            for (int a = 0; a < RING_SHAPE[0][0].length(); a++) {
                for (int b = 0; b < RING_SHAPE.length; b++) {
                    for (int c = 0; c < RING_SHAPE[0].length; c++) {
                        int sidesOfCell = sides[a][b][c];
                        char block = RING_SHAPE[b][c].charAt(a);
                        if (sidesOfCell == 0 || SOLID_BLOCKS.contains(block) != solidPass) continue;
                        renderer.setFaceVisibility(faceVisibility(facing, sidesOfCell));
                        int[] min = MiracleTopRingGeometry.cellMinCorner(facing, a, b, c);
                        tess.setTranslation(min[0], min[1], min[2]);
                        Pair<Block, Integer> info = blockOf(block);
                        renderer.renderBlockAsItem(info.getLeft(), info.getRight(), 1F);
                    }
                }
            }
            tess.setTranslation(0, 0, 0);
            IVertexArrayObject mesh = DirectTessellator.stopCapturingToVBO(VertexBufferType.IMMUTABLE);
            stopped = true;
            return mesh;
        } finally {
            // Never leave the tessellator stack in capture mode, whatever went wrong in there.
            if (!stopped && TessellatorManager.getDirectCaptureDepth() > 0) DirectTessellator.stopCapturing();
        }
    }

    private static boolean hasFaces(int[][][] sides, boolean solidPass) {
        for (int a = 0; a < RING_SHAPE[0][0].length(); a++) {
            for (int b = 0; b < RING_SHAPE.length; b++) {
                for (int c = 0; c < RING_SHAPE[0].length; c++) {
                    if (sides[a][b][c] != 0 && SOLID_BLOCKS.contains(RING_SHAPE[b][c].charAt(a)) == solidPass)
                        return true;
                }
            }
        }
        return false;
    }

    /** The force field tube of a machine with {@code ringCount} rings, baked on first use. */
    private static IVertexArrayObject barrierFor(int ringCount) {
        IVertexArrayObject barrier = BARRIERS[ringCount];
        if (barrier == null) {
            try {
                barrier = bakeBarrier(ringCount, fadeBypassShader.vertexFormat());
            } catch (RuntimeException | Error e) {
                LOG.error("MiracleTopExpRenderer: failed to bake the force field mesh; it is left out.", e);
                barrierFailed = true;
                return null;
            }
            BARRIERS[ringCount] = barrier;
        }
        return barrier;
    }

    private static IVertexArrayObject bakeBarrier(int ringCount, VertexFormat format) {
        float[] vertices = barrierVertices(ringCount);
        final DirectTessellator tess = DirectTessellator.startCapturing(format);
        boolean stopped = false;
        try {
            tess.startDrawing(GL11.GL_QUADS);
            for (int at = 0; at < vertices.length; at += 5) {
                tess.addVertexWithUV(
                    vertices[at],
                    vertices[at + 1],
                    vertices[at + 2],
                    vertices[at + 3],
                    vertices[at + 4]);
            }
            IVertexArrayObject mesh = DirectTessellator.stopCapturingToVBO(VertexBufferType.IMMUTABLE);
            stopped = true;
            return mesh;
        } finally {
            if (!stopped && TessellatorManager.getDirectCaptureDepth() > 0) DirectTessellator.stopCapturing();
        }
    }

    /** The same blocks the structure definition of TST_MiracleTop_Exp uses for the ring piece. */
    private static Pair<Block, Integer> blockOf(char block) {
        return switch (block) {
            case 'A' -> Pair.of((Block) sBlockCasingsTT, 4);
            case 'D' -> Pair.of((Block) ModBlocks.blockCasings4Misc, 4);
            default -> Pair.of((Block) BlockQuantumGlass.INSTANCE, 0);
        };
    }

    /** Structure-frame sides of {@link MiracleTopRingGeometry} turned into world faces of the baked mesh. */
    private static FaceVisibility faceVisibility(ExtendedFacing facing, int sides) {
        FaceVisibility visibility = new FaceVisibility();
        visibility.front = false;
        visibility.back = false;
        visibility.left = false;
        visibility.right = false;
        visibility.top = false;
        visibility.bottom = false;
        for (int side = 0; side < SIDE_COUNT; side++) {
            if ((sides & (1 << side)) == 0) continue;
            switch (MiracleTopRingGeometry.worldSide(facing, side)) {
                case 0 -> visibility.bottom = true;
                case 1 -> visibility.top = true;
                case 2 -> visibility.back = true;
                case 3 -> visibility.front = true;
                case 4 -> visibility.left = true;
                default -> visibility.right = true;
            }
        }
        return visibility;
    }

    /** Collects the base icon of every ring block once, so the render loop can keep their animations alive. */
    private static void rememberSprites() {
        SPRITES.clear();
        for (char block : new char[] { 'A', 'D', 'E' }) {
            Pair<Block, Integer> info = blockOf(block);
            for (int side = 0; side < SIDE_COUNT; side++) {
                IIcon icon = info.getLeft()
                    .getIcon(side, info.getRight());
                if (icon != null && !SPRITES.contains(icon)) SPRITES.add(icon);
            }
        }
    }

    /**
     * What the shader is told to make of the bound texture: tinted to {@code tint}, repeated {@code patternScale}
     * times less than the mesh says, and cut off below {@code alphaCutoff}. A white tint shows the texture as it is.
     */
    private static void setLook(float red, float green, float blue, float alpha, float patternScale,
        float alphaCutoff) {
        GL20.glUniform4f(fadeBypassShader.loc(TINT), red, green, blue, alpha);
        float texturePerUnit = 1F / patternScale;
        GL20.glUniform2f(fadeBypassShader.loc(UV_SCALE), texturePerUnit, texturePerUnit);
        GL20.glUniform1f(fadeBypassShader.loc(ALPHA_CUTOFF), alphaCutoff);
    }

    /** Hands the shader the matrix of what is drawn next; the core profile also gets the model matrix on its own. */
    private static void useModel(Matrix4fc model) {
        fadeBypassShader.uploadModel(model);
        if (fadeBypassShader.has(WORLD_MATRIX)) {
            MATRIX_BUFFER.clear();
            model.get(MATRIX_BUFFER);
            GL20.glUniformMatrix4(fadeBypassShader.loc(WORLD_MATRIX), false, MATRIX_BUFFER);
        }
    }

    /** Tells the shader where the force field tube stands this frame, for the ring glass to sort itself against it. */
    private static void tellTube(Matrix4fc tube, int ringCount) {
        Vector3f base = tubeBase(tube, new Vector3f());
        Vector3f axis = tubeAxis(tube, new Vector3f());
        GL20.glUniform3f(fadeBypassShader.loc(TUBE_BASE), base.x, base.y, base.z);
        GL20.glUniform3f(fadeBypassShader.loc(TUBE_AXIS), axis.x, axis.y, axis.z);
        GL20.glUniform2f(fadeBypassShader.loc(TUBE_SPAN), BARRIER_RADIUS, tubeLength(ringCount));
    }

    private static void setGlassSide(float side) {
        GL20.glUniform1f(fadeBypassShader.loc(GLASS_SIDE), side);
    }

    /**
     * The plain white texture of the film, made on first use. Once registered, the texture manager keeps it across
     * resource reloads: a reload has every registered texture load itself again, which for a dynamic one does nothing.
     */
    private static ResourceLocation membraneTexture() {
        if (membraneTexture == null) {
            DynamicTexture texture = new DynamicTexture(1, 1);
            texture.getTextureData()[0] = 0xFFFFFFFF;
            texture.updateDynamicTexture();
            membraneTexture = Minecraft.getMinecraft()
                .getTextureManager()
                .getDynamicTextureLocation("miracle_top_force_field_membrane", texture);
        }
        return membraneTexture;
    }

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
        if (failedInit) return;
        // By the time anything renders, GregTech has set up its shader profile: this covers a first use that precedes
        // the atlas hook.
        if (!initialized) reload();
        if (!initialized || !(te instanceof TileMiracleTopRender tile)) return;
        int ringCount = tile.getRingCount();
        if (ringCount <= 0) return;

        ExtendedFacing facing = tile.getExtendedFacing();
        RingMesh mesh = meshFor(facing);
        if (mesh == null) return;

        // The animation clock is tick plus partial tick, so the spin is equally fast at any frame rate and freezes
        // in a paused single player world.
        float timer = GTMod.clientProxy()
            .getAnimationRenderTicks();
        // The first pass comes right behind the opaque terrain and holds what is opaque. The second one comes behind
        // the translucent terrain and holds everything blended. A call from outside both passes draws it all.
        int pass = MinecraftForgeClient.getRenderPass();
        if (pass != 1) drawSolids(tile, mesh, x, y, z, timer);
        if (pass != 0) drawBlended(tile, mesh, x, y, z, timer);

        if (Loader.isModLoaded("angelica")) AngelicaAccess.animate(SPRITES);
    }

    /** Casing and coil of every ring, opaque. They own the depth buffer before anything blended arrives. */
    private void drawSolids(TileMiracleTopRender tile, RingMesh mesh, double x, double y, double z, float timer) {
        GlState state = new GlState();
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        // The spin is a pure rotation, hence back faces stay back faces: culling them halves the overdraw and keeps
        // the inside of a block from ever showing through its own front.
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_BLEND);
        bindTexture(TextureMap.locationBlocksTexture);
        fadeBypassShader.use();
        // The casing and coil are never sorted against the tube.
        setGlassSide(GLASS_ALL);
        setLook(1F, 1F, 1F, 1F, 1F, RING_ALPHA_CUTOFF);

        float oddAngle = (float) Math.toRadians(timer * tile.getOddRingSpeed());
        float evenAngle = (float) Math.toRadians(timer * tile.getEvenRingSpeed());
        if (tile.isAlternateDirection()) evenAngle = -evenAngle;
        for (int ring = 0; ring < tile.getRingCount(); ring++) {
            useModel(spinMatrixOf(tile, x, y, z, ring, oddAngle, evenAngle));
            mesh.renderSolid();
        }

        ShaderProgram.clear();
        state.restore();
    }

    /**
     * Everything blended, behind the translucent terrain. Had this stayed in the first pass, water in front of it
     * would be blended over it later in the frame, as it was on the force field over a lake.
     * <p>
     * The ring glass comes in two rounds around the force field. The glass behind the tube goes first, then the tube,
     * then the glass in front of it. Drawn after the tube all at once, as it used to be, the glass behind it showed
     * through the film, however opaque the player made it.
     */
    private void drawBlended(TileMiracleTopRender tile, RingMesh mesh, double x, double y, double z, float timer) {
        GlState state = new GlState();
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        // The shader throws away what is transparent by itself; the alpha test of the terrain would cut more.
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        bindTexture(TextureMap.locationBlocksTexture);
        fadeBypassShader.use();

        // Where the tube stands this frame, for the glass to sort itself against it.
        int tubeRings = Math.max(2, Math.min(MAX_RINGS, tile.getRingCount()));
        Matrix4f tube = barrierMatrix(
            (float) x,
            (float) y,
            (float) z,
            tile.getExtendedFacing(),
            tubeRings,
            (float) Math.toRadians(timer * tile.getBarrierSpeed()));
        tellTube(tube, tubeRings);

        float oddAngle = (float) Math.toRadians(timer * tile.getOddRingSpeed());
        float evenAngle = (float) Math.toRadians(timer * tile.getEvenRingSpeed());
        if (tile.isAlternateDirection()) evenAngle = -evenAngle;

        // The glass behind the tube. It takes the depth buffer as any glass does, so the nearest pane wins there too.
        setGlassSide(GLASS_BEHIND_TUBE);
        drawGlass(tile, mesh, x, y, z, oddAngle, evenAngle);

        // The force field in between. It writes no depth, so the glass in front of it can blend over it.
        renderBarrier(tile, tube);

        // Then the glass in front of the tube. Whatever sits behind a pane has already been drawn, so it can no
        // longer be dropped by the depth test, whichever way the ring is turned.
        setGlassSide(GLASS_IN_FRONT_OF_TUBE);
        drawGlass(tile, mesh, x, y, z, oddAngle, evenAngle);
        setGlassSide(GLASS_ALL);

        ShaderProgram.clear();
        state.restore();
    }

    /** One round of ring glass: every ring with its own spin, owning the depth buffer as far as it is drawn. */
    private void drawGlass(TileMiracleTopRender tile, RingMesh mesh, double x, double y, double z, float oddAngle,
        float evenAngle) {
        setLook(1F, 1F, 1F, 1F, 1F, RING_ALPHA_CUTOFF);
        GL11.glDepthMask(true);
        for (int ring = 0; ring < tile.getRingCount(); ring++) {
            useModel(spinMatrixOf(tile, x, y, z, ring, oddAngle, evenAngle));
            mesh.renderGlass();
        }
    }

    /**
     * Draws the force field tube around the centre column at the speed, opacity, pattern size and film strength the
     * player set, standing as {@code tube} places it. It writes no depth: the glass in front of it, drawn after it,
     * blends over it, and the glass behind it, drawn before it, stays visible under the film. Opaque blocks in front of
     * it hide it as usual: they wrote their depth in the first pass.
     */
    private void renderBarrier(TileMiracleTopRender tile, Matrix4fc tube) {
        if (barrierFailed) return;
        int ringCount = Math.max(2, Math.min(MAX_RINGS, tile.getRingCount()));
        IVertexArrayObject barrier = barrierFor(ringCount);
        if (barrier == null) return;

        // The tube is never sorted against itself.
        setGlassSide(GLASS_ALL);
        GL11.glDepthMask(false);
        int cullFaceWas = GL11.glGetInteger(GL11.GL_CULL_FACE_MODE);
        float opacity = tile.getBarrierOpacity();
        // A saved pattern size of zero, should one ever turn up, would leave nothing of the UVs to sample.
        float patternScale = tile.getBarrierScale() > 0F ? tile.getBarrierScale() : 1F;
        float membrane = tile.getBarrierMembrane() * opacity;
        useModel(tube);
        for (int wall = 0; wall < 2; wall++) {
            // The far wall goes first and the near wall blends over it, the way the two walls of a tinted tube layer.
            GL11.glCullFace(wall == 0 ? GL11.GL_FRONT : GL11.GL_BACK);
            // The film: the same tube again, as one flat colour. It fills what would otherwise be open between the
            // lines of the lattice, and takes its share of the opacity along with them.
            if (membrane > 0F) {
                bindTexture(membraneTexture());
                setLook(MEMBRANE_RED, MEMBRANE_GREEN, MEMBRANE_BLUE, membrane, 1F, 0F);
                barrier.render();
            }
            // The lattice over it.
            bindTexture(BARRIER_TEXTURE);
            prepareBarrierTexture();
            setLook(1F, 1F, 1F, opacity, patternScale, BARRIER_ALPHA_CUTOFF);
            barrier.render();
        }
        GL11.glCullFace(cullFaceWas);
        GL11.glDepthMask(true);
        // The ring glass is stitched into the block atlas.
        bindTexture(TextureMap.locationBlocksTexture);
    }

    /**
     * Filter and wrap settings of the force field texture. They are applied every frame, because a resource reload
     * uploads the texture again and with it the defaults: nearest filtering, no mipmaps.
     */
    private static void prepareBarrierTexture() {
        int texture = Minecraft.getMinecraft()
            .getTextureManager()
            .getTexture(BARRIER_TEXTURE)
            .getGlTextureId();
        if (texture != mipmappedBarrier) {
            mipmappedBarrier = texture;
            barrierMipmaps = buildBarrierMipmaps();
        }
        GL11.glTexParameteri(
            GL11.GL_TEXTURE_2D,
            GL11.GL_TEXTURE_MIN_FILTER,
            barrierMipmaps ? GL11.GL_LINEAR_MIPMAP_LINEAR : GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
    }

    /**
     * Lets the hardware build the mipmaps of the bound texture. Without them the lattice breaks into shimmer as soon
     * as a texel is smaller than a pixel, which on a machine over a hundred blocks long is most of it. Anything going
     * wrong here only costs the mipmaps: the tube is then filtered without them.
     */
    private static boolean buildBarrierMipmaps() {
        ContextCapabilities capabilities = GLContext.getCapabilities();
        if (!capabilities.OpenGL30) return false;
        try {
            GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
            return true;
        } catch (RuntimeException | Error e) {
            LOG.warn("MiracleTopExpRenderer: could not build mipmaps of the force field texture.", e);
            return false;
        }
    }

    private static Matrix4f spinMatrixOf(TileMiracleTopRender tile, double x, double y, double z, int ring,
        float oddAngle, float evenAngle) {
        return MiracleTopRingGeometry.spinMatrix(
            (float) x,
            (float) y,
            (float) z,
            tile.getExtendedFacing(),
            ring,
            (ring & 1) == 0 ? oddAngle : evenAngle);
    }

    /** Immutable meshes of one ring, split by the pass that draws them; a pass without faces has no mesh. */
    private static final class RingMesh {

        private final IVertexArrayObject solid;
        private final IVertexArrayObject glass;

        RingMesh(IVertexArrayObject solid, IVertexArrayObject glass) {
            this.solid = solid;
            this.glass = glass;
        }

        void renderSolid() {
            if (solid != null) solid.render();
        }

        void renderGlass() {
            if (glass != null) glass.render();
        }

        void delete() {
            if (solid != null) solid.delete();
            if (glass != null) glass.delete();
        }
    }

    /** The GL state the two passes touch, read when it is created and put back by {@link #restore()}. */
    private static final class GlState {

        private final boolean blend = GL11.glGetBoolean(GL11.GL_BLEND);
        private final boolean alphaTest = GL11.glGetBoolean(GL11.GL_ALPHA_TEST);
        private final boolean depthTest = GL11.glGetBoolean(GL11.GL_DEPTH_TEST);
        private final boolean depthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        private final boolean cull = GL11.glGetBoolean(GL11.GL_CULL_FACE);
        private final long blendFunc = RenderState.savedBlendFunc();

        void restore() {
            RenderState.restore(GL11.GL_CULL_FACE, cull);
            RenderState.restore(GL11.GL_ALPHA_TEST, alphaTest);
            RenderState.restore(GL11.GL_BLEND, blend);
            RenderState.restore(GL11.GL_DEPTH_TEST, depthTest);
            GL11.glDepthMask(depthMask);
            RenderState.restoreBlendFunc(blendFunc);
        }
    }

    /**
     * Keeps the optional Angelica type out of the renderer's class-loading path when the mod is absent.
     * <p>
     * Angelica only advances an animated texture while a block using it is rendered by the chunk renderer. A ghost
     * mesh is not, so without this its textures would freeze, or animate only while some unrelated real block happens
     * to share them.
     */
    private static final class AngelicaAccess {

        static void animate(List<IIcon> icons) {
            for (IIcon icon : icons) {
                com.gtnewhorizons.angelica.utils.AnimationsRenderUtils.markBlockTextureForUpdate(icon);
            }
        }
    }
}
