package com.Nxer.TwistSpaceTechnology.common.tile;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

import com.Nxer.TwistSpaceTechnology.common.machine.TST_MiracleTop_Exp;
import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;

/**
 * TileEntity holding dynamic ring rendering parameters for TST_MiracleTop_Exp.
 * Pure parameter holder; animation angles are derived client-side from GT animation ticks.
 */
public class TileMiracleTopRender extends TileEntity {

    private static final String TAG = "TSTMTE:";
    private static final String TAG_RING_COUNT = TAG + "RINGS";
    private static final String TAG_FACING = TAG + "FACING";
    private static final String TAG_ODD_SPEED = TAG + "ODD_SPEED";
    private static final String TAG_EVEN_SPEED = TAG + "EVEN_SPEED";
    private static final String TAG_ALTERNATE = TAG + "ALTERNATE";
    private static final String TAG_BARRIER_SPEED = TAG + "BARRIER_SPEED";
    private static final String TAG_BARRIER_OPACITY = TAG + "BARRIER_OPACITY";
    private static final String TAG_BARRIER_SCALE = TAG + "BARRIER_SCALE";
    private static final String TAG_BARRIER_MEMBRANE = TAG + "BARRIER_MEMBRANE";

    /**
     * Maximum extent of 16 rings (15 * 8 + 21 ~= 141 blocks) in any orientation.
     */
    private static final double RENDER_BOUNDS_RADIUS = 144.0;

    private int ringCount = 2;
    private int extendedFacingOrdinal = ExtendedFacing.DEFAULT.ordinal();
    private float oddRingSpeed = 1.0F;
    private float evenRingSpeed = 1.0F;
    private boolean alternateDirection = true;
    private float barrierSpeed = TST_MiracleTop_Exp.DEFAULT_BARRIER_SPEED;
    private float barrierOpacity = TST_MiracleTop_Exp.DEFAULT_BARRIER_OPACITY;
    private float barrierScale = TST_MiracleTop_Exp.DEFAULT_BARRIER_SCALE;
    private float barrierMembrane = TST_MiracleTop_Exp.DEFAULT_BARRIER_MEMBRANE;
    private AxisAlignedBB renderBoundingBox;

    @Override
    public boolean canUpdate() {
        return false;
    }

    /**
     * The casing and coil of the rings are drawn in the first pass, right behind the opaque terrain. The force field
     * and the glass wait for the second one, behind the translucent terrain: drawn any earlier, water would be
     * blended over them.
     */
    @Override
    public boolean shouldRenderInPass(int pass) {
        return pass == 0 || pass == 1;
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        if (renderBoundingBox == null) {
            renderBoundingBox = AxisAlignedBB.getBoundingBox(
                xCoord - RENDER_BOUNDS_RADIUS,
                yCoord - RENDER_BOUNDS_RADIUS,
                zCoord - RENDER_BOUNDS_RADIUS,
                xCoord + RENDER_BOUNDS_RADIUS + 1.0,
                yCoord + RENDER_BOUNDS_RADIUS + 1.0,
                zCoord + RENDER_BOUNDS_RADIUS + 1.0);
        }
        return renderBoundingBox;
    }

    @Override
    public double getMaxRenderDistanceSquared() {
        return Double.MAX_VALUE;
    }

    public int getRingCount() {
        return ringCount;
    }

    public ExtendedFacing getExtendedFacing() {
        ExtendedFacing[] values = ExtendedFacing.values();
        if (extendedFacingOrdinal < 0 || extendedFacingOrdinal >= values.length) {
            return ExtendedFacing.DEFAULT;
        }
        return values[extendedFacingOrdinal];
    }

    public float getOddRingSpeed() {
        return oddRingSpeed;
    }

    public float getEvenRingSpeed() {
        return evenRingSpeed;
    }

    public boolean isAlternateDirection() {
        return alternateDirection;
    }

