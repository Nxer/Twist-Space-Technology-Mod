package com.Nxer.TwistSpaceTechnology.common.machine.miracletop;

import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER_A;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER_B;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER_C;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER_OFFSET_A;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER_OFFSET_B;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER_OFFSET_C;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.MAIN_CORE_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.RING_DEPTH;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.RING_DEPTH_STEP;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.RING_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.RING_SIZE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.SIDE_COUNT;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.SIDE_DOWN;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.SIDE_EAST;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.SIDE_NORTH;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.SIDE_SOUTH;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.SIDE_UP;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.SIDE_WEST;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import net.minecraftforge.common.util.ForgeDirection;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;

class MiracleTopRingGeometryTest {

    /** Casing and coil of the ring piece: they fully hide whatever is behind them. */
    private static final Set<Character> SOLID = new HashSet<>(Arrays.asList('A', 'D'));

    @Test
    void meshAtRestLandsExactlyWhereStructureLibPlacesTheBlocks() {
        for (ExtendedFacing facing : ExtendedFacing.VALUES) {
            for (int ring : new int[] { 0, 1, 7, 15 }) {
                for (int a = 0; a < RING_SIZE; a++) {
                    for (int b = 0; b < RING_SIZE; b++) {
                        for (int c = 0; c < RING_DEPTH; c++) {
                            // StructureLib walks a piece from (-horizontalOffset, -verticalOffset, -depthOffset), so
                            // cell (a, b, c) of ring i sits at controller + W(a - 10, b - 10, c + 8i) while the carrier
                            // sits at controller + W(carrier offsets). Both are cell corners, so the half blocks
                            // cancel.
                            int[] expected = new int[3];
                            facing.getWorldOffset(
                                new int[] { a - RING_SIZE / 2 - CARRIER_OFFSET_A, b - RING_SIZE / 2 - CARRIER_OFFSET_B,
                                    c + RING_DEPTH_STEP * ring - CARRIER_OFFSET_C },
                                expected);
                            int[] min = MiracleTopRingGeometry.cellMinCorner(facing, a, b, c);
                            Vector3f actual = new Vector3f(min[0], min[1], min[2]);
                            MiracleTopRingGeometry.spinMatrix(0F, 0F, 0F, facing, ring, 0F)
                                .transformPosition(actual);

                            String where = facing.getName2() + " ring "
                                + ring
                                + " cell ("
                                + a
                                + ", "
                                + b
                                + ", "
                                + c
                                + ")";
                            assertEquals(expected[0], actual.x, 1E-5F, where);
                            assertEquals(expected[1], actual.y, 1E-5F, where);
                            assertEquals(expected[2], actual.z, 1E-5F, where);
                        }
                    }
                }
            }
        }
    }

    @Test
    void spinIsARigidRotationAboutTheAxisOfItsOwnRing() {
        int ring = 3;
        for (ExtendedFacing facing : ExtendedFacing.VALUES) {
            Matrix4f spin = MiracleTopRingGeometry.spinMatrix(0F, 0F, 0F, facing, ring, 0.7F);

            // A proper rotation: orthonormal axes and determinant +1, never a mirror.
            Matrix3f linear = new Matrix3f(spin);
            assertEquals(1F, linear.determinant(), 1E-5F, facing.getName2());
            assertIdentity(
                new Matrix3f(linear).transpose()
                    .mul(linear),
                facing.getName2());

            // The centre of ring 0 is the pivot of the spin, and it is carried onto the centre of the spun ring.
            // Everything is expressed against the min corner of the carrier, the frame the mesh is built in.
            int[] ring0Center = MiracleTopRingGeometry.ringCenterOffset(facing, 0);
            int[] center = MiracleTopRingGeometry.ringCenterOffset(facing, ring);
            Vector3f pivot = new Vector3f(ring0Center[0] + 0.5F, ring0Center[1] + 0.5F, ring0Center[2] + 0.5F);
            Vector3f ringCenter = new Vector3f(center[0] + 0.5F, center[1] + 0.5F, center[2] + 0.5F);
            Vector3f pivotSpun = spin.transformPosition(new Vector3f(pivot));
            assertEquals(ringCenter.x, pivotSpun.x, 1E-4F, facing.getName2());
            assertEquals(ringCenter.y, pivotSpun.y, 1E-4F, facing.getName2());
            assertEquals(ringCenter.z, pivotSpun.z, 1E-4F, facing.getName2());

            // Every cell keeps its distance to the centre of the ring it ends up in.
            for (int a = 0; a < RING_SIZE; a += 2) {
                for (int b = 0; b < RING_SIZE; b += 2) {
                    for (int c = 0; c < RING_DEPTH; c++) {
                        Vector3f before = cellCenter(facing, a, b, c);
                        Vector3f after = spin.transformPosition(new Vector3f(before));
                        String where = facing.getName2() + " cell (" + a + ", " + b + ", " + c + ")";
                        assertEquals(before.distance(pivot), after.distance(ringCenter), 1E-4F, where);
                    }
                }
            }
        }
    }

