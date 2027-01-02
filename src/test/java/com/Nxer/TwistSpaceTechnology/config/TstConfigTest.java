package com.Nxer.TwistSpaceTechnology.config;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.ForgeTestFile;
import net.minecraftforge.common.config.Property;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.Nxer.TwistSpaceTechnology.common.machine.TST_LargeSteamAlloySmelter;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.WirelessEnergyMultiMachineBase;
import com.Nxer.TwistSpaceTechnology.config.ConfigFiles.Part;
import com.Nxer.TwistSpaceTechnology.config.system.SystemConfig;

class TstConfigTest {

    @Test
    void defaultsKeepSectionOrder() {
        ConfigFiles files = new ConfigFiles();
        Configuration file = files.get(Part.GENERAL);
        TstConfig settings = TstConfig.read(files, "1.0");
        assertFalse(settings.general.autoReset);
        assertFalse(settings.machines.get(GTCM_MultiMachineBase.Settings.class).defaultBatchMode);
        assertEquals(100, settings.machines.get(WirelessEnergyMultiMachineBase.Settings.class).wirelessCycleLimit);
        assertFalse(
            files.get(Part.MACHINES)
                .hasKey("general", "MAX_PARALLEL_LIMIT"));
        assertFalse(settings.compatibility.rewriteTravelStaff);
        assertFalse(file.hasCategory("recipe"));
        assertTrue(settings.client.powerChairMusic);
        assertFalse(file.hasKey("debug", "Debug_remove_sciencenotleisure_CompressedStargateTier7_ExtremeRecipe"));
        assertFalse(settings.debug.showAdvCircuitAssemblyLineRecipes);
        assertFalse(settings.debug.logExtremeCraftingRecipes);
        assertEquals(
            Arrays.asList("showAdvCircuitAssemblyLineRecipes", "logExtremeCraftingRecipes"),
            file.getCategory("debug")
                .getPropertyOrder());
        assertFalse(file.hasKey("debug", "Debug_DisplayAdvCircuitAssemblyLineCurrentRecipe"));
        Configuration machines = files.get(Part.MACHINES);
        assertFalse(machines.hasKey("starcoreminer", "debug"));
        assertEquals(
            Arrays.asList("RewriteEIOTravelStaffConfig"),
            file.getCategory("general")
                .getPropertyOrder());
        assertEquals(
            Arrays.asList("DEFAULT_BATCH_MODE", "DefaultCycleNum_WirelessEnergyMultiMachineBase"),
            machines.getCategory("general")
                .getPropertyOrder());
        assertTrue(
            machines.getCategory("general")
                .get("DEFAULT_BATCH_MODE").comment.startsWith("[Machine defaults | 机器默认设置]\n"));
        assertTrue(
            file.getCategory("general")
                .get("RewriteEIOTravelStaffConfig").comment.startsWith("[Ender IO compatibility | Ender IO 兼容]\n"));
        assertFalse(
            machines.getCategory("general")
                .get("DefaultCycleNum_WirelessEnergyMultiMachineBase").comment.contains("[Machine defaults | 机器默认设置]"));
        assertEquals(
            Property.Type.BOOLEAN,
            files.get(Part.GENERAL)
                .getCategory("powerchairbgm")
                .get("Enable Power Chair BGM")
                .getType());
        assertEquals(
            Property.Type.INTEGER,
            machines.getCategory("general")
                .get("DefaultCycleNum_WirelessEnergyMultiMachineBase")
                .getType());
    }

    @Test
    void legacySystemsFileCannotEnableUnfinishedFeatures(@TempDir Path dir) throws IOException {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        Path legacy = Files.createDirectories(dir.resolve("TwistSpaceTechnology"))
            .resolve("Systems.cfg");
        String text = "combatstats {\n    B:activateCombatStats=true\n}\n"
            + "spacestation {\n    B:activateMegaSpaceStation=true\n}\n";
        Files.write(legacy, text.getBytes(StandardCharsets.UTF_8));

        ConfigFiles files = ConfigFiles.open(original, ForgeTestFile::new);
        TstConfig.read(files, "1.0");
        files.save(original);
        assertFalse(SystemConfig.COMBAT_STATS);
        assertFalse(SystemConfig.SPACE_STATION);
        assertArrayEquals(text.getBytes(StandardCharsets.UTF_8), Files.readAllBytes(legacy));
    }

