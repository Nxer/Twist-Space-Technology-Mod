package com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.ExecutionCores;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;
import static gregtech.common.misc.WirelessNetworkManager.addEUToGlobalEnergyMap;

import java.math.BigInteger;
import java.util.List;
import java.util.UUID;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

import com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.IIconContainer;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.render.TextureFactory;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;

@SkipGenerateDescription
public class PerfectExecutionCore extends ExecutionCoreBase {

    // #tr name
    // # Perfect Execution Core Module
    // #zh_CN 完美执行核心模块
    public static final String MACHINE_ID = "PerfectExecutionCore";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public PerfectExecutionCore(int id, int tier) {
        super(id, tier, TEXT);
        registerTooltipCredits(ID.NXER);
    }

    public PerfectExecutionCore(String aName, int aTier, String[] aDescription, ITexture[][][] aTextures) {
        super(aName, aTier, aDescription, aTextures);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new PerfectExecutionCore(this.mName, this.mTier, this.mDescriptionArray, this.mTextures);
    }

    private UUID ownerUUID;
    protected String costEU = "";

    @Override
    public void onFirstTick(IGregTechTileEntity aBaseMetaTileEntity) {
        super.onFirstTick(aBaseMetaTileEntity);
        this.ownerUUID = aBaseMetaTileEntity.getOwnerUuid();
    }

    @Override
    public void resetParameters() {
        super.resetParameters();
        costEU = "";
    }

    @Override
    public boolean done() {
        BigInteger costEU = BigInteger.valueOf(eut)
            .multiply(BigInteger.valueOf(maxProgressingTime));
        // check wireless EU at this moment
        if (!addEUToGlobalEnergyMap(ownerUUID, costEU.multiply(TSTUtils.NEGATIVE_ONE))) {
            shutDown();
            IGregTechTileEntity mte = getBaseMetaTileEntity();
            TwistSpaceTechnology.LOG.info(
                "Advanced Execution Core shut down because of power at x" + mte
                    .getXCoord() + " y" + mte.getYCoord() + " z" + mte.getZCoord());

            return false;
        }

        this.costEU = formatNumber(costEU);
        maxProgressingTime = 20;

        trySetActive();
        return true;
    }

    @Override
    public void processWailaBody(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        final NBTTagCompound tag = accessor.getNBTData();
        if (tag.getBoolean("hasBeenSetup")) {
            int maxProgressingTime = tag.getInteger("maxProgressingTime");
            if (maxProgressingTime > 0) {
                // spotless:off
                currentTip.add(
                    // #tr tst.modular.shared.waila.total_progressing_time
                    // # Total progressing time
                    // #zh_CN 总耗时
                    TSTUtils.tr("tst.modular.shared.waila.total_progressing_time") + " : "
                        + maxProgressingTime + " tick ("
                        + (maxProgressingTime / 20) + "s)");
                int progressedTime = tag.getInteger("progressedTime");
                currentTip.add(
                    TSTUtils.tr("tst.modular.shared.waila.progressed_time") + " : "
                        + progressedTime + " tick ("
                        + (progressedTime / 20) + "s)"
                );
                String costEU = tag.getString("costEU");
                if (costEU != null && !costEU.isEmpty()) {
                    currentTip.add(
                        EnumChatFormatting.AQUA + TSTSharedLocalization.Waila.currentEuCost()
                            + EnumChatFormatting.RESET
                            + ": "
                            + EnumChatFormatting.GOLD
                            + costEU
                            + EnumChatFormatting.RESET
                            + " EU");
                }
                // spotless:on
            } else {
                currentTip.add(TSTUtils.tr("tst.modular.shared.waila.execution_core_idle"));
            }
        } else {
            currentTip.add(TSTUtils.tr("tst.modular.shared.waila.execution_core_not_setup"));
        }

    }

    @Override
    public void getWailaNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x, int y,
        int z) {
        super.getWailaNBTData(player, tile, tag, world, x, y, z);
        final IGregTechTileEntity tileEntity = getBaseMetaTileEntity();
        if (tileEntity != null) {
            tag.setString("costEU", costEU);
        }
    }

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);
        aNBT.setString("costEU", costEU);
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);
        costEU = aNBT.getString("costEU");
    }

    @Override
    public boolean useMainMachinePower() {
        return false;
    }

    // region General

    // spotless:off
    @Override
    public String[] getDescription() {
        return new String[] {
            // #tr
            // # Add a second self to your modularized machine, but more powerful.
            // #zh_CN 为你的模块化机器添加第二个自我, 但更加强大.
            TEXT.info(1),
            // #tr
            // # Use the logic parameters of the machine, but without energy constraints, and parallel infinity.
            // #zh_CN 使用机器的逻辑参数, 但不受能源限制, 并且并行无限.
            TEXT.info(2),
            // #tr
            // # Directly use wireless EU energy.
            // #zh_CN 直接使用无线EU能源.
            TEXT.info(3),
            // #tr
            // # Any task is completed within 1 second.
            // #zh_CN 任何任务都在 1 秒内完成.
            TEXT.info(4) };
    }
    // spotless:on

    // endregion

    // region Texture
    protected static IIconContainer ActiveFace;
    protected static IIconContainer InactiveFace;

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister aBlockIconRegister) {
        ActiveFace = Textures.BlockIcons.custom("gtnhcommunitymod:ModularHatchOverlay/OVERLAY_ControlCore_Per_on");
        InactiveFace = Textures.BlockIcons.custom("gtnhcommunitymod:ModularHatchOverlay/OVERLAY_ControlCore_Per_off");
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
