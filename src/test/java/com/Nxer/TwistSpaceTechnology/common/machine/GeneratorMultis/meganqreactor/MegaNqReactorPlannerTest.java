package com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor;

import static com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.NO_COOLANT_EFFICIENCY;
import static com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.NO_EXCITED_MULTIPLIER;
import static com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.plan;
import static com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.seconds;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;

import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.Boost;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.Fuel;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.Outcome;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.Plan;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.Request;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.Shortage;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.Stock;

/**
 * How one run of the Mega Naquadah Reactor is planned: which coolant and excited liquid it takes, how far the
 * parallel goes and what everything costs. The fluids stand in as their names; the figures are those of the game
 * (1 mB of fuel, 2,400 mB of liquid air per parallel and second, 500 / 275 % coolant, 64 / 16 x excited liquid) and
 * what is expected is worked out by hand.
 */
class MegaNqReactorPlannerTest {

    private static final int AIR_PER_PARALLEL_AND_SECOND = 2400;
    private static final long PLENTY = 1_000_000_000L;

    /** 1 mB of fuel for 1 mB of output, 100 EU/t, one second. */
    private static final Fuel ONE_SECOND_FUEL = new Fuel(1, 1, 100, 20);

    private static final Boost<String> TIME = boost("time", 500, 20, PLENTY);
    private static final Boost<String> CRYOTHEUM = boost("cryotheum", 275, 1000, PLENTY);
    private static final Boost<String> SPACE = boost("space", 64, 20, PLENTY);
    private static final Boost<String> CATALYST = boost("catalyst", 16, 20, PLENTY);

    private static Boost<String> boost(String fluid, int multiplier, long costPerSecond, long available) {
        return new Boost<>(fluid, multiplier, costPerSecond, available);
    }

    private static Request<String> request(int maxParallel, Fuel fuel, long fuelStock, long liquidAir) {
        return new Request<>(
            maxParallel,
            fuel,
            new Stock(fuelStock, liquidAir),
            AIR_PER_PARALLEL_AND_SECOND,
            Arrays.asList(TIME, CRYOTHEUM),
            Arrays.asList(SPACE, CATALYST));
    }

    /** The default request of 1,000 parallels with everything in supply. */
    private static Request<String> supplied() {
        return request(1000, ONE_SECOND_FUEL, PLENTY, PLENTY);
    }

    private static Request<String> withoutBoosts(Request<String> request) {
        return new Request<>(
            request.maxParallel(),
            request.fuel(),
            request.stock(),
            request.liquidAirPerSecond(),
            Collections.<Boost<String>>emptyList(),
            Collections.<Boost<String>>emptyList());
    }

    private static Plan<String> planned(Request<String> request) {
        Outcome<String> outcome = plan(request);
        assertTrue(outcome.found(), "a plan was expected, shortage " + outcome.shortage());
        return outcome.plan();
    }

    // region Everything in supply

    @Test
    void everythingInSupplyRunsTheStrongestPairAtFullParallel() {
        Plan<String> plan = planned(supplied());

        assertEquals(1000, plan.parallel());
        assertSame(SPACE, plan.excitedLiquid());
        assertEquals(64, plan.excitedMultiplier());
        assertSame(TIME, plan.coolant());
        assertEquals(500, plan.coolantEfficiency());
        assertEquals(64_000L, plan.fuelAmount());
        assertEquals(2_400_000L, plan.liquidAirAmount());
        assertEquals(20_000L, plan.coolantAmount());
        assertEquals(20_000L, plan.excitedAmount());
        assertEquals(64_000L, plan.batch());
        assertEquals(32_000_000L, plan.outputEUt(1.0));
    }

    @Test
    void perSecondInputsAreChargedForEverySecondOfTheRun() {
        // 70 ticks are 4 seconds: the Large Naquadah Reactor charges on tick 0, 20, 40 and 60.
        Plan<String> plan = planned(request(1000, new Fuel(1, 1, 100, 70), PLENTY, PLENTY));

        assertEquals(4, seconds(70));
        assertEquals(9_600_000L, plan.liquidAirAmount());
        assertEquals(80_000L, plan.coolantAmount());
        assertEquals(80_000L, plan.excitedAmount());
        assertEquals(64_000L, plan.fuelAmount());
    }

