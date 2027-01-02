package com.Nxer.TwistSpaceTechnology.config;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.Locale;
import java.util.Properties;

import net.minecraft.util.ChatComponentTranslation;
import net.minecraftforge.common.config.ForgeTestFile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.Nxer.TwistSpaceTechnology.common.machine.GTCM_CrystallineInfinitier;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_HolySeparator;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_IndustrialMagicMatrix;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_IntensifyChemicalDistorter;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MagneticDomainConstructor;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MagneticDrivePressureFormer;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MagneticMixer;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MiracleTop;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MoleculeDeconstructor;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_PhysicalFormSwitcher;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_Silksong;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_SpaceScaler;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.GTCM_LightningSpire;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.GT_TileEntity_MegaEggGenerator;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.TST_MegaNqReactor;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_AdvCircuitAssemblyLine;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_AdvancedMegaOilCracker;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BallLightning;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BeeEngineer;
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
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IncompactCyclotron;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IndistinctTentacle;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IndustrialMagnetarSeparator;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IntegratedAssemblyMatrix;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_LaserMeteorMiner;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_ManufacturingCenter;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaCraftingCenter;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaDigester;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaMacerator;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MicroSpaceTimeFabricatorio;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MiracleDoor;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_NetherInterface;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_ProcessingArray;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_Scavenger;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SkypiercerTower;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SpaceApiary;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_StarThatNeverWas;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_StarcoreMiner;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SwelegfyrBlastFurnace;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SwelegfyrBlastFurnace.Message;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SwelegfyrBlastFurnace.Settings;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_ThermalEnergyDevourer;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_VacuumFilterExtractor;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_MetaTileEntity_Hatch_Air;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_MetaTileEntity_Hatch_DualInput;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_MetaTileEntity_Hatch_Solidify;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_MetaTileEntity_Pipe_EnergySmart;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.GT_MetaTileEntity_Pipe_EnergySmart_Focusing;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_AEStorageCellInputBus;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_AEStorageCellInputHatch;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_BloodOrbHatch;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_BottledChaosRecipeTokenHatch;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_EcoSphereInputInterfaceHatch;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_EcoSphereUpgradeInterfaceHatch;
import com.Nxer.TwistSpaceTechnology.common.misc.OverclockType;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_BottledChaos;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_DimensionallyTranscendentMatterPlasmaForgePrototypeMK2;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_IndistinctTentaclePrototypeMK2;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_LargeNeutronOscillator;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_MassFabricatorGenesis;
import com.Nxer.TwistSpaceTechnology.config.ConfigFiles.Part;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineConfig.Controllers;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.system.Disassembler.TST_Disassembler;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_ArtificialStar;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_DSPLauncher;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_DSPReceiver;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_StrangeMatterAggregator;
import com.Nxer.TwistSpaceTechnology.util.text.MachineMessage;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization;

import gregtech.api.enums.VoltageIndex;
import gregtech.api.interfaces.tileentity.IGregTechDeviceInformation;

class MachineConfigTest {

    private static final String[] MACHINE_IDS = new String[] { GT_TileEntity_PhysicalFormSwitcher.MACHINE_ID,
        GT_TileEntity_MagneticMixer.MACHINE_ID, GT_TileEntity_MagneticDomainConstructor.MACHINE_ID,
        TST_Scavenger.MACHINE_ID, GT_TileEntity_MoleculeDeconstructor.MACHINE_ID,
        GT_TileEntity_HolySeparator.MACHINE_ID, GT_TileEntity_Silksong.MACHINE_ID, GT_TileEntity_MiracleTop.MACHINE_ID,
        GT_TileEntity_SpaceScaler.MACHINE_ID, TST_ManufacturingCenter.MACHINE_ID,
        GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster.MACHINE_ID,
        GT_TileEntity_IntensifyChemicalDistorter.MACHINE_ID, GTCM_CrystallineInfinitier.MACHINE_ID,
        TST_MiracleDoor.MACHINE_ID, TST_MegaDigester.MACHINE_ID, TST_IndustrialMagnetarSeparator.MACHINE_ID,
        MM_LargeNeutronOscillator.MACHINE_ID, TST_CoreDeviceOfHumanPowerGenerationFacility.MACHINE_ID,
        TST_ProcessingArray.MACHINE_ID, TST_Disassembler.MACHINE_ID, GTCM_LightningSpire.MACHINE_ID,
        MM_DimensionallyTranscendentMatterPlasmaForgePrototypeMK2.MACHINE_ID, TST_MicroSpaceTimeFabricatorio.MACHINE_ID,
        TST_DeployedNanoCore.MACHINE_ID, TST_ThermalEnergyDevourer.MACHINE_ID, TST_BallLightning.MACHINE_ID,
        TST_HephaestusAtelier.MACHINE_ID, TST_IntegratedAssemblyMatrix.MACHINE_ID, TST_IndistinctTentacle.MACHINE_ID,
        TST_MegaCraftingCenter.MACHINE_ID, GT_TileEntity_MegaEggGenerator.MACHINE_ID, TST_MegaNqReactor.MACHINE_ID,
        TST_BeeEngineer.MACHINE_ID, TST_StarcoreMiner.MACHINE_ID, TST_EyeOfWood.MACHINE_ID,
        TST_LaserMeteorMiner.MACHINE_ID, TST_NetherInterface.MACHINE_ID, TST_StrangeMatterAggregator.MACHINE_ID,
        TST_BloodyHell.MACHINE_ID, TST_CleanRoom.MACHINE_ID };

    @Test
    void cyclotronAndDryingFurnaceUseSpeedAndPreserveDefaultDurations() {
        var machines = TstConfig.read(new ConfigFiles(), "1.0").machines;
        var cyclotron = machines.get(TST_IncompactCyclotron.Settings.class);
        assertEquals(256, cyclotron.parallel);
        assertEquals(1.6f, cyclotron.euMultiplier);
        assertEquals(0.5f, 1f / cyclotron.speedMultiplier);
        var furnace = machines.get(TST_GiantVacuumDryingFurnace.Settings.class);
        for (int coil = 1; coil <= 15; coil++) {
            assertEquals(3 * coil * 32, furnace.parallelForStructure(3, coil));
            for (int voltage = 0; voltage <= 15; voltage++) {
                assertEquals(
                    (float) Math.pow(0.8f, voltage) / (coil * 0.5f),
                    furnace.durationMultiplier(coil, voltage));
            }
        }
    }

    @Test
    void invalidMachineMultipliersAreReportedTogether() {
        ConfigFiles files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("incompactcyclotron", "parallel", 0);
        cfg.get("incompactcyclotron", "euMultiplier", -1d);
        cfg.get("incompactcyclotron", "speedMultiplier", 0d);
        cfg.get("giantvacuumdryingfurnace", "parallelPerPiece", 0);
        cfg.get("giantvacuumdryingfurnace", "speedPerCoilTier", "NaN");
        cfg.get("giantvacuumdryingfurnace", "speedPerVoltageTier", "1e-45");
        cfg.get("crystallineinfinitier", "chemicalBathSpeedMultiplier", 65);
        cfg.get("hyperspacetimetransformer", "parallel", 0);
        cfg.get("biosphereiii", "vatSpeedMultiplier", 0d);
        cfg.get("biosphereiii", "automatedVatSpeedMultiplier", -1d);
        cfg.get("biosphereiii", "brewingSpeedMultiplier", "NaN");
        cfg.get("biosphereiii", "fermentingSpeedMultiplier", "1e-45");
        cfg.get("indistincttentacle", "astralArrayTicks", 0);
        cfg.get("indistincttentacle", "astralArrayEuMultiplier", -1);
        cfg.get("manufacturingcenter", "powerReductionPerCoreTier", 0.5d);
        String errors = assertThrows(IllegalArgumentException.class, () -> TstConfig.read(files, "1.0")).getMessage();
        for (String key : new String[] { "incompactcyclotron.parallel", "incompactcyclotron.euMultiplier",
            "incompactcyclotron.speedMultiplier", "giantvacuumdryingfurnace.parallelPerPiece",
            "giantvacuumdryingfurnace.speedPerCoilTier", "giantvacuumdryingfurnace.speedPerVoltageTier",
            "crystallineinfinitier.chemicalBathSpeedMultiplier", "hyperspacetimetransformer.parallel",
            "biosphereiii.vatSpeedMultiplier", "biosphereiii.automatedVatSpeedMultiplier",
            "biosphereiii.brewingSpeedMultiplier", "biosphereiii.fermentingSpeedMultiplier",
            "indistincttentacle.astralArrayTicks", "indistincttentacle.astralArrayEuMultiplier",
            "manufacturingcenter.powerReductionPerCoreTier" }) {
            assertTrue(errors.contains("Machines.cfg / " + key), errors);
        }
    }

    @Test
    void cyclotronAndDryingFurnaceReadIndependentParameters() {
        ConfigFiles files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("incompactcyclotron", "parallel", 477);
        cfg.get("incompactcyclotron", "speedMultiplier", 4d);
        cfg.get("incompactcyclotron", "euMultiplier", 1.25d);
        cfg.get("giantvacuumdryingfurnace", "parallelPerPiece", 111);
        cfg.get("giantvacuumdryingfurnace", "speedPerCoilTier", 0.25d);
        cfg.get("giantvacuumdryingfurnace", "speedPerVoltageTier", 2d);
        var machines = TstConfig.read(files, "1.0").machines;
        var cyclotron = machines.get(TST_IncompactCyclotron.Settings.class);
        assertEquals(477, cyclotron.parallel);
        assertEquals(1.25f, cyclotron.euMultiplier);
        assertEquals(0.25f, 1f / cyclotron.speedMultiplier);
        var furnace = machines.get(TST_GiantVacuumDryingFurnace.Settings.class);
        assertEquals(666, furnace.parallelForStructure(2, 3));
        assertEquals(Integer.MAX_VALUE, furnace.parallelForStructure(Integer.MAX_VALUE, 3));
        assertEquals(0.125f, furnace.durationMultiplier(4, 3));
    }

    @Test
    void fixedProcessingParametersOverrideOldMachineValuesEvenWhenCraftingIsDisabled() {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("incompactcyclotron", "enabled", false);
        cfg.get("incompactcyclotron", "parallel", 777);
        cfg.get("incompactcyclotron", "speedMultiplier", 3.5d);
        cfg.get("incompactcyclotron", "euMultiplier", 0.8d);
        cfg.get("incompactcyclotron", "perfectOverclock", false);
        var machines = TstConfig.read(files, "1.0").machines;
        assertFalse(machines.isCraftingEnabled(TST_IncompactCyclotron.class));
        var fixed = machines.processing(TST_IncompactCyclotron.class);
        assertEquals(777, fixed.parallelOr(1, 0));
        assertEquals(1f / 3.5f, fixed.durationOr(1f, 0));
        assertEquals(0.8f, fixed.powerOr(1f));
        assertFalse(fixed.perfectOverclockOr(true));
    }

