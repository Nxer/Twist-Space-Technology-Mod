package com.Nxer.TwistSpaceTechnology.common.machine.miracletop;

import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.END_CORE_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.MAIN_CORE_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.MIDDLE_CORE_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.RING_DEPTH;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.RING_DEPTH_STEP;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.RING_SIZE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.BEAM;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.BOUNDARY_CONSTRICTOR;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.CONSTRICTOR;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.CORE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.HATCH;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.IRIS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SAIL;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SAIL_MAX;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SINGULARITY;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SKELETON;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * The figures the controller's tooltip states, as {@link MiracleTopTooltipNumbers} counts them off the structure
 * literals. The expected numbers were counted by hand from the pieces before this class existed: a ring is the
 * 21 x 21 frame of thickness 3, a sail is the piece {@code SAIL} written out in the literal, and there are eight.
 */
class MiracleTopTooltipNumbersTest {

    @Test
    void aRingIsNinetyTwoCasingsTwentyEightCoilsAndTwentyEightGlass() {
        assertEquals(92, MiracleTopTooltipNumbers.ringCasingCells());
        assertEquals(28, MiracleTopTooltipNumbers.ringCoilCells());
        assertEquals(28, MiracleTopTooltipNumbers.ringGlassCells());
    }

    @Test
    void theFirstShapeTakesHatchesInTwentyCellsRoundTheControllerAndTwentyOneOnTheEndCap() {
        assertEquals(20, MiracleTopTooltipNumbers.hatchCellsRoundController());
        assertEquals(21, MiracleTopTooltipNumbers.hatchCellsOnEndCap());
    }

    @Test
    void theSizeFormulaOfTheFirstShapeIsTheDepthOfItsPieces() {
        // A piece is written row by row with one slice per column, a string of 21 cells each: 21 rows, 8 slices deep
        // for the main core and for a middle core, 3 for the end cap.
        for (String[][] piece : new String[][][] { MAIN_CORE_SHAPE, MIDDLE_CORE_SHAPE, END_CORE_SHAPE }) {
            assertEquals(RING_SIZE, piece.length);
            for (String[] row : piece) {
                for (String slice : row) assertEquals(RING_SIZE, slice.length());
            }
        }
        assertEquals(8, MAIN_CORE_SHAPE[0].length);
        assertEquals(8, MIDDLE_CORE_SHAPE[0].length);
        assertEquals(3, END_CORE_SHAPE[0].length);
        // n is the number of rings minus one: the main core and the end cap always stand, a middle core per ring more.
        for (int rings = 2; rings <= 16; rings++) {
            int depth = 8 + 3 + (rings - 2) * 8;
            assertEquals(depth, RING_DEPTH + RING_DEPTH_STEP * (rings - 1), rings + " rings");
        }
    }

    @Test
    void theBubbleOfTheCoreHasOneHundredSeventyNineCells() {
        assertEquals(179, MiracleTopTooltipNumbers.bubbleCells());
    }

    @Test
    void theFrameOfTheCoreTakesHatchesInOneHundredThirteenCellsAndTheRodsInSixMore() {
        // Three rings round the bubble come to 114 cells, the controller being one of them; six rods of one cell
        // each join the frame to the bubble and take a hatch as well.
        assertEquals(113, MiracleTopTooltipNumbers.frameHatchCells());
        assertEquals(6, MiracleTopTooltipNumbers.rodCells());
        assertEquals(MiracleTopTooltipNumbers.cells(HATCH, CORE), 113 + 6);
    }

    @Test
    void thereAreEightSailsReachingThirtyEightCellsOutOnEitherSide() {
        assertEquals(8, MiracleTopTooltipNumbers.sailCount());
        assertEquals(77, MiracleTopTooltipNumbers.secondShapeSize());
        assertEquals(2 * SAIL_MAX + 1, MiracleTopTooltipNumbers.secondShapeSize());
    }

