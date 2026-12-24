package com.Nxer.TwistSpaceTechnology.config.general;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;

public final class CompatibilityConfig extends ConfigSection {

    public final boolean rewriteTravelStaff = bool(
        "RewriteEIOTravelStaffConfig",
        false,
        "Use the Ender IO teleport staff distances for the travel staff and Yamato.");

    public CompatibilityConfig(ConfigReader reader) {
        super(reader, "general", "Ender IO compatibility");
    }
}