    @Test
    void tiesGoToTheFluidListedFirst() {
        Boost<String> first = boost("first", 500, 20, PLENTY);
        Boost<String> second = boost("second", 500, 20, PLENTY);

        Plan<String> plan = planned(
            new Request<>(
                1000,
                ONE_SECOND_FUEL,
                new Stock(PLENTY, PLENTY),
                AIR_PER_PARALLEL_AND_SECOND,
                Arrays.asList(first, second),
                Collections.<Boost<String>>emptyList()));

        assertSame(first, plan.coolant());
    }

    // endregion

    // region Fluids that are nearly spent

    @Test
    void aNearlySpentExcitedLiquidNoLongerStopsTheReactor() {
        // 1,000 mB of space fluid pay for 50 parallels: 64 x 50 = 3,200. The catalyst pays for 1,000: 16 x 1,000.
        Request<String> supplied = supplied();
        Plan<String> plan = planned(
            new Request<>(
                1000,
                ONE_SECOND_FUEL,
                supplied.stock(),
                AIR_PER_PARALLEL_AND_SECOND,
                supplied.coolants(),
                Arrays.asList(boost("space", 64, 20, 1000), CATALYST)));

        assertSame(CATALYST, plan.excitedLiquid());
        assertEquals(16, plan.excitedMultiplier());
        assertEquals(1000, plan.parallel());
        assertEquals(20_000L, plan.excitedAmount());
        assertEquals(16_000L, plan.fuelAmount());
    }

    @Test
    void aStrongCoolantIsTradedForAWeakerOneWhenItCannotPayForTheParallel() {
        // 25 seconds: time fluid costs 500 per parallel, cryotheum 25,000. 30,000 of time fluid pay for 60 parallels,
        // worth 500 x 60 = 30,000; cryotheum pays for 1,000, worth 275 x 1,000 = 275,000.
        Fuel longRun = new Fuel(1, 1, 100, 500);
        Boost<String> cryotheum = boost("cryotheum", 275, 1000, 25_000_000L);
        Plan<String> plan = planned(
            new Request<>(
                1000,
                longRun,
                new Stock(PLENTY, PLENTY),
                AIR_PER_PARALLEL_AND_SECOND,
                Arrays.asList(boost("time", 500, 20, 30_000), cryotheum),
                Collections.<Boost<String>>emptyList()));

        assertEquals(25, seconds(500));
        assertSame(cryotheum, plan.coolant());
        assertEquals(275, plan.coolantEfficiency());
        assertEquals(1000, plan.parallel());
        assertEquals(25_000_000L, plan.coolantAmount());
    }

    @Test
    void aStrongCoolantIsKeptWhileItOutgeneratesAWeakerOne() {
        // 499,500 of time fluid pay for 999 parallels, worth 500 x 999 = 499,500 against cryotheum's 275,000.
        Boost<String> time = boost("time", 500, 20, 499_500);
        Plan<String> plan = planned(
            new Request<>(
                1000,
                new Fuel(1, 1, 100, 500),
                new Stock(PLENTY, PLENTY),
                AIR_PER_PARALLEL_AND_SECOND,
                Arrays.asList(time, boost("cryotheum", 275, 1000, 25_000_000L)),
                Collections.<Boost<String>>emptyList()));

        assertSame(time, plan.coolant());
        assertEquals(999, plan.parallel());
        assertEquals(499_500L, plan.coolantAmount());
    }

    @Test
    void aCoolantThatIsOnlyLeftOverIsNotBurned() {
        // 1,000 mB of time fluid pay for 50 of 1,000 parallels: 500 x 50 = 25,000 against 100 x 1,000 without.
        Plan<String> plan = planned(
            new Request<>(
                1000,
                ONE_SECOND_FUEL,
                new Stock(PLENTY, PLENTY),
                AIR_PER_PARALLEL_AND_SECOND,
                Collections.singletonList(boost("time", 500, 20, 1000)),
                Collections.<Boost<String>>emptyList()));

        assertNull(plan.coolant());
        assertEquals(NO_COOLANT_EFFICIENCY, plan.coolantEfficiency());
        assertEquals(0L, plan.coolantAmount());
        assertEquals(1000, plan.parallel());
    }

