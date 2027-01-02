package com.Nxer.TwistSpaceTechnology.recipe.commonRecipe;

import static com.Nxer.TwistSpaceTechnology.config.TstConfig.isCraftingEnabled;
import static gregtech.api.util.GTModHandler.addCraftingRecipe;
import static vazkii.botania.common.item.ModItems.rune;
import static vazkii.botania.common.item.ModItems.spark;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IndustrialMagnetarSeparator;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_LargeSteamAlloySmelter;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_LargeSteamForgeHammer;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaCraftingCenter;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_ProcessingArray;

import appeng.api.AEApi;
import ggfab.GGItemList;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OreDictNames;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTOreDictUnificator;
import gtPlusPlus.core.material.MaterialsAlloy;
import wanion.avaritiaddons.block.extremeautocrafter.BlockExtremeAutoCrafter;

public class ShapedCraftRecipePool {

    public static void loadRecipes() {
        // Large Steam Forge Hammer
        if (isCraftingEnabled(TST_LargeSteamForgeHammer.class)) {
            addCraftingRecipe(
                GTCMItemList.LargeSteamForgeHammer.get(1),
                new Object[] { "ABA", "CDC", "ABA", 'A', ItemList.Casing_BronzePlatedBricks, 'B',
                    new ItemStack(Blocks.anvil, 1, 0), 'C', OreDictNames.craftingPiston, 'D',
                    MaterialsAlloy.TUMBAGA.getFrameBox(1) });
        }

        // Large Steam MaterialsAlloy Smelter
        if (isCraftingEnabled(TST_LargeSteamAlloySmelter.class)) {
            addCraftingRecipe(
                GTCMItemList.LargeSteamAlloySmelter.get(1),
                new Object[] { "ABA", "BCB", "ABA", 'A',
                    GTOreDictUnificator.get(OrePrefixes.plateDouble, Materials.Steel, 1), 'B',
                    ItemList.Machine_HP_AlloySmelter.get(1), 'C', MaterialsAlloy.TUMBAGA.getFrameBox(1) });
        }

        // Mana Hatch
        addCraftingRecipe(
            GTCMItemList.ManaHatch.get(1),
            new Object[] { "ABA", "ACA", "ADA", 'A',
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.ElvenElementium, 1), 'B', new ItemStack(spark),
                'C', ItemList.Hatch_Input_HV.get(1), 'D', new ItemStack(rune, 1, 0) });

        if (isCraftingEnabled(TST_IndustrialMagnetarSeparator.class)) {
            // Industrial Magnetar Separator
            addCraftingRecipe(
                GTCMItemList.IndustrialMagnetarSeparator.get(1),
                new Object[] { "ABA", "CDC", "ABA", 'A', MaterialsAlloy.TALONITE.getPlate(1), 'B',
                    OrePrefixes.circuit.get(Materials.IV), 'C', ItemList.IV_Coil.get(1), 'D',
                    ItemList.Machine_IV_ElectromagneticSeparator.get(1) });
        }

        // Anti Magnetic Casing
        addCraftingRecipe(
            GTCMItemList.AntiMagneticCasing.get(1),
            new Object[] { "ABA", "CDC", "ABA", 'A', MaterialsAlloy.TALONITE.getPlate(1), 'B',
                MaterialsAlloy.MARAGING300.getLongRod(1), 'C', MaterialsAlloy.MARAGING250.getRod(1), 'D',
                MaterialsAlloy.MARAGING300.getFrameBox(1) });

        // 永远怀念 R.I.P
        // transform existing PA to PA Research
        // addCraftingRecipe(
        // GTCMItemList.ResearchOnAncientPA.get(1),
        // new Object[] { "X", 'X', ItemList.Processing_Array.get(1) });

        // original PA recipe, changed output to PA Research
        // but the machine hull is changed from EV to IV, to prevent recipe dupe, just in case,
        // since it's just used for MegaArray, so it should not matter at all.

        if (isCraftingEnabled(TST_ProcessingArray.class)) {
            addCraftingRecipe(
                GTCMItemList.ProcessingArray.get(1),
                new Object[] { "CTC", "FMF", "CBC", 'M', ItemList.Hull_IV, 'B',
                    OrePrefixes.pipeLarge.get(Materials.StainlessSteel), 'C', OrePrefixes.circuit.get(Materials.IV),
                    'F', ItemList.Robot_Arm_EV, 'T', ItemList.Energy_LapotronicOrb });

            addCraftingRecipe(
                GTCMItemList.ResearchOnAncientPA.get(1),
                new Object[] { "X", 'X', GTCMItemList.ProcessingArray.get(1) });
        } else {
            addCraftingRecipe(
                GTCMItemList.ResearchOnAncientPA.get(1),
                new Object[] { "CTC", "FMF", "CBC", 'M', ItemList.Hull_IV, 'B',
                    OrePrefixes.pipeLarge.get(Materials.StainlessSteel), 'C', OrePrefixes.circuit.get(Materials.IV),
                    'F', ItemList.Robot_Arm_EV, 'T', ItemList.Energy_LapotronicOrb });
        }

        if (isCraftingEnabled(TST_MegaCraftingCenter.class)) {
            addCraftingRecipe(
                GTCMItemList.ExtremeCraftCenter.get(1),
                new Object[] { "ABA", "BCB", "ABA", 'A', new ItemStack(BlockExtremeAutoCrafter.instance), 'B',
                    AEApi.instance()
                        .definitions()
                        .blocks()
                        .molecularAssembler()
                        .maybeStack(1)
                        .orNull(),
                    'C', ItemList.MolecularTransformer.get(1) });
        }

        addCraftingRecipe(GTCMItemList.ResearchOnAAL.get(1), new Object[] { "X", 'X', GGItemList.AdvAssLine.get(1) });

        // Garden of Grind field generator
        addCraftingRecipe(
            ItemList.Field_Generator_LV.get(1L),
            GTModHandler.RecipeBits.NOT_REMOVABLE | GTModHandler.RecipeBits.REVERSIBLE,
            new Object[] { "WCW", "CGC", "WCW", 'G', OrePrefixes.plate.get(Materials.EnderPearl), 'C',
                OrePrefixes.circuit.get(Materials.HV), 'W', OrePrefixes.plate.get(Materials.BlueSteel) });
    }
}
