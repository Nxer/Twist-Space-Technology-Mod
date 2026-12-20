package com.Nxer.TwistSpaceTechnology.client.render;

import net.minecraft.block.Block;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import com.Nxer.TwistSpaceTechnology.client.render.structure.StructureRenderMesh;
import com.Nxer.TwistSpaceTechnology.common.block.meta.casing.TstMetaBlockGlowCasing;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallGeometry;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallGeometry.Cell;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallParts;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallStructure;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.Pos;

/** The glass layer takes its light and colour from the reactor's current pulse. */
final class BallLightningMesh implements StructureRenderMesh.Style<Cell> {

    private final int coilTier;

    private BallLightningMesh(int coilTier) {
        this.coilTier = coilTier;
    }

    static StructureRenderMesh<Cell> create(int tier, int coilTier) {
        String id = switch (tier) {
            case 1 -> BallParts.POLES;
            case 2 -> BallParts.INNER;
            case 3 -> BallParts.OUTER;
            default -> throw new IllegalArgumentException("Unknown ring tier " + tier);
        };
        StructureRenderMesh<Cell> mesh = new StructureRenderMesh<>(
            BallParts.layout(tier),
            id,
            new BallLightningMesh(coilTier));
        if (tier == 1) {
            for (Cell cell : BallGeometry.part(1)) {
                if (!cell.managed()) mesh.includeNeighbor(cell);
            }
        }
        return mesh;
    }

    @Override
    public Block block(Cell cell) {
        return BallStructure.block(cell.material(), coilTier);
    }

    @Override
    public int meta(Cell cell) {
        return BallStructure.meta(cell.material(), coilTier);
    }

    @Override
    public boolean hidden(Cell cell, Cell neighbor) {
        return cell.material()
            .glass()
            == neighbor.material()
                .glass()
            || block(neighbor).isOpaqueCube();
    }

    @Override
    public IIcon icon(Cell cell, IBlockAccess access, Pos pos, int side, boolean accent) {
        if (accent != cell.material()
            .glass()) return null;
        Block block = block(cell);
        return block instanceof TstMetaBlockGlowCasing layered ? layered.getBaseIcon(side, meta(cell))
            : block.getIcon(side, meta(cell));
    }

    @Override
    public boolean connected(Cell cell) {
        return cell.material()
            .glass();
    }
}
