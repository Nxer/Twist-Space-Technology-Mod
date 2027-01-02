package com.Nxer.TwistSpaceTechnology.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraftforge.common.config.ForgeTestFile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.Nxer.TwistSpaceTechnology.common.machine.TST_LargeSteamAlloySmelter;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_LargeSteamForgeHammer;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.TST_SteamMultiMachineBase;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.WirelessEnergyMultiMachineBase;
import com.Nxer.TwistSpaceTechnology.config.ConfigFiles.Part;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineDefaults;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;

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
        assertEquals(1D, smelter.durationOr(1D, 0));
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
        var settings = machines.get(TST_LargeSteamAlloySmelter.Settings.class);
        assertEquals(73, settings.parallel);
        assertEquals(settings.parallel, smelter.parallelOr(1, 0));
        assertEquals(settings.processing.powerOr(1F), smelter.powerOr(1F));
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

    private abstract static class Root {
    }

    private abstract static class Middle extends Root {
    }

    private abstract static class Gap extends Middle {
    }

    private static class Child extends Gap {
    }

    private static class FamilySettings extends MachineDefaults {

        FamilySettings(ConfigReader reader) {
            super(reader, "family", "Test defaults");
            parallel(12, 64);
            speed(3.5f);
            power(1.25f);
            perfectOverclock(true);
        }
    }

    private static class MiddleSettings extends MachineDefaults {

        MiddleSettings(ConfigReader reader) {
            super(reader, "middle", "");
        }
    }

    private static class ChildSettings extends MachineSettings {

        ChildSettings(ConfigReader reader) {
            super(reader, "Child");
        }
    }

    // Exercise the startup resolver without registering test-only controllers in the generated production registry.
    private static MachineDefaults.Processing resolve(ConfigFiles files, ChildSettings child, boolean childFirst)
        throws ReflectiveOperationException {
        ConfigReader reader = files.reader(Part.MACHINES);
        Map<Class<?>, MachineDefaults> owners = new LinkedHashMap<>();
        if (childFirst) owners.put(Child.class, child);
        owners.put(Root.class, new FamilySettings(reader));
        owners.put(Middle.class, new MiddleSettings(reader));
        if (!childFirst) owners.put(Child.class, child);

        var inherit = MachineConfig.class.getDeclaredMethod("inheritDefaults", Map.class);
        inherit.setAccessible(true);
        inherit.invoke(null, owners);
        files.finish();
        return child.processing;
    }

    private static MachineDefaults.Processing resolve(ConfigFiles files) throws ReflectiveOperationException {
        return resolve(files, new ChildSettings(files.reader(Part.MACHINES)), true);
    }

    private static void assertProcessing(MachineDefaults.Processing processing, int parallel, float speed, float power,
        boolean perfect) {
        assertEquals(parallel, processing.parallelOr(1, 0));
        assertEquals(1F / speed, processing.durationOr(1F, 0));
        assertEquals(power, processing.powerOr(1F));
        assertEquals(perfect, processing.perfectOverclockOr(!perfect));
    }

    @Test
    void nearestBaseIsResolvedBeforeChildrenRegardlessOfRegistrationOrder() throws ReflectiveOperationException {
        for (boolean childFirst : new boolean[] { true, false }) {
            var files = new ConfigFiles();
            var cfg = files.get(Part.MACHINES);
            cfg.get("middle", "parallel", 31);
            cfg.get("middle", "speedMultiplier", 3.9d);
            cfg.get("middle", "euMultiplier", 0.75d);
            cfg.get("middle", "perfectOverclock", false);
            var result = resolve(files, new ChildSettings(files.reader(Part.MACHINES)), childFirst);
            assertProcessing(result, 31, 3.9f, 0.75f, false);
            assertEquals(
                1,
                cfg.getCategory("child")
                    .size());
        }
    }

    @Test
    void manualOverrideCanEnablePerfectOverclockOnADisabledFamily() throws ReflectiveOperationException {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("family", "perfectOverclock", false);
        cfg.get("child", "perfectOverclock", true);
        assertTrue(resolve(files).perfectOverclockOr(false));
        assertFalse(cfg.hasKey("middle", "perfectOverclock"));
    }

    @Test
    void allFourOverridesSurviveRestartAndDeletionRestoresInheritance(@TempDir Path dir) throws Exception {
        var original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("middle", "parallel", 24);
        cfg.get("child", "parallel", 64);
        cfg.get("child", "speedMultiplier", 2.25d);
        cfg.get("child", "euMultiplier", 0.5d);
        cfg.get("child", "perfectOverclock", false);
        assertProcessing(resolve(files), 64, 2.25f, 0.5f, false);
        files.save(original);

        String saved = new String(
            Files.readAllBytes(dir.resolve("TwistSpaceTechnology/Machines.cfg")),
            StandardCharsets.UTF_8);
        assertTrue(saved.contains("[default: 3.5]"));
        assertFalse(saved.contains("3.499999"));
        assertTrue(saved.contains("[default: 24, range: 1 to 64]"));
        var restart = ConfigFiles.open(original, ForgeTestFile::new);
        assertProcessing(resolve(restart), 64, 2.25f, 0.5f, false);

        var edited = ConfigFiles.open(original, ForgeTestFile::new);
        var child = edited.get(Part.MACHINES)
            .getCategory("child");
        for (String key : new String[] { "parallel", "speedMultiplier", "euMultiplier", "perfectOverclock" }) {
            child.remove(key);
        }
        assertProcessing(resolve(edited), 24, 3.5f, 1.25f, true);
        assertEquals(1, child.size());
        edited.save(original);
        assertProcessing(resolve(ConfigFiles.open(original, ForgeTestFile::new)), 24, 3.5f, 1.25f, true);
    }

    @Test
    void inheritedOverridesRespectDeclaredRangesAndRejectUnparseableValues() {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("middle", "parallel", 40);
        cfg.get("child", "parallel", 65);
        cfg.get("child", "speedMultiplier", "NaN");
        cfg.get("child", "euMultiplier", 0d);
        cfg.get("child", "perfectOverclock", "invalid");
        String errors = assertThrows(IllegalArgumentException.class, () -> resolve(files)).getMessage();
        for (String key : new String[] { "parallel", "speedMultiplier", "euMultiplier", "perfectOverclock" }) {
            assertTrue(errors.contains("Machines.cfg / child." + key), errors);
        }
    }

    @Test
    void steamDurationUsesTheOriginalSpeedBeforeRoundingUp() throws ReflectiveOperationException {
        var files = new ConfigFiles();
        files.get(Part.MACHINES)
            .get("family", "speedMultiplier", 3d);
        var processing = resolve(files);
        assertEquals(1f / 3f, processing.durationOr(1F, 0));
        assertEquals(1d / 3d, processing.durationOr(1D, 0));
        // GT's no-overclock path rounds the scaled duration up to whole ticks.
        assertEquals(20, (int) Math.ceil(60 * processing.durationOr(1D, 0)));
    }

    @Test
    void modeSettingsIgnoreWholeMachineParallelAndSpeed() throws ReflectiveOperationException {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        cfg.get("child", "parallel", 0);
        cfg.get("child", "speedMultiplier", 0d);
        cfg.get("child", "euMultiplier", 0.8d);
        var child = new ChildSettings(files.reader(Part.MACHINES)) {

            {
                mode(ConfigText.NORMAL, 7, 2f);
                mode(ConfigText.PASSIVE, 13, 5f);
            }
        };
        var result = resolve(files, child, true);
        assertProcessing(result, 7, 2f, 0.8f, true);
        assertEquals(13, result.parallelOr(1, 1));
        assertEquals(0.2f, result.durationOr(1F, 1));
        assertEquals(0.2d, result.durationOr(1D, 1));
        assertEquals(0.5d, result.durationOr(1D, -1));
    }

    @Test
    void declaredKeysAndRawFormulaValuesAreNotReboundAsManualOverrides() throws ReflectiveOperationException {
        var files = new ConfigFiles();
        var child = new ChildSettings(files.reader(Part.MACHINES)) {

            {
                parallel(81, 100);
                speedValue(8f);
                power(0.9f);
                perfectOverclockValue(true);
            }
        };
        var result = resolve(files, child, true);
        assertEquals(81, result.parallelOr(1, 0));
        assertEquals(0.9f, result.powerOr(1F));
        assertFalse(result.perfectOverclockOr(false));
        assertEquals(0.25f, result.durationOr(0.25f, 0));
        assertTrue(result.perfectOverclockOr(true));
    }

    @Test
    void sharedHeadingPrecedesContributionsEvenWhenTheWirelessBaseRegistersFirst(@TempDir Path dir) throws IOException {
        var files = new ConfigFiles();
        var reader = files.reader(Part.MACHINES);
        new WirelessEnergyMultiMachineBase.Settings(reader);
        new GTCM_MultiMachineBase.Settings(reader);
        files.finish();
        files.save(
            dir.resolve("TwistSpaceTechnology.cfg")
                .toFile());
        String saved = new String(
            Files.readAllBytes(dir.resolve("TwistSpaceTechnology/Machines.cfg")),
            StandardCharsets.UTF_8);
        int heading = saved.indexOf("# [Machine defaults | 机器默认设置]");
        int batch = saved.indexOf("B:DEFAULT_BATCH_MODE=");
        int wireless = saved.indexOf("I:DefaultCycleNum_WirelessEnergyMultiMachineBase=");
        assertTrue(heading >= 0 && heading < batch && batch < wireless, saved);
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
