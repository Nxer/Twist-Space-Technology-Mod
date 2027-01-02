package com.Nxer.TwistSpaceTechnology.client.sound;

import net.minecraft.util.ResourceLocation;

import com.Nxer.TwistSpaceTechnology.config.TstConfig;

public class SoundLoader {

    public static ResourceLocation BGM;

    public static void init() {
        if (TstConfig.client().powerChairMusic) {
            BGM = new ResourceLocation("gtnhcommunitymod:PowerChair");
        }
    }
}
