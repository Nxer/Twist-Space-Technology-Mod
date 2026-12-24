package com.Nxer.TwistSpaceTechnology.common.machine;

import com.Nxer.TwistSpaceTechnology.config.Config;

/**
 * ValueEnum are stored here.
 */
@Deprecated
public final class ValueEnum {

    // region General and misc
    /**
     * Casing index of space elevator bas casing.
     */
    public static final int SPACE_ELEVATOR_BASE_CASING_INDEX = 4096;

    // endregion

    // region Indistinct Tentacle
    public static final int SpeedMultiplier_AssemblyLine_IndistinctTentacle = Config.SpeedMultiplier_AssemblyLine_IndistinctTentacle;
    public static final int SpeedMultiplier_ComponentAssemblyLine_IndistinctTentacle = Config.SpeedMultiplier_ComponentAssemblyLine_IndistinctTentacle;
    public static final int SpeedMultiplier_Assembler_IndistinctTentacle = Config.SpeedMultiplier_Assembler_IndistinctTentacle;
    public static final int SpeedMultiplier_PreciseAssembler_IndistinctTentacle = Config.SpeedMultiplier_PreciseAssembler_IndistinctTentacle;
    public static final int Parallel_Default_IndistinctTentacle = Config.Parallel_Default_IndistinctTentacle;
    public static final int TickEveryProcess_WirelessMode_IndistinctTentacle = Config.TickEveryProcess_WirelessMode_IndistinctTentacle;
    public static final int AstralArrayOverclockedTickEveryProcess_WirelessMode_IndistinctTentacle = Config.AstralArrayOverclockedTickEveryProcess_WirelessMode_IndistinctTentacle;
    public static final int ExtraEuCostMultiplierAstralArrayOverclocked_WirelessMode_IndistinctTentacle = Config.ExtraEuCostMultiplierAstralArrayOverclocked_WirelessMode_IndistinctTentacle;
    public static final byte ComponentCasingTierLimit_WirelessMode_IndistinctTentacle = Config.ComponentCasingTierLimit_WirelessMode_IndistinctTentacle;
    public static final byte GlassTierLimit_WirelessMode_IndistinctTentacle = Config.GlassTierLimit_WirelessMode_IndistinctTentacle;
    public static final byte GlassTierLimit_LaserHatch_IndistinctTentacle = Config.GlassTierLimit_LaserHatch_IndistinctTentacle;

    // endregion

    // region Mega Egg Generator

    public static final int MEG_Laser_Pieces = Config.MEG_Laser_Pieces;
    public static final int MEG_Dynamo_Limit = Config.MEG_Dynamo_Limit;
    public static final long MEG_CrepperEgg_Gen = Config.MEG_CrepperEgg_Gen;
    public static final long MEG_DragonEgg_Gen = Config.MEG_DragonEgg_Gen;
    public static final long MEG_InfinityEgg_Gen = Config.MEG_InfinityEgg_Gen;
    public static final int MEG_Efficiency_PiecesBuff = Config.MEG_Efficiency_PiecesBuff;
    public static final int MEG_Efficiency_InfinityEggBuff = Config.MEG_Efficiency_InfinityEggBuff;
    public static final int MEG_Efficiency_Lost = Config.MEG_Efficiency_Lost;
    public static final double MEG_Overall_Multiply = Config.MEG_Overall_Multiply;
    public static final boolean MEG_AllowRotation = Config.MEG_Rotation;
    // endregion

    // region Thermal Energy Devourer
    public static final int Parallel_HighSpeedMode_ThermalEnergyDevourer = Config.Parallel_HighSpeedMode_ThermalEnergyDevourer;
    public static final int Parallel_HighParallelMode_ThermalEnergyDevourer = Config.Parallel_HighParallelMode_ThermalEnergyDevourer;
    public static final int TickPerProgressing_WirelessMode_ThermalEnergyDevourer = Config.TickPerProgressing_WirelessMode_ThermalEnergyDevourer;

    // endregion

    // region Bee Engineer
    public static final double BE_pChance = Config.BE_pChance;
    public static final double BE_pChanceEnhanced = Config.BE_pChanceEnhanced;
    public static final int BE_pHoneyCost = Config.BE_pHoneyCost;
    public static final int BE_pUUMCost = Config.BE_pUUMCost;
    public static final int BE_pEachProcessTime = Config.BE_pEachProcessTime;
    // endregion

    // region Infinite Air Hatch
    public static final int ticksOfInfiniteAirHatchFillFull = (int) (20 * Config.secondsOfInfiniteAirHatchFillFull);
    // endregion

    // region Hephaestus' Atelier
    public static final int ConsumeEutPerParallel_HephaestusAtelier = Config.ConsumeEutPerParallel_HephaestusAtelier;
    public static final int ConsumeDuration_HephaestusAtelier = Config.ConsumeDuration_HephaestusAtelier;
    public static final int ConsumeEuPerSmelting_HephaestusAtelier = Config.ConsumeEuPerSmelting_HephaestusAtelier;
    public static final int DurationPerProcessing_T2Coil_Wireless_HephaestusAtelier = Config.DurationPerProcessing_T2Coil_Wireless_HephaestusAtelier;
    public static final int DurationPerProcessing_T3Coil_Wireless_HephaestusAtelier = Config.DurationPerProcessing_T3Coil_Wireless_HephaestusAtelier;
    // endregion

    // region Deployed Nano Core
    public static final int TickPerProgressing_WirelessMode_DeployedNanoCore = Config.TickPerProgressing_WirelessMode_DeployedNanoCore;
    // endregion

    // region Starcore Miner
    public static final byte HeightValueLimit_StarcoreMiner = Config.HeightValueLimit_StarcoreMiner;
    public static final int StackSizeOfEveryOreItemStackWhenMining_StarcoreMiner = Config.StackSizeOfEveryOreItemStackWhenMining_StarcoreMiner;
    public static final int AmountOfOreStackPerMining_StarcoreMiner = Config.AmountOfOreStackPerMining_StarcoreMiner;
    public static final int Eut_StarcoreMiner = Config.Eut_StarcoreMiner;
    public static final int DurationPerMining_StarcoreMiner = Config.DurationPerMining_StarcoreMiner;

    // endregion

    // region Eye of Wood
    public static final int StandardWaterNeed_EyeOfWood = Config.StandardWaterNeed_EyeOfWood;
    public static final int StandardLavaNeed_EyeOfWood = Config.StandardLavaNeed_EyeOfWood;
    public static final int TicksPerProcessing_EyeOfWood = 20 * Config.SecondsPerProcessing_EyeOfWood;
    public static final int StandardDimensionID_EyeOfWood = Config.StandardDimensionID_EyeOfWood;
    // endregion

    // region Incompact Cyclotron
    public static float EuModifier_IncompactCyclotron = Config.EuModifier_IncompactCyclotron;
    public static boolean EnablePerfectOverclock_IncompactCyclotron = Config.EnablePerfectOverclock_IncompactCyclotron;
    public static float SpeedBouns_IncompactCyclotron = Config.SpeedBonus_IncompactCyclotron;
    public static int MaxParallel_IncompactCyclotron = Config.MaxParallel_IncompactCyclotron;
    // end region
}
