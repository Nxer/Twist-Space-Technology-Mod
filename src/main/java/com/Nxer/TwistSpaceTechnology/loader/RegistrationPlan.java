package com.Nxer.TwistSpaceTechnology.loader;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import cpw.mods.fml.common.event.FMLServerStartingEvent;

/** The loaders supply the phase boundaries. Actions within each phase keep declaration order. */
public final class RegistrationPlan {

    public enum Phase {
        PRE_MATERIALS,
        ITEMS,
        EVENTS,
        MACHINES,
        POST_INIT,
        CRAFTING,
        TRANSITIONS,
        THAUMCRAFT_RECIPES,
        THAUMCRAFT_RESEARCH
    }

    private final Map<Phase, List<Runnable>> actions = new EnumMap<>(Phase.class);
    private final List<Consumer<FMLServerStartingEvent>> commands = new ArrayList<>();
    private int nextPhase;

    public void on(Phase phase, Runnable action) {
        checkOpen();
        actions.computeIfAbsent(phase, ignored -> new ArrayList<>())
            .add(action);
    }

    public void commands(Consumer<FMLServerStartingEvent> action) {
        checkOpen();
        commands.add(action);
    }

    private void checkOpen() {
        if (nextPhase != 0) throw new IllegalStateException("Cannot add registrations after startup has begun");
    }

    public void run(Phase phase) {
        if (phase.ordinal() != nextPhase) throw new IllegalStateException("Unexpected TST registration phase " + phase);
        nextPhase++;
        List<Runnable> pending = actions.remove(phase);
        if (pending != null) pending.forEach(Runnable::run);
    }

    // An integrated server may start more than once in the same client.
    public void registerCommands(FMLServerStartingEvent event) {
        commands.forEach(action -> action.accept(event));
    }
}
