package com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.ParallelControllers;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization;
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
public class DynamicParallelController extends DynamicParallelControllerBase {

    public static final String MACHINE_ID = "DynamicParallelController";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    // #tr tier.1.name
    // # Dynamic Parallel Controller Module T1
    // #zh_CN 动态并行控制器模块T1

    // #tr tier.2.name
    // # Dynamic Parallel Controller Module T2
    // #zh_CN 动态并行控制器模块T2

    // #tr tier.3.name
    // # Dynamic Parallel Controller Module T3
    // #zh_CN 动态并行控制器模块T3

    // #tr tier.4.name
    // # Dynamic Parallel Controller Module T4
    // #zh_CN 动态并行控制器模块T4

    // #tr tier.5.name
    // # Dynamic Parallel Controller Module T5
    // #zh_CN 动态并行控制器模块T5

    // #tr tier.6.name
    // # Dynamic Parallel Controller Module T6
    // #zh_CN 动态并行控制器模块T6

    // #tr tier.7.name
    // # Dynamic Parallel Controller Module T7
    // #zh_CN 动态并行控制器模块T7

    // #tr tier.8.name
    // # Dynamic Parallel Controller Module T8
    // #zh_CN 动态并行控制器模块T8

    // region Class Constructor
    public DynamicParallelController(int id, int tier) {
        super(id, tier, TEXT);
        registerTooltipCredits(ID.NXER);
        maxParallel = TstConfig.machines().controllers.parallelForTier(tier);
    }

    public DynamicParallelController(String aName, int aTier, int maxParallel, ITexture[][][] aTextures) {
        super(aName, aTier, aTextures);
        this.maxParallel = maxParallel;
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new DynamicParallelController(this.mName, this.mTier, this.maxParallel, this.mTextures);
    }

    // endregion

    // region Logic
    protected final int maxParallel;
    protected int parallel = 1;

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);
        aNBT.setInteger("parallel", parallel);
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);
        parallel = aNBT.getInteger("parallel");
    }

    @Override
    public int getMaxParallel() {
        return maxParallel;
    }

    @Override
    public int getParallel() {
        return parallel;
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
            // #tr gui.parallel
            // # Parallel
            // #zh_CN 并行
            TextWidget.localised(TEXT.key("gui.parallel"))
                .setPos(49, 18)
                .setSize(81, 14))
            .widget(
                new TextFieldWidget().setSetterInt(val -> parallel = val)
                    .setGetterInt(() -> parallel)
                    .setNumbers(1, maxParallel)
                    .setOnScrollNumbers(1, 4, 64)
                    .setTextAlignment(Alignment.Center)
                    .setTextColor(Color.WHITE.normal)
                    .setSize(70, 18)
                    .setPos(54, 36)
                    .setBackground(GTUITextures.BACKGROUND_TEXT_FIELD));
    }

    // endregion

    // region General

    // spotless:off
    @Override
    public String[] getDescription() {
        return new String[] {
            // #tr
            // # Parallel controller module with adjustable parameters.
            // #zh_CN 可调参数的并行控制器模块.
            TEXT.info(1),
            // #tr
            // # Provides up to
            // #zh_CN 最多提供
            TEXT.info(2) + " " + getMaxParallel() + " " + TSTSharedLocalization.General.parallelUnit() + "." };
    }
    // spotless:on

}