    @Test
    void enderIoTravelStaffOverrideRoundTripsInGeneral(@TempDir Path dir) throws IOException {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        ConfigFiles files = new ConfigFiles();
        files.get(Part.GENERAL)
            .get("general", "RewriteEIOTravelStaffConfig", true);
        TstConfig.read(files, "1.0");
        files.save(original);

        var loaded = TstConfig.read(ConfigFiles.open(original, ForgeTestFile::new), "1.1");
        assertTrue(loaded.compatibility.rewriteTravelStaff);
    }

    @Test
    void debugOptionsRoundTripIndependently(@TempDir Path dir) throws IOException {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        for (boolean showRecipes : new boolean[] { false, true }) {
            ConfigFiles files = new ConfigFiles();
            Configuration general = files.get(Part.GENERAL);
            general.get("debug", "showAdvCircuitAssemblyLineRecipes", showRecipes);
            general.get("debug", "logExtremeCraftingRecipes", !showRecipes);
            TstConfig.read(files, "1.0");
            files.save(original);

            var loaded = TstConfig.read(ConfigFiles.open(original, ForgeTestFile::new), "1.1");
            assertEquals(showRecipes, loaded.debug.showAdvCircuitAssemblyLineRecipes);
            assertEquals(!showRecipes, loaded.debug.logExtremeCraftingRecipes);
        }
    }

    @Test
    void ignoresOtherLayoutsWithoutWritingMarkersOrChangingTheirFiles(@TempDir Path dir) throws Exception {
        Path original = dir.resolve("TwistSpaceTechnology.cfg");
        Path folder = dir.resolve("TwistSpaceTechnology");
        Files.createDirectories(folder.resolve("systems"));
        String old = "general {\nB:DEFAULT_BATCH_MODE=true\nB:Auto_Reset_Config_Files=true\n}\n";
        Files.write(original, old.getBytes(StandardCharsets.UTF_8));
        Path previous = folder.resolve("systems/ModularMachines.cfg");
        Files.write(previous, "unreadable old settings".getBytes(StandardCharsets.UTF_8));
        ConfigFiles files = ConfigFiles.open(original.toFile(), ForgeTestFile::new);
        TstConfig settings = TstConfig.read(files, "1.0-dirty");
        assertFalse(settings.general.autoReset);
        assertFalse(settings.machines.get(GTCM_MultiMachineBase.Settings.class).defaultBatchMode);
        assertTrue(settings.machines.controllers.enabled);
        files.save(original.toFile());
        assertEquals(old, new String(Files.readAllBytes(original), StandardCharsets.UTF_8));
        assertEquals("unreadable old settings", new String(Files.readAllBytes(previous), StandardCharsets.UTF_8));
        assertFalse(Files.exists(folder.resolve("legacy/.imported")));
        assertFalse(Files.exists(folder.resolve("legacy/.merged")));
    }

