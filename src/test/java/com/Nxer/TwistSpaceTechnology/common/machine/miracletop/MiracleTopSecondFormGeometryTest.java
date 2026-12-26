package com.Nxer.TwistSpaceTechnology.common.machine.miracletop;

import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.CORE_OFFSET;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.CORE_PIECE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.CORE_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.SAILS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.SAIL_PIECES;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.SAIL_SIZE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.AIR;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.BEAM;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.BOUNDARY_CONSTRICTOR;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.BUBBLE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.CONSTRICTOR;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.CONTROLLER;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.CORE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.CORE_RADIUS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.HATCH;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.IRIS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SAIL;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SAIL_MAX;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SAIL_MIN;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SINGULARITY;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SKELETON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;

import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;

/**
 * The second shape of the Miracle Top (Experimental) as {@link MiracleTopSecondFormLiteral} writes it out: that the
 * literals are what the rules of the implementation note come to, and that the eight sails
 * {@link MiracleTopSecondFormGeometry} derives stand where they should, around the core, which is built on the back of
 * the controller whichever way it faces.
 *
 * <p>
 * Cells are named by where they stand, counted from the centre of the bubble: {@code x, y, z}, with {@code y} up. The
 * rules are counted again here from the note, apart from the script that generates the literals, so that the two have
 * to agree before a cell is believed. A placed cell is named by its offsets from the controller, {@code a, b, c}: to
 * the right when facing it, down and back.
 */
class MiracleTopSecondFormGeometryTest {

    private static final int SHEET = 33, INSET = 3, MIDDLE = 11;
    private static final ForgeDirection[] FACINGS = { ForgeDirection.DOWN, ForgeDirection.UP, ForgeDirection.NORTH,
        ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.EAST };
    private static final double REACH = 27.5;
    private static final char BLANK = ' ';
    private static final int[][] AXIS_ORDERS = { { 0, 1, 2 }, { 0, 2, 1 }, { 1, 0, 2 }, { 1, 2, 0 }, { 2, 0, 1 },
        { 2, 1, 0 } };

    // region The rules of the note, counted on their own

    /** A cell by where it stands; every coordinate stays within -64..63. */
    private static long key(int x, int y, int z) {
        return ((long) (x + 64) << 14) | ((long) (y + 64) << 7) | (long) (z + 64);
    }

    private static int[] turned(int[] c) {
        return new int[] { c[2], c[0], c[1] };
    }

    /** A corner cap: two coordinates adding up to three at most, in any of the three corners. */
    private static boolean cornerCap(int u, int v, int w) {
        int[] c = { u, v, w };
        for (int corner = 0; corner < 3; corner++) {
            if (c[1] + c[2] <= 3) return true;
            c = turned(c);
        }
        return false;
    }

    /** The cell in the middle of each edge of the slope and the six around it. */
    private static Set<Long> edgeNodes() {
        Set<Long> nodes = new HashSet<>();
        int[] c = { 16, 16, 1 };
        for (int side = 0; side < 3; side++) {
            nodes.add(key(c[0], c[1], c[2]));
            nodes.add(key(c[0] + 1, c[1] - 1, c[2]));
            nodes.add(key(c[0] - 1, c[1] + 1, c[2]));
            nodes.add(key(c[0] + 1, c[1], c[2] - 1));
            nodes.add(key(c[0] - 1, c[1], c[2] + 1));
            nodes.add(key(c[0], c[1] + 1, c[2] - 1));
            nodes.add(key(c[0], c[1] - 1, c[2] + 1));
            c = turned(c);
        }
        return nodes;
    }

    /** How far {@code radius} is from the edge of a rib: below 1.3 the cell lies on one. */
    private static double ribEdge(int u, int v, int w) {
        double a = u - MIDDLE, b = v - MIDDLE, d = w - MIDDLE;
        double p = (a - b) / Math.sqrt(2), q = (a + b - 2 * d) / Math.sqrt(6);
        double radius = Math.hypot(p, q);
        double phi = Math.atan2(q, p);
        double share = radius / REACH, bow = 0.34 * 4 * share * (1 - share);
        double nearest = Double.MAX_VALUE;
        for (int corner = 0; corner < 3; corner++) {
            for (int way : new int[] { 1, -1 }) {
                double off = phi - (Math.toRadians(30 + 120 * corner) + way * bow);
                nearest = Math.min(nearest, Math.abs(Math.atan2(Math.sin(off), Math.cos(off))) * radius);
            }
        }
        return nearest;
    }

