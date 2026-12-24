package com.Nxer.TwistSpaceTechnology.config;

import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_MAX;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UHV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UMV;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;

import com.Nxer.TwistSpaceTechnology.config.ConfigFiles.Part;

// spotless:off
/** Settings still read directly through Forge. Declare new options in the sections owned by TstConfig. */
public class Config {

    // region Regions enum
    public static final String DSP = "DSP";
    public static final String spaceStation="spaceStation";
    public static final String BottledChaos = "BottledChaos";
    // endregion

    // region Network
    public static byte IDServerJoinedPacket = 99;
    // endregion

    // region Dyson Sphere Program
    public static long EUPerCriticalPhoton = Integer.MAX_VALUE;
    public static long solarSailPowerPoint = 524288;
    public static BigInteger solarSailPowerPoint_BigInteger = BigInteger.valueOf(524288);
    public static long solarSailCanHoldPerNode = 256;
    public static long solarSailCanHoldDefault = 2048;
    public static long maxPowerPointPerReceiver = 1024L * Integer.MAX_VALUE;
    public static long EUEveryAntimatterFuelRod = 1024L * Integer.MAX_VALUE;// default 1024L * Integer.MAX_VALUE;
    public static long EUEveryAntimatter = 3L * Integer.MAX_VALUE;// default 4L * Integer.MAX_VALUE;
    public static double secondsOfArtificialStarProgressCycleTime = 6.4;
    public static int secondsOfEverySpaceWarperProvideToOverloadTime = 60 * 15;
    public static int overloadSpeedUpMultiplier = 30;
    public static int overloadSpecialCalculationParameter = 1000;
    public static double gravitationalLensSpeedMultiplier = 4;
    public static int secondsOfEveryGravitationalLensProvideToIntensifyTime = 60 * 10;
    public static double secondsOfLaunchingSolarSail = 120;
    public static double secondsOfLaunchingNode = 900;
    public static int EUTOfLaunchingSolarSail = (int) RECIPE_UHV;
    public static int EUTOfLaunchingNode = (int) RECIPE_UMV;
    public static boolean EnableRenderDefaultArtificialStar = true;
    public static long EUEveryStrangeAnnihilationFuelRod = 32768L * Integer.MAX_VALUE;

    // TODO cfg of StrangeMatterAggregator
    // region StrangeMatterAggregator
    public static long PowerConsume_StrangeMatterAggregator = RECIPE_MAX * 256L;
    public static int RecipeTime_T1SpaceTimeOscillator_StrangeMatterAggregator = 120 * 20;
    public static int RecipeTime_T2SpaceTimeOscillator_StrangeMatterAggregator = 40 * 20;
    public static int RecipeTime_T3SpaceTimeOscillator_StrangeMatterAggregator = 10 * 20;
    public static int MaxConsecutivePoint_T1SpaceTimeMerger_StrangeMatterAggregator = 24;
    public static int MaxConsecutivePoint_T2SpaceTimeMerger_StrangeMatterAggregator = 144;
    public static int MaxConsecutivePoint_T3SpaceTimeMerger_StrangeMatterAggregator = 384;
    public static int BaseInputValue_StrangeMatterAggregator = 256;
    public static int BaseOutputValue_StrangeMatterAggregator = 1;
    public static int FluidInputMultiply_SpaceTimeMaintenance_StrangeMatterAggregator = 1000;
    public static int FluidInputMultiply_UniversiumMaintenance_StrangeMatterAggregator = 50;
    public static int FluidInputMultiply_MagnetoConstrainedStarMatterMaintenance_StrangeMatterAggregator = 1;
    public static int BasicRodAmountPerConstrainerProduce_SpaceTime_StrangeMatterAggregator = 256;
    public static int BasicRodAmountPerConstrainerProduce_Universium_StrangeMatterAggregator = 1024;
    public static int BasicRodAmountPerConstrainerProduce_MagnetoConstrainedStarMatter_StrangeMatterAggregator = 16384;
    public static double AuxiliaryMaterialConsumptionRate_T1SpaceTimeConstraintor_StrangeMatterAggregator = 1.0d;
    public static double AuxiliaryMaterialConsumptionRate_T2SpaceTimeConstraintor_StrangeMatterAggregator = 0.99d;
    public static double AuxiliaryMaterialConsumptionRate_T3SpaceTimeConstraintor_StrangeMatterAggregator = 0.90d;
    public static int ByproductBaseAmount_T1_StrangeMatterAggregator = 144;
    public static int ByproductBaseAmount_T2_StrangeMatterAggregator = 144;
    public static int ByproductBaseAmount_T3_StrangeMatterAggregator = 144;
    public static int MaintenanceFluidConsumption_T1SpaceTime_StrangeMatterAggregator = 576;
    public static int MaintenanceFluidConsumption_T2Universium_StrangeMatterAggregator = 96;
    public static int MaintenanceFluidConsumption_T3MagnetoConstrainedStarMatter_StrangeMatterAggregator = 16;

    // endregion

    // endregion

    public static boolean Enable_EcoSphereSimulator = true;

    // region Mega Space Station
    public static boolean activateMegaSpaceStation = false;

