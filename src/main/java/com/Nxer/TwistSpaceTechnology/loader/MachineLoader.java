package com.Nxer.TwistSpaceTechnology.loader;

import static gregtech.api.enums.VoltageIndex.EV;
import static gregtech.api.enums.VoltageIndex.HV;
import static gregtech.api.enums.VoltageIndex.IV;
import static gregtech.api.enums.VoltageIndex.LV;
import static gregtech.api.enums.VoltageIndex.LuV;
import static gregtech.api.enums.VoltageIndex.MAX;
import static gregtech.api.enums.VoltageIndex.MV;
import static gregtech.api.enums.VoltageIndex.UEV;
import static gregtech.api.enums.VoltageIndex.UHV;
import static gregtech.api.enums.VoltageIndex.UIV;
import static gregtech.api.enums.VoltageIndex.UMV;
import static gregtech.api.enums.VoltageIndex.UV;
import static gregtech.api.enums.VoltageIndex.UXV;
import static gregtech.api.enums.VoltageIndex.ZPM;

import net.minecraft.entity.EntityList;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.common.machine.GTCM_CrystallineInfinitier;
import com.Nxer.TwistSpaceTechnology.common.machine.GTCM_ElvenWorkshop;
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
import com.Nxer.TwistSpaceTechnology.common.machine.TST_StarcoreMiner;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SuperWaterPurifier;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SwelegfyrBlastFurnace;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_ThermalEnergyDevourer;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_VacuumFilterExtractor;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_Hatch_BufferedEnergyHatch;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_Hatch_InfiniteWirelessDynamoHatch;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_Hatch_InfiniteWirelessMulti;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_Hatch_RackComputationMonitor;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_Hatch_RackComputationMonitor.RackVariant;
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
import com.Nxer.TwistSpaceTechnology.common.misc.OverclockType;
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
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.system.CircuitConverter.machines.TST_CircuitConverter;
import com.Nxer.TwistSpaceTechnology.system.Disassembler.TST_Disassembler;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_ArtificialStar;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_DSPLauncher;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_DSPReceiver;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_StrangeMatterAggregator;
import com.Nxer.TwistSpaceTechnology.system.OreProcess.machines.TST_OreProcessingFactory;

// spotless:off
public final class MachineLoader {

    // Retired IDs, do not reuse. Conversion recipes are available in 0.8.7.
    // ElvenWorkshop 19500 -> 19018, SwelegfyrBlastFurnace 19298 -> 19068, StarThatNeverWas 19804 -> 19084.

    // meta id 19029 has been assigned for AstralComputingArray
    // NuclearReactor = new TST_NuclearReactor(19029, "nucleareactor", "nuclear reactor").getStackForm(1);
    // GTCMItemList.NuclearReactor.set(IndistinctTentacle); // emm 应该是之前测试IndistinctTentacle用的

