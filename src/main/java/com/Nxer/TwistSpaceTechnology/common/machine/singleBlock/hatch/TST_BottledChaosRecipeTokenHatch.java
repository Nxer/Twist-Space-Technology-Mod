package com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch;

import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

import com.Nxer.TwistSpaceTechnology.common.item.ItemBottledChaosCredential;
import com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2.BottledChaosHatchControls;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.bottledChaos.BottledChaosMachineBase;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.bottledChaos.material.BottledChaosMaterialCache;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTTextLayout;
import com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.drawable.text.TextRenderer;
import com.cleanroommc.modularui.factory.PosGuiData;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.utils.Color;
import com.cleanroommc.modularui.utils.serialization.ByteBufAdapters;
import com.cleanroommc.modularui.value.sync.GenericSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.ButtonWidget;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.modularui2.GTGuis;
import gregtech.common.modularui2.widget.builder.ItemSlotGridBuilder;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;

@IMetaTileEntity.SkipGenerateDescription
public class TST_BottledChaosRecipeTokenHatch extends TST_BottledChaosAuthorizationHatch implements TSTTooltipCredit {

    // #tr name
    // # Bottled Chaos Credential Hatch
    // #zh_CN 瓶中混沌凭证仓
    public static final String MACHINE_ID = "BottledChaosRecipeTokenHatch";
    public static final MachineText TEXT = new MachineText(MACHINE_ID);

    private static final String EXECUTION_ENABLED_NBT = "bottledChaosExecutionEnabled";
    private static final String INFORMATION_NBT = "bottledChaosHatchInformation";
    private static final String MATERIAL_CACHE_NBT = "bottledChaosMaterialCache";

    private final BottledChaosMaterialCache materialCache = new BottledChaosMaterialCache();

    private boolean executionEnabled;
    private boolean clearRunningStateRequested;
    private BottledChaosMachineBase<?> controller;
    private int processingGroup = -1;

    public TST_BottledChaosRecipeTokenHatch(int id, int tier) {
        super(id, tier, TEXT);
        registerTooltipCredits(ID.GODERIUM);
    }

