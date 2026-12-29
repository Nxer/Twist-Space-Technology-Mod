package com.Nxer.TwistSpaceTechnology.config.machine;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.Nxer.TwistSpaceTechnology.common.misc.OverclockType;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;
import com.Nxer.TwistSpaceTechnology.config.ConfigText;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;

/** Shared declarations for machine families. A base has neither a controller identity nor a crafting switch. */
public abstract class MachineDefaults extends ConfigSection {

    final Processing processing = new Processing();

    protected MachineDefaults(ConfigReader reader, String category, String heading) {
        super(reader, category, heading);
    }

    // Applied once at startup, from the nearest base outwards. Omitted keys do not duplicate the parent in the file.
    final void inherit(MachineDefaults parent) {
        Processing defaults = parent.processing;
        if (processing.parallel == 0) processing.parallel = defaults.parallel;
        if (processing.duration == 0) processing.duration = defaults.duration;
        if (processing.perfectOverclock == null) processing.perfectOverclock = defaults.perfectOverclock;
        if (processing.power == 0 && defaults.power > 0) {
            if (hasKey("euMultiplier")) power(defaults.power);
            else processing.power = defaults.power;
        }
    }

    protected final int parallel(String key, int fallback, int max) {
        return integer(key, fallback, 1, max, ConfigText.MAX_PARALLEL.text);
    }

    protected final int parallelPerRing(int fallback, int max) {
        return integer("parallelPerRing", fallback, 1, max, ConfigText.PARALLEL_PER_RING.text);
    }

    protected final int parallelPerPiece(int fallback, int max) {
        return integer("parallelPerPiece", fallback, 1, max, ConfigText.PARALLEL_PER_PIECE.text);
    }

    protected final int perfectOverclockPieces(int fallback, int max) {
        return integer("perfectOverclockPieces", fallback, 1, max, ConfigText.PERFECT_OVERCLOCK_PIECES.text);
    }

    protected final float speedValue(float fallback) {
        return positiveMultiplier("speedMultiplier", fallback, ConfigText.SPEED.text);
    }

    protected final float speedPerCoilTier(float fallback) {
        return positiveMultiplier("speedPerCoilTier", fallback, ConfigText.SPEED_PER_COIL_TIER.text);
    }

    protected final float speedPerVoltageTier(float fallback) {
        return positiveMultiplier("speedPerVoltageTier", fallback, ConfigText.SPEED_PER_VOLTAGE_TIER.text);
    }

    protected final boolean perfectOverclockValue(boolean fallback) {
        return bool("perfectOverclock", fallback, ConfigText.PERFECT_OVERCLOCK.text);
    }

    // Standard declarations also supply the controller defaults. Read raw values for custom formulas.
    protected final int parallel(int fallback, int max) {
        processing.parallel = parallel("parallel", fallback, max);
        return processing.parallel;
    }

    protected final float speed(float fallback) {
        float multiplier = speedValue(fallback);
        processing.duration = 1f / multiplier;
        return multiplier;
    }

    protected final float power(float fallback) {
        processing.power = positiveMultiplier("euMultiplier", fallback, ConfigText.POWER.text);
        return processing.power;
    }

    // Keep the decimal value when normalizing source recipes. Math.ceil(0.8f * 10d) would charge 9 EU/t.
    protected final double decimalPower(float fallback) {
        return Double.parseDouble(Float.toString(power(fallback)));
    }

    protected final boolean perfectOverclock(boolean fallback) {
        processing.perfectOverclock = perfectOverclockValue(fallback);
        return processing.perfectOverclock;
    }

    /** Declare in the same order as the controller's mode icons. */
    protected final Mode mode(ConfigText label, int maxParallel, float speedMultiplier) {
        String prefix = label.name()
            .toLowerCase(Locale.ROOT);
        section(label.text);
        Mode mode = new Mode(
            parallel(prefix + "Parallel", maxParallel, Integer.MAX_VALUE),
            positiveMultiplier(prefix + "SpeedMultiplier", speedMultiplier, ConfigText.SPEED.text));
        processing.modes.add(mode);
        return mode;
    }

    /** Unspecified parameters keep the controller's current structure or NBT values. */
    public static final class Processing {

        static final Processing INHERITED = new Processing();

        // Numeric configuration values are strictly positive. Both boolean values are valid overrides.
        private int parallel;
        private float duration;
        private float power;
        private Boolean perfectOverclock;
        private final List<Mode> modes = new ArrayList<>();

        private Mode mode(int index) {
            return modes.get(index >= 0 && index < modes.size() ? index : 0);
        }

        public int parallelOr(int current, int modeIndex) {
            if (!modes.isEmpty()) return mode(modeIndex).parallel;
            return parallel > 0 ? parallel : current;
        }

        public float durationOr(float current, int modeIndex) {
            if (!modes.isEmpty()) return mode(modeIndex).duration;
            return duration > 0 ? duration : current;
        }

        public float powerOr(float current) {
            return power > 0 ? power : current;
        }

        public boolean perfectOverclockOr(boolean current) {
            return perfectOverclock != null ? perfectOverclock : current;
        }

        /** Keep the full controller type when no whole-machine override was declared. */
        public OverclockType overclockTypeOr(OverclockType current) {
            if (perfectOverclock == null) return current;
            return perfectOverclock ? OverclockType.PerfectOverclock : OverclockType.NormalOverclock;
        }
    }

    public static final class Mode {

        public final int parallel;
        public final float speedMultiplier;
        private final float duration;

        private Mode(int parallel, float speedMultiplier) {
            this.parallel = parallel;
            this.speedMultiplier = speedMultiplier;
            duration = 1f / speedMultiplier;
        }

        public String speedPercent() {
            return MachineText.percent(speedMultiplier);
        }
    }
}
