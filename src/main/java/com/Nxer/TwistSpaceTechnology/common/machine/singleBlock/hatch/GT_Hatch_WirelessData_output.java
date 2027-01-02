package com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch;

import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.MachineTooltip.tecTechMark;

import net.minecraftforge.common.util.ForgeDirection;

import com.Nxer.TwistSpaceTechnology.system.WirelessDataNetWork.WirelessDataPacket;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.MetaTileEntity;
import tectech.thing.metaTileEntity.hatch.MTEHatchDataOutput;

@SkipGenerateDescription
public class GT_Hatch_WirelessData_output extends MTEHatchDataOutput implements TSTTooltipCredit {

    // #tr name
    // # Wireless Optical Master Connector
    // #zh_CN 无线主光学接口
    public static final String MACHINE_ID = "WirelessDataOutputHatch";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public GT_Hatch_WirelessData_output(int id, int tier) {
        super(id, TEXT.registrationName(), TEXT.tr("name"), tier);
        registerTooltipCredits(ID.SHORDINGER);

    }

    public GT_Hatch_WirelessData_output(String aName, int aTier, String[] aDescription, ITexture[][][] aTextures) {
        super(aName, aTier, aDescription, aTextures);

    }

    @Override
    public MetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new GT_Hatch_WirelessData_output(mName, mTier, mDescriptionArray, mTextures);
    }

    @Override
    public boolean isOutputFacing(ForgeDirection side) {
        return false;
    }

    @Override
    public boolean isDataInputFacing(ForgeDirection side) {
        return false;
    }

    @Override
    public boolean canConnectData(ForgeDirection side) {
        return false;
    }

    @Override
    public void moveAround(IGregTechTileEntity aBaseMetaTileEntity) {
        return;
    }

    @Override
    public void onPreTick(IGregTechTileEntity aBaseMetaTileEntity, long aTick) {
        super.onPreTick(aBaseMetaTileEntity, aTick);
        if (aBaseMetaTileEntity.isServerSide() && q != null) {
            WirelessDataPacket.uploadData(aBaseMetaTileEntity.getOwnerName(), q.getContent());
            q = null;
        }
    }

    @Override
    public String[] getDescription() {
        return new String[] { tecTechMark(),
            // #tr
            // # Wireless Quantum Data Output for Multiblocks
            // #zh_CN 多方块机器无线数据输出
            TEXT.info(1) };
    }

}
