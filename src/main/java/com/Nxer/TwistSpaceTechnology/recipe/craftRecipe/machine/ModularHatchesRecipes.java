package com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.machine;

import static com.Nxer.TwistSpaceTechnology.common.api.ModItemHandler.ModItem.getModItem;
import static com.Nxer.TwistSpaceTechnology.common.machine.MiscHelper.scanningLV;
import static com.Nxer.TwistSpaceTechnology.config.TstConfig.isEnabled;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UEV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UHV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UIV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UMV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UXV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.VP;
import static gregtech.api.recipe.RecipeMaps.assemblerRecipes;
import static gregtech.api.util.GTRecipeBuilder.HOURS;
import static gregtech.api.util.GTRecipeBuilder.MINUTES;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;
import static gregtech.api.util.GTRecipeConstants.AssemblyLine;
import static gregtech.api.util.GTRecipeConstants.NANITE_TIERS;
import static gregtech.api.util.GTRecipeConstants.RESEARCH_ITEM;
import static gregtech.api.util.GTRecipeConstants.SCANNING;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_Computer;
import com.Nxer.TwistSpaceTechnology.common.material.MaterialsTST;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.dreammaster.item.NHItemList;

import goodgenerator.items.GGMaterial;
import goodgenerator.util.ItemRefer;
import gregtech.api.enums.CondensateType;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.NaniteTier;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTUtility;
import gtPlusPlus.core.material.MaterialMisc;
import gtPlusPlus.core.material.MaterialsAlloy;
import gtPlusPlus.core.material.MaterialsElements;
import tectech.recipe.TecTechRecipeMaps;
import tectech.thing.CustomItemList;

public class ModularHatchesRecipes {

    public static void loadRecipes() {
        if (!TstConfig.machines().controllers.enabled) return;

        loadExecutionCores();
        loadControllers();
        loadOverclockControllers();
    }

    private static void loadExecutionCores() {
        if (!Mods.AppliedEnergistics2.isModLoaded()) return;

        ItemStack storage1024k = getModItem(Mods.AppliedEnergistics2.ID, "tile.BlockAdvancedCraftingStorage", 1, 1);
        ItemStack coprocessor256 = getModItem(Mods.AppliedEnergistics2.ID, "tile.BlockAdvancedCraftingUnit", 1, 1);
        if (GTCMItemList.TestItem0.equal(storage1024k) || GTCMItemList.TestItem0.equal(coprocessor256)) return;

        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, storage1024k.copy())
            .metadata(SCANNING, scanningLV(24 * HOURS))
            .itemInputs(
                ItemList.Hull_UV.get(1),
                storage1024k,
                coprocessor256,
                ItemList.Hatch_Energy_UV.get(1),

                new Object[] { OrePrefixes.circuit.get(Materials.UHV), 8 },
                ItemList.Circuit_Chip_CrystalCPU.get(4),
                ItemList.Circuit_Chip_Ram.get(32),
                Materials.Carbon.getNanite(1),

                CustomItemList.rack_Hatch.get(2),
                ItemRefer.HiC_T4.get(2),
                CustomItemList.Machine_Multi_Switch_Adv.get(1),
                GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUV, 4),

