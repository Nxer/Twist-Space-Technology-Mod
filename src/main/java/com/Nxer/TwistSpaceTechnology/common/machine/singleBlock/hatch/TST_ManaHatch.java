package com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch;

import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.General.fluidCapacity;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.General.hatchTier;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit.Role.AUTHOR;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit.Role.MAINTAINER;
import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.Nullable;

import com.Nxer.TwistSpaceTechnology.common.material.MaterialPool;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization;
import com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatchInput;
import gregtech.api.render.TextureFactory;
import gregtech.api.util.GTUtility;
import gtPlusPlus.xmod.gregtech.common.blocks.textures.TexturesGtBlock;
import vazkii.botania.common.block.tile.mana.TilePool;

@SkipGenerateDescription
public class TST_ManaHatch extends MTEHatchInput implements TSTTooltipCredit {

    // #tr name
    // # Mana Hatch
    // #zh_CN Mana Hatch
    public static final String MACHINE_ID = "ManaHatch";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    private boolean isLiquidizerMode;
    private static FluidStack fluidMana;
    private static final int MAX_TRANS_RATE = 50;
    public static final ITexture TEXTURE = TextureFactory.of(TexturesGtBlock.Overlay_Hatch_Muffler_Adv);

    public TST_ManaHatch(int id, int tier) {
        super(id, TEXT.registrationName(), TEXT.tr("name"), tier);
        registerTooltipCredits(AUTHOR, ID.THE__FLAMES, MAINTAINER, ID.KERIILS);
    }

    public TST_ManaHatch(String aName, int aTier, String[] aDescription, ITexture[][][] aTextures) {
        super(aName, aTier, aDescription, aTextures);
    }

    @Override
    public MetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_ManaHatch(mName, mTier, mDescriptionArray, mTextures);
    }

    @Override
    public ITexture[] getTexturesActive(final ITexture aBaseTexture) {
        return new ITexture[] { aBaseTexture, TEXTURE };
    }

    @Override
    public ITexture[] getTexturesInactive(final ITexture aBaseTexture) {
        return new ITexture[] { aBaseTexture, TEXTURE };
    }

    @Override
    public void onFirstTick(IGregTechTileEntity aBaseMetaTileEntity) {
        super.onFirstTick(aBaseMetaTileEntity);
        if (fluidMana == null) fluidMana = MaterialPool.LiquidMana.getFluidOrGas(0);
    }

    @Override
    public void onPostTick(IGregTechTileEntity aBaseMetaTileEntity, long aTick) {
        super.onPostTick(aBaseMetaTileEntity, aTick);
        if (aBaseMetaTileEntity.isClientSide()) return;
        var pool = getManaPool();
        if (pool == null) return;
        int fluidAmount = getFluidAmount();
        int currentMana = pool.getCurrentMana();
        if (isLiquidizerMode) {
            if (fluidAmount != 0) {
                pool.recieveMana(
                    drain(
                        Math.min(Math.min(pool.getAvailableSpaceForMana() / 10, MAX_TRANS_RATE), fluidAmount),
                        true).amount * 10);
            }
        } else {
            if (currentMana != 0) {
                pool.recieveMana(
                    -fill(
                        createFluidStack(
                            Math.min(Math.min(currentMana / 10, MAX_TRANS_RATE), getCapacity() - fluidAmount)),
                        true) * 10);
            }
        }
    }

    private static FluidStack createFluidStack(int amount) {
        var c = fluidMana.copy();
        c.amount = amount;
        return c;
    }

    @Nullable
    private TilePool getManaPool() {
        var ma = getBaseMetaTileEntity();
        TileEntity te = ma.getTileEntityAtSideAndDistance(ma.getFrontFacing(), 1);
        if (te instanceof TilePool pool) {
            return pool;
        }
        return null;
    }

    @Override
    public void onScrewdriverRightClick(ForgeDirection side, EntityPlayer aPlayer, float aX, float aY, float aZ,
        ItemStack aTool) {
        super.onScrewdriverRightClick(side, aPlayer, aX, aY, aZ, aTool);
        isLiquidizerMode = !isLiquidizerMode;
        // #tr mode.0
        // # Mode: Liquidizer
        // #zh_CN Liquidizer Mode

        // #tr mode.1
        // # Mode: Magicalizer
        // #zh_CN Magicalizer Mode
        GTUtility.sendChatTrans(aPlayer, TEXT.key("mode." + (isLiquidizerMode ? 0 : 1)));
    }

    @Override
    public String[] getDescription() {
        return new String[] { fluidCapacity() + formatNumber(getCapacity()) + "L",
            hatchTier() + GTUtility.getColoredTierNameFromTier(mTier),
            // #tr
            // # Mana transform hatch
            // #zh_CN 魔力转换阀
            TEXT.info(1),
            // #tr
            // # Transform mana up to 10000 mana or 1000L every second
            // #zh_CN 每秒至多转换1000L液态魔力/10000mana.
            TEXT.info(2),
            // #tr
            // # Need to facing at a mana pool to work.
            // #zh_CN 需要正面朝向魔力池来工作.
            TEXT.info(3), TSTSharedLocalization.MachineTooltip.screwdriverChangeMode() };
    }

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);
        aNBT.setBoolean("isLiquidizerMode", isLiquidizerMode);
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);
        isLiquidizerMode = aNBT.getBoolean("isLiquidizerMode");
    }

    @Override
    public boolean isFluidInputAllowed(FluidStack aFluid) {
        return aFluid.getFluid()
            .equals(fluidMana.getFluid());
    }

    @Override
    public int getCapacity() {
        return 100_000;
    }
}
