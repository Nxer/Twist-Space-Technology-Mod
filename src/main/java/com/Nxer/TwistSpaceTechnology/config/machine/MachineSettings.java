package com.Nxer.TwistSpaceTechnology.config.machine;

import java.util.Locale;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigText;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;

/** The build registers each controller's static Settings class before GT creates controllers. */
public abstract class MachineSettings extends MachineConfig.NamedMachine {

    protected enum Registration {
        ENABLED,
        DISABLED,
        ALWAYS
    }

    private final String machineId;
    public final boolean enabled;

    protected MachineSettings(ConfigReader reader, String id) {
        this(reader, id, Registration.ENABLED);
    }

    protected MachineSettings(ConfigReader reader, String id, Registration registration) {
        super(reader, id);
        machineId = id;
        enabled = registration == Registration.ALWAYS || enable(registration == Registration.ENABLED);
    }

    protected final void sharedWith(String otherId) {
        title(
            MachineConfig.MachineNames.name(nameKey) + " / "
                + MachineConfig.MachineNames.name(MachineText.key(otherId, "name")));
    }

    protected final String tierSection(int number) {
        String key = MachineText.key(machineId, "tier." + number + ".name");
        section(MachineConfig.MachineNames.name(key));
        return key;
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

    protected final float speed(float fallback) {
        return positiveMultiplier("speedMultiplier", fallback, ConfigText.SPEED.text);
    }

    protected final float speedPerVoltageTier(float fallback) {
        return positiveMultiplier("speedPerVoltageTier", fallback, ConfigText.SPEED_PER_VOLTAGE_TIER.text);
    }

    protected final boolean perfectOverclock(boolean fallback) {
        return bool("perfectOverclock", fallback, ConfigText.PERFECT_OVERCLOCK.text);
    }

    protected final Mode mode(ConfigText label, int maxParallel, float speedMultiplier) {
        String prefix = label.name()
            .toLowerCase(Locale.ROOT);
        section(label.text);
        return new Mode(
            parallel(prefix + "Parallel", maxParallel, Integer.MAX_VALUE),
            positiveMultiplier(prefix + "SpeedMultiplier", speedMultiplier, ConfigText.SPEED.text));
    }

    public static final class Mode {

        public final int parallel;
        public final float speedMultiplier;

        private Mode(int parallel, float speedMultiplier) {
            this.parallel = parallel;
            this.speedMultiplier = speedMultiplier;
        }

        public String speedPercent() {
            return MachineText.percent(speedMultiplier);
        }
    }
}
