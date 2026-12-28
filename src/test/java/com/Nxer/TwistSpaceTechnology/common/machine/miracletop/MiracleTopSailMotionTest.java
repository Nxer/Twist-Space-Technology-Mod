package com.Nxer.TwistSpaceTechnology.common.machine.miracletop;

import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.NO_SIDE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.SPHERE_DIVISIONS_LEAST;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.SPHERE_DIVISIONS_MOST;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.drawnTurn;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.settlingTurn;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.sightEntersSphere;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.sphereCorner;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.sphereDivisions;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.sphereHexes;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.sphereNode;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.spherePatchCorner;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.spherePatchCount;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.spherePatchLatticeCorner;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.sphereTexture;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.sphereVertices;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.turnDegrees;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.SAILS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.sailOffset;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion.TurnSettling;

/**
 * How the sails of the second shape of the Miracle Top (Experimental) move, as {@link MiracleTopSailMotion} works it
 * out: where the whole turns to, which sails a twist takes along, that a twist done puts every sail exactly where one
 * stands, and how the sequence of twists runs.
 *
 * <p>
 * What is expected here comes by other ways than the code under test. The matrices are built with JOML's own
 * rotations, the sails are the real cells of {@link MiracleTopSecondFormLiteral}, and the sequence is held to what it
 * has to keep to rather than to particular numbers: the draws that pick a twist have nothing to be compared with but
 * themselves.
 *
 * <p>
 * Cells are named from the middle of the bubble the way the literal draws the shape, controller on top looking up:
 * {@code x} to its right, {@code y} up, {@code z} south.
 */
class MiracleTopSailMotionTest {

    private static final float EPSILON = 1E-4F;
    private static final char BLANK = ' ';

    // region Helpers

    /** Middle of a cell of a sail, counted from the middle of the bubble, for a controller facing up. */
    private static float[] stands(int sail, int a, int b, int c) {
        int[] offsets = sailOffset(sail);
        // The controller is five cells above the middle. Right is +x, back is straight down, and b runs south.
        return new float[] { a - offsets[0], 5 - (c - offsets[2]), b - offsets[1] };
    }

    private static long cell(int x, int y, int z) {
        return ((long) (x + 64) << 14) | ((long) (y + 64) << 7) | (long) (z + 64);
    }

    private static int[] xyz(long cell) {
        return new int[] { (int) (cell >> 14) - 64, ((int) ((cell >> 7) & 127)) - 64, (int) (cell & 127) - 64 };
    }

    /** Every block of a sail with the cell it stands in. */
    private static Map<Long, Character> blocksOf(int sail) {
        Map<Long, Character> blocks = new HashMap<>();
        String[][] shape = SAILS[sail];
        for (int b = 0; b < shape.length; b++) {
            for (int c = 0; c < shape[b].length; c++) {
                for (int a = 0; a < shape[b][c].length(); a++) {
                    char symbol = shape[b][c].charAt(a);
                    if (symbol != BLANK) {
                        float[] at = stands(sail, a, b, c);
                        blocks.put(cell(Math.round(at[0]), Math.round(at[1]), Math.round(at[2])), symbol);
                    }
                }
            }
        }
        return blocks;
    }

    /**
     * The blocks of a sail after {@code pose} of {@link MiracleTopSailMotion} has carried them. A pose works on the
     * frame the mesh is baked in, where the min corner of the carrier is the origin and its middle {@code (0.5, 0.5,
     * 0.5)}; cells are named from that middle here.
     */
    private static Map<Long, Character> carriedByPose(Map<Long, Character> blocks, Matrix4f pose) {
        Map<Long, Character> moved = new HashMap<>();
        for (Map.Entry<Long, Character> block : blocks.entrySet()) {
            int[] at = xyz(block.getKey());
            Vector3f to = pose.transformPosition(at[0] + 0.5F, at[1] + 0.5F, at[2] + 0.5F, new Vector3f());
            moved
                .put(cell(Math.round(to.x - 0.5F), Math.round(to.y - 0.5F), Math.round(to.z - 0.5F)), block.getValue());
        }
        return moved;
    }

    private static void assertSameMatrix(Matrix4f expected, Matrix4f actual) {
        float[] e = new float[16], a = new float[16];
        expected.get(e);
        actual.get(a);
        for (int i = 0; i < 16; i++) {
            assertEquals(e[i], a[i], EPSILON, "element " + i);
        }
    }

    private static void assertOtherMatrix(Matrix4f expected, Matrix4f actual, String message) {
        float[] e = new float[16], a = new float[16];
        expected.get(e);
        actual.get(a);
        for (int i = 0; i < 16; i++) {
            if (Math.abs(e[i] - a[i]) > EPSILON) return;
        }
        fail(message + ": the matrices are the same");
    }

    private static float rad(float degrees) {
        return (float) Math.toRadians(degrees);
    }

    /** Unit vector along the axis of a half, as the literal draws the shape: +x, +y or +z. */
    private static Vector3f axisOf(int side) {
        return switch (side >> 1) {
            case 0 -> new Vector3f(1F, 0F, 0F);
            case 1 -> new Vector3f(0F, 1F, 0F);
            default -> new Vector3f(0F, 0F, 1F);
        };
    }

    private static Vector3f corner(float[] mesh, int at) {
        return new Vector3f(mesh[at], mesh[at + 1], mesh[at + 2]);
    }

    // endregion

    // region The axis the whole turns about

    @Test
    void theAxisStandsStraightUpHoweverTheAzimuthReads() {
        for (float azimuth : new float[] { 0F, 17F, 90F, 180F, 271.5F, 359F }) {
            Vector3f axis = MiracleTopSailMotion.turnAxis(0F, azimuth, new Vector3f());
            assertEquals(0F, axis.x, EPSILON, "x, azimuth " + azimuth);
            assertEquals(1F, axis.y, EPSILON, "y, azimuth " + azimuth);
            assertEquals(0F, axis.z, EPSILON, "z, azimuth " + azimuth);
        }
        Vector3f down = MiracleTopSailMotion.turnAxis(180F, 45F, new Vector3f());
        assertEquals(0F, down.x, EPSILON);
        assertEquals(-1F, down.y, EPSILON);
        assertEquals(0F, down.z, EPSILON);
    }

    @Test
    void aLeaningAxisPointsWhereTheCompassSays() {
        // Leaning all the way: the axis lies south, west, north or east, as a compass reads in Minecraft.
        for (float[] read : new float[][] { { 0F, 0F, 0F, 1F }, { 90F, -1F, 0F, 0F }, { 180F, 0F, 0F, -1F },
            { 270F, 1F, 0F, 0F } }) {
            Vector3f axis = MiracleTopSailMotion.turnAxis(90F, read[0], new Vector3f());
            assertEquals(read[1], axis.x, EPSILON, "x, azimuth " + read[0]);
            assertEquals(read[2], axis.y, EPSILON, "y, azimuth " + read[0]);
            assertEquals(read[3], axis.z, EPSILON, "z, azimuth " + read[0]);
        }
        // Half-way: as much towards where it leans as upwards.
        float half = (float) Math.sqrt(0.5F);
        Vector3f diagonal = MiracleTopSailMotion.turnAxis(45F, 0F, new Vector3f());
        assertEquals(0F, diagonal.x, EPSILON);
        assertEquals(half, diagonal.y, EPSILON);
        assertEquals(half, diagonal.z, EPSILON);
    }

    @Test
    void aLeaningAxisIsOneCellLong() {
        for (int tilt = 0; tilt <= 180; tilt += 15) {
            for (int azimuth = 0; azimuth < 360; azimuth += 20) {
                Vector3f axis = MiracleTopSailMotion.turnAxis(tilt, azimuth, new Vector3f());
                assertEquals(1F, axis.length(), EPSILON, "tilt " + tilt + ", azimuth " + azimuth);
            }
        }
    }

    // endregion

    // region Where a sail stands

    @Test
    void theMiddleOfTheCarrierStaysWhereItIs() {
        for (int side = NO_SIDE; side < 6; side++) {
            for (int sail = 0; sail < 8; sail++) {
                Vector3f middle = MiracleTopSailMotion
                    .pose(3F, -7F, 11F, 33F, 210F, 47F, side, -71F, sail, new Matrix4f())
                    .transformPosition(0.5F, 0.5F, 0.5F, new Vector3f());
                assertEquals(3.5F, middle.x, EPSILON);
                assertEquals(-6.5F, middle.y, EPSILON);
                assertEquals(11.5F, middle.z, EPSILON);
            }
        }
    }

