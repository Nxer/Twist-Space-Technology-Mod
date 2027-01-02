package com.Nxer.TwistSpaceTechnology.config.general;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;

public final class GeneralConfig extends ConfigSection {

    public static final String RESET_KEY = "Auto_Reset_Config_Files";

    public final boolean autoReset = bool(
        RESET_KEY,
        false,
        "Reset all other TST settings on every startup until you turn this off. Disable before tuning machines.\n"
            + "开启后每次启动都会重置其余全部 TST 配置, 直到手动关闭. 调参前请先关闭.");

    public GeneralConfig(ConfigReader reader) {
        super(reader, "general", "Automatic reset");
    }
}