    @Test
    void aCoolantWorthNoMoreThanNoneStaysInTheHatch() {
        Plan<String> plan = planned(
            new Request<>(
                1000,
                ONE_SECOND_FUEL,
                new Stock(PLENTY, PLENTY),
                AIR_PER_PARALLEL_AND_SECOND,
                Collections.singletonList(boost("water", 100, 1000, 5_000_000L)),
                Collections.<Boost<String>>emptyList()));

        assertNull(plan.coolant());
    }

    @Test
    void thePairThatGeneratesMostIsTakenTogether() {
        // Time fluid pays for 50 parallels: with space fluid that is 500 x 64 x 50 = 1,600,000, against
        // 100 x 64 x 1,000 = 6,400,000 without a coolant.
        Plan<String> plan = planned(
            new Request<>(
                1000,
                ONE_SECOND_FUEL,
                new Stock(PLENTY, PLENTY),
                AIR_PER_PARALLEL_AND_SECOND,
                Collections.singletonList(boost("time", 500, 20, 1000)),
                Collections.singletonList(SPACE)));

        assertSame(SPACE, plan.excitedLiquid());
        assertNull(plan.coolant());
        assertEquals(1000, plan.parallel());
    }

    // endregion

    // region Supply that falls short

    @Test
    void liquidAirShortOfTheFullParallelLowersTheParallel() {
        // 720,000 mB are 300 parallels for one second.
        Plan<String> plan = planned(withoutBoosts(request(1000, ONE_SECOND_FUEL, PLENTY, 720_000)));

        assertEquals(300, plan.parallel());
        assertEquals(720_000L, plan.liquidAirAmount());
        assertEquals(300L, plan.fuelAmount());
    }

    @Test
    void fuelShortOfTheFullParallelLowersTheParallel() {
        Plan<String> plan = planned(withoutBoosts(request(1000, ONE_SECOND_FUEL, 7, PLENTY)));

        assertEquals(7, plan.parallel());
        assertEquals(7L, plan.fuelAmount());
        assertEquals(16_800L, plan.liquidAirAmount());
    }

    @Test
    void notOneParallelsWorthOfLiquidAirIsAShortageOfLiquidAir() {
        assertEquals(Shortage.LIQUID_AIR, plan(withoutBoosts(request(1000, ONE_SECOND_FUEL, PLENTY, 2399))).shortage());
        assertEquals(Shortage.LIQUID_AIR, plan(withoutBoosts(request(1000, ONE_SECOND_FUEL, 1, 0))).shortage());
    }

    @Test
    void noFuelIsAShortageOfFuelWhateverElseIsMissing() {
        assertEquals(Shortage.FUEL, plan(withoutBoosts(request(1000, ONE_SECOND_FUEL, 0, 0))).shortage());
    }

    @Test
    void aHugeConfiguredParallelStaysWithinOneStack() {
        // 2,400 mB per parallel: one stack of liquid air pays for 2,147,483,647 / 2,400 = 894,784 parallels.
        Plan<String> plan = planned(
            withoutBoosts(request(Integer.MAX_VALUE, ONE_SECOND_FUEL, 1_000_000_000_000L, 1_000_000_000_000L)));

        assertEquals(894_784, plan.parallel());
        assertEquals(2_147_481_600L, plan.liquidAirAmount());
        assertEquals(894_784L, plan.fuelAmount());
    }

    @Test
    void outputsTooHaveToFitOneStack() {
        // 100,000 mB of output per recipe: one stack holds 21,474 recipes, however many parallels are allowed.
        Plan<String> plan = planned(
            withoutBoosts(
                new Request<>(
                    Integer.MAX_VALUE,
                    new Fuel(1, 100_000, 100, 20),
                    new Stock(PLENTY, 0),
                    0,
                    Collections.<Boost<String>>emptyList(),
                    Collections.<Boost<String>>emptyList())));

        assertEquals(21_474, plan.parallel());
        assertEquals(2_147_400_000L, 100_000L * plan.batch());
    }

