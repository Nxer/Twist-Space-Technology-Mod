package com.Nxer.TwistSpaceTechnology.config.general;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;

public final class DebugConfig extends ConfigSection {

    public final boolean showAssemblyLineRecipe = bool(
        "Debug_DisplayAdvCircuitAssemblyLineCurrentRecipe",
        false,
        "Display the current advanced circuit assembly line recipe for troubleshooting.");

    public DebugConfig(ConfigReader reader) {
        super(reader, "debug", "Diagnostics");
    }
}
