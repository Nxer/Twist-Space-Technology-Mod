package com.Nxer.TwistSpaceTechnology.common.tile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;

/**
 * What {@link TileMiracleTopRender} is told survives being saved and loaded, the way a chunk going unloaded and
 * coming back saves and loads it: where its controller stands, which the carrier needs on the day something from
 * outside the machine takes it, and the settings of the second shape down to the tick its twists run from, which every
 * client works the same twists out from.
 *
 * <p>
 * Every value handed over here is unlike the one the tile starts with, so that a value left at its start cannot pass
 * for one that was handed over, whichever link of the chain dropped it.
 */
class TileMiracleTopRenderTest {

    private static final ExtendedFacing FACING = ExtendedFacing.UP_CLOCKWISE_VERTICAL;

    // The force field sphere.
    private static final float SPHERE_SPEED = 0.75F, SPHERE_OPACITY = 0.5F, SPHERE_SCALE = 1.25F;
    private static final float SPHERE_MEMBRANE = 0.1F, RADIUS = 6.5F;
    // The turn of the whole, and how far it had turned where its turn counts on from.
    private static final float TURN_SPEED = 1.5F, TILT = 30F, AZIMUTH = 270F, TURN_ANGLE = 212.5F;
    // The twists, and the ticks each of the two sequences runs from: unlike each other, so they cannot change places.
    private static final float TWIST_SPEED = 4F;
    private static final int WAIT = 300, LEAST = 120, LONGEST = 450;
    private static final long START = 987654321L, TURN_START = 123456789L;

    private static final int HOST_X = -7, HOST_Y = 43, HOST_Z = 201;

    @BeforeAll
    static void nameTheCarrierForSaving() {
        // Vanilla refuses to save a tile entity of a class it has no name for. The mod gives it one when it starts.
        TileEntity.addMapping(TileMiracleTopRender.class, "test.miracle_top_render");
    }

    @Test
    void thePlaceOfTheControllerSurvivesBeingSavedAndLoaded() {
        TileMiracleTopRender told = new TileMiracleTopRender();
        told.setHost(HOST_X, HOST_Y, HOST_Z);

        TileMiracleTopRender loaded = savedAndLoaded(told);

        assertTrue(loaded.hasHost());
        assertEquals(HOST_X, loaded.getHostX());
        assertEquals(HOST_Y, loaded.getHostY());
        assertEquals(HOST_Z, loaded.getHostZ());
    }

    @Test
    void aCarrierTheMachineHasNotSpokenToHasNoController() {
        assertFalse(new TileMiracleTopRender().hasHost());
        // A carrier saved before the machine named itself to it loads just as nameless, and does not point anywhere.
        assertFalse(savedAndLoaded(new TileMiracleTopRender()).hasHost());
    }

    @Test
    void theSettingsOfTheSecondShapeSurviveBeingSavedAndLoaded() {
        TileMiracleTopRender loaded = savedAndLoaded(carrierOfTheSecondShape());

        assertTrue(loaded.isSecondForm());
        assertEquals(FACING, loaded.getExtendedFacing());
        assertEquals(SPHERE_SPEED, loaded.getSphereFieldSpeed());
        assertEquals(SPHERE_OPACITY, loaded.getSphereFieldOpacity());
        assertEquals(SPHERE_SCALE, loaded.getSphereFieldScale());
        assertEquals(SPHERE_MEMBRANE, loaded.getSphereFieldMembrane());
        assertEquals(RADIUS, loaded.getSphereRadius());
        assertTrue(loaded.isSailsTurning());
        assertEquals(TURN_SPEED, loaded.getSailsTurningSpeed());
        assertEquals(TILT, loaded.getSailsTurningTilt());
        assertEquals(AZIMUTH, loaded.getSailsTurningAzimuth());
        assertTrue(loaded.isSailsTwisting());
        assertEquals(TWIST_SPEED, loaded.getSailsTwistingSpeed());
        assertFalse(loaded.isTwistRandomWait());
        assertEquals(WAIT, loaded.getTwistWait());
        assertEquals(LEAST, loaded.getTwistLeastWait());
        assertEquals(LONGEST, loaded.getTwistLongestWait());
        assertEquals(START, loaded.getTwistStartTick());
        assertEquals(TURN_START, loaded.getTurnStartTick());
        assertEquals(TURN_ANGLE, loaded.getSailsTurnAngle());
    }

    @Test
    void aCarrierHandedTheFirstShapeStopsDrawingTheSecond() {
        TileMiracleTopRender carrier = carrierOfTheSecondShape();
        carrier.setRenderParameters(5, FACING, 1F, 2F, true, 0.5F, 1F, 1F, 0.2F);

        assertFalse(carrier.isSecondForm());
        assertEquals(5, carrier.getRingCount());
        // And stays that way over a save.
        assertFalse(savedAndLoaded(carrier).isSecondForm());
    }

    private static TileMiracleTopRender carrierOfTheSecondShape() {
        TileMiracleTopRender carrier = new TileMiracleTopRender();
        carrier.setSecondFormParameters(
            FACING,
            SPHERE_SPEED,
            SPHERE_OPACITY,
            SPHERE_SCALE,
            SPHERE_MEMBRANE,
            RADIUS,
            true,
            TURN_SPEED,
            TILT,
            AZIMUTH,
            true,
            TWIST_SPEED,
            false,
            WAIT,
            LEAST,
            LONGEST,
            START,
            TURN_START,
            TURN_ANGLE);
        return carrier;
    }

    private static TileMiracleTopRender savedAndLoaded(TileMiracleTopRender carrier) {
        NBTTagCompound saved = new NBTTagCompound();
        carrier.writeToNBT(saved);
        TileMiracleTopRender loaded = new TileMiracleTopRender();
        loaded.readFromNBT(saved);
        return loaded;
    }
}