    // endregion

    public static boolean Enable_LargeCanner = true;

    // region Incompact Cyclotron
    public static boolean Enable_IncompactCyclotron =true;
    public static float EuModifier_IncompactCyclotron = 1.6F;
    public static boolean EnablePerfectOverclock_IncompactCyclotron =false;
    public static float SpeedBonus_IncompactCyclotron =0.5F;
    public static int MaxParallel_IncompactCyclotron =256;
    // endregion

    // region Mega Stone Breaker
    public static boolean Enable_MegaStoneBreaker=true;

    // endregion

    // region Modularized Machine Stuffs
    public static boolean BottledChaosEasySkip = false;
    public static boolean BottledChaosCycleRecipes = false;
    public static boolean BottledChaosOneStep = false;
    public static int BottledChaosChainedProcessingSeconds = 20;
    public static int BottledChaosMinimumOverclockSeconds = 5;
    // endregion

    // region GiantVacuumDryingFurnace
    public static boolean Enable_GiantVacuumDryingFurnace = true;
    public static float SpeedMultiplier_CoilTier_GiantVacuumDryingFurnace = 0.5F;
    public static float SpeedBonus_MultiplyPerVoltageTier_GiantVacuumDryingFurnace = 0.8F;
    public static int Parallel_PerPiece_GiantVacuumDryingFurnace = 32;
    // endregion

    // region Advanced Circuit Assembly Line
    public static boolean Enable_AdvCircuitAssemblyLine = true;
    // endregion

    public static boolean Enable_HyperThermalConvector = true;

    static void loadSystems(ConfigFiles files) {
        loadBottledChaos(files.get(Part.SYSTEMS));
        loadDysonSphere(files.get(Part.DSP));
        loadSpaceStation(files.get(Part.SYSTEMS));
    }

    private static void loadBottledChaos(Configuration configuration) {
        BottledChaosEasySkip = configuration.getBoolean("EasySkip", BottledChaos, BottledChaosEasySkip, "Enable the original single-marker credential injection recipes in addition to progression recipes.");
        BottledChaosCycleRecipes = configuration.getBoolean("CycleRecipes", BottledChaos, BottledChaosCycleRecipes, "Enable the main-page cycle-elimination recipes. Magmatter and quark-gluon plasma are always available.");
        BottledChaosOneStep = configuration.getBoolean("OneStep", BottledChaos, BottledChaosOneStep, "Fully expand the three tesseract recipes instead of only cancelling the transcendent-metal loop. Requires CycleRecipes.");
        BottledChaosChainedProcessingSeconds = configuration.getInt("BottledChaosChainedProcessingSeconds", BottledChaos, BottledChaosChainedProcessingSeconds, 10, 30, "Chained processing time budget in seconds for wired mode.");
        BottledChaosMinimumOverclockSeconds = configuration.getInt("BottledChaosMinimumOverclockSeconds", BottledChaos, BottledChaosMinimumOverclockSeconds, 2, 6, "Minimum overclock target in seconds; also the fixed wireless processing time.");

        ConfigCategory category = configuration.getCategory(BottledChaos.toLowerCase(Locale.ROOT));
        List<String> order = new ArrayList<>();
        group(category, order, "Recipe options",
            "EasySkip", "CycleRecipes", "OneStep");
        group(category, order, "Processing time",
            "BottledChaosChainedProcessingSeconds", "BottledChaosMinimumOverclockSeconds");
        category.setPropertyOrder(order);
    }