    @Test
    void withTheAxisStraightUpTheWholeTurnsAboutY() {
        Matrix4f pose = MiracleTopSailMotion.pose(3F, -7F, 11F, 0F, 999F, 30F, NO_SIDE, 0F, 0, new Matrix4f());
        // Built from matrices that each do one thing: to the middle of the carrier, turned about +y, back again.
        Matrix4f expected = new Matrix4f().translation(3.5F, -6.5F, 11.5F)
            .mul(new Matrix4f().rotationY(rad(30F)))
            .mul(new Matrix4f().translation(-0.5F, -0.5F, -0.5F));
        assertSameMatrix(expected, pose);
    }

    @Test
    void withTheAxisPointingSouthTheWholeTurnsAboutZ() {
        Matrix4f pose = MiracleTopSailMotion.pose(0F, 0F, 0F, 90F, 0F, -20F, NO_SIDE, 0F, 0, new Matrix4f());
        // South is +z: a turn about the axis leaning south is a turn about +z.
        Matrix4f expected = new Matrix4f().translation(0.5F, 0.5F, 0.5F)
            .mul(new Matrix4f().rotationZ(rad(-20F)))
            .mul(new Matrix4f().translation(-0.5F, -0.5F, -0.5F));
        assertSameMatrix(expected, pose);
    }

    @Test
    void withTheAxisPointingWestTheWholeTurnsAboutXTheOtherWay() {
        // West is -x: a turn about the axis leaning west is a turn about +x the other way round.
        Matrix4f pose = MiracleTopSailMotion.pose(0F, 0F, 0F, 90F, 90F, 75F, NO_SIDE, 0F, 0, new Matrix4f());
        Matrix4f expected = new Matrix4f().translation(0.5F, 0.5F, 0.5F)
            .mul(new Matrix4f().rotationX(rad(-75F)))
            .mul(new Matrix4f().translation(-0.5F, -0.5F, -0.5F));
        assertSameMatrix(expected, pose);
    }

    @Test
    void theWholeTurnsTheWayItSays() {
        // A quarter turn the positive way about +y takes what lay to the east to where the north was, as a rotation
        // by +90° about +y does: x' = x cos + z sin, z' = -x sin + z cos.
        Vector3f east = MiracleTopSailMotion.pose(0F, 0F, 0F, 0F, 0F, 90F, NO_SIDE, 0F, 0, new Matrix4f())
            .transformPosition(1.5F, 0.5F, 0.5F, new Vector3f());
        assertEquals(0.5F, east.x, EPSILON);
        assertEquals(0.5F, east.y, EPSILON);
        assertEquals(-0.5F, east.z, EPSILON);
        Vector3f theOtherWay = MiracleTopSailMotion.pose(0F, 0F, 0F, 0F, 0F, -90F, NO_SIDE, 0F, 0, new Matrix4f())
            .transformPosition(1.5F, 0.5F, 0.5F, new Vector3f());
        assertEquals(0.5F, theOtherWay.x, EPSILON);
        assertEquals(0.5F, theOtherWay.y, EPSILON);
        assertEquals(1.5F, theOtherWay.z, EPSILON);
    }

    @Test
    void aTwistTakesTheFourSailsOfItsHalfAndLeavesTheOtherFour() {
        for (int side = 0; side < 6; side++) {
            int taken = 0;
            for (int sail = 0; sail < 8; sail++) {
                // Read from the cells of the sail itself: on which side of the middle it lies along the axis.
                int sign = 0;
                for (long cell : blocksOf(sail).keySet()) {
                    int sideOfCell = Integer.signum(xyz(cell)[side >> 1]);
                    assertTrue(sign == 0 || sign == sideOfCell, "sail " + sail + " straddles the middle");
                    sign = sideOfCell;
                }
                boolean on = sign == ((side & 1) == 0 ? 1 : -1);
                assertEquals(on, MiracleTopSailMotion.sailLiesOn(sail, side), "sail " + sail + ", half " + side);
                if (on) taken++;
                // A sail off the half stands as the whole makes it stand, twist or no twist.
                Matrix4f plain = MiracleTopSailMotion
                    .pose(0F, 0F, 0F, 20F, 200F, 37F, NO_SIDE, 0F, sail, new Matrix4f());
                Matrix4f twisted = MiracleTopSailMotion
                    .pose(0F, 0F, 0F, 20F, 200F, 37F, side, 40F, sail, new Matrix4f());
                if (on) {
                    assertOtherMatrix(plain, twisted, "sail " + sail + " on half " + side);
                } else {
                    assertSameMatrix(plain, twisted);
                }
            }
            assertEquals(4, taken, "sails on half " + side);
        }
    }

    @Test
    void aTwistIsTheCubesOwnWhicheverWayTheWholeWasTurned() {
        // The whole is turned about a leaning axis, then one half twists. Undo the turn of the whole on what came
        // out, cell by cell: a sail of the half has then been turned by the half's own twist about the cube's own
        // axis, and a sail off the half is where it was. Had the half been cut along the axis of the world, after the
        // turn of the whole, that would not be so. Worked in floats throughout: a turn by 37° leaves a cell nowhere
        // to be rounded to.
        float tilt = 30F, azimuth = 45F, turn = 37F, twist = 40F;
        for (int side = 0; side < 6; side++) {
            Vector3f leaning = MiracleTopSailMotion.turnAxis(tilt, azimuth, new Vector3f());
            Matrix4f turnUndone = new Matrix4f().rotation(-rad(turn), leaning);
            Matrix4f halfTurned = new Matrix4f().rotation(rad(twist), axisOf(side));
            for (int sail = 0; sail < 8; sail++) {
                boolean on = MiracleTopSailMotion.sailLiesOn(sail, side);
                Matrix4f pose = MiracleTopSailMotion
                    .pose(0F, 0F, 0F, tilt, azimuth, turn, side, twist, sail, new Matrix4f());
                for (long cell : blocksOf(sail).keySet()) {
                    int[] at = xyz(cell);
                    Vector3f seen = pose.transformPosition(at[0] + 0.5F, at[1] + 0.5F, at[2] + 0.5F, new Vector3f())
                        .sub(0.5F, 0.5F, 0.5F);
                    Vector3f expected = on ? halfTurned.transformPosition(at[0], at[1], at[2], new Vector3f())
                        : new Vector3f(at[0], at[1], at[2]);
                    Vector3f got = turnUndone.transformPosition(seen, new Vector3f());
                    assertEquals(expected.x, got.x, 1E-3F, "x of sail " + sail + ", half " + side);
                    assertEquals(expected.y, got.y, 1E-3F, "y of sail " + sail + ", half " + side);
                    assertEquals(expected.z, got.z, 1E-3F, "z of sail " + sail + ", half " + side);
                }
            }
        }
    }

    @Test
    void aTwistDonePutsEverySailExactlyWhereAnotherStands() {
        List<Map<Long, Character>> sails = new ArrayList<>();
        for (int sail = 0; sail < 8; sail++) {
            sails.add(blocksOf(sail));
        }
        for (int side = 0; side < 6; side++) {
            for (float angle : new float[] { 90F, -90F, 180F }) {
                for (int sail = 0; sail < 8; sail++) {
                    Map<Long, Character> moved = carriedByPose(
                        sails.get(sail),
                        MiracleTopSailMotion.pose(0F, 0F, 0F, 0F, 0F, 0F, side, angle, sail, new Matrix4f()));
                    int standingOn = 0;
                    for (Map<Long, Character> other : sails) {
                        if (other.equals(moved)) standingOn++;
                    }
                    assertEquals(1, standingOn, "sail " + sail + " turned " + angle + " about half " + side);
                }
            }
        }
    }

    // endregion

    // region The sequence of twists

    @Test
    void theSameMomentShowsTheSameTwistToEveryone() {
        MiracleTopSailMotion.TwistSettings settings = new MiracleTopSailMotion.TwistSettings(2F, true, 200, 100, 400);
        MiracleTopSailMotion.Twists mine = new MiracleTopSailMotion.Twists(),
            theirs = new MiracleTopSailMotion.Twists();
        for (long tick = 0; tick < 5000; tick += 7) {
            for (float partial : new float[] { 0F, 0.3F, 0.999F }) {
                MiracleTopSailMotion.at(mine, settings, 0L, tick, partial);
                MiracleTopSailMotion.at(theirs, settings, 0L, tick, partial);
                assertEquals(theirs.side(), mine.side(), "tick " + tick);
                assertEquals(theirs.angle(), mine.angle(), EPSILON, "tick " + tick);
            }
        }
    }

