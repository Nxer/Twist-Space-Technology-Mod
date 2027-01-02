package com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.ParallelControllers;

import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

@SkipGenerateDescription
public class StaticParallelController extends StaticParallelControllerBase {

    public static final String MACHINE_ID = "StaticParallelController";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    // #tr tier.1.name
    // # Static Parallel Controller Module T1
    // #zh_CN 静态并行控制器模块T1

    // #tr tier.2.name
    // # Static Parallel Controller Module T2
    // #zh_CN 静态并行控制器模块T2

    // #tr tier.3.name
    // # Static Parallel Controller Module T3
    // #zh_CN 静态并行控制器模块T3

    // #tr tier.4.name
    // # Static Parallel Controller Module T4
    // #zh_CN 静态并行控制器模块T4

    // #tr tier.5.name
    // # Static Parallel Controller Module T5
    // #zh_CN 静态并行控制器模块T5

    // #tr tier.6.name
    // # Static Parallel Controller Module T6
    // #zh_CN 静态并行控制器模块T6

    // #tr tier.7.name
    // # Static Parallel Controller Module T7
    // #zh_CN 静态并行控制器模块T7

    // #tr tier.8.name
    // # Static Parallel Controller Module T8
    // #zh_CN 静态并行控制器模块T8

    public StaticParallelController(int id, int tier) {
        super(id, tier, TEXT);
        registerTooltipCredits(ID.NXER);
        parallel = TstConfig.machines().controllers.parallelForTier(tier);
    }

    public StaticParallelController(String aName, int aTier, int parallel, ITexture[][][] aTextures) {
        super(aName, aTier, aTextures);
        this.parallel = parallel;
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new StaticParallelController(this.mName, this.mTier, this.parallel, this.mTextures);
    }

    protected final int parallel;

    @Override
    public int getParallel() {
        return parallel;
    }

    // region General

    // spotless:off
    @Override
    public String[] getDescription() {
        return new String[] {
            // #tr
            // # Parallel controller module with a fixed parameter.
            // #zh_CN 固定参数的并行控制器模块.
            TEXT.info(1),
            // #tr
            // # Provides
            // #zh_CN 提供
            TEXT.info(2) + " " + getParallel() + " " + TSTSharedLocalization.General.parallelUnit() + "." };
    }
    // spotless:on

}
