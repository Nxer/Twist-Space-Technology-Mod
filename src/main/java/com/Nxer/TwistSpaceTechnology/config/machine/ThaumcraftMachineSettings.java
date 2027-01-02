package com.Nxer.TwistSpaceTechnology.config.machine;

import java.util.List;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;

/** Thaumcraft.cfg groups these controllers without imposing a shared crafting switch. */
public abstract class ThaumcraftMachineSettings extends MachineSettings {

    protected ThaumcraftMachineSettings(ConfigReader reader, String id) {
        super(reader, id);
    }

    protected ThaumcraftMachineSettings(ConfigReader reader, String id, Crafting crafting) {
        super(reader, id, crafting);
    }

    protected final List<Integer> nodeParallels(int t1, int t2, int t3, int t4) {
        return intArray(
            "parallelByTier",
            new int[] { t1, t2, t3, t4 },
            1,
            Integer.MAX_VALUE,
            "Parallel limit by tier (T1-T4) | 各级并行上限（T1 至 T4）");
    }

    protected final double nodeSpeedLimit(double fallback) {
        return speedLimit("maxNodeSpeedMultiplier", fallback, "Maximum node speed multiplier | 节点最高速度倍率");
    }
}