    private static boolean onRib(int u, int v, int w) {
        double a = u - MIDDLE, b = v - MIDDLE, d = w - MIDDLE;
        double radius = Math.hypot((a - b) / Math.sqrt(2), (a + b - 2 * d) / Math.sqrt(6));
        return radius >= 4.6 && radius <= REACH && ribEdge(u, v, w) <= 1.3;
    }

    /** The written-out sail by the rules, gravity beam excluded. The first block placed at a cell stays. */
    private static Map<Long, Character> sailByRule() {
        Map<Long, Character> cells = new HashMap<>();
        Set<Long> nodes = edgeNodes();
        List<int[]> stairs = new ArrayList<>();
        for (int u = 0; u <= SHEET; u++) {
            for (int v = 0; v <= SHEET - u; v++) {
                int w = SHEET - u - v;
                int[] c = { u, v, w };
                int edge = Math.min(u, Math.min(v, w));
                int level = edge < 2 ? 0 : edge / 2;
                int hub = (Math.abs(u - MIDDLE) + Math.abs(v - MIDDLE) + Math.abs(w - MIDDLE)) / 2;
                char kind = IRIS;
                int layers = 1;
                if (hub == 0) {
                    kind = SINGULARITY;
                    layers = 2;
                } else if (hub <= 2) {
                    kind = CONSTRICTOR;
                    layers = 2;
                } else if (hub == 3) {
                    kind = SKELETON;
                    layers = 2;
                } else if (edge <= 1) {
                    boolean cap = cornerCap(u, v, w);
                    kind = cap || nodes.contains(key(u, v, w)) ? CONSTRICTOR : SKELETON;
                    layers = cap ? 3 : 2;
                } else if (onRib(u, v, w)) {
                    kind = CONSTRICTOR;
                    layers = 2;
                } else if (edge % 2 == 0) {
                    kind = BOUNDARY_CONSTRICTOR;
                }
                for (int l = 0; l < layers; l++) {
                    int lift = INSET - level + l;
                    cells.putIfAbsent(key(u + lift, v + lift, w + lift), kind);
                }
                if (edge >= 1 && edge % 2 == 1) stairs.add(new int[] { u, v, w, level });
            }
        }
        // A stair hangs from every odd terrace towards each inward neighbour: two cells of casing, a sub-layer apart,
        // along an axis whose coordinate is not the smallest. The heart of the sail gets none.
        for (int[] stair : stairs) {
            for (int axis = 0; axis < 3; axis++) {
                if (stair[axis] == Math.min(stair[0], Math.min(stair[1], stair[2]))) continue;
                for (int k = 1; k <= 2; k++) {
                    int[] step = { stair[0] + INSET - stair[3], stair[1] + INSET - stair[3],
                        stair[2] + INSET - stair[3] };
                    step[axis] -= k;
                    cells.putIfAbsent(key(step[0], step[1], step[2]), SKELETON);
                }
            }
        }
        return cells;
    }

    /** Cells of the bubble: within reach of the centre, counted from it. */
    private static Set<Long> bubble() {
        Set<Long> cells = new HashSet<>();
        for (int x = -CORE_RADIUS; x <= CORE_RADIUS; x++) {
            for (int y = -CORE_RADIUS; y <= CORE_RADIUS; y++) {
                for (int z = -CORE_RADIUS; z <= CORE_RADIUS; z++) {
                    if (x * x + y * y + z * z <= 12.25) cells.add(key(x, y, z));
                }
            }
        }
        return cells;
    }