    @Test
    void fixedParametersLeaveStructureAndModeCalculationsAlone() {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("advancedmegaoilcracker", "speedMultiplier", 4d);
        cfg.get("advancedmegaoilcracker", "perfectOverclock", false);
        cfg.get("megamacerator", "speedMultiplier", 8d);
        cfg.get("megamacerator", "perfectOverclock", true);
        cfg.get("integratedassemblymatrix", "parallel", 128);
        var machines = TstConfig.read(files, "1.0").machines;

        var cracker = machines.processing(TST_AdvancedMegaOilCracker.class);
        assertEquals(256, cracker.parallelOr(3, 0));
        assertEquals(0.25f, cracker.durationOr(1f, 0));
        assertEquals(0.5f, cracker.powerOr(0.5f));
        assertTrue(cracker.perfectOverclockOr(true));

        var mill = machines.processing(TST_MegaMacerator.class);
        assertTrue(mill.perfectOverclockOr(false));
        assertEquals(1f, mill.durationOr(1f, 0));
        assertEquals(0.125f, mill.durationOr(0.125f, 0));
        assertEquals(
            256,
            machines.processing(TST_IntegratedAssemblyMatrix.class)
                .parallelOr(256, 0));
        assertEquals(
            0.8f,
            machines.processing(TST_IndustrialMagnetarSeparator.class)
                .powerOr(1f));
        assertEquals(
            0.75f,
            machines.processing(GT_TileEntity_MagneticDrivePressureFormer.class)
                .powerOr(1f));
        assertEquals(
            0.5f,
            machines.processing(TST_VacuumFilterExtractor.class)
                .powerOr(1f));
        assertEquals(
            0.6f,
            machines.processing(TST_Scavenger.class)
                .powerOr(1f));
        assertEquals(
            16,
            machines.processing(TST_MicroSpaceTimeFabricatorio.class)
                .parallelOr(1, 0));
        assertTrue(
            machines.processing(TST_MegaDigester.class)
                .perfectOverclockOr(false));
    }

    @Test
    void declaredModesFollowTheCurrentIndexWithoutCachingThePreviousMode() {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("swelegfyrblastfurnace", "normalParallel", 3001);
        cfg.get("swelegfyrblastfurnace", "passiveParallel", 313);
        cfg.get("swelegfyrblastfurnace", "normalSpeedMultiplier", 3.5d);
        cfg.get("swelegfyrblastfurnace", "passiveSpeedMultiplier", 5d);
        var furnace = TstConfig.read(files, "1.0").machines.processing(TST_SwelegfyrBlastFurnace.class);
        for (int mode : new int[] { 0, 1, 0, -1, 2 }) {
            assertEquals(mode == 1 ? 313 : 3001, furnace.parallelOr(1, mode));
            assertEquals(mode == 1 ? 0.2f : 1f / 3.5f, furnace.durationOr(1f, mode));
            assertEquals(0.72f, furnace.powerOr(0.72f));
        }
    }

    @Test
    void advancedCircuitAssemblyLineParallelLimitIsIndependentOfOverclocking() {
        var defaults = TstConfig.read(new ConfigFiles(), "1.0").machines.processing(TST_AdvCircuitAssemblyLine.class);
        assertEquals(16, defaults.parallelOr(1, 0));

        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("advcircuitassemblyline", "parallel", 37);
        cfg.get("advcircuitassemblyline", "perfectOverclock", false);
        var custom = TstConfig.read(files, "1.0").machines.processing(TST_AdvCircuitAssemblyLine.class);
        assertEquals(37, custom.parallelOr(16, 0));
        assertFalse(custom.perfectOverclockOr(true));
        assertEquals(0.75f, custom.durationOr(0.75f, 0));
        assertEquals(0.8f, custom.powerOr(0.8f));
    }

    @Test
    void modularOverclockOverrideTakesPrecedenceOverSavedTypesOnlyWhenDeclared() {
        var defaults = TstConfig.read(new ConfigFiles(), "1.0").machines;
        var genesis = defaults.processing(MM_MassFabricatorGenesis.class);
        assertEquals(OverclockType.PerfectOverclock, genesis.overclockTypeOr(OverclockType.NormalOverclock));

        var files = new ConfigFiles();
        files.get(Part.MODULAR)
            .get("massfabricatorgenesis", "perfectOverclock", false);
        var custom = TstConfig.read(files, "1.0").machines;
        var disabled = custom.processing(MM_MassFabricatorGenesis.class);
        assertEquals(OverclockType.NormalOverclock, disabled.overclockTypeOr(OverclockType.PerfectOverclock));

        var chaos = custom.processing(MM_BottledChaos.class);
        for (var type : OverclockType.values()) {
            assertEquals(type, chaos.overclockTypeOr(type));
        }
    }

    @Test
    void controllersWithoutProcessingOverridesKeepTheirRuntimeValues() {
        var machines = TstConfig.read(new ConfigFiles(), "1.0").machines;
        for (var controller : new Class<?>[] { GT_TileEntity_IndustrialMagicMatrix.class, Object.class }) {
            var inherited = machines.processing(controller);
            assertEquals(73, inherited.parallelOr(73, 0));
            assertEquals(0.125f, inherited.durationOr(0.125f, 0));
            assertEquals(0.9f, inherited.powerOr(0.9f));
            assertTrue(inherited.perfectOverclockOr(true));
            assertFalse(inherited.perfectOverclockOr(false));
        }
    }

    @Test
    void registrationUsesTheOriginalCaseSensitiveNameKeys() {
        ConfigFiles files = new ConfigFiles();
        var machines = TstConfig.read(files, "1.0").machines;
        var former = machines.get(GT_TileEntity_MagneticDrivePressureFormer.Settings.class);
        var apiary = machines.get(TST_SpaceApiary.Settings.class);
        assertEquals("tst.machine.MagneticDrivePressureFormer.name", former.nameKey);
        assertEquals("tst.machine.SpaceApiary.name", apiary.nameKey);
        assertEquals("tst.machine.SwelegfyrBlastFurnace.name", machines.get(Settings.class).nameKey);
        assertEquals("tst.machine.SpaceApiary.tier.1.name", apiary.mk1.nameKey);
        assertEquals("tst.machine.SpaceApiary.tier.2.name", apiary.mk2.nameKey);
        assertEquals("tst.machine.SpaceApiary.tier.3.name", apiary.mk3.nameKey);
        assertEquals("tst.machine.SpaceApiary.tier.4.name", apiary.mk4.nameKey);
    }

    @Test
    void discoveredSettingsAndCompanionTranslationsShareTheControllerId() {
        var machines = TstConfig.read(new ConfigFiles(), "1.0").machines;
        var settings = machines.get(Settings.class);
        assertSame(settings, machines.get(Settings.class));
        var text = settings.text;
        assertEquals("NameSwelegfyrBlastFurnace", text.registrationName());
        assertEquals(settings.nameKey, text.key("name"));
        assertEquals("tst.machine.SwelegfyrBlastFurnace.message.fill_blaze", text.key("message.fill_blaze"));
        assertEquals("tst.shared.machine_info.running_mode", text.key("tst.shared.machine_info.running_mode"));
        assertEquals("390%", text.speed(settings.normal, settings.passive));
        assertEquals("390%", text.speed(settings.normal));
        assertEquals("390%", settings.normal.speedPercent());
        assertEquals("390%", settings.passive.speedPercent());
    }

    @Test
    void companionTextUsesItsOwnIdWithoutCreatingExtraSettings() throws IOException {
        var hatch = new MachineText(TST_AEStorageCellInputHatch.MACHINE_ID);
        var blood = new MachineText(TST_BloodOrbHatch.MACHINE_ID);
        var prototype = new MachineText(MM_IndistinctTentaclePrototypeMK2.MACHINE_ID);
        var files = new ConfigFiles();
        files.get(Part.MACHINES)
            .get("aestoragecellinputbus", "maxSegments", 512);
        var machines = TstConfig.read(files, "1").machines;
        var bus = machines.get(TST_AEStorageCellInputBus.Settings.class);
        assertEquals(512, bus.maxSegments);
        var reloaded = TstConfig.read(new ConfigFiles(), "1").machines.get(TST_AEStorageCellInputBus.Settings.class);
        assertNotSame(bus.text, reloaded.text);
        assertEquals(bus.nameKey, reloaded.nameKey);
        assertEquals("tst.machine.AEStorageCellInputBus.tooltip.info.04", bus.text.key("info.04"));
        assertEquals("tst.machine.AEStorageCellInputHatch.tooltip.info.04", hatch.key("info.04"));
        assertEquals("NameBloodOrbHatch", blood.registrationName());
        assertEquals("NameIndistinctTentaclePrototypeMK2", prototype.registrationName());
        for (Part part : Part.values()) {
            var file = files.get(part);
            assertFalse(file.hasCategory("aestoragecellinputhatch"));
            assertFalse(file.hasCategory("bloodorbhatch"));
            assertFalse(file.hasCategory("indistincttentacleprototypemk2"));
        }
        for (String locale : new String[] { "en_US", "zh_CN" }) {
            var lang = translations(locale);
            assertTrue(lang.containsKey(hatch.key("info.04")));
            assertTrue(lang.containsKey(blood.key("info.06")));
            assertTrue(lang.containsKey(prototype.key("waila.execution_core")));
            for (int mode = 0; mode < 4; mode++) {
                assertTrue(lang.containsKey(prototype.key("mode." + mode)));
            }
        }
    }

    @Test
    void hatchTooltipsUseNumberedKeysAndShareLaserWarnings() throws IOException {
        for (String locale : new String[] { "en_US", "zh_CN" }) {
            var lang = translations(locale);
            assertHatchLines(lang, GT_MetaTileEntity_Hatch_DualInput.MACHINE_ID, 4);
            assertHatchLines(lang, GT_MetaTileEntity_Hatch_Solidify.MACHINE_ID, 1);
            assertHatchLines(lang, TST_EcoSphereInputInterfaceHatch.MACHINE_ID, 4);
            assertHatchLines(lang, TST_EcoSphereUpgradeInterfaceHatch.MACHINE_ID, 2);
            assertHatchLines(lang, TST_BottledChaosRecipeTokenHatch.MACHINE_ID, 4);
            assertHatchLines(lang, GT_MetaTileEntity_Pipe_EnergySmart.MACHINE_ID, 3);
            assertHatchLines(lang, GT_MetaTileEntity_Pipe_EnergySmart_Focusing.MACHINE_ID, 5);
            var node = new MachineText(GT_MetaTileEntity_Pipe_EnergySmart.MACHINE_ID);
            assertFalse(lang.containsKey(node.key("info.04")));
            assertFalse(lang.containsKey(node.key("info.05")));
            var token = new MachineText(TST_BottledChaosRecipeTokenHatch.MACHINE_ID);
            String share = String.format(lang.getProperty(token.key("gui.power_share")), "12.50");
            assertTrue(share.contains("12.50%"));
        }
    }

    private static void assertHatchLines(Properties lang, String id, int count) {
        for (int line = 1; line <= count; line++) {
            String key = String.format(Locale.ROOT, "tst.machine.%s.tooltip.info.%02d", id, line);
            assertTrue(lang.containsKey(key), key);
        }
    }

