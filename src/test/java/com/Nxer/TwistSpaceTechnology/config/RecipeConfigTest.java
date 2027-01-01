package com.Nxer.TwistSpaceTechnology.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;

import net.minecraftforge.common.config.ForgeTestFile;
import net.minecraftforge.common.config.Property;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.Nxer.TwistSpaceTechnology.common.machine.GTCM_CrystallineInfinitier;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_BottledChaos;
import com.Nxer.TwistSpaceTechnology.config.ConfigFiles.Part;
import com.Nxer.TwistSpaceTechnology.config.recipe.RecipeConfig;

class RecipeConfigTest {

    private static void assertDefaults(RecipeConfig recipes) {
        assertTrue(recipes.dragonBlood.extraRecipes);
        assertFalse(recipes.plasmaForge.extraRecipes);
        assertFalse(recipes.crystallineInfinitier.singleStepCrystals);
        assertFalse(recipes.bottledChaos.markerInjection);
        assertFalse(recipes.bottledChaos.cycleRecipes);
        assertFalse(recipes.bottledChaos.oneStepTesseracts);
    }

    @Test
    void generatesOnlyTheSixOptionalRecipesInTheirOwnFile(@TempDir Path dir) throws IOException {
        var files = new ConfigFiles();
        assertDefaults(TstConfig.read(files, "1.0").recipes);
        var cfg = files.get(Part.RECIPES);
        assertEquals(
            new HashSet<>(Arrays.asList("dragonblood", "plasmaforge", "crystallineinfinitier", "bottledchaos")),
            cfg.getCategoryNames());
        assertEquals(
            Arrays.asList("extraRecipes"),
            cfg.getCategory("dragonblood")
                .getPropertyOrder());
        assertEquals(
            Arrays.asList("extraRecipes"),
            cfg.getCategory("plasmaforge")
                .getPropertyOrder());
        assertEquals(
            Arrays.asList("singleStepCrystals"),
            cfg.getCategory("crystallineinfinitier")
                .getPropertyOrder());
        assertEquals(
            Arrays.asList("markerInjection", "cycleRecipes", "oneStepTesseracts"),
            cfg.getCategory("bottledchaos")
                .getPropertyOrder());
        for (String group : cfg.getCategoryNames()) {
            for (Property property : cfg.getCategory(group)
                .values()) {
                assertEquals(Property.Type.BOOLEAN, property.getType());
                String[] lines = property.comment.split("\n");
                assertEquals(3, lines.length, property.comment);
                assertFalse(lines[0].contains(" | "), property.comment);
                assertTrue(
                    lines[1].codePoints()
                        .anyMatch(Character::isIdeographic),
                    property.comment);
                assertTrue(lines[2].startsWith("[default: "), property.comment);
            }
        }
        files.save(
            dir.resolve("TwistSpaceTechnology.cfg")
                .toFile());
        Path folder = dir.resolve("TwistSpaceTechnology");
        String recipes = new String(Files.readAllBytes(folder.resolve("Recipes.cfg")), StandardCharsets.UTF_8);
        assertTrue(recipes.contains("# ===== Bottled Chaos | 瓶中混沌 ====="));
        assertTrue(recipes.contains("    # [default: true]" + System.lineSeparator() + "    B:extraRecipes=true"));
        var general = Files.readAllLines(folder.resolve("General.cfg"), StandardCharsets.UTF_8);
        assertFalse(
            general.get(0)
                .contains("recipes"));
        assertFalse(general.contains("recipe {"));
    }

    @Test
    void recipeChoicesSurviveRestartEvenWithControllerCraftingDisabled(@TempDir Path dir) throws IOException {
        var original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        var files = new ConfigFiles();
        files.get(Part.MACHINES)
            .get("crystallineinfinitier", "enabled", false);
        files.get(Part.MODULAR)
            .get("modularizedmachinestuffs", "EnableModularizedMachineSystem", false);
        var cfg = files.get(Part.RECIPES);
        cfg.get("dragonblood", "extraRecipes", false);
        cfg.get("plasmaforge", "extraRecipes", true);
        cfg.get("crystallineinfinitier", "singleStepCrystals", true);
        cfg.get("bottledchaos", "markerInjection", true);
        cfg.get("bottledchaos", "cycleRecipes", true);
        cfg.get("bottledchaos", "oneStepTesseracts", true);
        TstConfig.read(files, "1.0");
        files.save(original);

        var loaded = TstConfig.read(ConfigFiles.open(original, ForgeTestFile::new), "1.1-dirty");
        assertFalse(loaded.machines.isCraftingEnabled(GTCM_CrystallineInfinitier.class));
        assertFalse(loaded.machines.isCraftingEnabled(MM_BottledChaos.class));
        assertFalse(loaded.recipes.dragonBlood.extraRecipes);
        assertTrue(loaded.recipes.plasmaForge.extraRecipes);
        assertTrue(loaded.recipes.crystallineInfinitier.singleStepCrystals);
        assertTrue(loaded.recipes.bottledChaos.markerInjection);
        assertTrue(loaded.recipes.bottledChaos.cycleRecipes);
        assertTrue(loaded.recipes.bottledChaos.oneStepTesseracts);
    }

    @Test
    void automaticResetRewritesRecipesAndPreservesTheControlSwitch(@TempDir Path dir) throws IOException {
        var original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        var files = new ConfigFiles();
        files.get(Part.RECIPES)
            .get("dragonblood", "extraRecipes", false);
        files.get(Part.RECIPES)
            .get("bottledchaos", "oneStepTesseracts", true);
        var regular = TstConfig.read(files, "1.0");
        assertFalse(regular.recipes.dragonBlood.extraRecipes);
        assertTrue(regular.recipes.bottledChaos.oneStepTesseracts);
        assertFalse(regular.recipes.bottledChaos.cycleRecipes);
        files.get(Part.CONTROL)
            .getCategory("general")
            .get("Auto_Reset_Config_Files")
            .set(true);
        files.save(original);

        var reset = ConfigFiles.open(original, ForgeTestFile::new);
        assertDefaults(TstConfig.read(reset, "1.1").recipes);
        reset.save(original);
        var reread = TstConfig.read(ConfigFiles.open(original, ForgeTestFile::new), "1.1");
        assertTrue(reread.general.autoReset);
        assertDefaults(reread.recipes);
    }

    @Test
    void invalidOptionsReportTheirGroupAndLeaveTheFileIntact(@TempDir Path dir) throws IOException {
        Path file = Files.createDirectories(dir.resolve("TwistSpaceTechnology"))
            .resolve("Recipes.cfg");
        String source = "dragonblood {\nB:extraRecipes=maybe\n}\nbottledchaos {\nB:cycleRecipes=1\n}\n";
        Files.write(file, source.getBytes(StandardCharsets.UTF_8));
        var files = ConfigFiles.open(
            dir.resolve("TwistSpaceTechnology.cfg")
                .toFile(),
            ForgeTestFile::new);
        String errors = assertThrows(IllegalArgumentException.class, () -> TstConfig.read(files, "1.0")).getMessage();
        assertTrue(errors.contains("Recipes.cfg / dragonblood.extraRecipes"), errors);
        assertTrue(errors.contains("Recipes.cfg / bottledchaos.cycleRecipes"), errors);
        assertEquals(source, new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
    }
}
