package com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.Materials;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTUtility;
import gregtech.common.tileentities.machines.basic.MTEMassfabricator;

public final class MassFabricatorRecipePool {

    public static void loadRecipes() {
        // Big Bro Array uses the mass fabricator display map for processing.
        GTValues.RA.stdBuilder()
            .itemInputs(GTUtility.getIntegratedCircuit(24))
            .fluidOutputs(Materials.UUMatter.getFluid(1))
            .eut(MTEMassfabricator.BASE_EUT)
            .duration(MTEMassfabricator.sDurationMultiplier)
            .addTo(RecipeMaps.massFabFakeRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(GTUtility.getIntegratedCircuit(23))
            .fluidInputs(Materials.UUAmplifier.getFluid(MTEMassfabricator.sUUAperUUM))
            .fluidOutputs(Materials.UUMatter.getFluid(1))
            .eut(MTEMassfabricator.BASE_EUT)
            .duration(MTEMassfabricator.sDurationMultiplier / MTEMassfabricator.sUUASpeedBonus)
            .addTo(RecipeMaps.massFabFakeRecipes);
    }
}