    @Test
    void defaultsGroupSmallSectionsAndOrderMachineSettings(@TempDir Path dir) throws Exception {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        ConfigFiles files = ConfigFiles.open(original, ForgeTestFile::new);
        TstConfig.read(files, "1.0");
        files.save(original);
        Path folder = dir.resolve("TwistSpaceTechnology");
        assertFalse(original.exists());
        assertFalse(Files.exists(folder.resolve("legacy")));
        var machines = files.get(Part.MACHINES);
        assertTrue(
            files.get(Part.MODULAR)
                .hasKey("dimensionallytranscendentmatterplasmaforgeprototypemk2", "minFuelMultiplier"));
        for (String name : machines.getCategoryNames()) {
            for (String key : machines.getCategory(name)
                .keySet()) {
                assertFalse(key.startsWith("Mode_Default_"), key);
            }
        }
        assertFalse(Files.exists(folder.resolve("legacy/.imported")));
        String general = new String(Files.readAllBytes(folder.resolve("General.cfg")), StandardCharsets.UTF_8)
            .replace("\r\n", "\n");
        assertTrue(
            general.contains(
                "# Log each extreme crafting recipe during loading\n"
                    + "    # 加载时记录每条极限合成配方的明细\n    # [default: false]\n    B:logExtremeCraftingRecipes=false"));
        String control = new String(Files.readAllBytes(folder.resolve("Config.cfg")), StandardCharsets.UTF_8)
            .replace("\r\n", "\n");
        assertTrue(control.contains("\n    # [default: false]\n    B:Auto_Reset_Config_Files=false"));
        assertEquals(7, Part.values().length);
        assertFalse(Files.exists(folder.resolve("Systems.cfg")));
        for (Part part : Part.values()) {
            assertTrue(Files.isRegularFile(folder.resolve(part.path)), part.path);
        }
        String dsp = new String(Files.readAllBytes(folder.resolve("DysonSphere.cfg")), StandardCharsets.UTF_8);
        assertTrue(dsp.contains("[Launch time and energy | 发射耗时与功耗]"));
        assertTrue(dsp.indexOf("solarSailSeconds") < dsp.indexOf("solarSailEUt"));
        ConfigFiles next = ConfigFiles.open(original, ForgeTestFile::new);
        var modular = next.get(Part.MODULAR)
            .getCategoryNames();
        var sphere = next.get(Part.DSP)
            .getCategoryNames();
        assertTrue(
            modular.containsAll(
                Arrays.asList(
                    "modularizedmachinestuffs",
                    "bottledchaos",
                    "massfabricatorgenesis",
                    "largeneutronoscillator",
                    "dimensionallytranscendentmatterplasmaforgeprototypemk2")));
        assertTrue(
            sphere.containsAll(
                Arrays.asList("dsp", "strangematteraggregator", "dsplauncher", "dspreceiver", "artificialstar")));
        var ordinary = next.get(Part.MACHINES)
            .getCategoryNames();
        assertTrue(Collections.disjoint(ordinary, modular));
        assertTrue(Collections.disjoint(ordinary, sphere));
        assertTrue(Collections.disjoint(modular, sphere));
        assertEquals(
            4,
            next.get(Part.DSP)
                .getCategory("dsp")
                .size());
        assertTrue(
            next.get(Part.RECIPES)
                .hasKey("bottledchaos", "cycleRecipes"));
        assertFalse(
            next.get(Part.GENERAL)
                .hasCategory("recipe"));
        assertFalse(
            next.get(Part.MODULAR)
                .hasKey("bottledchaos", "CycleRecipes"));
        assertTrue(
            next.get(Part.DSP)
                .hasKey("dsp", "enabled"));
        assertTrue(
            next.get(Part.MODULAR)
                .hasKey("modularizedmachinestuffs", "SpeedMultiplierOfSpeedController"));
        assertFalse(
            next.get(Part.MACHINES)
                .hasCategory("dsp"));
    }

    @Test
    void brokenSplitFileRemainsEditableWhenParserRegeneratesIt(@TempDir Path dir) throws Exception {
        Path path = dir.resolve("TwistSpaceTechnology/General.cfg");
        Files.createDirectories(path.getParent());
        Files.write(path, "broken".getBytes(StandardCharsets.UTF_8));
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        IOException error = assertThrows(IOException.class, () -> ConfigFiles.open(original, copy -> {
            // Simulate Forge replacing an unreadable file with an empty one.
            try {
                Files.write(copy.toPath(), new byte[0]);
            } catch (IOException e) {
                throw new AssertionError(e);
            }
            return new Configuration();
        }));
        assertTrue(
            error.getMessage()
                .contains("General.cfg"));
        assertEquals("broken", new String(Files.readAllBytes(path), StandardCharsets.UTF_8));
    }

