package com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item;

import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.Antimatter;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.BallLightningUpgradeChip;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.CriticalPhoton;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.GravitationalLens;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.SpaceWarper;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.WhiteDwarfMold_Ingot;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.WirelessDataInputHatch;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.WirelessDataOutputHatch;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.WirelessUpdateItem;
import static com.Nxer.TwistSpaceTechnology.common.api.ModItemHandler.ModItem.getModItem;
import static com.Nxer.TwistSpaceTechnology.common.machine.MiscHelper.scanningLV;
import static com.Nxer.TwistSpaceTechnology.common.recipeMap.GTCMRecipe.MiracleTopRecipeMap;
import static com.dreammaster.item.NHItemList.HighEnergyFlowCircuit;
import static com.dreammaster.item.NHItemList.PicoWafer;
import static gregtech.api.enums.Mods.AE2WCT;
import static gregtech.api.enums.TierEU.RECIPE_LV;
import static gregtech.api.enums.TierEU.RECIPE_UEV;
import static gregtech.api.enums.TierEU.RECIPE_UIV;
import static gregtech.api.enums.TierEU.RECIPE_UMV;
import static gregtech.api.enums.TierEU.RECIPE_UV;
import static gregtech.api.enums.TierEU.RECIPE_UXV;
import static gregtech.api.enums.TierEU.RECIPE_ZPM;
import static gregtech.api.util.GTRecipeBuilder.HOURS;
import static gregtech.api.util.GTRecipeConstants.AssemblyLine;
import static gregtech.api.util.GTRecipeConstants.NANITE_TIERS;
import static gregtech.api.util.GTRecipeConstants.RESEARCH_ITEM;
import static gregtech.api.util.GTRecipeConstants.SCANNING;
import static gtPlusPlus.core.material.MaterialMisc.MUTATED_LIVING_SOLDER;
import static gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.Laser_Lens_Special;
import static tectech.thing.CustomItemList.Machine_Multi_Switch;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.common.material.BECCondensates;
import com.Nxer.TwistSpaceTechnology.util.recipes.TST_RecipeBuilder;
import com.dreammaster.item.NHItemList;

import bartworks.system.material.WerkstoffLoader;
import goodgenerator.api.recipe.GoodGeneratorRecipeMaps;
import goodgenerator.items.GGMaterial;
import goodgenerator.util.ItemRefer;
import gregtech.api.enums.CondensateType;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.NaniteTier;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.interfaces.IRecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTUtility;
import gtPlusPlus.core.material.MaterialsAlloy;
import gtPlusPlus.core.material.MaterialsElements;
import gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList;
import gtPlusPlus.xmod.thermalfoundation.fluid.TFFluids;
import tectech.recipe.TTRecipeAdder;
import tectech.recipe.TecTechRecipeMaps;

public class SingleItemRecipes {

