package com.Nxer.TwistSpaceTechnology.recipe.tempRecipe;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_LaserMeteorMiner;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;

import cpw.mods.fml.common.registry.GameRegistry;

public class StarThatNeverWasTransitionRecipes {

    public static void loadRecipes() {
        if (!TstConfig.machine(TST_LaserMeteorMiner.Settings.class).enabled) return;

        // TODO: Remove these transitional recipes together with the legacy controller in the next version.
        GameRegistry
            .addShapelessRecipe(GTCMItemList.StarThatNeverWasLegacy.get(1), GTCMItemList.StarThatNeverWas.get(1));
        GameRegistry
            .addShapelessRecipe(GTCMItemList.StarThatNeverWas.get(1), GTCMItemList.StarThatNeverWasLegacy.get(1));
    }
}
