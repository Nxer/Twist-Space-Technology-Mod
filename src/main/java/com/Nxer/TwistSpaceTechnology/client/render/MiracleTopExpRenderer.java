package com.Nxer.TwistSpaceTechnology.client.render;

import static com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology.LOG;
import static com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology.RESOURCE_ROOT_ID;
import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.MetaBlockGlass01;
import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.MetaBlockGlow01;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.BARRIER_RADIUS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.MAX_RINGS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.RING_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.SIDE_COUNT;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.SIDE_DOWN;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.SIDE_NORTH;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.SIDE_SOUTH;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.SIDE_UP;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.SIDE_WEST;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.barrierMatrix;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.barrierVertices;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.tubeAxis;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.tubeBase;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.tubeLength;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.visibleSides;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.NO_SIDE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.SPHERE_DIVISIONS_LEAST;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.SPHERE_DIVISIONS_MOST;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.at;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.drawnTurn;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.pose;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.sphereDivisions;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.sphereHexes;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.sphereVertices;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.turnDegrees;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.CARRIER_FRAME;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.SAILS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.sailCellMinCorner;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.BEAM;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.BOUNDARY_CONSTRICTOR;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.CONSTRICTOR;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.IRIS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SINGULARITY;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SKELETON;
import static tectech.thing.casing.TTCasingsContainer.sBlockCasingsTT;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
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
import com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion;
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
 * Client-side TESR for {@link TileMiracleTopRender}. Of the first shape of the TST_MiracleTop_Exp it draws every
 * virtualised outer ring as a spinning ghost of the real blocks, and the force field that replaces the quantum glass
 * around the centre column of the shaft. Of the second shape it draws the eight sails turning about their axis and
 * twisting like the corners of a 2×2×2 cube, and the force field sphere that replaces the bubble.
 * <p>
 * The mesh of a ring is baked per facing straight in world space, resting exactly where StructureLib places the real
 * blocks, so the spin of {@link MiracleTopRingGeometry#spinMatrix} is a plain rotation about the machine axis. Casing
 * and coil are kept apart from the glass: the solids are drawn opaque in the first render pass and everything blended
 * waits for the second one, behind the translucent terrain. In that second pass the ring glass is split in two around
 * the force field by the shader, which tells by {@link MiracleTopRingGeometry#sightEntersTube} whether a fragment lies
 * behind the tube: that part goes first, then the tube, then the glass in front of it.
 * <p>
 * The sails are baked the same way, once, in the one frame of the carrier: the shape is the same from every side, so
 * which way the controller faces does not matter to them. What moves them is {@link MiracleTopSailMotion#pose}, one
 * matrix per sail per frame, with the twist of the cube inside and the turn of the whole about its axis outside. Their
 * glass, the iris, is split in two around the sphere the way the ring glass is around the tube.
 */
@SideOnly(Side.CLIENT)
public class MiracleTopExpRenderer extends TileEntitySpecialRenderer {

    private static final ShaderRecipe FADE_BYPASS = ShaderRecipe.of(RESOURCE_ROOT_ID, "fadebypass")
        .required(
            "u_Tint",
            "u_UVScale",
            "u_AlphaCutoff",
            "u_TubeBase",
            "u_TubeAxis",
            "u_TubeSpan",
            "u_GlassSide",
            "u_SphereCentre",
            "u_SphereRadius")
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
    private static final Uniform SPHERE_CENTRE = FADE_BYPASS.uniform("u_SphereCentre");
    private static final Uniform SPHERE_RADIUS = FADE_BYPASS.uniform("u_SphereRadius");
    private static final Uniform WORLD_MATRIX = FADE_BYPASS.uniform("u_WorldMatrix");

    /**
     * What a draw keeps of the glass, the ring glass or the iris: all of it, the part behind the force field (the tube
     * of the first shape, the sphere of the second), or the part in front of it.
     */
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
     * Blocks of the sails that fully hide whatever is behind them. The iris goes into the blended pass like the ring
     * glass does.
     */
    private static final Set<Character> SAIL_SOLID_BLOCKS = new HashSet<>(
        Arrays.asList(SKELETON, CONSTRICTOR, BOUNDARY_CONSTRICTOR, BEAM, SINGULARITY));
    /** Every kind of block a sail is made of, for keeping their animations alive. */
    private static final char[] SAIL_BLOCKS = { SKELETON, CONSTRICTOR, BOUNDARY_CONSTRICTOR, IRIS, BEAM, SINGULARITY };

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
    /**
     * One mesh per sail, baked on first use in the frame of the carrier,
     * {@link com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry#CARRIER_FRAME}.
     */
    private static final RingMesh[] SAIL_MESHES = new RingMesh[SAILS.length];
    /**
     * One sphere per fineness of its mesh, baked on first use: the fineness follows the count of hexagons along an edge
     * that the radius and the pattern size call for, see {@link MiracleTopSailMotion#sphereDivisions}. A sphere is of
     * radius 1 about the origin, covered with twenty patches of the lattice, one hexagon along the edge of each; its
     * model matrix sizes and turns it, and the UV scale repeats the lattice, see
     * {@link MiracleTopSailMotion#sphereVertices}.
     */
    private static final IVertexArrayObject[] SPHERES = new IVertexArrayObject[SPHERE_DIVISIONS_MOST
        - SPHERE_DIVISIONS_LEAST
        + 1];
    /** Textures of the sails that Angelica has to be reminded of every frame. */
    private static final List<IIcon> SAIL_SPRITES = new ArrayList<>();
    /** The sails could not be baked. The rings carry on; they are no reason to hide them too. */
    private static boolean sailsFailed = false;
    /** One sphere could not be baked. The sails carry on; a missing sphere is no reason to hide them too. */
    private static boolean sphereFailed = false;
    /**
     * Where the sequence of twists has got to, per carrier, so that one that has run long is not counted out again
     * every frame. Weak keys: a carrier gone from the world takes its entry along.
     */
    private static final Map<TileMiracleTopRender, MiracleTopSailMotion.Twists> TWISTS = new WeakHashMap<>();
    /**
     * Where the settling of the turn has got to, per carrier: on the frame the whole is first seen stopped it goes back
     * to where the frame before had it, see {@link MiracleTopSailMotion#drawnTurn}. Weak keys, like the twists.
     */
    private static final Map<TileMiracleTopRender, MiracleTopSailMotion.TurnSettling> TURN_SETTLINGS = new WeakHashMap<>();
    /** Pose matrices of the eight sails of one frame; filled anew on every use, render thread only. */
    private static final Matrix4f[] SAIL_POSES = new Matrix4f[SAILS.length];

    static {
        for (int sail = 0; sail < SAIL_POSES.length; sail++) SAIL_POSES[sail] = new Matrix4f();
    }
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
        releaseSails();
        if (fadeBypassShader != null) {
            fadeBypassShader.release();
            fadeBypassShader = null;
        }
    }

    /** Drops the sails and the spheres so they are baked anew on next use. */
    private static void releaseSails() {
        for (int i = 0; i < SAIL_MESHES.length; i++) {
            if (SAIL_MESHES[i] != null) {
                SAIL_MESHES[i].delete();
                SAIL_MESHES[i] = null;
            }
        }
        for (int i = 0; i < SPHERES.length; i++) {
            if (SPHERES[i] != null) {
                SPHERES[i].delete();
                SPHERES[i] = null;
            }
        }
        sailsFailed = false;
        sphereFailed = false;
        SAIL_SPRITES.clear();
        TWISTS.clear();
        TURN_SETTLINGS.clear();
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
        if (!hasFaces(RING_SHAPE, sides, SOLID_BLOCKS, solidPass)) return null;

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

    /**
     * Whether a pass of {@code shape} would hold anything: a visible face of a block of {@code solid}, or of any other
     * block, according to {@code solidPass}.
     */
    private static boolean hasFaces(String[][] shape, int[][][] sides, Set<Character> solid, boolean solidPass) {
        for (int a = 0; a < shape[0][0].length(); a++) {
            for (int b = 0; b < shape.length; b++) {
                for (int c = 0; c < shape[b].length; c++) {
                    if (sides[a][b][c] != 0 && solid.contains(shape[b][c].charAt(a)) == solidPass) return true;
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
        return bakeQuads(barrierVertices(ringCount), format);
    }

    /** Captures quads of five floats per vertex, {@code x, y, z, u, v}, into an immutable mesh. */
    private static IVertexArrayObject bakeQuads(float[] vertices, VertexFormat format) {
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
        // No sphere here: the tube is what the glass sorts itself against, whatever was drawn before.
        GL20.glUniform1f(fadeBypassShader.loc(SPHERE_RADIUS), 0F);
    }

    /** Tells the shader where the force field sphere stands this frame, for the iris to sort itself against it. */
    private static void tellSphere(double x, double y, double z, float radius) {
        GL20.glUniform3f(fadeBypassShader.loc(SPHERE_CENTRE), (float) x + 0.5F, (float) y + 0.5F, (float) z + 0.5F);
        GL20.glUniform1f(fadeBypassShader.loc(SPHERE_RADIUS), radius);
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
        // The second shape has no rings: the sails and the sphere go by their own way, and never through the code
        // below, which would read the tile's ring count of zero as "nothing to draw".
        if (tile.isSecondForm()) {
            renderSecondForm(tile, x, y, z, partialTicks);
            return;
        }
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
     * Draws the force field tube around the centre column, at the speed, opacity, pattern size and film strength the
     * player set, standing as {@code tube} places it. How it goes about it is {@link #drawForceField}.
     */
    private void renderBarrier(TileMiracleTopRender tile, Matrix4fc tube) {
        if (barrierFailed) return;
        int ringCount = Math.max(2, Math.min(MAX_RINGS, tile.getRingCount()));
        IVertexArrayObject barrier = barrierFor(ringCount);
        if (barrier == null) return;
        // A saved pattern size of zero, should one ever turn up, would leave nothing of the UVs to sample.
        float patternScale = tile.getBarrierScale() > 0F ? tile.getBarrierScale() : 1F;
        drawForceField(barrier, tube, tile.getBarrierOpacity(), patternScale, tile.getBarrierMembrane());
    }

    /**
     * Draws one force field, the tube of the first shape or the sphere of the second, as {@code model} places it, at
     * the opacity, pattern size and film strength given. It writes no depth: glass in front of it, drawn after it,
     * blends over it, and glass behind it, drawn before it, stays visible under the film. Opaque blocks in front of it
     * hide it as usual: they wrote their depth in the first pass.
     */
    private void drawForceField(IVertexArrayObject field, Matrix4fc model, float opacity, float patternScale,
        float filmStrength) {
        // A force field is never sorted against itself.
        setGlassSide(GLASS_ALL);
        GL11.glDepthMask(false);
        int cullFaceWas = GL11.glGetInteger(GL11.GL_CULL_FACE_MODE);
        float membrane = filmStrength * opacity;
        useModel(model);
        for (int wall = 0; wall < 2; wall++) {
            // The far wall goes first and the near wall blends over it, the way the two walls of a tinted tube layer.
            GL11.glCullFace(wall == 0 ? GL11.GL_FRONT : GL11.GL_BACK);
            // The film: the same shape again, as one flat colour. It fills what would otherwise be open between the
            // lines of the lattice, and takes its share of the opacity along with them.
            if (membrane > 0F) {
                bindTexture(membraneTexture());
                setLook(MEMBRANE_RED, MEMBRANE_GREEN, MEMBRANE_BLUE, membrane, 1F, 0F);
                field.render();
            }
            // The lattice over it.
            bindTexture(BARRIER_TEXTURE);
            prepareBarrierTexture();
            setLook(1F, 1F, 1F, opacity, patternScale, BARRIER_ALPHA_CUTOFF);
            field.render();
        }
        GL11.glCullFace(cullFaceWas);
        GL11.glDepthMask(true);
        // Whatever glass is sorted against the field is stitched into the block atlas.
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

    // region Second shape: the sails and the force field sphere

    /**
     * The second shape: the eight sails turning and twisting, and the force field sphere round the core. The first pass
     * draws what is opaque and the second everything blended, as with the rings; a call from outside both passes draws
     * it all.
     */
    private void renderSecondForm(TileMiracleTopRender tile, double x, double y, double z, float partialTicks) {
        if (!poseSecondForm(tile, x, y, z, partialTicks)) return;
        int pass = MinecraftForgeClient.getRenderPass();
        if (pass != 1) drawSailSolids();
        if (pass != 0) drawSailBlended(tile, x, y, z);
        if (Loader.isModLoaded("angelica")) AngelicaAccess.animate(SAIL_SPRITES);
    }

    /** How far the force field sphere is turned this frame, in radians; set by {@link #poseSecondForm}. */
    private static float sphereTurn;

    /**
     * Works out where everything of the second shape stands this frame, the pose of every sail in
     * {@link #SAIL_POSES} and the turn of the sphere in {@link #sphereTurn}, baking the meshes on first use.
     *
     * @return false when the meshes could not be baked, and so there is nothing to draw
     */
    private static boolean poseSecondForm(TileMiracleTopRender tile, double x, double y, double z, float partialTicks) {
        if (sailsFailed) return false;
        if (SAIL_MESHES[0] == null && !bakeSecondForm()) return false;
        World world = tile.getWorldObj();
        if (world == null) return false;
        // The moment in world time: the clock the server counts the twists and the turn from, and the fraction of the
        // tick gone by. It stands still in a paused world, as the rings' clock does.
        long tick = world.getTotalWorldTime();
        double goneBy = (double) tick + partialTicks;

        // The twist going on, if any. With the twists switched off nothing is being twisted, wherever the sequence has
        // got to; the machine starts it anew when they are switched back on.
        int twistedSide = NO_SIDE;
        float twistDegrees = 0F;
        if (tile.isSailsTwisting()) {
            MiracleTopSailMotion.Twists twists = TWISTS
                .computeIfAbsent(tile, carrier -> new MiracleTopSailMotion.Twists());
            MiracleTopSailMotion.at(
                twists,
                new MiracleTopSailMotion.TwistSettings(
                    tile.getSailsTwistingSpeed(),
                    tile.isTwistRandomWait(),
                    tile.getTwistWait(),
                    tile.getTwistLeastWait(),
                    tile.getTwistLongestWait()),
                tile.getTwistStartTick(),
                tick,
                partialTicks);
            twistedSide = twists.side();
            twistDegrees = twists.angle();
        }

        // The turn of the whole: on from where it stands, at its speed, since the tick the machine last set, and
        // standing still while it is switched off. Counted in doubles and taken round the circle: a machine left
        // running for days would wear a float out before that.
        boolean turning = tile.isSailsTurning();
        double turned = turnDegrees(
            turning,
            tile.getSailsTurningSpeed(),
            tile.getSailsTurnAngle(),
            tile.getTurnStartTick(),
            tick,
            partialTicks);
        // The server anchors a stop a frame or two before this client hears of it, by which time the whole was drawn
        // on past it: the turn settles back onto the anchored angle instead of jumping.
        MiracleTopSailMotion.TurnSettling settling = TURN_SETTLINGS
            .computeIfAbsent(tile, carrier -> new MiracleTopSailMotion.TurnSettling());
        float turnDegrees = (float) drawnTurn(settling, turning, turned, goneBy);
        sphereTurn = (float) Math.toRadians(tile.getSphereFieldSpeed() * goneBy % 360D);

        for (int sail = 0; sail < SAIL_POSES.length; sail++) {
            pose(
                (float) x,
                (float) y,
                (float) z,
                tile.getSailsTurningTilt(),
                tile.getSailsTurningAzimuth(),
                turnDegrees,
                twistedSide,
                twistDegrees,
                sail,
                SAIL_POSES[sail]);
        }
        return true;
    }

    /**
     * Bakes the eight sails, or gives them up when any of them will not bake. The sphere is baked as it is called for.
     */
    private static boolean bakeSecondForm() {
        VertexFormat format = fadeBypassShader.vertexFormat();
        try {
            for (int sail = 0; sail < SAIL_MESHES.length; sail++) {
                SAIL_MESHES[sail] = bakeSail(sail, format);
            }
        } catch (RuntimeException | Error e) {
            LOG.error("MiracleTopExpRenderer: failed to bake the sails of the second shape; they are left out.", e);
            releaseSails();
            sailsFailed = true;
            return false;
        }
        rememberSailSprites();
        return true;
    }

    /**
     * One sail as the machine takes its piece: what hides what is behind it apart from the iris, for the two passes.
     */
    private static RingMesh bakeSail(int sail, VertexFormat format) {
        String[][] shape = SAILS[sail];
        int[][][] sides = visibleSides(shape, SAIL_SOLID_BLOCKS);
        IVertexArrayObject solid = bakeSailPass(sail, shape, sides, format, true);
        IVertexArrayObject glass;
        try {
            glass = bakeSailPass(sail, shape, sides, format, false);
        } catch (RuntimeException | Error e) {
            if (solid != null) solid.delete();
            throw e;
        }
        return new RingMesh(solid, glass);
    }

    /**
     * Captures one pass of a sail into an immutable mesh, every block standing where StructureLib places the real one
     * for a controller facing the way the carrier does, or returns null when the pass would stay empty.
     * <p>
     * The faces are drawn one by one rather than through {@code renderBlockAsItem}: that goes by the render type of the
     * block, and a glow casing has one of its own, which it would not know what to do with.
     */
    private static IVertexArrayObject bakeSailPass(int sail, String[][] shape, int[][][] sides, VertexFormat format,
        boolean solidPass) {
        if (!hasFaces(shape, sides, SAIL_SOLID_BLOCKS, solidPass)) return null;

        final DirectTessellator tess = DirectTessellator.startCapturing(format);
        boolean stopped = false;
        try {
            FaceCulledRenderBlocks renderer = new FaceCulledRenderBlocks(Minecraft.getMinecraft().theWorld);
            renderer.enableAO = false;
            tess.startDrawing(GL11.GL_QUADS);
            for (int a = 0; a < shape[0][0].length(); a++) {
                for (int b = 0; b < shape.length; b++) {
                    for (int c = 0; c < shape[b].length; c++) {
                        int sidesOfCell = sides[a][b][c];
                        char block = shape[b][c].charAt(a);
                        if (sidesOfCell == 0 || SAIL_SOLID_BLOCKS.contains(block) != solidPass) continue;
                        renderer.setFaceVisibility(faceVisibility(CARRIER_FRAME, sidesOfCell));
                        int[] min = sailCellMinCorner(sail, a, b, c);
                        tess.setTranslation(min[0], min[1], min[2]);
                        Pair<Block, Integer> info = sailBlockOf(block);
                        renderBlockFaces(renderer, info.getLeft(), info.getRight());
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

    /**
     * Adds the six faces of a block, each with the icon the inventory shows it with, wherever the renderer's
     * translation puts it and whatever its face visibility lets through. The way the inventory block of a glow casing
     * is
     * drawn, see {@code MetaGlowCasingRenderer}.
     */
    private static void renderBlockFaces(FaceCulledRenderBlocks renderer, Block block, int meta) {
        renderer.setRenderBoundsFromBlock(block);
        for (int side = 0; side < SIDE_COUNT; side++) {
            IIcon icon = block.getIcon(side, meta);
            if (icon == null) continue;
            switch (side) {
                case SIDE_DOWN -> renderer.renderFaceYNeg(block, 0D, 0D, 0D, icon);
                case SIDE_UP -> renderer.renderFaceYPos(block, 0D, 0D, 0D, icon);
                case SIDE_NORTH -> renderer.renderFaceZNeg(block, 0D, 0D, 0D, icon);
                case SIDE_SOUTH -> renderer.renderFaceZPos(block, 0D, 0D, 0D, icon);
                case SIDE_WEST -> renderer.renderFaceXNeg(block, 0D, 0D, 0D, icon);
                default -> renderer.renderFaceXPos(block, 0D, 0D, 0D, icon);
            }
        }
    }

    /** The same blocks the structure definition of TST_MiracleTop_Exp uses for the pieces of the sails. */
    private static Pair<Block, Integer> sailBlockOf(char block) {
        return switch (block) {
            case SKELETON -> Pair.of((Block) sBlockCasingsTT, 4);
            case CONSTRICTOR -> Pair.of((Block) MetaBlockGlow01, 1);
            case BOUNDARY_CONSTRICTOR -> Pair.of((Block) MetaBlockGlow01, 2);
            case BEAM -> Pair.of((Block) MetaBlockGlow01, 3);
            case SINGULARITY -> Pair.of((Block) MetaBlockGlow01, 4);
            case IRIS -> Pair.of((Block) MetaBlockGlass01, 1);
            default -> throw new IllegalArgumentException("no block for the cell '" + block + "' of a sail");
        };
    }

    /** Collects the base icon of every block of the sails once, so the render loop can keep their animations alive. */
    private static void rememberSailSprites() {
        SAIL_SPRITES.clear();
        for (char block : SAIL_BLOCKS) {
            Pair<Block, Integer> info = sailBlockOf(block);
            for (int side = 0; side < SIDE_COUNT; side++) {
                IIcon icon = info.getLeft()
                    .getIcon(side, info.getRight());
                if (icon != null && !SAIL_SPRITES.contains(icon)) SAIL_SPRITES.add(icon);
            }
        }
    }

    /**
     * Every block of the sails that hides what is behind it, opaque. They own the depth buffer before anything blended
     * arrives.
     */
    private void drawSailSolids() {
        GlState state = new GlState();
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        // Every pose is a pure rotation, hence back faces stay back faces: culling them halves the overdraw.
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_BLEND);
        bindTexture(TextureMap.locationBlocksTexture);
        fadeBypassShader.use();
        // The solids of the sails are never sorted against the sphere.
        setGlassSide(GLASS_ALL);
        setLook(1F, 1F, 1F, 1F, 1F, RING_ALPHA_CUTOFF);

        for (int sail = 0; sail < SAIL_MESHES.length; sail++) {
            useModel(SAIL_POSES[sail]);
            SAIL_MESHES[sail].renderSolid();
        }

        ShaderProgram.clear();
        state.restore();
    }

    /**
     * Everything blended of the sails, behind the translucent terrain. The iris comes in two rounds around the force
     * field sphere, the way the ring glass does around the tube: the part behind the sphere goes first, then the
     * sphere, then the part in front of it.
     */
    private void drawSailBlended(TileMiracleTopRender tile, double x, double y, double z) {
        GlState state = new GlState();
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        bindTexture(TextureMap.locationBlocksTexture);
        fadeBypassShader.use();

        // Where the sphere stands this frame, for the iris to sort itself against it.
        tellSphere(x, y, z, tile.getSphereRadius());

        // The iris behind the sphere. It takes the depth buffer as any glass does.
        setGlassSide(GLASS_BEHIND_TUBE);
        drawSailGlass();

        // The sphere in between. It writes no depth, so the iris in front of it can blend over it.
        renderSphere(tile, x, y, z);

        // Then the iris in front of the sphere. Whatever sits behind a pane has already been drawn.
        setGlassSide(GLASS_IN_FRONT_OF_TUBE);
        drawSailGlass();
        setGlassSide(GLASS_ALL);

        ShaderProgram.clear();
        state.restore();
    }

    /** One round of iris: every sail where its pose has it, owning the depth buffer as far as it is drawn. */
    private void drawSailGlass() {
        setLook(1F, 1F, 1F, 1F, 1F, RING_ALPHA_CUTOFF);
        GL11.glDepthMask(true);
        for (int sail = 0; sail < SAIL_MESHES.length; sail++) {
            useModel(SAIL_POSES[sail]);
            SAIL_MESHES[sail].renderGlass();
        }
    }

    /**
     * The force field sphere round the core: the sphere of radius 1 sized to the radius set, turned about the upright
     * axis of the world, and placed on the middle of the carrier. The mesh carries one hexagon along the edge of each
     * of its twenty patches; the UV scale repeats that lattice as many times over as the radius and the pattern size
     * call for, see {@link MiracleTopSailMotion#sphereHexes}, so that the hexagons keep their size whatever the radius.
     * The mesh itself is cut as finely as that count has the lattice, one triangle of it to every corner of the
     * honeycomb, see {@link #sphereFor}.
     */
    private void renderSphere(TileMiracleTopRender tile, double x, double y, double z) {
        float radius = tile.getSphereRadius();
        // A saved pattern size of zero, should one ever turn up, would leave nothing of the UVs to sample.
        float patternScale = tile.getSphereFieldScale() > 0F ? tile.getSphereFieldScale() : 1F;
        int hexes = sphereHexes(radius, patternScale);
        IVertexArrayObject sphere = sphereFor(hexes);
        if (sphere == null) return;
        Matrix4f model = new Matrix4f().translation((float) x + 0.5F, (float) y + 0.5F, (float) z + 0.5F)
            .rotate(sphereTurn, 0F, 1F, 0F)
            .scale(radius);
        drawForceField(sphere, model, tile.getSphereFieldOpacity(), 1F / hexes, tile.getSphereFieldMembrane());
    }

    /**
     * The force field sphere whose patches are cut as finely as a lattice of {@code hexes} hexagons along the edge
     * calls for, see {@link MiracleTopSailMotion#sphereDivisions}; baked on first use.
     */
    private static IVertexArrayObject sphereFor(int hexes) {
        if (sphereFailed) return null;
        int divisions = sphereDivisions(hexes);
        IVertexArrayObject sphere = SPHERES[divisions - SPHERE_DIVISIONS_LEAST];
        if (sphere == null) {
            try {
                sphere = bakeQuads(sphereVertices(divisions), fadeBypassShader.vertexFormat());
            } catch (RuntimeException | Error e) {
                LOG.error("MiracleTopExpRenderer: failed to bake the force field sphere; it is left out.", e);
                sphereFailed = true;
                return null;
            }
            SPHERES[divisions - SPHERE_DIVISIONS_LEAST] = sphere;
        }
        return sphere;
    }

    // endregion

    /**
     * Immutable meshes of one ring or one sail, split by the pass that draws them; a pass without faces has no mesh.
     */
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
