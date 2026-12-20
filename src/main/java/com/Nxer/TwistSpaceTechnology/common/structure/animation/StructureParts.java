package com.Nxer.TwistSpaceTechnology.common.structure.animation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import com.github.bsideup.jabel.Desugar;

/**
 * Shared, immutable description of one layout. Use the machine's own immutable cells on both sides.
 * Build once per layout, never per frame. Coordinates refer to block centres in the local grid.
 */
public final class StructureParts<C> {

    @Desugar
    public record Pos(int x, int y, int z) {

        public Pos offset(int dx, int dy, int dz) {
            return new Pos(x + dx, y + dy, z + dz);
        }
    }

    public enum Kind {
        RIGID,
        REPLACEMENT,
        OVERLAY
    }

    public static final class Part<C> {

        public final String id;
        public final Kind kind;
        public final List<C> cells;
        public final double pivotX, pivotY, pivotZ;

        private Part(String id, Kind kind, Collection<C> cells, double x, double y, double z) {
            if (id == null || id.trim()
                .isEmpty()) throw new IllegalArgumentException("Missing part ID");
            if (cells.isEmpty()) throw new IllegalArgumentException("Empty part " + id);
            if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z))
                throw new IllegalArgumentException("Invalid pivot for " + id);
            this.id = id;
            this.kind = kind;
            this.cells = Collections.unmodifiableList(new ArrayList<>(cells));
            pivotX = x;
            pivotY = y;
            pivotZ = z;
        }
    }

    /** Remove the original blocks and draw an independently moving mesh. */
    public static <C> Part<C> rigid(String id, Collection<C> cells, double x, double y, double z) {
        return new Part<>(id, Kind.RIGID, cells, x, y, z);
    }

    /** Remove the original blocks and supply a custom effect instead of a block mesh. */
    public static <C> Part<C> replace(String id, Collection<C> cells) {
        return new Part<>(id, Kind.REPLACEMENT, cells, 0, 0, 0);
    }

    /** Keep the blocks in the world. Only the extra layer belongs to the renderer. */
    public static <C> Part<C> overlay(String id, Collection<C> cells) {
        return overlay(id, cells, 0, 0, 0);
    }

    public static <C> Part<C> overlay(String id, Collection<C> cells, double x, double y, double z) {
        return new Part<>(id, Kind.OVERLAY, cells, x, y, z);
    }

    public final Map<String, Part<C>> parts;
    /** Eligible cells only. Check actual ownership with StructureBlockStorage before accepting an empty cell. */
    public final Map<Pos, C> candidates;
    private final Function<C, Pos> position;

    @SafeVarargs
    public StructureParts(Function<C, Pos> position, Part<C>... groups) {
        this.position = Objects.requireNonNull(position);
        Map<String, Part<C>> byId = new LinkedHashMap<>();
        Map<Pos, String> assigned = new LinkedHashMap<>();
        Map<Pos, C> selected = new LinkedHashMap<>();
        for (Part<C> part : groups) {
            if (byId.put(part.id, part) != null) throw new IllegalArgumentException("Duplicate part ID " + part.id);
            for (C cell : part.cells) {
                Pos pos = Objects.requireNonNull(position.apply(Objects.requireNonNull(cell)));
                String previous = assigned.put(pos, part.id);
                if (previous != null)
                    throw new IllegalArgumentException("Cell " + pos + " in " + previous + " and " + part.id);
                if (part.kind != Kind.OVERLAY) selected.put(pos, cell);
            }
        }
        parts = Collections.unmodifiableMap(byId);
        candidates = Collections.unmodifiableMap(selected);
    }

    public Pos position(C cell) {
        return position.apply(cell);
    }

    public Part<C> part(String id) {
        Part<C> part = parts.get(id);
        if (part == null) throw new IllegalArgumentException("Unknown part " + id);
        return part;
    }
}
