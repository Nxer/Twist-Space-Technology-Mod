package com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original;

import static com.Nxer.TwistSpaceTechnology.common.api.ModItemHandler.ModItem.getModItem;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UHV;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.interfaces.IRecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;

public class CompressorRecipePool {

    public static void loadRecipes() {
        final IRecipeMap Compressor = RecipeMaps.compressorRecipes;

        GTValues.RA.stdBuilder()
            .itemInputs(GTCMItemList.PurpleMagnoliaPetal.get(8))
            .itemOutputs(ItemList.IC2_Plantball.get(1))
            .eut(2)
            .duration(15 * 20)
            .addTo(Compressor);

        // Infinity Catalyst
        GTValues.RA.stdBuilder()
            .itemInputs(GTOreDictUnificator.get(OrePrefixes.dust, Materials.InfinityCatalyst, 64))
            .itemOutputs(getModItem("Avaritia", "Resource", 1, 5))
            .eut(RECIPE_UHV)
            .duration(10)
            .addTo(Compressor);
    }
}
