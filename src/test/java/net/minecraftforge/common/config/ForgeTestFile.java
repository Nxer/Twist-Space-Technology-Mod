package net.minecraftforge.common.config;

import java.io.File;

/** Use the Forge parser in unit tests without a running FML launcher. */
public final class ForgeTestFile extends Configuration {

    public ForgeTestFile(File path) {
        file = path;
        load();
    }
}
