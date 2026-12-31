package com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor;

import java.util.Locale;

/**
 * The bonus continuous running earns the Mega Naquadah Reactor. A run is credited in full when it starts, a day is
 * the most running time that counts, and an idle reactor forgets its running time twenty times faster than it was
 * earned. The factor is the square of 1 plus the running time's share of a day, that share cut off at one half: 1
 * at a cold start, 1.5625 after a quarter of a day, 2.25 from half a day on.
 * <p>
 * Half a day of running earns the most, as the tooltip says. The running time keeps counting up to a day all the
 * same, because a day is what an idle reactor forgets.
 */
public final class MegaNqRunBonus {

    /** Ticks of a second in Minecraft. */
    public static final int TICKS_PER_SECOND = 20;

    /** A day of running time: the most that counts, and what the share is taken of. */
    public static final long TICKS_PER_DAY = 24L * 60 * 60 * TICKS_PER_SECOND;

    /** Running time an idle reactor forgets per tick. */
    public static final long DECAY_PER_IDLE_TICK = 20;

    /**
     * How far the running time's share of a day adds to the factor before it is squared. Half a day of running
     * reaches it: 1.5 squared is 2.25.
     */
    private static final double MAX_TIME_ADDITION = 0.5D;

    private long ticks;

    /** Running time credited so far. */
    public long ticks() {
        return ticks;
    }

    /** Sets the running time as it was saved, kept between nothing and a day. */
    public void setTicks(long ticks) {
        this.ticks = Math.max(0, Math.min(ticks, TICKS_PER_DAY));
    }

    /** Credits a run of {@code runTicks}; the running time never exceeds a day. */
    public void credit(long runTicks) {
        setTicks(ticks + Math.max(0, runTicks));
    }

    /** One tick of an idle reactor. */
    public void forgetIdleTick() {
        setTicks(ticks - DECAY_PER_IDLE_TICK);
    }

    /** 1 at a cold start; the square of 1 plus the share of a day, that share cut off at one half. */
    public double multiplier() {
        double time = 1D + Math.min(MAX_TIME_ADDITION, (double) ticks / (double) TICKS_PER_DAY);
        return time * time;
    }

    /** Hours, minutes and seconds of a running time: the 1,728,000 ticks of 24 hours read 24:00:00. */
    public static String format(long ticks) {
        long seconds = Math.max(0, ticks) / TICKS_PER_SECOND;
        return String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, (seconds % 3600) / 60, seconds % 60);
    }
}
