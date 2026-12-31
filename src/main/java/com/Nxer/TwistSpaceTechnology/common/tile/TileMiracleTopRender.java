package com.Nxer.TwistSpaceTechnology.common.tile;

import static com.Nxer.TwistSpaceTechnology.config.Config.BarrierMembrane_RenderDefault_MiracleTop;
import static com.Nxer.TwistSpaceTechnology.config.Config.BarrierOpacity_RenderDefault_MiracleTop;
import static com.Nxer.TwistSpaceTechnology.config.Config.BarrierScale_RenderDefault_MiracleTop;
import static com.Nxer.TwistSpaceTechnology.config.Config.BarrierSpeed_RenderDefault_MiracleTop;
import static com.Nxer.TwistSpaceTechnology.config.Config.RingSpeed_RenderDefault_MiracleTop;
import static com.Nxer.TwistSpaceTechnology.config.Config.RingsAlternateDirection_RenderDefault_MiracleTop;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;

/**
 * TileEntity holding the parameters of the dynamic structure animation of GT_TileEntity_MiracleTop: of its first shape
 * the
 * rings, of its second the sails, their twists and the force field sphere.
 * Pure parameter holder; animation angles are derived client-side from GT animation ticks and the settings kept here.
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
    // The second shape.
    private static final String TAG_SECOND_FORM = TAG + "SECOND_FORM";
    private static final String TAG_SPHERE_SPEED = TAG + "SPHERE_SPEED";
    private static final String TAG_SPHERE_OPACITY = TAG + "SPHERE_OPACITY";
    private static final String TAG_SPHERE_SCALE = TAG + "SPHERE_SCALE";
    private static final String TAG_SPHERE_MEMBRANE = TAG + "SPHERE_MEMBRANE";
    private static final String TAG_SPHERE_RADIUS = TAG + "SPHERE_RADIUS";
    private static final String TAG_SAILS_TURNING = TAG + "SAILS_TURNING";
    private static final String TAG_SAILS_TURNING_SPEED = TAG + "SAILS_TURNING_SPEED";
    private static final String TAG_SAILS_TURNING_TILT = TAG + "SAILS_TURNING_TILT";
    private static final String TAG_SAILS_TURNING_AZIMUTH = TAG + "SAILS_TURNING_AZIMUTH";
    private static final String TAG_SAILS_TWISTING = TAG + "SAILS_TWISTING";
    private static final String TAG_SAILS_TWISTING_SPEED = TAG + "SAILS_TWISTING_SPEED";
    private static final String TAG_TWIST_RANDOM_WAIT = TAG + "TWIST_RANDOM_WAIT";
    private static final String TAG_TWIST_WAIT = TAG + "TWIST_WAIT";
    private static final String TAG_TWIST_LEAST_WAIT = TAG + "TWIST_LEAST_WAIT";
    private static final String TAG_TWIST_LONGEST_WAIT = TAG + "TWIST_LONGEST_WAIT";
    private static final String TAG_TWIST_START = TAG + "TWIST_START";
    private static final String TAG_TURN_START = TAG + "TURN_START";
    private static final String TAG_TURN_ANGLE = TAG + "TURN_ANGLE";
    private static final String TAG_HOST = TAG + "HOST";

    /**
     * Maximum extent of 16 rings (15 * 8 + 21 ~= 141 blocks) in any orientation.
     */
    private static final double RENDER_BOUNDS_RADIUS = 144.0;

    private int ringCount = 2;
    private int extendedFacingOrdinal = ExtendedFacing.DEFAULT.ordinal();
    // The settings of the first shape, as the config gives them until the machine hands its own over.
    private float oddRingSpeed = (float) RingSpeed_RenderDefault_MiracleTop;
    private float evenRingSpeed = (float) RingSpeed_RenderDefault_MiracleTop;
    private boolean alternateDirection = RingsAlternateDirection_RenderDefault_MiracleTop;
    private float barrierSpeed = (float) BarrierSpeed_RenderDefault_MiracleTop;
    private float barrierOpacity = BarrierOpacity_RenderDefault_MiracleTop / 100F;
    private float barrierScale = BarrierScale_RenderDefault_MiracleTop / 100F;
    private float barrierMembrane = BarrierMembrane_RenderDefault_MiracleTop / 100F;
    /** Whether this carrier draws the second shape. Then the rings have no say in what is drawn. */
    private boolean secondForm = false;
    private float sphereFieldSpeed;
    private float sphereFieldOpacity = 1F;
    private float sphereFieldScale = 1F;
    private float sphereFieldMembrane;
    private float sphereRadius = 3.5F;
    private boolean sailsTurning;
    private float sailsTurningSpeed;
    private float sailsTurningTilt;
    private float sailsTurningAzimuth;
    private boolean sailsTwisting;
    private float sailsTwistingSpeed = 2F;
    private boolean twistRandomWait = true;
    private int twistWait, twistLeastWait, twistLongestWait;
    /** World tick the sequence of twists runs from, as the machine set it. */
    private long twistStartTick;
    /** World tick the turn of the whole counts on from, as the machine set it. */
    private long turnStartTick;
    /** How far the whole had turned at that tick, in degrees; where it stands while it is not turning. */
    private float sailsTurnAngle;
    /** Where the controller the carrier belongs to stands, once the machine has said so: x, y and z. */
    private int[] host = null;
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

    // region First shape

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
        this.secondForm = false;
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

    // endregion

    // region Second shape

    /** Whether this carrier draws the second shape, the eight sails, rather than the rings. */
    public boolean isSecondForm() {
        return secondForm;
    }

    /** Turn of the force field sphere per tick, in degrees. */
    public float getSphereFieldSpeed() {
        return sphereFieldSpeed;
    }

    /** Share of the lattice's own alpha the sphere is drawn with, 0 to 1. */
    public float getSphereFieldOpacity() {
        return sphereFieldOpacity;
    }

    /** Size of the hexagons of the sphere relative to the texture, 1 being as drawn. */
    public float getSphereFieldScale() {
        return sphereFieldScale;
    }

    /** Alpha of the film between the lines of the sphere's lattice, 0 to 1. */
    public float getSphereFieldMembrane() {
        return sphereFieldMembrane;
    }

    /** Radius of the sphere, in blocks. */
    public float getSphereRadius() {
        return sphereRadius;
    }

    public boolean isSailsTurning() {
        return sailsTurning;
    }

    /** Turn of the whole of the sails per tick, in degrees. */
    public float getSailsTurningSpeed() {
        return sailsTurningSpeed;
    }

    /** How far the axis the whole turns about leans from straight up, in degrees. */
    public float getSailsTurningTilt() {
        return sailsTurningTilt;
    }

    /** Where the axis the whole turns about leans to, in degrees: 0 south, 90 west, 180 north, 270 east. */
    public float getSailsTurningAzimuth() {
        return sailsTurningAzimuth;
    }

    public boolean isSailsTwisting() {
        return sailsTwisting;
    }

    /** Turn of a twist per tick, in degrees. */
    public float getSailsTwistingSpeed() {
        return sailsTwistingSpeed;
    }

    /** Whether twists wait a length drawn from a range, as against the one fixed length. */
    public boolean isTwistRandomWait() {
        return twistRandomWait;
    }

    public int getTwistWait() {
        return twistWait;
    }

    public int getTwistLeastWait() {
        return twistLeastWait;
    }

    public int getTwistLongestWait() {
        return twistLongestWait;
    }

    /** World tick the sequence of twists runs from; the angles worked out from it are the same on every client. */
    public long getTwistStartTick() {
        return twistStartTick;
    }

    /** World tick the turn of the whole runs from; how far it has turned is worked out from it, the same everywhere. */
    public long getTurnStartTick() {
        return turnStartTick;
    }

    /**
     * How far the whole had turned at the tick its turn counts on from, in degrees; where it stands while switched off.
     */
    public float getSailsTurnAngle() {
        return sailsTurnAngle;
    }

    public void setSecondFormParameters(ExtendedFacing extendedFacing, float sphereFieldSpeed, float sphereFieldOpacity,
        float sphereFieldScale, float sphereFieldMembrane, float sphereRadius, boolean sailsTurning,
        float sailsTurningSpeed, float sailsTurningTilt, float sailsTurningAzimuth, boolean sailsTwisting,
        float sailsTwistingSpeed, boolean twistRandomWait, int twistWait, int twistLeastWait, int twistLongestWait,
        long twistStartTick, long turnStartTick, float sailsTurnAngle) {
        // The carrier of the second shape faces one fixed way; the facing is kept so that the block has one to go by.
        this.secondForm = true;
        this.ringCount = 0;
        this.extendedFacingOrdinal = extendedFacing != null ? extendedFacing.ordinal()
            : ExtendedFacing.DEFAULT.ordinal();
        this.sphereFieldSpeed = sphereFieldSpeed;
        this.sphereFieldOpacity = sphereFieldOpacity;
        this.sphereFieldScale = sphereFieldScale;
        this.sphereFieldMembrane = sphereFieldMembrane;
        this.sphereRadius = sphereRadius;
        this.sailsTurning = sailsTurning;
        this.sailsTurningSpeed = sailsTurningSpeed;
        this.sailsTurningTilt = sailsTurningTilt;
        this.sailsTurningAzimuth = sailsTurningAzimuth;
        this.sailsTwisting = sailsTwisting;
        this.sailsTwistingSpeed = sailsTwistingSpeed;
        this.twistRandomWait = twistRandomWait;
        this.twistWait = twistWait;
        this.twistLeastWait = twistLeastWait;
        this.twistLongestWait = twistLongestWait;
        this.twistStartTick = twistStartTick;
        this.turnStartTick = turnStartTick;
        this.sailsTurnAngle = sailsTurnAngle;
        markDirty();
        updateToClient();
    }

    // endregion

    // region Host

    /**
     * The controller the carrier belongs to. The machine names itself whenever it hands over its parameters; the
     * carrier needs the place for when it is taken from outside the machine, see
     * {@link com.Nxer.TwistSpaceTechnology.common.block.BlockMiracleTopRender#breakBlock}.
     */
    public void setHost(int x, int y, int z) {
        this.host = new int[] { x, y, z };
        markDirty();
    }

    /** Whether the machine has named itself to this carrier. */
    public boolean hasHost() {
        return host != null && host.length == 3;
    }

    public int getHostX() {
        return host[0];
    }

    public int getHostY() {
        return host[1];
    }

    public int getHostZ() {
        return host[2];
    }

    // endregion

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
        compound.setBoolean(TAG_SECOND_FORM, secondForm);
        compound.setFloat(TAG_SPHERE_SPEED, sphereFieldSpeed);
        compound.setFloat(TAG_SPHERE_OPACITY, sphereFieldOpacity);
        compound.setFloat(TAG_SPHERE_SCALE, sphereFieldScale);
        compound.setFloat(TAG_SPHERE_MEMBRANE, sphereFieldMembrane);
        compound.setFloat(TAG_SPHERE_RADIUS, sphereRadius);
        compound.setBoolean(TAG_SAILS_TURNING, sailsTurning);
        compound.setFloat(TAG_SAILS_TURNING_SPEED, sailsTurningSpeed);
        compound.setFloat(TAG_SAILS_TURNING_TILT, sailsTurningTilt);
        compound.setFloat(TAG_SAILS_TURNING_AZIMUTH, sailsTurningAzimuth);
        compound.setBoolean(TAG_SAILS_TWISTING, sailsTwisting);
        compound.setFloat(TAG_SAILS_TWISTING_SPEED, sailsTwistingSpeed);
        compound.setBoolean(TAG_TWIST_RANDOM_WAIT, twistRandomWait);
        compound.setInteger(TAG_TWIST_WAIT, twistWait);
        compound.setInteger(TAG_TWIST_LEAST_WAIT, twistLeastWait);
        compound.setInteger(TAG_TWIST_LONGEST_WAIT, twistLongestWait);
        compound.setLong(TAG_TWIST_START, twistStartTick);
        compound.setLong(TAG_TURN_START, turnStartTick);
        compound.setFloat(TAG_TURN_ANGLE, sailsTurnAngle);
        if (host != null) compound.setIntArray(TAG_HOST, host);
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        ringCount = compound.getInteger(TAG_RING_COUNT);
        extendedFacingOrdinal = compound.getInteger(TAG_FACING);
        // A carrier saved before a setting of the rings existed starts with the one the config gives, as its machine
        // does.
        oddRingSpeed = compound.hasKey(TAG_ODD_SPEED) ? compound.getFloat(TAG_ODD_SPEED)
            : (float) RingSpeed_RenderDefault_MiracleTop;
        evenRingSpeed = compound.hasKey(TAG_EVEN_SPEED) ? compound.getFloat(TAG_EVEN_SPEED)
            : (float) RingSpeed_RenderDefault_MiracleTop;
        alternateDirection = compound.hasKey(TAG_ALTERNATE) ? compound.getBoolean(TAG_ALTERNATE)
            : RingsAlternateDirection_RenderDefault_MiracleTop;
        barrierSpeed = compound.hasKey(TAG_BARRIER_SPEED) ? compound.getFloat(TAG_BARRIER_SPEED)
            : (float) BarrierSpeed_RenderDefault_MiracleTop;
        barrierOpacity = compound.hasKey(TAG_BARRIER_OPACITY) ? compound.getFloat(TAG_BARRIER_OPACITY)
            : BarrierOpacity_RenderDefault_MiracleTop / 100F;
        barrierScale = compound.hasKey(TAG_BARRIER_SCALE) ? compound.getFloat(TAG_BARRIER_SCALE)
            : BarrierScale_RenderDefault_MiracleTop / 100F;
        barrierMembrane = compound.hasKey(TAG_BARRIER_MEMBRANE) ? compound.getFloat(TAG_BARRIER_MEMBRANE)
            : BarrierMembrane_RenderDefault_MiracleTop / 100F;
        secondForm = compound.getBoolean(TAG_SECOND_FORM);
        // A carrier saved before the second shape had settings stands in for the first, which has no use for them.
        sphereFieldSpeed = compound.getFloat(TAG_SPHERE_SPEED);
        sphereFieldOpacity = compound.hasKey(TAG_SPHERE_OPACITY) ? compound.getFloat(TAG_SPHERE_OPACITY) : 1F;
        sphereFieldScale = compound.hasKey(TAG_SPHERE_SCALE) ? compound.getFloat(TAG_SPHERE_SCALE) : 1F;
        sphereFieldMembrane = compound.getFloat(TAG_SPHERE_MEMBRANE);
        sphereRadius = compound.hasKey(TAG_SPHERE_RADIUS) ? compound.getFloat(TAG_SPHERE_RADIUS) : 3.5F;
        sailsTurning = compound.getBoolean(TAG_SAILS_TURNING);
        sailsTurningSpeed = compound.getFloat(TAG_SAILS_TURNING_SPEED);
        sailsTurningTilt = compound.getFloat(TAG_SAILS_TURNING_TILT);
        sailsTurningAzimuth = compound.getFloat(TAG_SAILS_TURNING_AZIMUTH);
        sailsTwisting = compound.getBoolean(TAG_SAILS_TWISTING);
        sailsTwistingSpeed = compound.hasKey(TAG_SAILS_TWISTING_SPEED) ? compound.getFloat(TAG_SAILS_TWISTING_SPEED)
            : 2F;
        twistRandomWait = !compound.hasKey(TAG_TWIST_RANDOM_WAIT) || compound.getBoolean(TAG_TWIST_RANDOM_WAIT);
        twistWait = compound.getInteger(TAG_TWIST_WAIT);
        twistLeastWait = compound.getInteger(TAG_TWIST_LEAST_WAIT);
        twistLongestWait = compound.getInteger(TAG_TWIST_LONGEST_WAIT);
        twistStartTick = compound.getLong(TAG_TWIST_START);
        turnStartTick = compound.getLong(TAG_TURN_START);
        sailsTurnAngle = compound.getFloat(TAG_TURN_ANGLE);
        // A carrier saved before it was told its controller stands without one until the machine speaks to it again.
        int[] savedHost = compound.hasKey(TAG_HOST) ? compound.getIntArray(TAG_HOST) : null;
        host = savedHost != null && savedHost.length == 3 ? savedHost : null;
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
