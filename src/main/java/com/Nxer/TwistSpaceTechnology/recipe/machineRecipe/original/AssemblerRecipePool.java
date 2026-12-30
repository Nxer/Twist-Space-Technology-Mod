package com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original;

import static com.Nxer.TwistSpaceTechnology.common.api.ModItemHandler.ModItem.getModItem;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_LV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UHV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_ZPM;
import static gregtech.api.enums.Mods.AE2WCT;
import static gregtech.api.enums.Mods.AppliedEnergistics2;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

import com.dreammaster.item.NHItemList;

import fox.spiteful.avaritia.items.LudicrousItems;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTUtility;

public final class AssemblerRecipePool {

    public static void loadRecipes() {
        // spotless:off
        // Garden of Grind field generator recipes
        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.EnderPearl, 1),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.HV, 4),
                GTUtility.getIntegratedCircuit(1))
            .itemOutputs(ItemList.Field_Generator_LV.get(1))
            .fluidInputs(Materials.BlueSteel.getMolten(288))
            .duration(30 * SECONDS)
            .eut(TierEU.RECIPE_LV)
            .addTo(RecipeMaps.assemblerRecipes);

        // Containment Field casing
        GTValues.RA.stdBuilder()
            .itemInputs(
                GTUtility.getIntegratedCircuit(11),
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.DamascusSteel, 1),
                ItemList.Field_Generator_LuV.get(2),
                new Object[]{OrePrefixes.circuit.get(Materials.LuV), 4},
                GTOreDictUnificator.get(OrePrefixes.cableGt01, Materials.Naquadah, 4),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Netherite, 2))
            .fluidInputs(Materials.Steel.getMolten(144 * 16))
            .itemOutputs(getModItem("gregtech", "gt.blockcasings2", 1, 8))

            .eut(RECIPE_ZPM)
            .duration(20 * 8)
            .addTo(RecipeMaps.assemblerRecipes);

        final ItemStack wirelessCard = getModItem(AppliedEnergistics2.ID, "item.ItemMultiMaterial", 1, 42);
        final ItemStack quantumCard = getModItem(AE2WCT.ID, "infinityBoosterCard", 1);

        // Wireless Booster Card
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                GTUtility.getIntegratedCircuit(10),
                Materials.Fluix.getDust(1),
                Materials.CertusQuartz.getGems(1),
                Materials.EnderPearl.getPlates(1),
                GTOreDictUnificator.get(OrePrefixes.itemCasing, Materials.Titanium, 2)
            )
            .fluidInputs(Materials.Aluminium.getMolten(144))
            .itemOutputs(GTUtility.copyAmountUnsafe(1, wirelessCard))
            .eut(RECIPE_LV)
            .duration(100)
            .addTo(RecipeMaps.assemblerRecipes);

        // Infinity Booster Card
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                GTUtility.getIntegratedCircuit(10),
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.CosmicNeutronium, 4),
                GTUtility.copyAmountUnsafe(32, wirelessCard),
                new ItemStack(LudicrousItems.resource, 4, 5)
            )
            .fluidInputs(Materials.Infinity.getMolten(144 * 8))
            .itemOutputs(GTUtility.copyAmountUnsafe(1, quantumCard))
            .eut(RECIPE_UHV)
            .duration(20)
            .addTo(RecipeMaps.assemblerRecipes);

        if (Mods.ThaumicHorizons.isModLoaded()) {
            FluidStack lifeEssence = FluidRegistry.getFluidStack("lifeessence", 10000);
            if (lifeEssence != null) {
                GTValues.RA.stdBuilder()
                    .itemInputs(getModItem(Mods.ThaumicHorizons.ID, "syringeEmpty", 1, OreDictionary.WILDCARD_VALUE))
                    .fluidInputs(lifeEssence)
                    .itemOutputs(getModItem(Mods.ThaumicHorizons.ID, "syringeBlood", 1, 0))
                    .duration(20)
                    .eut(TierEU.RECIPE_LV)
                    .addTo(RecipeMaps.assemblerRecipes);
            }
        }

        // Match the GTNH carpenter ingredients, including the consumed display in the box slot.
        if (Mods.Genetics.isModLoaded()) {
            GTValues.RA.stdBuilder()
                .itemInputs(
                    NHItemList.Display.get(1),
                    GTOreDictUnificator.get(OrePrefixes.screw, Materials.EnderEye, 4),
                    GTOreDictUnificator.get(OrePrefixes.plate, Materials.Diamond, 4),
                    new Object[]{OrePrefixes.circuit.get(Materials.EV), 1})
                .fluidInputs(Materials.Redstone.getMolten(2880))
                .itemOutputs(getModItem(Mods.Genetics.ID, "database", 1, 0))
                .duration(60)
                .eut(TierEU.RECIPE_LV)
                .addTo(RecipeMaps.assemblerRecipes);

            if (Mods.ExtraTrees.isModLoaded() && Mods.Botany.isModLoaded() && Mods.ExtraBees.isModLoaded()) {
                GTValues.RA.stdBuilder()
                    .itemInputs(
                        NHItemList.Display.get(1),
                        getModItem(Mods.Genetics.ID, "misc", 4, 9),
                        getModItem(Mods.Genetics.ID, "misc", 1, 10),
                        getModItem(Mods.ExtraTrees.ID, "database", 1, 0),
                        getModItem(Mods.Botany.ID, "database", 1, 0),
                        getModItem(Mods.ExtraBees.ID, "dictionary", 1, 0),
                        getModItem(Mods.ExtraTrees.ID, "databaseMoth", 1, 0))
                    .fluidInputs(Materials.Redstone.getMolten(4320))
                    .itemOutputs(getModItem(Mods.Genetics.ID, "registry", 1, 0))
                    .duration(60)
                    .eut(TierEU.RECIPE_LV)
                    .addTo(RecipeMaps.assemblerRecipes);
            }
        }
        // spotless:on
    }
}
