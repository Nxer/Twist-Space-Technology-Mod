package com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch;

import static gregtech.api.enums.Textures.BlockIcons.OVERLAYS_ENERGY_ON_WIRELESS;

import net.minecraft.util.EnumChatFormatting;

import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatch;
import tectech.thing.metaTileEntity.hatch.MTEHatchWirelessDynamoMulti;

@SkipGenerateDescription
public class GT_Hatch_InfiniteWirelessDynamoHatch extends MTEHatchWirelessDynamoMulti implements TSTTooltipCredit {

    // #tr name
    // # Infinite Wireless Dynamo Hatch
    // #zh_CN 无限无线动力仓
    public static final String MACHINE_ID = "InfiniteWirelessDynamoHatch";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    // region Class Constructor
    public GT_Hatch_InfiniteWirelessDynamoHatch(String aName, byte aTier, String[] aDescription,
        ITexture[][][] aTextures) {
        super(aName, aTier, 65536, aDescription, aTextures);
    }

    public GT_Hatch_InfiniteWirelessDynamoHatch(int id, int tier) {
        super(id, TEXT.registrationName(), TEXT.tr("name"), tier, 65536);
        registerTooltipCredits(ID.NXER);
    }

    @Override
    public MetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new GT_Hatch_InfiniteWirelessDynamoHatch(mName, mTier, new String[] { "" }, mTextures);
    }

    // endregion

    // region IO info
    private static final long LongMaxDivide4 = Long.MAX_VALUE / 4;
    private static final long LongMaxDecreaseInt = Long.MAX_VALUE - Integer.MAX_VALUE;

    @Override
    public long getMinimumStoredEU() {
        return 512;
    }

    @Override
    public long maxEUOutput() {
        return LongMaxDivide4;
    }

    @Override
    public long maxEUStore() {
        return LongMaxDecreaseInt;
    }

    @Override
    public long maxAmperesOut() {
        return 1;
    }

    // endregion

    // region General
    @Override
    public String[] getDescription() {
        return MTEHatch.formatEnergyInfoDesc(
            // #tr
            // # Infinite output voltage limit.
            // #zh_CN 无限输出电压限制.
            EnumChatFormatting.WHITE + TEXT.info(1),
            true,
            mTier,
            maxAmperes,
            "gt.blockmachines.dynamo_hatch.wireless");
    }

    @Override
    public ITexture[] getTexturesActive(ITexture aBaseTexture) {
        return new ITexture[] { aBaseTexture, OVERLAYS_ENERGY_ON_WIRELESS[1] };
    }

    @Override
    public ITexture[] getTexturesInactive(ITexture aBaseTexture) {
        return new ITexture[] { aBaseTexture, OVERLAYS_ENERGY_ON_WIRELESS[1] };
    }
}
