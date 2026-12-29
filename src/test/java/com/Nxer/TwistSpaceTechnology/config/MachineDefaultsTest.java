package com.Nxer.TwistSpaceTechnology.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;

import net.minecraftforge.common.config.ForgeTestFile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.Nxer.TwistSpaceTechnology.common.machine.TST_LargeSteamAlloySmelter;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_LargeSteamForgeHammer;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.TST_SteamMultiMachineBase;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.WirelessEnergyMultiMachineBase;
import com.Nxer.TwistSpaceTechnology.config.ConfigFiles.Part;

class MachineDefaultsTest {

    @Test
    void basesShareGeneralWithoutRegisteringExtraControllers() {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("general", "DEFAULT_BATCH_MODE", true);
        cfg.get("general", "DefaultCycleNum_WirelessEnergyMultiMachineBase", 151);
        var machines = TstConfig.read(files, "1.0").machines;

        assertTrue(machines.get(GTCM_MultiMachineBase.Settings.class).defaultBatchMode);
        assertEquals(151, machines.get(WirelessEnergyMultiMachineBase.Settings.class).wirelessCycleLimit);
        assertEquals(
            2,
            cfg.getCategory("general")
                .size());
        assertFalse(cfg.hasKey("steammachines", "enabled"));
        assertThrows(IllegalArgumentException.class, () -> machines.isCraftingEnabled(TST_SteamMultiMachineBase.class));
        assertThrows(IllegalArgumentException.class, () -> machines.isCraftingEnabled(GTCM_MultiMachineBase.class));
    }

    private abstract static class UnconfiguredSteamMachine extends TST_SteamMultiMachineBase<UnconfiguredSteamMachine> {

        UnconfiguredSteamMachine() {
            super("UnconfiguredSteamMachine");
        }
    }

    @Test
    void aMachineWithoutSettingsStillUsesItsFamilyDefaults() {
        var files = new ConfigFiles();
        files.get(Part.MACHINES)
            .get("steammachines", "euMultiplier", 1.625d);
        var machines = TstConfig.read(files, "1.0").machines;
        var processing = machines.processing(UnconfiguredSteamMachine.class);
        assertEquals(1.625f, processing.powerOr(1F));
        assertEquals(27, processing.parallelOr(27, 0));
        assertFalse(processing.perfectOverclockOr(false));
        assertThrows(IllegalArgumentException.class, () -> machines.isCraftingEnabled(UnconfiguredSteamMachine.class));
    }

    @Test
    void steamDefaultsAreSharedWithoutDuplicatingPowerKeys() {
        var files = new ConfigFiles();
        var machines = TstConfig.read(files, "1.0").machines;
        var cfg = files.get(Part.MACHINES);
        assertTrue(cfg.hasKey("steammachines", "euMultiplier"));
        assertFalse(cfg.hasKey("largesteamalloysmelter", "euMultiplier"));
        assertFalse(cfg.hasKey("largesteamforgehammer", "euMultiplier"));

        var smelter = machines.processing(TST_LargeSteamAlloySmelter.class);
        assertEquals(48, smelter.parallelOr(1, 0));
        assertEquals(1.33f, smelter.powerOr(1F));
        assertEquals(
            1.33f,
            machines.processing(TST_LargeSteamForgeHammer.class)
                .powerOr(1F));
        var hammer = machines.get(TST_LargeSteamForgeHammer.Settings.class);
        assertEquals(16, hammer.parallelForTier(1));
        assertEquals(32, hammer.parallelForTier(2));
        assertEquals(1, hammer.parallelForTier(-1));
    }

    @Test
    void childOverrideSurvivesRestartAndRemovingItRestoresInheritance(@TempDir Path dir) throws IOException {
        var original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("steammachines", "euMultiplier", 1.5d);
        cfg.get("largesteamalloysmelter", "enabled", false);
        cfg.get("largesteamalloysmelter", "parallel", 73);
        cfg.get("largesteamalloysmelter", "euMultiplier", 0.75d);
        cfg.get("largesteamforgehammer", "parallelPerTier", 29);
        TstConfig.read(files, "1.0");
        files.save(original);

        var restart = ConfigFiles.open(original, ForgeTestFile::new);
        var machines = TstConfig.read(restart, "1.0").machines;
        assertFalse(machines.isCraftingEnabled(TST_LargeSteamAlloySmelter.class));
        var smelter = machines.processing(TST_LargeSteamAlloySmelter.class);
        assertEquals(73, smelter.parallelOr(1, 0));
        assertEquals(0.75f, smelter.powerOr(1F));
        assertEquals(
            1.5f,
            machines.processing(TST_LargeSteamForgeHammer.class)
                .powerOr(1F));
        assertEquals(
            58,
            machines.get(TST_LargeSteamForgeHammer.Settings.class)
                .parallelForTier(2));

        var edited = ConfigFiles.open(original, ForgeTestFile::new);
        var updates = edited.get(Part.MACHINES);
        updates.getCategory("largesteamalloysmelter")
            .remove("euMultiplier");
        updates.getCategory("steammachines")
            .get("euMultiplier")
            .set(1.75d);
        var inherited = TstConfig.read(edited, "1.0").machines;
        assertEquals(
            1.75f,
            inherited.processing(TST_LargeSteamAlloySmelter.class)
                .powerOr(1F));
        assertEquals(
            1.75f,
            inherited.processing(TST_LargeSteamForgeHammer.class)
                .powerOr(1F));
        assertFalse(updates.hasKey("largesteamalloysmelter", "euMultiplier"));
    }

    @Test
    void casingParallelLimitDoesNotOverflow() {
        var files = new ConfigFiles();
        files.get(Part.MACHINES)
            .get("largesteamforgehammer", "parallelPerTier", Integer.MAX_VALUE);
        var settings = TstConfig.read(files, "1.0").machines.get(TST_LargeSteamForgeHammer.Settings.class);
        assertEquals(Integer.MAX_VALUE, settings.parallelForTier(2));
    }

    @Test
    void invalidParentAndChildSettingsAreReportedTogether() {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("steammachines", "euMultiplier", 0d);
        cfg.get("largesteamalloysmelter", "euMultiplier", -2d);
        cfg.get("largesteamalloysmelter", "parallel", 0);
        cfg.get("largesteamforgehammer", "parallelPerTier", 0);
        var errors = assertThrows(IllegalArgumentException.class, () -> TstConfig.read(files, "1.0")).getMessage();
        assertTrue(errors.contains("Machines.cfg / steammachines.euMultiplier"), errors);
        assertTrue(errors.contains("Machines.cfg / largesteamalloysmelter.euMultiplier"), errors);
        assertTrue(errors.contains("Machines.cfg / largesteamalloysmelter.parallel"), errors);
        assertTrue(errors.contains("Machines.cfg / largesteamforgehammer.parallelPerTier"), errors);
    }
}
