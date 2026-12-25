package com.Nxer.TwistSpaceTechnology.config.system;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;

public final class SystemConfig extends ConfigSection {

    public final boolean combatStats = bool("activateCombatStats", false, "Enable the unfinished combat stats system.");

    public final DysonSphere dysonSphere;

    public SystemConfig(ConfigReader reader, ConfigReader dsp) {
        super(reader, "combatstats", "Experimental systems");
        dysonSphere = new DysonSphere(dsp);
    }

    public static final class DysonSphere extends ConfigSection {

        public final boolean enabled = bool("enabled", true, "Enable Dyson Sphere machine crafting | 启用戴森球系统机器合成");

        private DysonSphere(ConfigReader reader) {
            super(reader, "dsp", "Dyson Sphere Program | 戴森球计划");
        }
    }
}
