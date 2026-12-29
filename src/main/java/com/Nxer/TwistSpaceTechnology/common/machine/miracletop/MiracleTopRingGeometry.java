package com.Nxer.TwistSpaceTechnology.common.machine.miracletop;

import java.util.Set;

import net.minecraftforge.common.util.ForgeDirection;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;

/**
 * Pure geometry of the {@link com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MiracleTop}: the virtualised
 * outer
 * ring (the piece itself, the sides of it a ghost mesh has to keep, and the spin of one ring), the tube of quantum
 * glass around the centre column of the shaft, and the force field the client draws in place of that tube. All of it
 * is shared by the machine (structure definition, putting blocks back) and the client renderer (mesh baking), and
 * touches neither world state nor client classes, so it is covered by {@code MiracleTopRingGeometryTest}.
 *
 * <p>
 * Indices follow StructureLib: {@code a} runs along a shape row (left to right when facing the controller), {@code b}
 * runs down the rows, {@code c} runs through the depth slices (towards the back). The machine axis passes through the
 * centre of the controller cell, {@code (a, b) = (RING_SIZE / 2, RING_SIZE / 2)}.
 */
public final class MiracleTopRingGeometry {

    private MiracleTopRingGeometry() {}

    public static final char AIR = ' ';

    /** Width and height of a ring piece. */
    public static final int RING_SIZE = 21;
    /** Thickness of a ring piece. */
    public static final int RING_DEPTH = 3;
    /** Depth distance between two neighbouring ring pieces. */
    public static final int RING_DEPTH_STEP = 8;

    /** Fewest rings a machine can have: the first, round the main core, and the last, round the end core. */
    public static final int MIN_RINGS = 2;
    /** Most rings a machine can have: GT_TileEntity_MiracleTop probes up to sixteen. */
    public static final int MAX_RINGS = 16;

    /**
     * Cell of the invisible carrier block that anchors the renderer, as (a, b, c) offsets from the controller cell:
     * a piece of the tube glass of ring 0, right above the centre column. The cell belongs to the structure in both
     * states, quantum glass while the machine is solid and the carrier while it is virtualised, so the structure check
     * keeps an eye on the carrier.
     * <p>
     * It has to touch the centre column. A carrier reports its coming and going the way a casing does
     * ({@code GregTechAPI.causeMachineUpdate}), and that report only travels on through machine blocks. With the rest
     * of the tube turned to air, the column below is the one that carries it to the controller. A corner cell of the
     * tube would leave the report among air cells.
     */
    public static final int CARRIER_OFFSET_A = 0;
    public static final int CARRIER_OFFSET_B = -1;
    public static final int CARRIER_OFFSET_C = 5;

    /** The same cell, as indices into a shaft piece of ring 0: along the row, down the rows, through the slices. */
    public static final int CARRIER_A = RING_SIZE / 2 + CARRIER_OFFSET_A;
    public static final int CARRIER_B = RING_SIZE / 2 + CARRIER_OFFSET_B;
    public static final int CARRIER_C = CARRIER_OFFSET_C;

    /** The carrier block, in the shapes that stand while the machine is virtualised. Solid shapes never name it. */
    public static final char CARRIER = 'R';

    /** Sides in the structure frame, in the order of Minecraft side ids. */
    public static final int SIDE_DOWN = 0;
    public static final int SIDE_UP = 1;
    public static final int SIDE_NORTH = 2;
    public static final int SIDE_SOUTH = 3;
    public static final int SIDE_WEST = 4;
    public static final int SIDE_EAST = 5;
    public static final int SIDE_COUNT = 6;

    /**
     * (a, b, c) step towards each side. The structure frame is (X, -Y, Z) as StructureLib notes, so only "down" is
     * inverted: walking down the rows means a larger {@code b}.
     */
    private static final int[][] SIDE_STEPS = { { 0, 1, 0 }, { 0, -1, 0 }, { 0, 0, -1 }, { 0, 0, 1 }, { -1, 0, 0 },
        { 1, 0, 0 } };