                ItemList.Emitter_UV.get(2),
                ItemList.Sensor_UV.get(2),
                ItemList.Robot_Arm_UV.get(2),
                ItemList.Energy_Module.get(1))
            .fluidInputs(
                MaterialsAlloy.INDALLOY_140.getFluidStack(144 * 16),
                MaterialsAlloy.PIKYONIUM.getFluidStack(144 * 24),
                MaterialsAlloy.BOTMIUM.getFluidStack(144 * 8),
                Materials.SuperCoolant.getFluid(4_000))
            .itemOutputs(GTCMItemList.ExecutionCore.get(1))
            .eut(RECIPE_UV)
            .duration(4 * MINUTES)
            .addTo(AssemblyLine);

        // Two complete ME quantum bridges link the two execution cores.
        ItemStack storage16384k = getModItem(Mods.AppliedEnergistics2.ID, "tile.BlockAdvancedCraftingStorage", 4, 3);
        ItemStack linkChambers = getModItem(Mods.AppliedEnergistics2.ID, "tile.BlockQuantumLinkChamber", 2, 0);
        ItemStack quantumRings = getModItem(Mods.AppliedEnergistics2.ID, "tile.BlockQuantumRing", 16, 0);
        if (GTCMItemList.TestItem0.equal(storage16384k) || GTCMItemList.TestItem0.equal(linkChambers)
            || GTCMItemList.TestItem0.equal(quantumRings)) return;

        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, GTCMItemList.ExecutionCore.get(1))
            .metadata(SCANNING, scanningLV(48 * HOURS))
            .itemInputs(
                GTCMItemList.ExecutionCore.get(2),
                storage16384k,
                GTCMItemList.DynamicParallelControllerT4.get(1),
                CustomItemList.eM_energyMulti64_UEV.get(1),

                new Object[] { OrePrefixes.circuit.get(Materials.UIV), 12 },
                ItemList.Optically_Perfected_CPU.get(4),
                ItemList.EnergisedTesseract.get(2),
                Materials.TranscendentMetal.getNanite(2),

                CustomItemList.Machine_Multi_Computer.get(2),
                ItemRefer.HiC_T5.get(8),
                CustomItemList.Machine_Multi_Switch.get(1),
                GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SpaceTime, 16),

                linkChambers,
                quantumRings,
                ItemList.Field_Generator_UEV.get(2),
                ItemList.ZPM3.get(1))
            .fluidInputs(
                MaterialMisc.MUTATED_LIVING_SOLDER.getFluidStack(144 * 64),
                Materials.RadoxPolymer.getMolten(144 * 16),
                Materials.SixPhasedCopper.getMolten(144 * 4),
                Materials.SuperCoolant.getFluid(32_000))
            .itemOutputs(GTCMItemList.AdvancedExecutionCore.get(1))
            .eut(RECIPE_UEV)
            .duration(20 * MINUTES)
            .addTo(AssemblyLine);

        if (!isEnabled(TST_Computer.class)) return;
        ItemStack singularityStorage = getModItem(
            Mods.AppliedEnergistics2.ID,
            "tile.BlockSingularityCraftingStorage",
            4,
            0);
        if (GTCMItemList.TestItem0.equal(singularityStorage)) return;

        // Use the circuit item so NEI displays all four family 5 condensates.
        // spotless:off
        GTValues.RA.stdBuilder()
            .itemInputs(
                GTCMItemList.AdvancedExecutionCore.get(8),
                singularityStorage,
                GTCMItemList.DynamicParallelControllerT6.get(4),
                CustomItemList.eM_energyWirelessMulti64_UMV.get(4),

                NHItemList.CircuitUXV.get(32),
                GTCMItemList.OpticalSOC.get(64),
                Materials.WhiteDwarfMatter.getNanite(4),
                Materials.BlackDwarfMatter.getNanite(8),

                GTCMItemList.AstralComputingArray.get(1),
                CustomItemList.dataIn_Wireless_Hatch.get(2),
                ItemList.Transdimensional_Alignment_Matrix.get(1),
                GTCMItemList.UltimateEnergyFlowCircuit.get(16),

                ItemList.MetaMaterial_ResonanceChamber3.get(8),
                ItemList.Timepiece.get(4),
                GTCMItemList.PerfectOverclockController.get(2),
                ItemList.ZPM5.get(4))
            .metadata(
                NANITE_TIERS,
                new NaniteTier[] {
                    NaniteTier.Transcendent, NaniteTier.WhiteDwarf, NaniteTier.SixPhasedCopper, NaniteTier.BlackDwarf,

                    NaniteTier.SixPhasedCopper, NaniteTier.WhiteDwarf, NaniteTier.WhiteDwarf, NaniteTier.BlackDwarf,

                    NaniteTier.SixPhasedCopper, NaniteTier.WhiteDwarf, NaniteTier.BlackDwarf, NaniteTier.SixPhasedCopper,

                    NaniteTier.WhiteDwarf, NaniteTier.BlackDwarf, NaniteTier.BlackDwarf, NaniteTier.Transcendent })
            .fluidInputs(
                CondensateType.BoundlessCosmicSolder.getEntangled(128_000),
                CondensateType.Space.getEntangled(144 * 256),
                CondensateType.Eternity.getEntangled(144 * 32),
                CondensateType.DimensionallyShiftedSuperfluid.getEntangled(64_000))
            .itemOutputs(GTCMItemList.PerfectExecutionCore.get(1))
            .eut(RECIPE_UMV)
            .duration(60 * MINUTES)
            .addTo(TecTechRecipeMaps.condensateAssemblingRecipes);
        // spotless:on
    }

    // spotless:off
    private static void loadControllers() {
        ItemStack superSpeedCard = getModItem(Mods.AppliedEnergistics2.ID, "item.ItemMultiMaterial", 1, 56);
        ItemStack superluminalCard = getModItem(Mods.AppliedEnergistics2.ID, "item.ItemMultiMaterial", 1, 67);
        // Advanced crafting unit metadata 0-3 corresponds to 64, 256, 1024 and 4096 co-processors.
        ControllerTier zpm = new ControllerTier(1, ItemList.Hull_ZPM, Materials.ZPM,
            Materials.NickelZincFerrite.getPlates(16), MaterialsAlloy.INDALLOY_140.getFluidStack(2304));
        zpm.addAdjustable(GTCMItemList.StaticParallelControllerT1, GTCMItemList.DynamicParallelControllerT1,
            getModItem(Mods.AppliedEnergistics2.ID, "tile.BlockAdvancedCraftingUnit", 4, 0),
            ItemList.Robot_Arm_ZPM.get(8), ItemList.Sensor_ZPM.get(8));
        zpm.addAdjustable(GTCMItemList.StaticSpeedControllerT1, GTCMItemList.DynamicSpeedControllerT1,
            GTUtility.copyAmount(4, superSpeedCard),
            ItemList.Field_Generator_ZPM.get(4), ItemList.Emitter_ZPM.get(4));
        zpm.add(GTCMItemList.StaticPowerConsumptionControllerT1, ItemList.Circuit_Chip_HPIC.get(16),
            ItemList.WetTransformer_ZPM_LuV.get(4),
            GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorZPM, 16));

        ControllerTier uv = new ControllerTier(2, ItemList.Hull_UV, Materials.UV,
            Materials.EnrichedHolmium.getPlates(16), MaterialsAlloy.INDALLOY_140.getFluidStack(2304));
        uv.addAdjustable(GTCMItemList.StaticParallelControllerT2, GTCMItemList.DynamicParallelControllerT2,
            getModItem(Mods.AppliedEnergistics2.ID, "tile.BlockAdvancedCraftingUnit", 4, 1),
            ItemList.Robot_Arm_UV.get(8), ItemList.Sensor_UV.get(8));
        uv.addAdjustable(GTCMItemList.StaticSpeedControllerT2, GTCMItemList.DynamicSpeedControllerT2,
            GTUtility.copyAmount(8, superSpeedCard),
            ItemList.Field_Generator_UV.get(4), ItemList.Emitter_UV.get(4));
        uv.add(GTCMItemList.StaticPowerConsumptionControllerT2, ItemList.Circuit_Chip_UHPIC.get(16),
            ItemList.WetTransformer_UV_ZPM.get(4),
            GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUV, 16));

        ControllerTier uhv = new ControllerTier(3, ItemList.Hull_MAX, Materials.UHV,
            GGMaterial.preciousMetalAlloy.get(OrePrefixes.plate, 16), MaterialsAlloy.INDALLOY_140.getFluidStack(2304));
        uhv.addAdjustable(GTCMItemList.StaticParallelControllerT3, GTCMItemList.DynamicParallelControllerT3,
            getModItem(Mods.AppliedEnergistics2.ID, "tile.BlockAdvancedCraftingUnit", 4, 2),
            ItemList.Robot_Arm_UHV.get(8), ItemList.Sensor_UHV.get(8));
        uhv.addAdjustable(GTCMItemList.StaticSpeedControllerT3, GTCMItemList.DynamicSpeedControllerT3,
            GTUtility.copyAmount(16, superSpeedCard),
            ItemList.Field_Generator_UHV.get(8), ItemList.Emitter_UHV.get(4));
        uhv.add(GTCMItemList.StaticPowerConsumptionControllerT3, ItemList.Circuit_Chip_NPIC.get(16),
            ItemList.WetTransformer_UHV_UV.get(4),
            GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUHV, 16));

        ControllerTier uev = new ControllerTier(4, ItemList.Hull_UEV, Materials.UEV,
            MaterialsElements.STANDALONE.CHRONOMATIC_GLASS.getPlate(16), MaterialMisc.MUTATED_LIVING_SOLDER.getFluidStack(2304));
        uev.addAdjustable(GTCMItemList.StaticParallelControllerT4, GTCMItemList.DynamicParallelControllerT4,
            getModItem(Mods.AppliedEnergistics2.ID, "tile.BlockAdvancedCraftingUnit", 4, 3),
            ItemList.Robot_Arm_UEV.get(8), ItemList.Sensor_UEV.get(8));
        uev.addAdjustable(GTCMItemList.StaticSpeedControllerT4, GTCMItemList.DynamicSpeedControllerT4,
            GTUtility.copyAmount(4, superluminalCard),
            ItemList.Field_Generator_UEV.get(8), ItemList.Emitter_UEV.get(4));
        uev.add(GTCMItemList.StaticPowerConsumptionControllerT4, ItemList.Circuit_Chip_PPIC.get(16),
            ItemList.WetTransformer_UEV_UHV.get(4),
            GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUEV, 16));

        ControllerTier uiv = new ControllerTier(5, ItemList.Hull_UIV, Materials.UIV,
            Materials.SixPhasedCopper.getPlates(16), MaterialMisc.MUTATED_LIVING_SOLDER.getFluidStack(2304));
        uiv.addAdjustable(GTCMItemList.StaticParallelControllerT5, GTCMItemList.DynamicParallelControllerT5,
            getModItem(Mods.AppliedEnergistics2.ID, "tile.BlockAdvancedCraftingUnit", 8, 3),
            ItemList.Robot_Arm_UIV.get(8), ItemList.Sensor_UIV.get(8));
        uiv.addAdjustable(GTCMItemList.StaticSpeedControllerT5, GTCMItemList.DynamicSpeedControllerT5,
            GTUtility.copyAmount(8, superluminalCard),
            ItemList.Field_Generator_UIV.get(16), ItemList.Emitter_UIV.get(4));
        uiv.add(GTCMItemList.StaticPowerConsumptionControllerT5, ItemList.Circuit_Chip_QPIC.get(16),
            ItemList.WetTransformer_UIV_UEV.get(4),
            GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUIV, 16));

        ControllerTier umv = new ControllerTier(6, ItemList.Hull_UMV, Materials.UMV,
            Materials.Hexanite.getPlates(16), MaterialMisc.MUTATED_LIVING_SOLDER.getFluidStack(2304));
        umv.addAdjustable(GTCMItemList.StaticParallelControllerT6, GTCMItemList.DynamicParallelControllerT6,
            getModItem(Mods.AppliedEnergistics2.ID, "tile.BlockAdvancedCraftingUnit", 16, 3),
            ItemList.Robot_Arm_UMV.get(8), ItemList.MetaMaterial_SensorArray2.get(2));
        umv.addAdjustable(GTCMItemList.StaticSpeedControllerT6, GTCMItemList.DynamicSpeedControllerT6,
            GTUtility.copyAmount(16, superluminalCard),
            ItemList.Field_Generator_UMV.get(16), ItemList.MetaMaterial_ResonanceChamber2.get(2));
        umv.add(GTCMItemList.StaticPowerConsumptionControllerT6, ItemList.Circuit_Chip_FPIC.get(16),
            ItemList.WetTransformer_UMV_UIV.get(4),
            ItemList.MetaMaterial_EnergyConduit1.get(2));

        ControllerTier uxv = new ControllerTier(7, ItemList.Hull_UXV, Materials.UXV,
            MaterialsTST.Axonium.getPlates(16), Materials.BoundlessCosmicSolder.getFluid(2304));
        uxv.addAdjustable(GTCMItemList.StaticParallelControllerT7, GTCMItemList.DynamicParallelControllerT7,
            getModItem(Mods.AppliedEnergistics2.ID, "tile.BlockAdvancedCraftingUnit", 32, 3),
            ItemList.Robot_Arm_UXV.get(8), ItemList.MetaMaterial_SensorArray3.get(4));
        uxv.addAdjustable(GTCMItemList.StaticSpeedControllerT7, GTCMItemList.DynamicSpeedControllerT7,
            GTUtility.copyAmount(32, superluminalCard),
            ItemList.Field_Generator_UXV.get(32), ItemList.MetaMaterial_ResonanceChamber3.get(4));
        uxv.add(GTCMItemList.StaticPowerConsumptionControllerT7, ItemList.Circuit_Chip_APIC.get(32),
            ItemList.WetTransformer_UXV_UMV.get(8),
            ItemList.MetaMaterial_EnergyConduit2.get(4));

        ControllerTier max = new ControllerTier(8, ItemList.Hull_MAXV, Materials.MAX,
            Materials.MagMatter.getPlates(16), Materials.BoundlessCosmicSolder.getFluid(2304));
        max.addAdjustable(GTCMItemList.StaticParallelControllerT8, GTCMItemList.DynamicParallelControllerT8,
            getModItem(Mods.AppliedEnergistics2.ID, "tile.BlockAdvancedCraftingUnit", 64, 3),
            ItemList.Robot_Arm_MAX.get(8), ItemList.MetaMaterial_SensorArray4.get(8));
        max.addAdjustable(GTCMItemList.StaticSpeedControllerT8, GTCMItemList.DynamicSpeedControllerT8,
            GTUtility.copyAmount(64, superluminalCard),
            ItemList.Field_Generator_MAX.get(64), ItemList.MetaMaterial_ResonanceChamber4.get(8));
        max.add(GTCMItemList.StaticPowerConsumptionControllerT8, ItemList.Circuit_Chip_ZPIC.get(64),
            ItemList.WetTransformer_MAX_UXV.get(16),
            ItemList.MetaMaterial_EnergyConduit3.get(8));
    }
    // spotless:on

    private static final class ControllerTier {

        private final int tier;
        private final ItemList hull;
        private final Materials circuit;
        private final ItemStack plate;
        private final FluidStack solder;

        private ControllerTier(int tier, ItemList hull, Materials circuit, ItemStack plate, FluidStack solder) {
            this.tier = tier;
            this.hull = hull;
            this.circuit = circuit;
            this.plate = plate;
            this.solder = solder;
        }

        private void add(GTCMItemList output, ItemStack controller, ItemStack actuator, ItemStack interfacePart) {
            GTValues.RA.stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(18),
                    hull.get(1),
                    new Object[] { OrePrefixes.circuit.get(circuit), 16 },

                    controller,
                    actuator,
                    interfacePart,
                    plate.copy())
                .fluidInputs(solder.copy())
                .itemOutputs(output.get(1))
                .eut(VP[6 + tier])
                .duration(tier * MINUTES)
                .addTo(assemblerRecipes);
        }

        private void addAdjustable(GTCMItemList fixed, GTCMItemList adjustable, ItemStack aePart, ItemStack actuator,
            ItemStack interfacePart) {
            // ModItem returns a renamed test item when an AE2 part is missing.
            if (GTCMItemList.TestItem0.equal(aePart)) return;

            add(fixed, aePart, actuator, interfacePart);
            GTValues.RA.stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(18),
                    fixed.get(1),
                    ItemList.Cover_Screen.get(1),
                    ItemList.Tool_DataOrb.get(1))
                .itemOutputs(adjustable.get(1))
                .eut(VP[6 + tier])
                .duration(tier * SECONDS)
                .addTo(assemblerRecipes);
        }
    }

    private static void loadOverclockControllers() {
        // Balance the speed and power of a single channel before scaling it up.
        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, GTCMItemList.StaticSpeedControllerT2.get(1))
            .metadata(SCANNING, scanningLV(8 * HOURS))
            .itemInputs(
                ItemList.Hull_MAX.get(1),
                GTCMItemList.StaticSpeedControllerT2.get(1),
                GTCMItemList.StaticPowerConsumptionControllerT2.get(1),
                ItemList.WetTransformer_UHV_UV.get(1),

                new Object[] { OrePrefixes.circuit.get(Materials.UHV), 4 },
                ItemRefer.HiC_T5.get(2),
                ItemList.Circuit_Chip_NPIC.get(8),
                ItemList.Energy_Cluster.get(1),

                ItemList.Field_Generator_UHV.get(1),
                ItemList.Emitter_UHV.get(2),
                ItemList.Sensor_UHV.get(2),
                ItemList.StableLeptonContainmentUnit.get(1),

                ItemRefer.Compact_Fusion_Coil_T2.get(1),
                ItemList.neutroniumHeatCapacitor.get(1),
                GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUHV, 8),
                GGMaterial.preciousMetalAlloy.get(OrePrefixes.plate, 4))
            .fluidInputs(
                MaterialMisc.MUTATED_LIVING_SOLDER.getFluidStack(144 * 32),
                Materials.RadoxPolymer.getMolten(144 * 4),
                Materials.Kevlar.getMolten(144 * 12),
                Materials.SuperCoolant.getFluid(16_000))
            .itemOutputs(GTCMItemList.LowSpeedPerfectOverclockController.get(1))
            .eut(RECIPE_UHV)
            .duration(10 * MINUTES)
            .addTo(AssemblyLine);

        // Synchronize four low-speed controllers with a shared field.
        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, GTCMItemList.LowSpeedPerfectOverclockController.get(1))
            .metadata(SCANNING, scanningLV(48 * HOURS))
            .itemInputs(
                GTCMItemList.LowSpeedPerfectOverclockController.get(4),
                GTCMItemList.DynamicSpeedControllerT4.get(4),
                GTCMItemList.StaticPowerConsumptionControllerT4.get(4),
                ItemList.WetTransformer_UIV_UEV.get(4),

                new Object[] { OrePrefixes.circuit.get(Materials.UIV), 32 },
                ItemList.Optically_Perfected_CPU.get(8),
                ItemList.Circuit_Chip_QPIC.get(32),
                ItemList.ZPM4.get(1),

                ItemList.Field_Generator_UIV.get(8),
                ItemList.Emitter_UIV.get(16),
                ItemList.Sensor_UIV.get(16),
                ItemList.StableBosonContainmentUnit.get(16),

                ItemRefer.Compact_Fusion_Coil_T4.get(2),
                ItemList.Relativistic_Heat_Capacitor.get(4),
                GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUIV, 32),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.SixPhasedCopper, 32))
            .fluidInputs(
                MaterialMisc.MUTATED_LIVING_SOLDER.getFluidStack(144 * 256),
                Materials.SpaceTime.getMolten(144 * 64),
                Materials.DimensionallyShiftedSuperfluid.getFluid(64_000),
                Materials.PhononMedium.getFluid(64_000))
            .itemOutputs(GTCMItemList.PerfectOverclockController.get(1))
            .eut(RECIPE_UIV)
            .duration(60 * MINUTES)
            .addTo(AssemblyLine);

        // All four condensates belong to the same BEC supply family.
        // spotless:off
        GTValues.RA.stdBuilder()
            .itemInputs(
                GTCMItemList.PerfectOverclockController.get(64),
                GTCMItemList.DynamicSpeedControllerT7.get(32),
                GTCMItemList.StaticPowerConsumptionControllerT7.get(32),
                GTCMItemList.DynamicParallelControllerT7.get(32),

                NHItemList.CircuitUXV.get(64),
                GTCMItemList.UltimateEnergyFlowCircuit.get(64),
                ItemList.Circuit_Chip_APIC.get(64),
                ItemList.ZPM6.get(8),

                ItemList.MetaMaterial_FieldManipulator4.get(64),
                ItemList.MetaMaterial_ResonanceChamber4.get(64),
                ItemList.MetaMaterial_SensorArray4.get(64),
                GTCMItemList.EnergyFluctuationSelfHarmonizer.get(64),

                GTCMItemList.EnergySustainmentMatrixUXV.get(8),
                ItemList.Timepiece.get(64),
                ItemList.MetaMaterial_EnergyConduit3.get(64),
                ItemList.MetaMaterial_Waveguide3.get(64))
            .metadata(
                NANITE_TIERS,
                new NaniteTier[] {
                    NaniteTier.Universium, NaniteTier.Universium, NaniteTier.Universium, NaniteTier.Universium,

                    NaniteTier.Universium, NaniteTier.Eternity, NaniteTier.Universium, NaniteTier.Eternity,

                    NaniteTier.MagMatter, NaniteTier.MagMatter, NaniteTier.MagMatter, NaniteTier.Eternity,

                    NaniteTier.MagMatter, NaniteTier.Eternity, NaniteTier.MagMatter, NaniteTier.MagMatter })
            .fluidInputs(
                CondensateType.BoundlessCosmicSolder.getEntangled(4_096_000),
                CondensateType.CosmicNeutronium.getEntangled(144 * 262_144),
                CondensateType.Space.getEntangled(144 * 32_768),
                CondensateType.Time.getEntangled(144 * 32_768))
            .itemOutputs(GTCMItemList.SingularityPerfectOverclockController.get(1))
            .eut(RECIPE_UXV)
            .duration(24 * HOURS)
            .addTo(TecTechRecipeMaps.condensateAssemblingRecipes);
        // spotless:on
    }
}
