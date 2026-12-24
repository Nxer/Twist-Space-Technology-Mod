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
import java.util.Arrays;

import net.minecraftforge.common.config.ForgeTestFile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.Nxer.TwistSpaceTechnology.config.ConfigFiles.Part;

class ThaumcraftConfigTest {

    @Test
    void writesIndependentMachineSectionsAndKeepsOriginalDefaults(@TempDir Path dir) throws IOException {
        ConfigFiles files = new ConfigFiles();
        var tc = TstConfig.read(files, "1").thaumcraft;
        Config.loadRemainingFields(files);
        files.save(
            dir.resolve("TwistSpaceTechnology.cfg")
                .toFile());
        Path folder = dir.resolve("TwistSpaceTechnology");
        String text = new String(Files.readAllBytes(folder.resolve("Thaumcraft.cfg")), StandardCharsets.UTF_8)
            .replace("\r\n", "\n");
        assertTrue(text.contains("Industrial Magic Matrix | 工业注魔矩阵"));
        assertTrue(text.contains("Industrial Alchemy Tower | 工业炼金塔"));
        assertTrue(text.contains("Primordial Disjunctus | 初源解离机"));
        assertTrue(text.contains("Skypiercer Tower | 穿云尖塔"));
        assertTrue(text.contains("Infusion Material Dispenser | 注魔分配器"));
        assertTrue(text.contains("Essentia Discretizer | 源质离散器"));
        assertTrue(text.contains("I:purificationDrainLimitCV=200"));
        assertTrue(text.contains("I:purificationStepCostCV=50"));
        assertTrue(text.contains("I:boostDrainLimitCV=640"));
        assertTrue(text.contains("I:boostStepCostCV=40"));
        assertFalse(text.contains("boostReduction"));
        assertTrue(text.contains("# [default: 16, range: 1 to 2147483647]\n    I:essentiaParallelPerRing=16"));
        assertEquals(
            6,
            files.get(Part.THAUMCRAFT)
                .getCategoryNames()
                .size());
        for (String category : files.get(Part.THAUMCRAFT)
            .getCategoryNames()) {
            assertFalse(
                files.get(Part.MACHINES)
                    .hasCategory(category));
            assertFalse(
                files.get(Part.LEGACY)
                    .hasCategory(category));
        }
        assertEquals(Arrays.asList(32, 64, 128, 256), tc.industrialMagicMatrix.parallelByTier);
        assertEquals(Arrays.asList(1, 32, 243, 1024), tc.industrialAlchemyTower.parallelByTier);
        assertEquals(11.4514, tc.industrialMagicMatrix.maxNodeSpeedMultiplier);
        assertEquals(11.4514, tc.industrialAlchemyTower.maxNodeSpeedMultiplier);
        assertEquals(20, tc.primordialDisjunctus.baseRecipeSeconds);
        assertEquals(16, tc.primordialDisjunctus.primalAspectsPerParallel);
        assertEquals(1, tc.skypiercerTower.essentiaParallel(0));
        assertEquals(18, tc.skypiercerTower.passiveParallel(3));
        assertEquals(18, tc.skypiercerTower.crystalParallel(3));
        assertEquals(48, tc.skypiercerTower.essentiaParallel(3));
        assertEquals(Integer.MAX_VALUE, tc.skypiercerTower.essentiaParallel(Integer.MAX_VALUE));
    }

    @Test
    void ordoPurificationAccumulatesWholeStepsAndCapsAtFullEfficiency() {
        var settings = TstConfig.read(new ConfigFiles(), "1").thaumcraft.primordialDisjunctus;
        for (int cv = 0; cv <= 200; cv++) {
            assertEquals(30 + cv / 50, settings.applyPurificationGain(30, cv));
        }
        assertEquals(4, settings.applyPurificationGain(0, 250));
        assertEquals(100, settings.applyPurificationGain(99, 200));
        int efficiency = 0;
        for (int draw = 1; draw <= 33; draw++) {
            int remaining = Math.max(0, efficiency - settings.purificationReduction);
            efficiency = settings.applyPurificationGain(remaining, 200);
            assertEquals(1 + 3 * draw, efficiency);
        }
    }

