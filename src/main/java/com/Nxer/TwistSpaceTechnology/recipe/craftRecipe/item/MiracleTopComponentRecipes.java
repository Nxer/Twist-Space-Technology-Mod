package com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item;

import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.DysonSphereFrameComponent;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.GravitationalLens;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.SpaceWarper;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.StellarConstructionFrameMaterial;
import static gregtech.api.enums.TierEU.RECIPE_UMV;
import static gregtech.api.enums.TierEU.RECIPE_UXV;
import static gregtech.api.recipe.RecipeMaps.BEAMCRAFTER_METADATA;
import static gregtech.api.recipe.RecipeMaps.beamcrafterRecipes;
import static gregtech.api.util.GTRecipeBuilder.HOURS;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;
import static gregtech.api.util.GTRecipeConstants.NANITE_TIERS;
import static gtnhlanth.common.beamline.Particle.HIGGS;
import static tectech.thing.CustomItemList.Godforge_GravitonFlowModulatorTier2;
import static tectech.thing.CustomItemList.eM_Spacetime;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.common.material.BECCondensates;
import com.dreammaster.item.NHItemList;

import gregtech.api.enums.CondensateType;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.NaniteTier;
import gregtech.loaders.postload.recipes.beamcrafter.BeamCrafterMetadata;
import gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList;
import tectech.recipe.TecTechRecipeMaps;

public final class MiracleTopComponentRecipes {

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

        // GravityConstrictor
        // spotless:off
        GTValues.RA.stdBuilder()
                   .itemInputs(
                       Godforge_GravitonFlowModulatorTier2.get(2),
                       StellarConstructionFrameMaterial.get(16),
                       StellarConstructionFrameMaterial.get(16),
                       Godforge_GravitonFlowModulatorTier2.get(2),

                       ItemList.MetaMaterial_Shielding3.get(16),
                       eM_Spacetime.get(16),
                       SpaceWarper.get(16),
                       ItemList.MetaMaterial_Shielding3.get(16),

                       ItemList.MetaMaterial_Shielding3.get(16),
                       GravitationalLens.get(16),
                       ItemList.CalabiYauManifold.get(16),
                       ItemList.MetaMaterial_Shielding3.get(16),

                       Godforge_GravitonFlowModulatorTier2.get(2),
                       StellarConstructionFrameMaterial.get(16),
                       StellarConstructionFrameMaterial.get(16),
                       Godforge_GravitonFlowModulatorTier2.get(2))
                   .metadata(
                       NANITE_TIERS,
                       new NaniteTier[] {
                           NaniteTier.SixPhasedCopper, NaniteTier.WhiteDwarf, NaniteTier.WhiteDwarf, NaniteTier.SixPhasedCopper,

                           NaniteTier.BlackDwarf, NaniteTier.Universium, NaniteTier.Universium, NaniteTier.BlackDwarf,

                           NaniteTier.BlackDwarf, NaniteTier.Universium, NaniteTier.Universium, NaniteTier.BlackDwarf,

                           NaniteTier.SixPhasedCopper, NaniteTier.WhiteDwarf, NaniteTier.WhiteDwarf, NaniteTier.SixPhasedCopper })
                   .fluidInputs(
                       CondensateType.BoundlessCosmicSolder.getEntangled(1000 * 1024),
                       CondensateType.Infinity.getEntangled(144 * 1024),
                       CondensateType.ChromaticGlass.getEntangled(144 * 1024),
                       BECCondensates.ConcentratedUUMatter.getEntangled(1000 * 256))
                   .itemOutputs(GTCMItemList.GravityConstrictor.get(1))
                   .eut(RECIPE_UMV)
                   .duration(1 * HOURS)
                   .addTo(TecTechRecipeMaps.condensateAssemblingRecipes);
        // spotless:on