    @Test
    void aFixedWaitRunsFromTheEndOfOneTwistToTheStartOfTheNext() {
        float speed = 10F;
        long wait = 100L, begun = 1000L;
        MiracleTopSailMotion.TwistSettings settings = new MiracleTopSailMotion.TwistSettings(speed, false, 100, 0, 0);
        MiracleTopSailMotion.Twists twists = new MiracleTopSailMotion.Twists();
        long first = (long) (Math.abs(MiracleTopSailMotion.angleOf(1)) / speed);
        long start = begun + wait, done = start + first;
        MiracleTopSailMotion.at(twists, settings, begun, start - 1, 0.999F);
        assertEquals(NO_SIDE, twists.side(), "still waiting");
        assertEquals(0, twists.turn(), "nothing has come yet");
        MiracleTopSailMotion.at(twists, settings, begun, start, 0F);
        assertEquals(MiracleTopSailMotion.sideOf(1), twists.side(), "the first twist begins");
        assertEquals(0F, twists.angle(), EPSILON, "the first twist begins from nothing");
        MiracleTopSailMotion.at(twists, settings, begun, done - 1, 0.999F);
        assertEquals(MiracleTopSailMotion.sideOf(1), twists.side(), "the first twist still going");
        MiracleTopSailMotion.at(twists, settings, begun, done, 0F);
        assertEquals(NO_SIDE, twists.side(), "the first twist is done");
        MiracleTopSailMotion.at(twists, settings, begun, done + wait - 1, 0.999F);
        assertEquals(NO_SIDE, twists.side(), "waiting for the second");
        MiracleTopSailMotion.at(twists, settings, begun, done + wait, 0F);
        assertEquals(MiracleTopSailMotion.sideOf(2), twists.side(), "the second twist begins");
        assertEquals(2, twists.turn());
    }

    @Test
    void aRandomWaitKeepsBetweenItsBounds() {
        MiracleTopSailMotion.TwistSettings settings = new MiracleTopSailMotion.TwistSettings(2F, true, 999, 5, 9);
        Set<Integer> seen = new HashSet<>();
        for (int turn = 1; turn <= 500; turn++) {
            int wait = MiracleTopSailMotion.wait(settings, turn);
            assertTrue(wait >= 5 && wait <= 9, "wait " + wait + " before twist " + turn);
            seen.add(wait);
        }
        Set<Integer> everyWait = new HashSet<>();
        for (int length = 5; length <= 9; length++) {
            everyWait.add(length);
        }
        assertEquals(everyWait, seen, "every length of wait comes up");
        // The fixed wait is what a fixed sequence waits, whatever the bounds say; bounds the wrong way round are
        // read the right way.
        assertEquals(999, MiracleTopSailMotion.wait(new MiracleTopSailMotion.TwistSettings(2F, false, 999, 5, 9), 7));
        for (int turn = 1; turn <= 50; turn++) {
            assertEquals(
                MiracleTopSailMotion.wait(settings, turn),
                MiracleTopSailMotion.wait(new MiracleTopSailMotion.TwistSettings(2F, true, 0, 9, 5), turn),
                "twist " + turn);
        }
    }

    @Test
    void eachOfTheTwelveTwistsComesUp() {
        int turns = 3600;
        int[][] seen = new int[6][2];
        int quarterTurns = 0;
        for (int turn = 1; turn <= turns; turn++) {
            float angle = MiracleTopSailMotion.angleOf(turn);
            int side = MiracleTopSailMotion.sideOf(turn);
            assertTrue(side >= 0 && side < 6, "half " + side);
            assertTrue(Math.abs(angle) == 90F || Math.abs(angle) == 180F, "angle " + angle + " of twist " + turn);
            seen[side][angle < 0F ? 1 : 0]++;
            if (Math.abs(angle) == 90F) quarterTurns++;
        }
        // Six halves, two ways round: one twist in twelve each. Half of the twists are quarter turns.
        for (int side = 0; side < 6; side++) {
            for (int way = 0; way < 2; way++) {
                assertEquals(turns / 12.0, seen[side][way], turns / 48.0, "half " + side + ", way " + way);
            }
        }
        assertEquals(turns / 2.0, quarterTurns, turns / 16.0, "quarter turns");
    }

    @Test
    void nothingTwistsWhileTheSpeedIsZero() {
        MiracleTopSailMotion.TwistSettings still = new MiracleTopSailMotion.TwistSettings(0F, false, 0, 0, 0);
        MiracleTopSailMotion.Twists twists = new MiracleTopSailMotion.Twists();
        for (long tick = 0; tick < 300; tick += 13) {
            MiracleTopSailMotion.at(twists, still, 0L, tick, 0.5F);
            assertEquals(NO_SIDE, twists.side(), "tick " + tick);
            assertEquals(0F, twists.angle(), EPSILON, "tick " + tick);
            assertEquals(0, twists.turn(), "tick " + tick);
        }
    }

    @Test
    void aTwistGrowsToItsAngleAndNeverBeyond() {
        float speed = 3F;
        MiracleTopSailMotion.TwistSettings settings = new MiracleTopSailMotion.TwistSettings(speed, false, 20, 0, 0);
        MiracleTopSailMotion.Twists twists = new MiracleTopSailMotion.Twists();
        long tick = 0;
        for (int turn = 1; turn <= 30; turn++) {
            // Walk up to the twist a tick at a time, the way a client sees the sequence go by.
            while (twists.turn() < turn) {
                MiracleTopSailMotion.at(twists, settings, 0L, tick++, 0F);
            }
            float target = MiracleTopSailMotion.angleOf(turn);
            long ticks = (long) (Math.abs(target) / speed);
            assertEquals(0F, twists.angle(), 1F / speed, "twist " + turn + " begins from nothing");
            assertEquals(MiracleTopSailMotion.sideOf(turn), twists.side());
            float last = 0F;
            for (long step = 1; step < ticks; step++) {
                MiracleTopSailMotion.at(twists, settings, 0L, tick - 1 + step, 0F);
                float angle = twists.angle();
                assertEquals(Math.signum(target), Math.signum(angle), 0F, "twist " + turn + " keeps to its way");
                assertTrue(Math.abs(angle) >= Math.abs(last) - EPSILON, "twist " + turn + " went back");
                assertTrue(Math.abs(angle) < Math.abs(target), "twist " + turn + " got there too soon");
                last = angle;
            }
            // Just before it is done it has all but its angle; a hair past its end it is over.
            MiracleTopSailMotion.at(twists, settings, 0L, tick - 1 + ticks - 1, 0.99999F);
            assertEquals(target, twists.angle(), EPSILON, "twist " + turn + " ends at its angle");
            MiracleTopSailMotion.at(twists, settings, 0L, tick - 1 + ticks, 0F);
            assertEquals(NO_SIDE, twists.side(), "twist " + turn + " is over");
            assertEquals(0F, twists.angle(), EPSILON, "twist " + turn + " is over");
        }
    }

    @Test
    void aLongSequenceIsNotCountedOutAgain() {
        MiracleTopSailMotion.TwistSettings settings = new MiracleTopSailMotion.TwistSettings(2F, true, 0, 0, 9);
        MiracleTopSailMotion.Twists stepByStep = new MiracleTopSailMotion.Twists(),
            atAGo = new MiracleTopSailMotion.Twists();
        long far = 200_000L;
        // Every third tick on the way, and then the very tick the other one jumps to.
        for (long tick = 0; tick < far; tick += 3) {
            MiracleTopSailMotion.at(stepByStep, settings, 0L, tick, 0F);
        }
        MiracleTopSailMotion.at(stepByStep, settings, 0L, far, 0F);
        assertTrue(stepByStep.turn() > 1000, "the sequence has run a long way");
        long begun = System.nanoTime();
        MiracleTopSailMotion.at(atAGo, settings, 0L, far, 0F);
        assertTrue(System.nanoTime() - begun < 1_000_000_000L, "working a long sequence out takes under a second");
        assertEquals(stepByStep.turn(), atAGo.turn());
        assertEquals(stepByStep.side(), atAGo.side());
        assertEquals(stepByStep.angle(), atAGo.angle(), EPSILON);
    }

