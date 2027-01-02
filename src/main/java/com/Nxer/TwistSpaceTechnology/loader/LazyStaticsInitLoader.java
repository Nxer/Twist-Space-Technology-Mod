package com.Nxer.TwistSpaceTechnology.loader;

import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MegaBrickedBlastFurnace;
import com.Nxer.TwistSpaceTechnology.common.machine.MiscHelper;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BigBroArray;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MicroSpaceTimeFabricatorio;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MiracleDoor;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_NetherInterface;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SuperWaterPurifier;
import com.Nxer.TwistSpaceTechnology.common.misc.CheckRecipeResults.CheckRecipeResults;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.NetherInterfaceVisualRecipePool;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.SuperWaterPurifierVisualRecipePool;
import com.Nxer.TwistSpaceTechnology.system.CircuitConverter.logic.StaticMiscs;
import com.Nxer.TwistSpaceTechnology.system.DimensionSystem.DimensionSystemInit;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_ArtificialStar;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_DSPLauncher;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_DSPReceiver;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_StrangeMatterAggregator;
import com.Nxer.TwistSpaceTechnology.system.ProcessingArrayBackend.PAHelper;

public class LazyStaticsInitLoader {

    public static void initStaticsOnInit() {
        CheckRecipeResults.initStatics();
    }

    public static void initStaticsOnPostInit() {
        TST_BigBroArray.initStatics();
        DimensionSystemInit.init();
        PAHelper.initStatics();
    }

    public static void initStaticsOnRecipeLoad() {
        StaticMiscs.init();
        GT_TileEntity_MegaBrickedBlastFurnace.initStatics();
    }

    public static void initStaticsOnCompleteInit() {
        MiscHelper.initStatics();
        TST_StrangeMatterAggregator.initStatics();
        TST_ArtificialStar.initStatics();
        TST_DSPReceiver.initStatics();
        TST_DSPLauncher.initStatics();
        TST_MicroSpaceTimeFabricatorio.initStatics();
        TST_MiracleDoor.initStatics();

        NetherInterfaceVisualRecipePool.loadRecipes();
        SuperWaterPurifierVisualRecipePool.loadRecipes();
        TST_NetherInterface.initStatics();
        TST_SuperWaterPurifier.initStatics();
    }
}
