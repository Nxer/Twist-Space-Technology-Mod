package com.Nxer.TwistSpaceTechnology.common.machine.miracletop;

import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.AIR;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.BARRIER_RADIUS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.BARRIER_SIDES;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.BARRIER_TEXTURE_PER_SIDE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.BARRIER_TILE_LENGTH;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER_A;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER_B;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER_C;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER_OFFSET_A;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER_OFFSET_B;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER_OFFSET_C;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.END_CORE_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.MAIN_CORE_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.MAX_RINGS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.MIDDLE_CORE_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.RING_DEPTH_STEP;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.RING_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.RING_SIZE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.TUBE_START_SLICE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;

/**
 * The tube of quantum glass around the centre column of the shaft, which the machine virtualises, and the force field
 * the client draws in its place.
 */
class MiracleTopShaftGeometryTest {

    @Test
    void tubeGlassIsTheQuantumGlassInsideTheThreeByThreeAroundTheAxis() {
        String[][][] pieces = { MAIN_CORE_SHAPE, MIDDLE_CORE_SHAPE, END_CORE_SHAPE };
        int[] expectedCells = { 40, 64, 0 };

        for (int piece = 0; piece < pieces.length; piece++) {
            String[][] tube = MiracleTopRingGeometry.tubeGlassOf(pieces[piece]);
            String[][] without = MiracleTopRingGeometry.withoutTubeGlass(pieces[piece], 'L');
            int cells = 0;

            for (int b = 0; b < RING_SIZE; b++) {
                for (int c = 0; c < pieces[piece][b].length; c++) {
                    for (int a = 0; a < RING_SIZE; a++) {
                        char symbol = pieces[piece][b][c].charAt(a);
                        boolean crossSection = Math.abs(a - RING_SIZE / 2) <= 1 && Math.abs(b - RING_SIZE / 2) <= 1;
                        boolean expected = symbol == 'E' && crossSection;
                        String where = "piece " + piece + " cell (" + a + ", " + b + ", " + c + ")";

                        assertEquals(expected, MiracleTopRingGeometry.isTubeGlass(pieces[piece], a, b, c), where);
                        assertEquals(expected ? 'E' : AIR, tube[b][c].charAt(a), where);
                        assertEquals(expected ? 'L' : symbol, without[b][c].charAt(a), where);
                        if (expected) cells++;
                    }
                }
            }
            assertEquals(expectedCells[piece], cells, "piece " + piece);
        }
    }

    @Test
    void virtualisedShaftKeepsEverythingButTheTube() {
        // Ring 0: the controller, the hatches around it, the coil cross with its corner glass and the casing plate all
        // sit in front of the tube and must not be touched by a virtualise or a restore.
        String[][] main = MiracleTopRingGeometry.withoutTubeGlass(MAIN_CORE_SHAPE, 'L');
        for (int c = 0; c < TUBE_START_SLICE; c++) {
            for (int b = 0; b < RING_SIZE; b++) {
                assertEquals(MAIN_CORE_SHAPE[b][c], main[b][c], "ring 0 slice " + c + " row " + b);
            }
        }
        assertEquals(12, glassIn(main), "the corner glass of the coil cross in ring 0 stays solid");

        // A middle ring is tube and nothing else, so no glass is left there.
        assertEquals(0, glassIn(MiracleTopRingGeometry.withoutTubeGlass(MIDDLE_CORE_SHAPE, 'L')));

        // The end cap is the mirror image of the first slice of ring 0: its corner glass is not tube either.
        String[][] end = MiracleTopRingGeometry.withoutTubeGlass(END_CORE_SHAPE, 'L');
        assertEquals(END_CORE_SHAPE.length, end.length);
        for (int b = 0; b < END_CORE_SHAPE.length; b++) {
            for (int c = 0; c < END_CORE_SHAPE[b].length; c++) {
                assertEquals(END_CORE_SHAPE[b][c], end[b][c], "end cap row " + b + " slice " + c);
            }
        }
    }

