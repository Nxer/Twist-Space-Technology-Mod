package com.Nxer.TwistSpaceTechnology.loader;

import static com.Nxer.TwistSpaceTechnology.loader.FeatureRegistration.PLAN;

import com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology;
import com.Nxer.TwistSpaceTechnology.common.machine.EcoSphere.Mode.Handler.DirectedMobClonerRecipeCache;
import com.Nxer.TwistSpaceTechnology.common.material.BECCondensates;
import com.Nxer.TwistSpaceTechnology.common.recipeMap.GTCMRecipe;
import com.Nxer.TwistSpaceTechnology.config.system.SystemConfig;
import com.Nxer.TwistSpaceTechnology.loader.RegistrationPlan.Phase;
import com.Nxer.TwistSpaceTechnology.recipe.commonRecipe.ShapedCraftRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.commonRecipe.SimpleFurnaceFuelPool;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.CardiganRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.CosmicProcessorCircuitRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.EnergySustainmentMatrixRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.InfiniteFluidStorageCellRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.LapotronChipRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.LaserMeteorMinerComponentRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.MiracleTopComponentRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.MolecularCasingRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.MultiUseCoreRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.ParallelismCasingRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.PhotonControllerUpgradeRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.SingleBlockRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.SingleItemRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item.StabilisationFieldGeneratorRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.machine.BottledChaosCraftingRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.machine.EnergyTransmissionRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.machine.MachineHatchRecipes;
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
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.AlloyBlastSmelterRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.AssemblerRecipePool;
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
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.MassFabricatorRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.MixerRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.NACRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.NanoForgeRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.QFTRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.original.SpaceAssemblerRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.processingLineRecipe.DragonBloodRecipe;
import com.Nxer.TwistSpaceTechnology.recipe.processingLineRecipe.LanthanidesRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.specialRecipes.CropsMutationRecipes;
import com.Nxer.TwistSpaceTechnology.recipe.tempRecipe.SoulFragmentRecipes;
import com.Nxer.TwistSpaceTechnology.system.ExtremeCrafting.ExtremeCraftRecipeHandler;
import com.Nxer.TwistSpaceTechnology.system.OreProcess.logic.OP_Logic;
import com.Nxer.TwistSpaceTechnology.system.Thaumcraft.TCRecipePool;
import com.Nxer.TwistSpaceTechnology.system.Thaumcraft.TCResearches;

import gregtech.api.enums.Mods;

public class RecipeLoader {

    public static void loadRecipes() {

        BECCondensates.loadRecipes();

        // Item Recipes
        SingleItemRecipes.loadRecipes();
        InfiniteFluidStorageCellRecipes.loadRecipes();
        SingleBlockRecipes.loadRecipes();
        MolecularCasingRecipes.loadRecipes();
        PhotonControllerUpgradeRecipes.loadRecipes();
        ParallelismCasingRecipes.loadRecipes();
        MultiUseCoreRecipes.loadRecipes();
        LaserMeteorMinerComponentRecipes.loadRecipes();
        MiracleTopComponentRecipes.loadRecipes();
        CosmicProcessorCircuitRecipes.loadRecipes();
        LapotronChipRecipes.loadRecipes();
        StabilisationFieldGeneratorRecipes.loadRecipes();
        EnergySustainmentMatrixRecipes.loadRecipes();

        // Hatches and energy transmission
        TSTBufferedEnergyHatchRecipes.loadRecipes();
        ModularHatchesRecipes.loadRecipes();
        TSTSolidifierHatchRecipes.loadRecipes();
        MachineHatchRecipes.loadRecipes();
        EnergyTransmissionRecipes.loadRecipes();

        // Controllers
        SingleMachineRecipes.loadRecipes();
        BottledChaosCraftingRecipes.loadRecipes();

        PLAN.run(Phase.CRAFTING);
        CardiganRecipes.loadRecipes();
        PLAN.run(Phase.TRANSITIONS);
        SoulFragmentRecipes.loadRecipes();

        // Original GTNH RecipeMap
        AlloyBlastSmelterRecipePool.loadRecipes();
        AssemblerRecipePool.loadRecipes();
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
        IntensifyChemicalDistorterRecipePool.loadRecipes();
        PreciseHighEnergyPhotonicQuantumMasterRecipePool.loadRecipes();
        CrystallineInfinitierRecipePool.loadRecipes();
        DSPRecipePool.loadRecipes();
        if (SystemConfig.SPACE_STATION) {
            MegaUniversalSpaceStationRecipePool.loadRecipes();
            StellarMaterialSiphonRecipePool.loadRecipes();
        }
        AssemblyLineWithoutResearchRecipePool.loadRecipes();
        BOTRecipePool.loadRecipes();
        StarKernelForgeRecipePool.loadRecipes();
        ElvenWorkshopRecipePool.loadRecipes();
        RuneEngraverRecipePool.loadRecipes();
        CokingFactoryRecipePool.loadRecipes();
        StellarForgeRecipePool.loadRecipes();
        HyperSpacetimeTransformerRecipePool.loadRecipes();
        AquaticZoneSimulatorFakeRecipe.loadRecipes();
        ArtificialGreenHouseFakeRecipe.loadRecipes();
        NeutronActivatorWithEURecipePool.loadRecipes();
        MassFabricatorGenesisRecipePool.loadRecipes();
        MicroSpaceTimeFabricatorioRecipePool.loadRecipes();
        BloodyHellRecipePool.loadRecipes();
        MegaStoneBreakerRecipePool.loadRecipes();
        IndustrialAlchemyTowerRecipePool.loadRecipes();
        RapidHeatExchangeRecipePool.loadRecipes();
        DeployedNanoCoreRecipePool.loadRecipes();
        SimpleFurnaceFuelPool.loadRecipes();
        TCResearches.register();
        PLAN.run(Phase.THAUMCRAFT_RESEARCH);
        CrystalEssentiaRecipePool.loadRecipes();
        MegaSolarPanelFactoryRecipePool.loadRecipes();

        LazyStaticsInitLoader.initStaticsOnRecipeLoad();

        OP_Logic.initialize();

        new ExtremeCraftRecipeHandler().initECRecipe();

        CropsMutationRecipes.loadRecipes();

        BottledChaosRecipeRegistration.registerRecipes();

    }

    public static void loadRecipesPostInit() {
        MassFabricatorRecipePool.loadRecipes();
        GTCMRecipe.initStatics();
    }

    public static boolean hasLoadedRecipesServerStarted = false;

    public static void loadRecipesServerStarted() {
        if (hasLoadedRecipesServerStarted) {
            TwistSpaceTechnology.LOG.info("Has loaded recipes server started.");
            return;
        }
        hasLoadedRecipesServerStarted = true;

        CircuitAssemblyLineWithoutImprintRecipePool.loadRecipes();
        StellarForgeRecipePool.loadOnServerStarted();
        BottledChaosRecipeRegistration.resolveLateSources();
        TreeGrowthSimulatorWithoutToolFakeRecipe.loadRecipes();
        MiracleTopRecipePool.loadRecipes();
        new IndustrialMagicMatrixRecipePool().loadRecipes();
        if (Mods.MobsInfo.isModLoaded()) DirectedMobClonerRecipeCache.registerFakeRecipes();
    }

    public static void loadRecipemixin() {}
}
