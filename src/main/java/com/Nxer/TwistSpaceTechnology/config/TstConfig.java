package com.Nxer.TwistSpaceTechnology.config;

import java.io.File;
import java.io.IOException;
import java.util.regex.Pattern;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology;
import com.Nxer.TwistSpaceTechnology.config.ConfigFiles.Part;
import com.Nxer.TwistSpaceTechnology.config.client.ClientConfig;
import com.Nxer.TwistSpaceTechnology.config.general.CompatibilityConfig;
import com.Nxer.TwistSpaceTechnology.config.general.DebugConfig;
import com.Nxer.TwistSpaceTechnology.config.general.GeneralConfig;
import com.Nxer.TwistSpaceTechnology.config.general.RecipeConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.config.machine.ThaumcraftConfig;
import com.Nxer.TwistSpaceTechnology.config.system.SystemConfig;

/** Startup settings shared by both sides. Only the loader owns the Forge configuration. */
public final class TstConfig {

    private static final Pattern TEST_BUILD = Pattern
        .compile("(?:^|[.+_-])(?:test|dirty)(?:$|[.+_-])", Pattern.CASE_INSENSITIVE);
    private static volatile TstConfig current;

    final GeneralConfig general;
    final MachineConfig machines;
    final ThaumcraftConfig thaumcraft;
    final CompatibilityConfig compatibility;
    final RecipeConfig recipes;
    final DebugConfig debug;
    final ClientConfig client;
    final SystemConfig systems;

    private TstConfig(ConfigFiles files, GeneralConfig general) {
        this.general = general;
        compatibility = new CompatibilityConfig(files.reader(Part.GENERAL));
        ConfigReader dsp = files.reader(Part.DSP);
        systems = new SystemConfig(files.reader(Part.SYSTEMS), dsp);
        machines = new MachineConfig(files.reader(Part.MACHINES), files.reader(Part.MODULAR), dsp, systems.dysonSphere);
        thaumcraft = new ThaumcraftConfig(files.reader(Part.THAUMCRAFT), machines);
        recipes = new RecipeConfig(files.reader(Part.GENERAL));
        debug = new DebugConfig(files.reader(Part.GENERAL));
        client = new ClientConfig(files.reader(Part.GENERAL));
    }

    public static void load(File original) {
        try {
            ConfigFiles files = ConfigFiles.open(original, Configuration::new);
            TstConfig settings = read(files, TwistSpaceTechnology.VERSION);
            Config.loadSystems(files);
            files.save(original);
            current = settings;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load or save TST configuration beside " + original, e);
        }
    }

    static TstConfig read(ConfigFiles files, String version) {
        GeneralConfig control = new GeneralConfig(files.reader(Part.CONTROL));
        if (control.autoResetTestBuilds && version != null
            && TEST_BUILD.matcher(version)
                .find()) {
            TwistSpaceTechnology.LOG.info("Regenerating TST configuration from defaults for test build {}", version);
            files.resetSettings();
        }

        Configuration file = files.get(Part.GENERAL);
        Property build = file.get("00_version", "CurrentVersion", version, "Current Twist Space Technology version.");
        if (!build.getString()
            .equals(version)) build.set(version);
        TstConfig settings = new TstConfig(files, control);
        files.finish();
        return settings;
    }

    private static TstConfig current() {
        TstConfig settings = current;
        if (settings == null)
            throw new IllegalStateException("TST configuration accessed before preInit completed loading it");
        return settings;
    }

    public static GeneralConfig general() {
        return current().general;
    }

    public static MachineConfig machines() {
        return current().machines;
    }

    /** Registration and processing stay available to existing machines. */
    public static boolean isCraftingEnabled(Class<?> controller) {
        return machines().isCraftingEnabled(controller);
    }

    public static <T extends MachineSettings> T machine(Class<T> type) {
        return machines().get(type);
    }

    public static ThaumcraftConfig thaumcraft() {
        return current().thaumcraft;
    }

    public static CompatibilityConfig compatibility() {
        return current().compatibility;
    }

    public static RecipeConfig recipes() {
        return current().recipes;
    }

    public static DebugConfig debug() {
        return current().debug;
    }

    public static ClientConfig client() {
        return current().client;
    }

    public static SystemConfig systems() {
        return current().systems;
    }
}
