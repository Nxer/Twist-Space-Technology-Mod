package com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item;

import com.Nxer.TwistSpaceTechnology.common.material.BECCondensates;
import gregtech.api.enums.CondensateType;
import gregtech.api.enums.NaniteTier;
import gregtech.api.enums.TierEU;
import gregtech.loaders.postload.recipes.beamcrafter.BeamCrafterMetadata;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.DysonSphereFrameComponent;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.SpaceWarper;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.StellarConstructionFrameMaterial;
import static gregtech.api.enums.TierEU.RECIPE_UMV;
import static gregtech.api.recipe.RecipeMaps.BEAMCRAFTER_METADATA;
import static gregtech.api.recipe.RecipeMaps.beamcrafterRecipes;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;
import static gregtech.api.util.GTRecipeConstants.NANITE_TIERS;
import static gtnhlanth.common.beamline.Particle.HIGGS;
import static tectech.thing.CustomItemList.Godforge_GravitonFlowModulatorTier2;
import static tectech.thing.CustomItemList.eM_Spacetime;
import tectech.recipe.TecTechRecipeMaps;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.AdvancedHighPowerCoilBlock;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.AnnihilationConstrainer;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.CompactCyclotronCoil;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.DenseCyclotronOuterCasing;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.GravitationalLens;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.HighPowerRadiationProofCasing;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.LaserSmartNode;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.MechanicallyEnhancedObsidian;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.PerfectLapotronCrystal;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.TestItem0;
import static com.Nxer.TwistSpaceTechnology.common.api.ModItemHandler.ModItem.getModItem;
import static com.Nxer.TwistSpaceTechnology.common.machine.MiscHelper.scanningLV;
import static gregtech.api.enums.Materials.RadoxPolymer;
import static gregtech.api.enums.Mods.Forestry;
import static gregtech.api.enums.Mods.GTPlusPlus;
import static gregtech.api.enums.TierEU.RECIPE_EV;
import static gregtech.api.enums.TierEU.RECIPE_IV;
import static gregtech.api.enums.TierEU.RECIPE_LV;
import static gregtech.api.enums.TierEU.RECIPE_LuV;
import static gregtech.api.enums.TierEU.RECIPE_UEV;
import static gregtech.api.enums.TierEU.RECIPE_UHV;
import static gregtech.api.enums.TierEU.RECIPE_UIV;
import static gregtech.api.enums.TierEU.RECIPE_UV;
import static gregtech.api.enums.TierEU.RECIPE_ZPM;
import static gregtech.api.util.GTModHandler.addCraftingRecipe;
import static gregtech.api.util.GTRecipeBuilder.HOURS;
import static gregtech.api.util.GTRecipeConstants.RESEARCH_ITEM;
import static gregtech.api.util.GTRecipeConstants.SCANNING;
import static gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.Casing_AdvancedVacuum;
import static gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.Casing_Cyclotron_Coil;
import static gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.Casing_Cyclotron_External;
import static gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.Laser_Lens_Special;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.common.material.MaterialsTST;
import com.Nxer.TwistSpaceTechnology.common.recipeMap.GTCMRecipe;
import com.Nxer.TwistSpaceTechnology.common.recipeMap.metadata.BloodyHellTierKey;
import com.Nxer.TwistSpaceTechnology.util.BloodMagicHelper;
import com.Nxer.TwistSpaceTechnology.util.recipes.TST_RecipeBuilder;

import bartworks.common.loaders.ItemRegistry;
import goodgenerator.api.recipe.GoodGeneratorRecipeMaps;
import goodgenerator.items.GGMaterial;
import goodgenerator.util.ItemRefer;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.interfaces.IItemContainer;
import gregtech.api.interfaces.IRecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTRecipeConstants;
import gregtech.api.util.GTUtility;
import gregtech.api.util.recipe.Scanning;
import gtPlusPlus.core.material.MaterialsAlloy;
import gtPlusPlus.core.material.MaterialsElements;
import gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList;
import tectech.recipe.TTRecipeAdder;
import tectech.thing.CustomItemList;
import thaumcraft.common.config.ConfigBlocks;
import thaumcraft.common.config.ConfigItems;

public class SingleBlockRecipes {