    @Test
    void prunesUndeclaredPropertiesAndNestedCategoriesAfterInheritance(@TempDir Path dir) throws IOException {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        Path folder = dir.resolve("TwistSpaceTechnology");
        ConfigFiles defaults = new ConfigFiles();
        TstConfig.read(defaults, "1.0");
        defaults.save(original);
        for (Part part : Part.values()) {
            Path path = folder.resolve(part.path);
            String text = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
            text = text.replaceFirst("\\{", "{\n    B:obsolete=true\n    nested {\n        B:old=true\n    }")
                + "\nlegacy {\n    nested {\n        B:old=true\n    }\n}\nempty {\n}\n";
            if (part == Part.GENERAL)
                text = text.replace("logExtremeCraftingRecipes=false", "logExtremeCraftingRecipes=true");
            if (part == Part.MACHINES)
                text = text.replace("largesteamalloysmelter {", "largesteamalloysmelter {\n    D:euMultiplier=0.75");
            Files.write(path, text.getBytes(StandardCharsets.UTF_8));
        }
        ConfigFiles edited = ConfigFiles.open(original, ForgeTestFile::new);
        TstConfig.read(edited, "1.0");
        edited.save(original);

        ConfigFiles clean = ConfigFiles.open(original, ForgeTestFile::new);
        for (Part part : Part.values()) {
            Configuration file = clean.get(part);
            assertEquals(
                defaults.get(part)
                    .getCategoryNames(),
                file.getCategoryNames(),
                part.path);
            for (String name : file.getCategoryNames()) {
                assertFalse(file.hasKey(name, "obsolete"), part.path);
            }
        }
        String general = new String(Files.readAllBytes(folder.resolve("General.cfg")), StandardCharsets.UTF_8);
        assertTrue(general.indexOf("00_version {") < general.indexOf("debug {"));
        assertTrue(general.contains("S:CurrentVersion=1.0"));
        TstConfig settings = TstConfig.read(clean, "1.0");
        assertTrue(settings.debug.logExtremeCraftingRecipes);
        assertEquals(
            0.75f,
            settings.machines.processing(TST_LargeSteamAlloySmelter.class)
                .powerOr(1F));
        assertFalse(settings.general.autoReset);
    }

    @Test
    void unchangedFilesKeepUserNotesAndTimestamps(@TempDir Path dir) throws IOException {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        Path folder = dir.resolve("TwistSpaceTechnology");
        ConfigFiles initial = new ConfigFiles();
        TstConfig.read(initial, "1.0");
        initial.save(original);
        var timestamp = FileTime.fromMillis(1_600_000_000_000L);
        for (Part part : Part.values()) {
            Path path = folder.resolve(part.path);
            Files.write(path, "# user note\n".getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);
            Files.setLastModifiedTime(path, timestamp);
        }
        ConfigFiles unchanged = ConfigFiles.open(original, ForgeTestFile::new);
        TstConfig.read(unchanged, "1.0");
        unchanged.save(original);
        for (Part part : Part.values()) {
            Path path = folder.resolve(part.path);
            assertEquals(timestamp, Files.getLastModifiedTime(path), part.path);
            assertTrue(
                new String(Files.readAllBytes(path), StandardCharsets.UTF_8).endsWith("# user note\n"),
                part.path);
        }
    }

