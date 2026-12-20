package com.Nxer.TwistSpaceTechnology.recipe.tempRecipe;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.config.Config;

import cpw.mods.fml.common.registry.GameRegistry;

public final class BallLightningTransitionRecipes {

    public static void loadRecipes() {
        if (!Config.Enable_BallLightning) return;

        GameRegistry.addShapelessRecipe(GTCMItemList.BallLightning.get(1), GTCMItemList.BallLightningLegacy.get(1));
        GameRegistry.addShapelessRecipe(GTCMItemList.BallLightningLegacy.get(1), GTCMItemList.BallLightning.get(1));
    }
}