    /** Quantum glass: the ring windows are made of it, and so is the tube around the centre column. */
    public static final char GLASS = 'E';

    /**
     * The virtualised outer ring in StructureLib shape layout ({@code [b][c]}, chars along {@code a}). It is exactly
     * the part of the original Miracle Top ring that carries no hatch, so every ring of the machine shares this piece.
     */
    // spotless:off
    public static final String[][] RING_SHAPE = new String[][] {
        {"                     ","         AAA         ","                     "},
        {"         AAA         ","       AADDDAA       ","         AAA         "},
        {"       AA   AA       ","      ADDEEEDDA      ","       AA   AA       "},
        {"                     ","       EE   EE       ","                     "},
        {"                     ","                     ","                     "},
        {"                     ","                     ","                     "},
        {"                     ","  A               A  ","                     "},
        {"  A               A  "," ADE             EDA ","  A               A  "},
        {"  A               A  "," ADE             EDA ","  A               A  "},
        {" A                 A ","ADE               EDA"," A                 A "},
        {" A                 A ","ADE               EDA"," A                 A "},
        {" A                 A ","ADE               EDA"," A                 A "},
        {"  A               A  "," ADE             EDA ","  A               A  "},
        {"  A               A  "," ADE             EDA ","  A               A  "},
        {"                     ","  A               A  ","                     "},
        {"                     ","                     ","                     "},
        {"                     ","                     ","                     "},
        {"                     ","       EE   EE       ","                     "},
        {"       AA   AA       ","      ADDEEEDDA      ","       AA   AA       "},
        {"         AAA         ","       AADDDAA       ","         AAA         "},
        {"                     ","         AAA         ","                     "}
    };
    // spotless:on

