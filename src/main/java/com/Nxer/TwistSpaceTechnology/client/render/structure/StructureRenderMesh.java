package com.Nxer.TwistSpaceTechnology.client.render.structure;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.Kind;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.Part;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.Pos;
import com.gtnewhorizons.angelica.config.AngelicaConfig;
import com.prupe.mcpatcher.ctm.CTMUtils;

import cpw.mods.fml.common.Loader;
import tectech.util.TextureUpdateRequester;

/** Client-side block mesh for one rigid part or overlay. The caller controls the render pass and transform. */
public final class StructureRenderMesh<C> implements IBlockAccess {

    private static final float[] SHADE = { .5f, 1, .8f, .8f, .6f, .6f };

    public interface Style<C> {

        Block block(C cell);

        int meta(C cell);

        default boolean hidden(C cell, C neighbor) {
            return block(neighbor).isOpaqueCube();
        }

        /** Return null to skip this layer. Accents may be a second texture, glass or a fullbright face. */
        default IIcon icon(C cell, IBlockAccess access, Pos pos, int side, boolean accent) {
            return accent ? null : block(cell).getIcon(side, meta(cell));
        }

        default boolean connected(C cell) {
            return false;
        }

        /** Leave the accent layer untinted by default so a live colour can be applied at draw time. */
        default void shade(C cell, ForgeDirection face, Tessellator tess, boolean accent) {
            if (accent) return;
            int color = block(cell).getRenderColor(meta(cell));
            float shade = SHADE[face.ordinal()] / 255f;
            tess.setColorOpaque_F((color >> 16 & 255) * shade, (color >> 8 & 255) * shade, (color & 255) * shade);
        }
    }

    /** Use one cache per renderer. Share its frame budget across all visible machines, then clear on atlas reload. */
    public static final class Cache<K, C> {

        private final Map<K, StructureRenderMesh<C>> entries = new HashMap<>();
        private long remaining;

        public void beginFrame(long nanos) {
            remaining = nanos;
        }

        public StructureRenderMesh<C> get(K key, Supplier<StructureRenderMesh<C>> factory) {
            StructureRenderMesh<C> mesh = entries.get(key);
            if (mesh == null) {
                if (remaining <= 0) return null;
                long start = System.nanoTime();
                mesh = factory.get();
                entries.put(key, mesh);
                remaining -= System.nanoTime() - start;
            }
            remaining -= mesh.build(remaining);
            return mesh.ready() ? mesh : null;
        }

        public void clear() {
            for (StructureRenderMesh<C> mesh : entries.values()) mesh.dispose();
            entries.clear();
        }
    }

    private final Map<Pos, C> occupied = new HashMap<>();
    private final List<Integer> baseLists = new ArrayList<>();
    private final List<Integer> accentLists = new ArrayList<>();
    private final TextureUpdateRequester textures = new TextureUpdateRequester();
    private final RenderBlocks renderer = new RenderBlocks(this);
    private final boolean connected = Loader.isModLoaded("angelica") && ConnectedTexture.enabled();
    private final StructureParts<C> layout;
    private final Part<C> part;
    private final Style<C> style;
    private int nextCell;

    public StructureRenderMesh(StructureParts<C> layout, String id, Style<C> style) {
        this.layout = layout;
        this.part = layout.part(id);
        this.style = style;
        if (part.kind == Kind.REPLACEMENT) throw new IllegalArgumentException("Custom geometry for " + id);
        Map<Block, Set<Integer>> registered = new HashMap<>();
        for (C cell : part.cells) {
            includeNeighbor(cell);
            Block block = style.block(cell);
            int meta = style.meta(cell);
            if (registered.computeIfAbsent(block, ignored -> new HashSet<>())
                .add(meta)) textures.add(block, meta);
        }
        renderer.setRenderBounds(0, 0, 0, 1, 1, 1);
        renderer.enableAO = false;
    }

    /** Supply fixed neighbours of an overlay before baking. Never insert other moving parts. */
    public void includeNeighbor(C cell) {
        if (nextCell != 0) throw new IllegalStateException("Mesh already started");
        occupied.putIfAbsent(layout.position(cell), cell);
    }

    public long build(long budget) {
        if (budget <= 0 || ready()) return 0;
        long start = System.nanoTime();
        do {
            int end = Math.min(nextCell + 128, part.cells.size());
            int base = part.kind == Kind.OVERLAY ? 0 : compile(end, false);
            if (part.kind != Kind.OVERLAY && base == 0) break;
            int accent = compile(end, true);
            if (accent == 0) {
                if (base != 0) GL11.glDeleteLists(base, 1);
                break;
            }
            if (base != 0) baseLists.add(base);
            accentLists.add(accent);
            nextCell = end;
        } while (!ready() && System.nanoTime() - start < budget);
        return System.nanoTime() - start;
    }