    @Test
    void ordoDrawCanBeDisabledAndLargeGainsDoNotOverflow() {
        ConfigFiles files = new ConfigFiles();
        files.get(Part.THAUMCRAFT)
            .get("primordialdisjunctus", "purificationDrainLimitCV", 0);
        var disabled = TstConfig.read(files, "1").thaumcraft.primordialDisjunctus;
        assertEquals(10, disabled.applyPurificationGain(10, 200));
        assertEquals(16, disabled.boostSteps(640));

        files = new ConfigFiles();
        var file = files.get(Part.THAUMCRAFT);
        file.get("primordialdisjunctus", "purificationDrainLimitCV", Integer.MAX_VALUE);
        file.get("primordialdisjunctus", "purificationStepCostCV", 1);
        file.get("primordialdisjunctus", "purificationGainMultiplier", 100);
        var max = TstConfig.read(files, "1").thaumcraft.primordialDisjunctus;
        assertEquals(100, max.applyPurificationGain(50, Integer.MAX_VALUE));
    }

    @Test
    void perditioBoostUsesWholeStepsAndReportsOnlyTheBonus() {
        var settings = TstConfig.read(new ConfigFiles(), "1").thaumcraft.primordialDisjunctus;
        for (int cv = 0; cv <= 640; cv++) {
            long steps = settings.boostSteps(cv);
            assertEquals(cv / 40, steps);
            assertEquals(1 + cv / 40, 1 + settings.outputBoost(steps));
            assertEquals(cv / 40 * 100, settings.boostPercent(steps));
        }
        assertEquals(16, settings.boostSteps(641));
        assertEquals(0, settings.boostSteps(0));
    }

    @Test
    void boostMathHandlesDisabledDrainAndLargeMultipliers() {
        ConfigFiles files = new ConfigFiles();
        var file = files.get(Part.THAUMCRAFT);
        file.get("primordialdisjunctus", "boostDrainLimitCV", 0);
        var disabled = TstConfig.read(files, "1").thaumcraft.primordialDisjunctus;
        assertEquals(0, disabled.boostSteps(640));

        files = new ConfigFiles();
        file = files.get(Part.THAUMCRAFT);
        file.get("primordialdisjunctus", "boostDrainLimitCV", Integer.MAX_VALUE);
        file.get("primordialdisjunctus", "boostStepCostCV", 1);
        file.get("primordialdisjunctus", "boostGainMultiplier", 100);
        file.get("primordialdisjunctus", "boostMultiplier", 16);
        var max = TstConfig.read(files, "1").thaumcraft.primordialDisjunctus;
        assertEquals(100L * Integer.MAX_VALUE * 16 * 100, max.boostPercent(max.boostSteps(Integer.MAX_VALUE)));
    }

    @Test
    void switchesDoNotControlUnrelatedSections() {
        String[] ids = { "industrialmagicmatrix", "industrialalchemytower", "primordialdisjunctus", "skypiercertower",
            "infusionmaterialdispenser", "essentiadiscretizer" };
        for (int mask = 0; mask < 64; mask++) {
            ConfigFiles files = new ConfigFiles();
            for (int i = 0; i < ids.length; i++) {
                files.get(Part.THAUMCRAFT)
                    .get(ids[i], "enabled", (mask & (1 << i)) != 0);
            }
            var tc = TstConfig.read(files, "1").thaumcraft;
            assertEquals((mask & 1) != 0, tc.industrialMagicMatrix.enabled);
            assertEquals((mask & 2) != 0, tc.industrialAlchemyTower.enabled);
            assertEquals((mask & 4) != 0, tc.primordialDisjunctus.enabled);
            assertEquals((mask & 8) != 0, tc.skypiercerTower.enabled);
            assertEquals((mask & 16) != 0, tc.infusionMaterialDispenser.enabled);
            assertEquals((mask & 32) != 0, tc.essentiaDiscretizer.enabled);
        }
    }