    @Test
    void positiveAngleTurnsClockwiseForAPlayerFacingTheController() {
        // A south-facing controller is looked at from the south, looking north: the player's right is +X, up is +Y.
        ExtendedFacing facing = ExtendedFacing.of(ForgeDirection.SOUTH);
        Matrix4f spin = MiracleTopRingGeometry.spinMatrix(0F, 0F, 0F, facing, 0, 0.01F);

        Vector3f rightEnd = cellCenter(facing, RING_SIZE - 1, RING_SIZE / 2, 1);
        Vector3f topEnd = cellCenter(facing, RING_SIZE / 2, 0, 1);
        Vector3f rightMoved = spin.transformPosition(new Vector3f(rightEnd))
            .sub(rightEnd);
        Vector3f topMoved = spin.transformPosition(new Vector3f(topEnd))
            .sub(topEnd);

        assertTrue(rightMoved.y < 0F, "the right end of the ring must move down");
        assertTrue(topMoved.x > 0F, "the top end of the ring must move right");
    }

    @Test
    void structureSidesMapOntoWorldSidesThroughTheFacing() {
        // Facing north: a = west, b = down, c = south. Facing south: a = east, c = north. Facing up: b = south, c =
        // down.
        assertEquals(SIDE_DOWN, MiracleTopRingGeometry.worldSide(ExtendedFacing.DEFAULT, SIDE_DOWN));
        assertEquals(SIDE_UP, MiracleTopRingGeometry.worldSide(ExtendedFacing.DEFAULT, SIDE_UP));
        assertEquals(SIDE_NORTH, MiracleTopRingGeometry.worldSide(ExtendedFacing.DEFAULT, SIDE_NORTH));
        assertEquals(SIDE_SOUTH, MiracleTopRingGeometry.worldSide(ExtendedFacing.DEFAULT, SIDE_SOUTH));
        assertEquals(SIDE_EAST, MiracleTopRingGeometry.worldSide(ExtendedFacing.DEFAULT, SIDE_WEST));
        assertEquals(SIDE_WEST, MiracleTopRingGeometry.worldSide(ExtendedFacing.DEFAULT, SIDE_EAST));

        ExtendedFacing south = ExtendedFacing.of(ForgeDirection.SOUTH);
        assertEquals(SIDE_EAST, MiracleTopRingGeometry.worldSide(south, SIDE_EAST));
        assertEquals(SIDE_WEST, MiracleTopRingGeometry.worldSide(south, SIDE_WEST));
        assertEquals(SIDE_NORTH, MiracleTopRingGeometry.worldSide(south, SIDE_SOUTH));
        assertEquals(SIDE_SOUTH, MiracleTopRingGeometry.worldSide(south, SIDE_NORTH));

        ExtendedFacing up = ExtendedFacing.of(ForgeDirection.UP);
        assertEquals(SIDE_SOUTH, MiracleTopRingGeometry.worldSide(up, SIDE_DOWN));
        assertEquals(SIDE_UP, MiracleTopRingGeometry.worldSide(up, SIDE_NORTH));
    }

    @Test
    void solidKeepsItsFaceTowardsGlassWhileGlassHidesItsFaceTowardsSolid() {
        int[][][] sides = MiracleTopRingGeometry.visibleSides(new String[][] { { "D", "E" } }, SOLID);

        assertEquals(allSides(), sides[0][0][0]);
        assertEquals(allSides() & ~(1 << SIDE_NORTH), sides[0][0][1]);
    }