    public TST_BottledChaosRecipeTokenHatch(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, description, textures);
    }

    @Override
    public String[] getDescription() {
        return new String[] {
            // #tr
            // # Provides one Bottled Chaos processing group with a single credential slot.
            // #zh_CN 为瓶中混沌提供一个加工组, 每仓容纳一个凭证.
            TEXT.info(1),
            // #tr
            // # The two positions below each credential hatch are dedicated inputs for its processing group.
            // #zh_CN 凭证仓下方两格为本组专用输入位.
            TEXT.info(2),
            // #tr
            // # Intermediate products are cached here, separately from other processing groups.
            // #zh_CN 中间产物缓存在本仓, 不与其他加工组共享.
            TEXT.info(3),
            // #tr
            // # The parallel controller module sets the credential hatch limit.
            // #zh_CN 可安装数量由并行控制器模块决定.
            TEXT.info(4) };
    }

    @Override
    public MetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new TST_BottledChaosRecipeTokenHatch(mName, mTier, mDescriptionArray, mTextures);
    }

    @Override
    protected boolean isAuthorizationItem(ItemStack stack) {
        return ItemBottledChaosCredential.getCapacity(stack) > 0;
    }

    @Override
    public void onContentsChanged(int slot) {
        super.onContentsChanged(slot);
        if (slot == 0 && controller != null
            && getBaseMetaTileEntity() != null
            && getBaseMetaTileEntity().isServerSide()) {
            controller.onCredentialHatchContentsChanged(this, processingGroup);
        }
    }

    public boolean isExecutionEnabled() {
        return executionEnabled;
    }

    public BottledChaosMaterialCache getMaterialCache() {
        return materialCache;
    }

    public void setExecutionEnabled(boolean enabled) {
        if (executionEnabled == enabled) return;
        setExecutionEnabledFromController(enabled);
        if (controller != null && getBaseMetaTileEntity() != null && getBaseMetaTileEntity().isServerSide()) {
            controller.onCredentialHatchExecutionChanged(this, processingGroup, enabled);
        }
    }

    public void setExecutionEnabledFromController(boolean enabled) {
        if (executionEnabled == enabled) return;
        executionEnabled = enabled;
        if (getBaseMetaTileEntity() != null && getBaseMetaTileEntity().isServerSide()) markDirty();
    }

    public void clearRunningState() {
        if (!isValid() || !getBaseMetaTileEntity().isServerSide()) return;
        materialCache.clearMaterials();
        clearRunningStateRequested = true;
        markDirty();
    }

    public boolean consumeClearRunningStateRequest() {
        if (!clearRunningStateRequested) return false;
        clearRunningStateRequested = false;
        return true;
    }

    public void setCacheLimit(long limit) {
        if (!isValid()) return;
        materialCache.setAmountLimit(limit);
        if (getBaseMetaTileEntity().isServerSide()) markDirty();
    }

    public void exportMaterialCache() {
        if (controller != null) controller.exportMaterialCache(this, processingGroup);
    }

    /** Called by the managed hatch action on the server; never drops an item if the inventory is full. */
    public void takeCredential(EntityPlayer player) {
        if (!isValid() || !getBaseMetaTileEntity().isServerSide()) return;
        ItemStack credential = getStackInSlot(0);
        if (ItemBottledChaosCredential.getCapacity(credential) == 0) return;
        if (player.inventory.getFirstEmptyStack() < 0) {
            // #tr message.inventory_full
            // # No free inventory slot. The credential remains in its hatch.
            // #zh_CN 背包没有空位, 凭证保留在仓内.
            player.addChatMessage(new ChatComponentTranslation(TEXT.key("message.inventory_full")));
            return;
        }
        if (!player.inventory.addItemStackToInventory(credential.copy())) return;
        setInventorySlotContents(0, null);
        onContentsChanged(0);
        markDirty();
        player.inventory.markDirty();
    }

    public void bindController(BottledChaosMachineBase<?> controller, int slot) {
        this.controller = controller;
        processingGroup = slot;
    }

    public void unbindController(BottledChaosMachineBase<?> controller) {
        if (this.controller != controller) return;
        this.controller = null;
        processingGroup = -1;
    }

    public NBTTagCompound getInformation(boolean details) {
        return BottledChaosMachineBase.getCredentialHatchInformation(this, controller, processingGroup, details);
    }

    @SideOnly(Side.CLIENT)
    private static String getFittedHatchDisplayText(NBTTagCompound data) {
        return TSTTextLayout.ellipsize(
            BottledChaosMachineBase.getCredentialHatchTitle(data),
            140,
            TextRenderer.getFontRenderer()::getStringWidth);
    }

    @Override
    public void onRemoval() {
        unbindController(controller);
        super.onRemoval();
    }

    @Override
    public void onUnload() {
        unbindController(controller);
        super.onUnload();
    }

    @Override
    public void getWailaNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x, int y,
        int z) {
        super.getWailaNBTData(player, tile, tag, world, x, y, z);
        tag.setTag(INFORMATION_NBT, getInformation(true));
    }

    // #tr gui.bound_inputs
    // # Bound to %s
    // #zh_CN 与%s绑定

    // #tr info.disconnected
    // # Not connected to a formed Bottled Chaos controller.
    // #zh_CN 未连接到成型的瓶中混沌主机.

    // #tr gui.power_share
    // # Power share: %s%%
    // #zh_CN 电力份额: %s%%

    // #tr gui.cached_materials
    // # Cached materials (%s types):
    // #zh_CN 缓存材料(%s种):
    @Override
    @SideOnly(Side.CLIENT)
    public void getWailaBody(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        super.getWailaBody(itemStack, currentTip, accessor, config);
        BottledChaosMachineBase.appendCredentialHatchWaila(
            currentTip,
            accessor.getNBTData()
                .getCompoundTag(INFORMATION_NBT),
            GuiScreen.isShiftKeyDown());
    }

    @Override
    public void saveNBTData(NBTTagCompound nbt) {
        super.saveNBTData(nbt);
        nbt.setBoolean(EXECUTION_ENABLED_NBT, executionEnabled);
        nbt.setTag(MATERIAL_CACHE_NBT, materialCache.save());
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        executionEnabled = nbt.getBoolean(EXECUTION_ENABLED_NBT);
        materialCache.load(nbt.getCompoundTag(MATERIAL_CACHE_NBT));
    }

    @Override
    public void setItemNBT(NBTTagCompound nbt) {
        super.setItemNBT(nbt);
        nbt.setBoolean(EXECUTION_ENABLED_NBT, executionEnabled);
        nbt.setTag(MATERIAL_CACHE_NBT, materialCache.save());
    }

    @Override
    public void initDefaultModes(NBTTagCompound nbt) {
        super.initDefaultModes(nbt);
        if (nbt == null) return;
        executionEnabled = nbt.getBoolean(EXECUTION_ENABLED_NBT);
        if (nbt.hasKey(MATERIAL_CACHE_NBT, 10)) materialCache.load(nbt.getCompoundTag(MATERIAL_CACHE_NBT));
    }

    @Override
    protected boolean forceUseMui2() {
        return true;
    }

    // #tr gui.take_button
    // # Take
    // #zh_CN 取出凭证

    // #tr gui.pause_button
    // # Pause
    // #zh_CN 暂停

    // #tr gui.resume_button
    // # Resume
    // #zh_CN 恢复

    // #tr gui.export_button
    // # Export cache
    // #zh_CN 排出缓存

    // #tr gui.clear_button
    // # Clear
    // #zh_CN 清空

    // #tr gui.clear
    // # Clear this processing group's current job and cached materials.
    // #zh_CN 清空此加工组的当前运行状态和缓存材料.

    // #tr gui.cache_limit
    // # Cache limit
    // #zh_CN 缓存上限

    // #tr gui.cache_limit.range
    // # Range: %s - %s
    // #zh_CN 范围: %s - %s

    // #tr gui.cache_limit.info
    // # Each item or fluid has this limit. Excess is sent to normal outputs.
    // #zh_CN 每种物品或流体分别使用此上限, 超出部分正常输出.
    @Override
    public ModularPanel buildUI(PosGuiData guiData, PanelSyncManager syncManager, UISettings uiSettings) {
        GenericSyncValue<NBTTagCompound, ?> information = GenericSyncValue.builder(NBTTagCompound.class)
            .getter(() -> getInformation(false))
            .adapter(ByteBufAdapters.NBT)
            .copy(tag -> (NBTTagCompound) tag.copy())
            .build();
        syncManager.syncValue("bottledChaosHatchInformation", information);
        ModularPanel panel = GTGuis.mteTemplatePanelBuilder(this, guiData, syncManager, uiSettings)
            .build();
        List<ButtonWidget<?>> controls = BottledChaosHatchControls.create(
            panel,
            syncManager,
            "bottledChaosHatch",
            () -> this,
            () -> information.getValue() != null && information.getValue()
                .getBoolean("enabled"),
            null,
            null,
            BottledChaosHatchControls.Action.EXECUTION,
            BottledChaosHatchControls.Action.LIMIT,
            BottledChaosHatchControls.Action.EXPORT,
            BottledChaosHatchControls.Action.CLEAR);
        for (int i = 0; i < controls.size(); i++) panel.child(
            controls.get(i)
                .pos(40 + 26 * i, 62));
        return panel.child(
            new ItemSlotGridBuilder(inventoryHandler, syncManager).size(1)
                .filter(this::isAuthorizationItem)
                .build()
                .pos(79, 34))
            .child(
                IKey.dynamic(() -> getFittedHatchDisplayText(information.getValue()))
                    .asWidget()
                    .color(Color.WHITE.main)
                    .textAlign(Alignment.Center)
                    .background(GTGuiTextures.BACKGROUND_TEXT_FIELD)
                    .tooltipBuilder(
                        tooltip -> tooltip.addLine(
                            information.getValue() != null && information.getValue()
                                .getBoolean("connected")
                                    ? BottledChaosMachineBase.getCredentialHatchTitle(information.getValue())
                                    : TEXT.tr("info.disconnected")))
                    .tooltipAutoUpdate(true)
                    .pos(14, 8)
                    .size(148, 18));
    }
}