    public static void loadRecipes() {
        // MiracleTopCompletionUpgradeChip
        // spotless:off
        GTValues.RA.stdBuilder()
                   .itemInputs(
                       GTCMItemList.InformationHorizonInterventionShell.get(64),
                       GTCMItemList.PerfectOverclockController.get(64),
                       GTCMItemList.DynamicParallelControllerT7.get(64),
                       GTCMItemList.InformationHorizonInterventionShell.get(64),

                       ItemList.Circuit_Chip_APIC.get(64),
                       NHItemList.CircuitUXV.get(64),
                       NHItemList.CircuitUXV.get(64),
                       ItemList.Circuit_Chip_APIC.get(64),

                       ItemList.Circuit_Chip_APIC.get(64),
                       GravitationalLens.get(64),
                       GravitationalLens.get(64),
                       ItemList.Circuit_Chip_APIC.get(64),

                       ItemList.MetaMaterial_EnergyConduit3.get(64),
                       ItemList.MetaMaterial_SensorArray4.get(64),
                       ItemList.MetaMaterial_SensorArray4.get(64),
                       ItemList.MetaMaterial_EnergyConduit3.get(64))
                   .metadata(
                       NANITE_TIERS,
                       new NaniteTier[] {
                           NaniteTier.Universium, NaniteTier.Eternity, NaniteTier.Eternity, NaniteTier.Universium,

                           NaniteTier.Eternity, NaniteTier.SixPhasedCopper, NaniteTier.SixPhasedCopper, NaniteTier.Eternity,

                           NaniteTier.Eternity, NaniteTier.SixPhasedCopper, NaniteTier.SixPhasedCopper, NaniteTier.Eternity,

                           NaniteTier.Universium, NaniteTier.Eternity, NaniteTier.Eternity, NaniteTier.Universium })
                   .fluidInputs(
                       CondensateType.BoundlessCosmicSolder.getEntangled(4_096_000),
                       CondensateType.CosmicNeutronium.getEntangled(144 * 262_144),
                       CondensateType.Eternity.getEntangled(144 * 32_768),
                       BECCondensates.ConcentratedUUMatter.getEntangled(1000 * 32_768))
                   .itemOutputs(GTCMItemList.MiracleTopCompletionUpgradeChip.get(1))
                   .eut(RECIPE_UXV)
                   .duration(24 * HOURS)
                   .addTo(TecTechRecipeMaps.condensateAssemblingRecipes);
        // spotless:on

        final IRecipeMap assembler = RecipeMaps.assemblerRecipes;

        // spotless:off
        // Borophene Foil
        TST_RecipeBuilder.builder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Silver, 1),
                NHItemList.ChromaticLens.get(0))
            .fluidInputs(Materials.Boron.getPlasma(144 * 32))
            .itemOutputs(GTCMItemList.BoropheneFoil.get(1))
            .outputChances(2500)
            .eut(RECIPE_UV)
            .duration(20 * 30)
            .addTo(RecipeMaps.laserEngraverRecipes);

        TST_RecipeBuilder.builder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.nanite, Materials.Silver, 1),
                GTOreDictUnificator.get(OrePrefixes.lens, Materials.Dilithium, 0, false))
            .fluidInputs(Materials.Boron.getPlasma(144 * 2))
            .itemOutputs(GTCMItemList.BoropheneFoil.get(2))
            .eut(RECIPE_UEV)
            .duration(20 * 5)
            .addTo(RecipeMaps.laserEngraverRecipes);

        // Borophene Based Nanowire Composite Thermal Conductive Medium
        TST_RecipeBuilder.builder()
            .itemInputs(
                ItemList.TaHfCNanofibers.get(5),
                ItemList.NtNanofibers.get(5),
                GTCMItemList.BoropheneFoil.get(8),
                ItemRefer.Special_Ceramics_Plate.get(16))
            .fluidInputs(
                MaterialsAlloy.INDALLOY_140.getFluidStack(144 * 5),
                new FluidStack(TFFluids.fluidCryotheum,1000 * 2),
                WerkstoffLoader.LiquidHelium.getFluidOrGas(1000 * 6),
                GGMaterial.hikarium.getMolten(144 * 10))
            .itemOutputs(GTCMItemList.BoropheneBasedNanowireCompositeThermalConductiveMedium.get(3))
            .eut(RECIPE_ZPM)
            .duration(20 * 10)
            .specialValue(3)
            .addTo(GoodGeneratorRecipeMaps.preciseAssemblerRecipes);

        //Essentia Pattern Terminal Ex
