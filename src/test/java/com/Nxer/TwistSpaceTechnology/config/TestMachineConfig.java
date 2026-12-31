package com.Nxer.TwistSpaceTechnology.config;

import java.util.function.Consumer;

import net.minecraftforge.common.config.Configuration;

import com.Nxer.TwistSpaceTechnology.config.machine.MachineConfig;

/** Reads isolated machine settings without installing a global configuration. */
public final class TestMachineConfig {

    public static MachineConfig read(Consumer<Configuration> configure) {
        ConfigFiles files = new ConfigFiles();
        configure.accept(files.get(ConfigFiles.Part.MACHINES));
        return TstConfig.read(files, "1.0").machines;
    }
}
