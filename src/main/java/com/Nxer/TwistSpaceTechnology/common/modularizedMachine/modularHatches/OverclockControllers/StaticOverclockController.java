package com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.OverclockControllers;

import net.minecraft.client.renderer.texture.IIconRegister;

import com.Nxer.TwistSpaceTechnology.common.misc.OverclockType;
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
public class StaticOverclockController extends StaticOverclockControllerBase {

    public static final String MACHINE_ID = "StaticOverclockController";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public StaticOverclockController(int id, int tier, OverclockType type) {
        this(id, tier, type, switch (type) {
            // #tr tst.machine.LowSpeedPerfectOverclockController.name
            // # Low Speed Perfect Overclock Controller Module
            // #zh_CN 低速无损超频控制器模块
            case LowSpeedPerfectOverclock -> new MachineText("LowSpeedPerfectOverclockController");
            // #tr tst.machine.PerfectOverclockController.name
            // # Perfect Overclock Controller Module
            // #zh_CN 无损超频控制器模块
            case PerfectOverclock -> new MachineText("PerfectOverclockController");
            // #tr tst.machine.SingularityPerfectOverclockController.name
            // # Singularity Perfect Overclock Controller Module
            // #zh_CN 奇点无损超频控制器模块
            case SingularityPerfectOverclock -> new MachineText("SingularityPerfectOverclockController");
            default -> throw new IllegalArgumentException("Unsupported overclock controller " + type);
        });
    }

    private StaticOverclockController(int id, int tier, OverclockType type, MachineText name) {
        super(id, name.registrationName(), name.tr("name"), tier);
        registerTooltipCredits(ID.NXER);
        overclockType = type;
    }

    public StaticOverclockController(String aName, int aTier, OverclockType overclockType, String[] aDescription,
        ITexture[][][] aTextures) {
        super(aName, aTier, aDescription, aTextures);
        this.overclockType = overclockType;
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new StaticOverclockController(
            this.mName,
            this.mTier,
            this.overclockType,
            this.mDescriptionArray,
            this.mTextures);
    }

    protected final OverclockType overclockType;

    @Override
    public OverclockType getOverclockType() {
        return overclockType;
    }

    // region General

    // spotless:off
    @Override
    public String[] getDescription() {
        return new String[] {
            // #tr
            // # The overclock controller module determines the machine overclocking efficiency.
            // #zh_CN 决定机器超频效率的超频控制器模块.
            TEXT.info(1),
            getOverclockType().getDescription(),
            // #tr
            // # Each machine can only install one overclock controller.
            // #zh_CN 每台机器只可安装一个超频控制器.
            TEXT.info(2) };
    }
    // spotless:on

    // region Texture
    protected static IIconContainer ActiveFaceLowSpeed;
    protected static IIconContainer ActiveFacePerfect;
    protected static IIconContainer ActiveFaceSingularity;

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister aBlockIconRegister) {
        ActiveFaceLowSpeed = Textures.BlockIcons
            .custom("gtnhcommunitymod:ModularHatchOverlay/OVERLAY_OverClockController_Pri");
        ActiveFacePerfect = Textures.BlockIcons
            .custom("gtnhcommunitymod:ModularHatchOverlay/OVERLAY_OverClockController_Adv");
        ActiveFaceSingularity = Textures.BlockIcons
            .custom("gtnhcommunitymod:ModularHatchOverlay/OVERLAY_OverClockController_Per");
        super.registerIcons(aBlockIconRegister);
    }

    protected ITexture overlay;

    @Override
    public ITexture[] getTexturesActive(ITexture aBaseTexture) {
        if (null == overlay) {
            overlay = switch (overclockType) {
                case PerfectOverclock -> TextureFactory.of(ActiveFacePerfect);
                case SingularityPerfectOverclock -> TextureFactory.of(ActiveFaceSingularity);
                default -> TextureFactory.of(ActiveFaceLowSpeed);
            };
        }
        return new ITexture[] { aBaseTexture, overlay };
    }

    @Override
    public ITexture[] getTexturesInactive(ITexture aBaseTexture) {
        return getTexturesActive(aBaseTexture);
    }

    // endregion
}