    @Test
    void otherSettingsOrAnotherStartBeginTheSequenceAnew() {
        MiracleTopSailMotion.Twists twists = new MiracleTopSailMotion.Twists();
        // No wait at all and three ticks to a twist: by tick 1000 the sequence has run a long way.
        MiracleTopSailMotion.TwistSettings hurried = new MiracleTopSailMotion.TwistSettings(30F, false, 0, 0, 0);
        MiracleTopSailMotion.at(twists, hurried, 0L, 1000L, 0F);
        assertTrue(twists.turn() > 100);
        // The settings change, and with them the tick the sequence is begun at: the machine starts one anew at the
        // tick of the change.
        MiracleTopSailMotion.TwistSettings patient = new MiracleTopSailMotion.TwistSettings(30F, false, 50, 0, 0);
        MiracleTopSailMotion.at(twists, patient, 1000L, 1000L, 0F);
        assertEquals(0, twists.turn(), "other settings: nothing has come yet");
        assertEquals(NO_SIDE, twists.side());
        MiracleTopSailMotion.at(twists, patient, 1000L, 1049L, 0.999F);
        assertEquals(NO_SIDE, twists.side(), "the first wait runs from the change");
        MiracleTopSailMotion.at(twists, patient, 1000L, 1050L, 0F);
        assertEquals(1, twists.turn(), "the first twist of the new sequence");
        // The same settings begun at another tick start from nothing as well.
        MiracleTopSailMotion.at(twists, patient, 2000L, 2000L, 0F);
        assertEquals(0, twists.turn(), "another start: nothing has come yet");
        assertEquals(NO_SIDE, twists.side());
        // Other settings under a start gone by are worked out afresh, exactly as a client that saw none of it
        // before would work them out.
        MiracleTopSailMotion.Twists fresh = new MiracleTopSailMotion.Twists();
        for (long tick = 0L; tick <= 3000L; tick += 11L) {
            MiracleTopSailMotion.at(twists, hurried, 0L, tick, 0.25F);
            MiracleTopSailMotion.at(fresh, hurried, 0L, tick, 0.25F);
            assertEquals(fresh.turn(), twists.turn(), "tick " + tick);
            assertEquals(fresh.angle(), twists.angle(), EPSILON, "tick " + tick);
        }
    }

    // endregion

    // region The turn of the whole

    @Test
    void whileTheTurnIsOffTheWholeStandsWhereItWasLeft() {
        // However many ticks go by, however fast it was set to turn, and whatever the fraction of the tick.
        assertEquals(123.25, turnDegrees(false, 0.2, 123.25, 5L, 1_000_000_000L, 0.75F), EPSILON);
        assertEquals(0.0, turnDegrees(false, 10.0, 0.0, 0L, 0L, 0F), EPSILON);
    }

    @Test
    void theTurnGoesOnFromWhereTheWholeStands() {
        // From ten degrees, half a degree a tick for ninety ticks.
        assertEquals(55.0, turnDegrees(true, 0.5, 10.0, 100L, 190L, 0F), EPSILON);
        // The part of the tick gone by counts as well.
        assertEquals(10.25, turnDegrees(true, 0.5, 10.0, 100L, 100L, 0.5F), EPSILON);
        // At a speed of zero nothing turns.
        assertEquals(10.0, turnDegrees(true, 0.0, 10.0, 100L, 9_999L, 0.5F), EPSILON);
    }

    @Test
    void theTurnIsTakenRoundTheCircle() {
        // Ten degrees short of a turn, a degree a tick for twenty ticks: ten degrees again.
        assertEquals(10.0, turnDegrees(true, 1.0, 350.0, 0L, 20L, 0F), EPSILON);
        for (long ticks : new long[] { 1L, 7L, 1_799L, 1_801L, 123_456_789L }) {
            double turned = turnDegrees(true, 0.2, 0.0, 0L, ticks, 0.25F);
            assertTrue(turned >= 0D && turned < 360D, "within the circle after " + ticks + " ticks: " + turned);
        }
        // Two thousand whole turns at a fifth of a degree a tick, three million six hundred thousand ticks: back
        // where it started.
        assertEquals(0.0, turnDegrees(true, 0.2, 0.0, 0L, 3_600_000L, 0F), 1E-6);
    }

    @Test
    void theWholeStopsWhereItWasWhenTheTurnWasAnchored() {
        // Turning at two degrees a tick from thirty degrees, anchored by the server at the whole tick 1017 while a
        // client was showing half a tick more than that.
        double anchored = turnDegrees(true, 2.0, 30.0, 1_000L, 1_017L, 0F);
        assertEquals(64.0, anchored, EPSILON);
        double shown = turnDegrees(true, 2.0, 30.0, 1_000L, 1_017L, 0.5F);
        // What the whole moves by as it stops is less than one tick's worth of turning.
        assertTrue(shown >= anchored && shown - anchored < 2.0);
        // From then on it stands there, however long.
        assertEquals(anchored, turnDegrees(false, 2.0, (float) anchored, 1_017L, 50_000_000L, 0.25F), EPSILON);
        // Switched back on two hundred thousand ticks later, it goes on from there: nothing turned while it stood.
        assertEquals(anchored + 20.0, turnDegrees(true, 2.0, (float) anchored, 201_017L, 201_027L, 0F), EPSILON);
    }

    // endregion

    // region The settling of the turn

    // A settling takes five ticks. Of its way it goes 27.1% in the first tenth of that, 87.5% by half way and 99.2%
    // by four fifths; those shares are what the curve is taken to be, and the numbers below are worked out from them
    // by hand.

    @Test
    void theSettlingStartsWhereThePictureStoodAndEndsWhereTheServerStopped() {
        // Two degrees ahead of the anchored angle.
        assertEquals(120.0, settlingTurn(120.0, 118.0, 0.0, 5.0), EPSILON);
        assertEquals(118.0, settlingTurn(120.0, 118.0, 5.0, 5.0), EPSILON);
        // Past the time it stays where it ended.
        assertEquals(118.0, settlingTurn(120.0, 118.0, 50.0, 5.0), EPSILON);
    }

    @Test
    void theSettlingTakesTheShorterWayRound() {
        // Ahead of the anchored angle: back by two degrees, seven eighths of it by half way.
        assertEquals(118.25, settlingTurn(120.0, 118.0, 2.5, 5.0), EPSILON);
        // Behind it, a client whose clock lags: forward by two degrees.
        assertEquals(119.75, settlingTurn(118.0, 120.0, 2.5, 5.0), EPSILON);
        // Round the zero: from 358 to 2 is four degrees on, not 356 back.
        assertEquals(1.5, settlingTurn(358.0, 2.0, 2.5, 5.0), EPSILON);
        assertEquals(358.5, settlingTurn(2.0, 358.0, 2.5, 5.0), EPSILON);
        // Either side of half a turn: 179 on, and 179 back rather than 181 on.
        assertEquals(156.625, settlingTurn(0.0, 179.0, 2.5, 5.0), EPSILON);
        assertEquals(203.375, settlingTurn(0.0, 181.0, 2.5, 5.0), EPSILON);
    }

    @Test
    void theSettlingGoesMostOfItsWayEarlyOn() {
        // Six degrees to go back: 1.626 of them in the first half tick, 5.25 by half way, 5.952 by four ticks.
        assertEquals(118.374, settlingTurn(120.0, 114.0, 0.5, 5.0), EPSILON);
        assertEquals(114.75, settlingTurn(120.0, 114.0, 2.5, 5.0), EPSILON);
        assertEquals(114.048, settlingTurn(120.0, 114.0, 4.0, 5.0), EPSILON);
        for (double goneBy : new double[] { 0.25, 1.0, 3.3, 4.9 }) {
            double settled = settlingTurn(359.5, 1.5, goneBy, 5.0);
            assertTrue(settled >= 0D && settled < 360D, "within the circle " + goneBy + " ticks in: " + settled);
        }
    }

    @Test
    void theWholeStandsStillOnTheFrameTheStopIsFirstSeenAndSettlesFromThere() {
        // Two degrees a tick from thirty degrees since tick 1000. The server anchors the stop at the whole tick 1017:
        // sixty-four degrees.
        double anchored = 64.0;
        TurnSettling settling = new TurnSettling();
        // Still turning, a tick and a half before that.
        assertEquals(63.0, drawnTurn(settling, true, 63.0, 1_016.5), EPSILON);
        // The client hears of the stop half a tick late: it had drawn the whole on to sixty-five.
        assertEquals(65.0, drawnTurn(settling, true, 65.0, 1_017.5), EPSILON);
        // The frame the stop is first seen, the whole stands where the frame before had it, not at sixty-four.
        assertEquals(65.0, drawnTurn(settling, false, anchored, 1_018.0), EPSILON);
        // Half a tick on: 27.1% of the degree back.
        assertEquals(64.729, drawnTurn(settling, false, anchored, 1_018.5), EPSILON);
        // Two and a half ticks on: seven eighths of it.
        assertEquals(64.125, drawnTurn(settling, false, anchored, 1_020.5), EPSILON);
        // Five ticks on it has arrived, and it stays there.
        assertEquals(64.0, drawnTurn(settling, false, anchored, 1_023.0), EPSILON);
        assertEquals(64.0, drawnTurn(settling, false, anchored, 1_040.25), EPSILON);
    }

