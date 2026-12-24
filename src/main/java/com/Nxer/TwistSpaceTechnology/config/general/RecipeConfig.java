package com.Nxer.TwistSpaceTechnology.config.general;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;

public final class RecipeConfig extends ConfigSection {

    public final boolean dragonBlood = bool(
        "Registry_DragonBlood_ExtraRecipe",
        true,
        "Register extra dragon blood recipes.");

    public final boolean plasmaForge = bool(
        "Registry_DTPF_ExtraRecipe",
        false,
        "Register extra plasma forge recipes for Infinity, Hypogen and SpaceTime.");

    public RecipeConfig(ConfigReader reader) {
        super(reader, "recipe", "Optional recipes - match client and server");
    }
}
