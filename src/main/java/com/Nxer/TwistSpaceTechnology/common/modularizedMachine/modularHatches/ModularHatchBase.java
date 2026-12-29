package com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches;

import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DATA_ACCESS;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;

import com.Nxer.TwistSpaceTechnology.config.machine.MachineConfig.Controllers;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.Style;
import com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit;
import com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit.Tag;

import gregtech.api.interfaces.ITexture;
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.api.render.TextureFactory;

public abstract class ModularHatchBase extends MTEHatch implements IModularHatch, TSTTooltipCredit {

    @Override
    public Style getTooltipCreditStyle() {
        return Style.MODULARIZED;
    }

    @Override
    public Tag[] getTooltipCreditTags() {
        return new Tag[] { Tag.MODULARIZED };
    }

    protected ModularHatchBase(int id, int tier, MachineText controllerText) {
        this(id, tier, controllerText, Controllers.numberForTier(tier));
    }

    private ModularHatchBase(int id, int tier, MachineText text, int controllerNumber) {
        this(id, text.registrationName() + "T" + controllerNumber, text.tierName(controllerNumber), tier, 0, null);
    }

    public ModularHatchBase(int aID, String aName, String aNameRegional, int aTier, int aInvSlotCount,
        String[] aDescription, ITexture... aTextures) {
        super(aID, aName, aNameRegional, aTier, aInvSlotCount, aDescription, aTextures);
    }

    public ModularHatchBase(String aName, int aTier, int aInvSlotCount, String[] aDescription,
        ITexture[][][] aTextures) {
        super(aName, aTier, aInvSlotCount, aDescription, aTextures);
    }

    // region General

    @Override
    public boolean willExplodeInRain() {
        return false;
    }

    // endregion

    // region Texture
    @Override
    public boolean isFacingValid(ForgeDirection facing) {
        return true;
    }

    @Override
    public boolean isAccessAllowed(EntityPlayer aPlayer) {
        return true;
    }

    @Override
    public boolean isValidSlot(int aIndex) {
        return false;
    }

    @Override
    public boolean isLiquidInput(ForgeDirection side) {
        return false;
    }

    @Override
    public boolean isFluidInputAllowed(FluidStack aFluid) {
        return false;
    }

    @Override
    public ITexture[] getTexturesActive(ITexture aBaseTexture) {
        return new ITexture[] { aBaseTexture, TextureFactory.of(OVERLAY_DATA_ACCESS) };
    }

    @Override
    public ITexture[] getTexturesInactive(ITexture aBaseTexture) {
        return new ITexture[] { aBaseTexture, TextureFactory.of(OVERLAY_DATA_ACCESS) };
    }

    // endregion

}
