package com.Nxer.TwistSpaceTechnology.config.machine;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;

public abstract class DysonSphereMachineSettings extends MachineSettings {

    protected DysonSphereMachineSettings(ConfigReader reader, String id) {
        super(reader, id);
    }

    protected DysonSphereMachineSettings(ConfigReader reader, String id, Crafting crafting) {
        super(reader, id, crafting);
    }

    @Override
    protected boolean isCraftingEnabled(MachineConfig machines) {
        return super.isCraftingEnabled(machines) && machines.dysonSphere.enabled;
    }
}
