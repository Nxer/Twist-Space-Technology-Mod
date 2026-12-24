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

    // region Incompact Cyclotron
    public static float EuModifier_IncompactCyclotron = Config.EuModifier_IncompactCyclotron;
    public static boolean EnablePerfectOverclock_IncompactCyclotron = Config.EnablePerfectOverclock_IncompactCyclotron;
    public static float SpeedBouns_IncompactCyclotron = Config.SpeedBonus_IncompactCyclotron;
    public static int MaxParallel_IncompactCyclotron = Config.MaxParallel_IncompactCyclotron;
    // end region
}
