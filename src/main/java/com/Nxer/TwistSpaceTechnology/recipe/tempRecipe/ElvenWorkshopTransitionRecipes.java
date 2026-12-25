package com.Nxer.TwistSpaceTechnology.recipe.tempRecipe;

import static com.Nxer.TwistSpaceTechnology.config.TstConfig.isCraftingEnabled;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.common.machine.GTCM_ElvenWorkshop;

import cpw.mods.fml.common.registry.GameRegistry;

public class ElvenWorkshopTransitionRecipes {

    public static void loadRecipes() {
        if (!isCraftingEnabled(GTCM_ElvenWorkshop.class)) return;

        // TODO: Remove these transitional recipes together with the legacy controller in the next version.
        GameRegistry.addShapelessRecipe(GTCMItemList.ElvenWorkshopLegacy.get(1), GTCMItemList.ElvenWorkshop.get(1));
        GameRegistry.addShapelessRecipe(GTCMItemList.ElvenWorkshop.get(1), GTCMItemList.ElvenWorkshopLegacy.get(1));
    }
}
