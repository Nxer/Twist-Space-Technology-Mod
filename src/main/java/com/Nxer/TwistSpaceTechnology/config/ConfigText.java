package com.Nxer.TwistSpaceTechnology.config;

/** Shared bilingual labels for machine settings. */
public enum ConfigText {

    ENABLE("Enable machine", "启用机器"),
    MAX_PARALLEL("Maximum parallel recipes", "最大并行数"),
    SPEED("Speed multiplier", "速度倍率"),
    POWER("Power multiplier", "功耗倍率"),
    PERFECT_OVERCLOCK("Enable perfect overclocking", "启用无损超频"),
    NORMAL("Normal mode", "普通模式"),
    PASSIVE("Passive mode", "被动模式"),
    GENERAL("General", "通用");

    public final String text;

    ConfigText(String english, String chinese) {
        text = english + " | " + chinese;
    }
}
