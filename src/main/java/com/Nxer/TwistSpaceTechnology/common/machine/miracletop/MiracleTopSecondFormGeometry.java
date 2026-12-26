package com.Nxer.TwistSpaceTechnology.common.machine.miracletop;

import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.CORE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.CORE_RADIUS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SAIL;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SAIL_MAX;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SAIL_MIN;

/**
 * How the pieces of the second shape of the Miracle Top (Experimental) are laid out: the core right behind the
 * controller, and eight sails around it that are all mirrors of the one written out in
 * {@link MiracleTopSecondFormLiteral}. Plain work on strings, touching neither world state nor client classes, so it
 * is covered by {@code MiracleTopSecondFormGeometryTest}.
 *
 * <p>
 * Indices follow StructureLib as elsewhere in this package: {@code a} runs along a shape row, {@code b} runs down the
 * rows, {@code c} runs through the depth slices. A cell {@code (a, b, c)} of a piece placed with the offsets
 * {@code (h, v, d)} stands at {@code (a - h, b - v, c - d)} from the controller: that many cells to the right when
 * facing it, down, and back. Right and back turn with the controller, down only while it faces sideways, so a shape
 * laid out along {@code c} is built on the back of the controller whichever way it faces. The stacked rings are laid
 * out that way, and so is this shape.
 *
 * <p>
 * The literal is drawn with the controller on top of the core. Turning that onto the back of the controller swaps
 * {@code b} and {@code c} of every cell: the rows and the slices of every piece change places, and so do the vertical
 * and the depth offset. The shape is the same from every side, so nothing else comes of it. A controller facing up
 * carries the core underneath, the way it was drawn.
 */
public final class MiracleTopSecondFormGeometry {

    private MiracleTopSecondFormGeometry() {}

    public static final String CORE_PIECE = "secondFormCoreMiracleTopExp";

    /** Number of a sail: one bit each for whether it is the written-out one mirrored in a, b and c. */
    private static final int MIRROR_A = 4, MIRROR_B = 2, MIRROR_C = 1;

    /** The core as the machine takes it: the controller in the middle of its foremost slice. */
    public static final String[][] CORE_SHAPE = rowsAndSlicesSwapped(CORE);

    /** The written-out sail as the machine takes it. */
    private static final String[][] TURNED_SAIL = rowsAndSlicesSwapped(SAIL);

    /** The eight sails, in the order of {@link #sailIndex}. */
    public static final String[] SAIL_PIECES = new String[] { sailPiece(0), sailPiece(1), sailPiece(2), sailPiece(3),
        sailPiece(4), sailPiece(5), sailPiece(6), sailPiece(7) };

    /** Cells to a side of every sail piece. */
    public static final int SAIL_SIZE = SAIL_MAX - SAIL_MIN + 1;

    /** Offsets that place the core piece: its centre, the middle of the bubble, right behind the controller. */
    public static final int[] CORE_OFFSET = { CORE_RADIUS, CORE_RADIUS, 0 };

    /** All eight sails as pieces, in the order of {@link #sailIndex}. */
    public static final String[][][] SAILS = new String[][][] { sailShape(0), sailShape(1), sailShape(2), sailShape(3),
        sailShape(4), sailShape(5), sailShape(6), sailShape(7) };

    private static String sailPiece(int sail) {
        return "secondFormSail" + sail + "MiracleTopExp";
    }

    /** Number of the sail that is the written-out one mirrored along the given axes. */
    public static int sailIndex(boolean mirrorA, boolean mirrorB, boolean mirrorC) {
        return (mirrorA ? MIRROR_A : 0) | (mirrorB ? MIRROR_B : 0) | (mirrorC ? MIRROR_C : 0);
    }

    /**
     * Offsets that place the piece of a sail. The written-out sail lies to the right of the middle of the bubble,
     * below it and in front of it, {@link MiracleTopSecondFormLiteral#SAIL_MIN} cells off every time. Mirroring it
     * about the middle turns its piece end for end, so the edge that lay nearest the middle is now the one farthest
     * from it: in depth the piece reaches from {@link MiracleTopSecondFormLiteral#SAIL_MIN} in front of the bubble to
     * {@link MiracleTopSecondFormLiteral#SAIL_MAX} behind it, the other way round when mirrored.
     */
    public static int[] sailOffset(int sail) {
        return new int[] { (sail & MIRROR_A) != 0 ? SAIL_MAX : -SAIL_MIN, (sail & MIRROR_B) != 0 ? SAIL_MAX : -SAIL_MIN,
            (sail & MIRROR_C) != 0 ? -(CORE_RADIUS + SAIL_MIN) : SAIL_MAX - CORE_RADIUS };
    }

    /**
     * The written-out sail mirrored along the axes the number of the sail names: along {@code a} every string is
     * reversed, along {@code b} the rows change places, along {@code c} the slices do.
     */
    public static String[][] sailShape(int sail) {
        boolean mirrorA = (sail & MIRROR_A) != 0, mirrorB = (sail & MIRROR_B) != 0, mirrorC = (sail & MIRROR_C) != 0;
        int sizeB = TURNED_SAIL.length, sizeC = TURNED_SAIL[0].length;
        String[][] shape = new String[sizeB][sizeC];
        for (int b = 0; b < sizeB; b++) {
            String[] row = TURNED_SAIL[mirrorB ? sizeB - 1 - b : b];
            for (int c = 0; c < sizeC; c++) {
                String slice = row[mirrorC ? sizeC - 1 - c : c];
                shape[b][c] = mirrorA ? new StringBuilder(slice).reverse()
                    .toString() : slice;
            }
        }
        return shape;
    }

    /**
     * The piece with its rows and its slices changed places: the {@code c}-th slice of the {@code b}-th row is the
     * {@code b}-th slice of the {@code c}-th row afterwards.
     */
    private static String[][] rowsAndSlicesSwapped(String[][] shape) {
        String[][] turned = new String[shape[0].length][shape.length];
        for (int b = 0; b < shape.length; b++) {
            for (int c = 0; c < shape[b].length; c++) {
                turned[c][b] = shape[b][c];
            }
        }
        return turned;
    }
}
