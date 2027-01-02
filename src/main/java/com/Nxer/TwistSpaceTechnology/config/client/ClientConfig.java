package com.Nxer.TwistSpaceTechnology.config.client;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;

public final class ClientConfig extends ConfigSection {

    public final boolean powerChairMusic = bool(
        "Enable Power Chair BGM",
        true,
        "Play music when using the power chair.");

    public ClientConfig(ConfigReader reader) {
        super(reader, "powerchairbgm", "Local audio");
    }
}
