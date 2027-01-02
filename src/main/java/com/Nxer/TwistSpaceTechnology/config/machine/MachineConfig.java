package com.Nxer.TwistSpaceTechnology.config.machine;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;
import com.Nxer.TwistSpaceTechnology.config.system.SystemConfig;

import gregtech.api.enums.VoltageIndex;

public final class MachineConfig {

    public final Controllers controllers;
    public final EssentiaDiscretizer essentiaDiscretizer;
    public final SystemConfig.DysonSphere dysonSphere;
    private final Map<Class<?>, MachineDefaults> byOwner = new LinkedHashMap<>();
    private final Map<Class<?>, MachineDefaults> bySettings = new HashMap<>();

    public MachineConfig(ConfigReader reader, ConfigReader modular, ConfigReader dsp, ConfigReader thaumcraft,
        SystemConfig.DysonSphere dysonSphere) {
        this.dysonSphere = dysonSphere;
        controllers = new Controllers(modular);
        GeneratedMachineConfigs.load(this, reader, modular, dsp, thaumcraft);
        inheritDefaults(byOwner);
        essentiaDiscretizer = new EssentiaDiscretizer(thaumcraft);
    }

    void register(Class<?> owner, MachineDefaults machine) {
        if (byOwner.putIfAbsent(owner, machine) != null) {
            throw new IllegalStateException("Duplicate configuration owner " + owner.getName());
        }
        if (bySettings.putIfAbsent(machine.getClass(), machine) != null) {
            throw new IllegalStateException(
                "Duplicate machine settings " + machine.getClass()
                    .getName());
        }
    }

    private static void inheritDefaults(Map<Class<?>, MachineDefaults> owners) {
        Set<Class<?>> resolved = new HashSet<>();
        for (Class<?> owner : owners.keySet()) resolve(owner, owners, resolved);
    }

    private static void resolve(Class<?> owner, Map<Class<?>, MachineDefaults> owners, Set<Class<?>> resolved) {
        if (!resolved.add(owner)) return;
        Class<?> base = findBase(owner, owners);
        if (base == null) return;
        resolve(base, owners, resolved);
        owners.get(owner)
            .inherit(owners.get(base));
    }

    // A concrete controller's settings belong to that identity, even if another controller subclasses it.
    private static Class<?> findBase(Class<?> owner, Map<Class<?>, MachineDefaults> owners) {
        for (Class<?> type = owner.getSuperclass(); type != null; type = type.getSuperclass()) {
            MachineDefaults settings = owners.get(type);
            if (settings != null && !(settings instanceof MachineSettings)) return type;
        }
        return null;
    }

    /** Only gates crafting the controller and its dedicated hatches. */
    public boolean isCraftingEnabled(Class<?> controller) {
        if (!(byOwner.get(controller) instanceof MachineSettings machine)) {
            throw new IllegalArgumentException("Unregistered controller " + controller.getName());
        }
        return machine.isCraftingEnabled(this);
    }

    public MachineDefaults.Processing processing(Class<?> controller) {
        MachineDefaults machine = byOwner.get(controller);
        if (machine == null) {
            Class<?> base = findBase(controller, byOwner);
            if (base != null) machine = byOwner.get(base);
        }
        return machine == null ? MachineDefaults.Processing.INHERITED : machine.processing;
    }

    public <T extends MachineDefaults> T get(Class<T> type) {
        MachineDefaults machine = bySettings.get(type);
        if (machine == null) throw new IllegalArgumentException("Unregistered machine settings " + type.getName());
        return type.cast(machine);
    }

    public static final class Controllers extends ConfigSection {

        private Controllers(ConfigReader reader) {
            super(reader, "ModularizedMachineStuffs", "Modular machines | 模块化机器");
        }

        public final boolean enabled = bool(
            "EnableModularizedMachineSystem",
            true,
            "Enable modular machine and module crafting | 启用模块化机器与模块合成");

        // All tiers remain registered for existing machines, even when crafting is disabled.
        private static final int TIERS = 8;

        {
            section("Controller tiers T1 to T8 | 控制器 T1 至 T8");
        }

        private final int[] parallel = intTable(
            "ParallelOfParallelController",
            new int[] { 8, 128, 2048, 32768, 524288, 8388608, 134217728, Integer.MAX_VALUE },
            TIERS,
            "Parallel limit per tier | 各级并行控制器的并行上限");
        private final int[] speed = intTable(
            "SpeedMultiplierOfSpeedController",
            new int[] { 2, 4, 8, 16, 32, 64, 128, 256 },
            TIERS,
            "Integer speed per tier (static value, dynamic limit) | 各级速度控制器的整数倍速（静态固定值，动态上限）");
        private final double[] power = doubleTable(
            "PowerConsumptionMultiplierOfPowerConsumptionController",
            new double[] { 0.95, 0.9, 0.85, 0.8, 0.75, 0.7, 0.5, 0.25 },
            TIERS,
            "Power multiplier per tier | 各级功耗控制器的功耗倍率");

        /** T1 is ZPM and T8 is MAX, regardless of the controller family. */
        public static int numberForTier(int tier) {
            int number = tier - VoltageIndex.ZPM + 1;
            if (number < 1 || number > TIERS) {
                throw new IllegalArgumentException("Unsupported modular controller tier " + tier);
            }
            return number;
        }

        public int parallelForTier(int tier) {
            return parallel[numberForTier(tier) - 1];
        }

        public int speedForTier(int tier) {
            return speed[numberForTier(tier) - 1];
        }

        public double powerForTier(int tier) {
            return power[numberForTier(tier) - 1];
        }
    }

    public static final class EssentiaDiscretizer extends ConfigSection {

        private EssentiaDiscretizer(ConfigReader reader) {
            super(reader, "EssentiaDiscretizer", "");
            title(MachineNames.name("tile.tst.essentia_discretizer.name"));
        }

        public final boolean enabled = bool("enabled", true, "Enable research and recipe | 启用研究与配方");
    }

    /** Config loads before controllers are registered, including on a dedicated server. */
    static final class MachineNames {

        private static final Map<String, String> EN = read("en_US");
        private static final Map<String, String> ZH = read("zh_CN");

        static String name(String key) {
            String english = EN.get(key);
            String chinese = ZH.get(key);
            if (english == null) return chinese == null ? key : chinese;
            return chinese == null || english.equals(chinese) ? english : english + " | " + chinese;
        }

        private static Map<String, String> read(String locale) {
            Map<String, String> names = new HashMap<>();
            String path = "/assets/" + TwistSpaceTechnology.RESOURCE_ROOT_ID + "/lang/" + locale + ".lang";
            try (InputStream stream = MachineNames.class.getResourceAsStream(path)) {
                if (stream == null) return names;
                BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
                String line;
                while ((line = reader.readLine()) != null) {
                    int split = line.indexOf('=');
                    if (split > 0 && (line.startsWith("tst.machine.") || line.startsWith("tile.tst."))
                        && line.substring(0, split)
                            .endsWith(".name")) {
                        names.put(
                            line.substring(0, split),
                            line.substring(split + 1)
                                .replaceAll("§.", ""));
                    }
                }
            } catch (IOException ignored) {
                // Missing labels must not prevent loading player settings.
            }
            return names;
        }
    }
}