    @Test
    void optInResetsAllSettingsFilesOnEveryReleaseStartup(@TempDir Path dir) throws IOException {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        Path folder = dir.resolve("TwistSpaceTechnology");
        ConfigFiles defaults = new ConfigFiles();
        TstConfig.read(defaults, "1.0");
        defaults.save(original);
        var expected = new EnumMap<Part, byte[]>(Part.class);
        for (Part part : Part.values()) {
            if (part != Part.CONTROL) expected.put(part, Files.readAllBytes(folder.resolve(part.path)));
        }

        Path control = folder.resolve("Config.cfg");
        String enabled = "# user note\ngeneral {\n    B:Auto_Reset_Config_Files=true\n}\n";
        Files.write(control, enabled.getBytes(StandardCharsets.UTF_8));
        for (int run = 0; run < 2; run++) {
            for (Part part : expected.keySet()) {
                String text = new String(expected.get(part), StandardCharsets.UTF_8);
                String edited = text.replace("=true", "=false");
                if (edited.equals(text)) edited = text.replace("=false", "=true");
                assertFalse(edited.equals(text), part.path);
                Files.write(folder.resolve(part.path), edited.getBytes(StandardCharsets.UTF_8));
            }
            ConfigFiles files = ConfigFiles.open(original, ForgeTestFile::new);
            TstConfig settings = TstConfig.read(files, "1.0");
            assertTrue(settings.general.autoReset);
            files.save(original);
            assertArrayEquals(enabled.getBytes(StandardCharsets.UTF_8), Files.readAllBytes(control));
            for (Part part : expected.keySet()) {
                assertArrayEquals(expected.get(part), Files.readAllBytes(folder.resolve(part.path)), part.path);
            }
        }

        Files.write(
            control,
            enabled.replace("=true", "=false")
                .getBytes(StandardCharsets.UTF_8));
        Files.write(
            folder.resolve("Machines.cfg"),
            "general {\nB:DEFAULT_BATCH_MODE=true\n}\n".getBytes(StandardCharsets.UTF_8));
        ConfigFiles disabled = ConfigFiles.open(original, ForgeTestFile::new);
        assertTrue(TstConfig.read(disabled, "1.0").machines.get(GTCM_MultiMachineBase.Settings.class).defaultBatchMode);
    }

    @Test
    void readsResetSwitchOnlyFromControlFile(@TempDir Path dir) throws IOException {
        Path folder = Files.createDirectories(dir.resolve("TwistSpaceTechnology"));
        Files.write(
            folder.resolve("General.cfg"),
            "general {\nB:Auto_Reset_Config_Files=true\n}\n".getBytes(StandardCharsets.UTF_8));
        Files.write(
            folder.resolve("Machines.cfg"),
            "general {\nB:DEFAULT_BATCH_MODE=true\n}\n".getBytes(StandardCharsets.UTF_8));
        ConfigFiles files = ConfigFiles.open(
            dir.resolve("TwistSpaceTechnology.cfg")
                .toFile(),
            ForgeTestFile::new);
        TstConfig settings = TstConfig.read(files, "1.0-test");
        assertFalse(settings.general.autoReset);
        assertTrue(settings.machines.get(GTCM_MultiMachineBase.Settings.class).defaultBatchMode);
    }

