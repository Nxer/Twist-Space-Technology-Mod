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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.util.StringTranslate;
import net.minecraftforge.common.config.ForgeTestFile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.Nxer.TwistSpaceTechnology.common.machine.GTCM_ElvenWorkshop;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_IndustrialMagicMatrix;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BloodyHell;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_EcoSphereSimulator;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IndustrialAlchemyTower;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_InfusionMaterialDispenser;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_PrimordialDisjunctus;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SkypiercerTower;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_StarThatNeverWas;
import com.Nxer.TwistSpaceTechnology.config.ConfigFiles.Part;

class ThaumcraftConfigTest {

    @Test
    void writesIndependentMachineSectionsAndKeepsOriginalDefaults(@TempDir Path dir) throws IOException {
        ConfigFiles files = new ConfigFiles();
        var machines = TstConfig.read(files, "1").machines;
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
        assertTrue(text.contains("ElvenWorkshop | 精灵工坊"));
        assertTrue(text.contains("Eco-Sphere Simulator | 拟似生态圈"));
        assertTrue(text.contains("Bloody Hell | 血狱"));
        assertTrue(text.contains("The Star That Never Was | 未曾存在之星"));
        assertTrue(text.contains("I:purificationDrainLimitCV=200"));
        assertTrue(text.contains("I:purificationStepCostCV=50"));
        assertTrue(text.contains("I:boostDrainLimitCV=640"));
        assertTrue(text.contains("I:boostStepCostCV=40"));
        assertFalse(text.contains("boostReduction"));
        assertTrue(text.contains("# [default: 16, range: 1 to 2147483647]\n    I:essentiaParallelPerRing=16"));
        assertEquals(
            10,
            files.get(Part.THAUMCRAFT)
                .getCategoryNames()
                .size());
        for (String category : files.get(Part.THAUMCRAFT)
            .getCategoryNames()) {
            assertFalse(
                files.get(Part.MACHINES)
                    .hasCategory(category));
        }
        var matrix = machines.get(GT_TileEntity_IndustrialMagicMatrix.Settings.class);
        var alchemy = machines.get(TST_IndustrialAlchemyTower.Settings.class);
        var disjunctus = machines.get(TST_PrimordialDisjunctus.Settings.class);
        var tower = machines.get(TST_SkypiercerTower.Settings.class);
        assertEquals(Arrays.asList(32, 64, 128, 256), matrix.parallelByTier);
        assertEquals(Arrays.asList(1, 32, 243, 1024), alchemy.parallelByTier);
        assertEquals(11.4514, matrix.maxNodeSpeedMultiplier);
        assertEquals(11.4514, alchemy.maxNodeSpeedMultiplier);
        assertEquals(20, disjunctus.baseRecipeSeconds);
        assertEquals(16, disjunctus.primalAspectsPerParallel);
        assertEquals(1, tower.essentiaParallel(0));
        assertEquals(18, tower.passiveParallel(3));
        assertEquals(18, tower.crystalParallel(3));
        assertEquals(48, tower.essentiaParallel(3));
        assertEquals(Integer.MAX_VALUE, tower.essentiaParallel(Integer.MAX_VALUE));
    }

    @Test
    void matrixTooltipOnlyPromisesDoublingWhenEveryTierDoubles() throws IOException {
        var defaults = matrix();
        assertTrue(defaults.parallelsDoubleEachTier());
        assertTooltip(
            defaults.text.key("info.04"),
            "Each Essentia Diffusion Cell tier doubles parallels (§b32§7 to §b256§7).",
            "基础并行 §b32§7, 源质扩散单元每升一级翻倍, 最高 §b256§7.",
            defaults.parallelByTier.get(0),
            defaults.parallelByTier.get(3));

        var doubled = matrix(16, 32, 64, 128);
        assertTrue(doubled.parallelsDoubleEachTier());
        assertTooltip(
            doubled.text.key("info.04"),
            "Each Essentia Diffusion Cell tier doubles parallels (§b16§7 to §b128§7).",
            "基础并行 §b16§7, 源质扩散单元每升一级翻倍, 最高 §b128§7.",
            doubled.parallelByTier.get(0),
            doubled.parallelByTier.get(3));

        var uneven = matrix(10, 20, 50, 100);
        assertFalse(uneven.parallelsDoubleEachTier());
        assertTooltip(
            uneven.text.key("info.06"),
            "T1-T4 Essentia Diffusion Cells allow §b10§7/§b20§7/§b50§7/§b100§7 parallels.",
            "源质扩散单元 T1-T4 分别提供 §b10§7/§b20§7/§b50§7/§b100§7 并行.",
            uneven.parallelByTier.toArray());
        assertFalse(matrix(32, 65, 128, 256).parallelsDoubleEachTier());
    }

