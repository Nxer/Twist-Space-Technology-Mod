package com.Nxer.TwistSpaceTechnology.config;

import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_MAX;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UHV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UMV;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;

import com.Nxer.TwistSpaceTechnology.common.machine.TST_CleanRoom;
import com.Nxer.TwistSpaceTechnology.config.ConfigFiles.Part;

// spotless:off
/** Settings still read directly through Forge. Declare new options in the sections owned by TstConfig. */
public class Config {

    // region Regions enum
    public static final String DSP = "DSP";
    public static final String MEG = "TowerOFAbstraction";
    public static final String BeeEngineer = "BeeEngineer";
    public static final String MegaNqReactor = "MegaNqReactor";
    public static final String StarcoreMiner = "StarcoreMiner";
    public static final String EOW = "Eye of Wood";
    public static final String SingleBlocks = "SingleBlocks";
    public static final String spaceStation="spaceStation";
    public static final String BottledChaos = "BottledChaos";
    public static final String StrangeMatterAggregator = "Strange Matter Aggregator";
    public static final String BloodHell = "BloodHell";
    public static final String LaserMeteorMiner = "LaserMeteorMiner";
    public static final String NetherInterface = "NetherInterface";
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
    public static int StructureLoopBuildingLimit_StrangeMatterAggregator = 1;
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

    // region Mega Egg Generator
    public static int MEG_Laser_Pieces = 16;
    public static int MEG_Dynamo_Limit = 1;
    public static long MEG_CrepperEgg_Gen = 512L;
    public static long MEG_DragonEgg_Gen = 2048L;
    public static long MEG_InfinityEgg_Gen = 16384L;
    public static int MEG_Efficiency_PiecesBuff = 200;
    public static int MEG_Efficiency_InfinityEggBuff = 100;
    public static int MEG_Efficiency_Lost = 500;
    public static double MEG_Overall_Multiply = 1.0D;
    public static boolean MEG_Rotation = false;
    // endregion

    // region MegaNqReactor
    public static int Parallel_MegaNqReactor = 1000;
    // endregion

    // region BeeEngineer
    public static double BE_pChance = 0.4;
    public static double BE_pChanceEnhanced = 0.8;
    public static int BE_pHoneyCost = 128000;
    public static int BE_pUUMCost = 32000;
    public static int BE_pEachProcessTime = 20 * 10;
    // endregion

    // region StarcoreMiner
    public static boolean Enable_StarcoreMiner = true;
    public static byte HeightValueLimit_StarcoreMiner = 24;
    public static int StackSizeOfEveryOreItemStackWhenMining_StarcoreMiner = 131072;
    public static int AmountOfOreStackPerMining_StarcoreMiner = 24;
    public static int Eut_StarcoreMiner = (int) RECIPE_MAX;
    public static int DurationPerMining_StarcoreMiner = 128;
    public static boolean DebugMode_StarcoreMiner = false;
    public static boolean CheckMiningPipeStructure_StarcoreMiner = true;
    // endregion

    // region Eye of Wood
    public static int StandardWaterNeed_EyeOfWood = 256;
    public static int StandardLavaNeed_EyeOfWood = 256;
    public static int SecondsPerProcessing_EyeOfWood = 60;
    public static int StandardDimensionID_EyeOfWood = 0;
    public static byte RenderModelDefault_EyeOfWood = 1;
    public static boolean EnableRenderDefault_EyeOfWood = true;
    public static boolean AllowPersonalSpace_EyeOfWood = false;

    // endregion

    public static boolean Enable_EcoSphereSimulator = true;

    // region Infinite Air Hatch

    public static double secondsOfInfiniteAirHatchFillFull = 1;
    // endregion

    // region ME Storage Cell Inputs
    public static int MaxTotalIntSegments_AEStorageCellInput = 128;
    // endregion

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

    // region Blood Hell
    public static boolean Enable_BloodHell = true;
    public static boolean Enable_BloodHatch = true; // depends on Blood Hell
    /** @see com.Nxer.TwistSpaceTechnology.util.BloodMagicHelper#isCreativeOrb(ItemStack) */
    public static boolean Enable_BloodHatch_Armok_InfiniteDrain = true;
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

    // region Laser Meteor Miner
    public static boolean Enable_LaserMeteorMiner = true;
    public static int StandardRecipeDuration_Tick_LaserMeteorMiner = 40;
    //endregion

