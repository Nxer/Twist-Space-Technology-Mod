package com.Nxer.TwistSpaceTechnology.config.machine;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;
import com.Nxer.TwistSpaceTechnology.config.ConfigText;

public final class MachineConfig {

    public final General general;
    public final Controllers controllers;
    public final MagneticDrivePressureFormer pressureFormer;
    public final SpaceApiary spaceApiary;
    public final SwelegfyrBlastFurnace swelegfyr;

    public MachineConfig(ConfigReader reader) {
        general = new General(reader);
        controllers = new Controllers(reader);
        pressureFormer = new MagneticDrivePressureFormer(reader);
        spaceApiary = new SpaceApiary(reader);
        swelegfyr = new SwelegfyrBlastFurnace(reader);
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
            "Enable modular machines | 启用模块化机器系统");

        // MachineLoader indexes all eight tiers when the system is enabled.
        private final int required = enabled ? 8 : 0;

        {
            section("Controller tiers T1 to T8 | 控制器 T1 至 T8");
        }

        private final int[] parallel = intTable(
            "ParallelOfParallelController",
            new int[] { 8, 128, 2048, 32768, 524288, 8388608, 134217728, Integer.MAX_VALUE },
            required,
            "Parallel limit per tier | 各级并行控制器的并行上限");
        private final int[] speed = intTable(
            "SpeedMultiplierOfSpeedController",
            new int[] { 2, 4, 8, 16, 32, 64, 128, 256 },
            required,
            "Integer speed per tier (static value, dynamic limit) | 各级速度控制器的整数倍速（静态固定值，动态上限）");
        private final double[] power = doubleTable(
            "PowerConsumptionMultiplierOfPowerConsumptionController",
            new double[] { 0.95, 0.9, 0.85, 0.8, 0.75, 0.7, 0.5, 0.25 },
            required,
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

    private abstract static class Machine extends ConfigSection {

        private Machine(ConfigReader reader, String id) {
            super(reader, id, "");
        }

        protected final boolean enable(boolean fallback) {
            return bool("enabled", fallback, ConfigText.ENABLE.text);
        }

        protected final int parallel(String key, int fallback, int max) {
            return integer(key, fallback, 1, max, ConfigText.MAX_PARALLEL.text);
        }

        protected final float power(float fallback) {
            return floating("euMultiplier", fallback, ConfigText.POWER.text);
        }

        protected final Mode mode(ConfigText label, int maxParallel, float speedMultiplier) {
            String prefix = label.name()
                .toLowerCase(Locale.ROOT);
            section(label.text);
            return new Mode(
                parallel(prefix + "Parallel", maxParallel, Integer.MAX_VALUE),
                positiveMultiplier(prefix + "SpeedMultiplier", speedMultiplier, ConfigText.SPEED.text));
        }
    }

    public static final class Mode {

        public final int parallel;
        public final float speedMultiplier;

        private Mode(int parallel, float speedMultiplier) {
            this.parallel = parallel;
            this.speedMultiplier = speedMultiplier;
        }
    }

    abstract static class NamedMachine extends Machine {

        public final String nameKey;

        NamedMachine(ConfigReader reader, String id) {
            super(reader, id);
            nameKey = "tst.machine." + id + ".name";
            title(MachineNames.name(nameKey));
        }
    }

    public static final class MagneticDrivePressureFormer extends NamedMachine {

        private MagneticDrivePressureFormer(ConfigReader reader) {
            super(reader, "MagneticDrivePressureFormer");
        }

        {
            section(ConfigText.GENERAL.text);
        }

        public final int parallel = parallel("parallel", 1024, 65536);
        public final float euMultiplier = power(0.75f);
        public final int coilSpeedFactor = integer(
            "coilSpeedFactor",
            1,
            1,
            256,
            "Mode speed × (1 + coil tier × this value) | 实际速度倍率 = 模式速度倍率 × (1 + 线圈等级 × 此值)");
        public final int laserGlassTier = integer(
            "laserGlassTier",
            10,
            1,
            12,
            "Minimum glass tier for laser hatches | 激光仓最低玻璃等级");

        {
            section("Extruder | 压模模式");
        }

        public final double extruderSpeedMultiplier = baseSpeed("extruderSpeedMultiplier", 8.0);
        public final int extruderPerfectOcCoilTier = integer(
            "extruderPerfectOcCoilTier",
            11,
            0,
            13,
            "Minimum coil tier for perfect overclocking | 无损超频最低线圈等级");

        {
            section("Other modes | 其他模式");
        }

        public final double otherSpeedMultiplier = baseSpeed("otherSpeedMultiplier", 16.0);

        private double baseSpeed(String key, double fallback) {
            return decimal(key, fallback, 1.0, 256.0, ConfigText.SPEED.text);
        }

        public double speedMultiplier(boolean extruder, int coilTier) {
            double base = extruder ? extruderSpeedMultiplier : otherSpeedMultiplier;
            return base * (1 + coilTier * coilSpeedFactor);
        }

        public double durationMultiplier(boolean extruder, int coilTier) {
            return 1d / speedMultiplier(extruder, coilTier);
        }
    }

    public static final class SpaceApiary extends Machine {

        private static final int LIMIT = Integer.MAX_VALUE - 1;
        private static final String DNA_COST = "Liquid DNA per parallel per cycle (L) | 每轮每并行液态 DNA 用量（L）";

        private SpaceApiary(ConfigReader reader) {
            super(reader, "SpaceApiary");
        }

        {
            title("Space Apiary | 太空蜂箱");
        }

        public final boolean enabled = enable(true);
        public final int cycleTicks = ticks("cycleTicks", 100, 1, LIMIT, "Processing time per cycle | 每轮处理时间");
        public final boolean consumeDna = bool("consumeDna", true, "Consume liquid DNA | 消耗液态 DNA");
        public final boolean showOutput = bool("showOutput", true, "Show output in the controller | 在控制器中显示产出");

        public final Tier mk1 = tier(Variant.MK_I, 256, 100);
        public final Tier mk2 = tier(Variant.MK_II, 4096, 25);
        public final Tier mk3 = tier(Variant.MK_III, 32768, 5);
        public final Tier mk4 = tier(Variant.MK_IV, LIMIT, 1);

        private enum Variant {

            MK_I(1, "tst.machine.SpaceApiary.tier.1.name"),
            MK_II(2, "tst.machine.SpaceApiary.tier.2.name"),
            MK_III(3, "tst.machine.SpaceApiary.tier.3.name"),
            MK_IV(4, "tst.machine.SpaceApiary.tier.4.name");

            final int number;
            final String nameKey;

            Variant(int number, String nameKey) {
                this.number = number;
                this.nameKey = nameKey;
            }
        }

        private Tier tier(Variant variant, int parallel, int dna) {
            String prefix = "tier" + variant.number;
            section(MachineNames.name(variant.nameKey));
            int max = parallel(prefix + "Parallel", parallel, LIMIT);
            int cost = integer(prefix + "Dna", dna, 1, LIMIT, DNA_COST);
            return new Tier(variant.nameKey, max, cost);
        }

        public static final class Tier {

            public final String nameKey;
            public final int parallel;
            public final int dna;

            private Tier(String nameKey, int parallel, int dna) {
                this.nameKey = nameKey;
                this.parallel = parallel;
                this.dna = dna;
            }
        }
    }

    public static final class SwelegfyrBlastFurnace extends NamedMachine {

        private SwelegfyrBlastFurnace(ConfigReader reader) {
            super(reader, "SwelegfyrBlastFurnace");
        }

        public final boolean enabled = enable(true);
        public final Mode normal = mode(ConfigText.NORMAL, 4096, 3.9f);
        public final Mode passive = mode(ConfigText.PASSIVE, 256, 3.9f);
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
