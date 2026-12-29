package com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.SpeedConstrollers;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.gtnewhorizons.modularui.api.math.Alignment;
import com.gtnewhorizons.modularui.api.math.Color;
import com.gtnewhorizons.modularui.api.screen.ModularWindow;
import com.gtnewhorizons.modularui.api.screen.UIBuildContext;
import com.gtnewhorizons.modularui.common.widget.TextWidget;
import com.gtnewhorizons.modularui.common.widget.textfield.TextFieldWidget;

import gregtech.api.gui.modularui.GTUIInfos;
import gregtech.api.gui.modularui.GTUITextures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

@SkipGenerateDescription
public class DynamicSpeedController extends DynamicSpeedControllerBase {

    public static final String MACHINE_ID = "DynamicSpeedController";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    // #tr tier.1.name
    // # Dynamic Speed Controller Module T1
    // #zh_CN 动态速度控制器模块T1

    // #tr tier.2.name
    // # Dynamic Speed Controller Module T2
    // #zh_CN 动态速度控制器模块T2

    // #tr tier.3.name
    // # Dynamic Speed Controller Module T3
    // #zh_CN 动态速度控制器模块T3

    // #tr tier.4.name
    // # Dynamic Speed Controller Module T4
    // #zh_CN 动态速度控制器模块T4

    // #tr tier.5.name
    // # Dynamic Speed Controller Module T5
    // #zh_CN 动态速度控制器模块T5

    // #tr tier.6.name
    // # Dynamic Speed Controller Module T6
    // #zh_CN 动态速度控制器模块T6

    // #tr tier.7.name
    // # Dynamic Speed Controller Module T7
    // #zh_CN 动态速度控制器模块T7

    // #tr tier.8.name
    // # Dynamic Speed Controller Module T8
    // #zh_CN 动态速度控制器模块T8

    // region Class Constructor
    public DynamicSpeedController(int id, int tier) {
        super(id, tier, TEXT);
        registerTooltipCredits(ID.NXER);
        maxSpeedMultiplier = TstConfig.machines().controllers.speedForTier(tier);
        speedMultiplier = maxSpeedMultiplier;
    }

    public DynamicSpeedController(String aName, int aTier, int maxSpeedMultiplier, String[] aDescription,
        ITexture[][][] aTextures) {
        super(aName, aTier, aDescription, aTextures);
        this.maxSpeedMultiplier = maxSpeedMultiplier;
        this.speedMultiplier = maxSpeedMultiplier;
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new DynamicSpeedController(
            this.mName,
            this.mTier,
            this.maxSpeedMultiplier,
            this.mDescriptionArray,
            this.mTextures);
    }

    // endregion
    protected final int maxSpeedMultiplier;
    protected int speedMultiplier;

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);
        aNBT.setInteger("speedMultiplier", speedMultiplier);
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);
        int savedSpeed = aNBT.getInteger("speedMultiplier");
        speedMultiplier = savedSpeed > 0 ? Math.min(savedSpeed, maxSpeedMultiplier) : maxSpeedMultiplier;
    }

    @Override
    public int getSpeedMultiplier() {
        return speedMultiplier;
    }

    @Override
    public int getMaxSpeedMultiplier() {
        return maxSpeedMultiplier;
    }

    @Override
    public boolean onRightclick(IGregTechTileEntity aBaseMetaTileEntity, EntityPlayer aPlayer) {
        if (aBaseMetaTileEntity.isClientSide()) {
            return true;
        }

        GTUIInfos.openGTTileEntityUI(aBaseMetaTileEntity, aPlayer);
        return true;
    }

    @Override
    public void addUIWidgets(ModularWindow.Builder builder, UIBuildContext buildContext) {
        builder.widget(
            // #tr gui.speed_multiplier
            // # Speed Multiplier
            // #zh_CN 速度倍率
            TextWidget.localised(TEXT.key("gui.speed_multiplier"))
                .setPos(49, 18)
                .setSize(81, 14))
            .widget(
                new TextFieldWidget().setSetterInt(val -> speedMultiplier = val)
                    .setGetterInt(() -> speedMultiplier)
                    .setNumbers(1, maxSpeedMultiplier)
                    .setOnScrollNumbers(1, 4, 64)
                    .setTextAlignment(Alignment.Center)
                    .setTextColor(Color.WHITE.normal)
                    .setSize(70, 18)
                    .setPos(54, 36)
                    .setBackground(GTUITextures.BACKGROUND_TEXT_FIELD));
    }

    // region General

    // spotless:off
    @Override
    public String[] getDescription() {
        return new String[] {
            // #tr
            // # Speed controller module with adjustable parameters.
            // #zh_CN 可调参数的速度控制器模块.
            TEXT.info(1),
            // #tr
            // # Provides up to speed x
            // #zh_CN 最高提供速度增幅
            TEXT.info(2) + " " + getMaxSpeedMultiplier() + "00%" };
    }
    // spotless:on
}