    @Test
    void noLiquidAirConsumptionLeavesTheParallelToTheFuel() {
        Plan<String> plan = planned(
            withoutBoosts(new Request<>(1000, ONE_SECOND_FUEL, new Stock(PLENTY, 0), 0, null, null)));

        assertEquals(1000, plan.parallel());
        assertEquals(0L, plan.liquidAirAmount());
        assertNull(plan.coolant());
        assertNull(plan.excitedLiquid());
    }

    // endregion

    // region Fluids and recipes that cannot be used

    @Test
    void anExcitedMultiplierBelowOneIsIgnored() {
        // A multiplier of 0 would scale the fuel down to nothing.
        Plan<String> plan = planned(
            new Request<>(
                1000,
                ONE_SECOND_FUEL,
                new Stock(PLENTY, PLENTY),
                AIR_PER_PARALLEL_AND_SECOND,
                Collections.<Boost<String>>emptyList(),
                Arrays.asList(boost("none", 0, 20, PLENTY), boost("negative", -5, 20, PLENTY), SPACE)));

        assertSame(SPACE, plan.excitedLiquid());
    }

    @Test
    void aBoostWithoutCostOrEffectIsIgnored() {
        Plan<String> plan = planned(
            new Request<>(
                1000,
                ONE_SECOND_FUEL,
                new Stock(PLENTY, PLENTY),
                AIR_PER_PARALLEL_AND_SECOND,
                Arrays.asList(boost("free", 500, 0, PLENTY), boost("nothing", 0, 1000, PLENTY)),
                Collections.singletonList(boost("free", 64, 0, PLENTY))));

        assertNull(plan.coolant());
        assertNull(plan.excitedLiquid());
        assertEquals(NO_COOLANT_EFFICIENCY, plan.coolantEfficiency());
        assertEquals(NO_EXCITED_MULTIPLIER, plan.excitedMultiplier());
    }

    @Test
    void aFuelRecipeThatCannotBeBurnedIsRefused() {
        assertEquals(Shortage.INVALID_RECIPE, plan(request(1000, new Fuel(1, 1, 100, 0), PLENTY, PLENTY)).shortage());
        assertEquals(Shortage.INVALID_RECIPE, plan(request(1000, new Fuel(1, 1, 100, -20), PLENTY, PLENTY)).shortage());
        assertEquals(Shortage.INVALID_RECIPE, plan(request(1000, new Fuel(0, 1, 100, 20), PLENTY, PLENTY)).shortage());
        assertEquals(Shortage.INVALID_RECIPE, plan(request(1000, new Fuel(1, 1, 0, 20), PLENTY, PLENTY)).shortage());
        assertEquals(Shortage.INVALID_RECIPE, plan(request(1000, new Fuel(1, 1, -5, 20), 0, 0)).shortage());
    }

    // endregion

    // region Figures worked out on their own

    @Test
    void secondsCountEveryTwentiethTickFromTheFirst() {
        assertEquals(1, seconds(1));
        assertEquals(1, seconds(20));
        assertEquals(2, seconds(21));
        assertEquals(3, seconds(60));
        assertEquals(4, seconds(70));
        assertEquals(4, seconds(80));
        assertEquals(5, seconds(100));
        assertEquals(8, seconds(150));
        assertEquals(8, seconds(160));
        assertEquals(12, seconds(240));
        assertEquals(25, seconds(500));
        assertEquals(107_374_183, seconds(Integer.MAX_VALUE));
    }

    @Test
    void outputIsBaseTimesEfficiencyTimesMultiplierTimesParallelTimesBonus() {
        Fuel mkVI = new Fuel(1, 1, 2_077_795_200, 240);
        Plan<String> plan = new Plan<>(1000, 64, 275, null, null, 0, 0, 0, 0, mkVI);

        // 2,077,795,200 x 2.75 x 64 x 1,000, and the same with the 24-hour bonus.
        assertEquals(365_691_955_200_000L, plan.outputEUt(1.0));
        assertEquals(822_806_899_200_000L, plan.outputEUt(2.25));

        Plan<String> plain = new Plan<>(1000, 1, 100, null, null, 0, 0, 0, 0, ONE_SECOND_FUEL);
        assertEquals(100_000L, plain.outputEUt(1.0));
        assertEquals(156_250L, plain.outputEUt(1.5625));
    }

    // endregion
}