    @Test
    void theSailsTogetherAreCountedNotOneSail() {
        // One sail: 849 + 354 + 150 + 120 + 3 + 2 = 1478 cells; eight of them: 11824.
        assertEquals(6792, MiracleTopTooltipNumbers.sailCells(SKELETON));
        assertEquals(2832, MiracleTopTooltipNumbers.sailCells(CONSTRICTOR));
        assertEquals(1200, MiracleTopTooltipNumbers.sailCells(BOUNDARY_CONSTRICTOR));
        assertEquals(960, MiracleTopTooltipNumbers.sailCells(IRIS));
        assertEquals(24, MiracleTopTooltipNumbers.sailCells(BEAM));
        assertEquals(16, MiracleTopTooltipNumbers.sailCells(SINGULARITY));
    }

    @Test
    void everySailIsTheWrittenOutSail() {
        // The written-out sail, 36 x 36 x 36, and the eight the geometry derives from it agree block by block.
        assertEquals(849, MiracleTopTooltipNumbers.cells(SKELETON, SAIL));
        assertEquals(354, MiracleTopTooltipNumbers.cells(CONSTRICTOR, SAIL));
        assertEquals(150, MiracleTopTooltipNumbers.cells(BOUNDARY_CONSTRICTOR, SAIL));
        assertEquals(120, MiracleTopTooltipNumbers.cells(IRIS, SAIL));
        assertEquals(3, MiracleTopTooltipNumbers.cells(BEAM, SAIL));
        assertEquals(2, MiracleTopTooltipNumbers.cells(SINGULARITY, SAIL));
        for (char symbol : new char[] { SKELETON, CONSTRICTOR, BOUNDARY_CONSTRICTOR, IRIS, BEAM, SINGULARITY }) {
            assertEquals(
                8 * MiracleTopTooltipNumbers.cells(symbol, SAIL),
                MiracleTopTooltipNumbers.sailCells(symbol),
                "symbol " + symbol);
        }
    }

    @Test
    void noSailTakesAHatch() {
        assertEquals(0, MiracleTopTooltipNumbers.sailCells(HATCH));
    }

    @Test
    void cellsCountsASymbolWhereverItStandsInAPiece() {
        String[][] piece = { { "AA ", " B" }, { "A~" }, {} };
        assertEquals(3, MiracleTopTooltipNumbers.cells('A', piece));
        assertEquals(1, MiracleTopTooltipNumbers.cells('B', piece));
        assertEquals(1, MiracleTopTooltipNumbers.cells('~', piece));
        assertEquals(2, MiracleTopTooltipNumbers.cells(' ', piece));
        assertEquals(0, MiracleTopTooltipNumbers.cells('Z', piece));
    }

    @Test
    void theSpeedOfARingIsGivenInPercent() {
        assertEquals("400", MiracleTopTooltipNumbers.speedPercent(4));
        assertEquals("100", MiracleTopTooltipNumbers.speedPercent(1));
        assertEquals("6400", MiracleTopTooltipNumbers.speedPercent(64));
    }

    @Test
    void ticksAreGivenAsSecondsCutWhereTheDecimalsEnd() {
        assertEquals("3.2", MiracleTopTooltipNumbers.seconds(64));
        assertEquals("4", MiracleTopTooltipNumbers.seconds(80));
        assertEquals("3.25", MiracleTopTooltipNumbers.seconds(65));
        assertEquals("1", MiracleTopTooltipNumbers.seconds(20));
        assertEquals("0.05", MiracleTopTooltipNumbers.seconds(1));
        assertEquals("0.15", MiracleTopTooltipNumbers.seconds(3));
        assertEquals("0.35", MiracleTopTooltipNumbers.seconds(7));
        assertEquals("0.75", MiracleTopTooltipNumbers.seconds(15));
        assertEquals("5", MiracleTopTooltipNumbers.seconds(100));
        assertEquals("3600", MiracleTopTooltipNumbers.seconds(72000));
    }
}