    @Test
    void aWholeThatWasNeverSeenTurningDoesNotSettle() {
        // A client that comes into range of a stopped machine, or after a chunk was loaded anew: nothing to settle
        // from.
        TurnSettling settling = new TurnSettling();
        assertEquals(200.0, drawnTurn(settling, false, 200.0, 10.0), EPSILON);
        assertEquals(200.0, drawnTurn(settling, false, 200.0, 11.0), EPSILON);
    }

    @Test
    void askedTwiceAtOneMomentItAnswersTheSame() {
        // The two render passes of a frame each ask; the second must not take the first for the frame before.
        TurnSettling once = new TurnSettling();
        TurnSettling twice = new TurnSettling();
        // Frame by frame: whether the whole turns, how far the machine has it, and the moment.
        boolean[] turning = { true, false, false, false, false };
        double[] turned = { 65.0, 64.0, 64.0, 64.0, 64.0 };
        double[] at = { 1_017.5, 1_018.0, 1_019.25, 1_022.9, 1_030.0 };
        for (int frame = 0; frame < at.length; frame++) {
            double fromOnce = drawnTurn(once, turning[frame], turned[frame], at[frame]);
            double first = drawnTurn(twice, turning[frame], turned[frame], at[frame]);
            double second = drawnTurn(twice, turning[frame], turned[frame], at[frame]);
            assertEquals(fromOnce, first, EPSILON, "first ask at " + at[frame]);
            assertEquals(first, second, EPSILON, "second ask at " + at[frame]);
        }
        // And the frame the stop was first seen still left the whole at sixty-five, not at sixty-four.
        TurnSettling probe = new TurnSettling();
        drawnTurn(probe, true, 65.0, 1_017.5);
        assertEquals(65.0, drawnTurn(probe, false, 64.0, 1_018.0), EPSILON);
        assertEquals(65.0, drawnTurn(probe, false, 64.0, 1_018.0), EPSILON);
    }

    @Test
    void switchedBackOnWhileSettlingTheWholeTurnsAtOnceAndSettlesAnewWhenStoppedAgain() {
        TurnSettling settling = new TurnSettling();
        drawnTurn(settling, true, 65.0, 1_017.5);
        drawnTurn(settling, false, 64.0, 1_018.0);
        assertEquals(64.729, drawnTurn(settling, false, 64.0, 1_018.5), EPSILON);
        // On again: the whole goes on from the anchored angle, wherever the settling had got to.
        assertEquals(66.0, drawnTurn(settling, true, 66.0, 1_019.0), EPSILON);
        assertEquals(68.0, drawnTurn(settling, true, 68.0, 1_020.0), EPSILON);
        // Stopped once more, three degrees ahead of the new anchored angle: a settling of its own from sixty-eight.
        assertEquals(68.0, drawnTurn(settling, false, 65.0, 1_020.5), EPSILON);
        assertEquals(65.375, drawnTurn(settling, false, 65.0, 1_023.0), EPSILON);
    }

    @Test
    void aWholeOutOfSightWhileItWasStoppedDoesNotSettle() {
        // Seen turning, then not drawn for twenty-two and a half ticks, as when the player looked away and the machine
        // was stopped meanwhile. Coming back to it the whole is where the server has it: there is nothing seen to
        // settle back from, and a way back from a place last seen half a tick ago would be a jerk of its own.
        TurnSettling away = new TurnSettling();
        assertEquals(65.0, drawnTurn(away, true, 65.0, 1_017.5), EPSILON);
        assertEquals(64.0, drawnTurn(away, false, 64.0, 1_040.0), EPSILON);
        assertEquals(64.0, drawnTurn(away, false, 64.0, 1_040.5), EPSILON);
        // A stutter of a few ticks between two frames is not that: the whole settles as ever.
        TurnSettling stutter = new TurnSettling();
        assertEquals(65.0, drawnTurn(stutter, true, 65.0, 1_017.5), EPSILON);
        assertEquals(65.0, drawnTurn(stutter, false, 64.0, 1_020.0), EPSILON);
        assertEquals(64.125, drawnTurn(stutter, false, 64.0, 1_022.5), EPSILON);
    }

    @Test
    void oneCarrierSettlesOnItsOwn() {
        TurnSettling one = new TurnSettling();
        TurnSettling other = new TurnSettling();
        drawnTurn(one, true, 65.0, 1_017.5);
        drawnTurn(other, true, 65.0, 1_017.5);
        assertEquals(65.0, drawnTurn(one, false, 64.0, 1_018.0), EPSILON);
        // The other carrier's whole keeps turning; the first one's stop is nothing to it.
        assertEquals(66.0, drawnTurn(other, true, 66.0, 1_018.0), EPSILON);
        assertEquals(64.729, drawnTurn(one, false, 64.0, 1_018.5), EPSILON);
        assertEquals(67.0, drawnTurn(other, true, 67.0, 1_018.5), EPSILON);
    }

    // endregion

    // region The sphere

    @Test
    void everyVertexOfTheSphereLiesOneCellFromTheMiddle() {
        for (int divisions : new int[] { SPHERE_DIVISIONS_LEAST, 11, SPHERE_DIVISIONS_MOST }) {
            float[] mesh = sphereVertices(divisions);
            assertEquals(
                spherePatchCount() * divisions * divisions * 4 * 5,
                mesh.length,
                "floats in the mesh of " + divisions);
            for (int at = 0; at < mesh.length; at += 5) {
                assertEquals(1F, corner(mesh, at).length(), EPSILON, "vertex " + at / 5);
            }
        }
    }

    @Test
    void theMeshIsCutAsFinelyAsThereAreHexagonsAlongTheEdge() {
        // One triangle of the mesh to every corner of the honeycomb, for as many hexagons as that takes: no fewer
        // than keep the outline of the sphere round where the hexagons are large, no more than keep the mesh small
        // where they are small.
        assertEquals(SPHERE_DIVISIONS_LEAST, sphereDivisions(1));
        assertEquals(SPHERE_DIVISIONS_LEAST, sphereDivisions(SPHERE_DIVISIONS_LEAST));
        assertEquals(11, sphereDivisions(11));
        assertEquals(SPHERE_DIVISIONS_MOST, sphereDivisions(SPHERE_DIVISIONS_MOST));
        assertEquals(SPHERE_DIVISIONS_MOST, sphereDivisions(1000));
        // A sphere of the usual radius at the usual pattern size has eleven hexagons along the edge, and its mesh
        // eleven triangles.
        assertEquals(11, sphereHexes(3.5F, 1F));
    }

    @Test
    void theNodesOnAnEdgeOfTheSolidAreTheSameOnBothSidesOfIt() {
        // Every node on an edge of the solid belongs to two patches, and both are to stand it in one place, or the
        // mesh cracks along the seam. What each draws from is its own business: the two patches may have the corners
        // of their seam at different middles of the lattice, a whole tile apart or a sixth of a turn round one of
        // them, where the texture is the same.
        for (int divisions : new int[] { SPHERE_DIVISIONS_LEAST, 12, SPHERE_DIVISIONS_MOST }) {
            int edges = 0;
            for (int first = 0; first < spherePatchCount(); first++) {
                for (int second = first + 1; second < spherePatchCount(); second++) {
                    int[] seam = sharedCorners(first, second);
                    // Two patches of the solid share an edge, or only a corner round one of its corners; only an
                    // edge is a seam.
                    if (seam == null) continue;
                    edges++;
                    for (int step = 0; step <= divisions; step++) {
                        float[] fromFirst = nodeOnEdge(first, seam[0], seam[1], (float) step / divisions, divisions);
                        float[] fromSecond = nodeOnEdge(second, seam[0], seam[1], (float) step / divisions, divisions);
                        for (int i = 0; i < 3; i++) {
                            assertEquals(
                                fromFirst[i],
                                fromSecond[i],
                                2E-5F,
                                "xyz".charAt(i) + " of step "
                                    + step
                                    + " of "
                                    + divisions
                                    + " on edge "
                                    + seam[0]
                                    + "-"
                                    + seam[1]
                                    + " between patches "
                                    + first
                                    + " and "
                                    + second);
                        }
                    }
                }
            }
            assertEquals(30, edges, "edges of the solid at " + divisions);
        }
    }

