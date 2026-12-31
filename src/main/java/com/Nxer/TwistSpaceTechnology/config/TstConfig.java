package com.Nxer.TwistSpaceTechnology.config;

import java.io.File;
import java.io.IOException;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology;
import com.Nxer.TwistSpaceTechnology.config.ConfigFiles.Part;
import com.Nxer.TwistSpaceTechnology.config.client.ClientConfig;
import com.Nxer.TwistSpaceTechnology.config.general.CompatibilityConfig;
import com.Nxer.TwistSpaceTechnology.config.general.DebugConfig;
import com.Nxer.TwistSpaceTechnology.config.general.GeneralConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineDefaults;
import com.Nxer.TwistSpaceTechnology.config.recipe.RecipeConfig;
import com.Nxer.TwistSpaceTechnology.config.system.SystemConfig;

/** Startup settings shared by both sides. Only the loader owns the Forge configuration. */
public final class TstConfig {

    private static volatile TstConfig current;

    final GeneralConfig general;
    final MachineConfig machines;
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
        machines = new MachineConfig(
            files.reader(Part.MACHINES),
            files.reader(Part.MODULAR),
            dsp,
            files.reader(Part.THAUMCRAFT),
            systems.dysonSphere);
        recipes = new RecipeConfig(files.reader(Part.RECIPES));
        debug = new DebugConfig(files.reader(Part.GENERAL));
        client = new ClientConfig(files.reader(Part.GENERAL));
    }

    public static void load(File original) {
        try {
            ConfigFiles files = ConfigFiles.open(original, Configuration::new);
            TstConfig settings = read(files, TwistSpaceTechnology.VERSION);
            files.save(original);
            current = settings;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load or save TST configuration beside " + original, e);
        }
    }

    private static final class Version extends ConfigSection {

        private static final String CATEGORY = "00_version";
        private static final String KEY = "CurrentVersion";

        private Version(ConfigReader reader, String version) {
            super(reader, CATEGORY, "");
            Property build = reader.claim(CATEGORY, KEY, this)
                .get(CATEGORY, KEY, version, "Current Twist Space Technology version.");
            if (!build.getString()
                .equals(version)) build.set(version);
        }
    }

    static TstConfig read(ConfigFiles files, String version) {
        GeneralConfig control = new GeneralConfig(files.reader(Part.CONTROL));
        if (control.autoReset) {
            TwistSpaceTechnology.LOG
                .info("Resetting all TST settings except Config.cfg on startup (version {})", version);
            files.resetSettings();
        }

        new Version(files.reader(Part.GENERAL), version);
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

    public static <T extends MachineDefaults> T machine(Class<T> type) {
        return machines().get(type);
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
