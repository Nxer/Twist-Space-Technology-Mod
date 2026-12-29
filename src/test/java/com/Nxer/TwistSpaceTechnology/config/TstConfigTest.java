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
import java.util.Collections;
import java.util.List;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.ForgeTestFile;
import net.minecraftforge.common.config.Property;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.WirelessEnergyMultiMachineBase;
import com.Nxer.TwistSpaceTechnology.config.ConfigFiles.Part;

class TstConfigTest {

    @Test
    void defaultsKeepSectionOrder() {
        ConfigFiles files = new ConfigFiles();
        Configuration file = files.get(Part.GENERAL);
        TstConfig settings = TstConfig.read(files, "1.0");
        assertFalse(settings.general.autoResetTestBuilds);
        assertFalse(settings.machines.get(GTCM_MultiMachineBase.Settings.class).defaultBatchMode);
        assertEquals(100, settings.machines.get(WirelessEnergyMultiMachineBase.Settings.class).wirelessCycleLimit);
        assertFalse(
            files.get(Part.MACHINES)
                .hasKey("general", "MAX_PARALLEL_LIMIT"));
        assertFalse(settings.compatibility.rewriteTravelStaff);
        assertFalse(file.hasCategory("recipe"));
        assertTrue(settings.client.powerChairMusic);
        assertFalse(settings.systems.combatStats);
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
                .get("RewriteEIOTravelStaffConfig").comment.startsWith("[Ender IO compatibility]\n"));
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
        assertFalse(settings.general.autoResetTestBuilds);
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
        assertEquals(8, Part.values().length);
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
            next.get(Part.SYSTEMS)
                .hasKey("spacestation", "activateMegaSpaceStation"));
        assertFalse(
            next.get(Part.SYSTEMS)
                .hasCategory("bottledchaos"));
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
    void resetRequiresExplicitOptInAndAnExactBuildMarker() {
        ConfigFiles regular = new ConfigFiles();
        regular.get(Part.CONTROL)
            .get("general", "Auto_Reset_Config_Files", true);
        regular.get(Part.MACHINES)
            .get("general", "DEFAULT_BATCH_MODE", true);
        assertTrue(
            TstConfig.read(regular, "1.0-contest").machines.get(GTCM_MultiMachineBase.Settings.class).defaultBatchMode);
        ConfigFiles test = new ConfigFiles();
        test.get(Part.CONTROL)
            .get("general", "Auto_Reset_Config_Files", true);
        test.get(Part.MACHINES)
            .get("general", "DEFAULT_BATCH_MODE", true);
        test.get(Part.MODULAR)
            .get("modularizedmachinestuffs", "EnableModularizedMachineSystem", false);
        Configuration general = test.get(Part.GENERAL);
        general.get("debug", "showAdvCircuitAssemblyLineRecipes", true);
        general.get("debug", "logExtremeCraftingRecipes", true);
        test.get(Part.DSP)
            .get("dsp", "other", 1);
        TstConfig reset = TstConfig.read(test, "1.0-TEST.3");
        assertTrue(reset.general.autoResetTestBuilds);
        assertFalse(reset.debug.showAdvCircuitAssemblyLineRecipes);
        assertFalse(reset.debug.logExtremeCraftingRecipes);
        assertFalse(reset.machines.get(GTCM_MultiMachineBase.Settings.class).defaultBatchMode);
        assertFalse(
            test.get(Part.DSP)
                .hasKey("dsp", "other"));
        assertTrue(reset.systems.dysonSphere.enabled);
        assertTrue(reset.machines.controllers.enabled);
        ConfigFiles dirty = new ConfigFiles();
        dirty.get(Part.MACHINES)
            .get("general", "DEFAULT_BATCH_MODE", true);
        assertTrue(
            TstConfig.read(dirty, "1.0-dirty").machines.get(GTCM_MultiMachineBase.Settings.class).defaultBatchMode);
    }

    @Test
    void resetPersistsUntilDisabledAndNeverOverwritesControlFile(@TempDir Path dir) throws Exception {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        Path folder = dir.resolve("TwistSpaceTechnology");
        Files.createDirectories(folder);
        Path control = folder.resolve("Config.cfg");
        Path machines = folder.resolve("Machines.cfg");
        String enabled = "# user note\ngeneral {\n    B:Auto_Reset_Config_Files=true\n}\n";
        String custom = "general {\n    B:DEFAULT_BATCH_MODE=true\n}\n";
        Files.write(control, enabled.getBytes(StandardCharsets.UTF_8));
        for (String version : Arrays.asList("1.0-TEST.1", "1.1-dirty", "1.2")) {
            Files.write(machines, custom.getBytes(StandardCharsets.UTF_8));
            ConfigFiles files = ConfigFiles.open(original, ForgeTestFile::new);
            TstConfig settings = TstConfig.read(files, version);
            assertTrue(settings.general.autoResetTestBuilds);
            assertEquals(
                version.equals("1.2"),
                settings.machines.get(GTCM_MultiMachineBase.Settings.class).defaultBatchMode);
            files.save(original);
            assertEquals(enabled, new String(Files.readAllBytes(control), StandardCharsets.UTF_8));
            assertFalse(
                new String(Files.readAllBytes(folder.resolve("General.cfg")), StandardCharsets.UTF_8)
                    .contains("Auto_Reset_Config_Files"));
        }
        Files.write(
            control,
            enabled.replace("=true", "=false")
                .getBytes(StandardCharsets.UTF_8));
        ConfigFiles disabled = ConfigFiles.open(original, ForgeTestFile::new);
        assertTrue(
            TstConfig.read(disabled, "1.3-dirty").machines.get(GTCM_MultiMachineBase.Settings.class).defaultBatchMode);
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
        assertFalse(settings.general.autoResetTestBuilds);
        assertTrue(settings.machines.get(GTCM_MultiMachineBase.Settings.class).defaultBatchMode);
    }

    @Test
    void reportsInvalidKeysAcrossFilesBeforeSaving(@TempDir Path dir) throws Exception {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        Path folder = Files.createDirectories(dir.resolve("TwistSpaceTechnology"));
        String source = "general {\n    B:DEFAULT_BATCH_MODE=typo\n    I:DefaultCycleNum_WirelessEnergyMultiMachineBase=0\n}\n";
        Files.write(folder.resolve("Machines.cfg"), source.getBytes(StandardCharsets.UTF_8));
        String debug = "debug {\n    B:showAdvCircuitAssemblyLineRecipes=typo\n    B:logExtremeCraftingRecipes=1\n}\n";
        Files.write(folder.resolve("General.cfg"), debug.getBytes(StandardCharsets.UTF_8));
        Files.write(
            folder.resolve("Systems.cfg"),
            "combatstats {\n    B:activateCombatStats=oops\n}\n".getBytes(StandardCharsets.UTF_8));
        ConfigFiles files = ConfigFiles.open(original, ForgeTestFile::new);
        String errors = assertThrows(IllegalArgumentException.class, () -> TstConfig.read(files, "1.0")).getMessage();
        assertTrue(errors.contains("Machines.cfg / general.DEFAULT_BATCH_MODE"));
        assertTrue(errors.contains("Machines.cfg / general.DefaultCycleNum_WirelessEnergyMultiMachineBase"));
        assertTrue(errors.contains("Systems.cfg / combatstats.activateCombatStats"));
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
