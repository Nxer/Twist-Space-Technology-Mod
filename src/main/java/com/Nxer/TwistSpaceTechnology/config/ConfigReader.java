package com.Nxer.TwistSpaceTechnology.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraftforge.common.config.Configuration;

/** One startup pass, shared by all sections writing to the same Forge file. */
public final class ConfigReader {

    private Map<String, String> machineTitles;
    private Configuration file;
    private final Map<String, Map<String, ConfigSection>> declarations = new HashMap<>();
    private final List<String> errors;
    private final String path;

    ConfigReader(Configuration file, String path, List<String> errors, Map<String, String> machineTitles) {
        this.machineTitles = machineTitles;
        this.path = path;
        this.errors = errors;
        this.file = file;
    }

    boolean isMachineFile() {
        return machineTitles != null;
    }

    void title(String category, String title) {
        if (machineTitles == null) throw new IllegalStateException("Expected an open machine configuration");
        machineTitles.put(category, title);
    }

    ConfigSection declaredBy(String category, String key) {
        var entries = declarations.get(category);
        return entries == null ? null : entries.get(key);
    }

    boolean hasOverride(String category, String key) {
        return declaredBy(category, key) == null && file.hasKey(category, key);
    }

    Configuration claim(String category, String key, ConfigSection section) {
        if (file == null) throw new IllegalStateException("Config declarations are closed");
        if (declarations.computeIfAbsent(category, ignored -> new LinkedHashMap<>())
            .putIfAbsent(key, section) != null) {
            throw new IllegalStateException("Duplicate config key " + path + " / " + category + "." + key);
        }
        return file;
    }

    void invalid(String category, String key, String reason) {
        errors.add(path + " / " + category + "." + key + " " + reason);
    }

    void finish() {
        declarations.forEach((category, entries) -> {
            // Keep the heading and its fields first even if another base registered in this category earlier.
            List<String> order = new ArrayList<>(entries.size());
            entries.forEach((key, section) -> { if (section.startsCategory) order.add(key); });
            entries.forEach((key, section) -> { if (!section.startsCategory) order.add(key); });
            file.setCategoryPropertyOrder(category, order);
        });
        declarations.clear();
        machineTitles = null;
        file = null;
    }
}
