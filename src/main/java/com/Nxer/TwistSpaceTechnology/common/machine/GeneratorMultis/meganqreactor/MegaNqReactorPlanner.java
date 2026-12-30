package com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nonnull;

import com.github.bsideup.jabel.Desugar;

/**
 * Plans one run of the Mega Naquadah Reactor from numbers alone: which coolant and excited liquid to burn, how many
 * recipes run in parallel and what every input costs. Fluids, hatches and the world stay with the machine, so this
 * class needs nothing but the JVM and is tested as such.
 * <p>
 * Coolant and excited liquid are optional boosts. Every pair of them is costed with every parallel it can pay for,
 * and the pair that generates most wins. A boost has to win outright to be taken: a tie goes to whatever was costed
 * before it, which is no boost, then the stronger fluids in the order the machine lists them. While everything is in
 * supply that is the order of the Large Naquadah Reactor; a strong fluid that is nearly spent no longer pins the
 * reactor to a handful of parallels.
 */
public final class MegaNqReactorPlanner {

    private MegaNqReactorPlanner() {}

    /** Efficiency of a run without coolant, the way the configuration states it: 100 is 100 %. */
    public static final int NO_COOLANT_EFFICIENCY = 100;

    /** Multiplier of a run without excited liquid. */
    public static final int NO_EXCITED_MULTIPLIER = 1;

    /** Ticks of a second in Minecraft. */
    public static final int TICKS_PER_SECOND = 20;

    /** The most one fluid stack can carry. Every requirement and every output of a run stays within it. */
    static final int MAX_FLUID_AMOUNT = Integer.MAX_VALUE;

    /** What the fuel recipe says, without its fluids. */
    @Desugar
    public record Fuel(int amountPerRecipe, int largestOutputPerRecipe, int baseOutput, int durationTicks) {}

    /** What the input hatches hold. */
    @Desugar
    public record Stock(long fuel, long liquidAir) {}

    /**
     * A coolant or an excited liquid the reactor may run with.
     *
     * @param fluid                    stands for the fluid; the planner only hands it back
     * @param multiplier               efficiency in percent for a coolant, power multiplier for an excited liquid
     * @param costPerParallelPerSecond what one parallel burns of it per second
     * @param available                what the input hatches hold of it
     */
    @Desugar
    public record Boost<F> (F fluid, int multiplier, long costPerParallelPerSecond, long available) {}

    /** What a run is planned from. The lists hold the coolants and excited liquids from strongest to weakest. */
    @Desugar
    public record Request<F> (int maxParallel, Fuel fuel, Stock stock, int liquidAirPerSecond, List<Boost<F>> coolants,
        List<Boost<F>> excitedLiquids) {}

    /**
     * One run. The two boosts are null when the run does without; the amounts are what the whole run costs.
     */
    @Desugar
    public record Plan<F> (int parallel, int excitedMultiplier, int coolantEfficiency, Boost<F> excitedLiquid,
        Boost<F> coolant, long fuelAmount, long liquidAirAmount, long coolantAmount, long excitedAmount, Fuel fuel) {

        /** Recipes of the run times the excited multiplier: what the recipe's fuel and outputs are scaled by. */
        public long batch() {
            return (long) parallel * excitedMultiplier;
        }

        /** Output per tick, with the runtime bonus the reactor has when the run starts. */
        public long outputEUt(double runtimeBonus) {
            return (long) ((double) fuel.baseOutput() * (coolantEfficiency / 100d)
                * excitedMultiplier
                * parallel
                * runtimeBonus);
        }
    }

    /** Why there is no plan. */
    public enum Shortage {
        /** Not even one recipe's worth of fuel. */
        FUEL,
        /** Fuel enough, but not the liquid air one parallel needs. */
        LIQUID_AIR,
        /** The recipe cannot be burned at all: no duration, no fuel or no output. */
        INVALID_RECIPE
    }

    /** A plan, or the reason there is none. */
    @Desugar
    public record Outcome<F> (Plan<F> plan, Shortage shortage) {

        public boolean found() {
            return plan != null;
        }
    }

