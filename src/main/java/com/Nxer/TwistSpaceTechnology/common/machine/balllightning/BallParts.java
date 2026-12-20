package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import static com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallGeometry.CENTER_X;
import static com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallGeometry.CENTER_Y;
import static com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallGeometry.CENTER_Z;
import static com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.overlay;
import static com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.replace;
import static com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.rigid;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallGeometry.Cell;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallGeometry.Material;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.Part;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.Pos;

/** Both sides use the controller grid. The render anchor is at the discharge centre. */
public final class BallParts {

    public static final String CHAMBER = "chamber", POLES = "poles", INNER = "inner", OUTER = "outer";
    private static final List<StructureParts<Cell>> LAYOUTS = layouts();

    public static StructureParts<Cell> layout(int tier) {
        return LAYOUTS.get(tier - 1);
    }

    private static List<Cell> select(int tier, Predicate<Cell> keep) {
        return BallGeometry.part(tier)
            .stream()
            .filter(keep)
            .collect(Collectors.toList());
    }

    private static Pos position(Cell cell) {
        return new Pos(cell.x(), cell.y(), cell.z());
    }

    private static List<StructureParts<Cell>> layouts() {
        Part<Cell> shell = replace(CHAMBER, select(1, c -> c.material() == Material.CHAMBER_GLASS));
        Part<Cell> poles = overlay(
            POLES,
            select(1, c -> c.material() == Material.POLE_GLASS),
            CENTER_X,
            CENTER_Y,
            CENTER_Z);
        Part<Cell> inner = rigid(INNER, select(2, Cell::rotating), CENTER_X, CENTER_Y, CENTER_Z);
        Part<Cell> outer = rigid(OUTER, select(3, Cell::rotating), CENTER_X, CENTER_Y, CENTER_Z);
        return Arrays.asList(
            new StructureParts<>(BallParts::position, shell, poles),
            new StructureParts<>(BallParts::position, shell, poles, inner),
            new StructureParts<>(BallParts::position, shell, poles, inner, outer));
    }
}
