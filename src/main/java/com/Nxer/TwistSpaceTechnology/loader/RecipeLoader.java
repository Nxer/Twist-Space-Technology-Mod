package com.Nxer.TwistSpaceTechnology.loader;

import static com.Nxer.TwistSpaceTechnology.loader.FeatureRegistration.PLAN;

import com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology;
import com.Nxer.TwistSpaceTechnology.common.machine.EcoSphere.Mode.Handler.DirectedMobClonerRecipeCache;
import com.Nxer.TwistSpaceTechnology.common.machine.GTCM_ElvenWorkshop;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_IntensifyChemicalDistorter;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MegaBrickedBlastFurnace;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MiracleTop;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_AdvCircuitAssemblyLine;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BallLightning;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BloodyHell;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_DeployedNanoCore;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_EcoSphereSimulator;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_HyperSpacetimeTransformer;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_HyperThermalConvector;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_LargeIndustrialCokingFactory;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaCraftingCenter;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaSolarPanelFactory;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaStoneBreaker;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MicroSpaceTimeFabricatorio;
import com.Nxer.TwistSpaceTechnology.common.material.BECCondensates;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_BottledChaos;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_MassFabricatorGenesis;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.loader.RegistrationPlan.Phase;
import com.Nxer.TwistSpaceTechnology.recipe.commonRecipe.ShapedCraftRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.commonRecipe.SimpleFurnaceFuelPool;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.CardiganRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.CosmicProcessorCircuitRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.EnergySustainmentMatrixRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.InfiniteFluidStorageCellRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.LapotronChipRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.MolecularCasingRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.SingleBlockRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.SingleItemRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.StabilisationFieldGeneratorRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.machine.BottledChaosCraftingRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.machine.GTCMMachineRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.machine.ModularHatchesRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.machine.SingleMachineRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.machine.TSTBufferedEnergyHatchRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.machine.TSTSolidifierHatchRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.AssemblyLineWithoutResearchRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.BOTRecipe.BOTRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.BOTRecipe.RuneEngraverRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.BloodyHellRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.BottledChaosRecipes.BottledChaosRecipeRegistration;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.CircuitAssemblyLineWithoutImprintRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.CokingFactoryRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.CrystalEssentiaRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.CrystallineInfinitierRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.DSPRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.DeployedNanoCoreRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.EcoSphereFakeRecipes.AquaticZoneSimulatorFakeRecipe;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.EcoSphereFakeRecipes.ArtificialGreenHouseFakeRecipe;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.EcoSphereFakeRecipes.TreeGrowthSimulatorWithoutToolFakeRecipe;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.ElvenWorkshopRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.HyperSpacetimeTransformerRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.IndustrialAlchemyTowerRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.IndustrialMagicMatrixRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.IntensifyChemicalDistorterRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.MassFabricatorGenesisRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.MegaSolarPanelFactoryRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.MegaStoneBreakerRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.MegaUniversalSpaceStationRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.MicroSpaceTimeFabricatorioRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.MiracleTopRecipe.MiracleTopRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.NeutronActivatorWithEURecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.PreciseHighEnergyPhotonicQuantumMasterRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.RapidHeatExchangeRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.StarKernelForgeRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.StellarForgeRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.StellarMaterialSiphonRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.BeamCrafterRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.ChemicalPlantRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.ChemicalReactorRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.CircuitAssemblerRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.CompressorRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.DTPFRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.DistillationRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.ExtractorRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.FluidHeaterRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.FluidSolidifierRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.FusionReactorRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.MixerRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.NACRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.NanoForgeRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.QFTRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.SpaceAssemblerRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.processingLineRecipe.DragonBloodRecipe;
import com.Nxer.TwistSpaceTechnology.recipe.processingLineRecipe.LanthanidesRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.specialRecipes.CropsMutationRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.tempRecipe.ElvenWorkshopTransitionRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.tempRecipe.SoulFragmentRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.tempRecipe.StarThatNeverWasTransitionRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.tempRecipe.SwelegfyrTransitionRecipes;
import com.Nxer.TwistSpaceTechnology.system.CircuitConverter.logic.StaticMiscs;
import com.Nxer.TwistSpaceTechnology.system.ExtremeCrafting.ExtremeCraftRecipeHandler;
import com.Nxer.TwistSpaceTechnology.system.OreProcess.logic.OP_Logic;
import com.Nxer.TwistSpaceTechnology.system.OreProcess.machines.TST_OreProcessingFactory;
import com.Nxer.TwistSpaceTechnology.system.Thaumcraft.TCRecipePool;
import com.Nxer.TwistSpaceTechnology.system.Thaumcraft.TCResearches;

