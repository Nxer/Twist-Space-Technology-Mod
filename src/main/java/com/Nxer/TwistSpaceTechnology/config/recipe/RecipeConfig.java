package com.Nxer.TwistSpaceTechnology.config.recipe;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;

public final class RecipeConfig {

    public final DragonBlood dragonBlood;
    public final PlasmaForge plasmaForge;
    public final CrystallineInfinitier crystallineInfinitier;
    public final BottledChaos bottledChaos;

    public RecipeConfig(ConfigReader reader) {
        dragonBlood = new DragonBlood(reader);
        plasmaForge = new PlasmaForge(reader);
        crystallineInfinitier = new CrystallineInfinitier(reader);
        bottledChaos = new BottledChaos(reader);
    }

    public static final class DragonBlood extends ConfigSection {

        public final boolean extraRecipes = bool("extraRecipes", true, "Extra dragon blood recipes | 龙血额外配方");

        private DragonBlood(ConfigReader reader) {
            super(reader, "dragonblood", "");
            title("Dragon blood processing | 龙血产线");
        }
    }

    public static final class PlasmaForge extends ConfigSection {

        public final boolean extraRecipes = bool(
            "extraRecipes",
            false,
            "Extra Infinity, Hypogen and SpaceTime recipes | 无尽、海珀珍和时空的额外配方");

        private PlasmaForge(ConfigReader reader) {
            super(reader, "plasmaforge", "");
            title("Dimensional Transcendent Plasma Forge | 超维度等离子锻炉");
        }
    }

    public static final class CrystallineInfinitier extends ConfigSection {

        public final boolean singleStepCrystals = bool(
            "singleStepCrystals",
            false,
            "Single-step perfect crystal recipes | 单步完美晶体配方");

        private CrystallineInfinitier(ConfigReader reader) {
            super(reader, "crystallineinfinitier", "");
            title("Crystalline Infinitier | 无限晶胞");
        }
    }

    public static final class BottledChaos extends ConfigSection {

        public final boolean markerInjection = bool(
            "markerInjection",
            false,
            "Allow credential injection with route markers | 允许用路线标记注入凭证");
        public final boolean cycleRecipes = bool("cycleRecipes", false, "Cycle elimination recipes | 消环配方");
        public final boolean oneStepTesseracts = bool(
            "oneStepTesseracts",
            false,
            "Expand all three tesseract recipes in one step (requires cycleRecipes) | 单步展开三种超立方体配方（需开启 cycleRecipes）");

        private BottledChaos(ConfigReader reader) {
            super(reader, "bottledchaos", "");
            title("Bottled Chaos | 瓶中混沌");
        }
    }
}
