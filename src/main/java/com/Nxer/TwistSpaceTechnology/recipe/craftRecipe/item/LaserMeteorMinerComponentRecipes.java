package com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item;

import static com.Nxer.TwistSpaceTechnology.common.api.ModItemHandler.ModItem.getModItem;
import static com.Nxer.TwistSpaceTechnology.common.machine.MiscHelper.scanningLV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_LuV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UV;
import static com.dreammaster.item.NHItemList.HighEnergyFlowCircuit;
import static gregtech.api.util.GTRecipeBuilder.HOURS;
import static gregtech.api.util.GTRecipeConstants.RESEARCH_ITEM;
import static gregtech.api.util.GTRecipeConstants.SCANNING;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;

import goodgenerator.util.ItemRefer;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.interfaces.IRecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTRecipeConstants;
import gregtech.api.util.GTUtility;
import gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList;
import gtnhintergalactic.item.ItemMiningDrones;

public final class LaserMeteorMinerComponentRecipes {

    public static void loadRecipes() {
        Fluid solderIndAlloy = FluidRegistry.getFluid("molten.indalloy140");
        final IRecipeMap assemblyLine = GTRecipeConstants.AssemblyLine;
        final IRecipeMap assembler = RecipeMaps.assemblerRecipes;

        // spotless:off
        // laser beacon
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                GTUtility.getIntegratedCircuit(3),
                ItemList.Casing_Coil_Superconductor.get(4),
                GTOreDictUnificator.get(OrePrefixes.gemExquisite, Materials.Diamond, 64),
                ItemList.Emitter_LuV.get(3),
                ItemRefer.HiC_T2.get(8),
                HighEnergyFlowCircuit.get(1),
                GTOreDictUnificator.get(OrePrefixes.itemCasing, Materials.TungstenSteel, 18)
            )
            .itemOutputs(GTCMItemList.Laser_Beacon.get(1))
            .eut(RECIPE_LuV)
            .duration(20 * 180)
            .addTo(assembler);

        // T1 schematic
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                GTUtility.getIntegratedCircuit(3),
                getModItem(Mods.GTNHIntergalactic.ID, "item.MiningDrone", 1, 2, new ItemStack(Items.iron_pickaxe)),
                getModItem(Mods.BloodMagic.ID, "bloodMagicBaseItems", 1, 28, new ItemStack(Items.diamond)),
                getModItem(Mods.BloodMagic.ID, "bloodMagicBaseItems", 1, 29, new ItemStack(Items.gold_ingot)),
                ItemList.Emitter_LuV.get(1),
                ItemRefer.HiC_T2.get(8),
                GTOreDictUnificator.get(OrePrefixes.itemCasing, Materials.TungstenSteel, 18)
            )
            .itemOutputs(GTCMItemList.MeteorMinerSchematic1.get(1))
            .eut(RECIPE_LuV)
            .duration(20 * 180)
            .addTo(assembler);

        // T2 schematic
        GTValues.RA
            .stdBuilder()
            .metadata(RESEARCH_ITEM, GTCMItemList.MeteorMinerSchematic1.get(1))
            .metadata(SCANNING, scanningLV(2 * HOURS))
            .itemInputs(
                getModItem(Mods.GTNHIntergalactic.ID, "item.MiningDrone", 1, 6, new ItemStack(Items.iron_pickaxe)),
                getModItem(Mods.BloodMagic.ID, "bloodMagicBaseItems", 16, 28, new ItemStack(Items.diamond)),
                getModItem(Mods.BloodMagic.ID, "bloodMagicBaseItems", 16, 29, new ItemStack(Items.gold_ingot)),
                ItemList.Emitter_ZPM.get(1),
                ItemRefer.HiC_T3.get(8),
                HighEnergyFlowCircuit.get(2)
            )
            .fluidInputs(
                new FluidStack(solderIndAlloy, 144 * 16)
            )
            .itemOutputs(GTCMItemList.MeteorMinerSchematic2.get(1))
            .eut(RECIPE_UV)
            .duration(20 * 300)
            .addTo(assemblyLine);

        // T3 schematic
        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, GTCMItemList.MeteorMinerSchematic2.get(1))
            .metadata(SCANNING, scanningLV(2 * HOURS))
            .itemInputs(
                ItemMiningDrones.DroneTiers.UV.get(1),
                getModItem(Mods.BloodMagic.ID, "bloodMagicBaseItems", 16, 28),
                getModItem(Mods.BloodMagic.ID, "bloodMagicBaseItems", 16, 29),
                ItemList.Emitter_UV.get(4),

                ItemList.Sensor_UV.get(4),
                GregtechItemList.Laser_Lens_WoodsGlass.get(4),
                ItemRefer.HiC_T4.get(8),
                HighEnergyFlowCircuit.get(4)
            )
            .fluidInputs(new FluidStack(solderIndAlloy, 144 * 32))
            .itemOutputs(GTCMItemList.MeteorMinerSchematic3.get(1))
            .eut(RECIPE_UV)
            .duration(20 * 300)
            .addTo(assemblyLine);
        // spotless:on
    }
}
