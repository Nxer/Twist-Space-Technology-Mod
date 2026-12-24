package com.Nxer.TwistSpaceTechnology.config.general;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;

public final class GeneralConfig extends ConfigSection {

    public static final String RESET_KEY = "Auto_Reset_Config_Files";

    public final boolean autoResetTestBuilds = bool(
        RESET_KEY,
        false,
        "Restore all other TST settings, including legacy/Machines.cfg, on every test or dirty build.\n"
            + "Set this to false before tuning machines. This switch stays enabled until you turn it off.");

    public GeneralConfig(ConfigReader reader) {
        super(reader, "general", "Automatic reset");
    }
}
