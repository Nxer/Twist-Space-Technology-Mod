package com.Nxer.TwistSpaceTechnology.config.machine;

import java.util.List;

import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_IndustrialMagicMatrix;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IndustrialAlchemyTower;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_InfusionMaterialDispenser;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_PrimordialDisjunctus;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SkypiercerTower;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineConfig.MachineNames;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineConfig.NamedMachine;

public final class ThaumcraftConfig {

    public final IndustrialMagicMatrix industrialMagicMatrix;
    public final IndustrialAlchemyTower industrialAlchemyTower;
    public final PrimordialDisjunctus primordialDisjunctus;
    public final SkypiercerTower skypiercerTower;
    public final InfusionMaterialDispenser infusionMaterialDispenser;
    public final EssentiaDiscretizer essentiaDiscretizer;

    public ThaumcraftConfig(ConfigReader reader, MachineConfig machines) {
        industrialMagicMatrix = machines
            .register(GT_TileEntity_IndustrialMagicMatrix.class, new IndustrialMagicMatrix(reader));
        industrialAlchemyTower = machines
            .register(TST_IndustrialAlchemyTower.class, new IndustrialAlchemyTower(reader));
        primordialDisjunctus = machines.register(TST_PrimordialDisjunctus.class, new PrimordialDisjunctus(reader));
        skypiercerTower = machines.register(TST_SkypiercerTower.class, new SkypiercerTower(reader));
        infusionMaterialDispenser = machines
            .register(TST_InfusionMaterialDispenser.class, new InfusionMaterialDispenser(reader));
        essentiaDiscretizer = new EssentiaDiscretizer(reader);
    }

    public static final class IndustrialMagicMatrix extends NodeMachine {

        private IndustrialMagicMatrix(ConfigReader reader) {
            super(reader, GT_TileEntity_IndustrialMagicMatrix.MACHINE_ID, new int[] { 32, 64, 128, 256 });
        }
    }

    public static final class IndustrialAlchemyTower extends NodeMachine {

        private IndustrialAlchemyTower(ConfigReader reader) {
            super(reader, TST_IndustrialAlchemyTower.MACHINE_ID, new int[] { 1, 32, 243, 1024 });
        }
    }

    private abstract static class NodeMachine extends NamedMachine {

        public final List<Integer> parallelByTier;
        public final double maxNodeSpeedMultiplier;

        private NodeMachine(ConfigReader reader, String id, int[] limits) {
            super(reader, id);
            parallelByTier = intArray(
                "parallelByTier",
                limits,
                1,
                Integer.MAX_VALUE,
                "Parallel limit by tier (T1-T4) | 各级并行上限（T1 至 T4）");
            maxNodeSpeedMultiplier = speedLimit(
                "maxNodeSpeedMultiplier",
                11.4514,
                "Maximum node speed multiplier | 节点最高速度倍率");
        }
    }

    public static final class PrimordialDisjunctus extends NamedMachine {

        private PrimordialDisjunctus(ConfigReader reader) {
            super(reader, TST_PrimordialDisjunctus.MACHINE_ID);
        }

        public final int baseRecipeSeconds = seconds(
            "baseRecipeSeconds",
            20,
            1,
            Integer.MAX_VALUE / 20,
            "Base processing time | 基础耗时");
        public final int diffusionCellParallel = integer(
            "diffusionCellParallel",
            1,
            1,
            512,
            "Base parallel per diffusion cell, doubles per tier | 每个扩散单元的基础并行，每级翻倍");
        public final int primalAspectsPerParallel = integer(
            "primalAspectsPerParallel",
            16,
            1,
            16384,
            "Each primal aspect per parallel | 每并行各原始要素产量");

        {
            section("Purification | 净化");
        }