    @Test
    void reportsInvalidKeysAcrossFilesBeforeSaving(@TempDir Path dir) throws Exception {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        Path folder = Files.createDirectories(dir.resolve("TwistSpaceTechnology"));
        String source = "general {\n    B:DEFAULT_BATCH_MODE=typo\n    I:DefaultCycleNum_WirelessEnergyMultiMachineBase=0\n}\n";
        Files.write(folder.resolve("Machines.cfg"), source.getBytes(StandardCharsets.UTF_8));
        String debug = "general {\n    B:RewriteEIOTravelStaffConfig=typo\n}\n"
            + "legacy {\n    B:old=true\n}\ndebug {\n    B:showAdvCircuitAssemblyLineRecipes=typo\n    B:logExtremeCraftingRecipes=1\n}\n";
        Files.write(folder.resolve("General.cfg"), debug.getBytes(StandardCharsets.UTF_8));
        ConfigFiles files = ConfigFiles.open(original, ForgeTestFile::new);
        String errors = assertThrows(IllegalArgumentException.class, () -> TstConfig.read(files, "1.0")).getMessage();
        assertTrue(
            files.get(Part.GENERAL)
                .hasKey("legacy", "old"));
        assertThrows(IllegalArgumentException.class, () -> files.save(original));
        assertTrue(errors.contains("Machines.cfg / general.DEFAULT_BATCH_MODE"));
        assertTrue(errors.contains("Machines.cfg / general.DefaultCycleNum_WirelessEnergyMultiMachineBase"));
        assertTrue(errors.contains("General.cfg / general.RewriteEIOTravelStaffConfig"));
        assertTrue(errors.contains("General.cfg / debug.showAdvCircuitAssemblyLineRecipes"));
        assertTrue(errors.contains("General.cfg / debug.logExtremeCraftingRecipes"));
        assertEquals(debug, new String(Files.readAllBytes(folder.resolve("General.cfg")), StandardCharsets.UTF_8));
        assertEquals(source, new String(Files.readAllBytes(folder.resolve("Machines.cfg")), StandardCharsets.UTF_8));
        assertFalse(Files.exists(folder.resolve("Config.cfg")));
    }

    @Test
    void rejectsDuplicateKeysAcrossSectionsAndLateDeclarations() {
        ConfigFiles files = new ConfigFiles();
        ConfigReader reader = files.reader(Part.GENERAL);
        new Example(reader);
        assertThrows(IllegalStateException.class, () -> new Example(reader));
        files.finish();
        assertThrows(IllegalStateException.class, () -> new Example(reader));
    }

    @Test
    void preservesLongPrecisionAndCopiesLists() {
        ConfigFiles files = new ConfigFiles();
        Configuration file = files.get(Part.GENERAL);
        file.get("example", "energy", Long.toString(Long.MAX_VALUE));
        file.get("example", "tiers", new int[] { 8, 16, 32 });
        file.get("example", "names", new String[] { "sample" });
        ConfigReader reader = files.reader(Part.GENERAL);
        Example example = new Example(reader);
        files.finish();
        assertEquals(Long.MAX_VALUE, example.energy);
        assertEquals(40, example.ticks);
        assertEquals(3, example.seconds);
        assertEquals(Mode.NORMAL, example.mode);
        assertEquals(Arrays.asList(8, 16, 32), example.tiers);
        file.getCategory("example")
            .get("names")
            .getStringList()[0] = "changed";
        assertEquals("sample", example.names.get(0));
        assertThrows(UnsupportedOperationException.class, () -> example.tiers.set(0, 10));
    }

    @Test
    void rejectsInvalidNumericListsAndNonFiniteValues() {
        ConfigFiles files = new ConfigFiles();
        Configuration file = files.get(Part.GENERAL);
        file.get("example", "tiers", new int[] { 8 });
        file.get("example", "chance", Double.NaN);
        file.get("example", "energy", "9223372036854775808");
        ConfigReader reader = files.reader(Part.GENERAL);
        new Example(reader);
        String errors = assertThrows(IllegalArgumentException.class, files::finish).getMessage();
        assertTrue(errors.contains("example.tiers"));
        assertTrue(errors.contains("example.chance"));
        assertTrue(errors.contains("example.energy"));
    }

    private enum Mode {
        NORMAL,
        FAST
    }

    private static final class Example extends ConfigSection {

        final long energy = longValue("energy", 1, 1, Long.MAX_VALUE, "Energy");
        final int ticks = ticks("ticks", 40, 1, 100, "Cycle");
        final int seconds = seconds("seconds", 3, 1, 10, "Delay");
        final Mode mode = enumValue("mode", Mode.NORMAL, "Mode");
        final double chance = probability("chance", 0.5, "Chance");
        final List<Integer> tiers = intArray("tiers", new int[] { 1, 2 }, 1, 32, "Tiers");
        final List<String> names = stringList("names", new String[0], "Names");

        Example(ConfigReader reader) {
            super(reader, "Example", "");
        }
    }
}
