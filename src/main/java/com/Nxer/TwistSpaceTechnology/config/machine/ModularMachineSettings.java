package com.Nxer.TwistSpaceTechnology.config.machine;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;

public abstract class ModularMachineSettings extends MachineSettings {

    protected ModularMachineSettings(ConfigReader reader, String id) {
        super(reader, id);
    }

    protected ModularMachineSettings(ConfigReader reader, String id, Crafting crafting) {
        super(reader, id, crafting);
    }

    @Override
    protected boolean isCraftingEnabled(MachineConfig machines) {
        return super.isCraftingEnabled(machines) && machines.controllers.enabled;
    }
}