    @Test
    void shortKeysPreserveTheLanguageNamespace() {
        var text = new MachineText("Example");
        assertEquals("NameExample", text.registrationName());
        assertEquals(text.tr("tier.luv.name"), text.tierName("LuV"));
        assertEquals(text.tr("tier.1.name"), text.tierName(1));
        assertEquals("tst.machine.Example.tooltip.info.06", text.key("info.06"));
        assertEquals("tst.machine.Example.tooltip.structure.16", text.key("structure.16"));
        assertEquals("tst.machine.Example.info.capacity_usage", text.key("info.capacity_usage"));
        assertEquals("tst.machine.Example.mode.0", text.key("mode.0"));
        assertEquals("tst.machine.Other.name", text.key("tst.machine.Other.name"));
    }

    @Test
    void messageConstantsUseTheControllerIdWithoutInitializingTheController() {
        var text = new MachineText(TST_SwelegfyrBlastFurnace.MACHINE_ID);
        assertEquals(text.key("message.fill_blaze"), Message.FILL_BLAZE.key());
        assertEquals(text.key("message.clear_blaze"), Message.CLEAR_BLAZE.key());
        assertEquals(text.key("message.enable_rapid_heating"), Message.ENABLE_RAPID_HEATING.key());
        assertEquals(text.key("message.enable_holding_heat"), Message.ENABLE_HOLDING_HEAT.key());
        assertEquals(text.tr("message.enable_rapid_heating"), Message.ENABLE_RAPID_HEATING.tr());
        assertEquals(text.tr("message.fill_blaze"), Message.FILL_BLAZE.tr(new Object[0]));
    }

    @Test
    void numberedTooltipsUseTheSameKeysAsTheInlineDeclarations() {
        var text = new MachineText(TST_SwelegfyrBlastFurnace.MACHINE_ID);
        assertEquals(text.tr("tooltip.info.05"), text.info(5));
        assertEquals(text.tr("tooltip.info.06", 512, 32), text.info(6, 512, 32));
        assertEquals(text.tr("tooltip.info.07", "390%"), text.info(7, "390%"));
        assertEquals(text.tr("tooltip.structure.01"), text.structure(1));
        assertEquals(text.tr("tooltip.structure.10"), text.structure(10));
        assertEquals(text.tr("tooltip.structure.16"), text.structure(16));
        assertThrows(IllegalArgumentException.class, () -> text.info(0));
    }

    @Test
    void generatedTranslationsMatchControllerGuiAndRecipeKeys() throws IOException {
        var text = new MachineText(TST_SwelegfyrBlastFurnace.MACHINE_ID);
        var furnace = TstConfig.read(new ConfigFiles(), "1.0").machines.get(Settings.class);
        for (String locale : new String[] { "en_US", "zh_CN" }) {
            Properties lang = translations(locale);
            for (Message message : Message.values()) assertTrue(lang.containsKey(message.key()), message.name());
            assertTrue(lang.containsKey(text.key("result.rapid_heating")));
            assertFalse(lang.containsKey(text.key("waila.recipe_heat")));
            assertFalse(lang.containsKey(Message.MAX_HEAT.key() + ".scan"));
            assertScannerReading(lang, Message.RECIPE_HEAT, "3600K");
            assertScannerReading(lang, Message.CURRENT_HEAT, "3800K§f + [§c5K§f]§r");
            assertTrue(lang.containsKey(text.key("tooltip.machine_type")));
            assertTrue(lang.containsKey(text.key("tooltip.controller")));
            for (int i = 1; i <= 16; i++) {
                String number = i < 10 ? "0" + i : Integer.toString(i);
                assertTrue(lang.containsKey(text.key("structure." + number)), locale + " structure " + number);
                if (i <= 9) assertTrue(lang.containsKey(text.key("info." + number)), locale + " info " + number);
            }
            assertFalse(lang.containsKey("info.06"));
            assertFalse(lang.containsKey("name"));
            String parallel = String
                .format(lang.getProperty(text.key("info.06")), furnace.normal.parallel, furnace.passive.parallel);
            assertTrue(parallel.contains("4096x"));
            assertTrue(parallel.contains("256x"));
            String speed = String.format(lang.getProperty(text.key("info.07")), furnace.normal.speedPercent());
            assertTrue(speed.contains("390%"));
        }
    }

    @Test
    void pressureFormerAndApiaryUseGeneratedTranslations() throws IOException {
        var machines = TstConfig.read(new ConfigFiles(), "1.0").machines;
        var apiary = machines.get(TST_SpaceApiary.Settings.class);
        var formerText = new MachineText(GT_TileEntity_MagneticDrivePressureFormer.MACHINE_ID);
        var apiaryText = new MachineText(TST_SpaceApiary.MACHINE_ID);
        for (String locale : new String[] { "en_US", "zh_CN" }) {
            Properties lang = translations(locale);
            for (var message : GT_TileEntity_MagneticDrivePressureFormer.Message.values()) {
                assertScannerReading(lang, message, "12");
            }
            for (int mode = 0; mode < 4; mode++) assertTrue(lang.containsKey(formerText.key("mode." + mode)));
            assertTrue(lang.containsKey(formerText.key("tooltip.controller")));
            assertTrue(lang.containsKey(formerText.key("structure.02")));
            String extruder = String.format(lang.getProperty(formerText.key("info.04")), "2.75", "HSS-G");
            assertTrue(extruder.contains("2.75") && extruder.contains("HSS-G"));
            assertTrue(lang.containsKey(TST_SpaceApiary.Message.PROGRESS.key()));
            assertFalse(lang.containsKey(TST_SpaceApiary.Message.PROGRESS.key() + ".scan"));
            assertFalse(
                lang.getProperty(apiaryText.key("info.09"))
                    .contains("DNA"));
            for (var tier : new TST_SpaceApiary.Settings.Tier[] { apiary.mk1, apiary.mk2, apiary.mk3, apiary.mk4 }) {
                assertEquals(apiaryText.key("tier." + tier.number + ".name"), tier.nameKey);
                assertTrue(lang.containsKey(tier.nameKey));
                assertTrue(
                    String.format(lang.getProperty(apiaryText.key("info.08")), tier.dna)
                        .contains(tier.dna + "L"));
                assertTrue(
                    String.format(lang.getProperty(apiaryText.key("info.10")), tier.parallel)
                        .contains(Integer.toString(tier.parallel)));
            }
        }
    }

    @Test
    void customMachineSettingsAppearInBothLanguages() throws IOException {
        ConfigFiles files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("advancedmegaoilcracker", "parallel", 65536);
        cfg.get("advancedmegaoilcracker", "speedMultiplier", 2.75);
        cfg.get("advancedmegaoilcracker", "perfectOverclock", true);
        cfg.get("megamacerator", "tier1Parallel", 32);
        cfg.get("megamacerator", "tier2Parallel", 8192);
        cfg.get("megamacerator", "speedMultiplier", 4.5);
        cfg.get("megamacerator", "perfectOverclock", true);
        cfg.get("vacuumfilterextractor", "euMultiplier", 0.625);
        var machines = TstConfig.read(files, "1.0").machines;
        var cracker = machines.get(TST_AdvancedMegaOilCracker.Settings.class);
        var macerator = machines.get(TST_MegaMacerator.Settings.class);
        var extractor = machines.get(TST_VacuumFilterExtractor.Settings.class);
        assertEquals(65536, cracker.parallel);
        assertTrue(cracker.perfectOverclock);
        assertTrue(macerator.perfectOverclock);
        var oil = new MachineText(TST_AdvancedMegaOilCracker.MACHINE_ID);
        var mill = new MachineText(TST_MegaMacerator.MACHINE_ID);
        var vacuum = new MachineText(TST_VacuumFilterExtractor.MACHINE_ID);
        for (String locale : new String[] { "en_US", "zh_CN" }) {
            Properties lang = translations(locale);
            assertScannerReading(lang, TST_AdvancedMegaOilCracker.Message.GLASS_TIER, "10");
            assertScannerReading(lang, TST_MegaMacerator.Message.GLASS_TIER, "12");
            assertScannerReading(lang, TST_MegaMacerator.Message.BLOCK_LEVEL, "2");
            assertTrue(lang.containsKey(vacuum.key("mode.0")));
            assertTrue(lang.containsKey(vacuum.key("mode.1")));
            String coilCondition = lang.getProperty(oil.key("info.06"), "");
            assertTrue(coilCondition.contains("en_US".equals(locale) ? "Hypogen" : "海珀珍"));
            assertFalse(lang.containsKey(oil.key("info.07")));
            assertFalse(lang.containsKey("tst.machine.MegaDigester.tooltip.info.02"));
            assertFalse(lang.containsKey("tst.machine.Scavenger.tooltip.info.05"));
            assertTrue(
                String.format(lang.getProperty(oil.key("info.04")), MachineText.percent(cracker.speedMultiplier))
                    .contains("275%"));
            assertTrue(
                String.format(lang.getProperty(mill.key("info.06")), MachineText.percent(macerator.speedMultiplier))
                    .contains("450%"));
            assertTrue(
                String.format(lang.getProperty(vacuum.key("info.04")), MachineText.percent(extractor.euMultiplier))
                    .contains("62.5%"));
            String limits = String.format(
                lang.getProperty(mill.key("info.03")),
                macerator.tier1Parallel,
                macerator.tier2Parallel,
                Integer.MAX_VALUE);
            assertTrue(limits.contains("32 / 8192 / 2147483647"));
        }
    }

    @Test
    void transformerParallelLeavesCoilSpeedAndCoolingOverclockToTheStructure() throws IOException {
        var defaults = TstConfig.read(new ConfigFiles(), "1.0").machines;
        assertEquals(
            256,
            defaults.processing(TST_HyperSpacetimeTransformer.class)
                .parallelOr(1, 0));

        var files = new ConfigFiles();
        files.get(Part.MACHINES)
            .get("hyperspacetimetransformer", "parallel", 613);
        var machines = TstConfig.read(files, "1.0").machines;
        var settings = machines.get(TST_HyperSpacetimeTransformer.Settings.class);
        var processing = machines.processing(TST_HyperSpacetimeTransformer.class);
        assertEquals(613, processing.parallelOr(1, 0));
        assertEquals(0.25f, processing.durationOr(0.25f, 0));
        assertTrue(processing.perfectOverclockOr(true));
        assertFalse(processing.perfectOverclockOr(false));
        for (String locale : new String[] { "en_US", "zh_CN" }) {
            String line = translations(locale).getProperty(settings.text.key("info.02"));
            assertTrue(
                String.format(line, settings.parallel)
                    .contains("§6613§7"));
        }
    }

