package com.Nxer.TwistSpaceTechnology.config.machine;

import java.math.BigDecimal;
import java.util.Locale;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigText;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;

/** The build registers each controller's static Settings class before GT creates controllers. */
public abstract class MachineSettings extends MachineConfig.NamedMachine {

    private final String machineId;

    protected MachineSettings(ConfigReader reader, String id) {
        super(reader, id);
        machineId = id;
    }

    protected final String tierSection(int number) {
        String key = MachineText.key(machineId, "tier." + number + ".name");
        section(MachineConfig.MachineNames.name(key));
        return key;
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
            return new BigDecimal(Float.toString(speedMultiplier)).movePointRight(2)
                .stripTrailingZeros()
                .toPlainString() + "%";
        }
    }
}