    @Test
    void tubeCellsTouchNoRingBlockAndHandOneCellToTheCarrier() {
        // Putting the tube back walks its cells under the recorded facing, right after the ring cells. A cell claimed
        // by both, or claimed twice, would mean a block written over another. The one exception is the carrier: while
        // the machine is virtualised it stands in one cell of the tube of ring 0, and while the machine is solid that
        // very cell is tube glass again.
        for (ExtendedFacing facing : ExtendedFacing.VALUES) {
            Set<String> rings = cells(facing, 0, MAX_RINGS, RING_SHAPE);
            int[] carrier = new int[3];
            facing.getWorldOffset(new int[] { CARRIER_OFFSET_A, CARRIER_OFFSET_B, CARRIER_OFFSET_C }, carrier);

            Set<String> tube = new HashSet<>();
            for (int ring = 0; ring < MAX_RINGS - 1; ring++) {
                tube.addAll(cells(facing, ring, ring + 1, tubeOfRing(ring)));
            }
            // 40 cells in ring 0, 64 in each of the fourteen middle rings.
            assertEquals(40 + 64 * (MAX_RINGS - 2), tube.size(), facing.getName2());
            for (String cell : tube) {
                assertFalse(rings.contains(cell), facing.getName2() + ": tube cell " + cell + " is a ring cell");
            }
            assertTrue(
                cells(facing, 0, 1, tubeOfRing(0)).contains(key(carrier)),
                facing.getName2() + ": the carrier does not stand in the tube of ring 0");
        }
    }

    @Test
    void virtualisedTubeOfTheFirstRingIsAirButForTheCarrier() {
        String[][] solid = tubeOfRing(0);
        String[][] plain = MiracleTopRingGeometry.withoutTubeGlass(solid, 'L');
        String[][] air = MiracleTopRingGeometry.carrierTubeAir(solid, 'L');
        int carriers = 0;

        for (int b = 0; b < solid.length; b++) {
            for (int c = 0; c < solid[b].length; c++) {
                for (int a = 0; a < solid[b][c].length(); a++) {
                    boolean carrierCell = a == CARRIER_A && b == CARRIER_B && c == CARRIER_C;
                    assertEquals(
                        carrierCell ? CARRIER : plain[b][c].charAt(a),
                        air[b][c].charAt(a),
                        "ring 0 cell (" + a + ", " + b + ", " + c + ")");
                    if (air[b][c].charAt(a) == CARRIER) carriers++;
                }
            }
        }
        // The forty glass cells leave thirty-nine cells of air behind, the fortieth being the carrier's.
        assertEquals(1, carriers);

        // No solid shape names the carrier. A restore writes every symbol of them as a block, so one in there would
        // leave a carrier behind when the animation is switched off.
        String[][][] pieces = { RING_SHAPE, MAIN_CORE_SHAPE, MIDDLE_CORE_SHAPE, END_CORE_SHAPE, solid, tubeOfRing(1) };
        for (String[][] piece : pieces) {
            for (String[] row : piece) {
                for (String slice : row) {
                    assertEquals(-1, slice.indexOf(CARRIER), slice);
                }
            }
        }
    }

    @Test
    void barrierSpansExactlyTheSlicesThatHoldTubeGlass() {
        for (int rings = 2; rings <= MAX_RINGS; rings++) {
            int first = Integer.MAX_VALUE;
            int last = Integer.MIN_VALUE;
            for (int ring = 0; ring < rings - 1; ring++) {
                String[][] tube = tubeOfRing(ring);
                for (int b = 0; b < tube.length; b++) {
                    for (int c = 0; c < tube[b].length; c++) {
                        for (int a = 0; a < tube[b][c].length(); a++) {
                            if (tube[b][c].charAt(a) == AIR) continue;
                            int slice = c + RING_DEPTH_STEP * ring;
                            first = Math.min(first, slice);
                            last = Math.max(last, slice);
                        }
                    }
                }
            }
            String where = rings + " rings";

            assertEquals(first, TUBE_START_SLICE, where);
            assertEquals(last, MiracleTopRingGeometry.tubeEndSlice(rings), where);
            // The tube covers the first slice of glass up to the face of the slice after the last one.
            assertEquals(last + 1 - first, MiracleTopRingGeometry.tubeLength(rings), 1E-5F, where);
        }
    }

