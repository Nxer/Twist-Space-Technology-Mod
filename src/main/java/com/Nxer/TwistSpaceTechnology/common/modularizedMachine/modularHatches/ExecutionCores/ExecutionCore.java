package com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.ExecutionCores;

import net.minecraft.client.renderer.texture.IIconRegister;

import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.IIconContainer;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.render.TextureFactory;

@SkipGenerateDescription
public class ExecutionCore extends ExecutionCoreBase {

    // #tr name
    // # Execution Core Module
    // #zh_CN 执行核心模块
    public static final String MACHINE_ID = "ExecutionCore";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public ExecutionCore(int id, int tier) {
        super(id, tier, TEXT);
        registerTooltipCredits(ID.NXER);
    }

    public ExecutionCore(String aName, int aTier, String[] aDescription, ITexture[][][] aTextures) {
        super(aName, aTier, aDescription, aTextures);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new ExecutionCore(this.mName, this.mTier, this.mDescriptionArray, this.mTextures);
    }

    @Override
    public boolean done() {
        // do nothing
        trySetActive();
        return true;
    }

    @Override
    public boolean useMainMachinePower() {
        return true;
    }

    // region General

    // spotless:off
    @Override
    public String[] getDescription() {
        return new String[] {
            // #tr
            // # Add an actual execution core to your modularized machine.
            // #zh_CN 为你的模块化机器添加一颗实际执行核心.
            TEXT.info(1),
            // #tr
            // # Machines that support multiple execution cores distribute actual production tasks to these execution cores.
            // #zh_CN 支持多执行核心的机器将实际生产任务分配到这些执行核心上.
            TEXT.info(2),
            // #tr
            // # Of course, a machine that supports multiple execution cores is also an execution core.
            // #zh_CN 当然, 支持多执行核心的机器本身也是一颗执行核心.
            TEXT.info(3),
            // #tr
            // # Multiple execution cores share the machine's input/output and energy and logics.
            // #zh_CN 多个执行核心共同使用机器的输入输出和能源和逻辑.
            TEXT.info(4),
            // #tr
            // # The machine will use idle power to accelerate the execution cores. Same effect as overclocking.
            // #zh_CN 机器会用闲置的功率为执行核心加速. 与超频效果相同.
            TEXT.info(5),
            // #tr
            // # Finally, the execution cores dynamically share the energy input of the machine.
            // #zh_CN 最终实现执行核心动态均分机器的能源输入.
            TEXT.info(6) };
    }
    // spotless:on

    // endregion

    // region Texture
    protected static IIconContainer ActiveFace;
    protected static IIconContainer InactiveFace;

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister aBlockIconRegister) {
        ActiveFace = Textures.BlockIcons.custom("gtnhcommunitymod:ModularHatchOverlay/OVERLAY_ControlCore_Pri_on");
        InactiveFace = Textures.BlockIcons.custom("gtnhcommunitymod:ModularHatchOverlay/OVERLAY_ControlCore_Pri_off");
        super.registerIcons(aBlockIconRegister);
    }

    @Override
    public ITexture[] getTexturesActive(ITexture aBaseTexture) {
        return new ITexture[] { aBaseTexture, TextureFactory.of(ActiveFace) };
    }

    @Override
    public ITexture[] getTexturesInactive(ITexture aBaseTexture) {
        return new ITexture[] { aBaseTexture, TextureFactory.of(InactiveFace) };
    }

    // endregion

}