//
//        TST_RecipeBuilder.builder()
//            .itemInputs(
//                new ItemStack(FLUID_TERMINAL_EX, 1)
//            )
//            .itemOutputs(new ItemStack(EssentiaPatternTerminalEx, 1))
//            .eut(RECIPE_HV)
//            .duration(20 * 10)
//            .addTo(RecipeMaps.assemblerRecipes);

        // White Dwarf Mold (Ingot)
        GTValues.RA.stdBuilder()
            .itemInputs(
                Materials.Neutronium.getIngots(1)
            )
            .fluidInputs(
                Materials.WhiteDwarfMatter.getMolten(576)
            )
            .itemOutputs(WhiteDwarfMold_Ingot.get(1))
            .eut(RECIPE_UMV)
            .duration(20 * 10)
            .addTo(RecipeMaps.fluidSolidifierRecipes);

        // Ball Lightning Upgrade Chip
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.itemCasing, Materials.TranscendentMetal, 64),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.UMV, 64),
                HighEnergyFlowCircuit.get(64),
                GTOreDictUnificator.get(OrePrefixes.itemCasing, Materials.TranscendentMetal, 64),

                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.InfinityCatalyst, 64),
                CriticalPhoton.get(64),
                Laser_Lens_Special.get(64),
                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.InfinityCatalyst, 64),

                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.InfinityCatalyst, 64),
                Antimatter.get(64),
                SpaceWarper.get(64),
                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.InfinityCatalyst, 64),

                GTOreDictUnificator.get(OrePrefixes.itemCasing, Materials.TranscendentMetal, 64),
                ItemList.ZPM.get(1),
                ItemList.ZPM5.get(1),
                GTOreDictUnificator.get(OrePrefixes.itemCasing, Materials.TranscendentMetal, 64)
            )
            .fluidInputs(
                Materials.Hydrogen.getPlasma(1_800_000),
                new FluidStack(MaterialsElements.getInstance().XENON.getPlasma(), 1_800_000),
                Materials.Nitrogen.getPlasma(1_800_000),
                new FluidStack(MaterialsElements.getInstance().KRYPTON.getPlasma(), 1_800_000),
                new FluidStack(MaterialsElements.STANDALONE.RUNITE.getPlasma(), 1_800_000),
                Materials.Bismuth.getPlasma(1_800_000),
                Materials.Boron.getPlasma(1_800_000),
                FluidRegistry.getFluidStack("cryotheum", 1_800_000)
            )
            .itemOutputs(BallLightningUpgradeChip.get(1))
            .eut(RECIPE_UIV)
            .duration(630_720_000)
            .addTo(MiracleTopRecipeMap);

        GTValues.RA
            .stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.itemCasing, Materials.TranscendentMetal, 64),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.UMV, 64),
                HighEnergyFlowCircuit.get(64),
                GTOreDictUnificator.get(OrePrefixes.itemCasing, Materials.TranscendentMetal, 64),

                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.InfinityCatalyst, 64),
                CriticalPhoton.get(64),
                Laser_Lens_Special.get(64),
                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.InfinityCatalyst, 64),

                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.InfinityCatalyst, 64),
                Antimatter.get(64),
                SpaceWarper.get(64),
                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.InfinityCatalyst, 64),

                GTOreDictUnificator.get(OrePrefixes.itemCasing, Materials.TranscendentMetal, 64),
                GregtechItemList.ChargePack_UHV.get(1),
                ItemList.ZPM5.get(1),
                GTOreDictUnificator.get(OrePrefixes.itemCasing, Materials.TranscendentMetal, 64)
            )
            .fluidInputs(
                Materials.Hydrogen.getPlasma(1_800_000),
                new FluidStack(MaterialsElements.getInstance().XENON.getPlasma(), 1_800_000),
                Materials.Nitrogen.getPlasma(1_800_000),
                new FluidStack(MaterialsElements.getInstance().KRYPTON.getPlasma(), 1_800_000),
                new FluidStack(MaterialsElements.STANDALONE.RUNITE.getPlasma(), 1_800_000),
                Materials.Bismuth.getPlasma(1_800_000),
                Materials.Boron.getPlasma(1_800_000),
                FluidRegistry.getFluidStack("cryotheum", 1_800_000)
            )
            .itemOutputs(BallLightningUpgradeChip.get(1))
            .eut(RECIPE_UIV)
            .duration(630_720_000)
            .addTo(MiracleTopRecipeMap);

        // Swelegfyr Upgrade Chip
        TTRecipeAdder.addResearchableAssemblylineRecipe(
            GTCMItemList.SwelegfyrBlastFurnace.get(1),
            64_000,
            32,
            600_000,
            4,
            new Object[]{
                ItemList.Circuit_Board_Multifiberglass_Elite.get(1),
                ItemList.ZPM3.get(1),
                Materials.Silver.getNanite(2),
                ItemRefer.Fluid_Storage_Core_T5.get(2),

                ItemList.UHV_Coil.get(64),
                PicoWafer.get(64),
                ItemList.Circuit_Chip_QPIC.get(64),
                ItemList.Circuit_Chip_QPIC.get(64),

                new Object[] { OrePrefixes.circuit.get(Materials.UEV), 16},
                new Object[] { OrePrefixes.circuit.get(Materials.UHV), 32},
                MaterialsElements.STANDALONE.CELESTIAL_TUNGSTEN.getBolt(48),
                MaterialsElements.STANDALONE.CHRONOMATIC_GLASS.getFoil(64),
            },
            new FluidStack[]{
                MUTATED_LIVING_SOLDER.getFluidStack(144 * 16),
                MaterialsAlloy.ABYSSAL.getFluidStack(144 * 64),
                new FluidStack(TFFluids.fluidPyrotheum, 1000 * 4096)
            },
            GTCMItemList.SwelegfyrUpgradeChip.get(1),
            20 * 320,
            (int) RECIPE_UEV
        );

        // Primitive Space-Time Distortion Device
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                GTUtility.getIntegratedCircuit(17),
                new ItemStack(Items.golden_apple, 1, 1),
                ItemList.Emitter_LV.get(64),
                ItemList.Field_Generator_LV.get(64),
                new Object[]{OrePrefixes.circuit.get(Materials.LV), 64}
            )
            .itemOutputs(GTCMItemList.PrimitiveMansSpaceTimeDistortionDevice.get(1))
            .eut(RECIPE_LV)
            .duration(20 * 114)
            .addTo(assembler);

        final ItemStack quantumCard = getModItem(AE2WCT.ID, "infinityBoosterCard", 1);

        // Wireless computation update card
        GTValues.RA
            .stdBuilder()
            .metadata(RESEARCH_ITEM, WirelessDataInputHatch.get(1))
            .metadata(SCANNING, scanningLV(720000))
            .itemInputs(
                quantumCard,
                quantumCard,
                quantumCard,
                quantumCard,

                WirelessDataOutputHatch.get(8),
                WirelessDataInputHatch.get(8),
                ItemList.Field_Generator_UMV.get(64),
                ItemList.Wireless_Hatch_Energy_UMV.get(8),

                Machine_Multi_Switch.get(64),
                Machine_Multi_Switch.get(64),
                Machine_Multi_Switch.get(64),
                Machine_Multi_Switch.get(64)
            )
            .fluidInputs(Materials.SpaceTime.getMolten(144 * 200), Materials.UUMatter.getFluid(20480000), Materials.SuperconductorUIVBase.getMolten(144*9216))
            .itemOutputs(WirelessUpdateItem.get(1))
            .eut(RECIPE_UMV)
            .duration(800)
            .addTo(AssemblyLine);
        // spotless:on
    }
}