    @Test
    void barrierSpansTheTubeGlassFromFaceToFaceOnTheAxis() {
        for (ExtendedFacing facing : ExtendedFacing.VALUES) {
            // Direction of the machine axis, and where the controller cell sits, both counted from the carrier cell.
            int[] back = new int[3];
            facing.getWorldOffset(new int[] { 0, 0, 1 }, back);
            int[] controller = MiracleTopRingGeometry.cellMinCorner(facing, RING_SIZE / 2, RING_SIZE / 2, 0);
            for (int rings : new int[] { 2, 5, MAX_RINGS }) {
                // Where the tube glass really is, as distances along the axis: the nearest face of its first cell and
                // the farthest face of its last. Read off the cells the server removes, not off any slice arithmetic.
                // A cell is the unit cube that starts at its min corner; along the axis it reaches from one corner to
                // the opposite one, which is a step with or against the axis depending on how the machine is turned.
                float glassFrom = Float.MAX_VALUE;
                float glassTo = -Float.MAX_VALUE;
                for (int ring = 0; ring < rings - 1; ring++) {
                    String[][] tube = tubeOfRing(ring);
                    for (int b = 0; b < tube.length; b++) {
                        for (int c = 0; c < tube[b].length; c++) {
                            for (int a = 0; a < tube[b][c].length(); a++) {
                                if (tube[b][c].charAt(a) == AIR) continue;
                                float here = alongAxis(
                                    back,
                                    MiracleTopRingGeometry.ringCellOffset(facing, ring, a, b, c));
                                float opposite = here + back[0] + back[1] + back[2];
                                glassFrom = Math.min(glassFrom, Math.min(here, opposite));
                                glassTo = Math.max(glassTo, Math.max(here, opposite));
                            }
                        }
                    }
                }
                String where = facing.getName2() + " with " + rings + " rings";

                Matrix4f still = MiracleTopRingGeometry.barrierMatrix(0F, 0F, 0F, facing, rings, 0F);
                Vector3f start = still.transformPosition(new Vector3f(0F, 0F, 0F));
                Vector3f end = still.transformPosition(new Vector3f(0F, MiracleTopRingGeometry.tubeLength(rings), 0F));
                assertEquals(glassFrom, alongAxis(back, controller, start), 1E-4F, where);
                assertEquals(glassTo, alongAxis(back, controller, end), 1E-4F, where);
                // Both ends sit on the axis, the line through the centre of the cells on it.
                assertOnAxis(back, controller, start, where);
                assertOnAxis(back, controller, end, where);
            }
        }
    }

    @Test
    void barrierTurnsWithoutDistorting() {
        for (ExtendedFacing facing : ExtendedFacing.VALUES) {
            for (int rings : new int[] { 2, 5, MAX_RINGS }) {
                String where = facing.getName2() + " with " + rings + " rings";

                Matrix4f turned = MiracleTopRingGeometry.barrierMatrix(3.5F, -2F, 7F, facing, rings, 1.1F);
                assertProperRotation(turned, where);

                // Spun or not, every vertex keeps its height along the axis and its distance to it.
                float[] vertices = MiracleTopRingGeometry.barrierVertices(rings);
                Vector3f base = turned.transformPosition(new Vector3f(0F, 0F, 0F));
                Vector3f axis = turned.transformPosition(new Vector3f(0F, 1F, 0F))
                    .sub(base);
                for (int at = 0; at < vertices.length; at += 5) {
                    Vector3f offset = turned
                        .transformPosition(new Vector3f(vertices[at], vertices[at + 1], vertices[at + 2]))
                        .sub(base);
                    float along = offset.dot(axis);
                    assertEquals(vertices[at + 1], along, 1E-4F, where);
                    assertEquals(
                        BARRIER_RADIUS,
                        offset.sub(new Vector3f(axis).mul(along))
                            .length(),
                        1E-4F,
                        where);
                }
            }
        }
    }

