package com.Nxer.TwistSpaceTechnology.loader;

import static com.Nxer.TwistSpaceTechnology.config.TstConfig.isEnabled;

import com.Nxer.TwistSpaceTechnology.common.machine.MiscHelper;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MicroSpaceTimeFabricatorio;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MiracleDoor;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_NetherInterface;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SuperWaterPurifier;
import com.Nxer.TwistSpaceTechnology.common.misc.CheckRecipeResults.CheckRecipeResults;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.NetherInterfaceVisualRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.SuperWaterPurifierVisualRecipePool;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_ArtificialStar;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_DSPLauncher;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_DSPReceiver;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_StrangeMatterAggregator;

public class LazyStaticsInitLoader {

    public static void initStaticsOnInit() {
        CheckRecipeResults.initStatics();
    }

    public static void initStaticsOnCompleteInit() {
        MiscHelper.initStatics();
        if (isEnabled(TST_StrangeMatterAggregator.class)) TST_StrangeMatterAggregator.initStatics();
        if (isEnabled(TST_ArtificialStar.class)) TST_ArtificialStar.initStatics();
        if (isEnabled(TST_DSPReceiver.class)) TST_DSPReceiver.initStatics();
        if (isEnabled(TST_DSPLauncher.class)) TST_DSPLauncher.initStatics();
        if (isEnabled(TST_MicroSpaceTimeFabricatorio.class)) TST_MicroSpaceTimeFabricatorio.initStatics();
        if (isEnabled(TST_MiracleDoor.class)) TST_MiracleDoor.initStatics();

        if (isEnabled(TST_NetherInterface.class)) NetherInterfaceVisualRecipePool.loadRecipes();
        if (isEnabled(TST_SuperWaterPurifier.class)) SuperWaterPurifierVisualRecipePool.loadRecipes();
        if (isEnabled(TST_NetherInterface.class)) TST_NetherInterface.initStatics();
        if (isEnabled(TST_SuperWaterPurifier.class)) TST_SuperWaterPurifier.initStatics();
    }
}
