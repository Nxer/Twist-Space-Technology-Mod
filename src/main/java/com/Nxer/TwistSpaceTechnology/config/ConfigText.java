package com.Nxer.TwistSpaceTechnology.config;

/** Shared bilingual labels for machine settings. */
public enum ConfigText {

    ENABLE("Enable machine crafting", "启用机器合成"),
    MAX_PARALLEL("Maximum parallel recipes", "最大并行数"),
    PARALLEL_PER_RING("Parallel recipes per ring", "每环并行数"),
    PARALLEL_PER_PIECE("Parallel recipes per piece", "每层并行数"),
    PERFECT_OVERCLOCK_PIECES("Pieces required for perfect overclocking", "无损超频所需层数"),
    SPEED("Speed multiplier", "速度倍率"),
    SPEED_PER_COIL_TIER("Speed multiplier per coil tier", "每级线圈速度倍率"),
    SPEED_PER_VOLTAGE_TIER("Speed multiplier per voltage tier", "每级电压速度倍率"),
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
