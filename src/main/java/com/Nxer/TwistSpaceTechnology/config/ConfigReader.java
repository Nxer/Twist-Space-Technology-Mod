package com.Nxer.TwistSpaceTechnology.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraftforge.common.config.Configuration;

/** One startup pass, shared by all sections writing to the same Forge file. */
public final class ConfigReader {

    private Map<String, String> machineTitles;
    private Configuration file;
    private final Map<String, Set<String>> keys = new HashMap<>();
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

    boolean hasKey(String category, String key) {
        return file.hasKey(category, key);
    }

    Configuration claim(String category, String key) {
        if (file == null) throw new IllegalStateException("Config declarations are closed");
        if (!keys.computeIfAbsent(category, ignored -> new LinkedHashSet<>())
            .add(key)) {
            throw new IllegalStateException("Duplicate config key " + path + " / " + category + "." + key);
        }
        return file;
    }

    void invalid(String category, String key, String reason) {
        errors.add(path + " / " + category + "." + key + " " + reason);
    }

    void finish() {
        // Forge appends unknown properties to the supplied list.
        keys.forEach((category, names) -> file.setCategoryPropertyOrder(category, new ArrayList<>(names)));
        keys.clear();
        machineTitles = null;
        file = null;
    }
}
