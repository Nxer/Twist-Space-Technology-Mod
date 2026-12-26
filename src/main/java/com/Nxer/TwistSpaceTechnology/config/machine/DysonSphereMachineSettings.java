package com.Nxer.TwistSpaceTechnology.config.machine;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;

public abstract class DysonSphereMachineSettings extends MachineSettings {

    protected DysonSphereMachineSettings(ConfigReader reader, String id) {
        super(reader, id);
    }

    protected DysonSphereMachineSettings(ConfigReader reader, String id, Crafting crafting) {
        super(reader, id, crafting);
    }

    protected final int secondsAsTicks(String key, double fallback, String comment) {
        double seconds = decimal(key, fallback, 1d / 20, Integer.MAX_VALUE / 20d, comment + " (s)");
        return (int) (seconds * 20);
    }

    @Override
    protected boolean isCraftingEnabled(MachineConfig machines) {
        return super.isCraftingEnabled(machines) && machines.dysonSphere.enabled;
    }
}