    @Nonnull
    public static <F> Outcome<F> plan(Request<F> request) {
        Fuel fuel = request.fuel();
        if (fuel.durationTicks() <= 0 || fuel.amountPerRecipe() <= 0 || fuel.baseOutput() <= 0) {
            return new Outcome<>(null, Shortage.INVALID_RECIPE);
        }

        Stock stock = request.stock();
        if (stock.fuel() < fuel.amountPerRecipe()) {
            return new Outcome<>(null, Shortage.FUEL);
        }

        int seconds = seconds(fuel.durationTicks());
        long airPerParallel = (long) Math.max(0, request.liquidAirPerSecond()) * seconds;
        if (airPerParallel > 0 && affordable(stock.liquidAir(), airPerParallel) == 0) {
            return new Outcome<>(null, Shortage.LIQUID_AIR);
        }

        // From here on the plain run, without any boost, always pays for at least one parallel.
        long maxParallel = Math.max(1, request.maxParallel());
        long outputPerBatch = Math.max(1, fuel.largestOutputPerRecipe());
        Plan<F> best = null;
        long bestScore = -1;

        for (Boost<F> excited : withNoneFirst(request.excitedLiquids())) {
            int multiplier = multiplierOf(excited, NO_EXCITED_MULTIPLIER);
            long fuelPerParallel = (long) fuel.amountPerRecipe() * multiplier;
            // Fuel in and outputs out both have to fit one stack, whatever the parallel.
            long parallel = Math.min(maxParallel, affordable(stock.fuel(), fuelPerParallel));
            parallel = Math.min(parallel, affordable(Long.MAX_VALUE, outputPerBatch * multiplier));

            long excitedPerParallel = costPerParallel(excited, seconds);
            if (excitedPerParallel > 0) {
                parallel = Math.min(parallel, affordable(excited.available(), excitedPerParallel));
            }
            if (airPerParallel > 0) {
                parallel = Math.min(parallel, affordable(stock.liquidAir(), airPerParallel));
            }
            if (parallel <= 0) {
                continue;
            }

            for (Boost<F> coolant : withNoneFirst(request.coolants())) {
                int efficiency = multiplierOf(coolant, NO_COOLANT_EFFICIENCY);
                long coolantPerParallel = costPerParallel(coolant, seconds);
                long withCoolant = coolantPerParallel > 0
                    ? Math.min(parallel, affordable(coolant.available(), coolantPerParallel))
                    : parallel;
                // Fuel never exceeds MAX_FLUID_AMOUNT below, so multiplier * withCoolant does not either: a long score.
                long score = (long) efficiency * (multiplier * withCoolant);
                if (score > bestScore) {
                    bestScore = score;
                    // withCoolant is bounded by the configured parallel, an int.
                    best = new Plan<>(
                        (int) withCoolant,
                        multiplier,
                        efficiency,
                        excited,
                        coolant,
                        fuelPerParallel * withCoolant,
                        airPerParallel * withCoolant,
                        coolantPerParallel * withCoolant,
                        excitedPerParallel * withCoolant,
                        fuel);
                }
            }
        }

        if (best == null) {
            throw new IllegalStateException("no plan although one plain parallel is affordable");
        }
        return new Outcome<>(best, null);
    }

    /**
     * Seconds a recipe of {@code durationTicks} takes, counted upwards: 70 ticks are 4. The Large Naquadah Reactor
     * charges its per-second inputs on every twentieth tick from the first, so this is how many times it charges.
     */
    public static int seconds(int durationTicks) {
        return (int) ((durationTicks + (long) TICKS_PER_SECOND - 1) / TICKS_PER_SECOND);
    }

    /** The boosts that can be burned at all, with "none" in front of them. */
    private static <F> List<Boost<F>> withNoneFirst(List<Boost<F>> boosts) {
        List<Boost<F>> options = new ArrayList<>();
        options.add(null);
        if (boosts == null) {
            return options;
        }
        for (Boost<F> boost : boosts) {
            // An excited liquid below 1 would shrink the fuel it scales; a boost that costs nothing is not a fluid.
            if (boost != null && boost.multiplier() >= 1 && boost.costPerParallelPerSecond() > 0) {
                options.add(boost);
            }
        }
        return options;
    }

    private static int multiplierOf(Boost<?> boost, int without) {
        return boost == null ? without : boost.multiplier();
    }

    /** What one parallel burns of the boost over the whole run; nothing without a boost. */
    private static long costPerParallel(Boost<?> boost, int seconds) {
        return boost == null ? 0L : boost.costPerParallelPerSecond() * seconds;
    }

    /**
     * Parallels that {@code available} pays for at {@code cost} each, and that one stack can carry. {@code cost} is
     * positive.
     */
    private static long affordable(long available, long cost) {
        return Math.min(Math.max(0, available) / cost, MAX_FLUID_AMOUNT / cost);
    }
}
