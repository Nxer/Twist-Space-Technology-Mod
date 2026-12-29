package com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch;

import static gregtech.api.enums.VoltageIndex.MAX;
import static gregtech.api.enums.VoltageIndex.UXV;
import static gregtech.common.misc.WirelessNetworkManager.addEUToGlobalEnergyMap;
import static gregtech.common.misc.WirelessNetworkManager.strongCheckOrAddUser;

import java.util.UUID;

import net.minecraft.util.StatCollector;

import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.util.tooltip.TooltipHelper;
import tectech.thing.metaTileEntity.hatch.MTEHatchWirelessMulti;

@SkipGenerateDescription
public class GT_Hatch_InfiniteWirelessMulti extends MTEHatchWirelessMulti implements TSTTooltipCredit {

    public static final String MACHINE_ID = "InfiniteWirelessMulti";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    private UUID owner_uuid;
    public static final long[] Vst = new long[] { 8L, 32L, 128L, 512L, 2048L, 8192L, 32_768L, 131_072L, 524_288L,
        2_097_152L, 8_388_608L, 33_554_432L, 134_217_728L, 536_870_912L, 2_147_483_647L };
    long eu_transferred_per_tick = Vst[mTier] * Amperes;

    long ticks_between_energy_addition = Math.max(Long.MAX_VALUE / eu_transferred_per_tick, 2);

    public GT_Hatch_InfiniteWirelessMulti(int id, int tier) {
        this(id, tier, switch (tier) {
            // #tr tst.machine.LegendaryWirelessEnergyHatch.name
            // # Legendary Wireless Energy Hatch
            // #zh_CN 传奇无线能源仓
            case UXV -> new MachineText("LegendaryWirelessEnergyHatch");
            // #tr tst.machine.HarmoniousWirelessEnergyHatch.name
            // # Harmonious Wireless Energy Hatch
            // #zh_CN 鸿蒙无线能源仓
            case MAX -> new MachineText("HarmoniousWirelessEnergyHatch");
            default -> throw new IllegalArgumentException("Unsupported wireless energy hatch tier " + tier);
        });
    }

    private GT_Hatch_InfiniteWirelessMulti(int id, int tier, MachineText name) {
        super(id, name.registrationName(), name.tr("name"), tier, tier == UXV ? 536_870_912 : Integer.MAX_VALUE);
        registerTooltipCredits(ID.GODERIUM);
    }

    public GT_Hatch_InfiniteWirelessMulti(String aName, int aTier, int aAmp, String[] aDescription,
        ITexture[][][] aTextures) {
        super(aName, aTier, aAmp, aDescription, aTextures);
    }

    @Override
    public MetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new GT_Hatch_InfiniteWirelessMulti(mName, mTier, Amperes, mDescriptionArray, mTextures);
    }

    @Override
    public String[] getDescription() {
        return new String[] {
            // #tr
            // # {\GRAY}Stores energy globally in a network, up to 2^(2^31) EU.
            // #zh_CN {\GRAY}将能量存储于全局网络中，上限为2^(2^31)EU.
            TEXT.info(1),
            // #tr
            // # {\GRAY}Does not connect to wires. This block withdraws EU from the network.
            // #zh_CN {\GRAY}不连接导线，此方块可以从网络中抽取EU.
            TEXT.info(2),
            // #tr
            // # {\GRAY}Be careful of energy overflow.
            // #zh_CN {\GRAY}小心能量溢出.
            TEXT.info(3),
            StatCollector.translateToLocalFormatted("gt.tileentity.amperage", TooltipHelper.ampText(Amperes)) };
    }

    @Override
    public long maxEUStore() {
        return Long.MAX_VALUE;
    }

    @Override
    public long maxEUInput() {
        return Vst[mTier];
    }

    @Override
    public void onFirstTick(IGregTechTileEntity aBaseMetaTileEntity) {
        if (aBaseMetaTileEntity.isServerSide()) {
            // On first tick find the player name and attempt to add them to the map.

            // UUID of the owner.
            owner_uuid = aBaseMetaTileEntity.getOwnerUuid();

            strongCheckOrAddUser(owner_uuid);

            tryFetchingEnergy();
        }
    }

    @Override
    public void onPreTick(IGregTechTileEntity aBaseMetaTileEntity, long aTick) {

        super.onPreTick(aBaseMetaTileEntity, aTick);

        if (aBaseMetaTileEntity.isServerSide()) {
            // Every ticks_between_energy_addition add eu_transferred_per_operation to internal EU storage from network.
            if (aTick % ticks_between_energy_addition == 1L) {
                tryFetchingEnergy();
            }
        }
    }

    public void tryFetchingEnergy() {
        long currentEU = getBaseMetaTileEntity().getStoredEU();
        long maxEU = maxEUStore();
        long euToTransfer = maxEU - currentEU;
        if (euToTransfer <= 0) return; // nothing to transfer
        if (!addEUToGlobalEnergyMap(owner_uuid, -euToTransfer)) return;
        setEUVar(maxEU);
    }
}