    // region Nether Interface
    public static int CycleTime_NetherInterface = 20 * 60;
    public static int MaxParallel_NetherInterface = 64;
    public static int BasicEnergyCost_NetherInterface = 7680;
    public static int BasicDistilledWaterCost_NetherInterface = 16000;
    public static int GenerateStackEveryProcessing_NetherInterface = 3;
    public static int OutputHellishMetalPercent_NetherInterface = 30;

    // endregion

    static void loadRemaining(ConfigFiles files) {
        loadRemainingFields(files);
        TST_CleanRoom.loadConfig(files.get(Part.LEGACY));
    }

    static void loadRemainingFields(ConfigFiles files) {
        Configuration configuration = files.get(Part.LEGACY);

        // region NetherInterface
        CycleTime_NetherInterface = configuration.getInt("CycleTime_NetherInterface", NetherInterface, CycleTime_NetherInterface, 1, Integer.MAX_VALUE, "The fixed time (tick number) of Nether Interface every processing. Type: int");
        MaxParallel_NetherInterface = configuration.getInt("MaxParallel_NetherInterface", NetherInterface, MaxParallel_NetherInterface, 1, Integer.MAX_VALUE / 64, "Max parallel recipe amount one Nether Interface can handle. Type: int");
        BasicEnergyCost_NetherInterface = configuration.getInt("BasicEnergyCost_NetherInterface", NetherInterface, BasicEnergyCost_NetherInterface, 1, Integer.MAX_VALUE, "Eu consumption of one parallel in Nether Interface. And machine cost 2x this number for base energy cost. Type: int");
        BasicDistilledWaterCost_NetherInterface = configuration.getInt("BasicDistilledWaterCost_NetherInterface", NetherInterface, BasicDistilledWaterCost_NetherInterface, 1, Integer.MAX_VALUE, "Distilled water cost of every Nether Interface parallel, and the output amount of nether waste fluid is same as this. Type: int");
        GenerateStackEveryProcessing_NetherInterface = configuration.getInt("GenerateStackEveryProcessing_NetherInterface", NetherInterface, GenerateStackEveryProcessing_NetherInterface, 1, 32768, "Every processing machine will output multi type of recipe output items, set by this parameter. Type: int");
        OutputHellishMetalPercent_NetherInterface = configuration.getInt("OutputHellishMetalPercent_NetherInterface", NetherInterface, OutputHellishMetalPercent_NetherInterface, 1, 100, "Output Hellish Metal has a output chance same as this percent number. Type: int");
        // endregion

        // region LaserMeteorMiner
        configuration.setCategoryComment(LaserMeteorMiner,
            "T1  EU/t x4, duration /4\n"
                + "T2  EU/t x4, duration /2\n"
                + "T3  EU/t x4, duration /sqrt(2)");
        Enable_LaserMeteorMiner = configuration.getBoolean("Enable_LaserMeteorMiner", LaserMeteorMiner, Enable_LaserMeteorMiner, "Enable Laser Meteor Miner.");
        StandardRecipeDuration_Tick_LaserMeteorMiner = configuration.getInt("StandardRecipeDuration_Tick_LaserMeteorMiner", LaserMeteorMiner, StandardRecipeDuration_Tick_LaserMeteorMiner, 1, 1280, "Base mining cycle duration in ticks.");
        // endregion

        loadBottledChaos(files.get(Part.SYSTEMS));

        // region Eye of Wood
        StandardWaterNeed_EyeOfWood = configuration.getInt("StandardWaterNeed_EyeOfWood", EOW, StandardWaterNeed_EyeOfWood, 1, 1024, "Standard amount (in L) of Water per processing need of Eye of Wood. Type: int");
        StandardLavaNeed_EyeOfWood = configuration.getInt("StandardLavaNeed_EyeOfWood", EOW, StandardLavaNeed_EyeOfWood, 1, 1024, "Standard amount (in L) of Lava per processing need of Eye of Wood. Type: int");
        SecondsPerProcessing_EyeOfWood = configuration.getInt("SecondsPerProcessing_EyeOfWood", EOW, SecondsPerProcessing_EyeOfWood, 1, 3600, "How many seconds per processing cost of Eye of Wood. Type: int");
        StandardDimensionID_EyeOfWood = configuration.getInt("StandardDimensionID_EyeOfWood", EOW, StandardDimensionID_EyeOfWood, -9999, 9999, "Standard dimension the Eye of Wood is allowed in. Default 0 - Overworld. Type: int");
        RenderModelDefault_EyeOfWood = (byte) configuration.getInt("RenderModelDefault_EyeOfWood", EOW, RenderModelDefault_EyeOfWood, 0, 1, "Select Render Model for Eye of Wood. Default 0 - Sweat. 1 - Thinking. Type: int");
        EnableRenderDefault_EyeOfWood = configuration.getBoolean("EnableRenderDefault_EyeOfWood", EOW, EnableRenderDefault_EyeOfWood, "Enable Render for Eye of Wood when placing a new one.");
        AllowPersonalSpace_EyeOfWood = configuration.getBoolean("AllowPersonalSpace", EOW, AllowPersonalSpace_EyeOfWood, "Set true to allow use Eye of Wood in a Personal Space dimension.");
        // endregion

        // region StarcoreMiner
        Enable_StarcoreMiner = configuration.getBoolean("Enable_StarcoreMiner", StarcoreMiner, Enable_StarcoreMiner, "Enable Starcore Miner.");
        HeightValueLimit_StarcoreMiner = (byte) configuration.getInt("HeightValueLimit_StarcoreMiner", StarcoreMiner, HeightValueLimit_StarcoreMiner, 1, 255, "The height value of Mining Pipe structure of a Starcore Miner need to reach. Type: byte");
        StackSizeOfEveryOreItemStackWhenMining_StarcoreMiner = configuration.getInt("StackSizeOfEveryOreItemStackWhenMining_StarcoreMiner", StarcoreMiner, StackSizeOfEveryOreItemStackWhenMining_StarcoreMiner, 1, Integer.MAX_VALUE, "How many ores in one item stack when mining. Type: int");
        AmountOfOreStackPerMining_StarcoreMiner = configuration.getInt("AmountOfOreStackPerMining_StarcoreMiner", StarcoreMiner, AmountOfOreStackPerMining_StarcoreMiner, 1, Integer.MAX_VALUE, "How many ore item stacks every mining output. Type: int");
        Eut_StarcoreMiner = configuration.getInt("Eut_StarcoreMiner", StarcoreMiner, Eut_StarcoreMiner, 1, Integer.MAX_VALUE, "EU/t when Starcore Miner working. Type: int");
        DurationPerMining_StarcoreMiner = configuration.getInt("DurationPerMining_StarcoreMiner", StarcoreMiner, DurationPerMining_StarcoreMiner, 1, Integer.MAX_VALUE, "How many ticks per mining cost. 20 tick = 1 second . Type: int");
        DebugMode_StarcoreMiner = configuration.getBoolean("DebugMode_StarcoreMiner", StarcoreMiner, DebugMode_StarcoreMiner, "Debug mode.");
        CheckMiningPipeStructure_StarcoreMiner = configuration.getBoolean("CheckMiningPipeStructure_StarcoreMiner", StarcoreMiner, CheckMiningPipeStructure_StarcoreMiner, "Check Mining Pipe Structure when check machine structure.");
        // endregion

        // region MegaNqReactor
        Parallel_MegaNqReactor = configuration.getInt("Parallel_MegaNqReactor", MegaNqReactor, Parallel_MegaNqReactor, 1, Integer.MAX_VALUE, "Max parallel of Mega Naquadah Reactor. Type: int");
        // endregion

        // region Single Blocks
        secondsOfInfiniteAirHatchFillFull = Double.parseDouble(configuration.getString("secondsOfInfiniteAirHatchFillFull", SingleBlocks, String.valueOf(secondsOfInfiniteAirHatchFillFull), "How many seconds Infinite Air Hatch fill itself to max capacity. Type:double"));
        MaxTotalIntSegments_AEStorageCellInput = configuration.getInt("MaxTotalIntSegments_AEStorageCellInput", SingleBlocks, MaxTotalIntSegments_AEStorageCellInput, 1, 1024, "Maximum total number of Integer.MAX_VALUE-sized input segments exposed by one ME Storage Cell Input Bus or Hatch. Type: int");
        // endregion

        loadDysonSphere(files.get(Part.DSP));

        // region StrangeMatterAggregator
        StructureLoopBuildingLimit_StrangeMatterAggregator = configuration.getInt("StructureLoopBuildingLimit_StrangeMatterAggregator", StrangeMatterAggregator, StructureLoopBuildingLimit_StrangeMatterAggregator, 1, 64, "Extra limitation of the number of Hologram Projector stack size in structure auto building. Type: int");
        // endregion

        loadSpaceStation(files.get(Part.SYSTEMS));

        // region Mega Egg Generator
        MEG_CrepperEgg_Gen = Long.parseLong(configuration.getString("MEG_CrepperEgg_Gen", MEG, String.valueOf(MEG_CrepperEgg_Gen), "EUt of Crepper eggs, type: long"));
        MEG_DragonEgg_Gen = Long.parseLong(configuration.getString("MEG_DragonEgg_Gen", MEG, String.valueOf(MEG_DragonEgg_Gen), "EUt of Dragon eggs, type: long"));
        MEG_InfinityEgg_Gen = Long.parseLong(configuration.getString("MEG_InfinityEgg_Gen", MEG, String.valueOf(MEG_InfinityEgg_Gen), "EUt of Infinity eggs, type: long"));
        MEG_Laser_Pieces = configuration.getInt("MEG_Laser_Pieces", MEG, 16, 1, Integer.MAX_VALUE, "Piece num when unlock laser");
        MEG_Dynamo_Limit = configuration.getInt("MEG_Dynamo_Limit", MEG, 1, 1, Integer.MAX_VALUE, "How many dynamo allowed in total");
        MEG_Efficiency_PiecesBuff = configuration.getInt("MEG_Efficiency_PiecesBuff", MEG, 200, 0, Integer.MAX_VALUE, "Every 2^n pieces bring n*this max efficiency buff");
        MEG_Efficiency_InfinityEggBuff = configuration.getInt("MEG_Efficiency_InfinityEggBuff", MEG, 100, 0, Integer.MAX_VALUE, "Every n infinity eggs bring n*this max efficiency buff");
        MEG_Efficiency_Lost = configuration.getInt("MEG_Efficiency_Lost", MEG, 500, 0, Integer.MAX_VALUE, "Every n empty position bring n*this max efficiency loss");
        MEG_Overall_Multiply = Double.parseDouble(configuration.getString("MEG_Overall_Multiply", MEG, String.valueOf(MEG_Overall_Multiply), "Overall multiply of EUt, type: double"));
        MEG_Rotation = configuration.getBoolean("MEG_Rotation", MEG, false, "If rotation allowed");
        // endregion

        // region Bee Engineer
        BE_pChance = Double.parseDouble(configuration.getString("BE_pChance", BeeEngineer, String.valueOf(BE_pChance), "Chance to successfully transform, type: double, 0.0 - 1.0"));
        BE_pChanceEnhanced = Double.parseDouble(configuration.getString("BE_pChanceEnhanced", BeeEngineer, String.valueOf(BE_pChanceEnhanced), "Chance to successfully transform with UUM, type: double, 0.0 - 1.0"));
        BE_pHoneyCost = configuration.getInt("BE_pHoneyCost", BeeEngineer, BE_pHoneyCost, 0, Integer.MAX_VALUE, "Honey needed for each try to transform drone.");
        BE_pUUMCost = configuration.getInt("BE_pUUMCost", BeeEngineer, BE_pUUMCost, 0, Integer.MAX_VALUE, "UUM needed for each try to enhance.");
        BE_pEachProcessTime = configuration.getInt("BE_pEachProcessTime", BeeEngineer, BE_pEachProcessTime, 1, 65536 * 20, "Time needed for each try to transform drone, in ticks.");
        // endregion

        // region Mega Tree Farm

        // endregion

        // region Blood Hell
        Enable_BloodHell = configuration.getBoolean("Enable Blood Hell", BloodHell, Enable_BloodHell, "Enable Blood Hell");
        Enable_BloodHatch = configuration.getBoolean("Enable Blood Hatch", BloodHell, Enable_BloodHatch, "Enable Blood Hatch\nThis depends on Enable Blood Hell");
        Enable_BloodHatch_Armok_InfiniteDrain = configuration.getBoolean("Enable Blood Hatch Armok Infinite Drain", BloodHell, Enable_BloodHatch_Armok_InfiniteDrain, "Enable Blood Hatch Drains Armok Orb Infinitely");
        // endregion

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