    /**
     * The shaft of ring 0, the ring the controller itself sits in, in the same layout. Its first slice holds the
     * controller ({@code ~}) inside a ring of hatch positions, the second a coil cross, the third a casing plate, and
     * the five behind that the tube: the centre column of {@code C} wrapped in quantum glass. {@code B} is the coil.
     */
    // spotless:off
    public static final String[][] MAIN_CORE_SHAPE = new String[][] {
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"         HHH         ","         EEE         ","         AAA         ","                     ","                     ","                     ","                     ","                     "},
        {"        HHHHH        ","        EBBBE        ","        AAAAA        ","         EEE         ","         EEE         ","         EEE         ","         EEE         ","         EEE         "},
        {"        HH~HH        ","        EBCBE        ","        AACAA        ","         ECE         ","         ECE         ","         ECE         ","         ECE         ","         ECE         "},
        {"        HHHHH        ","        EBBBE        ","        AAAAA        ","         EEE         ","         EEE         ","         EEE         ","         EEE         ","         EEE         "},
        {"         HHH         ","         EEE         ","         AAA         ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "}
    };
    // spotless:on

    /** The shaft of every ring between the first and the last: nothing but the tube, all eight slices deep. */
    // spotless:off
    public static final String[][] MIDDLE_CORE_SHAPE = new String[][] {
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"         EEE         ","         EEE         ","         EEE         ","         EEE         ","         EEE         ","         EEE         ","         EEE         ","         EEE         "},
        {"         ECE         ","         ECE         ","         ECE         ","         ECE         ","         ECE         ","         ECE         ","         ECE         ","         ECE         "},
        {"         EEE         ","         EEE         ","         EEE         ","         EEE         ","         EEE         ","         EEE         ","         EEE         ","         EEE         "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
        {"                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "}
    };
    // spotless:on

    /**
     * The shaft of the last ring, three slices deep: the tube stops at its casing plate, so it holds no tube glass.
     * The glass in the corners of the coil cross is part of this end cap and stays solid.
     */
    // spotless:off
    public static final String[][] END_CORE_SHAPE = new String[][] {
        {"                     ","                     ","                     "},
        {"                     ","                     ","                     "},
        {"                     ","                     ","                     "},
        {"                     ","                     ","                     "},
        {"                     ","                     ","                     "},
        {"                     ","                     ","                     "},
        {"                     ","                     ","                     "},
        {"                     ","                     ","                     "},
        {"         AAA         ","         EEE         ","         HHH         "},
        {"        AAAAA        ","        EBBBE        ","        HHHHH        "},
        {"        AACAA        ","        EBCBE        ","        HHHHH        "},
        {"        AAAAA        ","        EBBBE        ","        HHHHH        "},
        {"         AAA         ","         EEE         ","         HHH         "},
        {"                     ","                     ","                     "},
        {"                     ","                     ","                     "},
        {"                     ","                     ","                     "},
        {"                     ","                     ","                     "},
        {"                     ","                     ","                     "},
        {"                     ","                     ","                     "},
        {"                     ","                     ","                     "},
        {"                     ","                     ","                     "}
    };
    // spotless:on

    /** Half width of the 3×3 cross section the quantum glass tube forms around the centre column. */
    private static final int TUBE_RADIUS = 1;

    /**
     * Depth slice, counted from the front face of the controller, in which the tube glass of ring 0 begins: behind
     * the casing plate.
     */
    public static final int TUBE_START_SLICE = firstTubeSlice(MAIN_CORE_SHAPE);
    /** Last depth slice of a middle ring that holds tube glass. */
    private static final int LAST_TUBE_SLICE = lastTubeSlice(MIDDLE_CORE_SHAPE);

    /** Depth slice in which the tube glass of a machine with {@code ringCount} rings ends. */
    public static int tubeEndSlice(int ringCount) {
        // Ring 0 holds the controller and the last ring the end cap, so only the rings between carry a whole tube.
        return RING_DEPTH_STEP * (Math.max(2, ringCount) - 2) + LAST_TUBE_SLICE;
    }

    /** Length of the tube along the machine axis, in blocks. */
    public static float tubeLength(int ringCount) {
        return tubeEndSlice(ringCount) + 1 - TUBE_START_SLICE;
    }

    /**
     * Whether cell {@code (a, b, c)} of a shaft piece is quantum glass of the tube, that is glass inside the 3×3 cross
     * section centred on the machine axis. The glass in the corners of the 5×5 end slices is not part of it, nor is
     * any of the casing the tube wraps.
     */
    public static boolean isTubeGlass(String[][] piece, int a, int b, int c) {
        return piece[b][c].charAt(a) == GLASS && Math.abs(a - RING_SIZE / 2) <= TUBE_RADIUS
            && Math.abs(b - RING_SIZE / 2) <= TUBE_RADIUS;
    }

    /** {@code piece} reduced to its tube glass; every other cell is air. */
    public static String[][] tubeGlassOf(String[][] piece) {
        return rewrite(piece, true, AIR);
    }

    /** {@code piece} with its tube glass swapped for {@code replacement}, everything else left as it is. */
    public static String[][] withoutTubeGlass(String[][] piece, char replacement) {
        return rewrite(piece, false, replacement);
    }

    /**
     * The tube of ring 0 as it stands while the machine is virtualised: every glass cell swapped for {@code airCell},
     * except the one the {@link #CARRIER} block takes in place of its glass. Putting the solid tube back simply
     * writes glass over the carrier.
     *
     * @throws IllegalStateException if the carrier's cell is not tube glass of {@code ring0Tube}, which would put the
     *                               carrier somewhere the structure check does not look after it
     */
    public static String[][] carrierTubeAir(String[][] ring0Tube, char airCell) {
        if (ring0Tube[CARRIER_B][CARRIER_C].charAt(CARRIER_A) != GLASS)
            throw new IllegalStateException("carrier cell is not tube glass");
        String[][] air = withoutTubeGlass(ring0Tube, airCell);
        String slice = air[CARRIER_B][CARRIER_C];
        air[CARRIER_B][CARRIER_C] = slice.substring(0, CARRIER_A) + CARRIER + slice.substring(CARRIER_A + 1);
        return air;
    }

    private static String[][] rewrite(String[][] piece, boolean keepTube, char replacement) {
        String[][] result = new String[piece.length][];
        for (int b = 0; b < piece.length; b++) {
            result[b] = new String[piece[b].length];
            for (int c = 0; c < piece[b].length; c++) {
                StringBuilder slice = new StringBuilder(piece[b][c]);
                for (int a = 0; a < slice.length(); a++) {
                    if (isTubeGlass(piece, a, b, c) != keepTube) slice.setCharAt(a, replacement);
                }
                result[b][c] = slice.toString();
            }
        }
        return result;
    }

    private static int firstTubeSlice(String[][] piece) {
        for (int c = 0; c < piece[0].length; c++) {
            if (holdsTubeGlass(piece, c)) return c;
        }
        throw new IllegalStateException("shaft piece without tube glass");
    }

    private static int lastTubeSlice(String[][] piece) {
        for (int c = piece[0].length - 1; c >= 0; c--) {
            if (holdsTubeGlass(piece, c)) return c;
        }
        throw new IllegalStateException("shaft piece without tube glass");
    }

    private static boolean holdsTubeGlass(String[][] piece, int c) {
        for (int b = 0; b < piece.length; b++) {
            for (int a = 0; a < piece[b][c].length(); a++) {
                if (isTubeGlass(piece, a, b, c)) return true;
            }
        }
        return false;
    }

    /** Radius of the force field: it takes up the whole 3×3 the tube glass occupied. */
    public static final float BARRIER_RADIUS = 1.5F;
    /** Flat facets of the tube. */
    public static final int BARRIER_SIDES = 16;
    /**
     * Share of the texture width one facet gets; a full turn takes {@code BARRIER_SIDES} of them, a whole number of
     * tiles, so the pattern closes on itself without a seam.
     */
    public static final float BARRIER_TEXTURE_PER_SIDE = 0.5F;

    /**
     * Length of tube, in blocks, that one texture tile covers. The texture is a regular hex lattice with three column
     * periods across and four row periods down, which makes a tile sqrt(3)/2 as wide as it is long, and its width is
     * set by the share of the circumference a facet gets. Together the hexagons come out regular on the tube.
     */
    public static final float BARRIER_TILE_LENGTH = (float) ((2 * Math.PI
        * BARRIER_RADIUS
        / (BARRIER_SIDES * BARRIER_TEXTURE_PER_SIDE)) / (Math.sqrt(3) / 2));

    /**
     * Whole texture tiles the tube of a machine with {@code ringCount} rings is covered with along its length. Rounding
     * to a whole number keeps the pattern unbroken from one end to the other; the tile is stretched or squeezed by at
     * most half a tile over the whole tube to fit.
     */
    public static int barrierTiles(int ringCount) {
        return Math.max(1, Math.round(tubeLength(ringCount) / BARRIER_TILE_LENGTH));
    }

    /**
     * Mesh of the force field for a machine with {@code ringCount} rings: five floats per vertex in the order
     * {@code x, y, z, u, v}, four vertices per quad, one quad per facet. It is built in its own frame, the axis along
     * {@code +y} from {@code 0} to {@link #tubeLength} with the circle of {@link #BARRIER_RADIUS} about it;
     * {@link #barrierMatrix} carries it into place. The quads wind counter-clockwise seen from outside, so the tube
     * can be drawn with back-face culling on.
     */
    public static float[] barrierVertices(int ringCount) {
        float length = tubeLength(ringCount);
        float tiles = barrierTiles(ringCount);
        float[] vertices = new float[BARRIER_SIDES * 4 * 5];
        int at = 0;
        for (int side = 0; side < BARRIER_SIDES; side++) {
            float angle0 = (float) (2 * Math.PI * side / BARRIER_SIDES);
            float angle1 = (float) (2 * Math.PI * (side + 1) / BARRIER_SIDES);
            float x0 = BARRIER_RADIUS * (float) Math.cos(angle0), z0 = BARRIER_RADIUS * (float) Math.sin(angle0);
            float x1 = BARRIER_RADIUS * (float) Math.cos(angle1), z1 = BARRIER_RADIUS * (float) Math.sin(angle1);
            float u0 = BARRIER_TEXTURE_PER_SIDE * side, u1 = BARRIER_TEXTURE_PER_SIDE * (side + 1);
            at = vertex(vertices, at, x0, 0F, z0, u0, 0F);
            at = vertex(vertices, at, x0, length, z0, u0, tiles);
            at = vertex(vertices, at, x1, length, z1, u1, tiles);
            at = vertex(vertices, at, x1, 0F, z1, u1, 0F);
        }
        return vertices;
    }

    private static int vertex(float[] vertices, int at, float x, float y, float z, float u, float v) {
        vertices[at] = x;
        vertices[at + 1] = y;
        vertices[at + 2] = z;
        vertices[at + 3] = u;
        vertices[at + 4] = v;
        return at + 5;
    }

    /**
     * Model matrix of the force field mesh of {@link #barrierVertices}: the tube stands on the machine axis, from the
     * first slice of tube glass to the slice after the last, turned by {@code spinRadians} about that axis.
     * <p>
     * {@code carrierX/Y/Z} is the min corner of the carrier block, the frame the ring meshes are built against as
     * well. The rotation is a pure one (determinant +1), so the winding of the mesh survives and it can be drawn with
     * back-face culling on.
     */
    public static Matrix4f barrierMatrix(float carrierX, float carrierY, float carrierZ, ExtendedFacing facing,
        int ringCount, float spinRadians) {
        int[] controller = cellMinCorner(facing, RING_SIZE / 2, RING_SIZE / 2, 0);
        int[] back = new int[3];
        facing.getWorldOffset(new int[] { 0, 0, 1 }, back);
        // The axis is a world axis, so one of these two always lies across it. The second across-vector is their cross
        // product, which makes the frame right-handed.
        float px = back[1] != 0 ? 1F : 0F, py = back[1] != 0 ? 0F : 1F, pz = 0F;
        float qx = py * back[2] - pz * back[1];
        float qy = pz * back[0] - px * back[2];
        float qz = px * back[1] - py * back[0];
        // Cells are addressed by their min corner, and a cell of depth slice k has its min corner k blocks along the
        // axis from the min corner of the controller cell. The cell is the unit cube from that corner on, so its
        // centre is half a block further in every world axis. The tube starts at the face of its first slice that
        // looks towards the controller: half a block from that centre, against the axis.
        float start = TUBE_START_SLICE - 0.5F;
        float tx = controller[0] + 0.5F + back[0] * start;
        float ty = controller[1] + 0.5F + back[1] * start;
        float tz = controller[2] + 0.5F + back[2] * start;
        // Columns are where the axes of the mesh end up: x along the first across-vector, y along the machine axis.
        Matrix4f frame = new Matrix4f().setColumn(0, new Vector4f(px, py, pz, 0F))
            .setColumn(1, new Vector4f(back[0], back[1], back[2], 0F))
            .setColumn(2, new Vector4f(qx, qy, qz, 0F))
            .setColumn(3, new Vector4f(tx, ty, tz, 1F));
        return new Matrix4f().translation(carrierX, carrierY, carrierZ)
            .mul(frame)
            .mul(new Matrix4f().rotationY(spinRadians));
    }

    /** Base of the force field tube: the centre of its first slice, wherever {@code tube} puts it. */
    public static Vector3f tubeBase(Matrix4fc tube, Vector3f destination) {
        return destination.set(tube.m30(), tube.m31(), tube.m32());
    }

    /** The way the tube runs: the length axis of its mesh, the one its own spin leaves alone. */
    public static Vector3f tubeAxis(Matrix4fc tube, Vector3f destination) {
        return destination.set(tube.m10(), tube.m11(), tube.m12());
    }

    /**
     * Whether the line of sight from {@code eye} to {@code point} enters the force field tube before it reaches the
     * point. Then the point lies behind the tube, and glass there has to be drawn ahead of the tube or it shows
     * through an opaque film. The fragment shader of the ring glass makes this very test on every fragment; over there
     * the eye is the origin, which is why the working here is counted from it.
     *
     * @param eye       where the sight starts, in the frame {@code tube} maps the tube's mesh into
     * @param point     where it ends, in the same frame
     * @param tube      placement of the tube, from {@link #barrierMatrix}
     * @param ringCount rings of the machine, which set the length of the tube
     */
    public static boolean sightEntersTube(Vector3fc eye, Vector3fc point, Matrix4fc tube, int ringCount) {
        Vector3f sight = new Vector3f(point).sub(eye);
        Vector3f base = tubeBase(tube, new Vector3f()).sub(eye);
        Vector3f axis = tubeAxis(tube, new Vector3f());
        // The far end of the sight and the base of the tube, each split into the part along the axis and the part
        // across it. The sight is then t times its own vector, and what it has to meet is the circle of the tube.
        float eyeAlong = base.dot(axis);
        Vector3f fragmentAcross = new Vector3f(sight).sub(new Vector3f(axis).mul(sight.dot(axis)));
        Vector3f eyeAcross = new Vector3f(base).sub(new Vector3f(axis).mul(eyeAlong));
        float a = fragmentAcross.lengthSquared();
        float b = -2F * fragmentAcross.dot(eyeAcross);
        float c = eyeAcross.lengthSquared() - BARRIER_RADIUS * BARRIER_RADIUS;
        float discriminant = b * b - 4F * a * c;
        // The sight runs along the tube, or never comes near it.
        if (a < 1E-6F || discriminant < 0F) return false;
        float root = (float) Math.sqrt(discriminant);
        // From outside the tube the wall is where the sight enters it; from inside, where it leaves it.
        float t = c > 0F ? (-b - root) / (2F * a) : (-b + root) / (2F * a);
        float along = t * sight.dot(axis) - eyeAlong;
        return t > 0F && t < 1F && along >= 0F && along <= tubeLength(ringCount);
    }

    /**
     * For every non-air cell, the bit mask ({@code 1 << side}) of the sides a ghost mesh has to draw. A side is
     * dropped when the neighbouring cell hides it: either the neighbour is solid, or it is the very same kind of glass,
     * which keeps connected glass free of inner seams just like {@code shouldSideBeRendered} does in the world.
     * <p>
     * This leaves exactly one face on any boundary between two different blocks, so the mesh never contains two
     * coincident faces fighting over the same pixels.
     *
     * @param shape ring piece in shape layout
     * @param solid characters of the blocks that fully hide whatever is behind them
     * @return {@code [a][b][c]} masks; air cells are 0
     */
    public static int[][][] visibleSides(String[][] shape, Set<Character> solid) {
        int sizeA = shape[0][0].length();
        int sizeB = shape.length;
        int sizeC = shape[0].length;
        int[][][] sides = new int[sizeA][sizeB][sizeC];
        for (int a = 0; a < sizeA; a++) {
            for (int b = 0; b < sizeB; b++) {
                for (int c = 0; c < sizeC; c++) {
                    char self = shape[b][c].charAt(a);
                    if (self == AIR) continue;
                    int mask = 0;
                    for (int side = 0; side < SIDE_COUNT; side++) {
                        int na = a + SIDE_STEPS[side][0];
                        int nb = b + SIDE_STEPS[side][1];
                        int nc = c + SIDE_STEPS[side][2];
                        boolean inside = na >= 0 && na < sizeA && nb >= 0 && nb < sizeB && nc >= 0 && nc < sizeC;
                        char neighbour = inside ? shape[nb][nc].charAt(na) : AIR;
                        if (neighbour == AIR || (!solid.contains(neighbour) && neighbour != self)) {
                            mask |= 1 << side;
                        }
                    }
                    sides[a][b][c] = mask;
                }
            }
        }
        return sides;
    }

    /** Minecraft side id (down, up, north, south, west, east) of a unit world step. */
    public static int sideId(int x, int y, int z) {
        if (y < 0) return SIDE_DOWN;
        if (y > 0) return SIDE_UP;
        if (z < 0) return SIDE_NORTH;
        if (z > 0) return SIDE_SOUTH;
        if (x < 0) return SIDE_WEST;
        return SIDE_EAST;
    }

    /**
     * World side that the given structure-frame side of a block faces once the machine is placed with {@code facing}.
     */
    public static int worldSide(ExtendedFacing facing, int structureSide) {
        int[] world = new int[3];
        facing.getWorldOffset(SIDE_STEPS[structureSide], world);
        return sideId(world[0], world[1], world[2]);
    }

    /**
     * Min corner of a ring-0 cell, in world axes relative to the min corner of the carrier cell. Drawing a block at
     * this translation puts it exactly where StructureLib places the real block, in plain world orientation.
     */
    public static int[] cellMinCorner(ExtendedFacing facing, int a, int b, int c) {
        int[] world = new int[3];
        facing.getWorldOffset(
            new int[] { a - RING_SIZE / 2 - CARRIER_OFFSET_A, b - RING_SIZE / 2 - CARRIER_OFFSET_B,
                c - CARRIER_OFFSET_C },
            world);
        return world;
    }

    /** Centre of a ring, relative to the min corner of the carrier cell. */
    public static int[] ringCenterOffset(ExtendedFacing facing, int ringIndex) {
        int[] world = new int[3];
        facing.getWorldOffset(
            new int[] { -CARRIER_OFFSET_A, -CARRIER_OFFSET_B,
                RING_DEPTH / 2 - CARRIER_OFFSET_C + RING_DEPTH_STEP * ringIndex },
            world);
        return world;
    }

    /**
     * World offset, from the controller cell, of cell {@code (a, b, c)} in ring {@code ringIndex}: where StructureLib
     * puts the real block when the machine stands with {@code facing}. It is the same cell
     * {@link #cellMinCorner} addresses, only counted from the controller instead of the carrier, so the server can put
     * a ring back under a facing of its own choosing rather than the one the controller currently has. The shaft
     * pieces are laid out with the same offsets as the ring piece, so it addresses their cells too.
     */
    public static int[] ringCellOffset(ExtendedFacing facing, int ringIndex, int a, int b, int c) {
        int[] world = new int[3];
        facing
            .getWorldOffset(new int[] { a - RING_SIZE / 2, b - RING_SIZE / 2, c + RING_DEPTH_STEP * ringIndex }, world);
        return world;
    }

    /**
     * Model matrix of one ring for a mesh built with {@link #cellMinCorner}: a spin of {@code angleRadians} about the
     * machine axis through the centre of that ring, with ring 0 being the ring that holds the controller. A positive
     * angle turns clockwise for a player looking at the controller; at angle 0 the mesh is the world-aligned ring.
     * <p>
     * {@code carrierX/Y/Z} is the min corner of the carrier block, exactly the {@code x, y, z} a
     * {@code renderTileEntityAt} call hands over, and it is the origin the mesh is built against as well. The rotation
     * is a pure one (determinant +1) in world space, so textures keep their handedness and the mesh can be drawn with
     * back-face culling on.
     */
    public static Matrix4f spinMatrix(float carrierX, float carrierY, float carrierZ, ExtendedFacing facing,
        int ringIndex, float angleRadians) {
        int[] ring0Center = ringCenterOffset(facing, 0);
        int[] ringCenter = ringCenterOffset(facing, ringIndex);
        ForgeDirection axis = facing.getRelativeBackInWorld();
        // Cells are addressed by their min corner while a ring spins about its centre: bridge the half block on both
        // sides, pivot around the centre of ring 0, then carry the spun ring to the centre of its own slot.
        return new Matrix4f().translation(carrierX, carrierY, carrierZ)
            .translate(ringCenter[0] + 0.5F, ringCenter[1] + 0.5F, ringCenter[2] + 0.5F)
            .rotate(angleRadians, axis.offsetX, axis.offsetY, axis.offsetZ)
            .translate(-ring0Center[0] - 0.5F, -ring0Center[1] - 0.5F, -ring0Center[2] - 0.5F);
    }
}