    @Test
    void neighbouringSolidsAndConnectedGlassHideTheFacesBetweenThem() {
        int[][][] solids = MiracleTopRingGeometry.visibleSides(new String[][] { { "D", "A" } }, SOLID);
        assertEquals(allSides() & ~(1 << SIDE_SOUTH), solids[0][0][0]);
        assertEquals(allSides() & ~(1 << SIDE_NORTH), solids[0][0][1]);

        int[][][] glasses = MiracleTopRingGeometry.visibleSides(new String[][] { { "E", "E" } }, SOLID);
        assertEquals(allSides() & ~(1 << SIDE_SOUTH), glasses[0][0][0]);
        assertEquals(allSides() & ~(1 << SIDE_NORTH), glasses[0][0][1]);
    }

    @Test
    void coilOfTheRealRingOnlyShowsTowardsTheGlass() {
        int[][][] sides = MiracleTopRingGeometry.visibleSides(RING_SHAPE, SOLID);

        // The coil on top of the middle window is enclosed by casing except for its underside.
        assertEquals(1 << SIDE_DOWN, sides[10][1][1]);
        // The window below it touches that coil, casing-free glass to the left and right, and air front and below.
        assertEquals((1 << SIDE_DOWN) | (1 << SIDE_NORTH) | (1 << SIDE_SOUTH), sides[10][2][1]);
        // The front casing over the coil only faces air in front, above and below: casing left and right, coil behind.
        assertEquals((1 << SIDE_DOWN) | (1 << SIDE_UP) | (1 << SIDE_NORTH), sides[10][1][0]);
    }

    @Test
    void realRingNeverDrawsTwoFacesOnTheSameBoundary() {
        int[][][] sides = MiracleTopRingGeometry.visibleSides(RING_SHAPE, SOLID);

        for (int a = 0; a < RING_SIZE; a++) {
            for (int b = 0; b < RING_SIZE; b++) {
                for (int c = 0; c < RING_DEPTH; c++) {
                    int mask = sides[a][b][c];
                    for (int side = 0; side < SIDE_COUNT; side++) {
                        if ((mask & (1 << side)) == 0) continue;
                        int opposite = side ^ 1;
                        int na = a + step(side)[0];
                        int nb = b + step(side)[1];
                        int nc = c + step(side)[2];
                        boolean inside = na >= 0 && na < RING_SIZE
                            && nb >= 0
                            && nb < RING_SIZE
                            && nc >= 0
                            && nc < RING_DEPTH;
                        // Facing air is fine; facing another block, that block must not draw the opposite face too.
                        assertFalse(
                            inside && (sides[na][nb][nc] & (1 << opposite)) != 0,
                            "coincident faces at (" + a + ", " + b + ", " + c + ") side " + side);
                    }
                }
            }
        }
    }

    @Test
    void carrierAnchorSitsOnTubeGlassRightAboveTheCentreColumn() {
        // The carrier is a piece of the machine's structure: quantum glass while it is solid, the carrier while it is
        // virtualised. It has to touch the centre column, because that casing is what carries the notice of the
        // carrier being broken on to the controller once the rest of the tube is air.
        assertTrue(MiracleTopRingGeometry.isTubeGlass(MAIN_CORE_SHAPE, CARRIER_A, CARRIER_B, CARRIER_C));
        assertEquals('C', MAIN_CORE_SHAPE[CARRIER_B + 1][CARRIER_C].charAt(CARRIER_A));
    }

    @Test
    void carrierOffsetNamesTheSameCellFromTheControllerAndFromItself() {
        // The server finds the carrier through its offsets from the controller; the renderer draws every cell from
        // the carrier. They have to agree on where that is, or the ghost rings would spin about a cell that is not
        // the carrier.
        for (ExtendedFacing facing : ExtendedFacing.VALUES) {
            int[] carrier = new int[3];
            facing.getWorldOffset(new int[] { CARRIER_OFFSET_A, CARRIER_OFFSET_B, CARRIER_OFFSET_C }, carrier);
            assertArrayEquals(
                carrier,
                MiracleTopRingGeometry.ringCellOffset(facing, 0, CARRIER_A, CARRIER_B, CARRIER_C),
                facing.getName2());
            assertArrayEquals(
                new int[3],
                MiracleTopRingGeometry.cellMinCorner(facing, CARRIER_A, CARRIER_B, CARRIER_C),
                facing.getName2());
        }
    }