    @Test
    void barrierQuadsFaceOutwardsAndCloseThePatternRoundTheTube() {
        for (int rings : new int[] { 2, 9, MAX_RINGS }) {
            float[] vertices = MiracleTopRingGeometry.barrierVertices(rings);
            float tiles = MiracleTopRingGeometry.barrierTiles(rings);
            assertEquals(BARRIER_SIDES * 4 * 5, vertices.length, rings + " rings");
            float widest = 0F;

            for (int quad = 0; quad < BARRIER_SIDES; quad++) {
                int at = quad * 20;
                String where = rings + " rings, quad " + quad;
                Vector3f corner0 = corner(vertices, at);
                Vector3f corner1 = corner(vertices, at + 5);
                Vector3f corner2 = corner(vertices, at + 10);
                Vector3f corner3 = corner(vertices, at + 15);

                // Wound counter-clockwise seen from outside: the front face of each quad looks away from the axis.
                Vector3f normal = new Vector3f(corner1).sub(corner0)
                    .cross(new Vector3f(corner2).sub(corner0));
                assertTrue(normal.dot(new Vector3f(corner0.x, 0F, corner0.z)) > 0F, where + " faces inwards");

                // One facet takes its share of the texture width, between the bottom of the tube and the top.
                assertEquals(vertices[at + 3], vertices[at + 8], 1E-6F, where);
                assertEquals(vertices[at + 13], vertices[at + 18], 1E-6F, where);
                assertEquals(BARRIER_TEXTURE_PER_SIDE, Math.abs(vertices[at + 18] - vertices[at + 3]), 1E-6F, where);
                assertEquals(0F, Math.min(vertices[at + 4], vertices[at + 9]), 1E-6F, where);
                assertEquals(tiles, Math.max(vertices[at + 14], vertices[at + 19]), 1E-6F, where);
                widest = Math.max(widest, Math.max(vertices[at + 3], vertices[at + 18]));
            }

            // A whole number of tiles round the tube: the pattern meets itself without a seam.
            assertEquals(Math.rint(widest), widest, 1E-4F, rings + " rings");
            assertEquals(Math.rint(tiles), tiles, 1E-6F, rings + " rings");
        }
    }

    @Test
    void barrierTileKeepsTheHexagonsRegular() {
        // The texture holds three hexagons across and four down. For them to be regular, the tile has to be sqrt(3)/2
        // as wide as it is long, and its width is what a facet gets of the circumference.
        float tileWidth = (float) (2 * Math.PI * BARRIER_RADIUS / (BARRIER_SIDES * BARRIER_TEXTURE_PER_SIDE));
        assertEquals(2 / Math.sqrt(3), BARRIER_TILE_LENGTH / tileWidth, 1E-5);
    }

    @Test
    void tubeBaseAndAxisAreTheLengthAxisOfTheTubeMesh() {
        // The ring glass is sorted against the tube through these two, so they have to be the very line the mesh is
        // built on: the centre of its first slice, and the direction its length runs in.
        for (ExtendedFacing facing : ExtendedFacing.VALUES) {
            for (float spin : new float[] { 0F, 0.7F, 2.9F }) {
                Matrix4f tube = MiracleTopRingGeometry.barrierMatrix(3F, -4F, 5F, facing, 8, spin);
                String where = facing.getName2() + " spun " + spin;
                Vector3f base = onTube(tube, 0F, 0F);
                Vector3f axis = onTube(tube, 1F, 0F).sub(base);

                assertEquals(
                    0F,
                    MiracleTopRingGeometry.tubeBase(tube, new Vector3f())
                        .sub(base)
                        .length(),
                    1E-5F,
                    where);
                assertEquals(
                    0F,
                    MiracleTopRingGeometry.tubeAxis(tube, new Vector3f())
                        .sub(axis)
                        .length(),
                    1E-5F,
                    where);
            }
        }
    }

