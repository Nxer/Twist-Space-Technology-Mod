package com.Nxer.TwistSpaceTechnology.common.structure.animation;

import static com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.overlay;
import static com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.replace;
import static com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.rigid;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallGeometry;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallGeometry.Cell;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallParts;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.Pos;

class StructurePartsTest {

    @Test
    void layoutsMatchEveryOriginalCellAndExcludeThePoles() {
        int[] counts = { 186, 4817, 18242 };
        for (int tier = 1; tier <= counts.length; tier++) {
            StructureParts<Cell> layout = BallParts.layout(tier);
            assertEquals(counts[tier - 1], layout.candidates.size());
            assertEquals(48, layout.part(BallParts.POLES).cells.size());
            assertEquals(StructureParts.Kind.REPLACEMENT, layout.part(BallParts.CHAMBER).kind);
            for (int level = 1; level <= tier; level++) {
                for (Cell cell : BallGeometry.part(level)) {
                    Pos pos = layout.position(cell);
                    if (cell.managed()) assertSame(cell, layout.candidates.get(pos));
                    else assertFalse(layout.candidates.containsKey(pos));
                }
            }
        }
    }

    @Test
    void ambiguousPartsAreRejectedBeforeWorldAccess() {
        List<Pos> cells = Arrays.asList(new Pos(0, 0, 1), new Pos(0, 0, 2));
        assertThrows(
            IllegalArgumentException.class,
            () -> new StructureParts<Pos>(p -> p, rigid("a", cells, 0, 0, 0), overlay("b", cells)));
        assertThrows(
            IllegalArgumentException.class,
            () -> new StructureParts<Pos>(
                p -> p,
                replace("a", cells),
                overlay("a", Collections.singletonList(new Pos(0, 0, 3)))));
        assertThrows(IllegalArgumentException.class, () -> rigid("a", cells, 0, Double.NaN, 0));
        assertThrows(IllegalArgumentException.class, () -> replace("a", Collections.emptyList()));
        assertTrue(new StructureParts<Pos>(p -> p, overlay("a", cells)).candidates.isEmpty());
    }
}