    @Test
    void theNodesOnAnEdgeAreDrawnFromTheLineOfTheLatticeUnderThem() {
        // Every edge of a patch lies on a line of the lattice through the middles of a row of hexagons, with a
        // middle at each end, and the nodes of the mesh along the edge divide it evenly. Each is to be drawn from the
        // lattice where it stands: as far along that line as it is along the edge. Then the honeycomb is the same on
        // both sides of the seam, each patch drawing its half of it. A pull towards the middle of the patch had these
        // nodes drawn from beside the line, every patch beside it on its own side, and a corner of the solid, which is
        // to be drawn from the middle of a hexagon, from a place of each patch's own.
        for (int divisions : new int[] { SPHERE_DIVISIONS_LEAST, 12, SPHERE_DIVISIONS_MOST }) {
            for (int patch = 0; patch < spherePatchCount(); patch++) {
                for (int side = 0; side < 3; side++) {
                    int a = spherePatchCorner(patch, side), b = spherePatchCorner(patch, (side + 1) % 3);
                    float[] from = spherePatchLatticeCorner(patch, side),
                        to = spherePatchLatticeCorner(patch, (side + 1) % 3);
                    for (int step = 0; step <= divisions; step++) {
                        float along = (float) step / divisions;
                        float[] node = nodeOnEdge(patch, a, b, along, divisions);
                        String on = "step " + step + " of " + divisions + " on side " + side + " of patch " + patch;
                        assertEquals((1F - along) * from[0] + along * to[0], node[3], 1E-6F, "u of " + on);
                        assertEquals((1F - along) * from[1] + along * to[1], node[4], 1E-6F, "v of " + on);
                    }
                }
            }
        }
    }

    /** The two corners of the solid that the patches {@code first} and {@code second} share an edge over, or null. */
    private static int[] sharedCorners(int first, int second) {
        int[] shared = new int[2];
        int found = 0;
        for (int corner = 0; corner < 3; corner++) {
            int which = spherePatchCorner(first, corner);
            if (cornerOf(second, which) >= 0) {
                if (found == 2) return null;
                shared[found++] = which;
            }
        }
        return found == 2 ? shared : null;
    }

    /**
     * The mesh node of {@code patch} standing on the edge of the solid from corner {@code a} to corner {@code b},
     * {@code along} of the way along it: {@code x, y, z, u, v}.
     */
    private static float[] nodeOnEdge(int patch, int a, int b, float along, int divisions) {
        float[] weight = new float[3];
        weight[cornerOf(patch, a)] = 1F - along;
        weight[cornerOf(patch, b)] = along;
        return nodeWithWeights(patch, weight, divisions);
    }

    /** The mesh node of {@code patch} with the weights {@code weight} in its three corners. */
    private static float[] nodeWithWeights(int patch, float[] weight, int divisions) {
        return sphereNode(
            patch,
            Math.round((1F - weight[0]) * divisions),
            Math.round(weight[2] * divisions),
            divisions);
    }

    @Test
    void theNodesAlongAnEdgeOfTheSolidStandAtEqualSteps() {
        // An edge of the solid is an arc of angle arccos(1/sqrt(5)), the corners being (0, ±1, ±φ) and their like, one
        // cell out. Its nodes divide it by equal angles: a step is the chord 2 sin(angle / 2n) with n triangles along
        // the edge, and the k-th node stands 2 sin(k × angle / 2n) from the corner. Only so are the nodes of the edge
        // the same for the patch on either side of it.
        float arc = (float) Math.acos(1 / Math.sqrt(5));
        for (int divisions : new int[] { SPHERE_DIVISIONS_LEAST, 12, SPHERE_DIVISIONS_MOST }) {
            float step = 2F * (float) Math.sin(arc / (2 * divisions));
            for (int patch = 0; patch < spherePatchCount(); patch++) {
                for (int side = 0; side < 3; side++) {
                    int a = spherePatchCorner(patch, side), b = spherePatchCorner(patch, (side + 1) % 3);
                    Vector3f corner = sphereCorner(a), last = corner;
                    for (int k = 1; k <= divisions; k++) {
                        Vector3f node = place(nodeOnEdge(patch, a, b, (float) k / divisions, divisions));
                        String of = "step " + k + " of " + divisions + " from corner " + a + " to " + b;
                        assertEquals(step, node.distance(last), EPSILON, of);
                        assertEquals(
                            2F * (float) Math.sin(k * arc / (2 * divisions)),
                            node.distance(corner),
                            EPSILON,
                            of);
                        last = node;
                    }
                }
            }
        }
    }

    @Test
    void theMiddleNodeOfAPatchStandsAtTheMiddleOfItsCorners() {
        // The three ways of reaching a node, one from each corner of the patch, meet where the weights are equal: at
        // the middle of the three corners, one cell out. Nothing else in a patch is as plain to hold the layout to.
        for (int divisions : new int[] { 6, 12, 24 }) {
            for (int patch = 0; patch < spherePatchCount(); patch++) {
                Vector3f middle = new Vector3f();
                for (int corner = 0; corner < 3; corner++) {
                    middle.add(sphereCorner(spherePatchCorner(patch, corner)));
                }
                middle.normalize();
                // Weights of a third each: 1 - row / divisions, (row - column) / divisions and column / divisions.
                assertEquals(
                    0F,
                    place(sphereNode(patch, divisions * 2 / 3, divisions / 3, divisions)).distance(middle),
                    2E-5F,
                    "the middle node of patch " + patch + " in a mesh of " + divisions);
            }
        }
    }

    @Test
    void theSidesOfTheSmallTrianglesAreOfASizeOverTheSphere() {
        // The shortest side of any small triangle of the mesh is a step along an edge of the solid, where the
        // hexagons are as regular as they come. The longest is between the two nodes next to a corner of the solid,
        // where five patches meet and the edges leave the corner 72° apart instead of 60°: 2 sin 36° = 1.176 steps,
        // as the mesh grows finer. Laid straight out from the middle of the sphere, the nodes would crowd towards the
        // corners of the solid, sides down to 0.85 of the step; laid out from one corner of the patch only, they
        // would spread to 1.27.
        int divisions = 12;
        float step = 2F * (float) Math.sin(Math.acos(1 / Math.sqrt(5)) / (2 * divisions));
        float[] mesh = sphereVertices(divisions);
        for (int facet = 0; facet < mesh.length / 20; facet++) {
            Vector3f a = corner(mesh, facet * 20), b = corner(mesh, facet * 20 + 5), c = corner(mesh, facet * 20 + 10);
            for (float side : new float[] { a.distance(b), b.distance(c), c.distance(a) }) {
                String of = " side of " + side / step + " steps in facet " + facet;
                assertTrue(side > 0.999F * step, "shorter than a step along an edge:" + of);
                assertTrue(side < 1.19F * step, "longer than at a corner of the solid:" + of);
            }
        }
    }

    @Test
    void theCellAtACornerOfTheSolidIsAPentagon() {
        // Five patches meet at every corner of the solid, and the five small triangles of the mesh that have the
        // corner for theirs carry the five corners of the cell of the honeycomb there. The cell is a regular pentagon
        // when the five lie level, each as far from the corner of the solid as the others, and one distance apart all
        // round the ring.
        int divisions = 12;
        for (int corner = 0; corner < 12; corner++) {
            Vector3f axis = sphereCorner(corner);
            List<Vector3f> ring = new ArrayList<>();
            for (int patch = 0; patch < spherePatchCount(); patch++) {
                int at = cornerOf(patch, corner);
                if (at < 0) continue;
                int a = spherePatchCorner(patch, (at + 1) % 3), b = spherePatchCorner(patch, (at + 2) % 3);
                ring.add(
                    place(nodeOnEdge(patch, corner, a, 1F / divisions, divisions))
                        .add(place(nodeOnEdge(patch, corner, b, 1F / divisions, divisions)))
                        .add(new Vector3f(axis))
                        .normalize());
            }
            assertEquals(5, ring.size(), "patches at corner " + corner);
            inOrderRound(ring, axis);
            float level = ring.get(0)
                .dot(axis),
                side = ring.get(0)
                    .distance(ring.get(1));
            for (int i = 0; i < 5; i++) {
                assertEquals(
                    level,
                    ring.get(i)
                        .dot(axis),
                    EPSILON,
                    "corner " + i + " of the cell at corner " + corner);
                assertEquals(
                    side,
                    ring.get(i)
                        .distance(ring.get((i + 1) % 5)),
                    EPSILON,
                    "side " + i + " of the cell at corner " + corner);
            }
        }
    }

    /** Puts the points of {@code ring}, which lie round {@code axis}, in order round it. */
    private static void inOrderRound(List<Vector3f> ring, Vector3f axis) {
        Vector3f from = new Vector3f(ring.get(0)).sub(new Vector3f(axis).mul(axis.dot(ring.get(0))));
        Vector3f towards = new Vector3f(axis).cross(from);
        ring.sort(
            (one, other) -> Float
                .compare(angleRound(one, axis, from, towards), angleRound(other, axis, from, towards)));
    }

