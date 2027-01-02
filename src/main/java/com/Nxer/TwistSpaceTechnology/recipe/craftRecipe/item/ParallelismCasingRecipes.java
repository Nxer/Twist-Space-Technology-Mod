package com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item;

import static com.Nxer.TwistSpaceTechnology.common.machine.MiscHelper.scanningLV;
import static gregtech.api.util.GTRecipeBuilder.HOURS;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;
import static gregtech.api.util.GTRecipeConstants.RESEARCH_ITEM;
import static gregtech.api.util.GTRecipeConstants.SCANNING;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.interfaces.IRecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTRecipeConstants;
import gtPlusPlus.core.material.MaterialsAlloy;
import tectech.recipe.TTRecipeAdder;
import tectech.thing.casing.TTCasingsContainer;

public final class ParallelismCasingRecipes {

    public static void loadRecipes() {
        Fluid solderPlasma = FluidRegistry.getFluid("molten.mutatedlivingsolder");
        final IRecipeMap assemblyLine = GTRecipeConstants.AssemblyLine;
        final IRecipeMap assembler = RecipeMaps.assemblerRecipes;

        // spotless:off
        // Parallelism casings
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Field_Generator_IV.get(2),
                ItemList.Casing_RobustTungstenSteel.get(1),
                ItemList.Robot_Arm_IV.get(16),
                ItemList.Emitter_IV.get(16),
                GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorIV, 8),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.IV, 4))
            .fluidInputs(Materials.SolderingAlloy.getMolten(9216))
            .itemOutputs(GTCMItemList.ParallelismCasing0.get(1))
            .eut(6400)
            .duration(20 * 150)
            .addTo(assembler);

        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, GTCMItemList.ParallelismCasing0.get(1))
            .metadata(SCANNING, scanningLV(4 * HOURS))
            .itemInputs(
                ItemList.Field_Generator_ZPM.get(2),
                ItemList.Casing_StableTitanium.get(1),
                GTCMItemList.ParallelismCasing0.get(4),
                ItemList.Robot_Arm_ZPM.get(16),

                ItemList.Emitter_ZPM.get(16),
                GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorZPM, 8),
                new Object[] { OrePrefixes.circuit.get(Materials.UV), 4 })
            .itemOutputs(GTCMItemList.ParallelismCasing1.get(1))
            .fluidInputs(
                Materials.SolderingAlloy.getMolten(9216),
                new FluidStack(MaterialsAlloy.HELICOPTER.getFluid(), 24576))
            .duration(600 * SECONDS)
            .eut((int) TierEU.RECIPE_ZPM)
            .addTo(assemblyLine);

        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, GTCMItemList.ParallelismCasing1.get(1))
            .metadata(SCANNING, scanningLV(8 * HOURS))
            .itemInputs(
                ItemList.Field_Generator_UHV.get(4),
                ItemList.Casing_CleanStainlessSteel.get(1),
                GTCMItemList.ParallelismCasing1.get(4),
                ItemList.Robot_Arm_UHV.get(16),

                ItemList.Emitter_UHV.get(16),
                GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorUHV, 8),
                new Object[] { OrePrefixes.circuit.get(Materials.UHV), 4 })
            .itemOutputs(GTCMItemList.ParallelismCasing2.get(1))
            .fluidInputs(
                new FluidStack(MaterialsAlloy.INDALLOY_140.getFluid(), 9216),
                new FluidStack(MaterialsAlloy.HELICOPTER.getFluid(), 14400),
                new FluidStack(MaterialsAlloy.PIKYONIUM.getFluid(), 24576))
            .duration(1200 * SECONDS)
            .eut((int) TierEU.RECIPE_UHV)
            .addTo(assemblyLine);

        Fluid solderUEV = solderPlasma != null ? solderPlasma : FluidRegistry.getFluid("molten.solderingalloy");

        TTRecipeAdder.addResearchableAssemblylineRecipe(
            GTCMItemList.ParallelismCasing2.get(1),
            20000000,
            2000,
            31457280,
            1,
            new Object[] {
                ItemList.Casing_Dim_Bridge.get(64),
                ItemList.Casing_Dim_Injector.get(64),
                ItemList.Casing_Dim_Trans.get(64),
                new ItemStack(TTCasingsContainer.sBlockCasingsTT, 2, 14),

                GTCMItemList.SolarSail.get(64),
                GTCMItemList.SolarSail.get(64),
                GTCMItemList.SolarSail.get(64),
                GTCMItemList.SolarSail.get(64),

                ItemList.Casing_FrostProof.get(1),
                GTCMItemList.ParallelismCasing2.get(16),
                ItemList.Robot_Arm_UIV.get(16),
                ItemList.Emitter_UIV.get(16),

                GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorUIV, 64),
                new Object[] { OrePrefixes.circuit.get(Materials.UIV), 8 }
            },
            new FluidStack[] { new FluidStack(solderUEV, 9216) },
            GTCMItemList.ParallelismCasing3.get(1),
            20 * 1200,
            31457280);

        TTRecipeAdder.addResearchableAssemblylineRecipe(
            GTCMItemList.ParallelismCasing3.get(1),
            200000000,
            20000,
            503316480,
            1,
            new Object[] {
                GTCMItemList.SolarSail.get(64),
                GTCMItemList.SolarSail.get(64),
                GTCMItemList.SolarSail.get(64),
                GTCMItemList.SolarSail.get(64),

                GTCMItemList.SolarSail.get(64),
                GTCMItemList.SolarSail.get(64),
                ItemList.Field_Generator_UXV.get(8),
                ItemList.Casing_SolidSteel.get(1),

                GTCMItemList.ParallelismCasing3.get(16),
                tectech.thing.CustomItemList.StabilisationFieldGeneratorTier2.get(4),
                tectech.thing.CustomItemList.SpacetimeCompressionFieldGeneratorTier2.get(4),
                tectech.thing.CustomItemList.TimeAccelerationFieldGeneratorTier2.get(4),

                ItemList.Robot_Arm_UXV.get(16),
                ItemList.Emitter_UXV.get(16),
                GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorUMV, 8),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.UXV, 4)
            },
            new FluidStack[] { Materials.SpaceTime.getMolten(9216) },
            GTCMItemList.ParallelismCasing4.get(1),
            20 * 1200,
            503316480);
        // spotless:on
    }
}
