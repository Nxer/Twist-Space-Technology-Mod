package com.Nxer.TwistSpaceTechnology.loader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.Nxer.TwistSpaceTechnology.loader.RegistrationPlan.Phase;

class RegistrationPlanTest {

    @Test
    void runsOnlyAtTheLoaderBoundaryAndKeepsCommandHooksAcrossWorlds() {
        RegistrationPlan plan = new RegistrationPlan();
        List<String> events = new ArrayList<>();
        plan.on(Phase.THAUMCRAFT_RESEARCH, () -> events.add("research"));
        plan.on(Phase.MACHINES, () -> events.add("first"));
        plan.on(Phase.MACHINES, () -> events.add("second"));
        plan.on(Phase.THAUMCRAFT_RECIPES, () -> events.add("recipe"));
        plan.commands(event -> events.add("command"));
        assertEquals(0, events.size());
        for (Phase phase : Phase.values()) plan.run(phase);
        plan.registerCommands(null);
        plan.registerCommands(null);
        assertEquals(Arrays.asList("first", "second", "recipe", "research", "command", "command"), events);
    }

    @Test
    void rejectsReorderingRepeatedPhasesAndLateActions() {
        RegistrationPlan plan = new RegistrationPlan();
        assertThrows(IllegalStateException.class, () -> plan.run(Phase.ITEMS));
        plan.run(Phase.PRE_MATERIALS);
        assertThrows(IllegalStateException.class, () -> plan.run(Phase.PRE_MATERIALS));
        assertThrows(IllegalStateException.class, () -> plan.on(Phase.ITEMS, () -> {}));
    }
}
