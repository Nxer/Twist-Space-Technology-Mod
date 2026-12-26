package com.Nxer.TwistSpaceTechnology.config.machine;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;
import com.Nxer.TwistSpaceTechnology.config.ConfigText;
import com.Nxer.TwistSpaceTechnology.config.system.SystemConfig;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;

public final class MachineConfig {

    public final General general;
    public final Controllers controllers;
    public final SystemConfig.DysonSphere dysonSphere;
    private final Map<Class<?>, NamedMachine> byController = new HashMap<>();
    private final Map<Class<?>, NamedMachine> bySettings = new HashMap<>();

    public MachineConfig(ConfigReader reader, ConfigReader modular, ConfigReader dsp,
        SystemConfig.DysonSphere dysonSphere) {
        this.dysonSphere = dysonSphere;
        general = new General(reader);
        controllers = new Controllers(modular);
        GeneratedMachineConfigs.load(this, reader, modular, dsp);
    }

    <T extends NamedMachine> T register(Class<?> controller, T machine) {
        if (byController.putIfAbsent(controller, machine) != null) {
            throw new IllegalStateException("Duplicate controller " + controller.getName());
        }
        if (bySettings.putIfAbsent(machine.getClass(), machine) != null) {
            throw new IllegalStateException(
                "Duplicate machine settings " + machine.getClass()
                    .getName());
        }
        return machine;
    }

    /** Only gates crafting the controller and its dedicated hatches. */
    public boolean isCraftingEnabled(Class<?> controller) {
        NamedMachine machine = byController.get(controller);
        if (machine == null) throw new IllegalArgumentException("Unregistered controller " + controller.getName());
        return machine.isCraftingEnabled(this);
    }

    public <T extends MachineSettings> T get(Class<T> type) {
        NamedMachine machine = bySettings.get(type);
        if (machine == null) throw new IllegalArgumentException("Unregistered machine settings " + type.getName());
        return type.cast(machine);
    }

    public static final class General extends ConfigSection {

        public final boolean defaultBatchMode = bool(
            "DEFAULT_BATCH_MODE",
            false,
            "Enable batch mode on new machines | 新放置的机器默认开启批处理");

        public final int wirelessCycleLimit = integer(
            "DefaultCycleNum_WirelessEnergyMultiMachineBase",
            100,
            1,
            Integer.MAX_VALUE,
            "Maximum cycles per wireless run | 每轮无线处理的最大循环数");

        private General(ConfigReader reader) {
            super(reader, "general", "Machine defaults | 机器默认设置");
        }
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

        public int parallel(int index) {
            return parallel[index];
        }

        public int speed(int index) {
            return speed[index];
        }

        public double power(int index) {
            return power[index];
        }
    }

    abstract static class NamedMachine extends ConfigSection {

        protected enum Crafting {
            ENABLED,
            DISABLED,
            ALWAYS
        }

        public final String nameKey;
        public final boolean enabled;

        NamedMachine(ConfigReader reader, String id) {
            this(reader, id, Crafting.ENABLED);
        }

        NamedMachine(ConfigReader reader, String id, Crafting crafting) {
            super(reader, id, "");
            nameKey = MachineText.key(id, "name");
            title(MachineNames.name(nameKey));
            enabled = crafting == Crafting.ALWAYS
                || bool("enabled", crafting == Crafting.ENABLED, ConfigText.ENABLE.text);
        }

        /** Apply dependencies without overwriting the player's own switch. */
        protected boolean isCraftingEnabled(MachineConfig machines) {
            return enabled;
        }

        protected final int parallel(String key, int fallback, int max) {
            return integer(key, fallback, 1, max, ConfigText.MAX_PARALLEL.text);
        }

        protected final float power(float fallback) {
            return positiveMultiplier("euMultiplier", fallback, ConfigText.POWER.text);
        }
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