    @Test
    void biosphereTooltipsDistinguishModeSpeedFromCultureEfficiency() throws IOException {
        var defaults = TstConfig.read(new ConfigFiles(), "1.0").machines.get(TST_BiosphereIII.Settings.class);
        float[] original = { 2f, 1f, 4f, 4f };
        for (int mode = 0; mode < original.length; mode++) {
            assertEquals(original[mode], defaults.speedMultiplier(mode));
        }

        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("biosphereiii", "vatSpeedMultiplier", 1.25d);
        cfg.get("biosphereiii", "automatedVatSpeedMultiplier", 0.5d);
        cfg.get("biosphereiii", "brewingSpeedMultiplier", 3.5d);
        cfg.get("biosphereiii", "fermentingSpeedMultiplier", 5.25d);
        var settings = TstConfig.read(files, "1.0").machines.get(TST_BiosphereIII.Settings.class);
        String[] lines = { "info.02", "info.05", "info.09", "info.09" };
        String[] speeds = { "125%", "50%", "350%", "525%" };
        for (String locale : new String[] { "en_US", "zh_CN" }) {
            var lang = translations(locale);
            String normal = String.format(lang.getProperty(settings.text.key("info.04")), 1001);
            String automated = String.format(lang.getProperty(settings.text.key("info.08")), 1601, 600);
            assertTrue(normal.contains("1001x"));
            assertTrue(automated.contains("1601x") && automated.indexOf("600x") > automated.indexOf("1601x"));
            assertFalse(automated.contains("%"));
            for (int mode = 0; mode < lines.length; mode++) {
                String line = lang.getProperty(settings.text.key(lines[mode]));
                String speed = MachineText.percent(settings.speedMultiplier(mode));
                assertTrue(
                    String.format(line, speed)
                        .contains(speeds[mode]));
            }
        }
    }

    @Test
    void conditionalOverclockTooltipsDistinguishFieldAndCasingTiers() throws IOException {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("spacescaler", "tier1Speed", 3);
        cfg.get("spacescaler", "higherTierSpeed", 19);
        var machines = TstConfig.read(files, "1.0").machines;
        var scaler = machines.get(GT_TileEntity_SpaceScaler.Settings.class);
        var tentacle = machines.get(TST_IndistinctTentacle.Settings.class).text;
        for (String locale : new String[] { "en_US", "zh_CN" }) {
            var lang = translations(locale);
            boolean en = "en_US".equals(locale);
            String normal = String.format(lang.getProperty(scaler.text.key("info.04")), scaler.tier1Speed);
            String perfect = String.format(lang.getProperty(scaler.text.key("info.05")), scaler.higherTierSpeed);
            assertTrue(normal.contains("T1") && normal.contains("§c3x§7"));
            assertTrue(normal.contains(en ? "standard overclocking" : "普通超频"));
            assertTrue(perfect.contains("T2+") && perfect.contains("§c19x§7"));
            assertTrue(perfect.contains(en ? "perfect overclocking" : "无损超频"));
            assertTrue(
                lang.getProperty(tentacle.key("info.05"))
                    .contains(en ? "one tier below" : "低 1 级"));
            String wired = lang.getProperty(tentacle.key("info.06"));
            assertTrue(wired.contains(en ? "wired mode" : "有线模式"));
            assertTrue(wired.contains(en ? "at least one tier above" : "至少高 1 级"));
        }
    }

    @Test
    void voltageTierSpeedsPreserveTheOriginalDurationFactors() {
        var machines = TstConfig.read(new ConfigFiles(), "1.0").machines;
        assertTierDuration(
            0.9f,
            machines.get(GT_TileEntity_PhysicalFormSwitcher.Settings.class).speedPerVoltageTier,
            "10%");
        assertTierDuration(0.8f, machines.get(GT_TileEntity_MagneticMixer.Settings.class).speedPerVoltageTier, "20%");
        assertTierDuration(
            0.75f,
            machines.get(GT_TileEntity_MagneticDomainConstructor.Settings.class).speedPerVoltageTier,
            "25%");
        assertTierDuration(0.9f, machines.get(GT_TileEntity_HolySeparator.Settings.class).speedPerVoltageTier, "10%");
        assertTierDuration(
            0.9f,
            machines.get(GT_TileEntity_MoleculeDeconstructor.Settings.class).speedPerVoltageTier,
            "10%");
        assertTierDuration(0.85f, machines.get(GT_TileEntity_Silksong.Settings.class).speedPerVoltageTier, "15%");
        assertEquals(0.8d, 1d / machines.get(TST_Scavenger.Settings.class).speedPerVoltageTier);
    }

    private static void assertTierDuration(float duration, float speed, String reduction) {
        assertEquals(duration, 1f / speed);
        assertEquals(reduction, MachineText.durationReduction(speed));
    }

    @Test
    void machinesKeepTheirTierTablesAndIndependentModeValues() {
        var machines = TstConfig.read(new ConfigFiles(), "1.0").machines;
        var photon = machines.get(GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster.Settings.class);
        assertEquals(256, photon.laserParallel);
        assertEquals(16, photon.photonParallel);
        assertEquals(2, photon.laserSpeedMultiplier);
        assertEquals(1, photon.photonSpeedMultiplier);
        assertArrayEquals(
            new int[] { 100, 200, 300, 400, 500, 1000, 2000, 4000, 7000, 10000, 14000, 19000, 25000, 32000 },
            photon.upgradeSpeedIncrements);
        var chemical = machines.get(GT_TileEntity_IntensifyChemicalDistorter.Settings.class);
        assertEquals(16, chemical.icdParallel);
        assertEquals(1024, chemical.lcrParallel);
        var center = machines.get(TST_ManufacturingCenter.Settings.class);
        assertEquals((double) 0.2f, center.baseSpeedBonus);
        assertEquals((double) 0.15f, center.powerReductionPerCoreTier);
        assertEquals(4, machines.get(GT_TileEntity_MiracleTop.Settings.class).speedPerRing);
        assertEquals(10, machines.get(GT_TileEntity_SpaceScaler.Settings.class).higherTierSpeed);
        var door = machines.get(TST_MiracleDoor.Settings.class);
        assertEquals(512, (int) (20 * door.absSeconds));
        assertEquals(1280, (int) (20 * door.ebfSeconds));
        assertEquals(1, door.absEuMultiplier);
        assertEquals(2, door.ebfEuMultiplier);
        assertTrue(machines.get(TST_MegaDigester.Settings.class).enabled);
        assertTrue(machines.get(TST_IndustrialMagnetarSeparator.Settings.class).enabled);
    }

    @Test
    void chemicalBathAndAstralArrayKeepTheirDefaults() {
        var machines = TstConfig.read(new ConfigFiles(), "1.0").machines;
        var crystal = machines.get(GTCM_CrystallineInfinitier.Settings.class);
        assertEquals(4, crystal.speedMultiplier(0));
        assertEquals(1, crystal.speedMultiplier(1));
        assertEquals(16, crystal.speedMultiplier(2));
        var tentacle = machines.get(TST_IndistinctTentacle.Settings.class);
        assertEquals(512, tentacle.wirelessTicks);
        assertEquals(20, tentacle.astralArrayTicks);
        assertEquals(64, tentacle.astralArrayEuMultiplier);
    }

    @Test
    void chemicalBathAndAstralArraySurviveRestart(@TempDir Path dir) throws IOException {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("crystallineinfinitier", "autoclaveSpeedMultiplier", 5);
        cfg.get("crystallineinfinitier", "crystalSpeedMultiplier", 3);
        cfg.get("crystallineinfinitier", "chemicalBathSpeedMultiplier", 12);
        cfg.get("indistincttentacle", "wirelessTicks", 420);
        cfg.get("indistincttentacle", "astralArrayTicks", 35);
        cfg.get("indistincttentacle", "astralArrayEuMultiplier", 19);
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        TstConfig.read(files, "1.0");
        files.save(original);

        var machines = TstConfig.read(ConfigFiles.open(original, ForgeTestFile::new), "1.0").machines;
        var crystal = machines.get(GTCM_CrystallineInfinitier.Settings.class);
        assertEquals(5, crystal.speedMultiplier(0));
        assertEquals(3, crystal.speedMultiplier(1));
        assertEquals(12, crystal.speedMultiplier(2));
        var tentacle = machines.get(TST_IndistinctTentacle.Settings.class);
        assertEquals(420, tentacle.wirelessTicks);
        assertEquals(35, tentacle.astralArrayTicks);
        assertEquals(19, tentacle.astralArrayEuMultiplier);

        var crystalText = new MachineText(GTCM_CrystallineInfinitier.MACHINE_ID);
        var tentacleText = new MachineText(TST_IndistinctTentacle.MACHINE_ID);
        for (String locale : new String[] { "en_US", "zh_CN" }) {
            var lang = translations(locale);
            String speeds = String.format(
                lang.getProperty(crystalText.key("info.06")),
                MachineText.percent(crystal.autoclaveSpeedMultiplier),
                MachineText.percent(crystal.crystalSpeedMultiplier),
                MachineText.percent(crystal.chemicalBathSpeedMultiplier));
            assertTrue(speeds.contains("500%") && speeds.contains("300%") && speeds.contains("1200%"), speeds);
            String astral = String.format(
                lang.getProperty(tentacleText.key("structure.09")),
                tentacle.astralArrayTicks / 20d,
                tentacle.astralArrayEuMultiplier);
            assertTrue(astral.contains("1.75") && astral.contains("19"), astral);
        }
    }

    @Test
    void sourceMachinesAndBottledChaosShareTierCalculations() {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("crystallineinfinitier", "parallelMultiplier", 3);
        cfg.get("manufacturingcenter", "parallelPerVoltageTier", 7);
        cfg.get("manufacturingcenter", "baseSpeedBonus", 0.5);
        cfg.get("manufacturingcenter", "speedPerCoreTier", 0.25);
        cfg.get("manufacturingcenter", "powerReductionPerCoreTier", 0.125);
        cfg.get("industrialmagnetarseparator", "parallelMultiplier", 13);
        cfg.get("megamacerator", "tier1Parallel", 17);
        cfg.get("megamacerator", "tier2Parallel", 65);
        cfg.get("megamacerator", "speedMultiplier", 4d);
        var machines = TstConfig.read(files, "1.0").machines;

        assertEquals(
            90,
            machines.get(GTCM_CrystallineInfinitier.Settings.class)
                .parallel(2, 3, 5));
        assertEquals(
            39,
            machines.get(TST_IndustrialMagnetarSeparator.Settings.class)
                .parallel(3));
        var center = machines.get(TST_ManufacturingCenter.Settings.class);
        assertEquals(21, center.parallel(3));
        assertEquals(1d / 1.5, center.durationMultiplier(5));
        assertEquals(0.5, center.durationMultiplier(7));
        assertEquals(1d, center.euMultiplier(5));
        assertEquals(0.75, center.euMultiplier(7));

        var macerator = machines.get(TST_MegaMacerator.Settings.class);
        assertEquals(17, macerator.parallel(1));
        assertEquals(65, macerator.parallel(2));
        assertEquals(Integer.MAX_VALUE, macerator.parallel(3));
        assertEquals(1f, macerator.durationMultiplier(7, 7));
        assertEquals(0.25f, macerator.durationMultiplier(8, 7));
        assertEquals(0.25f, macerator.durationMultiplier(12, 14));
    }

