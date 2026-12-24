package com.Nxer.TwistSpaceTechnology.loader;

import static com.Nxer.TwistSpaceTechnology.config.TstConfig.isEnabled;

import net.minecraft.entity.EntityList;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.common.machine.GTCM_CrystallineInfinitier;
import com.Nxer.TwistSpaceTechnology.common.machine.GTCM_ElvenWorkshop;
import com.Nxer.TwistSpaceTechnology.common.machine.GTCM_ElvenWorkshopLegacy;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_HolySeparator;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_IndustrialMagicMatrix;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_IntensifyChemicalDistorter;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MagneticDomainConstructor;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MagneticDrivePressureFormer;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MagneticMixer;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MegaBrickedBlastFurnace;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MiracleTop;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MoleculeDeconstructor;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_PhysicalFormSwitcher;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_Silksong;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_SpaceScaler;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.GTCM_LightningSpire;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.GT_TileEntity_MegaEggGenerator;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.TST_LargeSolarBoiler;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.TST_MegaNqReactor;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.TST_SteamBasicGenerator;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.TST_UniversalGenerator;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_AdvCircuitAssemblyLine;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_AdvancedMegaOilCracker;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BallLightning;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BeeEngineer;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BigBroArray;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BiosphereIII;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BloodyHell;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_CleanRoom;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_Computer;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_CoreDeviceOfHumanPowerGenerationFacility;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_DeployedNanoCore;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_EcoSphereSimulator;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_EyeOfWood;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_GiantVacuumDryingFurnace;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_HephaestusAtelier;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_HyperSpacetimeTransformer;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_HyperThermalConvector;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IncompactCyclotron;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IndistinctTentacle;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IndustrialAlchemyTower;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IndustrialMagnetarSeparator;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_InfusionMaterialDispenser;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IntegratedAssemblyMatrix;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_LargeCanner;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_LargeIndustrialCokingFactory;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_LargeSteamAlloySmelter;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_LargeSteamForgeHammer;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_LaserMeteorMiner;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_ManufacturingCenter;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaCraftingCenter;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaDigester;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaMacerator;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaSolarPanelFactory;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaStoneBreaker;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MicroSpaceTimeFabricatorio;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MiracleDoor;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_NetherInterface;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_PrimordialDisjunctus;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_ProcessingArray;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_Scavenger;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SkypiercerTower;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SpaceApiary;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_StarThatNeverWas;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_StarThatNeverWasLegacy;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_StarcoreMiner;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SuperWaterPurifier;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SwelegfyrBlastFurnace;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SwelegfyrBlastFurnaceLegacy;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_ThermalEnergyDevourer;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_VacuumFilterExtractor;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_Hatch_BufferedEnergyHatch;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_Hatch_InfiniteWirelessDynamoHatch;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_Hatch_InfiniteWirelessMulti;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_Hatch_RackComputationMonitor;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_Hatch_WirelessData_input;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_Hatch_WirelessData_output;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_MetaTileEntity_Hatch_Air;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_MetaTileEntity_Hatch_DualInput;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_MetaTileEntity_Hatch_Solidify;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_MetaTileEntity_Hatch_UncertaintyDebug;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_MetaTileEntity_Pipe_EnergySmart;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_MetaTileEntity_Pipe_EnergySmart_Focusing;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_AEStorageCellInputBus;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_AEStorageCellInputHatch;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_BloodOrbHatch;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_BottledChaosRecipeTokenHatch;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_CircuitImprintHatch;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_EcoSphereInputInterfaceHatch;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_EcoSphereUpgradeInterfaceHatch;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_ManaHatch;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_PatternAccessHatch;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_BottledChaos;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_DimensionallyTranscendentMatterPlasmaForgePrototypeMK2;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_IndistinctTentaclePrototypeMK2;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_LargeNeutronOscillator;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_MassFabricatorGenesis;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.ExecutionCores.AdvExecutionCore;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.ExecutionCores.ExecutionCore;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.ExecutionCores.PerfectExecutionCore;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.OverclockControllers.StaticOverclockController;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.ParallelControllers.DynamicParallelController;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.ParallelControllers.StaticParallelController;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.PowerConsumptionControllers.StaticPowerConsumptionController;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.SpeedConstrollers.DynamicSpeedController;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.SpeedConstrollers.StaticSpeedController;
import com.Nxer.TwistSpaceTechnology.common.ship.Ship;
import com.Nxer.TwistSpaceTechnology.config.Config;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.system.CircuitConverter.machines.TST_CircuitConverter;
import com.Nxer.TwistSpaceTechnology.system.Disassembler.TST_Disassembler;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_ArtificialStar;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_DSPLauncher;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_DSPReceiver;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_StrangeMatterAggregator;
import com.Nxer.TwistSpaceTechnology.system.OreProcess.machines.TST_OreProcessingFactory;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;

// spotless:off
public final class MachineLoader {

    // meta id 19029 has been assigned for AstralComputingArray
    // NuclearReactor = new TST_NuclearReactor(19029, "nucleareactor", "nuclear reactor").getStackForm(1);
    // GTCMItemList.NuclearReactor.set(IndistinctTentacle); // emm 应该是之前测试IndistinctTentacle用的