    public static void loadRecipes() {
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
            .eut(TierEU.RECIPE_UMV)
            .duration(2 * SECONDS)
            .addTo(beamcrafterRecipes);

        final IRecipeMap assembler = RecipeMaps.assemblerRecipes;
        IItemContainer eM_Power = tectech.thing.CustomItemList.eM_Power;
        final IRecipeMap assemblyLine = GTRecipeConstants.AssemblyLine;
        Fluid celestialTungsten = FluidRegistry.getFluid("molten.celestialtungsten");

        // spotless:off
        // Borophene Based Nanowire Composite Thermal Conductive Casing
        TST_RecipeBuilder.builder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.InfinityCatalyst, 1),
                GTOreDictUnificator.get(OrePrefixes.wireGt16, Materials.Graphene, 4),
                GTCMItemList.BoropheneBasedNanowireCompositeThermalConductiveMedium.get(3),
                ItemList.neutroniumHeatCapacitor.get(1))
            .fluidInputs(
                MaterialsAlloy.BLACK_TITANIUM.getFluidStack(144 * 8),
                FluidRegistry.getFluidStack("sodiumpotassium", 1000 * 6),
                Materials.Boron.getPlasma(144 * 16),
                MaterialsElements.STANDALONE.CELESTIAL_TUNGSTEN.getFluidStack(144 * 12))
            .itemOutputs(GTCMItemList.BoropheneBasedNanowireCompositeThermalConductiveCasing.get(1))
            .eut(RECIPE_UV)
            .duration(20 * 30)
            .specialValue(3)
            .addTo(GoodGeneratorRecipeMaps.preciseAssemblerRecipes);

        // Neutronium Pipe Casing
        TST_RecipeBuilder.builder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.pipeMedium, Materials.Neutronium, 4),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Neutronium, 4),
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Neutronium, 1),
                GTUtility.getIntegratedCircuit(12))
            .itemOutputs(GTCMItemList.NeutroniumPipeCasing.get(1))
            .eut(RECIPE_LV)
            .duration(20 * 5)
            .addTo(RecipeMaps.assemblerRecipes);

        addCraftingRecipe(
            GTCMItemList.NeutroniumPipeCasing.get(1),
            new Object[] { "ABA", "BCB", "ABA",
                'A', GTOreDictUnificator.get(OrePrefixes.plate, Materials.Neutronium, 1),
                'B', GTOreDictUnificator.get(OrePrefixes.pipeMedium, Materials.Neutronium, 1),
                'C', GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Neutronium, 1)});

        // Cryogenic Cooling Casing
        TST_RecipeBuilder.builder()
            .itemInputs(
                GTUtility.getIntegratedCircuit(10),
                MaterialsAlloy.INCONEL_625.getFrameBox(1),
                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.PrismaticNaquadah, 1),
                GTOreDictUnificator.get(OrePrefixes.pipeMedium, Materials.NiobiumTitanium, 8),
                GTOreDictUnificator.get(OrePrefixes.rotor, Materials.Osmiridium, 2),
                ItemList.Electric_Pump_ZPM.get(2))
            .fluidInputs(Materials.SuperCoolant.getFluid(16000))
            .itemOutputs(GTCMItemList.CryogenicCoolingCasing.get(4))
            .eut(RECIPE_ZPM)
            .duration(20 * 8)
            .addTo(RecipeMaps.assemblerRecipes);

        // Neutronium Load-Bearing Casing
        TST_RecipeBuilder.builder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Bedrockium, 1),
                MaterialsAlloy.PIKYONIUM.getPlateDense(1),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Neutronium, 6),
                GTOreDictUnificator.get(OrePrefixes.screw, Materials.Osmiridium, 4))
            .itemOutputs(GTCMItemList.NeutroniumSupportCasing.get(1))
            .eut(RECIPE_LuV)
            .duration(20 * 2)
            .addTo(RecipeMaps.formingPressRecipes);

        // Energy Conduction Glass: RGB optics, crystal control and a glass-fiber cladding.
        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, CustomItemList.eM_dynamoTunnel1_ZPM.get(1))
            .metadata(SCANNING, new Scanning(20 * 60, RECIPE_ZPM))
            .itemInputs(
                new ItemStack(ItemRegistry.bw_glasses[0], 1, 5),
                CustomItemList.eM_dynamoTunnel1_ZPM.get(1),
                CustomItemList.eM_energyTunnel1_ZPM.get(1),
                ItemList.Field_Generator_ZPM.get(1),

                ItemList.Emitter_ZPM.get(2),
                ItemList.Sensor_ZPM.get(2),
                ItemList.Circuit_Parts_Crystal_Chip_Master.get(4),
                ItemList.QuantumStar.get(4),

                GTOreDictUnificator.get(OrePrefixes.lens, Materials.Ruby, 1),
                GTOreDictUnificator.get(OrePrefixes.lens, Materials.Emerald, 1),
                GTOreDictUnificator.get(OrePrefixes.lens, Materials.Sapphire, 1),
                ItemList.Circuit_Parts_GlassFiber.get(32))
            .fluidInputs(
                Materials.SuperconductorZPMBase.getMolten(144 * 16),
                GGMaterial.preciousMetalAlloy.getMolten(144 * 8),
                MaterialsAlloy.INDALLOY_140.getFluidStack(144 * 8))
            .itemOutputs(GTCMItemList.EnergyFluxContainmentGlass.get(1))
            .eut(RECIPE_UV)
            .duration(20 * 10)
            .addTo(GTRecipeConstants.AssemblyLine);

        GTValues.RA.stdBuilder()
            .itemInputs(
                getModItem(Mods.Chisel.ID, "arcane", 1, 3),
                getModItem(Mods.AdvancedSolarPanel.ID, "asp_crafting_items", 2, 3),
                GTOreDictUnificator.get(OrePrefixes.bolt, Materials.HellishMetal, 8),
                GTOreDictUnificator.get(OrePrefixes.foil, Materials.Ichorium, 4))
            .fluidInputs(Materials.Force.getMolten(288))
            .itemOutputs(GTCMItemList.IchoriumInlaidStone.get(1))
            .duration(10 * 20)
            .eut(RECIPE_IV)
            .addTo(RecipeMaps.formingPressRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                new ItemStack(ConfigBlocks.blockSlabStone, 2, 1),
                GTOreDictUnificator.get("ingotThauminite", 1),
                GTOreDictUnificator.get(OrePrefixes.wireFine, Materials.Ichorium, 2),
                new ItemStack(ConfigItems.itemShard, 1, 6),
                getModItem(Mods.BloodMagic.ID, "sigilOfTheBridge", 1, 0))
            .itemOutputs(GTCMItemList.AstralAlloyBand.get(1))
            .duration(12 * 20)
            .eut(RECIPE_IV)
            .addTo(RecipeMaps.formingPressRecipes);

        // Load-Bearing Concrete Casing
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Bedrockium, 1),
                getModItem(Mods.IndustrialCraft2.ID, "itemPartCarbonMesh", 6),
                GTOreDictUnificator.get(OrePrefixes.bolt, Materials.Neutronium, 4)
            )
            .fluidInputs(Materials.Concrete.getMolten(144 * 32))
            .itemOutputs(GTCMItemList.LoadBearingConcreteCasing.get(1))
            .eut(RECIPE_ZPM)
            .duration(20 * 3)
            .addTo(RecipeMaps.formingPressRecipes);

        GTValues.RA
            .stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.frameGt,Materials.BloodInfusedIron,1),
                new ItemStack(WayofTime.alchemicalWizardry.ModItems.blankSlate,6),
                GTUtility.getIntegratedCircuit(6))
            .fluidInputs(BloodMagicHelper.getLifeEssence(1000))
            .itemOutputs(GTCMItemList.BloodyCasing1.get(1))
            .eut(0)
            .duration(20 * 18)
            .metadata(BloodyHellTierKey.INSTANCE, 2)
            .addTo(GTCMRecipe.BloodyHellRecipeMap);

        GTValues.RA
            .stdBuilder()
            .itemInputs(
                Mods.DraconicEvolution.isModLoaded()?
                getModItem(Mods.DraconicEvolution.ID,"draconicBlock",1):TestItem0.get(1),
                GTUtility.getIntegratedCircuit(6))
            .fluidInputs(BloodMagicHelper.getLifeEssence(100000))
            .itemOutputs(GTCMItemList.BloodyCasing2.get(1))
            .eut(0)
            .duration(20 * 300)
            .metadata(BloodyHellTierKey.INSTANCE, 5)
            .addTo(GTCMRecipe.BloodyHellRecipeMap);

        TTRecipeAdder.addResearchableAssemblylineRecipe(
            GTOreDictUnificator.get(OrePrefixes.block,Materials.Iridium,1),
            64_000,
            32,
            800_000,
            4,
            new Object[]{
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Neutronium, 1),
                ItemList.Neutron_Reflector.get(12),
                ItemList.Electric_Piston_ZPM.get(2),
                GTOreDictUnificator.get(OrePrefixes.screw, Materials.Bedrockium, 6),

                ItemList.UHTResistantMesh.get(6),
                GTOreDictUnificator.get(OrePrefixes.foil, Materials.CosmicNeutronium, 3),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Osmiridium, 4),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Trinium, 4),

                GTOreDictUnificator.get(OrePrefixes.plate, Materials.PrismaticNaquadah, 4),
                ItemRefer.Radiation_Protection_Plate.get(4)
            },
            new FluidStack[]{
                MaterialsAlloy.INDALLOY_140.getFluidStack(144 * 8),
                GGMaterial.marCeM200.getMolten(144 * 8),
                Materials.SuperCoolant.getFluid(1000 * 8),
            },
            GTCMItemList.ReinforcedIridiumAlloyCasing.get(1),
            20 * 5,
            (int) RECIPE_ZPM
        );

        TTRecipeAdder.addResearchableAssemblylineRecipe(
            GTOreDictUnificator.get(OrePrefixes.frameGt, MaterialsTST.NeutroniumAlloy, 1),
            128_000,
            64,
            1_600_000,
            4,
            new Object[]{
                GTOreDictUnificator.get(OrePrefixes.frameGt, MaterialsTST.NeutroniumAlloy, 1),
                GTCMItemList.BoropheneBasedNanowireCompositeThermalConductiveCasing.get(2),
                GTOreDictUnificator.get(OrePrefixes.plateSuperdense, Materials.PrismaticNaquadah, 12),
                GTOreDictUnificator.get(OrePrefixes.plateSuperdense, Materials.Knightmetal, 24),

                ItemList.Field_Generator_UV.get(1),
                ItemList.Electric_Pump_UV.get(2),
                ItemList.Electric_Piston_UHV.get(4),
                GTOreDictUnificator.get(OrePrefixes.ring, Materials.TengamAttuned, 12),

                GTOreDictUnificator.get(OrePrefixes.pipeQuadruple, Materials.NetherStar, 6),
                ItemRefer.Advanced_Radiation_Protection_Plate.get(24),
                getModItem("GraviSuite", "itemSimpleItem", 12, 1)
            },
            new FluidStack[]{
                RadoxPolymer.getMolten(144 * 16),
                Materials.SuperconductorUHVBase.getMolten(144 * 24),
                FluidRegistry.getFluidStack("cryotheum", 8_000_000)
            },
            GTCMItemList.EnvironmentalIsolationCasing.get(1),
            20 * 30,
            (int) RECIPE_UEV
        );

        // Mechanically Enhanced Obsidian
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                GTUtility.getIntegratedCircuit(10),
                new ItemStack(Blocks.obsidian, 1),
                GTOreDictUnificator.get(OrePrefixes.itemCasing, Materials.Netherite, 1),
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.TungstenSteel, 1)
            )
            .fluidInputs(Materials.HellishMetal.getMolten(144))
            .itemOutputs(MechanicallyEnhancedObsidian.get(1))
            .eut(RECIPE_LuV)
            .duration(20 * 10)
            .addTo(assembler);

        // Casing Stone Brick
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Palladium, 1),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Stone, 1)
            )
            .fluidInputs(
                Materials.Concrete.getMolten(144 * 64)
            )
            .itemOutputs(GTCMItemList.ReinforcedStoneBrickCasing.get(1))
            .eut(RECIPE_EV)
            .duration(20 * 12)
            .addTo(assembler);

        // Casing Farm

        ItemStack thermionicTubeGold;
        ItemStack thermionicTubeBronze;
        ItemStack thermionicTubeLapis;
        ItemStack thermionicTubeTin;
        if (Forestry.isModLoaded()) {
            thermionicTubeGold = getModItem(Forestry.ID, "thermionicTubes", 64, 4);
            thermionicTubeBronze = getModItem(Forestry.ID, "thermionicTubes", 64, 2);
            thermionicTubeLapis = getModItem(Forestry.ID, "thermionicTubes", 64, 11);
            thermionicTubeTin = getModItem(Forestry.ID, "thermionicTubes", 64, 1);
        } else {
            thermionicTubeGold = GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Gold, 64);
            thermionicTubeBronze = GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Bronze, 64);
            thermionicTubeLapis = GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Lapis, 64);
            thermionicTubeTin = GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Tin, 64);
        }

        TTRecipeAdder.addResearchableAssemblylineRecipe(
            GTCMItemList.ReinforcedStoneBrickCasing.get(1),
            1_000_000,
            512,
            2_000_000,
            4,
            new Object[]{
                GTCMItemList.ReinforcedStoneBrickCasing.get(1),
                GTOreDictUnificator.get(OrePrefixes.pipeHuge, Materials.Polybenzimidazole, 4),
                GTOreDictUnificator.get(OrePrefixes.pipeRestrictiveHuge, Materials.BlackPlutonium, 4),
                ItemList.Casing_Vent.get(1),

                thermionicTubeGold,
                thermionicTubeBronze,
                thermionicTubeLapis,
                thermionicTubeTin,

                GGMaterial.marCeM200.get(OrePrefixes.gearGt, 4),
                ItemList.Electric_Piston_UV.get(2),
                ItemList.Electric_Pump_UV.get(2),
                ItemRefer.HiC_T3.get(4),

                new Object[]{OrePrefixes.circuit.get(Materials.ZPM), 4},
                new Object[]{OrePrefixes.circuit.get(Materials.SuperconductorUHV), 2},
                GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorZPM, 18)
            },
            new FluidStack[]{
                new FluidStack(FluidRegistry.getFluid("liquid helium"), 16000),
                MaterialsAlloy.ARCANITE.getFluidStack(864),
                MaterialsAlloy.TITANSTEEL.getFluidStack(144)
            },
            GTCMItemList.CompositeFarmCasing.get(1),
            20*30,
            (int) RECIPE_UV
        );

        // Aseptic Greenhouse Casing
        TTRecipeAdder.addResearchableAssemblylineRecipe(
            GregtechItemList.Casing_PLACEHOLDER_TreeFarmer.get(1),
            2_000_000,
            512,
            2_000_000,
            16,
            new Object[]{
                GregtechItemList.Casing_PLACEHOLDER_TreeFarmer.get(1),
                ItemList.Casing_Coil_Superconductor.get(1),
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.SterlingSilver, 1),
                GTOreDictUnificator.get(OrePrefixes.pipeLarge, Materials.NetherStar, 4),

                ItemList.Circuit_Parts_Chip_Bioware.get(8),
                GGMaterial.adamantiumAlloy.get(OrePrefixes.plateDouble, 6),
                ItemList.neutroniumHeatCapacitor.get(1)
            },
            new FluidStack[]{
                Materials.Grade7PurifiedWater.getFluid(8000),
                new FluidStack(FluidRegistry.getFluid("liquid helium"), 64000)
            },
            GTCMItemList.AsepticGreenhouseCasing.get(1),
            20*240,
            (int) RECIPE_UHV
        );

        // High Power Radiation Proof Casing
        TTRecipeAdder.addResearchableAssemblylineRecipe(
            GTCMItemList.ReinforcedIridiumAlloyCasing.get(1),
            64_000,
            32,
            800_000,
            4,
            new Object[]{
                MaterialsAlloy.PIKYONIUM.getFrameBox(1),
                eM_Power.get(1),
                ItemList.Field_Generator_ZPM.get(1),
                ItemList.Electric_Pump_ZPM.get(1),

                GGMaterial.incoloy903.get(OrePrefixes.pipeHuge, 2),
                MaterialsAlloy.HASTELLOY_X.getScrew(8),
                GTOreDictUnificator.get(OrePrefixes.ring, Materials.RubberSilicone, 4),
                GTOreDictUnificator.get(OrePrefixes.wireFine, Materials.YttriumBariumCuprate, 16),

                MaterialsAlloy.HASTELLOY_C276.getPlate(4),
                MaterialsAlloy.ZIRCONIUM_CARBIDE.getPlate(4),
                ItemRefer.Advanced_Radiation_Protection_Plate.get(1)
            },
            new FluidStack[]{
                Materials.NickelZincFerrite.getMolten(144 * 64),
                Materials.Polybenzimidazole.getMolten(144 * 16),
                MaterialsAlloy.INDALLOY_140.getFluidStack(144 * 8),
                Materials.SuperCoolant.getFluid(1000 * 8)
            },
            HighPowerRadiationProofCasing.get(1),
            20 * 10,
            (int) RECIPE_ZPM
        );

        // Advanced High Power Coil
        GTValues.RA
            .stdBuilder()
            .metadata(RESEARCH_ITEM, GregtechItemList.Casing_Coil_QuantumForceTransformer.get(1))
            .metadata(SCANNING, scanningLV(24 * HOURS))
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.SuperconductorUHVBase, 64),
                GregtechItemList.Casing_Coil_QuantumForceTransformer.get(4),
                ItemRefer.Compact_Fusion_Coil_T4.get(16),
                LaserSmartNode.get(16),

                ItemList.Emitter_UIV.get(6),
                ItemList.Sensor_UIV.get(6),
                new Object[]{OrePrefixes.circuit.get(Materials.UIV), 12},
                new Object[]{OrePrefixes.circuit.get(Materials.UEV), 24},

                ItemRefer.HiC_T5.get(64),
                GravitationalLens.get(8),
                PerfectLapotronCrystal.get(64),
                getModItem(Mods.EternalSingularity, "combined_singularity", 1, 0, "Nitronic Singularity"),

                AnnihilationConstrainer.get(1),
                ItemList.ZPM2.get(1),
                getModItem(GTPlusPlus.ID, "item.itemBufferCore10", 1),
                Laser_Lens_Special.get(4)
            )
            .fluidInputs(
                Materials.Hydrogen.getPlasma(1000 * 2048),
                MaterialsElements.getInstance().CALIFORNIUM.getFluidStack(144 * 64),
                MaterialsAlloy.QUANTUM.getFluidStack(144 * 256),
                MaterialsElements.STANDALONE.RHUGNOR.getFluidStack(144 * 32)
            )
            .itemOutputs(AdvancedHighPowerCoilBlock.get(1))
            .eut(RECIPE_UIV)
            .duration(20 * 240)
            .addTo(assemblyLine);

        // Incompact Cyclotron casings and coils
        GTValues.RA
            .stdBuilder()
            .metadata(RESEARCH_ITEM, Casing_Cyclotron_External.get(1))
            .metadata(SCANNING, scanningLV(2 * HOURS))
            .itemInputs(
                Casing_Cyclotron_External.get(4),
                Casing_AdvancedVacuum.get(4),
                GregtechItemList.DehydratorCoilWireZPM.get(16),
                ItemRefer.Advanced_Radiation_Protection_Plate.get(6),

                MaterialsAlloy.ABYSSAL.getLongRod(12),
                MaterialsAlloy.TITANSTEEL.getScrew(24),
                ItemList.Electric_Piston_UV.get(6)

            )
            .fluidInputs(
                MaterialsAlloy.BLACK_TITANIUM.getFluidStack(144*10),
                GGMaterial.enrichedNaquadahAlloy.getMolten(144*4)
            )
            .itemOutputs(DenseCyclotronOuterCasing.get(1))
            .eut(RECIPE_UHV)
            .duration(20 * 30)
            .addTo(assemblyLine);

        GTValues.RA
            .stdBuilder()
            .metadata(RESEARCH_ITEM, Casing_Cyclotron_Coil.get(1))
            .metadata(SCANNING, scanningLV(4 * HOURS))
            .itemInputs(
                Casing_Cyclotron_Coil.get(16),
                ItemList.Casing_Coil_Superconductor.get(4),
                new ItemStack[]{ GregtechItemList.Battery_Gem_2.get(1), ItemList.Energy_Module.get(2) },
                ItemList.UHV_Coil.get(64),

                new Object[]{OrePrefixes.circuit.get(Materials.UEV), 2},
                ItemList.Field_Generator_UHV.get(1)
            )
            .fluidInputs(
                Materials.UUMatter.getFluid(1000 * 64),
                new FluidStack(celestialTungsten, 1000 * 16),
                Materials.SuperconductorUHVBase.getMolten(144 * 8),
                GGMaterial.enrichedNaquadahAlloy.getMolten(144 * 2)
            )
            .itemOutputs(CompactCyclotronCoil.get(1))
            .eut(RECIPE_UHV)
            .duration(20 * 60)
            .addTo(assemblyLine);

        // Swelegfyr Casing
        GTValues.RA
            .stdBuilder()
            .itemInputs(
                GTUtility.getIntegratedCircuit(10),
                MaterialsAlloy.PIKYONIUM.getFrameBox(1),
                GregtechItemList.Casing_Adv_BlastFurnace.get(2),

                GregtechItemList.Hatch_Input_Pyrotheum.get(1),
                ItemList.Emitter_LuV.get(4),
                ItemList.Sensor_LuV.get(4),
                ItemList.UHTResistantMesh.get(6),

                MaterialsAlloy.PIKYONIUM.getPlateDense(3),
                MaterialsAlloy.ZERON_100.getPlateDense(3)
            )
            .fluidInputs(
                MaterialsAlloy.ARCANITE.getFluidStack(144 * 4)
            )
            .itemOutputs(GTCMItemList.SwelegfyrCasing.get(1))
            .eut(RECIPE_LuV)
            .duration(20 * 15)
            .addTo(assembler);
        // spotless:on
    }
}