        // ForceFieldBoundaryConstrictor
        // spotless:off
        GTValues.RA.stdBuilder()
                   .itemInputs(
                       GTCMItemList.GravityConstrictor.get(1),
                       GregtechItemList.Casing_Coil_QuantumForceTransformer.get(32),
                       GregtechItemList.Casing_Coil_QuantumForceTransformer.get(32),
                       GTCMItemList.GravityConstrictor.get(1),

                       GregtechItemList.Casing_Coil_QuantumForceTransformer.get(32),
                       ItemList.Field_Generator_UMV.get(16),
                       GTCMItemList.CriticalPhoton.get(64),
                       GregtechItemList.Casing_Coil_QuantumForceTransformer.get(32),

                       GregtechItemList.Casing_Coil_QuantumForceTransformer.get(32),
                       GTCMItemList.CriticalPhoton.get(64),
                       ItemList.Circuit_Silicon_Wafer8.get(64),
                       GregtechItemList.Casing_Coil_QuantumForceTransformer.get(32),

                       GTCMItemList.GravityConstrictor.get(1),
                       GregtechItemList.Casing_Coil_QuantumForceTransformer.get(32),
                       GregtechItemList.Casing_Coil_QuantumForceTransformer.get(32),
                       GTCMItemList.GravityConstrictor.get(1))
                   .metadata(
                       NANITE_TIERS,
                       new NaniteTier[] {
                           NaniteTier.SixPhasedCopper, NaniteTier.WhiteDwarf, NaniteTier.WhiteDwarf, NaniteTier.SixPhasedCopper,

                           NaniteTier.BlackDwarf, NaniteTier.Universium, NaniteTier.Universium, NaniteTier.BlackDwarf,

                           NaniteTier.BlackDwarf, NaniteTier.Universium, NaniteTier.Universium, NaniteTier.BlackDwarf,

                           NaniteTier.SixPhasedCopper, NaniteTier.WhiteDwarf, NaniteTier.WhiteDwarf, NaniteTier.SixPhasedCopper })
                   .fluidInputs(
                       CondensateType.BoundlessCosmicSolder.getEntangled(1000 * 1024),
                       CondensateType.Space.getEntangled(144 * 1024),
                       CondensateType.Time.getEntangled(144 * 1024),
                       BECCondensates.ConcentratedUUMatter.getEntangled(1000 * 256))
                   .itemOutputs(GTCMItemList.ForceFieldBoundaryConstrictor.get(1))
                   .eut(RECIPE_UMV)
                   .duration(1 * HOURS)
                   .addTo(TecTechRecipeMaps.condensateAssemblingRecipes);
        // spotless:on

        // GravityBeam
        // spotless:off
        GTValues.RA.stdBuilder()
                   .itemInputs(
                       DysonSphereFrameComponent.get(16),
                       ItemList.Extreme_Density_Casing.get(32),
                       ItemList.Extreme_Density_Casing.get(32),
                       DysonSphereFrameComponent.get(16),

                       ItemList.Background_Radiation_Casing.get(32),
                       ItemList.Hawking_Glass.get(64),
                       ItemList.Hawking_Glass.get(64),
                       ItemList.Background_Radiation_Casing.get(32),

                       ItemList.Background_Radiation_Casing.get(32),
                       ItemList.Hawking_Glass.get(64),
                       ItemList.Hawking_Glass.get(64),
                       ItemList.Background_Radiation_Casing.get(32),

                       DysonSphereFrameComponent.get(16),
                       ItemList.Extreme_Density_Casing.get(32),
                       ItemList.Extreme_Density_Casing.get(32),
                       DysonSphereFrameComponent.get(16))
                   .metadata(
                       NANITE_TIERS,
                       new NaniteTier[] {
                           NaniteTier.SixPhasedCopper, NaniteTier.WhiteDwarf, NaniteTier.WhiteDwarf, NaniteTier.SixPhasedCopper,

                           NaniteTier.BlackDwarf, NaniteTier.Universium, NaniteTier.Universium, NaniteTier.BlackDwarf,

                           NaniteTier.BlackDwarf, NaniteTier.Universium, NaniteTier.Universium, NaniteTier.BlackDwarf,

                           NaniteTier.SixPhasedCopper, NaniteTier.WhiteDwarf, NaniteTier.WhiteDwarf, NaniteTier.SixPhasedCopper })
                   .fluidInputs(
                       CondensateType.BoundlessCosmicSolder.getEntangled(1000 * 1024),
                       CondensateType.ChromaticGlass.getEntangled(144 * 1024),
                       BECCondensates.ConcentratedUUMatter.getEntangled(1000 * 1024))
                   .itemOutputs(GTCMItemList.GravityBeam.get(1))
                   .eut(RECIPE_UMV)
                   .duration(8 * HOURS)
                   .addTo(TecTechRecipeMaps.condensateAssemblingRecipes);
        // spotless:on