        public final int purificationDrainLimitCV = integer(
            "purificationDrainLimitCV",
            200,
            0,
            Integer.MAX_VALUE,
            "Maximum Ordo draw per 5 ticks (CV) | 每 5 tick 秩序魔力抽取上限（CV）");
        public final int purificationStepCostCV = integer(
            "purificationStepCostCV",
            50,
            1,
            Integer.MAX_VALUE,
            "Ordo per purification step (CV) | 每档净化所需秩序魔力（CV）");
        public final int purificationGainMultiplier = integer(
            "purificationGainMultiplier",
            1,
            0,
            100,
            "Purification gain multiplier | 净化效率增益倍率");
        public final int purificationReduction = integer(
            "purificationReduction",
            1,
            0,
            100,
            "Purification loss per 5 ticks | 每 5 tick 净化效率衰减量");

        {
            section("Boost | 增幅");
        }

        public final int boostDrainLimitCV = integer(
            "boostDrainLimitCV",
            640,
            0,
            Integer.MAX_VALUE,
            "Maximum Perditio draw per 5 ticks (CV) | 每 5 tick 混沌魔力抽取上限（CV）");
        public final int boostStepCostCV = integer(
            "boostStepCostCV",
            40,
            1,
            Integer.MAX_VALUE,
            "Perditio per boost step (CV) | 每档增幅所需混沌魔力（CV）");
        public final int boostGainMultiplier = integer(
            "boostGainMultiplier",
            1,
            0,
            100,
            "Boost gain multiplier | 增幅增益倍率");
        public final int boostMultiplier = integer("boostMultiplier", 1, 0, 16, "Output boost multiplier | 产出增幅倍率");

        private static long visSteps(int drainedCV, int limitCV, int gainMultiplier, int stepCostCV) {
            long amount = Math.max(0, Math.min(drainedCV, limitCV));
            return amount * gainMultiplier / stepCostCV;
        }

        public int applyPurificationGain(int efficiency, int drainedCV) {
            long gain = visSteps(
                drainedCV,
                purificationDrainLimitCV,
                purificationGainMultiplier,
                purificationStepCostCV);
            return (int) Math.min(100, efficiency + gain);
        }

        public long boostSteps(int drainedCV) {
            return visSteps(drainedCV, boostDrainLimitCV, boostGainMultiplier, boostStepCostCV);
        }

        public long outputBoost(long steps) {
            return steps * boostMultiplier;
        }

        public long boostPercent(long steps) {
            return outputBoost(steps) * 100L;
        }
    }

    public static final class SkypiercerTower extends NamedMachine {

        private SkypiercerTower(ConfigReader reader) {
            super(reader, TST_SkypiercerTower.MACHINE_ID);
        }

        {
            section("Parallel per ring | 每环并行数");
        }

        public final int passiveParallelPerRing = integer(
            "passiveParallelPerRing",
            6,
            1,
            Integer.MAX_VALUE,
            "Passive mode | 被动模式");
        public final int crystalParallelPerRing = integer(
            "crystalParallelPerRing",
            6,
            1,
            Integer.MAX_VALUE,
            "Crystal essence mode | 晶化源质模式");
        public final int essentiaParallelPerRing = integer(
            "essentiaParallelPerRing",
            16,
            1,
            Integer.MAX_VALUE,
            "Essentia mode | 源质模式");

        public int passiveParallel(int rings) {
            return parallelForRings(rings, passiveParallelPerRing);
        }

        public int crystalParallel(int rings) {
            return parallelForRings(rings, crystalParallelPerRing);
        }

        public int essentiaParallel(int rings) {
            return parallelForRings(rings, essentiaParallelPerRing);
        }

        private static int parallelForRings(int rings, int perRing) {
            return (int) Math.max(1, Math.min((long) rings * perRing, Integer.MAX_VALUE));
        }
    }

    public static final class InfusionMaterialDispenser extends NamedMachine {

        private InfusionMaterialDispenser(ConfigReader reader) {
            super(reader, TST_InfusionMaterialDispenser.MACHINE_ID);
        }
    }

    public static final class EssentiaDiscretizer extends ConfigSection {

        private EssentiaDiscretizer(ConfigReader reader) {
            super(reader, "EssentiaDiscretizer", "");
            title(MachineNames.name("tile.tst.essentia_discretizer.name"));
        }

        public final boolean enabled = bool("enabled", true, "Enable research and recipe | 启用研究与配方");
    }
}
