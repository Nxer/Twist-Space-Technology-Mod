package com.Nxer.TwistSpaceTechnology.config.general;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;

public final class CompatibilityConfig extends ConfigSection {

    public final boolean rewriteTravelStaff = bool(
        "RewriteEIOTravelStaffConfig",
        false,
        "Use the Teleport Staff's travel and blink ranges for the Travel Staff and its targeting for Yamato's blink."
            + " | 旅行权杖沿用传送权杖的传送和闪现距离，阎魔刀闪现使用传送权杖的目标选择方式");

    public CompatibilityConfig(ConfigReader reader) {
        super(reader, "general", "Ender IO compatibility | Ender IO 兼容");
    }
}
