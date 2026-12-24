package com.Nxer.TwistSpaceTechnology.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import net.minecraftforge.common.config.ForgeTestFile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.Nxer.TwistSpaceTechnology.config.ConfigFiles.Part;

class MachineConfigTest {

    @Test
    void registrationUsesTheOriginalCaseSensitiveNameKeys() {
        ConfigFiles files = new ConfigFiles();
        var machines = TstConfig.read(files, "1.0").machines;
        assertEquals("tst.machine.MagneticDrivePressureFormer.name", machines.pressureFormer.nameKey);
        assertEquals("tst.machine.SwelegfyrBlastFurnace.name", machines.swelegfyr.nameKey);
        assertEquals("tst.machine.SpaceApiary.tier.1.name", machines.spaceApiary.mk1.nameKey);
        assertEquals("tst.machine.SpaceApiary.tier.2.name", machines.spaceApiary.mk2.nameKey);
        assertEquals("tst.machine.SpaceApiary.tier.3.name", machines.spaceApiary.mk3.nameKey);
        assertEquals("tst.machine.SpaceApiary.tier.4.name", machines.spaceApiary.mk4.nameKey);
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
            assertTrue(text.contains("# " + label.text + "\n    # [default: "));
        }
        assertTrue(text.contains("# Speed multiplier | 速度倍率\n    # [default: 3.9]\n    D:normalSpeedMultiplier=3.9"));
        assertTrue(text.contains("实际速度倍率 = 模式速度倍率 × (1 + 线圈等级 × 此值)"));
    }

    @Test
    void writesSearchableTitlesAndGroupsInOneFile(@TempDir Path dir) throws IOException {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        ConfigFiles files = new ConfigFiles();
        TstConfig settings = TstConfig.read(files, "1.0");
        Config.loadRemainingFields(files);
        files.save(original);

        Path folder = dir.resolve("TwistSpaceTechnology");
        String text = new String(Files.readAllBytes(folder.resolve("Machines.cfg")), StandardCharsets.UTF_8);
        text = text.replace("\r\n", "\n");
        assertTrue(text.contains("# [Machine defaults | 机器默认设置]\n\n    # Enable batch mode"));
        assertTrue(text.contains("\n    # [default: false]\n    B:DEFAULT_BATCH_MODE=false"));
        assertTrue(text.contains("\n    # [default: 100, range: 1 to 2147483647]\n    I:DefaultCycleNum_"));
        assertTrue(text.contains("# [Modular machines | 模块化机器]\n\n    # Enable modular machines"));
        assertTrue(text.contains("\n    # [default: true]\n    B:EnableModularizedMachineSystem=true"));
        assertTrue(text.contains("# [Controller tiers T1 to T8 | 控制器 T1 至 T8]\n\n    # Parallel limit per tier"));
        assertTrue(text.contains("# [Normal mode | 普通模式]\n\n    # Maximum parallel recipes"));
        assertFalse(text.contains("allowed:"));
        assertFalse(text.contains("Mode_Default_"));
        assertTrue(text.contains("D:euMultiplier=0.75"));
        assertTrue(text.contains("[default: 8.0, range: 1.0 to 256.0]"));
        assertFalse(text.contains("DurationMultiplier"));
        assertFalse(text.contains("每行一级"));
        assertTrue(text.contains("Magnetic Drive Pressure Former | 磁驱压力成型机"));
        assertTrue(text.contains("Swelegfyr Blast Furnace | 熯焱高炉"));
        assertTrue(text.contains("太空蜂箱模块 MK-IV"));
        int last = -1;
        for (String fragment : new String[] { "general {", "modularizedmachinestuffs {",
            "magneticdrivepressureformer {", "D:extruderSpeedMultiplier=8.0", "I:extruderPerfectOcCoilTier=11",
            "D:otherSpeedMultiplier=16.0", "spaceapiary {", "I:tier1Parallel=256", "I:tier1Dna=100",
            "I:tier2Parallel=4096", "I:tier2Dna=25", "I:tier3Parallel=32768", "I:tier3Dna=5",
            "I:tier4Parallel=2147483646", "I:tier4Dna=1", "swelegfyrblastfurnace {", "I:normalParallel=4096",
            "D:normalSpeedMultiplier=3.9", "I:passiveParallel=256", "D:passiveSpeedMultiplier=3.9" }) {
            int index = text.indexOf(fragment);
            assertTrue(index > last, fragment);
            last = index;
        }
        assertEquals(Integer.MAX_VALUE - 1, settings.machines.spaceApiary.mk4.parallel);
        assertFalse(
            files.get(Part.LEGACY)
                .hasCategory("spaceapiary"));
        assertFalse(
            files.get(Part.LEGACY)
                .hasCategory("magneticdrivepressureformer"));
        assertFalse(
            files.get(Part.LEGACY)
                .hasCategory("swelegfyrblastfurnace"));
    }

    @Test
    void defaultSpeedsPreserveProcessingTimes() {
        var machines = TstConfig.read(new ConfigFiles(), "1.0").machines;
        assertEquals(0.25641024f, 1f / machines.swelegfyr.normal.speedMultiplier);
        assertEquals(3.9f, machines.swelegfyr.passive.speedMultiplier);
        for (int tier = 0; tier <= 13; tier++) {
            double extruder = 1d / machines.pressureFormer.speedMultiplier(true, tier);
            double other = 1d / machines.pressureFormer.speedMultiplier(false, tier);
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
            + "spaceapiary {\nI:tier4Parallel=55\nI:tier2Dna=16\n}\n";
        Files.write(path, edits.getBytes(StandardCharsets.UTF_8));

        for (int pass = 0; pass < 2; pass++) {
            ConfigFiles files = ConfigFiles.open(original, ForgeTestFile::new);
            var machines = TstConfig.read(files, "1.0").machines;
            assertFalse(machines.swelegfyr.enabled);
            assertEquals(3.5f, machines.swelegfyr.normal.speedMultiplier);
            assertEquals(4096, machines.swelegfyr.normal.parallel);
            assertEquals(3.9f, machines.swelegfyr.passive.speedMultiplier);
            assertEquals(99, machines.swelegfyr.passive.parallel);
            assertEquals(16, machines.spaceApiary.mk2.dna);
            assertEquals(5, machines.spaceApiary.mk3.dna);
            assertEquals(55, machines.spaceApiary.mk4.parallel);
            assertEquals(5, machines.pressureFormer.extruderPerfectOcCoilTier);
            assertEquals(0.6f, machines.pressureFormer.euMultiplier);
            assertEquals(2.75 * 5, machines.pressureFormer.speedMultiplier(true, 2));
            assertEquals(16.0 * 5, machines.pressureFormer.speedMultiplier(false, 2));
            files.save(original);
        }
        Files.delete(path);
        ConfigFiles reset = ConfigFiles.open(original, ForgeTestFile::new);
        assertEquals(5, TstConfig.read(reset, "1.0").machines.spaceApiary.mk3.dna);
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
        var machineFile = files.get(Part.MACHINES);
        machineFile.get(
            "modularizedmachinestuffs",
            "ParallelOfParallelController",
            new int[] { 11, 22, 33, 44, 55, 66, 77, 88 });
        machineFile.get(
            "modularizedmachinestuffs",
            "SpeedMultiplierOfSpeedController",
            new int[] { 3, 6, 9, 12, 15, 18, 21, 24 });
        machineFile.get(
            "modularizedmachinestuffs",
            "PowerConsumptionMultiplierOfPowerConsumptionController",
            new double[] { 1.0, 0.9, 0.8, 0.7, 0.6, 0.5, 0.4, 0.3 });
        var controllers = TstConfig.read(files, "1.0").machines.controllers;
        assertTrue(controllers.enabled);
        assertEquals(11, controllers.parallel(0));
        assertEquals(24, controllers.speed(7));
        assertEquals(0.6, controllers.power(4));
    }

    @Test
    void controllersRequireEightTiersOnlyWhenEnabled() {
        ConfigFiles enabled = new ConfigFiles();
        enabled.get(Part.MACHINES)
            .get("modularizedmachinestuffs", "ParallelOfParallelController", new int[] { 17 });
        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class,
            () -> TstConfig.read(enabled, "1"));
        assertTrue(
            error.getMessage()
                .contains("Machines.cfg / modularizedmachinestuffs.ParallelOfParallelController"));

        ConfigFiles disabled = new ConfigFiles();
        disabled.get(Part.MACHINES)
            .get("modularizedmachinestuffs", "EnableModularizedMachineSystem", false);
        disabled.get(Part.MACHINES)
            .get("modularizedmachinestuffs", "ParallelOfParallelController", new int[] { 17 });
        TstConfig settings = TstConfig.read(disabled, "1");
        assertFalse(settings.machines.controllers.enabled);
        assertEquals(17, settings.machines.controllers.parallel(0));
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
        String message = assertThrows(IllegalArgumentException.class, () -> TstConfig.read(files, "1")).getMessage();
        assertTrue(message.contains("spaceapiary.tier1Dna"));
        assertTrue(message.contains("swelegfyrblastfurnace.normalSpeedMultiplier"));
        assertTrue(message.contains("swelegfyrblastfurnace.passiveSpeedMultiplier"));
        assertTrue(message.contains("magneticdrivepressureformer.extruderSpeedMultiplier"));
        assertTrue(message.contains("magneticdrivepressureformer.otherSpeedMultiplier"));
        assertTrue(message.contains("magneticdrivepressureformer.laserGlassTier"));
    }
}