import gregtech.api.enums.Mods;

public class RecipeLoader {

    public static void loadRecipes() {

        BECCondensates.loadRecipes();

        // TODO Split GTCMMachineRecipes
        // Item Recipes
        SingleItemRecipes.loadRecipes();
        InfiniteFluidStorageCellRecipes.loadRecipes();
        SingleBlockRecipes.loadRecipes();
        MolecularCasingRecipes.loadRecipes();
        if (MM_BottledChaos.isEnabled()) BottledChaosCraftingRecipes.loadRecipes();
        CosmicProcessorCircuitRecipes.loadRecipes();
        LapotronChipRecipes.loadRecipes();
        StabilisationFieldGeneratorRecipes.loadRecipes();
        EnergySustainmentMatrixRecipes.loadRecipes();

        // Machine Recipes
        SingleMachineRecipes.loadRecipes();
        TSTBufferedEnergyHatchRecipes.loadRecipes();
        ModularHatchesRecipes.loadRecipes();

        TSTSolidifierHatchRecipes.loadRecipes();
        GTCMMachineRecipes.loadRecipes();
        PLAN.run(Phase.CRAFTING);
        CardiganRecipes.loadRecipes();
        ElvenWorkshopTransitionRecipes.loadRecipes();
        SwelegfyrTransitionRecipes.loadRecipes();
        StarThatNeverWasTransitionRecipes.loadRecipes();
        PLAN.run(Phase.TRANSITIONS);
        SoulFragmentRecipes.loadRecipes();

        // Original GTNH RecipeMap
        BeamCrafterRecipePool.loadRecipes();
        ChemicalPlantRecipePool.loadRecipes();
        ChemicalReactorRecipePool.loadRecipes();
        CircuitAssemblerRecipePool.loadRecipes();
        DistillationRecipePool.loadRecipes();
        ExtractorRecipePool.loadRecipes();
        CompressorRecipePool.loadRecipes();
        LanthanidesRecipePool.loadRecipes();
        ShapedCraftRecipePool.loadRecipes();
        MixerRecipePool.loadRecipes();
        QFTRecipePool.loadRecipes();
        NanoForgeRecipePool.loadRecipes();
        FluidHeaterRecipePool.loadRecipes();
        FusionReactorRecipePool.loadRecipes();
        SpaceAssemblerRecipePool.loadRecipes();
        TCRecipePool.loadRecipes();
        PLAN.run(Phase.THAUMCRAFT_RECIPES);
        FluidSolidifierRecipePool.loadRecipes();
        NACRecipePool.loadRecipes();
        DragonBloodRecipe.loadRecipes();
        DTPFRecipePool.loadRecipes();
        // TST Recipe Map
        if (GT_TileEntity_IntensifyChemicalDistorter.isEnabled()) IntensifyChemicalDistorterRecipePool.loadRecipes();
        if (GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster.isEnabled())
            PreciseHighEnergyPhotonicQuantumMasterRecipePool.loadRecipes();
        CrystallineInfinitierRecipePool.loadRecipes();
        DSPRecipePool.loadRecipes();
        MegaUniversalSpaceStationRecipePool.loadRecipes();
        StellarMaterialSiphonRecipePool.loadRecipes();
        AssemblyLineWithoutResearchRecipePool.loadRecipes();
        BOTRecipePool.loadRecipes();
        if (TST_BallLightning.isEnabled()) StarKernelForgeRecipePool.loadRecipes();
        if (GTCM_ElvenWorkshop.isEnabled()) {
            ElvenWorkshopRecipePool.loadRecipes();
            RuneEngraverRecipePool.loadRecipes();
        }
        if (TST_LargeIndustrialCokingFactory.isEnabled()) CokingFactoryRecipePool.loadRecipes();
        StellarForgeRecipePool.loadRecipes();
        if (TST_HyperSpacetimeTransformer.isEnabled()) HyperSpacetimeTransformerRecipePool.loadRecipes();
        if (TST_EcoSphereSimulator.isEnabled()) {
            AquaticZoneSimulatorFakeRecipe.loadRecipes();
            ArtificialGreenHouseFakeRecipe.loadRecipes();
        }
        NeutronActivatorWithEURecipePool.loadRecipes();
        if (MM_MassFabricatorGenesis.isEnabled()) MassFabricatorGenesisRecipePool.loadRecipes();
        if (TST_MicroSpaceTimeFabricatorio.isEnabled()) MicroSpaceTimeFabricatorioRecipePool.loadRecipes();
        if (TST_BloodyHell.isEnabled()) BloodyHellRecipePool.loadRecipes();
        if (TST_MegaStoneBreaker.isEnabled()) MegaStoneBreakerRecipePool.loadRecipes();
        if (TstConfig.thaumcraft().industrialAlchemyTower.enabled) IndustrialAlchemyTowerRecipePool.loadRecipes();
        if (TST_HyperThermalConvector.isEnabled()) RapidHeatExchangeRecipePool.loadRecipes();
        if (TST_DeployedNanoCore.isEnabled()) DeployedNanoCoreRecipePool.loadRecipes();
        SimpleFurnaceFuelPool.loadRecipes();
        TCResearches.register();
        PLAN.run(Phase.THAUMCRAFT_RESEARCH);
        if (TstConfig.thaumcraft().skypiercerTower.enabled) CrystalEssentiaRecipePool.loadRecipes();
        if (TST_MegaSolarPanelFactory.isEnabled()) MegaSolarPanelFactoryRecipePool.loadRecipes();

        StaticMiscs.init();
        if (GT_TileEntity_MegaBrickedBlastFurnace.isEnabled()) GT_TileEntity_MegaBrickedBlastFurnace.initStatics();

        if (TST_OreProcessingFactory.isEnabled()) OP_Logic.initialize();

        if (TST_MegaCraftingCenter.areRecipesEnabled()) {
            new ExtremeCraftRecipeHandler().initECRecipe();
        }

        CropsMutationRecipes.loadRecipes();

        if (MM_BottledChaos.isEnabled()) BottledChaosRecipeRegistration.registerRecipes();

    }

