package com.Nxer.TwistSpaceTechnology.loader;

import com.Nxer.TwistSpaceTechnology.common.machine.MiscHelper;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MicroSpaceTimeFabricatorio;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MiracleDoor;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_NetherInterface;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SuperWaterPurifier;
import com.Nxer.TwistSpaceTechnology.common.misc.CheckRecipeResults.CheckRecipeResults;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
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
        if (TstConfig.machines().controllers.enabled) TST_StrangeMatterAggregator.initStatics();
        if (TST_ArtificialStar.isEnabled()) TST_ArtificialStar.initStatics();
        if (TST_DSPReceiver.isEnabled()) TST_DSPReceiver.initStatics();
        if (TST_DSPLauncher.isEnabled()) TST_DSPLauncher.initStatics();
        TST_MicroSpaceTimeFabricatorio.initStatics();
        TST_MiracleDoor.initStatics();

        NetherInterfaceVisualRecipePool.loadRecipes();
        if (TST_SuperWaterPurifier.isEnabled()) SuperWaterPurifierVisualRecipePool.loadRecipes();
        TST_NetherInterface.initStatics();
        if (TST_SuperWaterPurifier.isEnabled()) TST_SuperWaterPurifier.initStatics();
    }
}
