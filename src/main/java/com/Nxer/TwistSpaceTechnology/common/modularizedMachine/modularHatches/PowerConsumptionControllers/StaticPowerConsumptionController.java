package com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.PowerConsumptionControllers;

import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

@SkipGenerateDescription
public class StaticPowerConsumptionController extends StaticPowerConsumptionControllerBase {

    public static final String MACHINE_ID = "StaticPowerConsumptionController";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    // #tr tier.1.name
    // # Static Power Consumption Controller Module T1
    // #zh_CN 静态耗能控制器模块T1

    // #tr tier.2.name
    // # Static Power Consumption Controller Module T2
    // #zh_CN 静态耗能控制器模块T2

    // #tr tier.3.name
    // # Static Power Consumption Controller Module T3
    // #zh_CN 静态耗能控制器模块T3

    // #tr tier.4.name
    // # Static Power Consumption Controller Module T4
    // #zh_CN 静态耗能控制器模块T4

    // #tr tier.5.name
    // # Static Power Consumption Controller Module T5
    // #zh_CN 静态耗能控制器模块T5

    // #tr tier.6.name
    // # Static Power Consumption Controller Module T6
    // #zh_CN 静态耗能控制器模块T6

    // #tr tier.7.name
    // # Static Power Consumption Controller Module T7
    // #zh_CN 静态耗能控制器模块T7

    // #tr tier.8.name
    // # Static Power Consumption Controller Module T8
    // #zh_CN 静态耗能控制器模块T8

    public StaticPowerConsumptionController(int id, int tier) {
        super(id, tier, TEXT);
        registerTooltipCredits(ID.NXER);
        powerConsumptionMultiplier = (float) TstConfig.machines().controllers.powerForTier(tier);
    }

    public StaticPowerConsumptionController(String aName, int aTier, float powerConsumptionMultiplier,
        String[] aDescription, ITexture[][][] aTextures) {
        super(aName, aTier, aDescription, aTextures);
        this.powerConsumptionMultiplier = powerConsumptionMultiplier;
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new StaticPowerConsumptionController(
            this.mName,
            this.mTier,
            this.powerConsumptionMultiplier,
            this.mDescriptionArray,
            this.mTextures);
    }

    protected final float powerConsumptionMultiplier;

    @Override
    public float getPowerConsumptionMultiplier() {
        return powerConsumptionMultiplier;
    }

    // region General

    // spotless:off
    @Override
    public String[] getDescription() {
        String value = (int) (getPowerConsumptionMultiplier() * 100) + "%";
        return new String[] {
            // #tr
            // # Parallel controller module with a fixed parameter.
            // #zh_CN 固定参数的耗能控制器模块.
            TEXT.info(1),
            // #tr
            // # The actual power consumption is multiplied by
            // #zh_CN 机器实际耗电量乘以
            TEXT.info(2) + value };
    }
    // spotless:on

}