    public static void loadRecipesPostInit() {
        IntensifyChemicalDistorterRecipePool.loadRecipePostInit();
    }

    public static boolean hasLoadedRecipesServerStarted = false;

    public static void loadRecipesServerStarted() {
        if (hasLoadedRecipesServerStarted) {
            TwistSpaceTechnology.LOG.info("Has loaded recipes server started.");
            return;
        }
        hasLoadedRecipesServerStarted = true;

        if (TST_AdvCircuitAssemblyLine.isEnabled()) CircuitAssemblyLineWithoutImprintRecipePool.loadRecipes();
        StellarForgeRecipePool.loadOnServerStarted();
        if (MM_BottledChaos.isEnabled()) BottledChaosRecipeRegistration.resolveLateSources();
        if (TST_EcoSphereSimulator.isEnabled()) TreeGrowthSimulatorWithoutToolFakeRecipe.loadRecipes();
        if (GT_TileEntity_MiracleTop.isEnabled()) MiracleTopRecipePool.loadRecipes();
        if (TstConfig.thaumcraft().industrialMagicMatrix.enabled) {
            new IndustrialMagicMatrixRecipePool().loadRecipes();
        }
        if (TST_EcoSphereSimulator.isEnabled() && Mods.MobsInfo.isModLoaded())
            DirectedMobClonerRecipeCache.registerFakeRecipes();
    }

    public static void loadRecipemixin() {}
}