    @Test
    void glassBehindTheTubeIsBehindItFromEveryFacing() {
        for (ExtendedFacing facing : ExtendedFacing.VALUES) {
            for (int rings : new int[] { 2, 8, MAX_RINGS }) {
                float half = MiracleTopRingGeometry.tubeLength(rings) / 2F;
                for (float spin : new float[] { 0F, 0.7F, 2.9F }) {
                    Matrix4f tube = MiracleTopRingGeometry.barrierMatrix(3F, -4F, 5F, facing, rings, spin);
                    String where = facing.getName2() + " with " + rings + " rings, spun " + spin;
                    Vector3f pane = onTube(tube, half, BARRIER_RADIUS + 3F);

                    // Seen from across the tube, the pane lies behind it.
                    assertTrue(sight(onTube(tube, half, -BARRIER_RADIUS - 6F), pane, tube, rings), where);
                    // Seen from its own side it lies in front, however close to the tube the eye stands.
                    assertFalse(sight(onTube(tube, half, BARRIER_RADIUS + 9F), pane, tube, rings), where);
                    assertFalse(sight(onTube(tube, half, BARRIER_RADIUS + 1F), pane, tube, rings), where);
                }
            }
        }
    }

    @Test
    void glassBesideTheTubeAndPastItsEndsIsNotBehindIt() {
        int rings = 8;
        Matrix4f tube = MiracleTopRingGeometry.barrierMatrix(0F, 0F, 0F, ExtendedFacing.DEFAULT, rings, 0F);
        float half = MiracleTopRingGeometry.tubeLength(rings) / 2F;
        float beyond = MiracleTopRingGeometry.tubeLength(rings) + 3F;

        // Beside the tube: the sight runs along it, or comes closer but stays clear.
        assertFalse(
            sight(onTube(tube, half, BARRIER_RADIUS + 4F), onTube(tube, half + 6F, BARRIER_RADIUS + 4F), tube, rings));
        assertFalse(
            sight(onTube(tube, half, BARRIER_RADIUS + 9F), onTube(tube, half + 6F, BARRIER_RADIUS + 2F), tube, rings));
        // The endless cylinder would be met, but before the tube begins and after it ends.
        assertFalse(sight(onTube(tube, -3F, 0F), onTube(tube, -3F, BARRIER_RADIUS + 8F), tube, rings));
        assertFalse(sight(onTube(tube, beyond, 0F), onTube(tube, beyond, BARRIER_RADIUS + 8F), tube, rings));
    }

    @Test
    void anOpenEndIsNotAWall() {
        int rings = 8;
        Matrix4f tube = MiracleTopRingGeometry.barrierMatrix(0F, 0F, 0F, ExtendedFacing.DEFAULT, rings, 0F);
        float length = MiracleTopRingGeometry.tubeLength(rings);

        // Along the axis from before the near end into the tube, and from inside the tube out of the far end: the
        // sight passes through an open end both times, which the tube does not have a surface at.
        assertFalse(sight(onTube(tube, -4F, 0F), onTube(tube, 1F, 0F), tube, rings));
        assertFalse(sight(onTube(tube, 1F, 0F), onTube(tube, length + 5F, 0F), tube, rings));
    }

    @Test
    void aSightThatLeavesTheTubeThroughItsWallIsBehindIt() {
        int rings = 8;
        Matrix4f tube = MiracleTopRingGeometry.barrierMatrix(0F, 0F, 0F, ExtendedFacing.DEFAULT, rings, 0F);
        float length = MiracleTopRingGeometry.tubeLength(rings);

        // In through the near open end and out through the side before the pane: the wall is between the eye and the
        // pane, although the sight never came in through a wall.
        assertTrue(sight(onTube(tube, -5F, 0F), onTube(tube, length / 2F, BARRIER_RADIUS + 4F), tube, rings));
        // Standing inside the tube, every pane outside is seen through the wall.
        assertTrue(sight(onTube(tube, 0.5F, 0F), onTube(tube, length + 6F, BARRIER_RADIUS + 4F), tube, rings));
    }