    /** Where {@code point} stands in the turn round {@code axis}, counted from {@code from} towards {@code towards}. */
    private static float angleRound(Vector3f point, Vector3f axis, Vector3f from, Vector3f towards) {
        Vector3f out = new Vector3f(point).sub(new Vector3f(axis).mul(axis.dot(point)));
        return (float) Math.atan2(out.dot(towards), out.dot(from));
    }

    private static Vector3f place(float[] node) {
        return new Vector3f(node[0], node[1], node[2]);
    }

    @Test
    void theFacetsOfTheSphereWindAgainstTheClockSeenFromOutside() {
        float[] mesh = sphereVertices(4);
        for (int facet = 0; facet < mesh.length / 20; facet++) {
            int at = facet * 20;
            Vector3f a = corner(mesh, at), b = corner(mesh, at + 5), c = corner(mesh, at + 10);
            Vector3f normal = new Vector3f(b).sub(a)
                .cross(new Vector3f(c).sub(a));
            assertTrue(normal.lengthSquared() > 1E-8F, "facet " + facet + " is flat");
            assertTrue(
                normal.dot(
                    new Vector3f(a).add(b)
                        .add(c))
                    > 0F,
                "facet " + facet + " faces inwards");
        }
    }

    @Test
    void theSphereIsCoveredByTwentyPatchesHangingTogether() {
        // An icosahedron: twelve corners, twenty faces, every corner in five faces and every edge in two. Nothing
        // else would leave the sphere without a crack or an overlap.
        assertEquals(20, spherePatchCount());
        Map<Long, Integer> edges = new HashMap<>();
        int[] atCorner = new int[12];
        for (int patch = 0; patch < spherePatchCount(); patch++) {
            int[] corner = new int[] { spherePatchCorner(patch, 0), spherePatchCorner(patch, 1),
                spherePatchCorner(patch, 2) };
            for (int i = 0; i < 3; i++) {
                atCorner[corner[i]]++;
                edges.merge(
                    (long) Math.min(corner[i], corner[(i + 1) % 3]) << 4 | Math.max(corner[i], corner[(i + 1) % 3]),
                    1,
                    Integer::sum);
            }
            // Counted against the clock seen from outside.
            Vector3f a = sphereCorner(corner[0]), b = sphereCorner(corner[1]), c = sphereCorner(corner[2]);
            assertTrue(
                new Vector3f(b).sub(a)
                    .cross(new Vector3f(c).sub(a))
                    .dot(
                        new Vector3f(a).add(b)
                            .add(c))
                    > 0F,
                "patch " + patch + " winds the other way");
        }
        assertEquals(30, edges.size(), "edges of the solid");
        for (int onEdge : edges.values()) assertEquals(2, onEdge, "patches on an edge");
        for (int atOne : atCorner) assertEquals(5, atOne, "patches at a corner");
        // The corners stand where an icosahedron has them, not only as it is joined: every edge of the solid one
        // length, or the patches would carry hexagons of different sizes. Counted from the corners as the solid is
        // usually written down, (0, ±1, ±φ) and its like: an edge is 2 / sqrt(1 + φ²) with the corners one cell out.
        double phi = (1 + Math.sqrt(5)) / 2;
        float edge = (float) (2 / Math.sqrt(1 + phi * phi));
        for (long on : edges.keySet()) {
            Vector3f from = sphereCorner((int) (on >> 4)), to = sphereCorner((int) (on & 0xF));
            assertEquals(
                edge,
                new Vector3f(to).sub(from)
                    .length(),
                EPSILON,
                "edge " + (on >> 4) + "-" + (on & 0xF));
        }
        // One corner on top and one below: the sphere is the same about the upright axis, whichever way the machine
        // faces.
        for (int top : new int[] { 0, 1 }) {
            assertEquals(0F, sphereCorner(top).x, EPSILON);
            assertEquals(0F, sphereCorner(top).z, EPSILON);
        }
        assertEquals(1F, sphereCorner(0).y, EPSILON);
        assertEquals(-1F, sphereCorner(1).y, EPSILON);
    }

    @Test
    void everyEdgeOfEveryPatchIsOneHexagonOfTheLattice() {
        for (int patch = 0; patch < spherePatchCount(); patch++) {
            for (int corner = 0; corner < 3; corner++) {
                float[] middle = spherePatchLatticeCorner(patch, corner);
                assertTrue(
                    middleOfAHexagon(middle[0], middle[1]),
                    "corner " + corner + " of patch " + patch + ": " + middle[0] + ", " + middle[1]);
                float[] next = spherePatchLatticeCorner(patch, (corner + 1) % 3);
                float across = next[0] - middle[0], down = (next[1] - middle[1]) * (float) (2 / Math.sqrt(3));
                assertEquals(
                    1F / 3,
                    (float) Math.hypot(across, down),
                    EPSILON,
                    "one hexagon from corner " + corner + " of patch " + patch);
            }
        }
    }

    /**
     * Whether {@code (u, v)} is the middle of a hexagon of the texture: on a row of middles a quarter of the tile
     * apart, and in the odd rows over half a hexagon from where the even rows have them.
     */
    private static boolean middleOfAHexagon(float u, float v) {
        int row = Math.round(v * 4), column = Math.round(u * 6);
        return Math.abs(v * 4 - row) < 1E-4 && Math.abs(u * 6 - column) < 1E-4 && (column & 1) == (row & 1);
    }

    /**
     * Heights of the texture count for this much more than its widths, which is what makes its hexagons regular on the
     * tube.
     */
    private static final float ASPECT = (float) (2 / Math.sqrt(3));

    @Test
    void acrossEveryEdgeTwoPatchesAreDrawnFromTheSameLatticeMirrored() {
        // A point on an edge of the solid, and one a fiftieth of the way in from it on either side: the two patches are
        // to draw from the same place along the seam, and from as far in from it. With every edge a line through the
        // middles of a row of hexagons, that is what carries the lattice over the seam unbroken.
        int edges = 0;
        for (int first = 0; first < spherePatchCount(); first++) {
            for (int second = first + 1; second < spherePatchCount(); second++) {
                int[] seam = sharedCorners(first, second);
                // Two patches of the solid share an edge, or only a corner round one of its corners; only an edge is a
                // seam.
                if (seam == null) continue;
                int a = seam[0], b = seam[1];
                edges++;
                for (float along : new float[] { 0.05F, 0.3F, 0.5F, 0.7F, 0.95F }) {
                    float[] fromFirst = drawnFromEdge(first, a, b, along);
                    float[] fromSecond = drawnFromEdge(second, a, b, along);
                    String edge = "edge " + a + "-" + b + " between patches " + first + " and " + second;
                    assertEquals(fromFirst[0], fromSecond[0], 1E-4F, "place along the " + edge);
                    assertEquals(
                        Math.abs(fromFirst[1]),
                        Math.abs(fromSecond[1]),
                        1E-4F,
                        "distance in from the " + edge);
                }
            }
        }
        assertEquals(30, edges, "every edge of the solid looked at");
    }

    /** Where among the corners of {@code patch} the corner number {@code which} of the solid stands, or -1. */
    private static int cornerOf(int patch, int which) {
        for (int corner = 0; corner < 3; corner++) {
            if (spherePatchCorner(patch, corner) == which) return corner;
        }
        return -1;
    }

    /**
     * Where a point of {@code patch} is drawn from: the point a fiftieth of the edge in from that edge, {@code along}
     * of the way from corner {@code a} to corner {@code b}. Told as its place along the seam counted from where the
     * lattice has corner {@code a}, and its signed distance from the seam, both in hexagons and with heights of the
     * texture taken as the lattice takes them.
     */
    private static float[] drawnFromEdge(int patch, int a, int b, float along) {
        int c = -1, atA = cornerOf(patch, a), atB = cornerOf(patch, b);
        for (int corner = 0; corner < 3; corner++) {
            int which = spherePatchCorner(patch, corner);
            if (which != a && which != b) c = which;
        }
        Vector3f va = sphereCorner(a), vb = sphereCorner(b), vc = sphereCorner(c);
        Vector3f edge = new Vector3f(vb).sub(va);
        Vector3f onEdge = new Vector3f(va).add(new Vector3f(edge).mul(along));
        Vector3f direction = new Vector3f(edge).normalize();
        // Into the patch, at right angles to the edge.
        Vector3f inwards = new Vector3f(vc).sub(onEdge);
        inwards.sub(new Vector3f(direction).mul(inwards.dot(direction)))
            .normalize()
            .mul(0.02F);
        float[] byAbc = weightsOf(new Vector3f(onEdge).add(inwards), va, vb, vc);
        float[] byPatch = new float[3];
        byPatch[atA] = byAbc[0];
        byPatch[atB] = byAbc[1];
        byPatch[3 - atA - atB] = byAbc[2];
        float[] texture = sphereTexture(patch, byPatch[0], byPatch[1], byPatch[2]);
        float[] from = spherePatchLatticeCorner(patch, atA), to = spherePatchLatticeCorner(patch, atB);
        float dx = to[0] - from[0], dy = (to[1] - from[1]) * ASPECT;
        float length = (float) Math.hypot(dx, dy);
        float ux = dx / length, uy = dy / length;
        float px = texture[0] - from[0], py = (texture[1] - from[1]) * ASPECT;
        return new float[] { px * ux + py * uy, py * ux - px * uy };
    }

