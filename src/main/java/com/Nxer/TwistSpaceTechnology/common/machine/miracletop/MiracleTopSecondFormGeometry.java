package com.Nxer.TwistSpaceTechnology.common.machine.miracletop;

import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.MAX_RINGS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.AIR;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.BUBBLE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.CORE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.CORE_RADIUS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SAIL;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SAIL_MAX;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SAIL_MIN;

import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;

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

    /**
     * Structure level the preview shows the second shape at: NEI offers a trigger stack of this size. A preview
     * browses the shapes by trigger stack, a level each, and stops at the first level that lays out nothing new. The
     * stacked rings grow by one ring a level and are {@link MiracleTopRingGeometry#MAX_RINGS} at level
     * {@code MAX_RINGS - 1}; the level after that lays out no ring they do not have already, so the second shape has
     * to start right there, or the preview would stop short of it.
     */
    public static final int SECOND_FORM_TIER = MAX_RINGS;

    /**
     * Whether a preview lays out, and checks, the second shape for a trigger stack of this size: from
     * {@link #SECOND_FORM_TIER} up the second shape, below it the stacked rings. A preview has no chip to ask about,
     * so the stack stands in for it. The build of a preview chooses by this and so does the check it runs after every
     * piece it places, so that the two never part ways.
     */
    public static boolean previewBuildsSecondShape(int triggerStackSize) {
        return triggerStackSize >= SECOND_FORM_TIER;
    }

    /** Number of a sail: one bit each for whether it is the written-out one mirrored in a, b and c. */
    private static final int MIRROR_A = 4, MIRROR_B = 2, MIRROR_C = 1;

    /** A cell of a piece that names no block and does not care what stands there. */
    private static final char BLANK = ' ';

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

    // region The shape while the machine is virtualised

    /** The core while the machine is virtualised: the bubble gone, the carrier in the middle of it. */
    public static final String CORE_AIR_PIECE = "secondFormCoreAirMiracleTopExp";
    public static final String[][] CORE_SHAPE_AIR = withTheBubbleHollowedOut(CORE_SHAPE);

    /**
     * The eight sails while the machine is virtualised: every block of them gone, in the order of {@link #sailIndex}.
     */
    public static final String[] SAIL_AIR_PIECES = new String[] { "secondFormSailAir0MiracleTopExp",
        "secondFormSailAir1MiracleTopExp", "secondFormSailAir2MiracleTopExp", "secondFormSailAir3MiracleTopExp",
        "secondFormSailAir4MiracleTopExp", "secondFormSailAir5MiracleTopExp", "secondFormSailAir6MiracleTopExp",
        "secondFormSailAir7MiracleTopExp" };
    public static final String[][][] SAILS_AIR = new String[][][] { withEveryBlockTakenOut(SAILS[0]),
        withEveryBlockTakenOut(SAILS[1]), withEveryBlockTakenOut(SAILS[2]), withEveryBlockTakenOut(SAILS[3]),
        withEveryBlockTakenOut(SAILS[4]), withEveryBlockTakenOut(SAILS[5]), withEveryBlockTakenOut(SAILS[6]),
        withEveryBlockTakenOut(SAILS[7]) };

    /** Cell of the core piece the carrier takes, in a, b and c alike: the middle of the bubble. */
    public static final int CARRIER_CELL = CORE_RADIUS;

    /** Offsets that name the carrier from the controller: straight back, into the middle of the bubble. */
    public static final int[] CARRIER_OFFSET = { 0, 0, CORE_RADIUS };

    /**
     * The one way the carrier of the second shape faces, whatever way the controller does: the way the literal is
     * drawn, the controller on top looking up, so that {@code x} is east, {@code y} is up and {@code z} is south. The
     * shape is the same from every side, so the sails are baked as meshes in this frame round the carrier, and nothing
     * that draws them has to ask which way the controller faces.
     */
    public static final ExtendedFacing CARRIER_FRAME = ExtendedFacing.UP_NORMAL_NONE;

    /**
     * Min corner of a cell of the piece of a sail, in world axes relative to the min corner of the carrier cell, for a
     * controller that faces as {@link #CARRIER_FRAME} has it. Drawing a block at this translation puts it exactly where
     * StructureLib places the real block.
     */
    public static int[] sailCellMinCorner(int sail, int a, int b, int c) {
        int[] offset = sailOffset(sail);
        int[] corner = new int[3], carrier = new int[3];
        CARRIER_FRAME.getWorldOffset(new int[] { a - offset[0], b - offset[1], c - offset[2] }, corner);
        CARRIER_FRAME.getWorldOffset(CARRIER_OFFSET, carrier);
        corner[0] -= carrier[0];
        corner[1] -= carrier[1];
        corner[2] -= carrier[2];
        return corner;
    }

    /** An axis the sails are told apart along: {@code x}, {@code y} or {@code z} of the way the shape is drawn. */
    public static final int AXIS_X = 0, AXIS_Y = 1, AXIS_Z = 2;

    /**
     * Whether a sail lies on the positive or the negative side of the centre of the bubble along an axis. The axes are
     * those of the literal, which has the controller on top looking up: {@code x} to its right, {@code y} up,
     * {@code z} to the south. Every sail lies wholly on one side of each of the three planes through the centre, which
     * is what lets the eight be turned like the corners of a 2×2×2 cube.
     */
    public static int sailSign(int sail, int axis) {
        return switch (axis) {
            case AXIS_X -> (sail & MIRROR_A) != 0 ? -1 : 1;
            // A sail mirrored in c lies towards the controller, which is up: the piece is laid out along c.
            case AXIS_Y -> (sail & MIRROR_C) != 0 ? -1 : 1;
            default -> (sail & MIRROR_B) != 0 ? -1 : 1;
        };
    }

    /**
     * The shape with every block taken out: a cell that named a block now names air, a cell that did not care still
     * does not. The check of a virtualised machine goes by it, so that a stray block in the room a sail was taken
     * out of is seen, while a block in a cell that never held one is left alone the way it was before.
     */
    private static String[][] withEveryBlockTakenOut(String[][] shape) {
        String[][] air = new String[shape.length][shape[0].length];
        for (int b = 0; b < shape.length; b++) {
            for (int c = 0; c < shape[b].length; c++) {
                char[] cells = shape[b][c].toCharArray();
                for (int a = 0; a < cells.length; a++) {
                    if (cells[a] != BLANK) cells[a] = AIR;
                }
                air[b][c] = new String(cells);
            }
        }
        return air;
    }

    /**
     * The core with its bubble taken out and the carrier standing in the middle of the room that leaves. The frame,
     * the rods, the gap and the controller are left as they are: the check of a virtualised machine still looks at
     * them, and the restore only puts the bubble back, never over a hatch.
     */
    private static String[][] withTheBubbleHollowedOut(String[][] shape) {
        String[][] air = new String[shape.length][shape[0].length];
        for (int b = 0; b < shape.length; b++) {
            for (int c = 0; c < shape[b].length; c++) {
                air[b][c] = shape[b][c].replace(BUBBLE, AIR);
            }
        }
        String slice = air[CARRIER_CELL][CARRIER_CELL];
        if (slice.charAt(CARRIER_CELL) != AIR) {
            throw new IllegalStateException("the middle of the bubble is not a cell of the bubble");
        }
        air[CARRIER_CELL][CARRIER_CELL] = slice.substring(0, CARRIER_CELL) + CARRIER
            + slice.substring(CARRIER_CELL + 1);
        return air;
    }

    // endregion
}
