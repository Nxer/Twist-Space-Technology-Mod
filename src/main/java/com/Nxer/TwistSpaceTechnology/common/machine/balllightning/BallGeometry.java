package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

import com.github.bsideup.jabel.Desugar;

/** The structure checker, rotor custody and renderer all use the same controller-relative cells. */
public final class BallGeometry {

    public static final int CENTER_X = 0;
    public static final int CENTER_Y = 42;
    public static final int CENTER_Z = 11;

    // Half profiles of the concealed windings. All six neighbours are solid casing.
    private static final int[] INNER_WINDING = { 23, 23, 23, 22, 22, 21, 20, 18, 17 };
    private static final int[] OUTER_WINDING = { 35, 35, 35, 34, 34, 33, 33, 32, 31 };
    private static final List<List<Cell>> PARTS = load();

    public enum Material {

        CONTROLLER,
        PORT,
        SHELL,
        TRIM,
        FRAME,
        SIDE_FRAME,
        BASIC,
        ANTENNA,
        DYSON_RING,
        RECEIVER,
        CONSOLE_GLASS,
        CHAMBER_GLASS,
        POLE_GLASS,
        RING_GLASS,
        FIELD,
        MATRIX,
        COIL;

        public boolean glass() {
            return this == CONSOLE_GLASS || this == CHAMBER_GLASS || this == POLE_GLASS || this == RING_GLASS;
        }
    }

    @Desugar
    public record Cell(int x, int y, int z, Material material, boolean rotating) {

        public boolean managed() {
            return rotating || material == Material.CHAMBER_GLASS;
        }
    }

    public static List<Cell> part(int tier) {
        return PARTS.get(tier - 1);
    }

    private static List<List<Cell>> load() {
        String path = "/assets/gtnhcommunitymod/structure/ball_lightning.bin.gz";
        InputStream resource = BallGeometry.class.getResourceAsStream(path);
        if (resource == null) throw new IllegalStateException("Missing Ball Lightning geometry");
        try (DataInputStream input = new DataInputStream(new GZIPInputStream(resource))) {
            if (input.readInt() != 0x424C4701) throw new IOException("Unknown Ball Lightning geometry format");
            Map<Integer, Cell> cells = new LinkedHashMap<>();
            readSection(input, cells, 1, false);
            addChamber(cells);
            List<Cell> base = take(cells);
            readSection(input, cells, 2, false);
            readSection(input, cells, 2, true);
            List<Cell> inner = take(cells);
            readSection(input, cells, 3, true);
            if (input.read() != -1) throw new IOException("Trailing Ball Lightning data");
            return Arrays.asList(base, inner, take(cells));
        } catch (IOException e) {
            throw new IllegalStateException("Invalid Ball Lightning geometry", e);
        }
    }

    private static List<Cell> take(Map<Integer, Cell> cells) {
        List<Cell> part = Collections.unmodifiableList(new ArrayList<>(cells.values()));
        cells.clear();
        return part;
    }

    // Each section is a list of X runs from the approved preview, relative to the discharge centre.
    private static void readSection(DataInputStream input, Map<Integer, Cell> cells, int tier, boolean moving)
        throws IOException {
        int runs = input.readUnsignedShort();
        for (int run = 0; run < runs; run++) {
            int start = input.readByte();
            int y = input.readByte();
            int z = input.readByte();
            int length = input.readUnsignedByte();
            int pigment = input.readUnsignedByte();
            for (int x = start; x < start + length; x++) {
                Material material = material(pigment, Math.abs(x), Math.abs(y), Math.abs(z), tier, moving);
                if (cells.put(key(x, y, z), cell(x, y, z, material, moving)) != null)
                    throw new IOException("Duplicate Ball Lightning cell");
            }
        }
    }

    private static Material material(int pigment, int x, int y, int z, int tier, boolean moving) throws IOException {
        if (pigment == 1 && z == 0) {
            if (moving && y % 2 == 0
                && y / 2 < INNER_WINDING.length
                && x == (tier == 2 ? INNER_WINDING : OUTER_WINDING)[y / 2]) return Material.COIL;
            if (tier == 1 && x == 0 && y == 14) return Material.FIELD;
            if (tier == 1 && x == 0 && y == 15) return Material.MATRIX;
        }
        return switch (pigment) {
            case 1 -> Material.SHELL;
            case 2 -> Material.TRIM;
            case 3 -> y == 18 ? Material.FRAME : Material.SIDE_FRAME;
            case 4 -> moving ? Material.RING_GLASS : Material.CONSOLE_GLASS;
            case 5 -> Material.CONTROLLER;
            case 6 -> y == 5 ? Material.POLE_GLASS : Material.BASIC;
            case 7 -> Material.TRIM;
            case 8 -> Material.ANTENNA;
            case 9 -> Material.DYSON_RING;
            case 10 -> Material.RECEIVER;
            case 11, 12 -> Material.PORT;
            default -> throw new IOException("Unknown Ball Lightning material " + pigment);
        };
    }

    // The preview drew the 4.29-block chamber as a separate transparent surface.
    private static void addChamber(Map<Integer, Cell> cells) {
        for (int y = -4; y <= 4; y++) {
            for (int x = -4; x <= 4; x++) {
                for (int z = -4; z <= 4; z++) {
                    int r2 = x * x + y * y + z * z;
                    int edge = Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z)));
                    if (r2 < 18 && edge < 4 || r2 - 2 * edge + 1 >= 18) continue;
                    cells.putIfAbsent(key(x, y, z), cell(x, y, z, Material.CHAMBER_GLASS, false));
                }
            }
        }
    }

    private static Cell cell(int x, int y, int z, Material material, boolean moving) {
        return new Cell(x + CENTER_X, y + CENTER_Y, z + CENTER_Z, material, moving);
    }

    private static int key(int x, int y, int z) {
        return (x + 64) << 14 | (y + 64) << 7 | z + 64;
    }
}