    @Test
    void manufacturingCenterKeepsPositivePowerAtTheHighestCoreTier() {
        var files = new ConfigFiles();
        files.get(Part.MACHINES)
            .get("manufacturingcenter", "powerReductionPerCoreTier", 0.3333333d);
        var center = TstConfig.read(files, "1.0").machines.get(TST_ManufacturingCenter.Settings.class);
        assertTrue(center.euMultiplier(8) > 0);
        assertTrue(center.euMultiplier(8) < 0.000001);
    }

    @Test
    void sourcePowerMultipliersDoNotRoundUpExactEnergyCosts() {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("vacuumfilterextractor", "euMultiplier", 0.3d);
        cfg.get("magneticdrivepressureformer", "euMultiplier", 0.6d);
        var machines = TstConfig.read(files, "1.0").machines;
        assertEquals(8d, Math.ceil(10 * machines.get(TST_IndustrialMagnetarSeparator.Settings.class).euMultiplier));
        assertEquals(6d, Math.ceil(10 * machines.get(TST_Scavenger.Settings.class).euMultiplier));
        assertEquals(3d, Math.ceil(10 * machines.get(TST_VacuumFilterExtractor.Settings.class).euMultiplier));
        var former = machines.get(GT_TileEntity_MagneticDrivePressureFormer.Settings.class);
        assertEquals(6d, Math.ceil(10 * former.euMultiplier));
    }

    @Test
    void voltageTierParallelLimitsSaturateBeforeConversionToInt() {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("manufacturingcenter", "parallelPerVoltageTier", Integer.MAX_VALUE);
        cfg.get("industrialmagnetarseparator", "parallelMultiplier", Integer.MAX_VALUE - 1);
        var machines = TstConfig.read(files, "1.0").machines;
        assertEquals(
            Integer.MAX_VALUE,
            machines.get(TST_ManufacturingCenter.Settings.class)
                .parallel(2));
        assertEquals(
            Integer.MAX_VALUE,
            machines.get(TST_IndustrialMagnetarSeparator.Settings.class)
                .parallel(2));
    }

    @Test
    void customValuesReachCraftingSwitchesAndUpgradeBlocks() {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("megadigester", "enabled", false);
        cfg.get("industrialmagnetarseparator", "enabled", false);
        cfg.get("holyseparator", "speedPerVoltageTier", 2.5);
        cfg.get("intensifychemicaldistorter", "lcrParallel", 252);
        cfg.get("miracledoor", "ebfEuMultiplier", 7);
        int[] upgrades = new int[14];
        upgrades[13] = 12345;
        cfg.get("precisehighenergyphotonicquantummaster", "upgradeSpeedIncrements", upgrades);
        var machines = TstConfig.read(files, "1.0").machines;
        assertFalse(machines.get(TST_MegaDigester.Settings.class).enabled);
        assertFalse(machines.get(TST_IndustrialMagnetarSeparator.Settings.class).enabled);
        assertEquals(2.5f, machines.get(GT_TileEntity_HolySeparator.Settings.class).speedPerVoltageTier);
        assertEquals(252, machines.get(GT_TileEntity_IntensifyChemicalDistorter.Settings.class).lcrParallel);
        assertEquals(7, machines.get(TST_MiracleDoor.Settings.class).ebfEuMultiplier);
        assertEquals(
            12345,
            machines
                .get(GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster.Settings.class).upgradeSpeedIncrements[13]);
    }

    @Test
    void controllerLookupUsesTheRegisteredSettingsAndRejectsUnknownClasses() {
        var files = new ConfigFiles();
        files.get(Part.MACHINES)
            .get("megaegggenerator", "enabled", false);
        files.get(Part.THAUMCRAFT)
            .get("industrialmagicmatrix", "enabled", false);
        var machines = TstConfig.read(files, "1.0").machines;

        assertFalse(machines.isCraftingEnabled(GT_TileEntity_MegaEggGenerator.class));
        assertTrue(machines.isCraftingEnabled(GT_TileEntity_MiracleTop.class));
        assertTrue(machines.isCraftingEnabled(TST_NetherInterface.class));
        assertFalse(machines.isCraftingEnabled(GT_TileEntity_IndustrialMagicMatrix.class));
        assertTrue(machines.isCraftingEnabled(TST_SkypiercerTower.class));
        assertThrows(IllegalArgumentException.class, () -> machines.isCraftingEnabled(MachineConfigTest.class));
    }

    @Test
    void controllerLookupCombinesLocalAndSystemSwitches() {
        for (int mask = 0; mask < 8; mask++) {
            boolean dsp = (mask & 1) != 0;
            boolean modular = (mask & 2) != 0;
            boolean local = (mask & 4) != 0;
            var files = new ConfigFiles();
            var sphere = files.get(Part.DSP);
            sphere.get("dsp", "enabled", dsp);
            sphere.get("strangematteraggregator", "enabled", local);
            sphere.get("dsplauncher", "enabled", local);
            var modules = files.get(Part.MODULAR);
            modules.get("modularizedmachinestuffs", "EnableModularizedMachineSystem", modular);
            modules.get("bottledchaos", "enabled", local);
            var machines = TstConfig.read(files, "1.0").machines;

            assertEquals(local, machines.get(TST_StrangeMatterAggregator.Settings.class).enabled);
            assertEquals(local && dsp && modular, machines.isCraftingEnabled(TST_StrangeMatterAggregator.class));
            assertEquals(local && dsp, machines.isCraftingEnabled(TST_DSPLauncher.class));
            assertEquals(dsp, machines.isCraftingEnabled(TST_DSPReceiver.class));
            assertEquals(dsp, machines.isCraftingEnabled(TST_ArtificialStar.class));
            assertEquals(local && modular, machines.isCraftingEnabled(MM_BottledChaos.class));
            assertEquals(modular, machines.isCraftingEnabled(MM_MassFabricatorGenesis.class));
            assertEquals(modular, machines.isCraftingEnabled(MM_LargeNeutronOscillator.class));
            assertEquals(
                modular,
                machines.isCraftingEnabled(MM_DimensionallyTranscendentMatterPlasmaForgePrototypeMK2.class));
        }
    }

    @Test
    void starRequiresTheMeteorMinerInTheSameConfiguration() {
        var files = new ConfigFiles();
        files.get(Part.MACHINES)
            .get("meteorminer", "enabled", false);
        var disabled = TstConfig.read(files, "1.0").machines;
        var defaults = TstConfig.read(new ConfigFiles(), "1.0").machines;
        assertTrue(defaults.isCraftingEnabled(TST_StarThatNeverWas.class));
        assertTrue(disabled.get(TST_StarThatNeverWas.Settings.class).enabled);
        assertFalse(disabled.isCraftingEnabled(TST_StarThatNeverWas.class));
    }

    @Test
    void disabledCraftingDefaultCanBeOverridden() {
        class OptionalMachine extends MachineSettings {

            OptionalMachine(ConfigFiles files) {
                super(files.reader(Part.MACHINES), "OptionalMachine", Crafting.DISABLED);
            }
        }

        assertFalse(new OptionalMachine(new ConfigFiles()).enabled);
        var files = new ConfigFiles();
        files.get(Part.MACHINES)
            .get("optionalmachine", "enabled", true);
        assertTrue(new OptionalMachine(files).enabled);
    }

    @Test
    void controllerDefaultsAndCompanionHatches() {
        var files = new ConfigFiles();
        var config = TstConfig.read(files, "1.0");
        var machines = config.machines;
        assertTrue(config.systems.dysonSphere.enabled);
        assertTrue(machines.get(GT_TileEntity_MiracleTop.Settings.class).enabled);
        assertTrue(machines.get(TST_StrangeMatterAggregator.Settings.class).enabled);
        assertTrue(machines.get(TST_MegaCraftingCenter.Settings.class).enabled);
        assertTrue(machines.get(TST_NetherInterface.Settings.class).enabled);
        assertFalse(machines.get(TST_IncompactCyclotron.Settings.class).perfectOverclock);
        assertFalse(
            files.get(Part.MACHINES)
                .hasKey("intensifychemicaldistorter", "defaultMode"));
        assertFalse(
            files.get(Part.THAUMCRAFT)
                .hasKey("bloodyhell", "enableBloodHatch"));
        assertFalse(
            files.get(Part.MACHINES)
                .hasKey("aestoragecellinputbus", "enabled"));
        assertFalse(
            files.get(Part.MACHINES)
                .hasKey("infiniteairhatch", "enabled"));
        var machineFile = files.get(Part.MACHINES);
        assertFalse(machineFile.hasKey("crystallineinfinitier", "perfectCrystalRecipeNonCyclized"));
        assertFalse(machineFile.hasKey("extremecraftcenter", "enableRecipes"));
        var moduleFile = files.get(Part.MODULAR);
        assertFalse(moduleFile.hasKey("bottledchaos", "EasySkip"));
        assertFalse(moduleFile.hasKey("bottledchaos", "CycleRecipes"));
        assertFalse(moduleFile.hasKey("bottledchaos", "OneStep"));
        var chaos = machines.get(MM_BottledChaos.Settings.class);
        assertEquals(20, chaos.chainedProcessingSeconds);
        assertEquals(5, chaos.minimumOverclockSeconds);
    }

    @Test
    void machineOptionsSurviveDisabledSystems(@TempDir Path dir) throws IOException {
        var files = new ConfigFiles();
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        files.get(Part.DSP)
            .get("dsp", "enabled", false);
        var cfg = files.get(Part.MACHINES);
        var modules = files.get(Part.MODULAR);
        modules.get("modularizedmachinestuffs", "EnableModularizedMachineSystem", false);
        cfg.get("netherinterface", "enabled", false);
        cfg.get("incompactcyclotron", "perfectOverclock", true);
        modules.get("bottledchaos", "BottledChaosChainedProcessingSeconds", 27);
        modules.get("bottledchaos", "BottledChaosMinimumOverclockSeconds", 4);
        TstConfig.read(files, "1.0");
        files.save(original);

        var config = TstConfig.read(ConfigFiles.open(original, ForgeTestFile::new), "1.0");
        assertFalse(config.systems.dysonSphere.enabled);
        assertFalse(config.machines.controllers.enabled);
        assertTrue(config.machines.get(TST_StrangeMatterAggregator.Settings.class).enabled);
        assertFalse(config.machines.get(TST_NetherInterface.Settings.class).enabled);
        assertFalse(config.machines.isCraftingEnabled(TST_NetherInterface.class));
        assertTrue(config.machines.get(TST_IncompactCyclotron.Settings.class).perfectOverclock);
        var chaos = config.machines.get(MM_BottledChaos.Settings.class);
        assertTrue(chaos.enabled);
        assertEquals(27, chaos.chainedProcessingSeconds);
        assertEquals(4, chaos.minimumOverclockSeconds);
    }

