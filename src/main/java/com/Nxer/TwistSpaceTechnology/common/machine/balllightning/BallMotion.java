package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import com.github.bsideup.jabel.Desugar;

/** Sampled only on power or layer changes. Recipe pulses do not restart the drive. */
@Desugar
public record BallMotion(long changedAt, boolean powered, double drive, double core, double inner, double outer,
    int disabled) {

    private static final int RAMP_TICKS = 24;
    public static final BallMotion STOPPED = new BallMotion(0, false, 0, 0, 0, 0, 0);

    public enum Layer {

        MEMBRANE,
        CORE,
        ARCS,
        POLES,
        INNER_RING,
        OUTER_RING,
        INNER_SPIN,
        OUTER_SPIN,
        INNER_GLOW,
        OUTER_GLOW;

        public boolean enabled(int disabled) {
            return (disabled & 1 << ordinal()) == 0;
        }

        public int set(int disabled, boolean enabled) {
            int flag = 1 << ordinal();
            return enabled ? disabled & ~flag : disabled | flag;
        }
    }

    public boolean visible(Layer layer) {
        return layer.enabled(disabled);
    }

    public BallMotion change(long now, boolean power, int mask) {
        if (powered == power && disabled == mask) return this;
        return new BallMotion(now, power, driveAt(now), coreAt(now), innerAt(now), outerAt(now), mask);
    }

    private double driveAt(double now) {
        double dt = Math.max(0, now - changedAt) / RAMP_TICKS;
        return Math.max(0, Math.min(1, drive + (powered ? dt : -dt)));
    }

    public double speed(double now) {
        double v = driveAt(now);
        return v * v * (3 - 2 * v);
    }

    private static double integral(double v) {
        return v * v * v * (1 - .5 * v);
    }

    // Integrate the smoothstep ramp so reversal and pauses preserve angular position.
    private double travel(double now) {
        double ramp = RAMP_TICKS * Math.abs(integral(driveAt(now)) - integral(drive));
        return ramp + (powered ? Math.max(0, now - changedAt - RAMP_TICKS * (1 - drive)) : 0);
    }

    public double coreAt(double now) {
        return (core + travel(now) * 360 / 520) % 360;
    }

    public double innerAt(double now) {
        return visible(Layer.INNER_SPIN) ? (inner - travel(now) * 360 / 480) % 360 : inner;
    }

    public double outerAt(double now) {
        return visible(Layer.OUTER_SPIN) ? (outer + travel(now) * 360 / 720) % 360 : outer;
    }
}
