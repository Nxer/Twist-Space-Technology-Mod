package com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor;

import static com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqRunBonus.DECAY_PER_IDLE_TICK;
import static com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqRunBonus.TICKS_PER_DAY;
import static com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqRunBonus.format;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * The bonus continuous running earns, as {@link MegaNqRunBonus} keeps it. A second is 20 ticks, an hour 72,000 and
 * a day 1,728,000. The factor is the square of 1 plus the running time's share of a day, that share cut off at one
 * half, so it is 2.25 from half a day on, as the tooltip says.
 */
class MegaNqRunBonusTest {

    private static final long HOUR = 60 * 60 * 20;

    @Test
    void aColdReactorHasNoBonus() {
        MegaNqRunBonus bonus = new MegaNqRunBonus();

        assertEquals(0L, bonus.ticks());
        assertEquals(1.0, bonus.multiplier(), 0.0);
        assertEquals("00:00:00", format(bonus.ticks()));
    }

    @Test
    void theShareOfADayIsSquaredOnTopOfOne() {
        // Three hours are an eighth of a day: 1.125 squared. Six hours are a quarter: 1.25 squared.
        MegaNqRunBonus bonus = new MegaNqRunBonus();
        bonus.credit(3 * HOUR);
        assertEquals(1.265625, bonus.multiplier(), 0.0);

        bonus.credit(3 * HOUR);
        assertEquals(1.5625, bonus.multiplier(), 0.0);
    }

    @Test
    void theFactorIsAtItsMaximumFromHalfADayOn() {
        // Half a day is the half the share is cut off at: 1.5 squared. The other half adds nothing.
        MegaNqRunBonus bonus = new MegaNqRunBonus();
        bonus.credit(12 * HOUR);
        assertEquals(2.25, bonus.multiplier(), 0.0);

        bonus.credit(12 * HOUR);
        assertEquals(24 * HOUR, bonus.ticks());
        assertEquals(2.25, bonus.multiplier(), 0.0);
    }

    @Test
    void theRunningTimeNeverExceedsADay() {
        MegaNqRunBonus bonus = new MegaNqRunBonus();
        bonus.credit(2 * TICKS_PER_DAY);

        assertEquals(TICKS_PER_DAY, bonus.ticks());
    }

    @Test
    void anIdleReactorForgetsTwentyTicksPerTickAndNoFurther() {
        MegaNqRunBonus bonus = new MegaNqRunBonus();
        bonus.credit(100);
        for (int tick = 0; tick < 5; tick++) bonus.forgetIdleTick();
        assertEquals(0L, bonus.ticks());

        bonus.forgetIdleTick();
        assertEquals(0L, bonus.ticks());
        assertEquals(1.0, bonus.multiplier(), 0.0);
    }

    @Test
    void anIdleReactorForgetsADayInOneAndTwoTenthsHours() {
        // 1,728,000 ticks in steps of 20 are 86,400 ticks of idling, 1.2 hours.
        MegaNqRunBonus bonus = new MegaNqRunBonus();
        bonus.credit(TICKS_PER_DAY);
        for (long tick = 0; tick < TICKS_PER_DAY / DECAY_PER_IDLE_TICK - 1; tick++) bonus.forgetIdleTick();
        assertEquals(DECAY_PER_IDLE_TICK, bonus.ticks());

        bonus.forgetIdleTick();
        assertEquals(0L, bonus.ticks());
    }

    @Test
    void aRunIsNeverCreditedBelowNothing() {
        MegaNqRunBonus bonus = new MegaNqRunBonus();
        bonus.credit(HOUR);
        bonus.credit(-100);
        assertEquals(HOUR, bonus.ticks());
    }

    @Test
    void aSavedRunningTimeIsKeptWithinBounds() {
        MegaNqRunBonus bonus = new MegaNqRunBonus();
        bonus.setTicks(-5);
        assertEquals(0L, bonus.ticks());

        bonus.setTicks(Long.MAX_VALUE);
        assertEquals(TICKS_PER_DAY, bonus.ticks());
    }

    @Test
    void theRunningTimeReadsHoursMinutesAndSeconds() {
        assertEquals("03:20:11", format(3 * HOUR + 20 * 60 * 20 + 11 * 20));
        assertEquals("24:00:00", format(TICKS_PER_DAY));
        assertEquals("00:00:01", format(20));
        assertEquals("00:00:00", format(19));
        assertEquals("00:00:00", format(-7));
    }
}
