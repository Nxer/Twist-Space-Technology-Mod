package com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.SpeedConstrollers;

import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

@SkipGenerateDescription
public class StaticSpeedController extends StaticSpeedControllerBase {

    public static final String MACHINE_ID = "StaticSpeedController";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    // #tr tier.1.name
    // # Static Speed Controller Module T1
    // #zh_CN 静态速度控制器模块T1

    // #tr tier.2.name
    // # Static Speed Controller Module T2
    // #zh_CN 静态速度控制器模块T2

    // #tr tier.3.name
    // # Static Speed Controller Module T3
    // #zh_CN 静态速度控制器模块T3

    // #tr tier.4.name
    // # Static Speed Controller Module T4
    // #zh_CN 静态速度控制器模块T4

    // #tr tier.5.name
    // # Static Speed Controller Module T5
    // #zh_CN 静态速度控制器模块T5

    // #tr tier.6.name
    // # Static Speed Controller Module T6
    // #zh_CN 静态速度控制器模块T6

    // #tr tier.7.name
    // # Static Speed Controller Module T7
    // #zh_CN 静态速度控制器模块T7

    // #tr tier.8.name
    // # Static Speed Controller Module T8
    // #zh_CN 静态速度控制器模块T8

    public StaticSpeedController(int id, int tier) {
        super(id, tier, TEXT);
        registerTooltipCredits(ID.NXER);
        speedMultiplier = TstConfig.machines().controllers.speedForTier(tier);
    }

    public StaticSpeedController(String aName, int aTier, int speedMultiplier, String[] aDescription,
        ITexture[][][] aTextures) {
        super(aName, aTier, aDescription, aTextures);
        this.speedMultiplier = speedMultiplier;
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new StaticSpeedController(
            this.mName,
            this.mTier,
            this.speedMultiplier,
            this.mDescriptionArray,
            this.mTextures);
    }

    protected final int speedMultiplier;

    @Override
    public int getSpeedMultiplier() {
        return speedMultiplier;
    }

    // region General

    // spotless:off
    @Override
    public String[] getDescription() {
        return new String[] {
            // #tr
            // # Speed controller module with fixed parameters.
            // #zh_CN 固定参数的速度控制器模块.
            TEXT.info(1),
            // #tr
            // # Provides speed x
            // #zh_CN 提供速度增幅
            TEXT.info(2) + " " + getSpeedMultiplier() + "00%" };
    }
    // spotless:on

}