    /** Tube glass of a machine ring: the controller's ring has the short one. */
    private static String[][] tubeOfRing(int ring) {
        return MiracleTopRingGeometry.tubeGlassOf(ring == 0 ? MAIN_CORE_SHAPE : MIDDLE_CORE_SHAPE);
    }

    private static int glassIn(String[][] piece) {
        int count = 0;
        for (String[] row : piece) {
            for (String slice : row) count += slice.length() - slice.replace("E", "")
                .length();
        }
        return count;
    }

    /**
     * World offsets, from the controller, of the blocks of {@code shape} in rings {@code from} (inclusive) to
     * {@code to} (exclusive), each written as a key.
     */
    private static Set<String> cells(ExtendedFacing facing, int from, int to, String[][] shape) {
        Set<String> cells = new HashSet<>();
        for (int ring = from; ring < to; ring++) {
            for (int b = 0; b < shape.length; b++) {
                for (int c = 0; c < shape[b].length; c++) {
                    for (int a = 0; a < shape[b][c].length(); a++) {
                        if (shape[b][c].charAt(a) == AIR) continue;
                        cells.add(key(MiracleTopRingGeometry.ringCellOffset(facing, ring, a, b, c)));
                    }
                }
            }
        }
        return cells;
    }

    private static String key(int[] cell) {
        return cell[0] + "," + cell[1] + "," + cell[2];
    }

    private static Vector3f corner(float[] vertices, int at) {
        return new Vector3f(vertices[at], vertices[at + 1], vertices[at + 2]);
    }

    /**
     * A point in the tube's own frame: {@code along} the axis from its first slice, {@code across} from it sideways.
     */
    private static Vector3f onTube(Matrix4fc tube, float along, float across) {
        return tube.transformPosition(new Vector3f(across, along, 0F));
    }

    private static boolean sight(Vector3f eye, Vector3f point, Matrix4fc tube, int rings) {
        return MiracleTopRingGeometry.sightEntersTube(eye, point, tube, rings);
    }

    /** Distance of a cell corner, counted from the controller cell, along the machine axis. */
    private static float alongAxis(int[] back, int[] fromController) {
        return back[0] * fromController[0] + back[1] * fromController[1] + back[2] * fromController[2];
    }

    /** The same for a point of the mesh in place, counted from the carrier cell like the cell corners are. */
    private static float alongAxis(int[] back, int[] controller, Vector3f point) {
        return back[0] * (point.x - controller[0]) + back[1] * (point.y - controller[1])
            + back[2] * (point.z - controller[2]);
    }

    /** The point lies on the axis, the line through the centre of the controller cell. */
    private static void assertOnAxis(int[] back, int[] controller, Vector3f point, String message) {
        // Take the axial part off the offset from the centre of the controller cell: what is left points sideways.
        // That centre is half a block from the min corner in every axis, which along the axis means half a block
        // with it or against it.
        float along = alongAxis(back, controller, point) - 0.5F * (back[0] + back[1] + back[2]);
        Vector3f sideways = new Vector3f(
            point.x - controller[0] - 0.5F - back[0] * along,
            point.y - controller[1] - 0.5F - back[1] * along,
            point.z - controller[2] - 0.5F - back[2] * along);
        assertEquals(0F, sideways.length(), 1E-4F, message);
    }

    private static void assertProperRotation(Matrix4f matrix, String message) {
        // Orthogonal axes, and a determinant of +1 rather than -1: a pure rotation, never a mirror.
        Matrix3f linear = new Matrix3f(matrix);
        assertEquals(1F, linear.determinant(), 1E-5F, message);
        float[] axes = new float[9];
        new Matrix3f(linear).transpose()
            .mul(linear)
            .get(axes);
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                assertEquals(row == column ? 1F : 0F, axes[row * 3 + column], 1E-5F, message);
            }
        }
    }
}