    public static void loadMachines() {
        if (TstConfig.systems().spaceStation.enabled) EntityList.addMapping(Ship.class, "Ship", 114);

        // test
        // new Test_ModularizedMachine(19000, "TestMachine", "TestMachine");

        // region multi Machine controller

        GTCMItemList.IntensifyChemicalDistorter.set(new GT_TileEntity_IntensifyChemicalDistorter(19001));
        GTCMItemList.PreciseHighEnergyPhotonicQuantumMaster.set(new GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster(19002));
        GTCMItemList.MiracleTop.set(new GT_TileEntity_MiracleTop(19003));
        GTCMItemList.MagneticDrivePressureFormer.set(new GT_TileEntity_MagneticDrivePressureFormer(19004));
        GTCMItemList.PhysicalFormSwitcher.set(new GT_TileEntity_PhysicalFormSwitcher(19005));
        GTCMItemList.MagneticMixer.set(new GT_TileEntity_MagneticMixer(19006));
        GTCMItemList.MagneticDomainConstructor.set(new GT_TileEntity_MagneticDomainConstructor(19007));
        GTCMItemList.Silksong.set(new GT_TileEntity_Silksong(19008));
        GTCMItemList.HolySeparator.set(new GT_TileEntity_HolySeparator(19009));
        GTCMItemList.SpaceScaler.set(new GT_TileEntity_SpaceScaler(19010));
        GTCMItemList.MoleculeDeconstructor.set(new GT_TileEntity_MoleculeDeconstructor(19011));
        GTCMItemList.CrystallineInfinitier.set(new GTCM_CrystallineInfinitier(19012));
        GTCMItemList.DSPLauncher.set(new TST_DSPLauncher(19013));
        GTCMItemList.DSPReceiver.set(new TST_DSPReceiver(19014));
        GTCMItemList.ArtificialStar.set(new TST_ArtificialStar(19015));
        GTCMItemList.MiracleDoor.set(new TST_MiracleDoor(19016));
        GTCMItemList.OreProcessingFactory.set(new TST_OreProcessingFactory(19017));

        GTCMItemList.ElvenWorkshop.set(new GTCM_ElvenWorkshop(19018));
        GTCMItemList.HyperSpacetimeTransformer.set(new TST_HyperSpacetimeTransformer(19019));
        GTCMItemList.CircuitConverter.set(new TST_CircuitConverter(19020));
        GTCMItemList.LargeIndustrialCokingFactory.set(new TST_LargeIndustrialCokingFactory(19021));
        GTCMItemList.MegaBrickedBlastFurnace.set(new GT_TileEntity_MegaBrickedBlastFurnace(19022));
        GTCMItemList.Scavenger.set(new TST_Scavenger(19023));
        GTCMItemList.superCleanRoom.set(new TST_CleanRoom(19024));
        GTCMItemList.BiosphereIII.set(new TST_BiosphereIII(19025));
        GTCMItemList.MegaEggGenerator.set(new GT_TileEntity_MegaEggGenerator(19026));
        GTCMItemList.AdvancedMegaOilCracker.set(new TST_AdvancedMegaOilCracker(19027));
        GTCMItemList.IndistinctTentacle.set(new TST_IndistinctTentacle(19028));
        GTCMItemList.AstralComputingArray.set(new TST_Computer(19029));
        GTCMItemList.ThermalEnergyDevourer.set(new TST_ThermalEnergyDevourer(19030));
        GTCMItemList.VacuumFilterExtractor.set(new TST_VacuumFilterExtractor(19031));
        GTCMItemList.LargeSteamForgeHammer.set(new TST_LargeSteamForgeHammer(19032));
        GTCMItemList.LargeSteamAlloySmelter.set(new TST_LargeSteamAlloySmelter(19033));
        GTCMItemList.EyeOfWood.set(new TST_EyeOfWood(19034));
        GTCMItemList.BeeEngineer.set(new TST_BeeEngineer(19035));
        GTCMItemList.MegaMacerator.set(new TST_MegaMacerator(19036));
        GTCMItemList.HephaestusAtelier.set(new TST_HephaestusAtelier(19037));
        GTCMItemList.DeployedNanoCore.set(new TST_DeployedNanoCore(19038));
        GTCMItemList.CoreDeviceOfHumanPowerGenerationFacility.set(new TST_CoreDeviceOfHumanPowerGenerationFacility(19039));
        GTCMItemList.StarcoreMiner.set(new TST_StarcoreMiner(19040));
        GTCMItemList.Disassembler.set(new TST_Disassembler(19041));
        GTCMItemList.BallLightning.set(new TST_BallLightning(19046));
        GTCMItemList.IndustrialMagicMatrix.set(new GT_TileEntity_IndustrialMagicMatrix(19047));
        GTCMItemList.LargeCanner.set(new TST_LargeCanner(19048));
        GTCMItemList.BigBroArray.set(new TST_BigBroArray(19049));
        GTCMItemList.IndustrialMagnetarSeparator.set(new TST_IndustrialMagnetarSeparator(19050));
        GTCMItemList.EcoSphereSimulator.set(new TST_EcoSphereSimulator(19051));

        GTCMItemList.EcoSphereInputInterface.set(new TST_EcoSphereInputInterfaceHatch(18849, UEV));
        GTCMItemList.EcoSphereUpgradeInterface.set(new TST_EcoSphereUpgradeInterfaceHatch(18850, UEV));

        GTCMItemList.ExtremeCraftCenter.set(new TST_MegaCraftingCenter(19052));

        GTCMItemList.PatternAccessHatch.set(new TST_PatternAccessHatch(18847, UHV));

        GTCMItemList.LightningSpire.set(new GTCM_LightningSpire(19053));
        GTCMItemList.DimensionallyTranscendentMatterPlasmaForgePrototypeMK2.set(new MM_DimensionallyTranscendentMatterPlasmaForgePrototypeMK2(19054));
        GTCMItemList.LargeNeutronOscillator.set(new MM_LargeNeutronOscillator(19055));
        GTCMItemList.IndistinctTentaclePrototypeMK2.set(new MM_IndistinctTentaclePrototypeMK2(19056));
        GTCMItemList.MassFabricatorGenesis.set(new MM_MassFabricatorGenesis(19057));
        GTCMItemList.IncompactCyclotron.set(new TST_IncompactCyclotron(19058));
        GTCMItemList.StrangeMatterAggregator.set(new TST_StrangeMatterAggregator(19059));
        GTCMItemList.MicroSpaceTimeFabricatorio.set(new TST_MicroSpaceTimeFabricatorio(19060));
        GTCMItemList.BloodyHell.set(new TST_BloodyHell(19061));
        GTCMItemList.BloodOrbHatch.set(new TST_BloodOrbHatch(18846, EV));
        GTCMItemList.MegaStoneBreaker.set(new TST_MegaStoneBreaker(19062));
        GTCMItemList.ManufacturingCenter.set(new TST_ManufacturingCenter(19063));
        GTCMItemList.IndustrialAlchemyTower.set(new TST_IndustrialAlchemyTower(19064));
        GTCMItemList.GiantVacuumDryingFurnace.set(new TST_GiantVacuumDryingFurnace(19065));
        GTCMItemList.ProcessingArray.set(new TST_ProcessingArray(19066));
        GTCMItemList.AdvCircuitAssemblyLine.set(new TST_AdvCircuitAssemblyLine(19067));
        GTCMItemList.SwelegfyrBlastFurnace.set(new TST_SwelegfyrBlastFurnace(19068));
        GTCMItemList.HyperThermalConvector.set(new TST_HyperThermalConvector(19069));
        GTCMItemList.PrimordialDisjunctus.set(new TST_PrimordialDisjunctus(19070));
        GTCMItemList.SkypiercerTower.set(new TST_SkypiercerTower(19071));
        GTCMItemList.MeteorMiner.set(new TST_LaserMeteorMiner(19072));
        GTCMItemList.StarThatNeverWas.set(new TST_StarThatNeverWas(19084));
        GTCMItemList.SteamBasicGenerator.set(new TST_SteamBasicGenerator(19073));
        GTCMItemList.UniversalGenerator.set(new TST_UniversalGenerator(19074));
        GTCMItemList.InfusionMaterialDispenser.set(new TST_InfusionMaterialDispenser(19075));
        GTCMItemList.LargeSolarBoiler.set(new TST_LargeSolarBoiler(19076));
        GTCMItemList.NetherInterface.set(new TST_NetherInterface(19077));
        GTCMItemList.SuperWaterPurifier.set(new TST_SuperWaterPurifier(19078));
        GTCMItemList.IntegratedAssemblyMatrix.set(new TST_IntegratedAssemblyMatrix(19079));
        GTCMItemList.MegaSolarPanelFactory.set(new TST_MegaSolarPanelFactory(19080));
        GTCMItemList.MegaNqReactor.set(new TST_MegaNqReactor(19081));
        GTCMItemList.BottledChaos.set(new MM_BottledChaos(19082));
        GTCMItemList.MegaDigester.set(new TST_MegaDigester(19083));

        // endregion

        // region Single block Machine

        GTCMItemList.InfiniteAirHatch.set(new GT_MetaTileEntity_Hatch_Air(18999, UHV));
        GTCMItemList.InfiniteWirelessDynamoHatch.set(new GT_Hatch_InfiniteWirelessDynamoHatch(18998, MAX));
        GTCMItemList.ManaHatch.set(new TST_ManaHatch(18979, UHV));

        GTCMItemList.AEStorageCellInputBus.set(new TST_AEStorageCellInputBus(18851, UHV));
        GTCMItemList.AEStorageCellInputHatch.set(new TST_AEStorageCellInputHatch(18852, UHV));

        GTCMItemList.DualInputBuffer_IV.set(new GT_MetaTileEntity_Hatch_DualInput(18980, IV));
        GTCMItemList.DualInputBuffer_LuV.set(new GT_MetaTileEntity_Hatch_DualInput(18981, LuV));
        GTCMItemList.DualInputBuffer_ZPM.set(new GT_MetaTileEntity_Hatch_DualInput(18982, ZPM));
        GTCMItemList.DualInputBuffer_UV.set(new GT_MetaTileEntity_Hatch_DualInput(18983, UV));

        GTCMItemList.BufferedEnergyHatchLV.set(new GT_Hatch_BufferedEnergyHatch(18984, LV));
        GTCMItemList.BufferedEnergyHatchMV.set(new GT_Hatch_BufferedEnergyHatch(18985, MV));
        GTCMItemList.BufferedEnergyHatchHV.set(new GT_Hatch_BufferedEnergyHatch(18986, HV));
        GTCMItemList.BufferedEnergyHatchEV.set(new GT_Hatch_BufferedEnergyHatch(18987, EV));
        GTCMItemList.BufferedEnergyHatchIV.set(new GT_Hatch_BufferedEnergyHatch(18988, IV));
        GTCMItemList.BufferedEnergyHatchLuV.set(new GT_Hatch_BufferedEnergyHatch(18989, LuV));
        GTCMItemList.BufferedEnergyHatchZPM.set(new GT_Hatch_BufferedEnergyHatch(18990, ZPM));
        GTCMItemList.BufferedEnergyHatchUV.set(new GT_Hatch_BufferedEnergyHatch(18991, UV));
        GTCMItemList.BufferedEnergyHatchUHV.set(new GT_Hatch_BufferedEnergyHatch(18992, UHV));
        GTCMItemList.BufferedEnergyHatchUEV.set(new GT_Hatch_BufferedEnergyHatch(18993, UEV));
        GTCMItemList.BufferedEnergyHatchUIV.set(new GT_Hatch_BufferedEnergyHatch(18994, UIV));
        GTCMItemList.BufferedEnergyHatchUMV.set(new GT_Hatch_BufferedEnergyHatch(18995, UMV));
        GTCMItemList.BufferedEnergyHatchUXV.set(new GT_Hatch_BufferedEnergyHatch(18996, UXV));
        GTCMItemList.BufferedEnergyHatchMAX.set(new GT_Hatch_BufferedEnergyHatch(18997, MAX));

        GTCMItemList.DebugUncertaintyHatch.set(new GT_MetaTileEntity_Hatch_UncertaintyDebug(18978, UMV));

        GTCMItemList.LaserSmartNode.set(new GT_MetaTileEntity_Pipe_EnergySmart(18960, UEV));
        GTCMItemList.LaserFocusedSmartNode.set(new GT_MetaTileEntity_Pipe_EnergySmart_Focusing(18961, UEV));

        GTCMItemList.FackRackHatch.set(new GT_Hatch_RackComputationMonitor(18959, UMV, RackVariant.SIMULATOR));
        GTCMItemList.RealRackHatch.set(new GT_Hatch_RackComputationMonitor(18958, UMV, RackVariant.CONTROLLER));

        GTCMItemList.WirelessDataInputHatch.set(new GT_Hatch_WirelessData_input(18957, UMV));
        GTCMItemList.WirelessDataOutputHatch.set(new GT_Hatch_WirelessData_output(18956, UMV));

        GTCMItemList.LegendaryWirelessEnergyHatch.set(new GT_Hatch_InfiniteWirelessMulti(18798, UXV));
        GTCMItemList.HarmoniousWirelessEnergyHatch.set(new GT_Hatch_InfiniteWirelessMulti(18799, MAX));

        GTCMItemList.SolidifyHatch_UHV.set(new GT_MetaTileEntity_Hatch_Solidify(18797, UHV));
        GTCMItemList.SolidifyHatch_UV.set(new GT_MetaTileEntity_Hatch_Solidify(18796, UV));
        GTCMItemList.SolidifyHatch_ZPM.set(new GT_MetaTileEntity_Hatch_Solidify(18795, ZPM));
        GTCMItemList.SolidifyHatch_LuV.set(new GT_MetaTileEntity_Hatch_Solidify(18794, LuV));
        GTCMItemList.SolidifyHatch_IV.set(new GT_MetaTileEntity_Hatch_Solidify(18793, IV));

        GTCMItemList.CircuitImprintHatchT2.set(new TST_CircuitImprintHatch(18792, UV));
        GTCMItemList.CircuitImprintHatchT1.set(new TST_CircuitImprintHatch(18791, IV));

        GTCMItemList.BottledChaosRecipeTokenHatch.set(new TST_BottledChaosRecipeTokenHatch(18790, ZPM));

        // endregion

        // region Modularized Stuff

        GTCMItemList.DynamicParallelControllerT1.set(new DynamicParallelController(18800, ZPM));
        GTCMItemList.DynamicParallelControllerT2.set(new DynamicParallelController(18801, UV));
        GTCMItemList.DynamicParallelControllerT3.set(new DynamicParallelController(18802, UHV));
        GTCMItemList.DynamicParallelControllerT4.set(new DynamicParallelController(18803, UEV));
        GTCMItemList.DynamicParallelControllerT5.set(new DynamicParallelController(18804, UIV));
        GTCMItemList.DynamicParallelControllerT6.set(new DynamicParallelController(18805, UMV));
        GTCMItemList.DynamicParallelControllerT7.set(new DynamicParallelController(18806, UXV));
        GTCMItemList.DynamicParallelControllerT8.set(new DynamicParallelController(18807, MAX));

        GTCMItemList.StaticParallelControllerT1.set(new StaticParallelController(18808, ZPM));
        GTCMItemList.StaticParallelControllerT2.set(new StaticParallelController(18809, UV));
        GTCMItemList.StaticParallelControllerT3.set(new StaticParallelController(18810, UHV));
        GTCMItemList.StaticParallelControllerT4.set(new StaticParallelController(18811, UEV));
        GTCMItemList.StaticParallelControllerT5.set(new StaticParallelController(18812, UIV));
        GTCMItemList.StaticParallelControllerT6.set(new StaticParallelController(18813, UMV));
        GTCMItemList.StaticParallelControllerT7.set(new StaticParallelController(18814, UXV));
        GTCMItemList.StaticParallelControllerT8.set(new StaticParallelController(18815, MAX));

        GTCMItemList.DynamicSpeedControllerT1.set(new DynamicSpeedController(18816, ZPM));
        GTCMItemList.DynamicSpeedControllerT2.set(new DynamicSpeedController(18817, UV));
        GTCMItemList.DynamicSpeedControllerT3.set(new DynamicSpeedController(18818, UHV));
        GTCMItemList.DynamicSpeedControllerT4.set(new DynamicSpeedController(18819, UEV));
        GTCMItemList.DynamicSpeedControllerT5.set(new DynamicSpeedController(18820, UIV));
        GTCMItemList.DynamicSpeedControllerT6.set(new DynamicSpeedController(18821, UMV));
        GTCMItemList.DynamicSpeedControllerT7.set(new DynamicSpeedController(18822, UXV));
        GTCMItemList.DynamicSpeedControllerT8.set(new DynamicSpeedController(18823, MAX));

        GTCMItemList.StaticSpeedControllerT1.set(new StaticSpeedController(18824, ZPM));
        GTCMItemList.StaticSpeedControllerT2.set(new StaticSpeedController(18825, UV));
        GTCMItemList.StaticSpeedControllerT3.set(new StaticSpeedController(18826, UHV));
        GTCMItemList.StaticSpeedControllerT4.set(new StaticSpeedController(18827, UEV));
        GTCMItemList.StaticSpeedControllerT5.set(new StaticSpeedController(18828, UIV));
        GTCMItemList.StaticSpeedControllerT6.set(new StaticSpeedController(18829, UMV));
        GTCMItemList.StaticSpeedControllerT7.set(new StaticSpeedController(18830, UXV));
        GTCMItemList.StaticSpeedControllerT8.set(new StaticSpeedController(18831, MAX));

        GTCMItemList.StaticPowerConsumptionControllerT1.set(new StaticPowerConsumptionController(18832, ZPM));
        GTCMItemList.StaticPowerConsumptionControllerT2.set(new StaticPowerConsumptionController(18833, UV));
        GTCMItemList.StaticPowerConsumptionControllerT3.set(new StaticPowerConsumptionController(18834, UHV));
        GTCMItemList.StaticPowerConsumptionControllerT4.set(new StaticPowerConsumptionController(18835, UEV));
        GTCMItemList.StaticPowerConsumptionControllerT5.set(new StaticPowerConsumptionController(18836, UIV));
        GTCMItemList.StaticPowerConsumptionControllerT6.set(new StaticPowerConsumptionController(18837, UMV));
        GTCMItemList.StaticPowerConsumptionControllerT7.set(new StaticPowerConsumptionController(18838, UXV));
        GTCMItemList.StaticPowerConsumptionControllerT8.set(new StaticPowerConsumptionController(18839, MAX));

        GTCMItemList.LowSpeedPerfectOverclockController.set(
            new StaticOverclockController(18840, UMV, OverclockType.LowSpeedPerfectOverclock));
        GTCMItemList.PerfectOverclockController.set(
            new StaticOverclockController(18841, UXV, OverclockType.PerfectOverclock));
        GTCMItemList.SingularityPerfectOverclockController.set(
            new StaticOverclockController(18842, MAX, OverclockType.SingularityPerfectOverclock));

        GTCMItemList.ExecutionCore.set(new ExecutionCore(18843, UV));
        GTCMItemList.AdvancedExecutionCore.set(new AdvExecutionCore(18844, UEV));
        GTCMItemList.PerfectExecutionCore.set(new PerfectExecutionCore(18845, UMV));

        // endregion

        GTCMItemList.BloodOrbHatchDebug.set(new TST_BloodOrbHatch.TST_Debug_BloodHatch(18848, EV));
    }

    public static void loadMachinePostInit() {
        GTCMItemList.SpaceApiaryT1.set(new TST_SpaceApiary.TST_SpaceApiaryT1(19042));
        GTCMItemList.SpaceApiaryT2.set(new TST_SpaceApiary.TST_SpaceApiaryT2(19043));
        GTCMItemList.SpaceApiaryT3.set(new TST_SpaceApiary.TST_SpaceApiaryT3(19044));
        GTCMItemList.SpaceApiaryT4.set(new TST_SpaceApiary.TST_SpaceApiaryT4(19045));
    }
}
// spotless:on