    private static void loadDysonSphere(Configuration configuration) {
        EUPerCriticalPhoton = Long.parseLong(configuration.getString("EUPerCriticalPhoton", DSP, String.valueOf(EUPerCriticalPhoton), "EU per Critical Photon Cost. Type: long"));
        solarSailPowerPoint = Long.parseLong(configuration.getString("solarSailPowerPoint", DSP, String.valueOf(solarSailPowerPoint), "DSP Power Point per Solar Sail can produce. Type: long"));
        solarSailPowerPoint_BigInteger = BigInteger.valueOf(solarSailPowerPoint);
        solarSailCanHoldPerNode = Long.parseLong(configuration.getString("solarSailCanHoldPerNode", DSP, String.valueOf(solarSailCanHoldPerNode), "Solar Sail amount per DSP Node can hold. Type: long"));
        solarSailCanHoldDefault = Long.parseLong(configuration.getString("solarSailCanHoldDefault", DSP, String.valueOf(solarSailCanHoldDefault), "Default Solar Sail amount can hold. Type: long"));
        maxPowerPointPerReceiver = Long.parseLong(configuration.getString("maxPowerPointPerReceiver", DSP, String.valueOf(maxPowerPointPerReceiver), "Max DSP Power Point per DSP Receiver can request. Type: long"));
        EUEveryAntimatterFuelRod = Long.parseLong(configuration.getString("EUEveryAntimatterFuelRod", DSP, String.valueOf(EUEveryAntimatterFuelRod), "EU of every Antimatter Fuel Rod can generate. Type: long"));
        EUEveryAntimatter = Long.parseLong(configuration.getString("EUEveryAntimatter", DSP, String.valueOf(EUEveryAntimatter), "EU of every Antimatter can generate. Type: long"));
        secondsOfArtificialStarProgressCycleTime = Double.parseDouble(configuration.getString("secondsOfArtificialStarProgressCycleTime", DSP, String.valueOf(secondsOfArtificialStarProgressCycleTime), "Seconds of Artificial Star one progress time. Type: double, turn to tick time."));
        secondsOfEverySpaceWarperProvideToOverloadTime = configuration.getInt("secondsOfEverySpaceWarperProvideToOverloadTime", DSP, secondsOfEverySpaceWarperProvideToOverloadTime, 1, Integer.MAX_VALUE, "Overload Time (second) of every Space Warper will provide. Type: int");
        overloadSpeedUpMultiplier = configuration.getInt("overloadSpeedUpMultiplier", DSP, overloadSpeedUpMultiplier, 1, 256, "How much speed up when overload mode. Type: int");
        overloadSpecialCalculationParameter = configuration.getInt("overloadSpecialCalculationParameter", DSP, overloadSpecialCalculationParameter, 1, 1_000_000_000, "Overload speed up multiplier Special Calculation Parameter. Extra speed = overload time ^ (1 / ((900 / overload time) * this + 5)) Type: int");
        gravitationalLensSpeedMultiplier = Double.parseDouble(configuration.getString("gravitationalLensSpeedMultiplier", DSP, String.valueOf(gravitationalLensSpeedMultiplier), "How much of Speed Multiplier when in Gravitational Lens intensify mode. Type: double"));
        secondsOfEveryGravitationalLensProvideToIntensifyTime = configuration.getInt("secondsOfEveryGravitationalLensProvideToIntensifyTime", DSP, secondsOfEveryGravitationalLensProvideToIntensifyTime, 0, Integer.MAX_VALUE, "Intensify Mode Time (second) of every Gravitational Lens will provide. Type: int");
        secondsOfLaunchingSolarSail = Double.parseDouble(configuration.getString("secondsOfLaunchingSolarSail", DSP, String.valueOf(secondsOfLaunchingSolarSail), "Seconds of launching a Solar Sail."));
        secondsOfLaunchingNode = Double.parseDouble(configuration.getString("secondsOfLaunchingNode", DSP, String.valueOf(secondsOfLaunchingNode), "Seconds of launching a Dyson Sphere Node."));
        EUTOfLaunchingSolarSail = configuration.getInt("EUTOfLaunchingSolarSail", DSP, EUTOfLaunchingSolarSail, 1, Integer.MAX_VALUE, "EUt of Launching Solar Sail.");
        EUTOfLaunchingNode = configuration.getInt("EUTOfLaunchingNode", DSP, EUTOfLaunchingNode, 1, Integer.MAX_VALUE, "EUt of Launching Node.");
        EnableRenderDefaultArtificialStar = configuration.getBoolean("EnableRenderDefaultArtificialStar", DSP, EnableRenderDefaultArtificialStar, "Enable Render of Artificial Star when placing a new one.");
        EUEveryStrangeAnnihilationFuelRod = Long.parseLong(configuration.getString("EUEveryStrangeAnnihilationFuelRod", DSP, String.valueOf(EUEveryStrangeAnnihilationFuelRod), "EU of every Strange Annihilation Fuel Rod can generate. Type: long"));

        ConfigCategory category = configuration.getCategory(DSP.toLowerCase(Locale.ROOT));
        List<String> order = new ArrayList<>();
        group(category, order, "Solar sails and nodes",
            "solarSailPowerPoint", "solarSailCanHoldDefault", "solarSailCanHoldPerNode");
        group(category, order, "Launch time and energy",
            "secondsOfLaunchingSolarSail", "EUTOfLaunchingSolarSail", "secondsOfLaunchingNode", "EUTOfLaunchingNode");
        group(category, order, "Receiver and photons",
            "maxPowerPointPerReceiver", "EUPerCriticalPhoton");
        group(category, order, "Overload",
            "secondsOfEverySpaceWarperProvideToOverloadTime", "overloadSpeedUpMultiplier", "overloadSpecialCalculationParameter");
        group(category, order, "Gravitational lens",
            "secondsOfEveryGravitationalLensProvideToIntensifyTime", "gravitationalLensSpeedMultiplier");
        group(category, order, "Artificial star",
            "EnableRenderDefaultArtificialStar", "secondsOfArtificialStarProgressCycleTime", "EUEveryAntimatter", "EUEveryAntimatterFuelRod", "EUEveryStrangeAnnihilationFuelRod");
        category.setPropertyOrder(order);
    }

    private static void loadSpaceStation(Configuration configuration) {
        activateMegaSpaceStation = configuration.getBoolean("activateMegaSpaceStation", spaceStation,
            activateMegaSpaceStation, "[Space station]\nEnable the mega space station.");
    }

    private static void group(ConfigCategory category, List<String> order, String title, String... keys) {
        category.get(keys[0]).comment = "[" + title + "]\n" + category.get(keys[0]).comment;
        Collections.addAll(order, keys);
    }
}
// spotless:on
