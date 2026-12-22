package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.MetaBlockCasing01;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_OFF;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_OFF_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_ON;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FUSION1_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.casingTexturePages;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2.TST_Gui_BallLightning;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallBattery;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallClock;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallJobs;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallMotion.Layer;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallPower;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallRingStorage;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallRouting;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallRouting.Rule;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallStructure;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallStructure.Part;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase.ModeFilter;
import com.Nxer.TwistSpaceTechnology.common.tile.BallLightningRenderTile;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.TSTMultiblockTooltipBuilder;
import com.cleanroommc.modularui.drawable.UITexture;
import com.gtnewhorizon.structurelib.alignment.IAlignmentLimits;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;

import gregtech.api.enums.VoltageIndex;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTUtility;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import tectech.recipe.TecTechRecipeMaps;

@IMetaTileEntity.SkipGenerateDescription
public final class TST_BallLightningReactor extends GTCM_MultiMachineBase<TST_BallLightningReactor>
    implements ModeFilter {

    private final BallRingStorage rings = new BallRingStorage();
    private final BallBattery battery = new BallBattery();
    private final BallClock clock = new BallClock();
    private final BallJobs jobs = new BallJobs();
    private final BallRouting routing = new BallRouting();
    private final Settings wired = new Settings();
    private final Settings network = new Settings();
    private int structureTier;
    private int fieldTier;
    private int matrixTier;
    private int coilTier;
    private boolean chip;
    private boolean wireless;
    private boolean rendering = true;
    private int disabledLayers;
    private boolean anchor;
    private boolean wake = true;
    private BallPower power;
    private int wiredDisplayTier = -1;
    private String powerText = "0";
    private String chargeText = "0";
    private String chargeChange = "0";
    private int chargeRatio;
    private BigInteger lastStored;
    private BigInteger lastCapacity;
    private String fieldDemandText = "0";
    private String billText = "0";
    private String rateText = "0";

    public TST_BallLightningReactor(int id, String name, String regionalName) {
        super(id, name, regionalName);
        registerTooltipCredits(ID.GODERIUM);
    }

    private TST_BallLightningReactor(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new TST_BallLightningReactor(mName);
    }

    @Override
    public IStructureDefinition<TST_BallLightningReactor> getStructureDefinition() {
        return BallStructure.definition();
    }

    @Override
    protected IAlignmentLimits getInitialAlignmentLimits() {
        return (d, r, f) -> d.offsetY == 0 && r.isNotRotated()
            && f.isNotFlipped()
            && (rings == null || !rings.hasBlocks() || d == getExtendedFacing().getDirection());
    }

    @Override
    public void construct(ItemStack trigger, boolean hintsOnly) {
        int target = BallStructure.requestedTier(trigger);
        for (int i = 1; i <= target; i++) {
            if (!hintsOnly && i <= structureTier && mMachine) continue;
            Part p = BallStructure.part(i);
            buildPiece(p.name(), BallStructure.triggerForPart(trigger, target, i), hintsOnly, p.a(), p.b(), p.c());
        }
    }

    @Override
    public int survivalConstruct(ItemStack trigger, int budget, ISurvivalBuildEnvironment env) {
        int target = BallStructure.requestedTier(trigger);
        for (int i = 1; i <= target; i++) {
            if (mMachine && i <= structureTier) continue;
            Part p = BallStructure.part(i);
            int built = survivalBuildPiece(
                p.name(),
                BallStructure.triggerForPart(trigger, target, i),
                p.a(),
                p.b(),
                p.c(),
                budget,
                env,
                false,
                true);
            if (built >= 0) return built;
        }
        return -1;
    }

    @Override
    public void checkMachine(IGregTechTileEntity base, ItemStack stack, List<StructureError> errors) {
        repairMachine();
        fieldTier = matrixTier = coilTier = structureTier = 0;
        if (!checkPart(1, errors)) return;
        structureTier = 1;
        if (!checkPart(2, null)) {
            coilTier = 0;
            return;
        }
        structureTier = coilTier == 6 && checkPart(3, null) ? 3 : 2;
    }

    private boolean checkPart(int tier, List<StructureError> errors) {
        Part p = BallStructure.part(tier);
        return checkPiece(p.name(), p.a(), p.b(), p.c(), errors);
    }

    @Override
    protected void onStructureCheckFinished(IGregTechTileEntity base) {
        super.onStructureCheckFinished(base);
        if (!base.isServerSide()) return;
        if (!mMachine || rings.storedTier() > structureTier) resetRender(base, false);
        if (!mMachine) {
            lastCapacity = null;
            chargeChange = "0";
            return;
        }
        refreshInputFilters();
        boolean hasEnergyHatch = !mEnergyHatches.isEmpty() || !mExoticEnergyHatches.isEmpty();
        boolean nextWireless = BallPower.useWireless(fieldTier, matrixTier, hasEnergyHatch);
        boolean supplyChanged = nextWireless != wireless;
        if (supplyChanged) {
            wireless = nextWireless;
            settings().excited = false;
            base.markDirty();
        }
        refreshPower();
        battery.connect(mEnergyHatches, mExoticEnergyHatches, power.storage);
        wiredDisplayTier = battery.voltageTier();
        chargeWireless(base);
        if (supplyChanged || !power.storage.equals(lastCapacity)) updateCharge(true);
        updateInfo();
    }

    private void chargeWireless(IGregTechTileEntity base) {
        if (wireless && base.isServerSide() && battery.chargeWireless(base.getOwnerUuid())) base.markDirty();
    }

    private void refreshPower() {
        if (fieldTier > 0 && matrixTier > 0) {
            power = new BallPower(fieldTier, matrixTier, wireless, isExcited(), getFieldPercent(), getRate());
        }
        wake = true;
    }

    @Override
    protected void runMachine(IGregTechTileEntity base, long tick) {
        if (power == null) return;
        boolean enabled = base.isAllowedToWork();
        boolean charged = battery.tick(wireless);
        if (charged) {
            // A wired round ends after its fifth draw, before the next order reserves any EU.
            if (wireless) chargeWireless(base);
            else updateCharge(false);
        }
        boolean idle = clock.phase() < 0;
        boolean scan = idle && (enabled && (shouldCheckRecipeThisTick(tick) || wake
            || base.hasWorkJustBeenEnabled()
            || charged && jobs.needsRetry()) || !enabled && charged && jobs.hasPending());
        boolean settled = clock.tick(scan);
        if (settled) {
            wake = false;
            // An input hatch can shut us down even while a prepaid order still has work.
            clock.settle(jobs.settle(this, power, battery, enabled) && base.isAllowedToWork());
            recipeCheckCooldownUntil = clock.processing() ? 0 : mTotalRunTime + BallPower.ROUND;
            if (clock.processing()) {
                if (!wireless) battery.startWiredRound();
                checkRecipeResult = CheckRecipeResultRegistry.SUCCESSFUL;
                mEfficiency = 10000;
                mLastWorkingTick = mTotalRunTime;
            }
            updateInfo();
        }
        if (charged && wireless) updateCharge(false);
        if (charged || settled) base.markDirty();
        mMaxProgresstime = clock.processing() ? BallPower.ROUND : 0;
        mProgresstime = clock.progress();
        updateRender(base, tick);
    }

    @Override
    public void onPostTick(IGregTechTileEntity base, long tick) {
        super.onPostTick(base, tick);
        if (base.isServerSide() && mStartUpCheck < 0 && !mMachine && tick % BallPower.ROUND == 0 && rings.hasBlocks())
            resetRender(base, false);
    }

    private void updateRender(IGregTechTileEntity base, long tick) {
        if (!rendering || rings.hasBlocks() && rings.storedTier() == 0) {
            if (anchor || rings.hasBlocks() && tick % BallPower.ROUND == 0) resetRender(base, false);
            return;
        }
        boolean spin = base.isAllowedToWork() || clock.phase() >= 0;
        anchor = BallLightningRenderTile.sync(
            base,
            getExtendedFacing(),
            structureTier,
            coilTier,
            spin,
            clock.phase(),
            rings.storedTier(),
            disabledLayers);
        if (!anchor) {
            if (rings.hasBlocks() && tick % BallPower.ROUND == 0) rings.restore(base, false);
        } else if (rings.storedTier() < structureTier && tick % BallPower.ROUND == 0
            && rings.collect(base, structureTier, coilTier)) {
                BallLightningRenderTile.sync(
                    base,
                    getExtendedFacing(),
                    structureTier,
                    coilTier,
                    spin,
                    clock.phase(),
                    rings.storedTier(),
                    disabledLayers);
            }
    }

    private void resetRender(IGregTechTileEntity base, boolean removed) {
        rings.restore(base, removed);
        BallLightningRenderTile.remove(base, getExtendedFacing());
        anchor = false;
    }

    public BallRingStorage getRingStorage() {
        return rings;
    }

    public int getFieldTier() {
        return fieldTier;
    }

    public void setFieldTier(int tier) {
        fieldTier = tier;
    }

    public int getMatrixTier() {
        return matrixTier;
    }

    public void setMatrixTier(int tier) {
        matrixTier = tier;
    }

    public int getCoilTier() {
        return coilTier;
    }

    public void setCoilTier(int tier) {
        coilTier = tier;
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        // GT's single-map insertion filter cannot express the union of several recipe maps.
        return machineMode == BallRouting.JOINT ? null : recipeMapFor(machineMode);
    }

    public static RecipeMap<?> recipeMapFor(int mode) {
        return switch (mode) {
            case 2 -> RecipeMaps.fusionRecipes;
            case 3 -> TecTechRecipeMaps.godforgePlasmaRecipes;
            default -> RecipeMaps.arcFurnaceRecipes;
        };
    }

    @Override
    public void setMachineMode(int mode) {
        int previous = machineMode;
        super.setMachineMode(mode);
        if (previous != machineMode && getBaseMetaTileEntity() != null && getBaseMetaTileEntity().isServerSide()) {
            refreshInputFilters();
            wake = true;
            markDirty();
        }
    }

    private void refreshInputFilters() {
        RecipeMap<?> map = getRecipeMap();
        GTUtility.filterValidMTEs(mInputBusses)
            .forEach(bus -> bus.mRecipeMap = map);
        GTUtility.filterValidMTEs(mInputHatches)
            .forEach(hatch -> hatch.mRecipeMap = map);
    }

    public int getStructureTier() {
        return structureTier;
    }

    public BallRouting getRouting() {
        return routing;
    }

    public void configureGroup(int color, Rule rule) {
        if (color < -1 || color > 15 || getBaseMetaTileEntity() == null || !getBaseMetaTileEntity().isServerSide())
            return;
        if (rule.mode() != routing.get(color)
            .mode() && !BallRouting.unlocked(rule.mode(), structureTier)) return;
        routing.set(color, rule);
        wake = true;
        markDirty();
    }

    @NotNull
    @Override
    public Collection<RecipeMap<?>> getAvailableRecipeMaps() {
        return Arrays
            .asList(RecipeMaps.arcFurnaceRecipes, RecipeMaps.fusionRecipes, TecTechRecipeMaps.godforgePlasmaRecipes);
    }

    @Override
    public boolean isMachineModeAvailable(int mode) {
        return mode == BallRouting.JOINT ? structureTier >= 2 : BallRouting.unlocked(mode, structureTier);
    }

    @Override
    public int totalMachineMode() {
        return BallRouting.JOINT + 1;
    }

    @Override
    public UITexture[] getMachineModeIcons() {
        return new UITexture[] { GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_STEAM,
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_STEAM, GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_BENDING,
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_SINGULARITY, GTGuiTextures.OVERLAY_BUTTON_INPUT_SEPARATION_ON };
    }

    @Override
    public String getMachineModeName() {
        // #tr tst.ball.gui.joint
        // # Combined processing
        // #zh_CN 联合加工
        if (machineMode == BallRouting.JOINT) return StatCollector.translateToLocal("tst.ball.gui.joint");
        return StatCollector.translateToLocal("tst.machine.BallLightning.mode." + machineMode);
    }

    @Override
    public CheckRecipeResult checkProcessing() {
        // Only the round clock may debit inputs or start a job.
        return CheckRecipeResultRegistry.NO_RECIPE;
    }

    @Override
    public boolean supportsInputSeparation() {
        return false;
    }

    @Override
    public boolean supportsSingleRecipeLocking() {
        return false;
    }

    @Override
    public boolean supportsBatchMode() {
        return false;
    }

    @Override
    protected boolean isEnablePerfectOverclock() {
        return true;
    }

    @Override
    public int getMaxParallelRecipes() {
        return Integer.MAX_VALUE;
    }

    @Override
    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        return new TST_Gui_BallLightning(this).withMachineModeIcons(getMachineModeIcons());
    }

    public boolean isWireless() {
        return wireless;
    }

    private Settings settings() {
        return wireless ? network : wired;
    }

    public boolean hasChip() {
        return chip;
    }

    public boolean isExcited() {
        return chip && settings().excited;
    }

    public void setExcited(boolean value) {
        if (value && !chip) return;
        settings().excited = value;
        changed();
    }

    public int getFieldPercent() {
        return chip ? settings().percent : 100;
    }

    public void setFieldPercent(int value) {
        if (!chip) return;
        settings().percent = Math.max(1, Math.min(200, value));
        changed();
    }

    public int getRate() {
        return settings().rate;
    }

    public void setRate(int value) {
        if (!chip || value < 0) return;
        settings().rate = value == 0 ? 0 : Math.max(BallPower.MIN_RATE, value);
        changed();
    }

    public boolean isRendering() {
        return rendering;
    }

    public boolean isLayerEnabled(Layer layer) {
        return layer.enabled(disabledLayers);
    }

    public void setLayerEnabled(Layer layer, boolean value) {
        if (isLayerEnabled(layer) == value) return;
        disabledLayers = layer.set(disabledLayers, value);
        markDirty();
    }

    public void setRendering(boolean value) {
        if (rendering == value) return;
        rendering = value;
        if (!value) resetRender(getBaseMetaTileEntity(), false);
        markDirty();
    }

    private void changed() {
        refreshPower();
        markDirty();
    }

    @Override
    public boolean onRightclick(IGregTechTileEntity base, EntityPlayer player, ForgeDirection side, float x, float y,
        float z) {
        ItemStack stack = player.getHeldItem();
        if (stack != null && !chip && GTUtility.areStacksEqual(stack, GTCMItemList.BallLightningUpgradeChip.get(1))) {
            if (base.isServerSide() && stack.stackSize > 0) {
                if (--stack.stackSize == 0)
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                player.inventory.markDirty();
                chip = true;
                changed();
            }
            return true;
        }
        return super.onRightclick(base, player, side, x, y, z);
    }

    @Override
    public boolean onWireCutterRightClick(ForgeDirection side, ForgeDirection wrenchingSide, EntityPlayer player,
        float x, float y, float z, ItemStack tool) {
        if (!chip) return super.onWireCutterRightClick(side, wrenchingSide, player, x, y, z, tool);
        if (getBaseMetaTileEntity().isServerSide()) {
            ItemStack item = GTCMItemList.BallLightningUpgradeChip.get(1);
            if (!player.inventory.addItemStackToInventory(item)) player.dropPlayerItemWithRandomChoice(item, false);
            chip = wired.excited = network.excited = false;
            changed();
        }
        return true;
    }

    @Override
    public void onBlockDestroyed() {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        if (base != null && base.isServerSide()) resetRender(base, true);
        super.onBlockDestroyed();
    }

    @Override
    public void onRemoval() {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        if (base != null && base.isServerSide()) {
            resetRender(base, true);
            if (chip) {
                chip = false;
                base.getWorld()
                    .spawnEntityInWorld(
                        new EntityItem(
                            base.getWorld(),
                            base.getXCoord() + .5,
                            base.getYCoord() + .5,
                            base.getZCoord() + .5,
                            GTCMItemList.BallLightningUpgradeChip.get(1)));
            }
        }
        super.onRemoval();
    }

    private static final class Settings {

        private int percent = 100;
        private int rate = BallPower.NORMAL;
        private boolean excited;

        private NBTTagCompound save() {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("fieldPercent", percent);
            tag.setInteger("rate", rate);
            tag.setBoolean("excited", excited);
            return tag;
        }

        private void load(NBTTagCompound tag) {
            if (!tag.hasKey("rate")) return;
            percent = Math.max(1, Math.min(200, tag.getInteger("fieldPercent")));
            rate = tag.getInteger("rate");
            if (rate != 0) rate = Math.max(BallPower.MIN_RATE, rate);
            excited = tag.getBoolean("excited");
        }
    }

    @Override
    public void saveNBTData(NBTTagCompound nbt) {
        super.saveNBTData(nbt);
        NBTTagCompound data = new NBTTagCompound();
        data.setTag("wired", wired.save());
        data.setTag("network", network.save());
        data.setBoolean("configurableVoiding", true);
        data.setBoolean("wireless", wireless);
        data.setBoolean("chip", chip);
        data.setBoolean("rendering", rendering);
        data.setInteger("disabledLayers", disabledLayers);
        data.setInteger("phase", clock.phase());
        data.setBoolean("processing", clock.processing());
        battery.save(data);
        data.setTag("routing", routing.save());
        jobs.save(data);
        rings.write(data);
        nbt.setTag("ballReactor", data);
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        if (!nbt.hasKey("ballReactor")) return;
        NBTTagCompound data = nbt.getCompoundTag("ballReactor");
        // Earlier reactors saved GT's forced VOID_ALL while actually protecting every output.
        if (!data.getBoolean("configurableVoiding")) voidingMode = getDefaultVoidingMode();
        wired.load(data.getCompoundTag("wired"));
        network.load(data.getCompoundTag("network"));
        // Remember the previous supply only to distinguish a reload from a real hatch change.
        wireless = data.getBoolean("wireless");
        chip = data.getBoolean("chip");
        rendering = data.getBoolean("rendering");
        disabledLayers = data.getInteger("disabledLayers");
        clock.restore(data.getInteger("phase"), data.getBoolean("processing"));
        battery.load(data);
        lastCapacity = null;
        routing.load(data.getCompoundTag("routing"));
        jobs.load(data);
        rings.read(data);
    }

    @Override
    public List<ItemStackLong> getMEItemOutputInfo() {
        return jobs.preview()
            .items();
    }

    @Override
    public List<FluidStackLong> getMEFluidOutputInfo() {
        return jobs.preview()
            .fluids();
    }

    public boolean showBallOutputRate() {
        return jobs.showRate();
    }

    public int getHiddenProductCount() {
        return jobs.preview()
            .hidden();
    }

    public String getBallPowerText() {
        return powerText;
    }

    public int getBallVoltageTier() {
        return wireless ? VoltageIndex.MAX : wiredDisplayTier;
    }

    public String getBallChargeText() {
        return chargeText;
    }

    public String getBallChargeChange() {
        return chargeChange;
    }

    public int getChargeRatio() {
        return chargeRatio;
    }

    public long getRecipeField() {
        return jobs.slots;
    }

    public String getFieldDemandText() {
        return fieldDemandText;
    }

    public long getFieldCapacity() {
        return power == null ? 0 : power.field;
    }

    public String getBallBillText() {
        return billText;
    }

    public String getBallRateText() {
        return rateText;
    }

    private void updateInfo() {
        powerText = jobs.work.signum() == 0 ? "0"
            : jobs.work.add(BigInteger.valueOf(BallPower.ROUND - 1))
                .divide(BigInteger.valueOf(BallPower.ROUND))
                .toString();
        billText = jobs.bill.toString();
        fieldDemandText = power.fieldDemand(jobs.slots, jobs.work)
            .toString();
        if (jobs.work.signum() == 0) rateText = "0";
        else if (isExcited() && getRate() > 0 && getRate() < BallPower.NORMAL) {
            rateText = BigDecimal.valueOf(getRate(), 3)
                .stripTrailingZeros()
                .toPlainString();
        } else {
            rateText = new BigDecimal(jobs.work.max(power.rated))
                .divide(new BigDecimal(power.rated), new MathContext(5))
                .stripTrailingZeros()
                .toPlainString();
        }
    }

    private void updateCharge(boolean reset) {
        BigInteger delta = battery.sampleChange(reset);
        chargeChange = delta.signum() == 0 ? "0" : (delta.signum() > 0 ? "+" : "") + chargeAmount(delta);
        if (battery.stored()
            .equals(lastStored) && power.storage.equals(lastCapacity)) return;
        lastStored = battery.stored();
        lastCapacity = power.storage;
        chargeText = chargeAmount(lastStored) + " / " + chargeAmount(lastCapacity);
        chargeRatio = lastStored.multiply(BigInteger.valueOf(10000))
            .divide(lastCapacity)
            .intValue();
        if (chargeRatio == 0 && lastStored.signum() > 0) chargeRatio = 1;
    }

    private static String chargeAmount(BigInteger amount) {
        return new BigDecimal(amount, new MathContext(3)).stripTrailingZeros()
            .toString()
            .replace("E+", "e");
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity base, ForgeDirection side, ForgeDirection facing, int colorIndex,
        boolean active, boolean redstone) {
        return TSTControllerTextures.getTexture(
            side,
            facing,
            active,
            casingTexturePages[115][MetaBlockCasing01.getTextureIndexInPage(1)],
            OVERLAY_DTPF_OFF,
            OVERLAY_DTPF_OFF_GLOW,
            OVERLAY_DTPF_ON,
            OVERLAY_FUSION1_GLOW);
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        TSTMultiblockTooltipBuilder tt = new TSTMultiblockTooltipBuilder();
        // #tr tst.ball.type
        // # Arc Furnace / Fusion Reactor / Star Kernel Generator
        // #zh_CN 电弧炉 | 聚变反应堆 | 星核发生器
        tt.addMachineType(TSTUtils.tr("tst.ball.type"))
            // #tr tst.ball.chamber
            // # Each recipe occupies the field once. All jobs share the same 20-tick discharge budget.
            // #zh_CN 同种配方只占用一次球仓, 跨配方共用每 20 刻的放电额度.
            .addInfo(TSTUtils.tr("tst.ball.chamber"))
            // #tr tst.ball.charge
            // # Orders prepay their full cost. Wired voltage is limited by the highest input hatch.
            // #zh_CN 接单时预扣整笔电费. 有线配方电压取最高能源仓等级.
            .addInfo(TSTUtils.tr("tst.ball.charge"))
            // #tr tst.ball.network
            // # A UXV field generator or matrix powers the machine wirelessly when no energy hatches are installed.
            // #zh_CN 稳定力场发生器或能量维持矩阵达到 UXV 后, 不装能源仓即自动使用无线电网.
            .addInfo(TSTUtils.tr("tst.ball.network"))
            // #tr tst.ball.chip
            // # Right-click to install one upgrade chip for excitation. Use wire cutters to remove it.
            // #zh_CN 手持一枚球状闪电升级芯片右击安装, 解锁强制激发. 用剪线钳取回.
            .addInfo(TSTUtils.tr("tst.ball.chip"))
            // #tr tst.ball.build
            // # T1: central axis. T2: add the inner fusion ring. T3: both rings require advanced coils.
            // #zh_CN T1 建造中轴, T2 加装聚变内环, T3 内外环均须使用高能线圈.
            .addInfo(TSTUtils.tr("tst.ball.build"))
            // #tr tst.ball.service
            // # Disable rendering to restore the chamber glass and rings. Six hatch slots flank the controller.
            // #zh_CN 关闭渲染总开关可还原球仓玻璃和环体. 操作台两侧有六个仓口.
            .addInfo(TSTUtils.tr("tst.ball.service"))
            // #tr tst.ball.legacy
            // # Craft this controller by itself to switch between the new and legacy structures.
            // #zh_CN 在工作台单独放入控制器, 可在新旧结构之间双向转换.
            .addInfo(TSTUtils.tr("tst.ball.legacy"))
            .toolTipFinisher();
        return tt;
    }
}
