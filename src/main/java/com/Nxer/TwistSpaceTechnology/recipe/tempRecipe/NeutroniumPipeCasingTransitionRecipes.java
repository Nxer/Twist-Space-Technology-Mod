package com.Nxer.TwistSpaceTechnology.recipe.tempRecipe;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;

import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.enums.ItemList;

public class NeutroniumPipeCasingTransitionRecipes {

    public static void loadRecipes() {
        // TODO: Remove this recipe together with the legacy TST casing.
        GameRegistry
            .addShapelessRecipe(ItemList.Casing_Pipe_Neutronium.get(1), GTCMItemList.NeutroniumPipeCasing.get(1));
    }
}