    /** Turn of the force field per tick, in degrees. */
    public float getBarrierSpeed() {
        return barrierSpeed;
    }

    /** Share of the lattice's own alpha the force field is drawn with, 0 to 1. */
    public float getBarrierOpacity() {
        return barrierOpacity;
    }

    /** Size of the hexagons relative to the texture, 1 being as drawn. */
    public float getBarrierScale() {
        return barrierScale;
    }

    /** Alpha of the film between the lines of the lattice, 0 to 1. */
    public float getBarrierMembrane() {
        return barrierMembrane;
    }

    public void setRenderParameters(int ringCount, ExtendedFacing extendedFacing, float oddRingSpeed,
        float evenRingSpeed, boolean alternateDirection, float barrierSpeed, float barrierOpacity, float barrierScale,
        float barrierMembrane) {
        this.ringCount = Math.max(0, ringCount);
        this.extendedFacingOrdinal = extendedFacing != null ? extendedFacing.ordinal()
            : ExtendedFacing.DEFAULT.ordinal();
        this.oddRingSpeed = oddRingSpeed;
        this.evenRingSpeed = evenRingSpeed;
        this.alternateDirection = alternateDirection;
        this.barrierSpeed = barrierSpeed;
        this.barrierOpacity = barrierOpacity;
        this.barrierScale = barrierScale;
        this.barrierMembrane = barrierMembrane;
        markDirty();
        updateToClient();
    }

    public void updateToClient() {
        if (worldObj != null) {
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger(TAG_RING_COUNT, ringCount);
        compound.setInteger(TAG_FACING, extendedFacingOrdinal);
        compound.setFloat(TAG_ODD_SPEED, oddRingSpeed);
        compound.setFloat(TAG_EVEN_SPEED, evenRingSpeed);
        compound.setBoolean(TAG_ALTERNATE, alternateDirection);
        compound.setFloat(TAG_BARRIER_SPEED, barrierSpeed);
        compound.setFloat(TAG_BARRIER_OPACITY, barrierOpacity);
        compound.setFloat(TAG_BARRIER_SCALE, barrierScale);
        compound.setFloat(TAG_BARRIER_MEMBRANE, barrierMembrane);
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        ringCount = compound.getInteger(TAG_RING_COUNT);
        extendedFacingOrdinal = compound.getInteger(TAG_FACING);
        oddRingSpeed = compound.hasKey(TAG_ODD_SPEED) ? compound.getFloat(TAG_ODD_SPEED) : 1.0F;
        evenRingSpeed = compound.hasKey(TAG_EVEN_SPEED) ? compound.getFloat(TAG_EVEN_SPEED) : 1.0F;
        alternateDirection = !compound.hasKey(TAG_ALTERNATE) || compound.getBoolean(TAG_ALTERNATE);
        barrierSpeed = compound.hasKey(TAG_BARRIER_SPEED) ? compound.getFloat(TAG_BARRIER_SPEED)
            : TST_MiracleTop_Exp.DEFAULT_BARRIER_SPEED;
        barrierOpacity = compound.hasKey(TAG_BARRIER_OPACITY) ? compound.getFloat(TAG_BARRIER_OPACITY)
            : TST_MiracleTop_Exp.DEFAULT_BARRIER_OPACITY;
        barrierScale = compound.hasKey(TAG_BARRIER_SCALE) ? compound.getFloat(TAG_BARRIER_SCALE)
            : TST_MiracleTop_Exp.DEFAULT_BARRIER_SCALE;
        barrierMembrane = compound.hasKey(TAG_BARRIER_MEMBRANE) ? compound.getFloat(TAG_BARRIER_MEMBRANE)
            : TST_MiracleTop_Exp.DEFAULT_BARRIER_MEMBRANE;
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound compound = new NBTTagCompound();
        writeToNBT(compound);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 1, compound);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
        readFromNBT(pkt.func_148857_g());
    }
}
