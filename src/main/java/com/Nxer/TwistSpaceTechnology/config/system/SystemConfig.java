package com.Nxer.TwistSpaceTechnology.config.system;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;

public final class SystemConfig extends ConfigSection {

    public final boolean combatStats = bool("activateCombatStats", false, "Enable the unfinished combat stats system.");

    public SystemConfig(ConfigReader reader) {
        super(reader, "combatstats", "Experimental systems");
    }
}