    @Test
    void controllerSwitchesSurviveRestartWithoutOverwritingTheirParents(@TempDir Path dir) throws IOException {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        ConfigFiles files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        var modules = files.get(Part.MODULAR);
        modules.get("modularizedmachinestuffs", "EnableModularizedMachineSystem", false);
        modules.get("massfabricatorgenesis", "enabled", false);
        var thaumcraft = files.get(Part.THAUMCRAFT);
        thaumcraft.get("starthatneverwas", "enabled", false);
        thaumcraft.get("ecospheresimulator", "enabled", false);
        thaumcraft.get("industrialmagicmatrix", "enabled", false);
        cfg.get("astralcomputingarray", "enabled", false);
        files.get(Part.DSP)
            .get("dsplauncher", "enabled", false);
        TstConfig.read(files, "1.0");
        files.save(original);

        ConfigFiles loaded = ConfigFiles.open(original, ForgeTestFile::new);
        var config = TstConfig.read(loaded, "1.0");
        var machines = config.machines;
        assertFalse(machines.controllers.enabled);
        assertEquals(Integer.MAX_VALUE, machines.controllers.parallelForTier(VoltageIndex.MAX));
        assertEquals(256, machines.controllers.speedForTier(VoltageIndex.MAX));
        assertEquals(0.25, machines.controllers.powerForTier(VoltageIndex.MAX));
        assertFalse(machines.get(MM_MassFabricatorGenesis.Settings.class).enabled);
        assertTrue(machines.get(MM_BottledChaos.Settings.class).enabled);
        assertFalse(machines.isCraftingEnabled(TST_StarThatNeverWas.class));
        assertTrue(machines.get(TST_LaserMeteorMiner.Settings.class).enabled);
        assertFalse(machines.get(TST_EcoSphereSimulator.Settings.class).enabled);
        assertFalse(machines.get(TST_Computer.Settings.class).enabled);
        assertFalse(machines.get(TST_DSPLauncher.Settings.class).enabled);
        assertTrue(machines.get(TST_DSPReceiver.Settings.class).enabled);
        assertFalse(machines.get(GT_TileEntity_IndustrialMagicMatrix.Settings.class).enabled);
        var categories = loaded.get(Part.MACHINES)
            .getCategoryNames();
        assertFalse(categories.contains("industrialmagicmatrix"));
        assertFalse(categories.contains("starthatneverwas"));
        assertFalse(categories.contains("ecospheresimulator"));
    }

    @Test
    void craftingSwitchesKeepRuntimeSettingsIndependent() {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("processingarray", "enabled", false);
        cfg.get("indistincttentacle", "enablePrototype", false);
        cfg.get("extremecraftcenter", "maxMagnification", 8192);
        cfg.get("tstdisassembler", "ticksPerItem", 25);
        cfg.get("lightningspire", "safePowerGeneration", true);
        var machines = TstConfig.read(files, "1.0").machines;
        assertFalse(machines.get(TST_ProcessingArray.Settings.class).enabled);
        assertFalse(machines.get(TST_IndistinctTentacle.Settings.class).enablePrototype);
        var crafting = machines.get(TST_MegaCraftingCenter.Settings.class);
        assertTrue(machines.isCraftingEnabled(TST_MegaCraftingCenter.class));
        assertEquals(8192, crafting.maxMagnification);
        assertEquals(25, machines.get(TST_Disassembler.Settings.class).ticksPerItem);
        assertTrue(machines.get(GTCM_LightningSpire.Settings.class).safePowerGeneration);
        assertTrue(machines.get(MM_LargeNeutronOscillator.Settings.class).enabled);
        assertTrue(machines.get(TST_CoreDeviceOfHumanPowerGenerationFacility.Settings.class).enabled);
    }

    @Test
    void defaultsPreserveFuelLimitsWirelessCyclesAndNaniteSpeeds() {
        var machines = TstConfig.read(new ConfigFiles(), "1.0").machines;
        assertEquals(
            0.25d,
            machines.get(MM_DimensionallyTranscendentMatterPlasmaForgePrototypeMK2.Settings.class).minFuelMultiplier);
        assertEquals(16, machines.get(TST_MicroSpaceTimeFabricatorio.Settings.class).parallel);
        assertEquals(128, machines.get(TST_DeployedNanoCore.Settings.class).wirelessTicks);
        assertEquals(128, machines.get(TST_ThermalEnergyDevourer.Settings.class).wirelessTicks);
        assertEquals(64, machines.get(TST_BallLightning.Settings.class).wirelessTicks);
        var atelier = machines.get(TST_HephaestusAtelier.Settings.class);
        assertEquals(256, atelier.tier2WirelessTicks);
        assertEquals(20, atelier.tier3WirelessTicks);
        var matrix = machines.get(TST_IntegratedAssemblyMatrix.Settings.class);
        assertEquals(1.5d, 1d / matrix.baseSpeed);
        assertEquals(1, matrix.silverSpeed);
        assertEquals(2, matrix.goldSpeed);
        assertEquals(512, machines.get(TST_IndistinctTentacle.Settings.class).wirelessTicks);
    }

    @Test
    void eggGeneratorScalesTheCombinedOutputBeforeTruncating() {
        assertEquals(1024L, eggGenerator(0.5).outputEUt(0, 1, 0));
        assertEquals(3072L, eggGenerator(1.5).outputEUt(0, 1, 0));
        assertEquals(40960L, eggGenerator(2.5).outputEUt(0, 0, 1));
        // 51.2 + 204.8 produces 256 EU/t, not 51 + 204.
        var tower = eggGenerator(0.1);
        assertEquals(51L, tower.outputEUt(1, 0, 0));
        assertEquals(256L, tower.outputEUt(1, 1, 0));
    }

    private static GT_TileEntity_MegaEggGenerator.Settings eggGenerator(double multiplier) {
        var files = new ConfigFiles();
        files.get(Part.MACHINES)
            .get("megaegggenerator", "overallMultiplier", multiplier);
        return TstConfig.read(files, "1.0").machines.get(GT_TileEntity_MegaEggGenerator.Settings.class);
    }

    @Test
    void machineDefaultsIncludeGeneratorsMinersAndBloodMagic() {
        var machines = TstConfig.read(new ConfigFiles(), "1.0").machines;
        var tower = machines.get(GT_TileEntity_MegaEggGenerator.Settings.class);
        assertEquals(16384L, tower.infinityEggEu);
        assertEquals(18944L, tower.outputEUt(1, 1, 1));
        assertFalse(tower.allowRotation);
        assertEquals(1000, machines.get(TST_MegaNqReactor.Settings.class).parallel);
        assertEquals(0.4d, machines.get(TST_BeeEngineer.Settings.class).chance);
        assertEquals(24, machines.get(TST_StarcoreMiner.Settings.class).heightLimit);
        assertEquals(60, machines.get(TST_EyeOfWood.Settings.class).secondsPerProcessing);
        assertEquals(40, machines.get(TST_LaserMeteorMiner.Settings.class).cycleTicks);
        assertEquals(1200, machines.get(TST_NetherInterface.Settings.class).cycleTicks);
        assertEquals(1, machines.get(TST_StrangeMatterAggregator.Settings.class).structureLoopBuildingLimit);
        var blood = machines.get(TST_BloodyHell.Settings.class);
        assertTrue(blood.enabled && blood.infiniteDrain);
        var clean = machines.get(TST_CleanRoom.Settings.class);
        assertEquals(30, clean.maxReplacementPercentage);
        assertTrue(clean.allowedBlocks.contains("tile.blockCosmeticOpaque:2"));
        assertEquals(1d, machines.get(GT_MetaTileEntity_Hatch_Air.Settings.class).fillSeconds);
        assertEquals(128, machines.get(TST_AEStorageCellInputBus.Settings.class).maxSegments);
    }

    @Test
    void cleanroomAndSharedInputSettingsSurviveRestart(@TempDir Path dir) throws IOException {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("tstcleanroom", "allowedBlocks", new String[] { "tile.example:2", "tile.test" });
        cfg.get("tstcleanroom", "maxReplacementPercentage", 65);
        cfg.get("aestoragecellinputbus", "maxSegments", 512);
        cfg.get("infiniteairhatch", "fillSeconds", 2.5d);
        cfg.get("starcoreminer", "heightLimit", 255);
        files.get(Part.THAUMCRAFT)
            .get("bloodyhell", "enabled", false);
        TstConfig.read(files, "1.0");
        files.save(original);
        Path folder = dir.resolve("TwistSpaceTechnology");
        assertFalse(Files.exists(folder.resolve("legacy")));
        String text = new String(Files.readAllBytes(folder.resolve("Machines.cfg")), StandardCharsets.UTF_8);
        assertTrue(text.contains("超级存储输入总线(ME)"));
        assertTrue(text.contains("超级存储输入仓(ME)"));
        assertEquals(text.indexOf("I:maxSegments="), text.lastIndexOf("I:maxSegments="));
        var machines = TstConfig.read(ConfigFiles.open(original, ForgeTestFile::new), "1.0").machines;
        var clean = machines.get(TST_CleanRoom.Settings.class);
        assertEquals(65, clean.maxReplacementPercentage);
        assertEquals(2, clean.allowedBlocks.size());
        assertTrue(clean.allowedBlocks.contains("tile.example:2"));
        assertFalse(clean.allowedBlocks.contains("BW_GlasBlocks"));
        assertEquals(512, machines.get(TST_AEStorageCellInputBus.Settings.class).maxSegments);
        assertEquals(2.5d, machines.get(GT_MetaTileEntity_Hatch_Air.Settings.class).fillSeconds);
        assertEquals(255, machines.get(TST_StarcoreMiner.Settings.class).heightLimit);
        assertFalse(machines.get(TST_BloodyHell.Settings.class).enabled);
    }

    @Test
    void miracleTopKeepsWirelessAndRenderingDefaultsInMachines() {
        var defaults = TstConfig.read(new ConfigFiles(), "1.0").machines.get(GT_TileEntity_MiracleTop.Settings.class);
        assertEquals(64, defaults.wirelessBatchTicks);
        assertEquals(
            Arrays.asList("dreamcraft:PlanckCircuit", "gregtech:gt.metaitem.03:32279"),
            defaults.completionUpgradeRequiredOutputs);
        assertTrue(defaults.structureAnimation);
        assertEquals(3.5F, defaults.sphereRadius);
        assertEquals(0.2F, defaults.sailsTurningSpeed);
        assertEquals(200, defaults.sailsTwistWait);

        var machines = TestMachineConfig.read(file -> {
            file.get("miracletop", "enabled", false);
            file.get("miracletop", "wirelessBatchTicks", 80);
            file.get("miracletop", "completionUpgradeRequiredOutputs", new String[] { "mod:item:42" });
            file.get("miracletop", "structureAnimation", false);
            file.get("miracletop", "sphereRadius", 7.25);
            file.get("miracletop", "sailsTwistWait", 0);
            file.get("meganqreactor", "parallel", 2048);
        });
        var custom = machines.get(GT_TileEntity_MiracleTop.Settings.class);
        assertFalse(machines.isCraftingEnabled(GT_TileEntity_MiracleTop.class));
        assertEquals(80, custom.wirelessBatchTicks);
        assertEquals(Collections.singletonList("mod:item:42"), custom.completionUpgradeRequiredOutputs);
        assertFalse(custom.structureAnimation);
        assertEquals(7.25F, custom.sphereRadius);
        assertEquals(0, custom.sailsTwistWait);
        assertEquals(2048, machines.get(TST_MegaNqReactor.Settings.class).parallel);
        assertThrows(
            IllegalArgumentException.class,
            () -> TestMachineConfig.read(file -> file.get("miracletop", "wirelessBatchTicks", 0)));
        assertThrows(
            IllegalArgumentException.class,
            () -> TestMachineConfig.read(file -> file.get("miracletop", "sphereRadius", 15.1)));
    }

