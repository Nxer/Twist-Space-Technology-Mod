package com.Nxer.TwistSpaceTechnology.common.tile;

import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import com.Nxer.TwistSpaceTechnology.common.block.BlockBallLightningRender;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BallLightningReactor;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallGeometry;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallMotion;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallStructure;
import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;

import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

public final class BallLightningRenderTile extends TileEntity {

    private static final long IDLE = Long.MIN_VALUE;
    public static final int CYCLE_TICKS = 120;

    private int hostX;
    private int hostY;
    private int hostZ;
    private int tier;
    private int coilTier;
    private ExtendedFacing facing = ExtendedFacing.VALUES[0];
    private int managedTier;
    private long cycleStart = IDLE;
    private BallMotion motion = BallMotion.STOPPED;

    public static boolean sync(IGregTechTileEntity host, ExtendedFacing facing, int tier, int coilTier, boolean powered,
        int phase, int managedTier, int disabled) {
        World world = host.getWorld();
        if (world == null || world.isRemote) return false;
        if (tier <= 0) {
            remove(host, facing);
            return false;
        }
        int[] center = center(host, facing);
        int x = center[0], y = center[1], z = center[2];
        if (!world.blockExists(x, y, z)) return false;
        if (world.getBlock(x, y, z) == Blocks.air && !world.setBlock(x, y, z, BlockBallLightningRender.INSTANCE, 0, 2))
            return false;
        if (!(world.getTileEntity(x, y, z) instanceof BallLightningRenderTile anchor)
            || (anchor.tier != 0 && !anchor.isOwnedBy(host))) return false;
        if (anchor.tier == 0) removePreviousCenter(host, facing);
        anchor.configure(host, facing, tier, coilTier, powered, phase, managedTier, disabled);
        return true;
    }

    public static void remove(IGregTechTileEntity host, ExtendedFacing facing) {
        World world = host.getWorld();
        if (world == null || world.isRemote) return;
        removeOwned(host, center(host, facing));
        removePreviousCenter(host, facing);
    }

    private static void removePreviousCenter(IGregTechTileEntity host, ExtendedFacing facing) {
        // The first test layout put the render anchor one block closer to the console.
        removeOwned(host, BallStructure.worldPosition(host, facing, 0, 42, 10));
    }

    private static void removeOwned(IGregTechTileEntity host, int[] center) {
        World world = host.getWorld();
        int x = center[0], y = center[1], z = center[2];
        if (world.blockExists(x, y, z) && world.getTileEntity(x, y, z) instanceof BallLightningRenderTile anchor
            && anchor.isOwnedBy(host)) world.setBlockToAir(x, y, z);
    }

    private static int[] center(IGregTechTileEntity host, ExtendedFacing facing) {
        return BallStructure
            .worldPosition(host, facing, BallGeometry.CENTER_X, BallGeometry.CENTER_Y, BallGeometry.CENTER_Z);
    }

    private boolean isOwnedBy(IGregTechTileEntity host) {
        return hostX == host.getXCoord() && hostY == host.getYCoord() && hostZ == host.getZCoord();
    }

    private void configure(IGregTechTileEntity host, ExtendedFacing facing, int tier, int coilTier, boolean powered,
        int phase, int managedTier, int disabled) {
        long now = worldObj.getTotalWorldTime();
        long start = phase < 0 ? IDLE : now - phase;
        if (this.tier == tier && this.coilTier == coilTier
            && this.facing == facing
            && this.managedTier == managedTier
            && motion.powered() == powered
            && motion.disabled() == disabled
            && cycleStart == start) return;
        motion = motion.change(now, powered, disabled);
        this.tier = tier;
        this.coilTier = coilTier;
        this.facing = facing;
        this.managedTier = managedTier;
        cycleStart = start;
        hostX = host.getXCoord();
        hostY = host.getYCoord();
        hostZ = host.getZCoord();
        markDirty();
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    public int tier() {
        return tier;
    }

    public int coilTier() {
        return coilTier;
    }

    public ExtendedFacing facing() {
        return facing;
    }

    public int managedTier() {
        return managedTier;
    }

    public BallMotion motion() {
        return motion;
    }

    public double phaseSeconds(double now) {
        double elapsed = now - cycleStart;
        return cycleStart == IDLE || elapsed >= CYCLE_TICKS ? -1 : Math.max(0, elapsed) / 20;
    }

    @Override
    public void updateEntity() {
        // The anchor chunk may have been unloaded when its controller was removed.
        if (worldObj.isRemote || worldObj.getTotalWorldTime() % 20 != 0 || !worldObj.blockExists(hostX, hostY, hostZ))
            return;
        if (worldObj.getTileEntity(hostX, hostY, hostZ) instanceof IGregTechTileEntity host
            && host.getMetaTileEntity() instanceof TST_BallLightningReactor reactor
            && reactor.isRendering()) {
            int[] target = center(host, reactor.getExtendedFacing());
            if (target[0] == xCoord && target[1] == yCoord && target[2] == zCoord) return;
        }
        if (worldObj.getTileEntity(xCoord, yCoord, zCoord) == this) worldObj.setBlockToAir(xCoord, yCoord, zCoord);
    }

    @Override
    public boolean shouldRenderInPass(int pass) {
        return pass == 0 || pass == 1;
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        // Angelica can cache this before tier sync. Always cover both rotors and the floor below the console.
        int radius = 42;
        return AxisAlignedBB.getBoundingBox(
            xCoord - radius,
            yCoord - BallGeometry.CENTER_Y - 2,
            zCoord - radius,
            xCoord + radius + 1,
            yCoord + radius + 1,
            zCoord + radius + 1);
    }

    @Override
    public double getMaxRenderDistanceSquared() {
        return 160 * 160;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("hostX", hostX);
        tag.setInteger("hostY", hostY);
        tag.setInteger("hostZ", hostZ);
        tag.setInteger("tier", tier);
        tag.setInteger("coilTier", coilTier);
        tag.setInteger("facing", facing.ordinal());
        tag.setInteger("managedTier", managedTier);
        tag.setLong("cycleStart", cycleStart);
        tag.setBoolean("spinning", motion.powered());
        tag.setDouble("angleAtChange", motion.core());
        tag.setDouble("innerAngle", motion.inner());
        tag.setDouble("outerAngle", motion.outer());
        tag.setDouble("driveAtChange", motion.drive());
        tag.setLong("spinChangedAt", motion.changedAt());
        tag.setInteger("disabledLayers", motion.disabled());
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        hostX = tag.getInteger("hostX");
        hostY = tag.getInteger("hostY");
        hostZ = tag.getInteger("hostZ");
        tier = tag.getInteger("tier");
        coilTier = tag.getInteger("coilTier");
        facing = ExtendedFacing.byIndex(tag.getInteger("facing"));
        managedTier = tag.getInteger("managedTier");
        cycleStart = tag.hasKey("cycleStart") ? tag.getLong("cycleStart") : IDLE;
        motion = new BallMotion(
            tag.getLong("spinChangedAt"),
            tag.getBoolean("spinning"),
            tag.getDouble("driveAtChange"),
            tag.getDouble("angleAtChange"),
            tag.getDouble("innerAngle"),
            tag.getDouble("outerAngle"),
            tag.getInteger("disabledLayers"));
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager manager, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
    }
}