    private static GT_TileEntity_IndustrialMagicMatrix.Settings matrix(int... tiers) {
        var files = new ConfigFiles();
        if (tiers.length > 0) files.get(Part.THAUMCRAFT)
            .get("industrialmagicmatrix", "parallelByTier", tiers);
        return TstConfig.read(files, "1").machines.get(GT_TileEntity_IndustrialMagicMatrix.Settings.class);
    }

    @Test
    void primordialTooltipKeepsOutputAndDurationInLocaleOrder() throws IOException {
        var defaults = primordial(new ConfigFiles());
        assertTooltip(
            defaults.text.key("info.04"),
            "At §b1 A EV§7, each parallel yields §b16§7 of each primal every §b20 s§7.",
            "§b1 A EV§7 下每批耗时 §b20 秒§7, 每并行各产 §b16§7 点.",
            defaults.primalAspectsPerParallel,
            defaults.baseRecipeSeconds);

        var files = new ConfigFiles();
        var file = files.get(Part.THAUMCRAFT);
        file.get("primordialdisjunctus", "primalAspectsPerParallel", 9);
        file.get("primordialdisjunctus", "baseRecipeSeconds", 37);
        var custom = primordial(files);
        assertTooltip(
            custom.text.key("info.04"),
            "At §b1 A EV§7, each parallel yields §b9§7 of each primal every §b37 s§7.",
            "§b1 A EV§7 下每批耗时 §b37 秒§7, 每并行各产 §b9§7 点.",
            custom.primalAspectsPerParallel,
            custom.baseRecipeSeconds);
    }

    private static void assertTooltip(String key, String english, String chinese, Object... values) throws IOException {
        assertEquals(english, formatTooltip("en_US", key, values));
        assertEquals(chinese, formatTooltip("zh_CN", key, values));
    }

    private static String formatTooltip(String locale, String key, Object... values) throws IOException {
        String path = "/assets/gtnhcommunitymod/lang/" + locale + ".lang";
        try (var input = ThaumcraftConfigTest.class.getResourceAsStream(path)) {
            var lang = StringTranslate.parseLangFile(input);
            return String.format(Locale.ROOT, lang.get(key), values);
        }
    }

    private static TST_PrimordialDisjunctus.Settings primordial(ConfigFiles files) {
        return TstConfig.read(files, "1").machines.get(TST_PrimordialDisjunctus.Settings.class);
    }

    @Test
    void ordoPurificationAccumulatesWholeStepsAndCapsAtFullEfficiency() {
        var settings = primordial(new ConfigFiles());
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
        var disabled = primordial(files);
        assertEquals(10, disabled.applyPurificationGain(10, 200));
        assertEquals(16, disabled.boostSteps(640));

        files = new ConfigFiles();
        var file = files.get(Part.THAUMCRAFT);
        file.get("primordialdisjunctus", "purificationDrainLimitCV", Integer.MAX_VALUE);
        file.get("primordialdisjunctus", "purificationStepCostCV", 1);
        file.get("primordialdisjunctus", "purificationGainMultiplier", 100);
        var max = primordial(files);
        assertEquals(100, max.applyPurificationGain(50, Integer.MAX_VALUE));
    }

