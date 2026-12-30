package com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.machine;

import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.DebugUncertaintyHatch;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.DualInputBuffer_IV;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.DualInputBuffer_LuV;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.DualInputBuffer_UV;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.DualInputBuffer_ZPM;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.InfiniteAirHatch;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.RealRackHatch;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.WirelessDataInputHatch;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.WirelessDataOutputHatch;
import static com.Nxer.TwistSpaceTechnology.common.api.ModItemHandler.ModItem.getModItem;
import static com.Nxer.TwistSpaceTechnology.config.TstConfig.isCraftingEnabled;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_IV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_LuV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UEV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UHV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UMV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UXV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_ZPM;
import static goodgenerator.util.ItemRefer.HiC_T5;
import static gregtech.api.enums.Mods.AE2WCT;
import static gtPlusPlus.core.material.MaterialMisc.MUTATED_LIVING_SOLDER;
import static gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.Hatch_Air_Intake_Extreme;
import static tectech.thing.CustomItemList.Machine_Multi_Switch;
import static tectech.thing.CustomItemList.UncertaintyX_Hatch;
import static tectech.thing.CustomItemList.dataIn_Hatch;
import static tectech.thing.CustomItemList.dataOut_Hatch;
import static tectech.thing.CustomItemList.hatch_CreativeMaintenance;
import static tectech.thing.CustomItemList.rack_Hatch;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_AdvCircuitAssemblyLine;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_Computer;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaCraftingCenter;

import appeng.api.AEApi;
import bartworks.system.material.CircuitGeneration.CircuitPartsItem;
import bartworks.system.material.WerkstoffLoader;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.interfaces.IRecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTUtility;
import gtPlusPlus.core.material.MaterialsAlloy;
import tectech.thing.casing.TTCasingsContainer;

public class MachineHatchRecipes {

    public static void loadRecipes() {
        Fluid solderIndAlloy = FluidRegistry.getFluid("molten.indalloy140");
        final IRecipeMap assembler = RecipeMaps.assemblerRecipes;

        // spotless:off
        // Infinity Air Intake Hatch
        GTValues.RA.stdBuilder()
            .itemInputs(GTUtility.getIntegratedCircuit(10),
                Hatch_Air_Intake_Extreme.get(1),
                ItemList.Electric_Pump_UHV.get(1),
                new Object[]{OrePrefixes.circuit.get(Materials.UHV), 1},
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.DraconiumAwakened, 4))
            .itemOutputs(InfiniteAirHatch.get(1))
            .eut(RECIPE_UV)
            .duration(20 * 30)
            .addTo(assembler);