    @Test
    void ringShapeHasTheDocumentedDimensionsAndBlocks() {
        assertEquals(RING_SIZE, RING_SHAPE.length);
        Set<Character> known = new HashSet<>(Arrays.asList('A', 'D', 'E', ' '));
        for (String[] row : RING_SHAPE) {
            assertEquals(RING_DEPTH, row.length);
            for (String slice : row) {
                assertEquals(RING_SIZE, slice.length());
                for (char block : slice.toCharArray()) {
                    assertTrue(known.contains(block), "unexpected block character '" + block + "'");
                }
            }
        }
    }

    @Test
    void ringCellOffsetIsWhereTheRendererDrawsThatCellCountedFromTheController() {
        // The server puts ring blocks back through this offset while the renderer draws them through cellMinCorner and
        // spinMatrix. They have to agree, or a restored ring would not sit where the ghost ring was.
        for (ExtendedFacing facing : ExtendedFacing.VALUES) {
            int[] carrier = new int[3];
            facing.getWorldOffset(new int[] { CARRIER_OFFSET_A, CARRIER_OFFSET_B, CARRIER_OFFSET_C }, carrier);
            for (int ring : new int[] { 0, 1, 15 }) {
                for (int a = 0; a < RING_SIZE; a += 3) {
                    for (int b = 0; b < RING_SIZE; b += 3) {
                        for (int c = 0; c < RING_DEPTH; c++) {
                            int[] min = MiracleTopRingGeometry.cellMinCorner(facing, a, b, c);
                            Vector3f drawn = new Vector3f(min[0], min[1], min[2]);
                            MiracleTopRingGeometry.spinMatrix(0F, 0F, 0F, facing, ring, 0F)
                                .transformPosition(drawn);
                            int[] cell = MiracleTopRingGeometry.ringCellOffset(facing, ring, a, b, c);

                            String where = facing.getName2() + " ring "
                                + ring
                                + " cell ("
                                + a
                                + ", "
                                + b
                                + ", "
                                + c
                                + ")";
                            assertEquals(drawn.x + carrier[0], cell[0], where);
                            assertEquals(drawn.y + carrier[1], cell[1], where);
                            assertEquals(drawn.z + carrier[2], cell[2], where);
                        }
                    }
                }
            }
        }
    }

    @Test
    void ringCellsOfDifferentRingsNeverShareABlock() {
        // Restoring walks every ring under one facing; two rings claiming the same cell would mean the offsets overlap.
        for (ExtendedFacing facing : ExtendedFacing.VALUES) {
            Set<String> taken = new HashSet<>();
            for (int ring = 0; ring < 16; ring++) {
                for (int b = 0; b < RING_SIZE; b++) {
                    for (int c = 0; c < RING_DEPTH; c++) {
                        for (int a = 0; a < RING_SIZE; a++) {
                            if (RING_SHAPE[b][c].charAt(a) == MiracleTopRingGeometry.AIR) continue;
                            int[] cell = MiracleTopRingGeometry.ringCellOffset(facing, ring, a, b, c);
                            assertTrue(
                                taken.add(cell[0] + "," + cell[1] + "," + cell[2]),
                                "rings overlap at " + cell[0] + "," + cell[1] + "," + cell[2]);
                        }
                    }
                }
            }
        }
    }

    private static Vector3f cellCenter(ExtendedFacing facing, int a, int b, int c) {
        int[] min = MiracleTopRingGeometry.cellMinCorner(facing, a, b, c);
        return new Vector3f(min[0] + 0.5F, min[1] + 0.5F, min[2] + 0.5F);
    }

    private static int[] step(int side) {
        int[][] steps = { { 0, 1, 0 }, { 0, -1, 0 }, { 0, 0, -1 }, { 0, 0, 1 }, { -1, 0, 0 }, { 1, 0, 0 } };
        return steps[side];
    }

    private static int allSides() {
        return (1 << SIDE_COUNT) - 1;
    }

    private static void assertIdentity(Matrix3f matrix, String message) {
        float[] values = new float[9];
        matrix.get(values);
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                assertEquals(row == column ? 1F : 0F, values[row * 3 + column], 1E-5F, message);
            }
        }
    }
}