    @Test
    void perditioBoostUsesWholeStepsAndReportsOnlyTheBonus() {
        var settings = primordial(new ConfigFiles());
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
        var disabled = primordial(files);
        assertEquals(0, disabled.boostSteps(640));

        files = new ConfigFiles();
        file = files.get(Part.THAUMCRAFT);
        file.get("primordialdisjunctus", "boostDrainLimitCV", Integer.MAX_VALUE);
        file.get("primordialdisjunctus", "boostStepCostCV", 1);
        file.get("primordialdisjunctus", "boostGainMultiplier", 100);
        file.get("primordialdisjunctus", "boostMultiplier", 16);
        var max = primordial(files);
        assertEquals(100L * Integer.MAX_VALUE * 16 * 100, max.boostPercent(max.boostSteps(Integer.MAX_VALUE)));
    }

    @Test
    void switchesDoNotControlUnrelatedSections() {
        Map<String, Class<?>> controllers = new LinkedHashMap<>();
        controllers.put("industrialmagicmatrix", GT_TileEntity_IndustrialMagicMatrix.class);
        controllers.put("industrialalchemytower", TST_IndustrialAlchemyTower.class);
        controllers.put("primordialdisjunctus", TST_PrimordialDisjunctus.class);
        controllers.put("skypiercertower", TST_SkypiercerTower.class);
        controllers.put("infusionmaterialdispenser", TST_InfusionMaterialDispenser.class);
        controllers.put("elvenworkshop", GTCM_ElvenWorkshop.class);
        controllers.put("starthatneverwas", TST_StarThatNeverWas.class);
        controllers.put("bloodyhell", TST_BloodyHell.class);
        controllers.put("ecospheresimulator", TST_EcoSphereSimulator.class);

        var sections = new ArrayList<>(controllers.keySet());
        sections.add("essentiadiscretizer");
        for (int mask = 0; mask < (1 << sections.size()); mask++) {
            ConfigFiles files = new ConfigFiles();
            var disabled = new HashSet<String>();
            for (int i = 0; i < sections.size(); i++) {
                if ((mask & (1 << i)) != 0) disabled.add(sections.get(i));
            }
            disabled.forEach(
                id -> files.get(Part.THAUMCRAFT)
                    .get(id, "enabled", false));
            var machines = TstConfig.read(files, "1").machines;
            controllers.forEach(
                (id, controller) -> assertEquals(!disabled.contains(id), machines.isCraftingEnabled(controller), id));
            assertEquals(!disabled.contains("essentiadiscretizer"), machines.essentiaDiscretizer.enabled);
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
            var machines = TstConfig.read(files, "1").machines;
            var alchemy = machines.get(TST_IndustrialAlchemyTower.Settings.class);
            var tower = machines.get(TST_SkypiercerTower.Settings.class);
            var settings = machines.get(TST_PrimordialDisjunctus.Settings.class);
            assertFalse(machines.get(GT_TileEntity_IndustrialMagicMatrix.Settings.class).enabled);
            assertTrue(alchemy.enabled);
            assertEquals(Arrays.asList(1, 2, 3, 4), alchemy.parallelByTier);
            assertEquals(3.9, alchemy.maxNodeSpeedMultiplier);
            assertEquals(10, tower.passiveParallel(2));
            assertEquals(16, tower.crystalParallel(2));
            assertEquals(22, tower.essentiaParallel(2));
            assertEquals(40, settings.baseRecipeSeconds);
            assertEquals(0, settings.purificationReduction);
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
        var defaults = TstConfig.read(reset, "1-test").machines;
        assertTrue(defaults.get(GT_TileEntity_IndustrialMagicMatrix.Settings.class).enabled);
        assertEquals(200, defaults.get(TST_PrimordialDisjunctus.Settings.class).purificationDrainLimitCV);
        assertEquals(50, defaults.get(TST_PrimordialDisjunctus.Settings.class).purificationStepCostCV);
        assertEquals(
            16,
            defaults.get(TST_SkypiercerTower.Settings.class)
                .essentiaParallel(1));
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
