package com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch;

import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DATA_ACCESS;
import static gregtech.api.enums.VoltageIndex.IV;
import static gregtech.api.enums.VoltageIndex.UV;

import java.util.HashSet;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import com.Nxer.TwistSpaceTechnology.util.rewrites.TST_ItemID;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit;
import com.gtnewhorizons.modularui.api.screen.ModularWindow;
import com.gtnewhorizons.modularui.api.screen.UIBuildContext;

import bartworks.API.enums.CircuitImprint;
import gregtech.api.enums.ItemList;
import gregtech.api.gui.modularui.GTUITextures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.modularui.IAddUIWidgets;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.api.render.TextureFactory;

@SkipGenerateDescription
public class TST_CircuitImprintHatch extends MTEHatch implements IAddUIWidgets, TSTTooltipCredit {

    public static final String MACHINE_ID = "CircuitImprintHatch";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    // #tr tier.1.name
    // # Imprint Circuit Hatch T1
    // #zh_CN 压印电路仓T1

    // #tr tier.2.name
    // # Imprint Circuit Hatch T2
    // #zh_CN 压印电路仓T2

    private int timeout = 4;
    public HashSet<TST_ItemID> circuitType = new HashSet<>();

    private static int imprintTier(int tier) {
        return switch (tier) {
            case IV -> 1;
            case UV -> 2;
            default -> throw new IllegalArgumentException("Unsupported circuit imprint hatch tier " + tier);
        };
    }

    private static int slotCount(int tier) {
        return tier > IV ? 16 : 4;
    }

    public TST_CircuitImprintHatch(int id, int tier) {
        this(id, tier, imprintTier(tier), slotCount(tier));
    }

    private TST_CircuitImprintHatch(int id, int tier, int number, int slots) {
        super(id, TEXT.registrationName() + "T" + number, TEXT.tierName(number), tier, slots, (String[]) null);
        registerTooltipCredits(ID.GODERIUM);
    }

    public TST_CircuitImprintHatch(String aName, int aTier, String[] aDescription, ITexture[][][] aTextures) {
        super(aName, aTier, slotCount(aTier), aDescription, aTextures);
    }

    @Override
    public String[] getDescription() {
        return new String[] {
            // #tr
            // # Extra imprint circuit input for TST Advanced Circuit Assembly Line
            // #zh_CN TST进阶电路装配线的额外压印电路输入
            TEXT.info(1),
            // #tr
            // # Adds
            // #zh_CN 为压印电路增加
            TEXT.info(2) + " " + mInventory.length + " "
            // #tr
            // # extra slots for imprint circuits
            // #zh_CN 个额外插槽
                + TEXT.info(3) };
    }

    @Override
    public ITexture[] getTexturesActive(ITexture aBaseTexture) {
        return new ITexture[] { aBaseTexture, TextureFactory.of(OVERLAY_DATA_ACCESS) };
    }

    @Override
    public ITexture[] getTexturesInactive(ITexture aBaseTexture) {
        return new ITexture[] { aBaseTexture, TextureFactory.of(OVERLAY_DATA_ACCESS) };
    }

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
        return true;
    }

    @Override
    public MetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_CircuitImprintHatch(mName, mTier, mDescriptionArray, mTextures);
    }

    @Override
    public boolean onRightclick(IGregTechTileEntity aBaseMetaTileEntity, EntityPlayer aPlayer) {
        openGui(aPlayer);
        return true;
    }

    @Override
    public boolean allowPullStack(IGregTechTileEntity aBaseMetaTileEntity, int aIndex, ForgeDirection side,
        ItemStack aStack) {
        return mTier >= UV && !aBaseMetaTileEntity.isActive();
    }

    @Override
    public boolean allowPutStack(IGregTechTileEntity aBaseMetaTileEntity, int aIndex, ForgeDirection side,
        ItemStack aStack) {
        return mTier >= UV && !aBaseMetaTileEntity.isActive();
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public void onPostTick(IGregTechTileEntity aBaseMetaTileEntity, long aTick) {
        if (aBaseMetaTileEntity.isServerSide() && aBaseMetaTileEntity.isActive()) {
            timeout--;
            if (timeout <= 0) {
                aBaseMetaTileEntity.setActive(false);
            }
        }
    }

    public void setActive(boolean mActive) {
        getBaseMetaTileEntity().setActive(mActive);
        timeout = mActive ? 4 : 0;
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);
        refreshImprint();
    }

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);
        aNBT.setByte("mCircuitUpdated", (byte) 1);
    }

    @Override
    public void onContentsChanged(int aIndex) {
        super.onContentsChanged(aIndex);
        refreshImprint();
    }

    public HashSet<TST_ItemID> getStoredCircuitImprints() {
        return circuitType;
    }

    public static ItemList getCircuitOutput(CircuitImprint imprint) {
        // The upstream NAND imprint references a single chip, but CAL recipes output arrays.
        return imprint == CircuitImprint.NANDChipArray ? ItemList.NandChipArray : imprint.circuit;
    }

    public void refreshImprint() {
        circuitType = new HashSet<>();
        IGregTechTileEntity te = getBaseMetaTileEntity();
        for (int i = 0; i < te.getSizeInventory(); i++) {
            CircuitImprint ci = CircuitImprint.findCircuitImprintByImprintStack(te.getStackInSlot(i));
            if (ci != null) {
                circuitType.add(TST_ItemID.create(getCircuitOutput(ci).get(1)));
            }
        }
    }

    @Override
    public void addUIWidgets(ModularWindow.Builder builder, UIBuildContext buildContext) {
        if (mTier > IV) {
            getBaseMetaTileEntity()
                .add4by4Slots(builder, getGUITextureSet().getItemSlot(), GTUITextures.OVERLAY_SLOT_CIRCUIT);
        } else {
            getBaseMetaTileEntity()
                .add2by2Slots(builder, getGUITextureSet().getItemSlot(), GTUITextures.OVERLAY_SLOT_CIRCUIT);
        }
    }
}