    @Test
    void generatedStructureScannerAndWailaLinesUseBothLocales() throws IOException {
        for (String locale : new String[] { "en_US", "zh_CN" }) {
            var lang = translations(locale);
            for (String id : MACHINE_IDS) {
                var text = new MachineText(id);
                assertTrue(lang.containsKey(text.key("tooltip.controller")), id);
                assertTrue(lang.containsKey(text.key("info.01")), id);
            }
            for (String id : new String[] { GT_MetaTileEntity_Hatch_Air.MACHINE_ID,
                TST_AEStorageCellInputBus.MACHINE_ID, TST_AEStorageCellInputHatch.MACHINE_ID,
                TST_BloodOrbHatch.MACHINE_ID }) {
                var text = new MachineText(id);
                assertTrue(lang.containsKey(text.key("name")), id);
                assertTrue(lang.containsKey(text.key("info.01")), id);
            }
            assertTrue(lang.containsKey(TST_MegaNqReactor.Message.GUI_RUNTIME_BONUS.key()));
            assertTrue(
                lang.getProperty(TST_LaserMeteorMiner.Message.CURRENT_TIER.key())
                    .contains("%s"));
            assertScannerReading(lang, TST_BloodyHell.Message.STRUCTURE_TIER, "4");
            assertScannerReading(lang, TST_StrangeMatterAggregator.Message.INFO_MERGER_TIER, "3");
            assertTrue(lang.containsKey("tst.shared.waila.current_eu_cost"));
            assertScannerReading(lang, TST_HephaestusAtelier.Message.COIL_TIER, "2");
            assertScannerReading(lang, TST_IndistinctTentacle.Message.COMPONENT_TIER, "12");
            assertScannerReading(lang, TST_MegaCraftingCenter.Message.PATTERN_AMOUNT, "5");
            assertScannerReading(lang, TST_BallLightning.Message.MACHINE_TIER, "3");
            assertScannerReading(lang, GT_TileEntity_HolySeparator.Message.DURATION_MULTIPLIER, "0.9");
            assertScannerReading(
                lang,
                GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster.Message.TOTAL_SPEED_INCREMENT,
                "32000");
            assertScannerReading(lang, TST_ManufacturingCenter.Message.CORE_TIER, "UV");
            assertTrue(lang.containsKey("tst.machine.Silksong.tooltip.structure.01"));
            assertTrue(lang.containsKey("tst.machine.IndustrialMagnetarSeparator.tooltip.structure.01"));
            var overclock = TST_MiracleDoor.Message.CURRENT_OVERCLOCK_PARAMETER;
            assertTrue(lang.containsKey(overclock.key()));
            assertFalse(
                lang.getProperty(overclock.key())
                    .contains("%s"));
            assertEquals(
                "§e" + overclock.tr() + TSTSharedLocalization.Structure.textColon + "§f42",
                overclock.waila("42"));
            String chemical = String
                .format(lang.getProperty("tst.machine.IntensifyChemicalDistorter.tooltip.info.03"), 42, "200%");
            assertTrue(chemical.contains("42x") && chemical.contains("200%"));
        }
    }

    private static Properties translations(String locale) throws IOException {
        String path = "/assets/gtnhcommunitymod/lang/" + locale + ".lang";
        Properties lang = new Properties();
        try (var reader = new InputStreamReader(
            MachineConfigTest.class.getResourceAsStream(path),
            StandardCharsets.UTF_8)) {
            lang.load(reader);
        }
        return lang;
    }

    private static void assertScannerReading(Properties lang, MachineMessage label, String value) {
        var component = (ChatComponentTranslation) IGregTechDeviceInformation.toComponent(label.scan(value));
        assertEquals(label.key() + ".scan", component.getKey());
        String template = lang.getProperty(component.getKey());
        String prefix = "§b" + lang.getProperty(label.key()) + lang.getProperty("tst.shared.structure.text_colon");
        assertEquals(prefix + "%s", template);
        // Exercise chat's component boundaries without replacing the global language table.
        var line = new ChatComponentTranslation(template, component.getFormatArgs());
        assertEquals(prefix + "§6" + value, line.getUnformattedText());
        assertEquals(prefix + "§r§6" + value + "§r", line.getFormattedText());
    }

    @Test
    void wailaKeepsTheLabelAndReadingColorsSeparate() {
        String value = "3800K§f - [§91K§f]§r";
        assertEquals(
            "§e" + Message.CURRENT_HEAT.tr() + TSTSharedLocalization.Structure.textColon + "§f" + value,
            Message.CURRENT_HEAT.waila(value));
    }

    @Test
    void keepsCommonLabelsShortAndPreservesMachineFormulas(@TempDir Path dir) throws IOException {
        ConfigFiles files = new ConfigFiles();
        TstConfig.read(files, "1.0");
        files.save(
            dir.resolve("TwistSpaceTechnology.cfg")
                .toFile());
        Path path = dir.resolve("TwistSpaceTechnology/Machines.cfg");
        String text = new String(Files.readAllBytes(path), StandardCharsets.UTF_8).replace("\r\n", "\n");
        assertTrue(text.startsWith("# Twist Space Technology - Machine settings | 机器设置\n\ngeneral {"));
        for (ConfigText label : new ConfigText[] { ConfigText.ENABLE, ConfigText.MAX_PARALLEL, ConfigText.SPEED,
            ConfigText.POWER }) {
            String lines = label.text.replace(" | ", "\n    # ");
            assertTrue(text.contains("# " + lines + "\n    # [default: "), label.text);
        }
        assertTrue(
            text.contains("# Speed multiplier\n    # 速度倍率\n    # [default: 3.9]\n    D:normalSpeedMultiplier=3.9"));
        assertTrue(text.contains("# Wireless batch duration (ticks)\n    # 无线模式每批耗时（tick）\n    # [default: 64,"));
        assertTrue(
            text.contains(
                "# First outputs requiring the Completion Upgrade (generated recipes only)\n"
                    + "    # 需完备化升级的首个产物 (仅自动生成的配方)\n    # Format | 格式: modid:name[:meta]"));
        assertTrue(text.contains("实际速度倍率 = 模式速度倍率 × (1 + 线圈等级 × 此值)"));
    }

    @Test
    void writesSearchableTitlesAndGroupsBySystem(@TempDir Path dir) throws IOException {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        ConfigFiles files = new ConfigFiles();
        TstConfig settings = TstConfig.read(files, "1.0");
        files.save(original);

        Path folder = dir.resolve("TwistSpaceTechnology");
        String text = new String(Files.readAllBytes(folder.resolve("Machines.cfg")), StandardCharsets.UTF_8);
        text = text.replace("\r\n", "\n");
        assertTrue(text.contains("# [Machine defaults | 机器默认设置]\n\n    # Enable batch mode"));
        assertTrue(text.contains("\n    # [default: false]\n    B:DEFAULT_BATCH_MODE=false"));
        assertTrue(text.contains("\n    # [default: 100, range: 1 to 2147483647]\n    I:DefaultCycleNum_"));
        String modular = new String(Files.readAllBytes(folder.resolve("ModularMachines.cfg")), StandardCharsets.UTF_8)
            .replace("\r\n", "\n");
        String dsp = new String(Files.readAllBytes(folder.resolve("DysonSphere.cfg")), StandardCharsets.UTF_8);
        String thaumcraft = new String(Files.readAllBytes(folder.resolve("Thaumcraft.cfg")), StandardCharsets.UTF_8);
        assertTrue(modular.contains("Bottled Chaos | 瓶中混沌"));
        assertTrue(modular.indexOf("modularizedmachinestuffs {") < modular.indexOf("bottledchaos {"));
        assertTrue(dsp.indexOf("dsp {") < dsp.indexOf("artificialstar {"));
        assertTrue(
            modular.contains("# [Modular machines | 模块化机器]\n\n    # Enable modular machine and module crafting"));
        assertTrue(modular.contains("\n    # [default: true]\n    B:EnableModularizedMachineSystem=true"));
        assertTrue(modular.contains("# [Controller tiers T1 to T8 | 控制器 T1 至 T8]\n\n    # Parallel limit per tier"));
        assertTrue(text.contains("# [Normal mode | 普通模式]\n\n    # Maximum parallel recipes"));
        assertFalse(text.contains("allowed:"));
        assertFalse(text.contains("Mode_Default_"));
        assertTrue(text.contains("D:euMultiplier=0.75"));
        assertTrue(text.contains("[default: 8.0, range: 1.0 to 256.0]"));
        assertFalse(text.contains("DurationMultiplier"));
        assertFalse(modular.contains("每行一级"));
        assertTrue(text.contains("Magnetic Drive Pressure Former | 磁驱压力成型机"));
        assertTrue(text.contains("Swelegfyr Blast Furnace | 熯焱高炉"));
        assertTrue(text.contains("Space Apiary | 太空蜂箱"));
        assertTrue(text.contains("Advanced Mega Oil Cracker | 进阶巨型石油裂化机"));
        assertTrue(text.contains("\"Mini\" Household Cell Fragmentizer | \"小型\"家用破壁机"));
        assertTrue(text.contains("Vacuum Filter Extractor | 真空抽滤器"));
        assertTrue(text.contains("太空蜂箱模块 MK-IV"));
        int last = -1;
        for (String fragment : new String[] { "general {", "magneticdrivepressureformer {",
            "D:extruderSpeedMultiplier=8.0", "I:extruderPerfectOcCoilTier=11", "D:otherSpeedMultiplier=16.0",
            "spaceapiary {", "I:tier1Parallel=256", "I:tier1Dna=100", "I:tier2Parallel=4096", "I:tier2Dna=25",
            "I:tier3Parallel=32768", "I:tier3Dna=5", "I:tier4Parallel=2147483646", "I:tier4Dna=1",
            "swelegfyrblastfurnace {", "I:normalParallel=4096", "D:normalSpeedMultiplier=3.9", "I:passiveParallel=256",
            "D:passiveSpeedMultiplier=3.9" }) {
            int index = text.indexOf(fragment);
            assertTrue(index > last, fragment);
            last = index;
        }
        assertEquals(Integer.MAX_VALUE - 1, settings.machines.get(TST_SpaceApiary.Settings.class).mk4.parallel);
        for (String id : MACHINE_IDS) {
            String category = id.toLowerCase(java.util.Locale.ROOT);
            String header = "\n" + category + " {";
            assertTrue(
                text.contains(header) || modular.contains(header)
                    || dsp.contains(header)
                    || thaumcraft.contains(header),
                id);
        }
        assertTrue(text.contains("Parallel recipes per piece\n    # 每层并行数"));
        assertTrue(text.contains("Parallel recipes per ring\n    # 每环并行数"));
        assertTrue(text.contains("D:baseSpeedBonus=0.2\n"));
        assertTrue(text.contains("D:absSeconds=25.6\n"));
    }