    public static void loadMachines() {
        var controllers = TstConfig.machines().controllers;

        if (Config.activateMegaSpaceStation) EntityList.addMapping(Ship.class, "Ship", 114);

        // test
        // new Test_ModularizedMachine(19000, "TestMachine", "TestMachine");

        // region multi Machine controller

        if (isEnabled(GT_TileEntity_IntensifyChemicalDistorter.class)) {
            GTCMItemList.IntensifyChemicalDistorter.set(new GT_TileEntity_IntensifyChemicalDistorter(19001));
        }
        if (isEnabled(GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster.class)) {
            GTCMItemList.PreciseHighEnergyPhotonicQuantumMaster.set(new GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster(19002));
        }
        if (isEnabled(GT_TileEntity_MiracleTop.class)) {
            GTCMItemList.MiracleTop.set(new GT_TileEntity_MiracleTop(19003));
        }
        if (isEnabled(GT_TileEntity_MagneticDrivePressureFormer.class)) {
            GTCMItemList.MagneticDrivePressureFormer.set(new GT_TileEntity_MagneticDrivePressureFormer(19004));
        }
        if (isEnabled(GT_TileEntity_PhysicalFormSwitcher.class)) {
            GTCMItemList.PhysicalFormSwitcher.set(new GT_TileEntity_PhysicalFormSwitcher(19005));
        }
        if (isEnabled(GT_TileEntity_MagneticMixer.class)) {
            GTCMItemList.MagneticMixer.set(new GT_TileEntity_MagneticMixer(19006));
        }
        if (isEnabled(GT_TileEntity_MagneticDomainConstructor.class)) {
            GTCMItemList.MagneticDomainConstructor.set(new GT_TileEntity_MagneticDomainConstructor(19007));
        }
        if (isEnabled(GT_TileEntity_Silksong.class)) {
            GTCMItemList.Silksong.set(new GT_TileEntity_Silksong(19008));
        }
        if (isEnabled(GT_TileEntity_HolySeparator.class)) {
            GTCMItemList.HolySeparator.set(new GT_TileEntity_HolySeparator(19009));
        }
        if (isEnabled(GT_TileEntity_SpaceScaler.class)) {
            GTCMItemList.SpaceScaler.set(new GT_TileEntity_SpaceScaler(19010));
        }
        if (isEnabled(GT_TileEntity_MoleculeDeconstructor.class)) {
            GTCMItemList.MoleculeDeconstructor.set(new GT_TileEntity_MoleculeDeconstructor(19011));
        }
        if (isEnabled(GTCM_CrystallineInfinitier.class)) {
            GTCMItemList.CrystallineInfinitier.set(new GTCM_CrystallineInfinitier(19012));
        }

        if (isEnabled(TST_DSPLauncher.class)) {
            GTCMItemList.DSPLauncher.set(new TST_DSPLauncher(19013));
        }

        if (isEnabled(TST_DSPReceiver.class)) {
            GTCMItemList.DSPReceiver.set(new TST_DSPReceiver(19014));
        }

        if (isEnabled(TST_ArtificialStar.class)) {
            GTCMItemList.ArtificialStar.set(new TST_ArtificialStar(19015));
        }

        if (isEnabled(TST_MiracleDoor.class)) {
            GTCMItemList.MiracleDoor.set(new TST_MiracleDoor(19016));
        }

        if (isEnabled(TST_OreProcessingFactory.class)) {
            GTCMItemList.OreProcessingFactory.set(new TST_OreProcessingFactory(19017));
        }

        // #tr tst.machine.MegaUniversalSpaceStation.name
        // # Mega Universal Space Station
        // #zh_CN {\RED}寰 {\AQUA}宇 {\GOLD}空 {\BLUE}间 {\DARK_GRAY}站

        if (isEnabled(GTCM_ElvenWorkshop.class)) {
            GTCMItemList.ElvenWorkshop.set(new GTCM_ElvenWorkshop(19018));
            // TODO: Remove the transitional controller (19500) in the next version.
            GTCMItemList.ElvenWorkshopLegacy.set(new GTCM_ElvenWorkshopLegacy(19500));
        }

        if (isEnabled(TST_HyperSpacetimeTransformer.class)) {
            GTCMItemList.HyperSpacetimeTransformer.set(new TST_HyperSpacetimeTransformer(19019));
        }

        if (isEnabled(TST_CircuitConverter.class)) {
            GTCMItemList.CircuitConverter.set(new TST_CircuitConverter(19020));
        }

        if (isEnabled(TST_LargeIndustrialCokingFactory.class)) {
            GTCMItemList.LargeIndustrialCokingFactory.set(new TST_LargeIndustrialCokingFactory(19021));
        }

        if (isEnabled(GT_TileEntity_MegaBrickedBlastFurnace.class)) {
            GTCMItemList.MegaBrickedBlastFurnace.set(new GT_TileEntity_MegaBrickedBlastFurnace(19022));
        }

        if (isEnabled(TST_Scavenger.class)) {
            GTCMItemList.Scavenger.set(new TST_Scavenger(19023));
        }
        if (isEnabled(TST_CleanRoom.class)) {
            GTCMItemList.superCleanRoom.set(new TST_CleanRoom(19024));
        }

        if (isEnabled(TST_BiosphereIII.class)) {
            GTCMItemList.BiosphereIII.set(new TST_BiosphereIII(19025));
        }

        if (isEnabled(GT_TileEntity_MegaEggGenerator.class)) {
            GTCMItemList.MegaEggGenerator.set(new GT_TileEntity_MegaEggGenerator(19026));
        }
        if (isEnabled(TST_AdvancedMegaOilCracker.class)) {
            GTCMItemList.AdvancedMegaOilCracker.set(new TST_AdvancedMegaOilCracker(19027));
        }
        if (isEnabled(TST_IndistinctTentacle.class)) {
            GTCMItemList.IndistinctTentacle.set(new TST_IndistinctTentacle(19028));
        }

        if (isEnabled(TST_Computer.class)) {
            GTCMItemList.AstralComputingArray.set(new TST_Computer(19029));
        }

        if (isEnabled(TST_ThermalEnergyDevourer.class)) {
            GTCMItemList.ThermalEnergyDevourer.set(new TST_ThermalEnergyDevourer(19030));
        }
        if (isEnabled(TST_VacuumFilterExtractor.class)) {
            GTCMItemList.VacuumFilterExtractor.set(new TST_VacuumFilterExtractor(19031));
        }

        if (isEnabled(TST_LargeSteamForgeHammer.class)) {
            GTCMItemList.LargeSteamForgeHammer.set(new TST_LargeSteamForgeHammer(19032));
        }

        if (isEnabled(TST_LargeSteamAlloySmelter.class)) {
            GTCMItemList.LargeSteamAlloySmelter.set(new TST_LargeSteamAlloySmelter(19033));
        }

        if (isEnabled(TST_EyeOfWood.class)) {
            GTCMItemList.EyeOfWood.set(new TST_EyeOfWood(19034));
        }
        if (isEnabled(TST_BeeEngineer.class)) {
            GTCMItemList.BeeEngineer.set(new TST_BeeEngineer(19035));
        }
        if (isEnabled(TST_MegaMacerator.class)) {
            GTCMItemList.MegaMacerator.set(new TST_MegaMacerator(19036));
        }
        if (isEnabled(TST_HephaestusAtelier.class)) {
            GTCMItemList.HephaestusAtelier.set(new TST_HephaestusAtelier(19037));
        }

        if (isEnabled(TST_DeployedNanoCore.class)) {
            GTCMItemList.DeployedNanoCore.set(new TST_DeployedNanoCore(19038));
        }

        if (isEnabled(TST_CoreDeviceOfHumanPowerGenerationFacility.class)) {
            GTCMItemList.CoreDeviceOfHumanPowerGenerationFacility.set(new TST_CoreDeviceOfHumanPowerGenerationFacility(19039));
        }

        if (isEnabled(TST_StarcoreMiner.class)) {
            GTCMItemList.StarcoreMiner.set(new TST_StarcoreMiner(19040));
        }

        if (isEnabled(TST_Disassembler.class)) {
            GTCMItemList.Disassembler.set(new TST_Disassembler(19041));
        }

        if (isEnabled(TST_BallLightning.class)) {
            GTCMItemList.BallLightning.set(new TST_BallLightning(19046));
        }

        if (isEnabled(GT_TileEntity_IndustrialMagicMatrix.class)) {
            GTCMItemList.IndustrialMagicMatrix.set(new GT_TileEntity_IndustrialMagicMatrix(19047));
        }

        if (isEnabled(TST_LargeCanner.class)) {
            GTCMItemList.LargeCanner.set(new TST_LargeCanner(19048));
        }

        if (isEnabled(TST_BigBroArray.class)) {
            GTCMItemList.BigBroArray.set(new TST_BigBroArray(19049));
        }

        if (isEnabled(TST_IndustrialMagnetarSeparator.class)) {
            GTCMItemList.IndustrialMagnetarSeparator.set(new TST_IndustrialMagnetarSeparator(19050));
        }

        if (isEnabled(TST_EcoSphereSimulator.class)) {
            GTCMItemList.EcoSphereSimulator.set(new TST_EcoSphereSimulator(19051));

            // #tr tst.machine.EcoSphereInputInterface.name
            // # Eco-Sphere Input Interface
            // #zh_CN 生态圈输入接口
            GTCMItemList.EcoSphereInputInterface.set(
                new TST_EcoSphereInputInterfaceHatch(
                    18849,
                    "NameEcoSphereInputInterface",
                    TSTUtils.tr("tst.machine.EcoSphereInputInterface.name"),
                    10));

            // #tr tst.machine.EcoSphereUpgradeInterface.name
            // # Eco-Sphere Upgrade Interface
            // #zh_CN 生态圈升级接口
            GTCMItemList.EcoSphereUpgradeInterface.set(
                new TST_EcoSphereUpgradeInterfaceHatch(
                    18850,
                    "NameEcoSphereUpgradeInterface",
                    TSTUtils.tr("tst.machine.EcoSphereUpgradeInterface.name"),
                    10));
        }

        if (isEnabled(TST_MegaCraftingCenter.class)) {
            GTCMItemList.ExtremeCraftCenter.set(new TST_MegaCraftingCenter(19052));

            // #tr tst.machine.PatternAccessHatch.name
            // # Pattern Access Hatch
            // #zh_CN 样板访问仓
            GTCMItemList.PatternAccessHatch
                .set(new TST_PatternAccessHatch(18847, "NamePatternAccessHatch", TSTUtils.tr("tst.machine.PatternAccessHatch.name"), 9));
        }

        if (isEnabled(GTCM_LightningSpire.class)) {
            GTCMItemList.LightningSpire.set(new GTCM_LightningSpire(19053));
        }

        if (isEnabled(MM_DimensionallyTranscendentMatterPlasmaForgePrototypeMK2.class)) {
            GTCMItemList.DimensionallyTranscendentMatterPlasmaForgePrototypeMK2.set(new MM_DimensionallyTranscendentMatterPlasmaForgePrototypeMK2(19054));
        }

        if (isEnabled(MM_LargeNeutronOscillator.class)) {
            GTCMItemList.LargeNeutronOscillator.set(new MM_LargeNeutronOscillator(19055));
        }

        if (TST_IndistinctTentacle.isPrototypeEnabled()) {
            GTCMItemList.IndistinctTentaclePrototypeMK2.set(new MM_IndistinctTentaclePrototypeMK2(19056));
        }

        if (isEnabled(MM_MassFabricatorGenesis.class)) {
            GTCMItemList.MassFabricatorGenesis.set(new MM_MassFabricatorGenesis(19057));
        }

        if (isEnabled(TST_IncompactCyclotron.class)) {
            GTCMItemList.IncompactCyclotron.set(new TST_IncompactCyclotron(19058));
        }

        if (isEnabled(TST_StrangeMatterAggregator.class)) {
            GTCMItemList.StrangeMatterAggregator.set(new TST_StrangeMatterAggregator(19059));
        }

        if (isEnabled(TST_MicroSpaceTimeFabricatorio.class)) {
            GTCMItemList.MicroSpaceTimeFabricatorio.set(new TST_MicroSpaceTimeFabricatorio(19060));
        }

        if (isEnabled(TST_BloodyHell.class)) {
            GTCMItemList.BloodyHell.set(new TST_BloodyHell(19061));
            GTCMItemList.BloodOrbHatch.set(new TST_BloodOrbHatch(18846));
        }

        if (isEnabled(TST_MegaStoneBreaker.class)) {
            GTCMItemList.MegaStoneBreaker.set(new TST_MegaStoneBreaker(19062));
        }

        if (isEnabled(TST_ManufacturingCenter.class)) {
            GTCMItemList.ManufacturingCenter.set(new TST_ManufacturingCenter(19063));
        }

        if (isEnabled(TST_IndustrialAlchemyTower.class)) {
            GTCMItemList.IndustrialAlchemyTower.set(new TST_IndustrialAlchemyTower(19064));
        }

        if (isEnabled(TST_GiantVacuumDryingFurnace.class)) {
            GTCMItemList.GiantVacuumDryingFurnace.set(new TST_GiantVacuumDryingFurnace(19065));
        }

        if (isEnabled(TST_ProcessingArray.class)) {
            GTCMItemList.ProcessingArray.set(new TST_ProcessingArray(19066));
        }

        if (isEnabled(TST_AdvCircuitAssemblyLine.class)) {
            GTCMItemList.AdvCircuitAssemblyLine.set(new TST_AdvCircuitAssemblyLine(19067));
        }

        if (isEnabled(TST_SwelegfyrBlastFurnace.class)) {
            GTCMItemList.SwelegfyrBlastFurnace.set(new TST_SwelegfyrBlastFurnace(19068));
            // TODO: Remove the transitional controller (19298) in the next version.
            GTCMItemList.SwelegfyrBlastFurnaceLegacy.set(new TST_SwelegfyrBlastFurnaceLegacy(19298));
        }

        if (isEnabled(TST_HyperThermalConvector.class)) {
            GTCMItemList.HyperThermalConvector.set(new TST_HyperThermalConvector(19069));
        }

        if (isEnabled(TST_PrimordialDisjunctus.class)) {
            GTCMItemList.PrimordialDisjunctus.set(new TST_PrimordialDisjunctus(19070));
        }

        if (isEnabled(TST_SkypiercerTower.class)) {
            GTCMItemList.SkypiercerTower.set(new TST_SkypiercerTower(19071));
        }

        if (isEnabled(TST_LaserMeteorMiner.class)) {
            GTCMItemList.MeteorMiner.set(new TST_LaserMeteorMiner(19072));
        }

        if (isEnabled(TST_StarThatNeverWas.class)) {
            GTCMItemList.StarThatNeverWas.set(new TST_StarThatNeverWas(19084));
            // TODO: Remove the transitional controller (19804) in the next version.
            GTCMItemList.StarThatNeverWasLegacy.set(new TST_StarThatNeverWasLegacy(19804));
        }

        if (isEnabled(TST_SteamBasicGenerator.class)) {
            GTCMItemList.SteamBasicGenerator.set(new TST_SteamBasicGenerator(19073));
        }

        if (isEnabled(TST_UniversalGenerator.class)) {
            GTCMItemList.UniversalGenerator.set(new TST_UniversalGenerator(19074));
        }

        if (isEnabled(TST_InfusionMaterialDispenser.class)) {
            GTCMItemList.InfusionMaterialDispenser.set(new TST_InfusionMaterialDispenser(19075));
        }

        if (isEnabled(TST_LargeSolarBoiler.class)) {
            GTCMItemList.LargeSolarBoiler.set(new TST_LargeSolarBoiler(19076));
        }

        if (isEnabled(TST_NetherInterface.class)) {
            GTCMItemList.NetherInterface.set(new TST_NetherInterface(19077));
        }

        if (isEnabled(TST_SuperWaterPurifier.class)) {
            GTCMItemList.SuperWaterPurifier.set(new TST_SuperWaterPurifier(19078));
        }

        if (isEnabled(TST_IntegratedAssemblyMatrix.class)) {
            GTCMItemList.IntegratedAssemblyMatrix.set(new TST_IntegratedAssemblyMatrix(19079));
        }

        if (isEnabled(TST_MegaSolarPanelFactory.class)) {
            GTCMItemList.MegaSolarPanelFactory.set(new TST_MegaSolarPanelFactory(19080));
        }

        if (isEnabled(TST_MegaNqReactor.class)) {
            GTCMItemList.MegaNqReactor.set(new TST_MegaNqReactor(19081));
        }

        if (isEnabled(MM_BottledChaos.class)) {
            GTCMItemList.BottledChaos.set(new MM_BottledChaos(19082));
        }

        if (isEnabled(TST_MegaDigester.class)) {
            GTCMItemList.MegaDigester.set(new TST_MegaDigester(19083));
        }

        // endregion

        // region Single block Machine

        GTCMItemList.InfiniteAirHatch.set(new GT_MetaTileEntity_Hatch_Air(18999));

        // #tr tst.machine.InfiniteWirelessDynamoHatch.name
        // # Infinite Wireless Dynamo Hatch
        // #zh_CN 无限无线动力仓
        GTCMItemList.InfiniteWirelessDynamoHatch.set(
            new GT_Hatch_InfiniteWirelessDynamoHatch(
                18998,
                "NameInfiniteWirelessDynamoHatch",
                TSTUtils.tr("tst.machine.InfiniteWirelessDynamoHatch.name"),
                14));

        // #tr tst.machine.ManaHatch.name
        // # Mana Hatch
        // #zh_CN Mana Hatch
        GTCMItemList.ManaHatch.set(new TST_ManaHatch(18979, "NameManaHatch", TSTUtils.tr("tst.machine.ManaHatch.name"), 9));

        GTCMItemList.AEStorageCellInputBus.set(new TST_AEStorageCellInputBus(18851));
        GTCMItemList.AEStorageCellInputHatch.set(new TST_AEStorageCellInputHatch(18852));

        // region Dual Input Buffer
        // #tr tst.machine.DualInputBuffer.tier.iv.name
        // # Dual Input Buffer (IV)
        // #zh_CN 输入总成 (IV)
        GTCMItemList.DualInputBuffer_IV.set(
            new GT_MetaTileEntity_Hatch_DualInput(
                18980,
                "NameDualInputBuffer_IV",
                TSTUtils.tr("tst.machine.DualInputBuffer.tier.iv.name"),
                5));

        // #tr tst.machine.DualInputBuffer.tier.luv.name
        // # Dual Input Buffer (LuV)
        // #zh_CN 输入总成 (LuV)
        GTCMItemList.DualInputBuffer_LuV.set(
            new GT_MetaTileEntity_Hatch_DualInput(
                18981,
                "NameDualInputBuffer_LuV",
                TSTUtils.tr("tst.machine.DualInputBuffer.tier.luv.name"),
                6));

        // #tr tst.machine.DualInputBuffer.tier.zpm.name
        // # Dual Input Buffer (ZPM)
        // #zh_CN 输入总成 (ZPM)
        GTCMItemList.DualInputBuffer_ZPM.set(
            new GT_MetaTileEntity_Hatch_DualInput(
                18982,
                "NameDualInputBuffer_ZPM",
                TSTUtils.tr("tst.machine.DualInputBuffer.tier.zpm.name"),
                7));

        // #tr tst.machine.DualInputBuffer.tier.uv.name
        // # Dual Input Buffer (UV)
        // #zh_CN 输入总成 (UV)
        GTCMItemList.DualInputBuffer_UV.set(
            new GT_MetaTileEntity_Hatch_DualInput(
                18983,
                "NameDualInputBuffer_UV",
                TSTUtils.tr("tst.machine.DualInputBuffer.tier.uv.name"),
                8));

        // region buffered energy hatch

        // #tr tst.machine.BufferedEnergyHatch.tier.lv.name
        // # Buffered Energy Hatch LV
        // #zh_CN 缓存能源仓LV

        // #tr tst.machine.BufferedEnergyHatch.tier.mv.name
        // # Buffered Energy Hatch MV
        // #zh_CN 缓存能源仓MV

        // #tr tst.machine.BufferedEnergyHatch.tier.hv.name
        // # Buffered Energy Hatch HV
        // #zh_CN 缓存能源仓HV

        // #tr tst.machine.BufferedEnergyHatch.tier.ev.name
        // # Buffered Energy Hatch EV
        // #zh_CN 缓存能源仓EV

        // #tr tst.machine.BufferedEnergyHatch.tier.iv.name
        // # Buffered Energy Hatch IV
        // #zh_CN 缓存能源仓IV

        // #tr tst.machine.BufferedEnergyHatch.tier.luv.name
        // # Buffered Energy Hatch LuV
        // #zh_CN 缓存能源仓LuV

        // #tr tst.machine.BufferedEnergyHatch.tier.zpm.name
        // # Buffered Energy Hatch ZPM
        // #zh_CN 缓存能源仓ZPM

        // #tr tst.machine.BufferedEnergyHatch.tier.uv.name
        // # Buffered Energy Hatch UV
        // #zh_CN 缓存能源仓UV

        // #tr tst.machine.BufferedEnergyHatch.tier.uhv.name
        // # Buffered Energy Hatch UHV
        // #zh_CN 缓存能源仓UHV

        // #tr tst.machine.BufferedEnergyHatch.tier.uev.name
        // # Buffered Energy Hatch UEV
        // #zh_CN 缓存能源仓UEV

        // #tr tst.machine.BufferedEnergyHatch.tier.uiv.name
        // # Buffered Energy Hatch UIV
        // #zh_CN 缓存能源仓UIV

        // #tr tst.machine.BufferedEnergyHatch.tier.umv.name
        // # Buffered Energy Hatch UMV
        // #zh_CN 缓存能源仓UMV

        // #tr tst.machine.BufferedEnergyHatch.tier.uxv.name
        // # Buffered Energy Hatch UXV
        // #zh_CN 缓存能源仓UXV

        // #tr tst.machine.BufferedEnergyHatch.tier.max.name
        // # Buffered Energy Hatch MAX
        // #zh_CN 缓存能源仓MAX
        GTCMItemList.BufferedEnergyHatchLV.set(
            new GT_Hatch_BufferedEnergyHatch(
                18984,
                "NameBufferedEnergyHatchLV",
                TSTUtils.tr("tst.machine.BufferedEnergyHatch.tier.lv.name"),
                1,
                16,
                null));
        GTCMItemList.BufferedEnergyHatchMV.set(
            new GT_Hatch_BufferedEnergyHatch(
                18985,
                "NameBufferedEnergyHatchMV",
                TSTUtils.tr("tst.machine.BufferedEnergyHatch.tier.mv.name"),
                2,
                16,
                null));
        GTCMItemList.BufferedEnergyHatchHV.set(
            new GT_Hatch_BufferedEnergyHatch(
                18986,
                "NameBufferedEnergyHatchHV",
                TSTUtils.tr("tst.machine.BufferedEnergyHatch.tier.hv.name"),
                3,
                16,
                null));
        GTCMItemList.BufferedEnergyHatchEV.set(
            new GT_Hatch_BufferedEnergyHatch(
                18987,
                "NameBufferedEnergyHatchEV",
                TSTUtils.tr("tst.machine.BufferedEnergyHatch.tier.ev.name"),
                4,
                16,
                null));
        GTCMItemList.BufferedEnergyHatchIV.set(
            new GT_Hatch_BufferedEnergyHatch(
                18988,
                "NameBufferedEnergyHatchIV",
                TSTUtils.tr("tst.machine.BufferedEnergyHatch.tier.iv.name"),
                5,
                16,
                null));
        GTCMItemList.BufferedEnergyHatchLuV.set(
            new GT_Hatch_BufferedEnergyHatch(
                18989,
                "NameBufferedEnergyHatchLuV",
                TSTUtils.tr("tst.machine.BufferedEnergyHatch.tier.luv.name"),
                6,
                16,
                null));
        GTCMItemList.BufferedEnergyHatchZPM.set(
            new GT_Hatch_BufferedEnergyHatch(
                18990,
                "NameBufferedEnergyHatchZPM",
                TSTUtils.tr("tst.machine.BufferedEnergyHatch.tier.zpm.name"),
                7,
                16,
                null));
        GTCMItemList.BufferedEnergyHatchUV.set(
            new GT_Hatch_BufferedEnergyHatch(
                18991,
                "NameBufferedEnergyHatchUV",
                TSTUtils.tr("tst.machine.BufferedEnergyHatch.tier.uv.name"),
                8,
                16,
                null));
        GTCMItemList.BufferedEnergyHatchUHV.set(
            new GT_Hatch_BufferedEnergyHatch(
                18992,
                "NameBufferedEnergyHatchUHV",
                TSTUtils.tr("tst.machine.BufferedEnergyHatch.tier.uhv.name"),
                9,
                16,
                null));
        GTCMItemList.BufferedEnergyHatchUEV.set(
            new GT_Hatch_BufferedEnergyHatch(
                18993,
                "NameBufferedEnergyHatchUEV",
                TSTUtils.tr("tst.machine.BufferedEnergyHatch.tier.uev.name"),
                10,
                16,
                null));
        GTCMItemList.BufferedEnergyHatchUIV.set(
            new GT_Hatch_BufferedEnergyHatch(
                18994,
                "NameBufferedEnergyHatchUIV",
                TSTUtils.tr("tst.machine.BufferedEnergyHatch.tier.uiv.name"),
                11,
                16,
                null));
        GTCMItemList.BufferedEnergyHatchUMV.set(
            new GT_Hatch_BufferedEnergyHatch(
                18995,
                "NameBufferedEnergyHatchUMV",
                TSTUtils.tr("tst.machine.BufferedEnergyHatch.tier.umv.name"),
                12,
                16,
                null));
        GTCMItemList.BufferedEnergyHatchUXV.set(
            new GT_Hatch_BufferedEnergyHatch(
                18996,
                "NameBufferedEnergyHatchUXV",
                TSTUtils.tr("tst.machine.BufferedEnergyHatch.tier.uxv.name"),
                13,
                16,
                null));
        GTCMItemList.BufferedEnergyHatchMAX.set(
            new GT_Hatch_BufferedEnergyHatch(
                18997,
                "NameBufferedEnergyHatchMAX",
                TSTUtils.tr("tst.machine.BufferedEnergyHatch.tier.max.name"),
                14,
                16,
                null));

        // #tr tst.machine.DebugUncertaintyHatch.name
        // # Debug Uncertainty Hatch
        // #zh_CN Debug未定元解析器
        GTCMItemList.DebugUncertaintyHatch.set(
            new GT_MetaTileEntity_Hatch_UncertaintyDebug(
                18978,
                "NameDebugUncertaintyHatch",
                TSTUtils.tr("tst.machine.DebugUncertaintyHatch.name"),
                12));

        // #tr tst.machine.LaserSmartNode.name
        // # Laser Smart Node
        // #zh_CN 激光智能节点
        GTCMItemList.LaserSmartNode.set(
            new GT_MetaTileEntity_Pipe_EnergySmart(18960, "NameLaserSmartNode", TSTUtils.tr("tst.machine.LaserSmartNode.name")));

        // #tr tst.machine.LaserFocusedSmartNode.name
        // # Laser-Focused Smart Node
        // #zh_CN 激光聚焦智能节点
        GTCMItemList.LaserFocusedSmartNode.set(
            new GT_MetaTileEntity_Pipe_EnergySmart_Focusing(
                18961,
                "NameLaserFocusedSmartNode",
                TSTUtils.tr("tst.machine.LaserFocusedSmartNode.name")));
        // endregion

        if (isEnabled(TST_Computer.class)) {
            // #tr tst.machine.FackRackHatch.name
            // # rack simulation hack
            // #zh_CN 机箱模拟器
            GTCMItemList.FackRackHatch.set(
                new GT_Hatch_RackComputationMonitor(
                    18959,
                    "NameFackRackHatch",
                    TSTUtils.tr("tst.machine.FackRackHatch.name"),
                    12,
                    false));

            // #tr tst.machine.RealRackHatch.name
            // # rack simulation controller hack
            // #zh_CN 机箱控制器
            GTCMItemList.RealRackHatch.set(
                new GT_Hatch_RackComputationMonitor(
                    18958,
                    "NameRealRackHatch",
                    TSTUtils.tr("tst.machine.RealRackHatch.name"),
                    12,
                    true));
        }

        // #tr tst.machine.WirelessDataInputHatch.name
        // # Wireless Optical Slave Connector
        // #zh_CN 无线副光学接口
        GTCMItemList.WirelessDataInputHatch.set(
            new GT_Hatch_WirelessData_input(
                18957,
                "NameWirelessDataInputHatch",
                TSTUtils.tr("tst.machine.WirelessDataInputHatch.name"),
                12));

        // #tr tst.machine.WirelessDataOutputHatch.name
        // # Wireless Optical Master Connector
        // #zh_CN 无线主光学接口
        GTCMItemList.WirelessDataOutputHatch.set(
            new GT_Hatch_WirelessData_output(
                18956,
                "NameWirelessDataOutputHatch",
                TSTUtils.tr("tst.machine.WirelessDataOutputHatch.name"),
                12));

        // #tr tst.machine.LegendaryWirelessEnergyHatch.name
        // # Legendary Wireless Energy Hatch
        // #zh_CN 传奇无线能源仓
        GTCMItemList.LegendaryWirelessEnergyHatch.set(
            new GT_Hatch_InfiniteWirelessMulti(
                18798,
                "NameLegendaryWirelessEnergyHatch",
                TSTUtils.tr("tst.machine.LegendaryWirelessEnergyHatch.name"),
                13,
                536870912));

        // #tr tst.machine.HarmoniousWirelessEnergyHatch.name
        // # Harmonious Wireless Energy Hatch
        // #zh_CN 鸿蒙无线能源仓
        GTCMItemList.HarmoniousWirelessEnergyHatch.set(
            new GT_Hatch_InfiniteWirelessMulti(
                18799,
                "NameHarmoniousWirelessEnergyHatch",
                TSTUtils.tr("tst.machine.HarmoniousWirelessEnergyHatch.name"),
                14,
                2147483647));

        // #tr tst.machine.SolidifyHatch.tier.uhv.name
        // # Solidifier Hatch(UHV)
        // #zh_CN 固化仓(UHV)
        GTCMItemList.SolidifyHatch_UHV.set(
            new GT_MetaTileEntity_Hatch_Solidify(
                18797,
                "NameSolidifyHatchUHV",
                TSTUtils.tr("tst.machine.SolidifyHatch.tier.uhv.name"),
                9));

        // #tr tst.machine.SolidifyHatch.tier.uv.name
        // # Solidifier Hatch(UV)
        // #zh_CN 固化仓(UV)
        GTCMItemList.SolidifyHatch_UV.set(
            new GT_MetaTileEntity_Hatch_Solidify(18796, "NameSolidifyHatchUV", TSTUtils.tr("tst.machine.SolidifyHatch.tier.uv.name"), 8));

        // #tr tst.machine.SolidifyHatch.tier.zpm.name
        // # Solidifier Hatch(ZPM)
        // #zh_CN 固化仓(ZPM)
        GTCMItemList.SolidifyHatch_ZPM.set(
            new GT_MetaTileEntity_Hatch_Solidify(
                18795,
                "NameSolidifyHatchZPM",
                TSTUtils.tr("tst.machine.SolidifyHatch.tier.zpm.name"),
                7));

        // #tr tst.machine.SolidifyHatch.tier.luv.name
        // # Solidifier Hatch(LuV)
        // #zh_CN 固化仓(LuV)
        GTCMItemList.SolidifyHatch_LuV.set(
            new GT_MetaTileEntity_Hatch_Solidify(
                18794,
                "NameSolidifyHatchLuV",
                TSTUtils.tr("tst.machine.SolidifyHatch.tier.luv.name"),
                6));

        // #tr tst.machine.SolidifyHatch.tier.iv.name
        // # Solidifier Hatch(IV)
        // #zh_CN 固化仓(IV)
        GTCMItemList.SolidifyHatch_IV.set(
            new GT_MetaTileEntity_Hatch_Solidify(18793, "NameSolidifyHatchIV", TSTUtils.tr("tst.machine.SolidifyHatch.tier.iv.name"), 5));

        if (isEnabled(TST_AdvCircuitAssemblyLine.class)) {
            // #tr tst.machine.CircuitImprintHatch.tier.2.name
            // # Imprint Circuit Hatch T2
            // #zh_CN 压印电路仓T2
            GTCMItemList.CircuitImprintHatchT2.set(
                new TST_CircuitImprintHatch(
                    18792,
                    "NameCircuitImprintHatchT2",
                    TSTUtils.tr("tst.machine.CircuitImprintHatch.tier.2.name"),
                    8));

            // #tr tst.machine.CircuitImprintHatch.tier.1.name
            // # Imprint Circuit Hatch T1
            // #zh_CN 压印电路仓T1
            GTCMItemList.CircuitImprintHatchT1.set(
                new TST_CircuitImprintHatch(
                    18791,
                    "NameCircuitImprintHatchT1",
                    TSTUtils.tr("tst.machine.CircuitImprintHatch.tier.1.name"),
                    5));
        }

        if (isEnabled(MM_BottledChaos.class)) {
            // #tr tst.machine.BottledChaosRecipeTokenHatch.name
            // # Bottled Chaos Credential Hatch
            // #zh_CN 瓶中混沌凭证仓
            GTCMItemList.BottledChaosRecipeTokenHatch.set(
                new TST_BottledChaosRecipeTokenHatch(
                    18790,
                    "NameBottledChaosRecipeTokenHatch",
                    TSTUtils.tr("tst.machine.BottledChaosRecipeTokenHatch.name"),
                    7));
        }

        // region Modularized Stuff

        if (controllers.enabled) {

            // #tr tst.machine.DynamicParallelController.tier.1.name
            // # Dynamic Parallel Controller Module T1
            // #zh_CN 动态并行控制器模块T1
            GTCMItemList.DynamicParallelControllerT1.set(
                new DynamicParallelController(
                    18800,
                    "NameDynamicParallelControllerT1",
                    TSTUtils.tr("tst.machine.DynamicParallelController.tier.1.name"),
                    7,
                    controllers.parallel(0)));

            // #tr tst.machine.DynamicParallelController.tier.2.name
            // # Dynamic Parallel Controller Module T2
            // #zh_CN 动态并行控制器模块T2
            GTCMItemList.DynamicParallelControllerT2.set(
                new DynamicParallelController(
                    18801,
                    "NameDynamicParallelControllerT2",
                    TSTUtils.tr("tst.machine.DynamicParallelController.tier.2.name"),
                    8,
                    controllers.parallel(1)));

            // #tr tst.machine.DynamicParallelController.tier.3.name
            // # Dynamic Parallel Controller Module T3
            // #zh_CN 动态并行控制器模块T3
            GTCMItemList.DynamicParallelControllerT3.set(
                new DynamicParallelController(
                    18802,
                    "NameDynamicParallelControllerT3",
                    TSTUtils.tr("tst.machine.DynamicParallelController.tier.3.name"),
                    9,
                    controllers.parallel(2)));

            // #tr tst.machine.DynamicParallelController.tier.4.name
            // # Dynamic Parallel Controller Module T4
            // #zh_CN 动态并行控制器模块T4
            GTCMItemList.DynamicParallelControllerT4.set(
                new DynamicParallelController(
                    18803,
                    "NameDynamicParallelControllerT4",
                    TSTUtils.tr("tst.machine.DynamicParallelController.tier.4.name"),
                    10,
                    controllers.parallel(3)));

            // #tr tst.machine.DynamicParallelController.tier.5.name
            // # Dynamic Parallel Controller Module T5
            // #zh_CN 动态并行控制器模块T5
            GTCMItemList.DynamicParallelControllerT5.set(
                new DynamicParallelController(
                    18804,
                    "NameDynamicParallelControllerT5",
                    TSTUtils.tr("tst.machine.DynamicParallelController.tier.5.name"),
                    11,
                    controllers.parallel(4)));

            // #tr tst.machine.DynamicParallelController.tier.6.name
            // # Dynamic Parallel Controller Module T6
            // #zh_CN 动态并行控制器模块T6
            GTCMItemList.DynamicParallelControllerT6.set(
                new DynamicParallelController(
                    18805,
                    "NameDynamicParallelControllerT6",
                    TSTUtils.tr("tst.machine.DynamicParallelController.tier.6.name"),
                    12,
                    controllers.parallel(5)));

            // #tr tst.machine.DynamicParallelController.tier.7.name
            // # Dynamic Parallel Controller Module T7
            // #zh_CN 动态并行控制器模块T7
            GTCMItemList.DynamicParallelControllerT7.set(
                new DynamicParallelController(
                    18806,
                    "NameDynamicParallelControllerT7",
                    TSTUtils.tr("tst.machine.DynamicParallelController.tier.7.name"),
                    13,
                    controllers.parallel(6)));

            // #tr tst.machine.DynamicParallelController.tier.8.name
            // # Dynamic Parallel Controller Module T8
            // #zh_CN 动态并行控制器模块T8
            GTCMItemList.DynamicParallelControllerT8.set(
                new DynamicParallelController(
                    18807,
                    "NameDynamicParallelControllerT8",
                    TSTUtils.tr("tst.machine.DynamicParallelController.tier.8.name"),
                    14,
                    controllers.parallel(7)));

            // #tr tst.machine.StaticParallelController.tier.1.name
            // # Static Parallel Controller Module T1
            // #zh_CN 静态并行控制器模块T1
            GTCMItemList.StaticParallelControllerT1.set(
                new StaticParallelController(
                    18808,
                    "NameStaticParallelControllerT1",
                    TSTUtils.tr("tst.machine.StaticParallelController.tier.1.name"),
                    7,
                    controllers.parallel(0)));

            // #tr tst.machine.StaticParallelController.tier.2.name
            // # Static Parallel Controller Module T2
            // #zh_CN 静态并行控制器模块T2
            GTCMItemList.StaticParallelControllerT2.set(
                new StaticParallelController(
                    18809,
                    "NameStaticParallelControllerT2",
                    TSTUtils.tr("tst.machine.StaticParallelController.tier.2.name"),
                    8,
                    controllers.parallel(1)));

            // #tr tst.machine.StaticParallelController.tier.3.name
            // # Static Parallel Controller Module T3
            // #zh_CN 静态并行控制器模块T3
            GTCMItemList.StaticParallelControllerT3.set(
                new StaticParallelController(
                    18810,
                    "NameStaticParallelControllerT3",
                    TSTUtils.tr("tst.machine.StaticParallelController.tier.3.name"),
                    9,
                    controllers.parallel(2)));

            // #tr tst.machine.StaticParallelController.tier.4.name
            // # Static Parallel Controller Module T4
            // #zh_CN 静态并行控制器模块T4
            GTCMItemList.StaticParallelControllerT4.set(
                new StaticParallelController(
                    18811,
                    "NameStaticParallelControllerT4",
                    TSTUtils.tr("tst.machine.StaticParallelController.tier.4.name"),
                    10,
                    controllers.parallel(3)));

            // #tr tst.machine.StaticParallelController.tier.5.name
            // # Static Parallel Controller Module T5
            // #zh_CN 静态并行控制器模块T5
            GTCMItemList.StaticParallelControllerT5.set(
                new StaticParallelController(
                    18812,
                    "NameStaticParallelControllerT5",
                    TSTUtils.tr("tst.machine.StaticParallelController.tier.5.name"),
                    11,
                    controllers.parallel(4)));

            // #tr tst.machine.StaticParallelController.tier.6.name
            // # Static Parallel Controller Module T6
            // #zh_CN 静态并行控制器模块T6
            GTCMItemList.StaticParallelControllerT6.set(
                new StaticParallelController(
                    18813,
                    "NameStaticParallelControllerT6",
                    TSTUtils.tr("tst.machine.StaticParallelController.tier.6.name"),
                    12,
                    controllers.parallel(5)));

            // #tr tst.machine.StaticParallelController.tier.7.name
            // # Static Parallel Controller Module T7
            // #zh_CN 静态并行控制器模块T7
            GTCMItemList.StaticParallelControllerT7.set(
                new StaticParallelController(
                    18814,
                    "NameStaticParallelControllerT7",
                    TSTUtils.tr("tst.machine.StaticParallelController.tier.7.name"),
                    13,
                    controllers.parallel(6)));

            // #tr tst.machine.StaticParallelController.tier.8.name
            // # Static Parallel Controller Module T8
            // #zh_CN 静态并行控制器模块T8
            GTCMItemList.StaticParallelControllerT8.set(
                new StaticParallelController(
                    18815,
                    "NameStaticParallelControllerT8",
                    TSTUtils.tr("tst.machine.StaticParallelController.tier.8.name"),
                    14,
                    controllers.parallel(7)));

            // #tr tst.machine.DynamicSpeedController.tier.1.name
            // # Dynamic Speed Controller Module T1
            // #zh_CN 动态速度控制器模块T1
            GTCMItemList.DynamicSpeedControllerT1.set(
                new DynamicSpeedController(
                    18816,
                    "NameDynamicSpeedControllerT1",
                    TSTUtils.tr("tst.machine.DynamicSpeedController.tier.1.name"),
                    7,
                    controllers.speed(0)));

            // #tr tst.machine.DynamicSpeedController.tier.2.name
            // # Dynamic Speed Controller Module T2
            // #zh_CN 动态速度控制器模块T2
            GTCMItemList.DynamicSpeedControllerT2.set(
                new DynamicSpeedController(
                    18817,
                    "NameDynamicSpeedControllerT2",
                    TSTUtils.tr("tst.machine.DynamicSpeedController.tier.2.name"),
                    8,
                    controllers.speed(1)));

            // #tr tst.machine.DynamicSpeedController.tier.3.name
            // # Dynamic Speed Controller Module T3
            // #zh_CN 动态速度控制器模块T3
            GTCMItemList.DynamicSpeedControllerT3.set(
                new DynamicSpeedController(
                    18818,
                    "NameDynamicSpeedControllerT3",
                    TSTUtils.tr("tst.machine.DynamicSpeedController.tier.3.name"),
                    9,
                    controllers.speed(2)));

            // #tr tst.machine.DynamicSpeedController.tier.4.name
            // # Dynamic Speed Controller Module T4
            // #zh_CN 动态速度控制器模块T4
            GTCMItemList.DynamicSpeedControllerT4.set(
                new DynamicSpeedController(
                    18819,
                    "NameDynamicSpeedControllerT4",
                    TSTUtils.tr("tst.machine.DynamicSpeedController.tier.4.name"),
                    10,
                    controllers.speed(3)));

            // #tr tst.machine.DynamicSpeedController.tier.5.name
            // # Dynamic Speed Controller Module T5
            // #zh_CN 动态速度控制器模块T5
            GTCMItemList.DynamicSpeedControllerT5.set(
                new DynamicSpeedController(
                    18820,
                    "NameDynamicSpeedControllerT5",
                    TSTUtils.tr("tst.machine.DynamicSpeedController.tier.5.name"),
                    11,
                    controllers.speed(4)));

            // #tr tst.machine.DynamicSpeedController.tier.6.name
            // # Dynamic Speed Controller Module T6
            // #zh_CN 动态速度控制器模块T6
            GTCMItemList.DynamicSpeedControllerT6.set(
                new DynamicSpeedController(
                    18821,
                    "NameDynamicSpeedControllerT6",
                    TSTUtils.tr("tst.machine.DynamicSpeedController.tier.6.name"),
                    12,
                    controllers.speed(5)));

            // #tr tst.machine.DynamicSpeedController.tier.7.name
            // # Dynamic Speed Controller Module T7
            // #zh_CN 动态速度控制器模块T7
            GTCMItemList.DynamicSpeedControllerT7.set(
                new DynamicSpeedController(
                    18822,
                    "NameDynamicSpeedControllerT7",
                    TSTUtils.tr("tst.machine.DynamicSpeedController.tier.7.name"),
                    13,
                    controllers.speed(6)));

            // #tr tst.machine.DynamicSpeedController.tier.8.name
            // # Dynamic Speed Controller Module T8
            // #zh_CN 动态速度控制器模块T8
            GTCMItemList.DynamicSpeedControllerT8.set(
                new DynamicSpeedController(
                    18823,
                    "NameDynamicSpeedControllerT8",
                    TSTUtils.tr("tst.machine.DynamicSpeedController.tier.8.name"),
                    14,
                    controllers.speed(7)));

            // #tr tst.machine.StaticSpeedController.tier.1.name
            // # Static Speed Controller Module T1
            // #zh_CN 静态速度控制器模块T1
            GTCMItemList.StaticSpeedControllerT1.set(
                new StaticSpeedController(
                    18824,
                    "NameStaticSpeedControllerT1",
                    TSTUtils.tr("tst.machine.StaticSpeedController.tier.1.name"),
                    7,
                    controllers.speed(0)));

            // #tr tst.machine.StaticSpeedController.tier.2.name
            // # Static Speed Controller Module T2
            // #zh_CN 静态速度控制器模块T2
            GTCMItemList.StaticSpeedControllerT2.set(
                new StaticSpeedController(
                    18825,
                    "NameStaticSpeedControllerT2",
                    TSTUtils.tr("tst.machine.StaticSpeedController.tier.2.name"),
                    8,
                    controllers.speed(1)));

            // #tr tst.machine.StaticSpeedController.tier.3.name
            // # Static Speed Controller Module T3
            // #zh_CN 静态速度控制器模块T3
            GTCMItemList.StaticSpeedControllerT3.set(
                new StaticSpeedController(
                    18826,
                    "NameStaticSpeedControllerT3",
                    TSTUtils.tr("tst.machine.StaticSpeedController.tier.3.name"),
                    9,
                    controllers.speed(2)));

            // #tr tst.machine.StaticSpeedController.tier.4.name
            // # Static Speed Controller Module T4
            // #zh_CN 静态速度控制器模块T4
            GTCMItemList.StaticSpeedControllerT4.set(
                new StaticSpeedController(
                    18827,
                    "NameStaticSpeedControllerT4",
                    TSTUtils.tr("tst.machine.StaticSpeedController.tier.4.name"),
                    10,
                    controllers.speed(3)));

            // #tr tst.machine.StaticSpeedController.tier.5.name
            // # Static Speed Controller Module T5
            // #zh_CN 静态速度控制器模块T5
            GTCMItemList.StaticSpeedControllerT5.set(
                new StaticSpeedController(
                    18828,
                    "NameStaticSpeedControllerT5",
                    TSTUtils.tr("tst.machine.StaticSpeedController.tier.5.name"),
                    11,
                    controllers.speed(4)));

            // #tr tst.machine.StaticSpeedController.tier.6.name
            // # Static Speed Controller Module T6
            // #zh_CN 静态速度控制器模块T6
            GTCMItemList.StaticSpeedControllerT6.set(
                new StaticSpeedController(
                    18829,
                    "NameStaticSpeedControllerT6",
                    TSTUtils.tr("tst.machine.StaticSpeedController.tier.6.name"),
                    12,
                    controllers.speed(5)));

            // #tr tst.machine.StaticSpeedController.tier.7.name
            // # Static Speed Controller Module T7
            // #zh_CN 静态速度控制器模块T7
            GTCMItemList.StaticSpeedControllerT7.set(
                new StaticSpeedController(
                    18830,
                    "NameStaticSpeedControllerT7",
                    TSTUtils.tr("tst.machine.StaticSpeedController.tier.7.name"),
                    13,
                    controllers.speed(6)));

            // #tr tst.machine.StaticSpeedController.tier.8.name
            // # Static Speed Controller Module T8
            // #zh_CN 静态速度控制器模块T8
            GTCMItemList.StaticSpeedControllerT8.set(
                new StaticSpeedController(
                    18831,
                    "NameStaticSpeedControllerT8",
                    TSTUtils.tr("tst.machine.StaticSpeedController.tier.8.name"),
                    14,
                    controllers.speed(7)));

            // #tr tst.machine.StaticPowerConsumptionController.tier.1.name
            // # Static Power Consumption Controller Module T1
            // #zh_CN 静态耗能控制器模块T1
            GTCMItemList.StaticPowerConsumptionControllerT1.set(
                new StaticPowerConsumptionController(
                    18832,
                    "NameStaticPowerConsumptionControllerT1",
                    TSTUtils.tr("tst.machine.StaticPowerConsumptionController.tier.1.name"),
                    7,
                    (float) controllers.power(0)));

            // #tr tst.machine.StaticPowerConsumptionController.tier.2.name
            // # Static Power Consumption Controller Module T2
            // #zh_CN 静态耗能控制器模块T2
            GTCMItemList.StaticPowerConsumptionControllerT2.set(
                new StaticPowerConsumptionController(
                    18833,
                    "NameStaticPowerConsumptionControllerT2",
                    TSTUtils.tr("tst.machine.StaticPowerConsumptionController.tier.2.name"),
                    8,
                    (float) controllers.power(1)));

            // #tr tst.machine.StaticPowerConsumptionController.tier.3.name
            // # Static Power Consumption Controller Module T3
            // #zh_CN 静态耗能控制器模块T3
            GTCMItemList.StaticPowerConsumptionControllerT3.set(
                new StaticPowerConsumptionController(
                    18834,
                    "NameStaticPowerConsumptionControllerT3",
                    TSTUtils.tr("tst.machine.StaticPowerConsumptionController.tier.3.name"),
                    9,
                    (float) controllers.power(2)));

            // #tr tst.machine.StaticPowerConsumptionController.tier.4.name
            // # Static Power Consumption Controller Module T4
            // #zh_CN 静态耗能控制器模块T4
            GTCMItemList.StaticPowerConsumptionControllerT4.set(
                new StaticPowerConsumptionController(
                    18835,
                    "NameStaticPowerConsumptionControllerT4",
                    TSTUtils.tr("tst.machine.StaticPowerConsumptionController.tier.4.name"),
                    10,
                    (float) controllers.power(3)));

            // #tr tst.machine.StaticPowerConsumptionController.tier.5.name
            // # Static Power Consumption Controller Module T5
            // #zh_CN 静态耗能控制器模块T5
            GTCMItemList.StaticPowerConsumptionControllerT5.set(
                new StaticPowerConsumptionController(
                    18836,
                    "NameStaticPowerConsumptionControllerT5",
                    TSTUtils.tr("tst.machine.StaticPowerConsumptionController.tier.5.name"),
                    11,
                    (float) controllers.power(4)));

            // #tr tst.machine.StaticPowerConsumptionController.tier.6.name
            // # Static Power Consumption Controller Module T6
            // #zh_CN 静态耗能控制器模块T6
            GTCMItemList.StaticPowerConsumptionControllerT6.set(
                new StaticPowerConsumptionController(
                    18837,
                    "NameStaticPowerConsumptionControllerT6",
                    TSTUtils.tr("tst.machine.StaticPowerConsumptionController.tier.6.name"),
                    12,
                    (float) controllers.power(5)));

            // #tr tst.machine.StaticPowerConsumptionController.tier.7.name
            // # Static Power Consumption Controller Module T7
            // #zh_CN 静态耗能控制器模块T7
            GTCMItemList.StaticPowerConsumptionControllerT7.set(
                new StaticPowerConsumptionController(
                    18838,
                    "NameStaticPowerConsumptionControllerT7",
                    TSTUtils.tr("tst.machine.StaticPowerConsumptionController.tier.7.name"),
                    13,
                    (float) controllers.power(6)));

            // #tr tst.machine.StaticPowerConsumptionController.tier.8.name
            // # Static Power Consumption Controller Module T8
            // #zh_CN 静态耗能控制器模块T8
            GTCMItemList.StaticPowerConsumptionControllerT8.set(
                new StaticPowerConsumptionController(
                    18839,
                    "NameStaticPowerConsumptionControllerT8",
                    TSTUtils.tr("tst.machine.StaticPowerConsumptionController.tier.8.name"),
                    14,
                    (float) controllers.power(7)));

            // #tr tst.machine.LowSpeedPerfectOverclockController.name
            // # Low Speed Perfect Overclock Controller Module
            // #zh_CN 低速无损超频控制器模块
            GTCMItemList.LowSpeedPerfectOverclockController.set(
                new StaticOverclockController(
                    18840,
                    "NameLowSpeedPerfectOverclockController",
                    TSTUtils.tr("tst.machine.LowSpeedPerfectOverclockController.name"),
                    12,
                    2,
                    2));

            // #tr tst.machine.PerfectOverclockController.name
            // # Perfect Overclock Controller Module
            // #zh_CN 无损超频控制器模块
            GTCMItemList.PerfectOverclockController.set(
                new StaticOverclockController(
                    18841,
                    "NamePerfectOverclockController",
                    TSTUtils.tr("tst.machine.PerfectOverclockController.name"),
                    13,
                    4,
                    4));

            // #tr tst.machine.SingularityPerfectOverclockController.name
            // # Singularity Perfect Overclock Controller Module
            // #zh_CN 奇点无损超频控制器模块
            GTCMItemList.SingularityPerfectOverclockController.set(
                new StaticOverclockController(
                    18842,
                    "NameSingularityPerfectOverclockController",
                    TSTUtils.tr("tst.machine.SingularityPerfectOverclockController.name"),
                    14,
                    8,
                    4));

            /*
             * LV=1
             * MV=2
             * HV=3
             * EV=4
             * IV=5
             * LuV=6
             * ZPM=7 8
             * UV=8 128
             * UHV=9 2,048
             * UEV=10 32,768
             * UIV=11 524,288
             * UMV=12 8,388,608
             * UXV=13 134,217,728
             * MAX=14 2,147,483,648
             */

            // #tr tst.machine.ExecutionCore.name
            // # Execution Core Module
            // #zh_CN 执行核心模块
            GTCMItemList.ExecutionCore
                .set(new ExecutionCore(18843, "NameExecutionCore", TSTUtils.tr("tst.machine.ExecutionCore.name"), 8));

            // #tr tst.machine.AdvancedExecutionCore.name
            // # Advanced Execution Core Module
            // #zh_CN 高级执行核心模块
            GTCMItemList.AdvancedExecutionCore.set(
                new AdvExecutionCore(18844, "NameAdvancedExecutionCore", TSTUtils.tr("tst.machine.AdvancedExecutionCore.name"), 10));

            // #tr tst.machine.PerfectExecutionCore.name
            // # Perfect Execution Core Module
            // #zh_CN 完美执行核心模块
            GTCMItemList.PerfectExecutionCore.set(
                new PerfectExecutionCore(
                    18845,
                    "NamePerfectExecutionCore",
                    TSTUtils.tr("tst.machine.PerfectExecutionCore.name"),
                    12));
        }

        // endregion

        if (isEnabled(TST_BloodyHell.class)) {
            GTCMItemList.BloodOrbHatchDebug.set(new TST_BloodOrbHatch.TST_Debug_BloodHatch(18848));
        }
    }

    public static void loadMachinePostInit() {
        if (isEnabled(TST_SpaceApiary.class)) {
            GTCMItemList.SpaceApiaryT1.set(new TST_SpaceApiary.TST_SpaceApiaryT1(19042));
            GTCMItemList.SpaceApiaryT2.set(new TST_SpaceApiary.TST_SpaceApiaryT2(19043));
            GTCMItemList.SpaceApiaryT3.set(new TST_SpaceApiary.TST_SpaceApiaryT3(19044));
            GTCMItemList.SpaceApiaryT4.set(new TST_SpaceApiary.TST_SpaceApiaryT4(19045));
        }
    }
}
// spotless:on