    /**
     * The share each corner of the triangle {@code a}, {@code b}, {@code c} has in a point of its plane: by the signed
     * areas of the triangles the point cuts it into, counted along the two axes the triangle lies least along.
     */
    private static float[] weightsOf(Vector3f point, Vector3f a, Vector3f b, Vector3f c) {
        Vector3f normal = new Vector3f(b).sub(a)
            .cross(new Vector3f(c).sub(a));
        int drop = 0;
        if (Math.abs(normal.y) > Math.abs(normal.x)) drop = 1;
        if (Math.abs(normal.z) > Math.abs(normal.get(drop))) drop = 2;
        float[] p = flattened(point, drop), fa = flattened(a, drop), fb = flattened(b, drop), fc = flattened(c, drop);
        float whole = cross(fb[0] - fa[0], fb[1] - fa[1], fc[0] - fa[0], fc[1] - fa[1]);
        float forB = cross(p[0] - fa[0], p[1] - fa[1], fc[0] - fa[0], fc[1] - fa[1]) / whole;
        float forC = cross(fb[0] - fa[0], fb[1] - fa[1], p[0] - fa[0], p[1] - fa[1]) / whole;
        return new float[] { 1F - forB - forC, forB, forC };
    }

    /** The point along two axes of the three, the one {@code drop}ped left out. */
    private static float[] flattened(Vector3f point, int drop) {
        return drop == 0 ? new float[] { point.y, point.z }
            : drop == 1 ? new float[] { point.x, point.z } : new float[] { point.x, point.y };
    }

    private static float cross(float ax, float ay, float bx, float by) {
        return ax * by - ay * bx;
    }

    @Test
    void theHexagonsOfTheSphereAreTheSizeOfThoseOfTheTube() {
        // The tube of the first shape shows its hexagons 2π × 1.5 / 8 / 3 = 0.3927 blocks wide. A sphere of radius r
        // with n hexagons along the edge of each of its twenty patches has 10 n² of them on 4πr², a hexagon w wide
        // taking sqrt(3)/2 w². The number wanted is the one that brings the mean width closest to the tube's.
        for (float[] setting : new float[][] { { 3.5F, 1F }, { 3.5F, 2F }, { 0.5F, 1F }, { 15F, 1F }, { 7.3F, 2.5F },
            { 0.5F, 4F }, { 15F, 0.25F } }) {
            float radius = setting[0], pattern = setting[1];
            int hexes = sphereHexes(radius, pattern);
            assertTrue(hexes >= 1, "a lattice to the edge");
            float wanted = (float) (2 * Math.PI * 1.5 / 8 / 3) * pattern;
            float width = meanHexWidth(radius, hexes);
            String of = "radius " + radius + " pattern " + pattern;
            assertTrue(
                Math.abs(width - wanted) < Math.abs(meanHexWidth(radius, hexes + 1) - wanted) + 1E-4F,
                "closer than one hexagon more to the edge: " + of);
            if (hexes > 1) {
                assertTrue(
                    Math.abs(width - wanted) <= Math.abs(meanHexWidth(radius, hexes - 1) - wanted) + 1E-4F,
                    "closer than one hexagon fewer to the edge: " + of);
            }
        }
        // A pattern size of zero is taken as the size drawn.
        assertEquals(sphereHexes(3.5F, 1F), sphereHexes(3.5F, 0F));
    }

    /**
     * Mean width of the hexagons of a sphere of {@code radius} with {@code hexes} of them along the edge of every
     * patch.
     */
    private static float meanHexWidth(float radius, int hexes) {
        return (float) Math.sqrt(4 * Math.PI * radius * radius / (10.0 * hexes * hexes) * 2 / Math.sqrt(3));
    }

    @Test
    void theSightEntersTheSphereOnlyOnItsWayToTheFragment() {
        // The eye is the origin; the sphere is two cells round a middle ten cells off, straight ahead.
        float cx = 0F, cy = 0F, cz = 10F, radius = 2F;
        assertTrue(sightEntersSphere(0F, 0F, 20F, cx, cy, cz, radius), "behind the sphere");
        assertFalse(sightEntersSphere(0F, 0F, 8F, cx, cy, cz, radius), "in front of the sphere");
        assertFalse(sightEntersSphere(0F, 0F, 0F, cx, cy, cz, radius), "at the eye");
        // Off to the side: the sight from the origin to (3, 0, 20) passes a cell and a half off the middle, the one
        // to (5, 0, 20) two and a half.
        assertTrue(sightEntersSphere(3F, 0F, 20F, cx, cy, cz, radius));
        assertFalse(sightEntersSphere(5F, 0F, 20F, cx, cy, cz, radius));
        // The far wall of the sphere is behind itself; its near wall is not.
        assertTrue(sightEntersSphere(0F, 0F, 12F, cx, cy, cz, radius));
        // From inside the sphere a sight leaves it on its way to a point outside; one that ends inside the sphere
        // has not left it. A sphere behind the eye is never entered.
        assertTrue(sightEntersSphere(3F, 0F, 0F, 0F, 0F, 0F, radius));
        assertFalse(sightEntersSphere(1F, 1F, 1F, 0F, 0F, 0F, radius));
        assertFalse(sightEntersSphere(0F, 0F, 10F, 0F, 0F, -10F, radius));
    }

    @Test
    void aPointOfAPatchIsDrawnFromWhereAnotherWorkingHasIt() {
        // Worked out again in Python, in doubles, by sphere_lattice_preview.py: five points of four patches. The two
        // of the first patch can be followed by hand: its corners stand at (0, 0), (1/3, 0) and (1/6, 1/4), so a
        // point stands at its weights among them.
        assertDrawnFrom(7, 0.2F, 0.3F, 0.5F, 0.866667, 0.05);
        assertDrawnFrom(13, 0.6F, 0.25F, 0.15F, 0.758333, -0.5625);
        assertDrawnFrom(19, 0.1F, 0.1F, 0.8F, 0.55, 0.275);
        assertDrawnFrom(0, 0.25F, 0.25F, 0.5F, 0.166667, 0.125);
        assertDrawnFrom(4, 0.9F, 0.05F, 0.05F, 0.025, -0.0125);
    }

    private static void assertDrawnFrom(int patch, float b0, float b1, float b2, double u, double v) {
        float[] drawn = sphereTexture(patch, b0, b1, b2);
        assertEquals(u, drawn[0], 1E-5, "u of patch " + patch);
        assertEquals(v, drawn[1], 1E-5, "v of patch " + patch);
    }

    @Test
    void aNodeOfTheSphereStandsWhereAnotherWorkingHasIt() {
        // The first two nodes lie on edges of the solid, a twelfth and a third of the arc along from the top corner:
        // sin(arc / n) of the way out from the axis, cos(arc / n) up, towards the corner at 72° round and the one at
        // 0°. The other two are worked out again in Python, in doubles, by sphere_lattice_preview.py: where they stand
        // and what they are drawn from, in a mesh of twelve.
        float arc = (float) Math.acos(1 / Math.sqrt(5));
        assertNode(
            0,
            1,
            0,
            Math.sin(arc / 12) * Math.cos(Math.toRadians(72)),
            Math.cos(arc / 12),
            Math.sin(arc / 12) * Math.sin(Math.toRadians(72)),
            1D / 36,
            0D);
        // Weights of two thirds in the top corner and a third in the one at 0° round, whose lattice corner is
        // (1/6, 1/4).
        assertNode(0, 4, 4, Math.sin(arc / 3), Math.cos(arc / 3), 0D, 1D / 18, 1D / 12);
        assertNode(7, 3, 1, -0.157218, -0.970877, 0.180778, 0.819444, 0.1875);
        assertNode(19, 9, 2, 0.650074, -0.719908, -0.243181, 0.680556, 0.395833);
    }

    private static void assertNode(int patch, int row, int column, double... expected) {
        float[] node = sphereNode(patch, row, column, 12);
        for (int i = 0; i < 5; i++) {
            assertEquals(expected[i], node[i], 2E-5, "xyzuv".charAt(i) + " of the node");
        }
    }

    // endregion
}
