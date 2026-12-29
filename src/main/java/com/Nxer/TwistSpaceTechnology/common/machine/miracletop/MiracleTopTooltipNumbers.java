package com.Nxer.TwistSpaceTechnology.common.machine.miracletop;

import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.END_CORE_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.MAIN_CORE_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.RING_SHAPE;

import java.math.BigDecimal;

/**
 * The figures the controller's tooltip states about the structure. The literals are counted every time a tooltip is
 * built, so the text follows the structure instead of repeating figures typed in by hand.
 */
public final class MiracleTopTooltipNumbers {

    private MiracleTopTooltipNumbers() {}

    /** Ticks of a second in Minecraft. */
    private static final int TICKS_PER_SECOND = 20;

    /** Casing of a ring, the block {@code ringBlock('A')} of the controller stands for. */
    private static final char RING_CASING = 'A';
    /** Coil of a ring, {@code ringBlock('D')}: the Quantum Force Transformer Coil Casing. */
    private static final char RING_COIL = 'D';

    /** A cell of the first shape that is casing, or a hatch in its place. */
    private static final char HATCH = 'H';

    /** Speed of one ring as a percentage, the way the configuration states it: 4 is 400%. */
    public static String speedPercent(int speedPerRing) {
        return Integer.toString(speedPerRing * 100);
    }

    /** A duration in ticks as seconds, cut where the decimals end: 64 ticks are 3.2, 80 are 4. */
    public static String seconds(int ticks) {
        // Every count of ticks divides out: a second is 2 x 2 x 5 ticks.
        return new BigDecimal(ticks).divide(BigDecimal.valueOf(TICKS_PER_SECOND))
            .stripTrailingZeros()
            .toPlainString();
    }

    /** How many cells of a piece carry the symbol. */
    public static int cells(char symbol, String[][] piece) {
        int count = 0;
        for (String[] rows : piece) {
            for (String row : rows) {
                for (int i = 0; i < row.length(); i++) {
                    if (row.charAt(i) == symbol) count++;
                }
            }
        }
        return count;
    }

    /** Casing cells of one ring. */
    public static int ringCasingCells() {
        return cells(RING_CASING, RING_SHAPE);
    }

    /** Coil cells of one ring. */
    public static int ringCoilCells() {
        return cells(RING_COIL, RING_SHAPE);
    }

    /** Quantum glass cells of one ring. */
    public static int ringGlassCells() {
        return cells(MiracleTopRingGeometry.GLASS, RING_SHAPE);
    }

    /** Cells round the controller of the first shape that take a hatch: in the main core. */
    public static int hatchCellsRoundController() {
        return cells(HATCH, MAIN_CORE_SHAPE);
    }

    /** Cells on the end cap of the first shape that take a hatch. */
    public static int hatchCellsOnEndCap() {
        return cells(HATCH, END_CORE_SHAPE);
    }

    /** Cells of the bubble in the core of the second shape. */
    public static int bubbleCells() {
        return cells(MiracleTopSecondFormLiteral.BUBBLE, MiracleTopSecondFormLiteral.CORE);
    }

    /** Cells of the frame of the core that take a hatch: the three rings, the controller left out. */
    public static int frameHatchCells() {
        int count = 0;
        String[][] core = MiracleTopSecondFormLiteral.CORE;
        for (int b = 0; b < core.length; b++) {
            for (int c = 0; c < core[b].length; c++) {
                String row = core[b][c];
                for (int a = 0; a < row.length(); a++) {
                    if (row.charAt(a) == HATCH && !isRod(a, b, c)) count++;
                }
            }
        }
        return count;
    }

    /** The cells of the rods that join the frame of the core to the bubble. They take a hatch too. */
    public static int rodCells() {
        return cells(HATCH, MiracleTopSecondFormLiteral.CORE) - frameHatchCells();
    }

    /**
     * Whether the cell is one of the rods: straight out from the middle of a face of the bubble, the one cell
     * between the bubble and the frame. The core is written row by row with one slice per column, the bubble in the
     * very middle.
     */
    private static boolean isRod(int a, int b, int c) {
        int centre = MiracleTopSecondFormLiteral.CORE_RADIUS;
        int offA = Math.abs(a - centre);
        int offB = Math.abs(b - centre);
        int offC = Math.abs(c - centre);
        boolean onAnAxis = (offA == 0 ? 1 : 0) + (offB == 0 ? 1 : 0) + (offC == 0 ? 1 : 0) == 2;
        return onAnAxis && centre - Math.max(offA, Math.max(offB, offC)) == 1;
    }

    /** How many sails the second shape has. */
    public static int sailCount() {
        return MiracleTopSecondFormGeometry.SAILS.length;
    }

    /** Cells of one symbol in all the sails together. */
    public static int sailCells(char symbol) {
        int count = 0;
        for (String[][] sail : MiracleTopSecondFormGeometry.SAILS) {
            count += cells(symbol, sail);
        }
        return count;
    }

    /** Width of the second shape along every axis: the sails reach as far on either side of the bubble. */
    public static int secondShapeSize() {
        return 2 * MiracleTopSecondFormLiteral.SAIL_MAX + 1;
    }
}