    @Test
    void defaultSpeedsPreserveProcessingTimes() {
        var machines = TstConfig.read(new ConfigFiles(), "1.0").machines;
        var cracker = machines.get(TST_AdvancedMegaOilCracker.Settings.class);
        var macerator = machines.get(TST_MegaMacerator.Settings.class);
        assertEquals(0.5f, machines.get(TST_VacuumFilterExtractor.Settings.class).euMultiplier);
        assertEquals(256, cracker.parallel);
        assertEquals(0.5f, 1f / cracker.speedMultiplier);
        assertFalse(cracker.perfectOverclock);
        assertEquals(128, macerator.tier1Parallel);
        assertEquals(32768, macerator.tier2Parallel);
        assertEquals(0.125f, 1f / macerator.speedMultiplier);
        assertFalse(macerator.perfectOverclock);
        assertEquals(0.25641024f, 1f / machines.get(Settings.class).normal.speedMultiplier);
        assertEquals(3.9f, machines.get(Settings.class).passive.speedMultiplier);
        var former = machines.get(GT_TileEntity_MagneticDrivePressureFormer.Settings.class);
        for (int tier = 0; tier <= 13; tier++) {
            double extruder = former.durationMultiplier(true, tier);
            double other = former.durationMultiplier(false, tier);
            assertEquals(1d / (8 * (1 + tier)), extruder);
            assertEquals(1d / (16 * (1 + tier)), other);
            assertEquals((1f / 8) / (1 + tier), (float) extruder);
            assertEquals((1f / 16) / (1 + tier), (float) other);
        }
    }

    @Test
    void currentValuesSurviveRestartAndMissingKeysGetFreshDefaults(@TempDir Path dir) throws IOException {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        Path folder = Files.createDirectories(dir.resolve("TwistSpaceTechnology"));
        Files.createDirectories(folder.resolve("legacy"));
        Files.write(
            folder.resolve("legacy/Machines.cfg"),
            ("spaceapiary {\nI:SpaceApiaryDNACost_T3=87\n}\n"
                + "speedmultiplier_passivemode_swelegfyrblastfurnace {\nD:SwelegfyrBlastFurnace=22.5\n}\n")
                    .getBytes(StandardCharsets.UTF_8));
        Path path = folder.resolve("Machines.cfg");
        String edits = "swelegfyrblastfurnace {\nB:enabled=false\nD:normalSpeedMultiplier=3.5\n"
            + "D:passiveDurationMultiplier=0.5\nI:passiveParallel=99\n}\n"
            + "magneticdrivepressureformer {\nD:euMultiplier=0.6\nD:extruderSpeedMultiplier=2.75\n"
            + "I:coilSpeedFactor=2\nI:extruderPerfectOcCoilTier=5\n}\n"
            + "spaceapiary {\nB:enabled=false\nB:consumeDna=false\nB:showOutput=false\nI:cycleTicks=73\n"
            + "I:tier4Parallel=55\nI:tier2Dna=16\n}\n";
        Files.write(path, edits.getBytes(StandardCharsets.UTF_8));

        for (int pass = 0; pass < 2; pass++) {
            ConfigFiles files = ConfigFiles.open(original, ForgeTestFile::new);
            var machines = TstConfig.read(files, "1.0").machines;
            var furnace = machines.get(Settings.class);
            var apiary = machines.get(TST_SpaceApiary.Settings.class);
            var former = machines.get(GT_TileEntity_MagneticDrivePressureFormer.Settings.class);
            assertFalse(furnace.enabled);
            var text = new MachineText(TST_SwelegfyrBlastFurnace.MACHINE_ID);
            assertEquals(
                "350% (" + text.tr("mode.0") + ") / 390% (" + text.tr("mode.1") + ")",
                text.speed(furnace.normal, furnace.passive));
            assertEquals("350%", furnace.normal.speedPercent());
            assertEquals("390%", furnace.passive.speedPercent());
            assertEquals(3.5f, furnace.normal.speedMultiplier);
            assertEquals(4096, furnace.normal.parallel);
            assertEquals(3.9f, furnace.passive.speedMultiplier);
            assertEquals(99, furnace.passive.parallel);
            assertFalse(apiary.enabled);
            assertFalse(apiary.consumeDna);
            assertFalse(apiary.showOutput);
            assertEquals(73, apiary.cycleTicks);
            assertEquals(16, apiary.mk2.dna);
            assertEquals(5, apiary.mk3.dna);
            assertEquals(55, apiary.mk4.parallel);
            assertEquals(5, former.extruderPerfectOcCoilTier);
            assertEquals(0.6d, former.euMultiplier);
            assertEquals(2.75 * 5, former.speedMultiplier(true, 2));
            assertEquals(16.0 * 5, former.speedMultiplier(false, 2));
            files.save(original);
        }
        Files.delete(path);
        ConfigFiles reset = ConfigFiles.open(original, ForgeTestFile::new);
        assertEquals(5, TstConfig.read(reset, "1.0").machines.get(TST_SpaceApiary.Settings.class).mk3.dna);
    }

    @Test
    void failedWriteDoesNotReplaceTheDestination(@TempDir Path dir) throws IOException {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        ConfigFiles files = new ConfigFiles();
        TstConfig.read(files, "1.0");
        Path existing = Files.createDirectories(dir.resolve("TwistSpaceTechnology/Machines.cfg/occupied"));
        assertThrows(IOException.class, () -> files.save(original));
        assertTrue(Files.isDirectory(existing));
    }

    @Test
    void controllersReadTheConfiguredTierValues() {
        ConfigFiles files = new ConfigFiles();
        var machineFile = files.get(Part.MODULAR);
        machineFile.get(
            "modularizedmachinestuffs",
            "ParallelOfParallelController",
            new int[] { 11, 22, 33, 44, 55, 66, 77, 88 });
        machineFile.get(
            "modularizedmachinestuffs",
            "SpeedMultiplierOfSpeedController",
            new int[] { 3, 6, 9, 12, 15, 18, 21, 24 });
        double[] power = { 1.0, 0.9, 0.8, 0.7, 0.6, 0.5, 0.4, 0.3 };
        machineFile.get("modularizedmachinestuffs", "PowerConsumptionMultiplierOfPowerConsumptionController", power);
        var controllers = TstConfig.read(files, "1.0").machines.controllers;
        assertTrue(controllers.enabled);
        for (int tier = VoltageIndex.ZPM; tier <= VoltageIndex.MAX; tier++) {
            int number = tier - VoltageIndex.ZPM + 1;
            assertEquals(number, Controllers.numberForTier(tier));
            assertEquals(11 * number, controllers.parallelForTier(tier));
            assertEquals(3 * number, controllers.speedForTier(tier));
            assertEquals(power[number - 1], controllers.powerForTier(tier));
        }
        assertThrows(IllegalArgumentException.class, () -> controllers.parallelForTier(VoltageIndex.LuV));
        assertThrows(IllegalArgumentException.class, () -> controllers.speedForTier(VoltageIndex.MAX + 1));
    }

    @Test
    void disablingControllerCraftingPreservesProcessingSettings() {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("extremecraftcenter", "enabled", false);
        cfg.get("extremecraftcenter", "cycleTicks", 40);
        var machines = TstConfig.read(files, "1.0").machines;
        assertFalse(machines.isCraftingEnabled(TST_MegaCraftingCenter.class));
        var center = machines.get(TST_MegaCraftingCenter.Settings.class);
        assertEquals(40, center.cycleTicks);
    }

    @Test
    void controllersRequireEightTiersEvenWhenCraftingIsDisabled() {
        ConfigFiles enabled = new ConfigFiles();
        enabled.get(Part.MODULAR)
            .get("modularizedmachinestuffs", "ParallelOfParallelController", new int[] { 17 });
        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class,
            () -> TstConfig.read(enabled, "1"));
        assertTrue(
            error.getMessage()
                .contains("ModularMachines.cfg / modularizedmachinestuffs.ParallelOfParallelController"));

        ConfigFiles disabled = new ConfigFiles();
        disabled.get(Part.MODULAR)
            .get("modularizedmachinestuffs", "EnableModularizedMachineSystem", false);
        disabled.get(Part.MODULAR)
            .get("modularizedmachinestuffs", "ParallelOfParallelController", new int[] { 17 });
        assertThrows(IllegalArgumentException.class, () -> TstConfig.read(disabled, "1"));
    }

    @Test
    void invalidValuesReportTheirMachineAndKey() {
        ConfigFiles files = new ConfigFiles();
        files.get(Part.MACHINES)
            .get("spaceapiary", "tier1Dna", 0);
        files.get(Part.MACHINES)
            .get("swelegfyrblastfurnace", "normalSpeedMultiplier", Double.NaN);
        files.get(Part.MACHINES)
            .get("swelegfyrblastfurnace", "passiveSpeedMultiplier", 0.0);
        files.get(Part.MACHINES)
            .get("magneticdrivepressureformer", "extruderSpeedMultiplier", 0.99);
        files.get(Part.MACHINES)
            .get("magneticdrivepressureformer", "otherSpeedMultiplier", 256.1);
        files.get(Part.MACHINES)
            .get("magneticdrivepressureformer", "laserGlassTier", 13);
        var cfg = files.get(Part.MACHINES);
        cfg.get("precisehighenergyphotonicquantummaster", "upgradeSpeedIncrements", new int[13]);
        cfg.get("physicalformswitcher", "speedPerVoltageTier", 0.0);
        cfg.get("advancedmegaoilcracker", "parallel", 65537);
        cfg.get("megamacerator", "tier2Parallel", Integer.MAX_VALUE);
        cfg.get("megamacerator", "speedMultiplier", 0.0);
        String message = assertThrows(IllegalArgumentException.class, () -> TstConfig.read(files, "1")).getMessage();
        assertTrue(message.contains("precisehighenergyphotonicquantummaster.upgradeSpeedIncrements"));
        assertTrue(message.contains("physicalformswitcher.speedPerVoltageTier"));
        assertTrue(message.contains("advancedmegaoilcracker.parallel"));
        assertTrue(message.contains("megamacerator.tier2Parallel"));
        assertTrue(message.contains("megamacerator.speedMultiplier"));
        assertTrue(message.contains("spaceapiary.tier1Dna"));
        assertTrue(message.contains("swelegfyrblastfurnace.normalSpeedMultiplier"));
        assertTrue(message.contains("swelegfyrblastfurnace.passiveSpeedMultiplier"));
        assertTrue(message.contains("magneticdrivepressureformer.extruderSpeedMultiplier"));
        assertTrue(message.contains("magneticdrivepressureformer.otherSpeedMultiplier"));
        assertTrue(message.contains("magneticdrivepressureformer.laserGlassTier"));
    }
}