    @Test
    void customSettingsSurviveRestartAndRespectReset(@TempDir Path dir) throws IOException {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        Path folder = Files.createDirectories(dir.resolve("TwistSpaceTechnology"));
        String edits = "industrialmagicmatrix {\nB:enabled=false\n}\n"
            + "industrialalchemytower {\nI:parallelByTier <\n1\n2\n3\n4\n>\nD:maxNodeSpeedMultiplier=3.9\n}\n"
            + "skypiercertower {\nI:passiveParallelPerRing=5\nI:crystalParallelPerRing=8\nI:essentiaParallelPerRing=11\n}\n"
            + "primordialdisjunctus {\nI:baseRecipeSeconds=40\nI:purificationReduction=0\n"
            + "I:purificationDrainLimitCV=60\nI:purificationStepCostCV=24\nI:purificationGainMultiplier=3\n"
            + "I:boostDrainLimitCV=75\nI:boostStepCostCV=30\nI:boostGainMultiplier=2\nI:boostMultiplier=3\n}\n";
        Files.write(folder.resolve("Thaumcraft.cfg"), edits.getBytes(StandardCharsets.UTF_8));
        for (int pass = 0; pass < 2; pass++) {
            ConfigFiles files = ConfigFiles.open(original, ForgeTestFile::new);
            var tc = TstConfig.read(files, "1").thaumcraft;
            assertFalse(tc.industrialMagicMatrix.enabled);
            assertTrue(tc.industrialAlchemyTower.enabled);
            assertEquals(Arrays.asList(1, 2, 3, 4), tc.industrialAlchemyTower.parallelByTier);
            assertEquals(3.9, tc.industrialAlchemyTower.maxNodeSpeedMultiplier);
            assertEquals(10, tc.skypiercerTower.passiveParallel(2));
            assertEquals(16, tc.skypiercerTower.crystalParallel(2));
            assertEquals(22, tc.skypiercerTower.essentiaParallel(2));
            assertEquals(40, tc.primordialDisjunctus.baseRecipeSeconds);
            assertEquals(0, tc.primordialDisjunctus.purificationReduction);
            var settings = tc.primordialDisjunctus;
            assertEquals(60, settings.purificationDrainLimitCV);
            assertEquals(24, settings.purificationStepCostCV);
            assertEquals(11, settings.applyPurificationGain(10, 8));
            assertEquals(17, settings.applyPurificationGain(10, 80));
            assertEquals(4, settings.boostSteps(74));
            assertEquals(5, settings.boostSteps(75));
            assertEquals(5, settings.boostSteps(90));
            assertEquals(15, settings.outputBoost(5));
            assertEquals(1500, settings.boostPercent(5));
            files.save(original);
        }
        ConfigFiles reset = ConfigFiles.open(original, ForgeTestFile::new);
        reset.get(Part.CONTROL)
            .get("general", "Auto_Reset_Config_Files", true)
            .set(true);
        var defaults = TstConfig.read(reset, "1-test").thaumcraft;
        assertTrue(defaults.industrialMagicMatrix.enabled);
        assertEquals(200, defaults.primordialDisjunctus.purificationDrainLimitCV);
        assertEquals(50, defaults.primordialDisjunctus.purificationStepCostCV);
        assertEquals(16, defaults.skypiercerTower.essentiaParallel(1));
    }

    @Test
    void rejectsMissingTiersInvalidSpeedsAndOverflowingDurations() {
        ConfigFiles files = new ConfigFiles();
        var file = files.get(Part.THAUMCRAFT);
        file.get("industrialmagicmatrix", "parallelByTier", new int[] { 8, 16, 32 });
        file.get("industrialalchemytower", "maxNodeSpeedMultiplier", Double.POSITIVE_INFINITY);
        file.get("primordialdisjunctus", "baseRecipeSeconds", Integer.MAX_VALUE / 20 + 1);
        file.get("skypiercertower", "passiveParallelPerRing", 0);
        file.get("primordialdisjunctus", "purificationDrainLimitCV", -1);
        file.get("primordialdisjunctus", "purificationStepCostCV", 0);
        file.get("primordialdisjunctus", "boostDrainLimitCV", -1);
        file.get("primordialdisjunctus", "boostStepCostCV", 0);
        String message = assertThrows(IllegalArgumentException.class, () -> TstConfig.read(files, "1")).getMessage();
        assertTrue(message.contains("Thaumcraft.cfg / industrialmagicmatrix.parallelByTier"));
        assertTrue(message.contains("industrialalchemytower.maxNodeSpeedMultiplier"));
        assertTrue(message.contains("primordialdisjunctus.baseRecipeSeconds"));
        assertTrue(message.contains("skypiercertower.passiveParallelPerRing"));
        assertTrue(message.contains("primordialdisjunctus.purificationDrainLimitCV"));
        assertTrue(message.contains("primordialdisjunctus.purificationStepCostCV"));
        assertTrue(message.contains("primordialdisjunctus.boostDrainLimitCV"));
        assertTrue(message.contains("primordialdisjunctus.boostStepCostCV"));
    }
}