        // Dual Input Buffer
        // IV
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                ItemList.Hatch_Input_Bus_IV.get(1),
                ItemList.Hatch_Input_Multi_2x2_IV.get(1),
                new Object[]{OrePrefixes.circuit.get(Materials.LuV), 1},
                Materials.TungstenSteel.getPlates(4)
            )
            .fluidInputs(new FluidStack(solderIndAlloy, 144 * 4))
            .itemOutputs(DualInputBuffer_IV.get(1))
            .eut(RECIPE_IV)
            .duration(20 * 15)
            .addTo(assembler);

        // LuV
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                ItemList.Hatch_Input_Bus_LuV.get(1),
                ItemList.Hatch_Input_Multi_2x2_LuV.get(1),
                new Object[]{OrePrefixes.circuit.get(Materials.ZPM), 1},
                WerkstoffLoader.RhodiumPlatedPalladium.get(OrePrefixes.plate, 4)
            )
            .fluidInputs(new FluidStack(solderIndAlloy, 144 * 8))
            .itemOutputs(DualInputBuffer_LuV.get(1))
            .eut(RECIPE_LuV)
            .duration(20 * 15)
            .addTo(assembler);

        // ZPM
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                ItemList.Hatch_Input_Bus_ZPM.get(1),
                ItemList.Hatch_Input_Multi_2x2_ZPM.get(1),
                new Object[]{OrePrefixes.circuit.get(Materials.SuperconductorUHV), 1},
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Iridium, 4)

            )
            .fluidInputs(new FluidStack(solderIndAlloy, 144 * 16))
            .itemOutputs(DualInputBuffer_ZPM.get(1))
            .eut(RECIPE_ZPM)
            .duration(20 * 15)
            .addTo(assembler);

        // UV
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                ItemList.Hatch_Input_Bus_UV.get(1),
                ItemList.Hatch_Input_Multi_2x2_UV.get(1),
                new Object[]{OrePrefixes.circuit.get(Materials.UHV), 1},
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Osmium, 4)
            )
            .fluidInputs(new FluidStack(solderIndAlloy, 144 * 32))
            .itemOutputs(DualInputBuffer_UV.get(1))
            .eut(RECIPE_UV)
            .duration(20 * 15)
            .addTo(assembler);

        // Debug uncertainty hatch
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                GTUtility.getIntegratedCircuit(5),
                UncertaintyX_Hatch.get(1),
                hatch_CreativeMaintenance.get(1),
                ItemList.Tool_DataOrb.get(1)
            )
            .fluidInputs(MUTATED_LIVING_SOLDER.getFluidStack(144 * 128))
            .itemOutputs(DebugUncertaintyHatch.get(1))
            .eut(RECIPE_UEV)
            .duration(20 * 120)
            .addTo(assembler);
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                GTUtility.getIntegratedCircuit(6),
                UncertaintyX_Hatch.get(1),
                hatch_CreativeMaintenance.get(1),
                ItemList.Tool_DataOrb.get(1),
                ItemList.Timepiece.get(1)
            )
            .fluidInputs(MUTATED_LIVING_SOLDER.getFluidStack(144 * 128))
            .itemOutputs(DebugUncertaintyHatch.get(16))
            .eut(RECIPE_UXV)
            .duration(20 * 120)
            .addTo(assembler);

        // Pattern Access Hatch
        if (isCraftingEnabled(TST_MegaCraftingCenter.class)) {
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(10),
                    ItemList.Hatch_CraftingInput_Bus_ME_ItemOnly.get(1),
                    AEApi.instance().definitions().parts().storageBus().maybeStack(1).get(),
                    AEApi.instance().definitions().parts().terminal().maybeStack(1).get(),
                    AEApi.instance().definitions().materials().engProcessor().maybeStack(16).get(),
                    GTOreDictUnificator.get(OrePrefixes.itemCasing, Materials.TungstenSteel, 8)
                )
                .itemOutputs(GTCMItemList.PatternAccessHatch.get(1))
                .eut(RECIPE_LuV)
                .duration(20 * 15)
                .addTo(assembler);
        }

        // Circuit Imprint Hatches
        if (isCraftingEnabled(TST_AdvCircuitAssemblyLine.class)) {
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(18),
                    ItemList.Hull_IV.get(1),
                    ItemList.Electric_Motor_LuV.get(1),

                    ItemList.Sensor_LuV.get(2),
                    ItemList.Conveyor_Module_LuV.get(4),
                    CircuitPartsItem.getCircuitParts().getStack(3,8),

                    GTOreDictUnificator.get(OrePrefixes.circuit,Materials.UV,8)
                )
                .fluidInputs(
                    MaterialsAlloy.ARCANITE.getFluidStack(144 * 16)
                )
                .itemOutputs(GTCMItemList.CircuitImprintHatchT1.get(1))
                .eut(RECIPE_LuV)
                .duration(20 * 60)
                .addTo(assembler);

            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(18),
                    ItemList.Hull_MAX.get(1),
                    ItemList.Electric_Motor_UHV.get(2),

                    ItemList.Sensor_UHV.get(4),
                    ItemList.Conveyor_Module_UHV.get(16),
                    CircuitPartsItem.getCircuitParts().getStack(3, 32),

                    GTOreDictUnificator.get(OrePrefixes.circuit,Materials.UEV,32)
                )
                .fluidInputs(
                    MaterialsAlloy.OCTIRON.getFluidStack(144 * 16)
                )
                .itemOutputs(GTCMItemList.CircuitImprintHatchT2.get(1))
                .eut(RECIPE_UHV)
                .duration(20 * 60)
                .addTo(assembler);
        }

        // Computation Monitor
        if (isCraftingEnabled(TST_Computer.class)) {
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    rack_Hatch.get(64),
                    ItemList.Field_Generator_UEV.get(64),
                    new ItemStack(TTCasingsContainer.sBlockCasingsTT, 64, 1),
                    HiC_T5.get(64))
                .itemOutputs(RealRackHatch.get(1))
                .eut(RECIPE_UEV * 2)
                .duration(20 * 500)
                .addTo(assembler);
        }

        final ItemStack quantumCard = getModItem(AE2WCT.ID, "infinityBoosterCard", 1);

        // Wireless Data Input Hatch
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                GTUtility.getIntegratedCircuit(10),
                dataIn_Hatch.get(1),
                Machine_Multi_Switch.get(1),
                GTUtility.copyAmountUnsafe(16, quantumCard),
                ItemList.Sensor_UIV.get(16),
                ItemList.Tesseract.get(64)
            )
            .fluidInputs(Materials.SpaceTime.getMolten(144 * 8))
            .itemOutputs(WirelessDataInputHatch.get(1))
            .eut(RECIPE_UMV)
            .duration(800)
            .addTo(assembler);

        // Wireless Data Output Hatch
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                GTUtility.getIntegratedCircuit(10),
                dataOut_Hatch.get(1),
                Machine_Multi_Switch.get(1),
                GTUtility.copyAmountUnsafe(16, quantumCard),
                ItemList.Emitter_UIV.get(16),
                ItemList.EnergisedTesseract.get(64)
            )
            .fluidInputs(Materials.SpaceTime.getMolten(144 * 8))
            .itemOutputs(WirelessDataOutputHatch.get(1))
            .eut(RECIPE_UMV)
            .duration(800)
            .addTo(assembler);
        // spotless:on
    }
}