        // GravitySingularity
        // spotless:off
        GTValues.RA.stdBuilder()
                   .itemInputs(
                       eM_Spacetime.get(64),
                       DysonSphereFrameComponent.get(64),
                       DysonSphereFrameComponent.get(64),
                       eM_Spacetime.get(64),

                       DysonSphereFrameComponent.get(64),
                       ItemList.Supermassive_Black_Hole_Opener.get(64),
                       ItemList.Machine_Multi_BlackHoleCompressor.get(64),
                       DysonSphereFrameComponent.get(64),

                       DysonSphereFrameComponent.get(64),
                       ItemList.Machine_Multi_BlackHoleCompressor.get(64),
                       ItemList.Supermassive_Black_Hole_Opener.get(64),
                       DysonSphereFrameComponent.get(64),

                       eM_Spacetime.get(64),
                       DysonSphereFrameComponent.get(64),
                       DysonSphereFrameComponent.get(64),
                       eM_Spacetime.get(64))
                   .metadata(
                       NANITE_TIERS,
                       new NaniteTier[] {
                           NaniteTier.SixPhasedCopper, NaniteTier.WhiteDwarf, NaniteTier.WhiteDwarf, NaniteTier.SixPhasedCopper,

                           NaniteTier.BlackDwarf, NaniteTier.Universium, NaniteTier.Universium, NaniteTier.BlackDwarf,

                           NaniteTier.BlackDwarf, NaniteTier.Universium, NaniteTier.Universium, NaniteTier.BlackDwarf,

                           NaniteTier.SixPhasedCopper, NaniteTier.WhiteDwarf, NaniteTier.WhiteDwarf, NaniteTier.SixPhasedCopper })
                   .fluidInputs(
                       CondensateType.BoundlessCosmicSolder.getEntangled(1000 * 2048),
                       CondensateType.PhononMedium.getEntangled(1000 * 2048),
                       BECCondensates.ConcentratedUUMatter.getEntangled(1000 * 2048))
                   .itemOutputs(GTCMItemList.GravitySingularity.get(1))
                   .eut(RECIPE_UMV)
                   .duration(8 * HOURS)
                   .addTo(TecTechRecipeMaps.condensateAssemblingRecipes);
        // spotless:on

        // GravityIris
        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.BoundlessCosmicSolder.getFluid(1000 * 16), Materials.Universium.getMolten(144 * 4))
            .itemInputs(ItemList.Gravitational_Lens.get(18), SpaceWarper.get(6))
            .itemOutputs(GTCMItemList.GravityIris.get(1))
            .metadata(
                BEAMCRAFTER_METADATA,
                BeamCrafterMetadata.builder()
                    .particleID_A(HIGGS.getId())
                    .particleID_B(HIGGS.getId())
                    .amount_A(20)
                    .amount_B(20)
                    .build())
            .eut(RECIPE_UMV)
            .duration(2 * SECONDS)
            .addTo(beamcrafterRecipes);
    }
}
