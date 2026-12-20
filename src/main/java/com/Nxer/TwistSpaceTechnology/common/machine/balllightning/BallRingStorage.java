package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallGeometry.Cell;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallGeometry.Material;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureBlockStorage;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.Pos;
import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;

import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

/** The reactor supplies the tier, material palette and placement transform for its shared storage. */
public final class BallRingStorage {

    private final StructureBlockStorage blocks = new StructureBlockStorage();
    private int storedTier;
    private int coilTier;
    private ForgeDirection direction = ForgeDirection.NORTH;

    public boolean hasBlocks() {
        return blocks.hasBlocks();
    }

    public int storedTier() {
        return storedTier;
    }

    int coilTier() {
        return coilTier;
    }

    boolean contains(IGregTechTileEntity base, int x, int y, int z) {
        if (storedTier == 0 || !hasBlocks() || base == null) return false;
        int[] local = new int[3];
        ExtendedFacing.of(direction)
            .getOffsetABC(new int[] { x - base.getXCoord(), y - base.getYCoord(), z - base.getZCoord() }, local);
        return blocks.at(new Pos(local[0], -local[1], local[2])) != null;
    }

    private static Function<Cell, StructureBlockStorage.Material> palette(int coilTier) {
        Map<Material, StructureBlockStorage.Material> materials = new EnumMap<>(Material.class);
        return cell -> materials.computeIfAbsent(
            cell.material(),
            m -> StructureBlockStorage.Material.of(BallStructure.block(m, coilTier), BallStructure.meta(m, coilTier)));
    }

    private static Pos origin(IGregTechTileEntity base) {
        return new Pos(base.getXCoord(), base.getYCoord(), base.getZCoord());
    }

    private Function<Pos, Pos> transform(IGregTechTileEntity base) {
        ExtendedFacing facing = ExtendedFacing.of(direction);
        return p -> {
            int[] xyz = BallStructure.worldPosition(base, facing, p.x(), p.y(), p.z());
            return new Pos(xyz[0], xyz[1], xyz[2]);
        };
    }

    public boolean collect(IGregTechTileEntity base, int structureTier, int coilTier) {
        if (!base.isServerSide() || structureTier < 1
            || structureTier > 3
            || structureTier >= 2 && coilTier < 1
            || coilTier > 6
            || structureTier == 3 && coilTier != 6) return false;
        ForgeDirection facing = base.getFrontFacing();
        if (hasBlocks() && (storedTier == 0 || storedTier > structureTier
            || direction != facing
            || storedTier >= 2 && this.coilTier != coilTier)) return false;
        if (storedTier == structureTier) return true;

        direction = facing;
        int previous = blocks.size();
        StructureParts<Cell> layout = BallParts.layout(structureTier);
        boolean complete = blocks.collect(base.getWorld(), origin(base), transform(base), layout, palette(coilTier));
        if (complete) {
            this.coilTier = coilTier;
            storedTier = structureTier;
        } else if (blocks.size() != previous) {
            // A partial rollback must finish before a new structure check can claim any of these cells.
            storedTier = 0;
        }
        if (complete || blocks.size() != previous) base.markDirty();
        return complete;
    }

    public void restore(IGregTechTileEntity base, boolean controllerRemoved) {
        if (base == null || !base.isServerSide()) return;
        storedTier = 0;
        if (controllerRemoved) blocks.detach(base.getWorld(), origin(base), transform(base));
        else if (hasBlocks()) blocks.restore(base.getWorld(), origin(base), transform(base));
        else return;
        base.markDirty();
    }

    public void write(NBTTagCompound tag) {
        NBTTagCompound storage = new NBTTagCompound();
        blocks.write(storage);
        storage.setInteger("facing", direction.ordinal());
        storage.setInteger("tier", storedTier);
        storage.setInteger("coilTier", coilTier);
        tag.setTag("ballRings", storage);
    }

    public void read(NBTTagCompound tag) {
        NBTTagCompound storage = tag.getCompoundTag("ballRings");
        blocks.read(storage);
        direction = ForgeDirection.getOrientation(storage.getInteger("facing"));
        coilTier = storage.getInteger("coilTier");
        storedTier = 0;
        int savedTier = storage.getInteger("tier");
        // Restore a changed layout from the original materials before collecting the new one.
        if (hasBlocks() && savedTier >= 1
            && savedTier <= 3
            && (savedTier == 1 || coilTier >= 1 && coilTier <= 6)
            && (savedTier != 3 || coilTier == 6)
            && direction.offsetY == 0
            && direction != ForgeDirection.UNKNOWN
            && blocks.matches(BallParts.layout(savedTier), palette(coilTier))) storedTier = savedTier;
    }
}