    /** Steps to the nearest cell of the bubble, faces, edges and corners alike. */
    private static int offBubble(int x, int y, int z, Set<Long> bubbleCells) {
        for (int distance = 1; distance <= 3; distance++) {
            for (int dx = -distance; dx <= distance; dx++) {
                for (int dy = -distance; dy <= distance; dy++) {
                    for (int dz = -distance; dz <= distance; dz++) {
                        int farthest = Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz)));
                        if (farthest == distance && bubbleCells.contains(key(x + dx, y + dy, z + dz))) {
                            return distance;
                        }
                    }
                }
            }
        }
        return 4;
    }

    /** The core by the rules: bubble, gap with its six rods, frame with the controller on top. */
    private static Map<Long, Character> coreByRule() {
        Set<Long> bubbleCells = bubble();
        Set<Long> rods = new HashSet<>();
        for (int axis = 0; axis < 3; axis++) {
            for (int sign : new int[] { 1, -1 }) {
                int[] rod = { 0, 0, 0 };
                rod[axis] = 4 * sign;
                rods.add(key(rod[0], rod[1], rod[2]));
            }
        }
        Map<Long, Character> cells = new HashMap<>();
        for (int x = -CORE_RADIUS; x <= CORE_RADIUS; x++) {
            for (int y = -CORE_RADIUS; y <= CORE_RADIUS; y++) {
                for (int z = -CORE_RADIUS; z <= CORE_RADIUS; z++) {
                    long cell = key(x, y, z);
                    int off = offBubble(x, y, z, bubbleCells);
                    if (bubbleCells.contains(cell)) {
                        cells.put(cell, BUBBLE);
                    } else if (off == 1) {
                        cells.put(cell, rods.contains(cell) ? HATCH : AIR);
                    } else if (off == 2 && x * x + y * y + z * z <= 34 && (x == 0 || y == 0 || z == 0)) {
                        cells.put(cell, x == 0 && y == CORE_RADIUS && z == 0 ? CONTROLLER : HATCH);
                    }
                }
            }
        }
        return cells;
    }

    // endregion

    // region Reading the literals

    /** The written-out sail as the literal has it: {@code (a, b, c)} stands at {@code (a + 3, 38 - b, c + 3)}. */
    private static Map<Long, Character> sailLiteral() {
        Map<Long, Character> cells = new HashMap<>();
        for (int b = 0; b < SAIL.length; b++) {
            for (int c = 0; c < SAIL[b].length; c++) {
                for (int a = 0; a < SAIL[b][c].length(); a++) {
                    char symbol = SAIL[b][c].charAt(a);
                    if (symbol != BLANK) cells.put(key(a + SAIL_MIN, SAIL_MAX - b, c + SAIL_MIN), symbol);
                }
            }
        }
        return cells;
    }

    /** The core as the literal has it: {@code (a, b, c)} stands at {@code (a - 5, 5 - b, c - 5)}. */
    private static Map<Long, Character> coreLiteral() {
        Map<Long, Character> cells = new HashMap<>();
        for (int b = 0; b < CORE.length; b++) {
            for (int c = 0; c < CORE[b].length; c++) {
                for (int a = 0; a < CORE[b][c].length(); a++) {
                    char symbol = CORE[b][c].charAt(a);
                    if (symbol != BLANK) cells.put(key(a - CORE_RADIUS, CORE_RADIUS - b, c - CORE_RADIUS), symbol);
                }
            }
        }
        return cells;
    }

    private static int count(Map<Long, Character> cells, char symbol) {
        int found = 0;
        for (char held : cells.values()) {
            if (held == symbol) found++;
        }
        return found;
    }

    /** Whether two cell tables agree, cell by cell and block by block. */
    private static void assertSameCells(Map<Long, Character> expected, Map<Long, Character> actual, String what) {
        assertEquals(expected.size(), actual.size(), what + ": number of cells");
        for (Map.Entry<Long, Character> cell : expected.entrySet()) {
            assertEquals(
                cell.getValue(),
                actual.get(cell.getKey()),
                what + ": the cell with key " + Long.toHexString(cell.getKey()));
        }
    }

    /**
     * Where a cell of a piece stands once the piece is placed: {@code (a - h, b - v, c - d)}, that is to the right
     * when facing the controller, down and back.
     */
    private static long placed(int[] offsets, int a, int b, int c) {
        return key(a - offsets[0], b - offsets[1], c - offsets[2]);
    }

    /** Every non-blank cell of a piece with its placed position. */
    private static Map<Long, Character> placed(String[][] shape, int[] offsets) {
        Map<Long, Character> cells = new HashMap<>();
        for (int b = 0; b < shape.length; b++) {
            for (int c = 0; c < shape[b].length; c++) {
                for (int a = 0; a < shape[b][c].length(); a++) {
                    char symbol = shape[b][c].charAt(a);
                    if (symbol != BLANK) cells.put(placed(offsets, a, b, c), symbol);
                }
            }
        }
        return cells;
    }

    // endregion

    // region The written-out sail

    @Test
    void theSailIsWhatTheRulesComeTo() {
        Map<Long, Character> expected = sailByRule();
        for (int t = 4; t <= 8; t++) {
            expected.put(key(t, t, t), BEAM);
        }
        assertSameCells(expected, sailLiteral(), "the sail");
    }

    @Test
    void theSailHasTheAgreedMakeUp() {
        Map<Long, Character> cells = sailLiteral();

        assertEquals(849, count(cells, SKELETON), "casing");
        assertEquals(354, count(cells, CONSTRICTOR), "constrictors");
        assertEquals(150, count(cells, BOUNDARY_CONSTRICTOR), "boundary constrictors");
        assertEquals(120, count(cells, IRIS), "iris");
        assertEquals(2, count(cells, SINGULARITY), "singularity");
        assertEquals(5, count(cells, BEAM), "gravity beam");
        assertEquals(1475 + 5, cells.size(), "blocks in a sail");
    }

    @Test
    void theSailIsTheSameFromEverySide() {
        Map<Long, Character> cells = sailLiteral();
        long[] bits = { 14, 7, 0 };
        for (int[] order : AXIS_ORDERS) {
            for (Map.Entry<Long, Character> cell : cells.entrySet()) {
                long value = cell.getKey();
                int[] xyz = { (int) (value >> bits[0]), (int) (value >> bits[1]) & 127, (int) value & 127 };
                long turnedCell = key(xyz[order[0]] - 64, xyz[order[1]] - 64, xyz[order[2]] - 64);
                assertEquals(
                    cell.getValue(),
                    cells.get(turnedCell),
                    "axes in the order " + order[0] + order[1] + order[2]);
            }
        }
    }

    @Test
    void noCellSitsCloseEnoughToTheEdgeOfARibToFlipUnderRounding() {
        double nearest = Double.MAX_VALUE;
        for (int u = 0; u <= SHEET; u++) {
            for (int v = 0; v <= SHEET - u; v++) {
                int w = SHEET - u - v;
                double a = u - MIDDLE, b = v - MIDDLE, d = w - MIDDLE;
                double radius = Math.hypot((a - b) / Math.sqrt(2), (a + b - 2 * d) / Math.sqrt(6));
                if (radius >= 4.6 && radius <= REACH) {
                    nearest = Math.min(nearest, Math.abs(ribEdge(u, v, w) - 1.3));
                }
            }
        }
        assertTrue(nearest > 0.01, "a cell lies " + nearest + " from the edge of a rib");
    }

    @Test
    void theSailIsABoxOf36CellsToASide() {
        assertEquals(SAIL_SIZE, SAIL.length, "rows");
        for (String[] row : SAIL) {
            assertEquals(SAIL_SIZE, row.length, "slices in a row");
            for (String slice : row) {
                assertEquals(SAIL_SIZE, slice.length(), "cells along a slice");
            }
        }
    }

    // endregion

    // region The eight sails

    /**
     * Where a cell of the written-out sail, drawn at {@code (x, y, z)}, is in the piece of a sail once the rows and the
     * slices have changed places and the piece is mirrored the way the number of the sail says.
     */
    private static int[] cellOfSail(int sail, int x, int y, int z) {
        boolean mirrorA = (sail & 4) != 0, mirrorB = (sail & 2) != 0, mirrorC = (sail & 1) != 0;
        return new int[] { mirrorA ? SAIL_SIZE - 1 - (x - SAIL_MIN) : x - SAIL_MIN,
            mirrorB ? SAIL_SIZE - 1 - (z - SAIL_MIN) : z - SAIL_MIN,
            mirrorC ? SAIL_SIZE - 1 - (SAIL_MAX - y) : SAIL_MAX - y };
    }

    @Test
    void everySailIsTheWrittenOutOneMirrored() {
        Map<Long, Character> writtenOut = sailLiteral();
        for (int sail = 0; sail < 8; sail++) {
            for (Map.Entry<Long, Character> cell : writtenOut.entrySet()) {
                long value = cell.getKey();
                int x = (int) (value >> 14) - 64, y = (int) ((value >> 7) & 127) - 64, z = ((int) value & 127) - 64;
                int[] at = cellOfSail(sail, x, y, z);
                assertEquals(
                    cell.getValue(),
                    SAILS[sail][at[1]][at[2]].charAt(at[0]),
                    "sail " + sail + ", cell " + at[0] + "," + at[1] + "," + at[2]);
            }
        }
    }

    @Test
    void theOffsetsPutEverySailCellWhereItsMirrorStands() {
        Map<Long, Character> writtenOut = sailLiteral();
        for (int sail = 0; sail < 8; sail++) {
            boolean mirrorA = (sail & 4) != 0, mirrorB = (sail & 2) != 0, mirrorC = (sail & 1) != 0;
            int[] offsets = MiracleTopSecondFormGeometry.sailOffset(sail);
            for (Map.Entry<Long, Character> cell : writtenOut.entrySet()) {
                long value = cell.getKey();
                int x = (int) (value >> 14) - 64, y = (int) ((value >> 7) & 127) - 64, z = ((int) value & 127) - 64;
                // Where the mirrored cell stands from the controller: right and down as the shape has x and z, and back
                // counted from the controller, which is level with the middle of the bubble and CORE_RADIUS in front of
                // it.
                long standsAt = key(mirrorA ? -x : x, mirrorB ? -z : z, CORE_RADIUS - (mirrorC ? -y : y));
                int[] at = cellOfSail(sail, x, y, z);
                assertEquals(
                    standsAt,
                    placed(offsets, at[0], at[1], at[2]),
                    "sail " + sail + ", cell " + at[0] + "," + at[1] + "," + at[2]);
            }
        }
    }

    @Test
    void theEightSailsHaveEachACellToItself() {
        Set<Long> taken = new HashSet<>();
        long cells = 0;
        for (int sail = 0; sail < 8; sail++) {
            Map<Long, Character> piece = placed(SAILS[sail], MiracleTopSecondFormGeometry.sailOffset(sail));
            cells += piece.size();
            for (long cell : piece.keySet()) {
                assertFalse(taken.contains(cell), "sail " + sail + " shares a cell with another sail");
                taken.add(cell);
            }
        }
        assertEquals(8L * 1480, cells, "blocks in the eight sails");
        assertEquals(8, SAIL_PIECES.length, "sail pieces");
        assertEquals("secondFormSail" + 5 + "MiracleTopExp", SAIL_PIECES[5], "the name of a sail piece");
    }

    // endregion

    // region The core, and the core among the sails

    @Test
    void theCoreIsWhatTheRulesComeTo() {
        assertSameCells(coreByRule(), coreLiteral(), "the core");
    }

    @Test
    void theCoreHasTheAgreedMakeUp() {
        Map<Long, Character> cells = coreLiteral();

        assertEquals(179, count(cells, BUBBLE), "bubble");
        assertEquals(308, count(cells, AIR), "air in the gap");
        assertEquals(119, count(cells, HATCH), "frame and rods that take a hatch");
        assertEquals(1, count(cells, CONTROLLER), "controller");
        assertEquals(11, CORE.length, "rows");
        for (String[] row : CORE) {
            assertEquals(11, row.length, "slices in a row");
            for (String slice : row) assertEquals(11, slice.length(), "cells along a slice");
        }
    }

    @Test
    void theControllerIsInTheMiddleOfTheForemostSliceOfTheCore() {
        assertEquals(CONTROLLER, CORE_SHAPE[CORE_RADIUS][0].charAt(CORE_RADIUS), "the cell of the controller");
        assertEquals(key(0, 0, 0), placed(CORE_OFFSET, CORE_RADIUS, CORE_RADIUS, 0), "where that cell is placed");
        assertEquals(1, count(placed(CORE_SHAPE, CORE_OFFSET), CONTROLLER), "controllers in the core");
        for (String[][] sail : SAILS) {
            assertEquals(0, count(placed(sail, new int[] { 0, 0, 0 }), CONTROLLER), "controllers in a sail");
        }
    }

    @Test
    void theCoreStretchesLevelWithTheControllerTenCellsBack() {
        Map<Long, Character> core = placed(CORE_SHAPE, CORE_OFFSET);
        int foremost = Integer.MAX_VALUE, farthest = Integer.MIN_VALUE;
        for (long cell : core.keySet()) {
            int back = ((int) cell & 127) - 64;
            foremost = Math.min(foremost, back);
            farthest = Math.max(farthest, back);
        }
        // Counted backwards from the controller: the controller itself, and ten cells behind it.
        assertEquals(0, foremost, "the foremost cell of the core");
        assertEquals(2 * CORE_RADIUS, farthest, "the farthest cell of the core");
    }

    @Test
    void theCoreAndTheSailsNeverClaimTheSameCell() {
        Set<Long> core = placed(CORE_SHAPE, CORE_OFFSET).keySet();
        for (int sail = 0; sail < 8; sail++) {
            for (long cell : placed(SAILS[sail], MiracleTopSecondFormGeometry.sailOffset(sail)).keySet()) {
                assertFalse(core.contains(cell), "sail " + sail + " claims a cell of the core");
            }
        }
    }

    @Test
    void theGravityBeamsStopShortOfTheBubble() {
        Set<Long> beams = new HashSet<>();
        for (int sail = 0; sail < 8; sail++) {
            for (Map.Entry<Long, Character> cell : placed(SAILS[sail], MiracleTopSecondFormGeometry.sailOffset(sail))
                .entrySet()) {
                if (cell.getValue() == BEAM) {
                    long placedAt = cell.getKey();
                    // Placed positions count back from the controller; cells of the bubble are named from its middle,
                    // which is level with the controller and CORE_RADIUS behind it.
                    beams.add(
                        key(
                            (int) (placedAt >> 14) - 64,
                            ((int) ((placedAt >> 7) & 127)) - 64,
                            ((int) placedAt & 127) - 64 - CORE_RADIUS));
                }
            }
        }
        assertEquals(40, beams.size(), "cells of the eight gravity beams");
        for (long beam : beams) {
            int x = (int) (beam >> 14) - 64, y = (int) ((beam >> 7) & 127) - 64, z = (int) (beam & 127) - 64;
            assertTrue(
                offBubble(x, y, z, bubble()) >= 2,
                "the beam cell " + x + "," + y + "," + z + " touches the bubble");
        }
    }

    @Test
    void theCorePieceHasANameOfItsOwnAmongTheSails() {
        assertEquals("secondFormCoreMiracleTopExp", CORE_PIECE);
        for (String sail : SAIL_PIECES) {
            assertFalse(sail.equals(CORE_PIECE), "a sail is named like the core");
        }
    }

    // endregion

    // region The shape in the world

    /** The three coordinates a cell is named by. */
    private static int[] xyz(long cell) {
        return new int[] { (int) (cell >> 14) - 64, ((int) ((cell >> 7) & 127)) - 64, ((int) cell & 127) - 64 };
    }

    /** The whole shape by the rules, drawn the way the literal is: the controller on top of the core. */
    private static Map<Long, Character> shapeByRule() {
        Map<Long, Character> cells = coreByRule();
        Map<Long, Character> sail = sailByRule();
        for (int t = 4; t <= 8; t++) {
            sail.put(key(t, t, t), BEAM);
        }
        for (int number = 0; number < 8; number++) {
            for (Map.Entry<Long, Character> cell : sail.entrySet()) {
                int[] at = xyz(cell.getKey());
                cells.put(
                    key(
                        (number & 4) != 0 ? -at[0] : at[0],
                        (number & 2) != 0 ? -at[1] : at[1],
                        (number & 1) != 0 ? -at[2] : at[2]),
                    cell.getValue());
            }
        }
        return cells;
    }

    /** The whole shape as the machine places it, in the world of a controller that faces {@code facing}. */
    private static Map<Long, Character> shapeInWorld(ForgeDirection facing) {
        Map<Long, Character> cells = placed(CORE_SHAPE, CORE_OFFSET);
        for (int sail = 0; sail < 8; sail++) {
            cells.putAll(placed(SAILS[sail], MiracleTopSecondFormGeometry.sailOffset(sail)));
        }
        Map<Long, Character> world = new HashMap<>();
        ExtendedFacing turned = ExtendedFacing.of(facing);
        for (Map.Entry<Long, Character> cell : cells.entrySet()) {
            int[] at = new int[3];
            turned.getWorldOffset(xyz(cell.getKey()), at);
            world.put(key(at[0], at[1], at[2]), cell.getValue());
        }
        return world;
    }

    /**
     * The shape by the rules as it has to stand in the world of a controller facing {@code facing}: turned from the
     * drawing so that the face the controller is on looks the way the controller does. The axes of the drawing may run
     * along any sides at right angles to it, the shape is the same from every side.
     */
    private static Map<Long, Character> drawnInWorld(Map<Long, Character> drawn, ForgeDirection facing) {
        int[] front = { facing.offsetX, facing.offsetY, facing.offsetZ };
        int[] side = front[1] != 0 ? new int[] { 1, 0, 0 } : new int[] { 0, 1, 0 };
        int[] across = { front[1] * side[2] - front[2] * side[1], front[2] * side[0] - front[0] * side[2],
            front[0] * side[1] - front[1] * side[0] };
        Map<Long, Character> world = new HashMap<>();
        for (Map.Entry<Long, Character> cell : drawn.entrySet()) {
            int[] at = xyz(cell.getKey());
            // Up in the drawing, towards the controller, is the way the controller faces in the world.
            world.put(
                key(
                    at[0] * side[0] + (at[1] - CORE_RADIUS) * front[0] + at[2] * across[0],
                    at[0] * side[1] + (at[1] - CORE_RADIUS) * front[1] + at[2] * across[1],
                    at[0] * side[2] + (at[1] - CORE_RADIUS) * front[2] + at[2] * across[2]),
                cell.getValue());
        }
        return world;
    }

    @Test
    void theCoreIsBuiltOnTheBackOfTheControllerWhicheverWayItFaces() {
        for (ForgeDirection facing : FACINGS) {
            Map<Long, Character> world = shapeInWorld(facing);
            ForgeDirection back = facing.getOpposite();
            for (int step = 0; step <= 2 * CORE_RADIUS; step++) {
                assertTrue(
                    world.containsKey(key(step * back.offsetX, step * back.offsetY, step * back.offsetZ)),
                    "facing " + facing.name() + ": the core lacks the cell " + step + " behind the controller");
            }
            assertFalse(
                world.containsKey(key(facing.offsetX, facing.offsetY, facing.offsetZ)),
                "facing " + facing.name() + ": a cell stands right in front of the controller");
            assertFalse(
                world.containsKey(
                    key(
                        (2 * CORE_RADIUS + 1) * back.offsetX,
                        (2 * CORE_RADIUS + 1) * back.offsetY,
                        (2 * CORE_RADIUS + 1) * back.offsetZ)),
                "facing " + facing.name() + ": the core reaches farther than ten cells behind the controller");
        }
    }

    @Test
    void theShapeStandsAsDrawnWhicheverWayTheControllerFaces() {
        Map<Long, Character> drawn = shapeByRule();
        for (ForgeDirection facing : FACINGS) {
            assertSameCells(drawnInWorld(drawn, facing), shapeInWorld(facing), "a controller facing " + facing.name());
        }
    }

    // endregion
}
