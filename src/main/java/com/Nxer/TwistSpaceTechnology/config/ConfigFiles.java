package com.Nxer.TwistSpaceTechnology.config;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;

/** Only files belonging to the current layout are opened. */
final class ConfigFiles {

    enum Part {

        CONTROL("Config.cfg", "Persistent configuration controls. Excluded from automatic resets."),
        GENERAL("General.cfg", "Compatibility, local preferences and diagnostics"),
        RECIPES("Recipes.cfg", "Optional recipes (match client and server) | 可选配方（客户端与服务端需一致）"),
        MACHINES("Machines.cfg", "Machine settings | 机器设置"),
        MODULAR("ModularMachines.cfg", "Modular machines | 模块化机器"),
        THAUMCRAFT("Thaumcraft.cfg", "Thaumcraft | 神秘时代"),
        SYSTEMS("Systems.cfg", "Combat stats and space station"),
        DSP("DysonSphere.cfg", "Dyson Sphere Program");

        final String path;
        final String title;

        Part(String path, String title) {
            this.path = path;
            this.title = title;
        }
    }

    private final Map<Part, Configuration> files = new EnumMap<>(Part.class);
    private final Map<Part, ConfigReader> readers = new EnumMap<>(Part.class);
    private final EnumSet<Part> pruned = EnumSet.noneOf(Part.class);
    private final List<String> errors = new ArrayList<>();
    private final Map<Part, Map<String, String>> categoryTitles = new EnumMap<>(Part.class);

    ConfigFiles() {
        for (Part part : new Part[] { Part.RECIPES, Part.MACHINES, Part.MODULAR, Part.THAUMCRAFT, Part.DSP }) {
            categoryTitles.put(part, new HashMap<>());
        }
    }

    static ConfigFiles open(File original, Function<File, Configuration> open) throws IOException {
        Path folder = folder(original);
        ConfigFiles result = new ConfigFiles();
        for (Part part : Part.values()) {
            Path path = folder.resolve(part.path);
            if (Files.notExists(path)) continue;
            result.files.put(part, read(path, open));
        }

        return result;
    }

    private static Configuration read(Path path, Function<File, Configuration> open) throws IOException {
        if (!Files.isRegularFile(path)) throw new IOException("Expected a configuration file at " + path);
        // Forge can rename malformed input and regenerate it. Parse a copy so user edits remain recoverable.
        Path copy = Files.createTempFile("tst-" + path.getFileName(), ".cfg");
        try {
            Files.copy(path, copy, StandardCopyOption.REPLACE_EXISTING);
            long size = Files.size(copy);
            Configuration parsed = open.apply(copy.toFile());
            if (parsed.isChild || Files.size(copy) != size)
                throw new IOException("Cannot parse standalone file " + path);
            return parsed;
        } catch (RuntimeException e) {
            throw new IOException("Cannot parse " + path, e);
        } finally {
            Files.deleteIfExists(copy);
        }
    }

    private static Path folder(File original) {
        return original.toPath()
            .resolveSibling("TwistSpaceTechnology");
    }

    Configuration get(Part part) {
        return files.computeIfAbsent(part, ignored -> new Configuration());
    }

    ConfigReader reader(Part part) {
        return readers
            .computeIfAbsent(part, key -> new ConfigReader(get(key), key.path, errors, categoryTitles.get(key)));
    }

    void finish() {
        checkErrors();
        readers.forEach((part, reader) -> { if (reader.finish()) pruned.add(part); });
    }

    private void checkErrors() {
        if (!errors.isEmpty())
            throw new IllegalArgumentException("Invalid TST settings:\n" + String.join("\n", errors));
    }

    void resetSettings() {
        // Called before any other section has been constructed.
        files.keySet()
            .removeIf(part -> part != Part.CONTROL);
    }

    void save(File original) throws IOException {
        checkErrors();
        Path folder = folder(original);
        for (Map.Entry<Part, Configuration> entry : files.entrySet()) {
            Part part = entry.getKey();
            Configuration file = entry.getValue();
            Path path = folder.resolve(part.path);
            if (file.hasChanged() || pruned.contains(part) || Files.notExists(path)) write(path, part, file);
        }
    }

    private static void writeTitledCategory(BufferedWriter out, ConfigCategory category) throws IOException {
        // Forge prefixes even empty comment lines with "# ". Keep actual blank lines below group headings.
        StringWriter text = new StringWriter();
        try (BufferedWriter buffer = new BufferedWriter(text)) {
            category.write(buffer, 0);
        }
        String newline = System.lineSeparator();
        out.write(
            text.toString()
                .replace(newline + "    # " + newline, newline + newline));
    }

    private void write(Path path, Part part, Configuration file) throws IOException {
        Files.createDirectories(path.getParent());
        Path temp = Files.createTempFile(
            path.getParent(),
            path.getFileName()
                .toString(),
            ".tmp");
        try {
            try (BufferedWriter out = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                out.write("# Twist Space Technology - " + part.title);
                out.newLine();
                out.newLine();
                List<String> names = new ArrayList<>(file.getCategoryNames());
                if (part == Part.MACHINES && names.remove("general")) names.add(0, "general");
                if (part == Part.MODULAR && names.remove("modularizedmachinestuffs"))
                    names.add(0, "modularizedmachinestuffs");
                if (part == Part.DSP && names.remove("dsp")) names.add(0, "dsp");
                Map<String, String> titles = categoryTitles.get(part);
                for (String name : names) {
                    ConfigCategory category = file.getCategory(name);
                    if (category.isChild()) continue;
                    if (titles != null && titles.containsKey(name)) {
                        out.write("# ===== " + titles.get(name) + " =====");
                        out.newLine();
                    }
                    if (titles != null) writeTitledCategory(out, category);
                    else category.write(out, 0);
                }
            }
            try {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