    public boolean ready() {
        return nextCell == part.cells.size();
    }

    private int compile(int end, boolean accent) {
        int list = GL11.glGenLists(1);
        if (list == 0) return 0;
        GL11.glNewList(list, GL11.GL_COMPILE);
        Tessellator tess = Tessellator.instance;
        try {
            tess.startDrawingQuads();
            for (int i = nextCell; i < end; i++) {
                C cell = part.cells.get(i);
                Pos pos = layout.position(cell);
                for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) {
                    drawFace(tess, cell, pos, face, accent);
                }
            }
            tess.draw();
        } finally {
            GL11.glEndList();
        }
        return list;
    }

    private void drawFace(Tessellator tess, C cell, Pos pos, ForgeDirection face, boolean accent) {
        C neighbor = occupied.get(pos.offset(face.offsetX, face.offsetY, face.offsetZ));
        if (neighbor != null && style.hidden(cell, neighbor)) return;
        int side = face.ordinal();
        IIcon icon = style.icon(cell, this, pos, side, accent);
        if (icon == null) return;
        Block block = style.block(cell);
        style.shade(cell, face, tess, accent);
        // Compact CTM emits quadrants on the integer grid. Translate the whole list at draw time.
        int x = pos.x(), y = pos.y(), z = pos.z();
        if (connected && style.connected(cell)) icon = ConnectedTexture.icon(icon, block, this, x, y, z, side);
        switch (face) {
            case DOWN -> renderer.renderFaceYNeg(block, x, y, z, icon);
            case UP -> renderer.renderFaceYPos(block, x, y, z, icon);
            case NORTH -> renderer.renderFaceZNeg(block, x, y, z, icon);
            case SOUTH -> renderer.renderFaceZPos(block, x, y, z, icon);
            case WEST -> renderer.renderFaceXNeg(block, x, y, z, icon);
            case EAST -> renderer.renderFaceXPos(block, x, y, z, icon);
            default -> {}
        }
    }

    public void drawBase() {
        if (!ready()) return;
        textures.requestUpdate();
        GL11.glDisable(GL11.GL_LIGHTING);
        draw(baseLists);
    }

    public void drawAccent() {
        if (!ready()) return;
        if (part.kind == Kind.OVERLAY) textures.requestUpdate();
        draw(accentLists);
    }

    private void draw(List<Integer> lists) {
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(-part.pivotX - .5, -part.pivotY - .5, -part.pivotZ - .5);
            for (int list : lists) GL11.glCallList(list);
        } finally {
            GL11.glPopMatrix();
        }
    }

    public void dispose() {
        for (int list : baseLists) GL11.glDeleteLists(list, 1);
        for (int list : accentLists) GL11.glDeleteLists(list, 1);
        baseLists.clear();
        accentLists.clear();
        nextCell = 0;
    }

    private static final class ConnectedTexture {

        static boolean enabled() {
            return AngelicaConfig.enableMCPatcherForgeFeatures;
        }

        static IIcon icon(IIcon icon, Block block, IBlockAccess access, int x, int y, int z, int side) {
            return CTMUtils.getBlockIcon(icon, block, access, x, y, z, side);
        }
    }

    @Override
    public Block getBlock(int x, int y, int z) {
        C cell = occupied.get(new Pos(x, y, z));
        return cell == null ? Blocks.air : style.block(cell);
    }

    @Override
    public int getBlockMetadata(int x, int y, int z) {
        C cell = occupied.get(new Pos(x, y, z));
        return cell == null ? 0 : style.meta(cell);
    }

    @Override
    public TileEntity getTileEntity(int x, int y, int z) {
        return null;
    }

    @Override
    public int getLightBrightnessForSkyBlocks(int x, int y, int z, int light) {
        return 0xF000F0;
    }

    @Override
    public boolean isAirBlock(int x, int y, int z) {
        return !occupied.containsKey(new Pos(x, y, z));
    }

    @Override
    public BiomeGenBase getBiomeGenForCoords(int x, int z) {
        return BiomeGenBase.plains;
    }

    @Override
    public int getHeight() {
        return 256;
    }

    @Override
    public boolean extendedLevelsInChunkCache() {
        return false;
    }

    @Override
    public int isBlockProvidingPowerTo(int x, int y, int z, int side) {
        return 0;
    }

    @Override
    public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean defaultValue) {
        return getBlock(x, y, z).isSideSolid(this, x, y, z, side);
    }
}
