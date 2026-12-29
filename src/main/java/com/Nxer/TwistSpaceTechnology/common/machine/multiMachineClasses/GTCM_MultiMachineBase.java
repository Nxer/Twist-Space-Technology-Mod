package com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;
import static gregtech.api.util.GTUtility.validMTEList;
import static net.minecraftforge.common.util.Constants.NBT.TAG_COMPOUND;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

import org.apache.commons.lang3.ArrayUtils;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2.TST_Gui;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.processingLogics.GTCM_ProcessingLogic;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.processingLogics.TSTMEOutputTransaction;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.ITSTSegmentedFluidInput;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.ITSTSegmentedItemInput;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_AEStorageCellHelper;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_AEStorageCellHelper.SegmentedInputs;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_AEStorageCellInputBus.LongItemInputs;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_AEStorageCellInputHatch.LongFluidInputs;
import com.Nxer.TwistSpaceTechnology.common.misc.OverclockType;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineDefaults;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization;
import com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit;
import com.cleanroommc.modularui.drawable.UITexture;
import com.github.bsideup.jabel.Desugar;
import com.gtnewhorizon.structurelib.alignment.constructable.IConstructable;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;

import appeng.api.storage.data.IAEFluidStack;
import appeng.api.storage.data.IAEItemStack;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.metatileentity.implementations.MTEExtendedPowerMultiBlockBase;
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.api.metatileentity.implementations.MTEHatchDynamo;
import gregtech.api.metatileentity.implementations.MTEHatchInput;
import gregtech.api.metatileentity.implementations.MTEHatchInputBus;
import gregtech.api.metatileentity.implementations.MTEHatchMuffler;
import gregtech.api.metatileentity.implementations.MTEHatchOutput;
import gregtech.api.metatileentity.implementations.MTEHatchOutputBus;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.util.GTUtility;
import gregtech.api.util.GTWaila;
import gregtech.api.util.shutdown.ShutDownReason;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gregtech.common.tileentities.machines.IDualInputHatch;
import gregtech.common.tileentities.machines.IDualInputInventory;
import gregtech.common.tileentities.machines.MTEHatchInputBusME;
import gregtech.common.tileentities.machines.MTEHatchInputME;
import gregtech.common.tileentities.machines.outputme.MTEHatchOutputBusME;
import gregtech.common.tileentities.machines.outputme.MTEHatchOutputME;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.overlay.tooltiprenderers.TTRenderStack;

public abstract class GTCM_MultiMachineBase<T extends GTCM_MultiMachineBase<T>>
    extends MTEExtendedPowerMultiBlockBase<T> implements IConstructable, ISurvivalConstructable, TSTTooltipCredit {

    public static final class Settings extends MachineDefaults {

        public Settings(ConfigReader reader) {
            super(reader, "general", "Machine defaults | 机器默认设置");
        }

        public final boolean defaultBatchMode = bool(
            "DEFAULT_BATCH_MODE",
            false,
            "Enable batch mode on new machines | 新放置的机器默认开启批处理");
    }

    private static final UITexture[] NO_MODE_ICONS = new UITexture[0];

    @Nullable
    private final MachineText machineText;

    // region Class Constructor
    protected GTCM_MultiMachineBase(int id, MachineText text) {
        this(id, text.registrationName(), text);
    }

    protected GTCM_MultiMachineBase(int id, String registrationName, MachineText text) {
        super(id, registrationName, text.tr("name"));
        machineText = text;
    }

    protected GTCM_MultiMachineBase(String name, @Nullable MachineText text) {
        super(name);
        machineText = text;
    }

    public GTCM_MultiMachineBase(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
        machineText = null;
    }

    public GTCM_MultiMachineBase(String aName) {
        this(aName, null);
    }

    // endregion

    // region new methods
    public void repairMachine() {
        mHardHammer = true;
        mSoftMallet = true;
        mScrewdriver = true;
        mCrowbar = true;
        mSolderingTool = true;
        mWrench = true;
    }

    // endregion

    // region Processing Logic

    /**
     * Default parameters. If these parameter is only confirmed by machine structure, they should be calculated in
     * {@link #checkMachine(IGregTechTileEntity, ItemStack, List)}.
     */
    protected boolean enablePerfectOverclock = false;
    protected int maxParallel = 1;
    protected float euModifier = 1;
    protected float speedBonus = 1;

    /** Enables long ME outputs. */
    private boolean enableMEOutput = false;

    /** One long entry per item or fluid kind. */
    protected final List<ItemStackLong> meOutputQueue = new ArrayList<>();
    protected final List<FluidStackLong> meFluidOutputQueue = new ArrayList<>();

    private static final String ME_ITEM_OUTPUTS_NBT = "tstMEItemOutputs";
    private static final String ME_FLUID_OUTPUTS_NBT = "tstMEFluidOutputs";
    private static final String ME_OUTPUT_STACK_NBT = "stack";
    private static final String ME_OUTPUT_AMOUNT_NBT = "amount";
    private static final String WAILA_ME_ITEM_LENGTH = "tstMEItemLength";
    private static final String WAILA_ME_FLUID_LENGTH = "tstMEFluidLength";
    private static final String WAILA_ME_ITEM_ICON = "tstMEItemIcon";
    private static final String WAILA_ME_ITEM_NAME = "tstMEItemName";
    private static final String WAILA_ME_ITEM_COUNT = "tstMEItemCount";
    private static final String WAILA_ME_FLUID_ICON = "tstMEFluidIcon";
    private static final String WAILA_ME_FLUID_NAME = "tstMEFluidName";
    private static final String WAILA_ME_FLUID_COUNT = "tstMEFluidCount";

    @Desugar
    public record ItemStackLong(ItemStack itemStack, long stackSize) {}

    @Desugar
    public record FluidStackLong(FluidStack fluidStack, long amount) {}

    public boolean isMEOutputEnabled() {
        if (enableMEOutput) return true;
        boolean hasMEOutput = false;
        for (MTEHatchOutputBus outputBus : validMTEList(mOutputBusses)) {
            if (!(outputBus instanceof MTEHatchOutputBusME)) return false;
            hasMEOutput = true;
        }
        for (MTEHatchOutput outputHatch : validMTEList(mOutputHatches)) {
            if (!(outputHatch instanceof MTEHatchOutputME)) return false;
            hasMEOutput = true;
        }
        return hasMEOutput;
    }

    public void setMEOutput(boolean enabled) {
        enableMEOutput = enabled;
    }

    public List<ItemStackLong> getMEItemOutputInfo() {
        return Collections.unmodifiableList(meOutputQueue);
    }

    public List<FluidStackLong> getMEFluidOutputInfo() {
        return Collections.unmodifiableList(meFluidOutputQueue);
    }

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);
        aNBT.setBoolean("enablePerfectOverclock", enablePerfectOverclock);
        aNBT.setInteger("maxParallel", maxParallel);
        aNBT.setFloat("euModifier", euModifier);
        aNBT.setFloat("speedBonus", speedBonus);
        saveMEOutputQueues(aNBT);
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);
        enablePerfectOverclock = aNBT.getBoolean("enablePerfectOverclock");
        maxParallel = Math.max(aNBT.getInteger("maxParallel"), 1);
        euModifier = aNBT.getFloat("euModifier");
        if (euModifier <= 0) {
            euModifier = 1;
        }
        speedBonus = aNBT.getFloat("speedBonus");
        if (speedBonus <= 0) {
            speedBonus = 1;
        }
        loadMEOutputQueues(aNBT);
    }

    private void saveMEOutputQueues(NBTTagCompound nbt) {
        NBTTagList itemOutputs = new NBTTagList();
        for (ItemStackLong entry : meOutputQueue) {
            if (entry.itemStack() == null || entry.stackSize() <= 0) continue;
            NBTTagCompound output = new NBTTagCompound();
            output.setTag(
                ME_OUTPUT_STACK_NBT,
                entry.itemStack()
                    .writeToNBT(new NBTTagCompound()));
            output.setLong(ME_OUTPUT_AMOUNT_NBT, entry.stackSize());
            itemOutputs.appendTag(output);
        }
        nbt.setTag(ME_ITEM_OUTPUTS_NBT, itemOutputs);

        NBTTagList fluidOutputs = new NBTTagList();
        for (FluidStackLong entry : meFluidOutputQueue) {
            if (entry.fluidStack() == null || entry.amount() <= 0) continue;
            NBTTagCompound output = new NBTTagCompound();
            output.setTag(
                ME_OUTPUT_STACK_NBT,
                entry.fluidStack()
                    .writeToNBT(new NBTTagCompound()));
            output.setLong(ME_OUTPUT_AMOUNT_NBT, entry.amount());
            fluidOutputs.appendTag(output);
        }
        nbt.setTag(ME_FLUID_OUTPUTS_NBT, fluidOutputs);
    }

    private void loadMEOutputQueues(NBTTagCompound nbt) {
        meOutputQueue.clear();
        NBTTagList itemOutputs = nbt.getTagList(ME_ITEM_OUTPUTS_NBT, TAG_COMPOUND);
        for (int i = 0; i < itemOutputs.tagCount(); i++) {
            NBTTagCompound output = itemOutputs.getCompoundTagAt(i);
            ItemStack stack = ItemStack.loadItemStackFromNBT(output.getCompoundTag(ME_OUTPUT_STACK_NBT));
            long amount = output.getLong(ME_OUTPUT_AMOUNT_NBT);
            if (stack != null && amount > 0) meOutputQueue.add(new ItemStackLong(stack, amount));
        }

        meFluidOutputQueue.clear();
        NBTTagList fluidOutputs = nbt.getTagList(ME_FLUID_OUTPUTS_NBT, TAG_COMPOUND);
        for (int i = 0; i < fluidOutputs.tagCount(); i++) {
            NBTTagCompound output = fluidOutputs.getCompoundTagAt(i);
            FluidStack stack = FluidStack.loadFluidStackFromNBT(output.getCompoundTag(ME_OUTPUT_STACK_NBT));
            long amount = output.getLong(ME_OUTPUT_AMOUNT_NBT);
            if (stack != null && amount > 0) meFluidOutputQueue.add(new FluidStackLong(stack, amount));
        }
    }

    /**
     * Creates logic to run recipe check based on recipemap. This runs only once, on class instantiation.
     * <p>
     * If this machine doesn't use recipemap or does some complex things, override {@link #checkProcessing()}.
     */
    @ApiStatus.OverrideOnly
    protected ProcessingLogic createProcessingLogic() {
        return new MachineProcessingLogic().setMaxParallelSupplier(this::getTrueParallel);
    }

    protected final OverclockType getProcessingOverclockType() {
        return isEnablePerfectOverclock() ? OverclockType.PerfectOverclock : OverclockType.NormalOverclock;
    }

    /** Read the controller's current settings before each recipe search. Subclasses supply their own parallel limit. */
    protected class MachineProcessingLogic extends GTCM_ProcessingLogic {

        @NotNull
        @Override
        public CheckRecipeResult process() {
            setEuModifier(GTCM_MultiMachineBase.this.getEuModifier());
            setSpeedBonus(GTCM_MultiMachineBase.this.getSpeedBonus());
            setOverclockType(getProcessingOverclockType());
            return super.process();
        }
    }

    private MachineDefaults.Processing configuredProcessing;

    // Resolve once on first use. Startup settings are shared by every instance of the controller.
    protected final MachineDefaults.Processing configuredProcessing() {
        if (configuredProcessing == null) configuredProcessing = TstConfig.machines()
            .processing(getClass());
        return configuredProcessing;
    }

    protected int getProcessingModeIndex() {
        return machineMode;
    }

    @ApiStatus.OverrideOnly
    protected boolean isEnablePerfectOverclock() {
        return configuredProcessing().perfectOverclockOr(enablePerfectOverclock);
    }

    @ApiStatus.OverrideOnly
    protected float getEuModifier() {
        return configuredProcessing().powerOr(euModifier);
    }

    @ApiStatus.OverrideOnly
    protected float getSpeedBonus() {
        return configuredProcessing().durationOr(speedBonus, getProcessingModeIndex());
    }

    @ApiStatus.OverrideOnly
    public int getMaxParallelRecipes() {
        return configuredProcessing().parallelOr(maxParallel, getProcessingModeIndex());
    }

    /**
     *
     * @return The voltage tier should be in of this machine total EU/t, allow over MAX calculation.
     */
    public int getTotalPowerTier() {
        return TSTUtils.getMachineTotalPowerTier(this);
    }

    /**
     * Gets the voltage tier of the energy hatch that provides the most available EU/t. This includes normal and exotic
     * energy hatches. If multiple hatches provide the same EU/t, the hatch with the higher input voltage is selected.
     *
     * @return The dominant energy hatch voltage tier, or 0 when no valid energy hatch is installed.
     */
    public int getDominantInputVoltageTier() {
        long dominantInputPower = 0;
        long dominantInputVoltage = 0;
        int dominantInputTier = 0;
        for (MTEHatch energyHatch : validMTEList(getExoticAndNormalEnergyHatchList())) {
            long inputVoltage = 0;
            if (energyHatch.getBaseMetaTileEntity() != null) {
                inputVoltage = energyHatch.getBaseMetaTileEntity()
                    .getInputVoltage();
            }
            long inputAmperage = energyHatch.maxWorkingAmperesIn();
            if (inputVoltage <= 0 || inputAmperage <= 0) continue;

            long inputPower = inputVoltage > Long.MAX_VALUE / inputAmperage ? Long.MAX_VALUE
                : inputVoltage * inputAmperage;
            if (inputPower > dominantInputPower
                || (inputPower == dominantInputPower && inputVoltage > dominantInputVoltage)) {
                dominantInputPower = inputPower;
                dominantInputVoltage = inputVoltage;
                dominantInputTier = (int) energyHatch.getInputTier();
            }
        }
        return dominantInputTier;
    }

    /**
     * Remove machine efficiency.
     *
     * @return Eu consumption per tick.
     */
    @Override
    protected long getActualEnergyUsage() {
        return -this.lEUt;
    }

    /**
     * Checks recipe and setup machine if it's successful.
     * <p>
     * For generic machine working with recipemap, use {@link #createProcessingLogic()} to make use of shared codebase.
     */
    @Nonnull
    @Override
    public CheckRecipeResult checkProcessing() {
        CheckRecipeResult result = super.checkProcessing();
        if (!result.wasSuccessful() || processingLogic == null) return result;

        mEfficiency = 10000;
        if (isMEOutputEnabled()) {
            clearProcessingOutputs();
            mergeProcessingOutputs(processingLogic);
        }

        return result;
    }

    /** Reset both output paths before collecting a new processing cycle. */
    protected void clearProcessingOutputs() {
        clearMEOutputQueues();
        mOutputItems = null;
        mOutputFluids = null;
    }

    /** Capture each successful batch before its processing logic is reused. */
    protected void mergeProcessingOutputs(ProcessingLogic logic) {
        if (isMEOutputEnabled() && logic instanceof GTCM_ProcessingLogic tstLogic && tstLogic.hasLongOutputs()) {
            mergeOutputItems(tstLogic.getLongItemOutputs());
            mergeOutputFluids(tstLogic.getLongFluidOutputs());
            return;
        }
        mergeOutputItems(logic.getOutputItems());
        mergeOutputFluids(logic.getOutputFluids());
    }

    public void mergeOutputItems(ItemStack... outputs) {
        if (outputs == null) return;
        if (isMEOutputEnabled()) {
            for (ItemStack output : outputs) mergeItemIntoMEOutputQueue(output);
        } else {
            mOutputItems = ArrayUtils.addAll(mOutputItems, outputs);
        }
    }

    public void mergeOutputFluids(FluidStack... outputs) {
        if (outputs == null) return;
        if (isMEOutputEnabled()) {
            for (FluidStack output : outputs) mergeFluidIntoMEOutputQueue(output);
        } else {
            mOutputFluids = ArrayUtils.addAll(mOutputFluids, outputs);
        }
    }

    public void mergeOutputItems(List<ItemStackLong> outputs) {
        if (isMEOutputEnabled()) {
            for (ItemStackLong output : outputs) mergeItemIntoMEOutputQueue(output.itemStack(), output.stackSize());
        } else {
            ArrayList<ItemStack> stacks = new ArrayList<>();
            for (ItemStackLong output : outputs) {
                if (output.stackSize() > 0) TSTUtils.addStacksToList(stacks, output.itemStack(), output.stackSize());
            }
            mergeOutputItems(stacks.toArray(new ItemStack[0]));
        }
    }

    public void mergeOutputFluids(List<FluidStackLong> outputs) {
        if (isMEOutputEnabled()) {
            for (FluidStackLong output : outputs) mergeFluidIntoMEOutputQueue(output.fluidStack(), output.amount());
        } else {
            ArrayList<FluidStack> stacks = new ArrayList<>();
            for (FluidStackLong output : outputs) {
                if (output.amount() > 0) TSTUtils.addStacksToList(stacks, output.fluidStack(), output.amount());
            }
            mergeOutputFluids(stacks.toArray(new FluidStack[0]));
        }
    }

    protected void multiplyProcessingOutputs(int multiplier) {
        if (multiplier <= 1) return;
        if (isMEOutputEnabled()) {
            meOutputQueue.replaceAll(
                output -> new ItemStackLong(
                    output.itemStack(),
                    output.stackSize() > Long.MAX_VALUE / multiplier ? Long.MAX_VALUE
                        : output.stackSize() * multiplier));
            meFluidOutputQueue.replaceAll(
                output -> new FluidStackLong(
                    output.fluidStack(),
                    output.amount() > Long.MAX_VALUE / multiplier ? Long.MAX_VALUE : output.amount() * multiplier));
            return;
        }
        if (mOutputItems != null) {
            List<ItemStack> outputs = new ArrayList<>();
            for (ItemStack output : mOutputItems) {
                if (output != null) TSTUtils.addStacksToList(outputs, output, (long) output.stackSize * multiplier);
            }
            mOutputItems = outputs.toArray(new ItemStack[0]);
        }
        if (mOutputFluids != null) {
            List<FluidStack> outputs = new ArrayList<>();
            for (FluidStack output : mOutputFluids) {
                if (output != null) TSTUtils.addStacksToList(outputs, output, (long) output.amount * multiplier);
            }
            mOutputFluids = outputs.toArray(new FluidStack[0]);
        }
    }

    protected void mergeItemIntoMEOutputQueue(ItemStack stack) {
        if (stack == null) return;
        mergeItemIntoMEOutputQueue(stack, stack.stackSize);
    }

    protected void mergeItemIntoMEOutputQueue(ItemStack stack, long amount) {
        if (stack == null || amount <= 0) return;
        for (int i = 0; i < meOutputQueue.size(); i++) {
            ItemStackLong entry = meOutputQueue.get(i);
            if (GTUtility.areStacksEqual(entry.itemStack(), stack)) {
                long merged = entry.stackSize() > Long.MAX_VALUE - amount ? Long.MAX_VALUE : entry.stackSize() + amount;
                meOutputQueue.set(i, new ItemStackLong(entry.itemStack(), merged));
                return;
            }
        }
        meOutputQueue.add(new ItemStackLong(GTUtility.copyAmountUnsafe(1, stack), amount));
    }

    protected void mergeFluidIntoMEOutputQueue(FluidStack fluid) {
        if (fluid == null) return;
        mergeFluidIntoMEOutputQueue(fluid, fluid.amount);
    }

    protected void mergeFluidIntoMEOutputQueue(FluidStack fluid, long amount) {
        if (fluid == null || amount <= 0) return;
        for (int i = 0; i < meFluidOutputQueue.size(); i++) {
            FluidStackLong entry = meFluidOutputQueue.get(i);
            if (entry.fluidStack()
                .isFluidEqual(fluid)) {
                long merged = entry.amount() > Long.MAX_VALUE - amount ? Long.MAX_VALUE : entry.amount() + amount;
                meFluidOutputQueue.set(i, new FluidStackLong(entry.fluidStack(), merged));
                return;
            }
        }
        FluidStack template = fluid.copy();
        template.amount = 1;
        meFluidOutputQueue.add(new FluidStackLong(template, amount));
    }

    protected void clearMEOutputQueues() {
        meOutputQueue.clear();
        meFluidOutputQueue.clear();
    }

    protected CheckRecipeResult checkMEOutputCapacity(List<ItemStackLong> itemOutputs,
        List<FluidStackLong> fluidOutputs) {
        if (protectsExcessItem() && !canFitMEItemOutputs(itemOutputs)) {
            return CheckRecipeResultRegistry.ITEM_OUTPUT_FULL;
        }
        if (protectsExcessFluid() && !canFitMEFluidOutputs(fluidOutputs)) {
            return CheckRecipeResultRegistry.FLUID_OUTPUT_FULL;
        }
        return CheckRecipeResultRegistry.SUCCESSFUL;
    }

    private boolean canFitMEItemOutputs(List<ItemStackLong> outputs) {
        if (outputs == null || outputs.isEmpty()) return true;
        List<TSTMEOutputTransaction<GTUtility.ItemId, ItemStack, IAEItemStack>> transactions = new ArrayList<>();
        for (MTEHatchOutputBusME bus : getMEOutputBusses()) {
            transactions.add(TSTMEOutputTransaction.forItems(bus, true, protectsExcessItem()));
        }
        for (ItemStackLong output : outputs) {
            if (output.itemStack() == null || output.stackSize() <= 0) continue;
            long remaining = output.stackSize();
            for (TSTMEOutputTransaction<GTUtility.ItemId, ItemStack, IAEItemStack> transaction : transactions) {
                remaining -= transaction.reserve(output.itemStack(), remaining);
                if (remaining <= 0) break;
            }
            if (remaining > 0) return false;
        }
        return true;
    }

    private boolean canFitMEFluidOutputs(List<FluidStackLong> outputs) {
        if (outputs == null || outputs.isEmpty()) return true;
        List<TSTMEOutputTransaction<GTUtility.FluidId, FluidStack, IAEFluidStack>> transactions = new ArrayList<>();
        for (MTEHatchOutputME hatch : getMEOutputHatches()) {
            transactions.add(TSTMEOutputTransaction.forFluids(hatch, true, protectsExcessFluid()));
        }
        for (FluidStackLong output : outputs) {
            if (output.fluidStack() == null || output.amount() <= 0) continue;
            long remaining = output.amount();
            for (TSTMEOutputTransaction<GTUtility.FluidId, FluidStack, IAEFluidStack> transaction : transactions) {
                remaining -= transaction.reserve(output.fluidStack(), remaining);
                if (remaining <= 0) break;
            }
            if (remaining > 0) return false;
        }
        return true;
    }

    /**
     * <p>
     * Get inputting items without DualInputHatch, and no separation mode.
     * <p>
     * Always used to get some special input items.
     *
     * @return The inputting items.
     */
    public ArrayList<ItemStack> getStoredInputsWithoutDualInputHatch() {

        ArrayList<ItemStack> rList = new ArrayList<>();
        for (MTEHatchInputBus tHatch : GTUtility.filterValidMTEs(mInputBusses)) {
            tHatch.mRecipeMap = getRecipeMap();
            IGregTechTileEntity tileEntity = tHatch.getBaseMetaTileEntity();
            for (int i = tileEntity.getSizeInventory() - 1; i >= 0; i--) {
                ItemStack itemStack = tileEntity.getStackInSlot(i);
                if (itemStack != null) {
                    rList.add(itemStack);
                }
            }
        }

        if (getStackInSlot(1) != null && getStackInSlot(1).getUnlocalizedName()
            .startsWith("gt.integrated_circuit")) {
            rList.add(getStackInSlot(1));
        }
        return rList;
    }

    /**
     * Wrap GT's current item input scope, using native long storage when present.
     * Acquire after startRecipeProcessing(); the caller retains GT's dual-inventory separation.
     */
    public LongItemInputs getLongItemInputs() {
        return LongItemInputs.of(this);
    }

    /** Same quantity representation for ordinary tanks and native long fluid storage. */
    public LongFluidInputs getLongFluidInputs() {
        return LongFluidInputs.of(this);
    }

    public ArrayList<ItemStack> getStoredInputItemsWithDualInputHatch() {

        if (supportsCraftingMEBuffer() && !mDualInputHatches.isEmpty()) {
            for (IDualInputHatch dualInputHatch : mDualInputHatches) {
                Iterator<? extends IDualInputInventory> inventoryIterator = dualInputHatch.inventories();
                while (inventoryIterator.hasNext()) {
                    ItemStack[] items = inventoryIterator.next()
                        .getItemInputs();
                    if (items == null || items.length == 0) {
                        continue;
                    }

                    ArrayList<ItemStack> rList = new ArrayList<>();
                    for (int i = 0; i < items.length; i++) {
                        if (items[i] != null) {
                            rList.add(items[i]);
                        }
                    }
                    return rList;
                }
            }
        }

        ArrayList<ItemStack> rList = new ArrayList<>();
        for (MTEHatchInputBus tHatch : GTUtility.filterValidMTEs(mInputBusses)) {
            tHatch.mRecipeMap = getRecipeMap();
            IGregTechTileEntity tileEntity = tHatch.getBaseMetaTileEntity();
            for (int i = tileEntity.getSizeInventory() - 1; i >= 0; i--) {
                ItemStack itemStack = tileEntity.getStackInSlot(i);
                if (itemStack != null) {
                    rList.add(itemStack);
                }
            }
        }

        if (getStackInSlot(1) != null && getStackInSlot(1).getUnlocalizedName()
            .startsWith("gt.integrated_circuit")) {
            rList.add(getStackInSlot(1));
        }
        return rList;
    }

    /**
     * Forced get all input items, include all Dual Input Hatch slot.
     *
     * @return The items list.
     */
    public ArrayList<ItemStack> getStoredInputsNoSeparation() {
        ArrayList<ItemStack> rList = new ArrayList<>();

        if (supportsCraftingMEBuffer()) {
            for (IDualInputHatch dualInputHatch : mDualInputHatches) {
                Iterator<? extends IDualInputInventory> inventoryIterator = dualInputHatch.inventories();
                while (inventoryIterator.hasNext()) {
                    ItemStack[] items = inventoryIterator.next()
                        .getItemInputs();
                    if (items == null || items.length == 0) {
                        continue;
                    }

                    for (int i = 0; i < items.length; i++) {
                        if (items[i] != null) {
                            rList.add(items[i]);
                        }
                    }

                }
            }
        }

        rList.addAll(getStoredInputsForColor(Optional.empty()));
        return rList;
    }

    /**
     * Forced get all input fluids, include all Dual Input Hatch slot.
     *
     * @return ArrayList of all fluid stacks, contains fluid stacks in Crafting Input Hatch.
     */
    public ArrayList<FluidStack> getStoredFluidsWithDualInput() {
        ArrayList<FluidStack> rList = getStoredFluidsForColor(Optional.empty());

        // get all fluids from Dual input
        if (supportsCraftingMEBuffer()) {
            for (IDualInputHatch dualInputHatch : mDualInputHatches) {
                Iterator<? extends IDualInputInventory> inventoryIterator = dualInputHatch.inventories();
                while (inventoryIterator.hasNext()) {
                    FluidStack[] fluids = inventoryIterator.next()
                        .getFluidInputs();
                    if (fluids == null || fluids.length == 0) {
                        continue;
                    }

                    for (int i = 0; i < fluids.length; i++) {
                        if (fluids[i] != null && fluids[i].amount > 0) {
                            rList.add(fluids[i]);
                        }
                    }

                }
            }
        }

        return rList;
    }

    // Restore TST segments once per source and type; separate storage cells remain independent.
    private void appendSegmentedItemInputs(List<ItemStack> inputs, Optional<Byte> color) {
        SegmentedInputs<GTUtility.ItemId, ItemStack> segmentedInputs = null;
        for (MTEHatchInputBus bus : GTUtility.filterValidMTEs(mInputBusses)) {
            if (!(bus instanceof ITSTSegmentedItemInput segmentedInput)) continue;
            byte busColor = bus.getColor();
            if (color.isPresent() && busColor != -1 && busColor != color.get()) continue;
            if (segmentedInputs == null) segmentedInputs = new SegmentedInputs<>(GTUtility.ItemId::createNoCopy);
            segmentedInputs.add(segmentedInput.getTSTInputSource(), segmentedInput.getTSTStoredItemSegments());
        }
        if (segmentedInputs == null || segmentedInputs.isEmpty()) return;
        for (MTEHatchInputBus bus : GTUtility.filterValidMTEs(mInputBusses)) {
            if (!(bus instanceof MTEHatchInputBusME meBus) || bus instanceof ITSTSegmentedItemInput) continue;
            byte busColor = bus.getColor();
            if (color.isPresent() && busColor != -1 && busColor != color.get()) continue;
            Object network = TST_AEStorageCellHelper.getNetwork(meBus.getProxy());
            // Only the virtual stocking slots share ME resources; circuit and manual slots are physical.
            for (int i = 0; i < MTEHatchInputBusME.SLOT_COUNT; i++) {
                segmentedInputs.removeOverlap(network, meBus.getStackInSlot(i));
            }
        }
        segmentedInputs.appendTo(inputs);
    }

    private void appendSegmentedFluidInputs(List<FluidStack> inputs, Optional<Byte> color) {
        SegmentedInputs<Fluid, FluidStack> segmentedInputs = null;
        for (MTEHatchInput hatch : GTUtility.filterValidMTEs(mInputHatches)) {
            if (!(hatch instanceof ITSTSegmentedFluidInput segmentedInput)) continue;
            byte hatchColor = hatch.getColor();
            if (color.isPresent() && hatchColor != -1 && hatchColor != color.get()) continue;
            if (segmentedInputs == null) segmentedInputs = new SegmentedInputs<>(FluidStack::getFluid);
            segmentedInputs.add(segmentedInput.getTSTInputSource(), segmentedInput.getTSTStoredFluidSegments());
        }
        if (segmentedInputs == null || segmentedInputs.isEmpty()) return;
        for (MTEHatchInput hatch : GTUtility.filterValidMTEs(mInputHatches)) {
            if (!(hatch instanceof MTEHatchInputME meHatch) || hatch instanceof ITSTSegmentedFluidInput) continue;
            byte hatchColor = hatch.getColor();
            if (color.isPresent() && hatchColor != -1 && hatchColor != color.get()) continue;
            Object network = TST_AEStorageCellHelper.getNetwork(meHatch.getProxy());
            for (FluidStack fluid : meHatch.getStoredFluids()) {
                segmentedInputs.removeOverlap(network, fluid);
            }
        }
        segmentedInputs.appendTo(inputs);
    }

    // region Overrides
    @Override
    protected void runMachine(IGregTechTileEntity base, long tick) {
        // Added by Astra: defensive capacity recheck before completion keeps queued outputs pending when ME is full.
        if (isMEOutputEnabled() && mMaxProgresstime > 0 && mProgresstime >= mMaxProgresstime - 1) {
            CheckRecipeResult result = checkMEOutputCapacityBeforeCompletion();
            if (!result.wasSuccessful()) {
                setCheckRecipeResult(result);
                return;
            }
            if (checkRecipeResult == CheckRecipeResultRegistry.ITEM_OUTPUT_FULL
                || checkRecipeResult == CheckRecipeResultRegistry.FLUID_OUTPUT_FULL) {
                setCheckRecipeResult(CheckRecipeResultRegistry.SUCCESSFUL);
            }
        }
        super.runMachine(base, tick);
    }

    protected CheckRecipeResult checkMEOutputCapacityBeforeCompletion() {
        return checkMEOutputCapacity(meOutputQueue, meFluidOutputQueue);
    }

    @Override
    protected void outputAfterRecipe() {
        if (isMEOutputEnabled()) {
            // Keep long outputs outside GT's int-sized output arrays.
            outputMEItemQueue(meOutputQueue);
            outputMEFluidQueue(meFluidOutputQueue);
            clearMEOutputQueues();
        }
        super.outputAfterRecipe();
    }

    protected void outputMEItemQueue(List<ItemStackLong> outputs) {
        for (ItemStackLong entry : outputs) {
            outputItemToMENetwork(entry.itemStack(), entry.stackSize());
        }
    }

    protected void outputMEFluidQueue(List<FluidStackLong> outputs) {
        for (FluidStackLong entry : outputs) {
            outputFluidToMENetwork(entry.fluidStack(), entry.amount());
        }
    }

    protected long outputItemToMENetwork(ItemStack item, long amount) {
        if (item == null || amount <= 0) return amount;
        long remaining = amount;
        for (MTEHatchOutputBusME meBus : getMEOutputBusses()) {
            var transaction = TSTMEOutputTransaction.forItems(meBus, false, protectsExcessItem());
            remaining -= transaction.reserve(item, remaining);
            transaction.commit();
            if (remaining <= 0) break;
        }
        return remaining;
    }

    protected long outputFluidToMENetwork(FluidStack fluid, long amount) {
        if (fluid == null || amount <= 0) return amount;
        long remaining = amount;
        for (MTEHatchOutputME meHatch : getMEOutputHatches()) {
            var transaction = TSTMEOutputTransaction.forFluids(meHatch, false, protectsExcessFluid());
            remaining -= transaction.reserve(fluid, remaining);
            transaction.commit();
            if (remaining <= 0) break;
        }
        return remaining;
    }

    private List<MTEHatchOutputBusME> getMEOutputBusses() {
        List<MTEHatchOutputBusME> result = new ArrayList<>();
        for (MTEHatchOutputBus outputBus : validMTEList(mOutputBusses)) {
            if (outputBus instanceof MTEHatchOutputBusME meBus) result.add(meBus);
        }
        result.sort(
            Comparator.comparingInt(
                bus -> bus.getBusType()
                    .ordinal()));
        return result;
    }

    private List<MTEHatchOutputME> getMEOutputHatches() {
        List<MTEHatchOutputME> result = new ArrayList<>();
        for (MTEHatchOutput outputHatch : validMTEList(mOutputHatches)) {
            if (outputHatch instanceof MTEHatchOutputME meHatch) result.add(meHatch);
        }
        result.sort(Comparator.comparingInt(hatch -> hatch.isFluidLocked() ? 0 : 1));
        return result;
    }

    @Override
    public void stopMachine(@Nonnull ShutDownReason reason) {
        clearMEOutputQueues();
        super.stopMachine(reason);
    }

    @Override
    public void startRecipeProcessing() {
        super.startRecipeProcessing();
        for (MTEHatchInputBus bus : GTUtility.filterValidMTEs(mInputBusses)) {
            if (bus instanceof ITSTSegmentedItemInput segmentedInput) segmentedInput.setTSTSegmentedInputMode();
        }
        for (MTEHatchInput hatch : GTUtility.filterValidMTEs(mInputHatches)) {
            if (hatch instanceof ITSTSegmentedFluidInput segmentedInput) segmentedInput.setTSTSegmentedInputMode();
        }
    }

    @Override
    public ArrayList<ItemStack> getStoredInputsForColor(Optional<Byte> color) {
        ArrayList<ItemStack> inputs = super.getStoredInputsForColor(color);
        appendSegmentedItemInputs(inputs, color);
        return inputs;
    }

    @Override
    public ArrayList<ItemStack> getAllStoredInputs() {
        ArrayList<ItemStack> inputs = super.getAllStoredInputs();
        appendSegmentedItemInputs(inputs, Optional.empty());
        return inputs;
    }

    @Override
    public ArrayList<FluidStack> getStoredFluidsForColor(Optional<Byte> color) {
        ArrayList<FluidStack> inputs = super.getStoredFluidsForColor(color);
        appendSegmentedFluidInputs(inputs, color);
        return inputs;
    }

    @Override
    public String[] getInfoData() {
        String dSpeed = String.format("%.3f", this.getSpeedBonus() * 100) + "%";
        String dEUMod = String.format("%.3f", this.getEuModifier() * 100) + "%";
        String[] origin = super.getInfoData();
        String[] ret = new String[origin.length + (showParallelInInfo() ? 4 : 3)];
        System.arraycopy(origin, 0, ret, 0, origin.length);
        int index = origin.length;
        if (showParallelInInfo()) ret[index++] = EnumChatFormatting.AQUA + TSTSharedLocalization.MachineInfo.Parallels
            + ": "
            + EnumChatFormatting.GOLD
            + this.getTrueParallel();
        ret[index++] = EnumChatFormatting.AQUA + TSTSharedLocalization.MachineInfo.SpeedMultiplier
            + ": "
            + EnumChatFormatting.GOLD
            + dSpeed;
        ret[index++] = EnumChatFormatting.AQUA + TSTSharedLocalization.MachineInfo.EuModifier
            + ": "
            + EnumChatFormatting.GOLD
            + dEUMod;
        ret[index] = EnumChatFormatting.AQUA + TSTSharedLocalization.MachineInfo.HighCapacityOutput
            + ": "
            + EnumChatFormatting.GOLD
            + (isMEOutputEnabled() ? "On" : "Off");
        return ret;
    }

    protected boolean showParallelInInfo() {
        return true;
    }

    @Override
    public boolean addToMachineList(IGregTechTileEntity aTileEntity, int aBaseCasingIndex) {
        return super.addToMachineList(aTileEntity, aBaseCasingIndex)
            || addExoticEnergyInputToMachineList(aTileEntity, aBaseCasingIndex);
    }

    public boolean addEnergyHatchOrExoticEnergyHatchToMachineList(IGregTechTileEntity aTileEntity,
        int aBaseCasingIndex) {
        return addEnergyInputToMachineList(aTileEntity, aBaseCasingIndex)
            || addExoticEnergyInputToMachineList(aTileEntity, aBaseCasingIndex);
    }

    public boolean addInputBusOrOutputBusToMachineList(IGregTechTileEntity aTileEntity, int aBaseCasingIndex) {
        return addInputBusToMachineList(aTileEntity, aBaseCasingIndex)
            || addOutputBusToMachineList(aTileEntity, aBaseCasingIndex);
    }

    public boolean addInputHatchOrOutputHatchToMachineList(IGregTechTileEntity aTileEntity, int aBaseCasingIndex) {
        return addInputHatchToMachineList(aTileEntity, aBaseCasingIndex)
            || addOutputHatchToMachineList(aTileEntity, aBaseCasingIndex);
    }

    public boolean addFluidInputToMachineList(IGregTechTileEntity aTileEntity, int aBaseCasingIndex) {
        if (aTileEntity == null) {
            return false;
        }
        IMetaTileEntity aMetaTileEntity = aTileEntity.getMetaTileEntity();
        if (aMetaTileEntity == null) {
            return false;
        }
        if (aMetaTileEntity instanceof MTEHatchInput) {
            ((MTEHatch) aMetaTileEntity).updateTexture(aBaseCasingIndex);
            ((MTEHatchInput) aMetaTileEntity).mRecipeMap = getRecipeMap();
            addIfSmartInput(aMetaTileEntity);
            return mInputHatches.add((MTEHatchInput) aMetaTileEntity);
        } else if (aMetaTileEntity instanceof MTEHatchMuffler) {
            ((MTEHatch) aMetaTileEntity).updateTexture(aBaseCasingIndex);
            return mMufflerHatches.add((MTEHatchMuffler) aMetaTileEntity);
        }
        return false;
    }

    @Override
    public boolean addEnergyOutput(long aEU) {
        if (aEU <= 0) {
            return true;
        }
        if (!mDynamoHatches.isEmpty()) {
            return addEnergyOutputMultipleDynamos(aEU, true);
        }
        return false;
    }

    @Override
    public boolean addEnergyOutputMultipleDynamos(long aEU, boolean aAllowMixedVoltageDynamos) {
        int injected = 0;
        long totalOutput = 0;
        long aFirstVoltageFound = -1;
        boolean aFoundMixedDynamos = false;
        for (MTEHatchDynamo aDynamo : validMTEList(mDynamoHatches)) {
            long aVoltage = aDynamo.maxEUOutput();
            long aTotal = aDynamo.maxAmperesOut() * aVoltage;
            // Check against voltage to check when hatch mixing
            if (aFirstVoltageFound == -1) {
                aFirstVoltageFound = aVoltage;
            } else {
                if (aFirstVoltageFound != aVoltage) {
                    aFoundMixedDynamos = true;
                }
            }
            totalOutput += aTotal;
        }
        for (MTEHatch aDynamo : validMTEList(mExoticDynamoHatches)) {
            long aVoltage = aDynamo.maxEUOutput();
            long aTotal = aDynamo.maxAmperesOut() * aVoltage;
            // Check against voltage to check when hatch mixing
            if (aFirstVoltageFound == -1) {
                aFirstVoltageFound = aVoltage;
            } else {
                if (aFirstVoltageFound != aVoltage) {
                    aFoundMixedDynamos = true;
                }
            }
            totalOutput += aTotal;
        }

        // if (totalOutput < aEU || (aFoundMixedDynamos && !aAllowMixedVoltageDynamos)) {
        // explodeMultiblock();
        // return false;
        // }

        long leftToInject;
        long aVoltage;
        int aAmpsToInject;
        int aRemainder;
        int ampsOnCurrentHatch;
        for (MTEHatch aDynamo : validMTEList(mDynamoHatches)) {
            leftToInject = aEU - injected;
            aVoltage = aDynamo.maxEUOutput();
            aAmpsToInject = (int) (leftToInject / aVoltage);
            aRemainder = (int) (leftToInject - (aAmpsToInject * aVoltage));
            ampsOnCurrentHatch = (int) Math.min(aDynamo.maxAmperesOut(), aAmpsToInject);
            for (int i = 0; i < ampsOnCurrentHatch; i++) {
                aDynamo.getBaseMetaTileEntity()
                    .increaseStoredEnergyUnits(aVoltage, false);
            }
            injected += aVoltage * ampsOnCurrentHatch;
            if (aRemainder > 0 && ampsOnCurrentHatch < aDynamo.maxAmperesOut()) {
                aDynamo.getBaseMetaTileEntity()
                    .increaseStoredEnergyUnits(aRemainder, false);
                injected += aRemainder;
            }
        }
        for (MTEHatch aDynamo : validMTEList(mExoticDynamoHatches)) {
            leftToInject = aEU - injected;
            aVoltage = aDynamo.maxEUOutput();
            aAmpsToInject = (int) (leftToInject / aVoltage);
            aRemainder = (int) (leftToInject - (aAmpsToInject * aVoltage));
            ampsOnCurrentHatch = (int) Math.min(aDynamo.maxAmperesOut(), aAmpsToInject);
            for (int i = 0; i < ampsOnCurrentHatch; i++) {
                aDynamo.getBaseMetaTileEntity()
                    .increaseStoredEnergyUnits(aVoltage, false);
            }
            injected += aVoltage * ampsOnCurrentHatch;
            if (aRemainder > 0 && ampsOnCurrentHatch < aDynamo.maxAmperesOut()) {
                aDynamo.getBaseMetaTileEntity()
                    .increaseStoredEnergyUnits(aRemainder, false);
                injected += aRemainder;
            }
        }
        return injected > 0;
    }

    @Override
    public boolean isCorrectMachinePart(ItemStack aStack) {
        return true;
    }

    /**
     * No more machine error
     */
    @Override
    public boolean doRandomMaintenanceDamage() {
        return true;
    }

    /**
     * No more machine error
     */
    @Override
    public void checkMaintenance() {}

    /**
     * No more machine error
     */
    @Override
    public boolean getDefaultHasMaintenanceChecks() {
        return false;
    }

    /**
     * No more machine error
     */
    @Override
    public final boolean shouldCheckMaintenance() {
        return false;
    }

    /**
     * Gets the maximum Efficiency that spare Part can get (0 - 10000)
     *
     * @param aStack
     */
    @Override
    public int getMaxEfficiency(ItemStack aStack) {
        return 10000;
    }

    /**
     * Gets the damage to the ItemStack, usually 0 or 1.
     *
     * @param aStack
     */
    @Override
    public int getDamageToComponent(ItemStack aStack) {
        return 0;
    }

    /**
     * no longer afraid of rain
     */
    @Override
    public boolean willExplodeInRain() {
        return false;
    }

    @Override
    public boolean supportsVoidProtection() {
        return true;
    }

    @Override
    public boolean supportsInputSeparation() {
        return true;
    }

    @Override
    public boolean supportsBatchMode() {
        return true;
    }

    @Override
    public boolean getDefaultBatchMode() {
        if (!supportsBatchMode()) {
            return false;
        }
        return TstConfig.machine(Settings.class).defaultBatchMode;
    }

    @Override
    public boolean supportsSingleRecipeLocking() {
        return true;
    }

    @Override
    public int getRecipeCatalystPriority() {
        return -1;
    }

    // endregion

    // region Machine Mode

    @Override
    public void onScrewdriverRightClick(ForgeDirection side, EntityPlayer aPlayer, float aX, float aY, float aZ,
        ItemStack tool) {
        if (getBaseMetaTileEntity().isServerSide()) {
            if (supportsMachineModeSwitch()) {
                int next = nextMachineMode();
                if (next == machineMode) return;
                setMachineMode(next);
                GTUtility.sendChatTrans(aPlayer, getMachineModeName());
            } else {
                super.onScrewdriverRightClick(side, aPlayer, aX, aY, aZ, tool);
            }
        }
    }

    public boolean showModeInWaila() {
        return supportsMachineModeSwitch();
    }

    @Override
    public void getWailaNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x, int y,
        int z) {
        super.getWailaNBTData(player, tile, tag, world, x, y, z);
        if (isMEOutputEnabled()) {
            tag.setInteger(WAILA_ME_ITEM_LENGTH, meOutputQueue.size());
            tag.setInteger(WAILA_ME_FLUID_LENGTH, meFluidOutputQueue.size());

            int itemCount = Math.min(3, meOutputQueue.size());
            for (int i = 0; i < itemCount; i++) {
                ItemStackLong output = meOutputQueue.get(i);
                tag.setString(WAILA_ME_ITEM_ICON + i, TTRenderStack.create(output.itemStack(), true));
                tag.setString(
                    WAILA_ME_ITEM_NAME + i,
                    output.itemStack()
                        .getDisplayName());
                tag.setLong(WAILA_ME_ITEM_COUNT + i, output.stackSize());
            }

            int fluidCount = Math.min(3 - itemCount, meFluidOutputQueue.size());
            for (int i = 0; i < fluidCount; i++) {
                FluidStackLong output = meFluidOutputQueue.get(i);
                tag.setString(
                    WAILA_ME_FLUID_ICON + i,
                    TTRenderStack.create(GTUtility.getFluidDisplayStack(output.fluidStack(), false), true));
                tag.setString(
                    WAILA_ME_FLUID_NAME + i,
                    output.fluidStack()
                        .getLocalizedName());
                tag.setLong(WAILA_ME_FLUID_COUNT + i, output.amount());
            }
        }
        if (showModeInWaila()) {
            tag.setInteger("modeTST", machineMode);
        }
    }

    @Override
    public void getWailaBody(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        super.getWailaBody(itemStack, currentTip, accessor, config);
        final NBTTagCompound tag = accessor.getNBTData();
        if (tag.hasKey(WAILA_ME_ITEM_LENGTH) && tag.getBoolean("isActive")) {
            int itemCount = tag.getInteger(WAILA_ME_ITEM_LENGTH);
            int fluidCount = tag.getInteger(WAILA_ME_FLUID_LENGTH);
            int totalOutputs = itemCount + fluidCount;
            if (totalOutputs > 0) {
                List<String> outputInfo = new ArrayList<>();
                outputInfo.add(StatCollector.translateToLocal("GT5U.waila.producing"));
                if (tag.getBoolean("isLockedToRecipe")) {
                    outputInfo.add(StatCollector.translateToLocal("GT5U.waila.multiblock.status.locked_recipe"));
                }
                int displayedItems = Math.min(3, itemCount);
                for (int i = 0; i < displayedItems; i++) {
                    outputInfo.add(
                        "  " + tag.getString(WAILA_ME_ITEM_ICON + i)
                            + EnumChatFormatting.AQUA
                            + tag.getString(WAILA_ME_ITEM_NAME + i)
                            + EnumChatFormatting.RESET
                            + " x "
                            + EnumChatFormatting.GOLD
                            + formatNumber(tag.getLong(WAILA_ME_ITEM_COUNT + i)));
                }
                int displayedFluids = Math.min(3 - displayedItems, fluidCount);
                for (int i = 0; i < displayedFluids; i++) {
                    outputInfo.add(
                        "  " + tag.getString(WAILA_ME_FLUID_ICON + i)
                            + EnumChatFormatting.AQUA
                            + tag.getString(WAILA_ME_FLUID_NAME + i)
                            + EnumChatFormatting.RESET
                            + " x "
                            + EnumChatFormatting.GOLD
                            + formatNumber(tag.getLong(WAILA_ME_FLUID_COUNT + i))
                            + "L");
                }
                if (totalOutputs > 3) {
                    outputInfo.add(
                        StatCollector
                            .translateToLocalFormatted("GT5U.waila.producing.andmore", formatNumber(totalOutputs - 3)));
                }
                String progress = GTWaila.getMachineProgressString(
                    true,
                    tag.getBoolean("isAllowedToWork"),
                    tag.getInteger("maxProgress"),
                    tag.getInteger("progress"));
                int index = currentTip.lastIndexOf(progress);
                currentTip.addAll(index < 0 ? currentTip.size() : index, outputInfo);
            }
        }
        if (tag.hasKey("modeTST")) {
            // Waila updates independently of the GUI; sync the mode before resolving its localized name.
            machineMode = tag.getInteger("modeTST");
            currentTip.add(EnumChatFormatting.YELLOW +
            // #tr tst.shared.machine_info.running_mode
            // # Running Mode :
            // #zh_CN 运行模式 :
                StatCollector.translateToLocal("tst.shared.machine_info.running_mode")
                + " "
                + EnumChatFormatting.WHITE
                + getMachineModeName()
                + EnumChatFormatting.RESET);
        }
    }

    public long getAllDynamoBuffer() {
        long buffer = 0;
        for (MTEHatch tHatch : validMTEList(mDynamoHatches)) {
            buffer += tHatch.getEUVar();
        }
        return buffer;
    }

    public long getAllMaxDynamoBuffer() {
        long buffer = 0;
        for (MTEHatch tHatch : validMTEList(mDynamoHatches)) {
            buffer += tHatch.maxEUStore();
        }
        return buffer;
    }

    public long getDynamoAmperage() {
        long dynamoAmperage = 0;
        for (MTEHatch tHatch : validMTEList(mDynamoHatches)) {
            dynamoAmperage += tHatch.getBaseMetaTileEntity()
                .getOutputAmperage();
        }
        return dynamoAmperage;
    }

    public boolean setDynamoTier(int tier, boolean onlyThisTier) {
        if (onlyThisTier) {
            return mDynamoHatches.stream()
                .allMatch(dynamo -> dynamo.getTierForStructure() == tier);
        }
        return mDynamoHatches.stream()
            .allMatch(dynamo -> dynamo.getTierForStructure() <= tier);
    }

    public boolean checkMixedDynamo() {
        long firstVoltage = -1;
        for (MTEHatchDynamo tHatch : validMTEList(mDynamoHatches)) {
            long aVoltage = tHatch.maxEUOutput();
            if (firstVoltage == -1) {
                firstVoltage = aVoltage;
            } else {
                if (firstVoltage != aVoltage) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean checkCountDynamo(int countAvaliableDynamo) {
        int count = 0;
        for (MTEHatchDynamo tHatch : validMTEList(mDynamoHatches)) {
            count++;
            if (count > countAvaliableDynamo) {
                return false;
            }
        }
        return true;
    }

    public long getTierDynamo() {
        if (!checkMixedDynamo()) {
            return mDynamoHatches.stream()
                .mapToLong(MTEHatchDynamo::maxEUOutput)
                .distinct()
                .reduce((a, b) -> 0)
                .orElse(0);
        }
        return 0;
    }

    // endregion

    // endregion

    // region UI

    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        if (supportsMachineModeSwitch()) {
            return new TST_Gui<>((T) this).withMachineModeIcons(getMachineModeIcons());
        } else {
            return new TST_Gui<>((T) this);
        }

    }

    @Override
    public boolean supportsMachineModeSwitch() {
        return totalMachineMode() > 1;
    }

    public UITexture[] getMachineModeIcons() {
        return NO_MODE_ICONS;
    }

    /** Restrict the GUI and screwdriver without changing the mode IDs saved in NBT. */
    public interface ModeFilter {

        int totalMachineMode();

        boolean isMachineModeAvailable(int mode);

        default List<Integer> getAvailableMachineModes() {
            List<Integer> modes = new ArrayList<>(totalMachineMode());
            for (int mode = 0; mode < totalMachineMode(); mode++) {
                if (isMachineModeAvailable(mode)) modes.add(mode);
            }
            return modes;
        }
    }

    /** Icons follow the saved mode indices. A machine without icons has one mode. */
    public int totalMachineMode() {
        return Math.max(1, getMachineModeIcons().length);
    }

    @Override
    public void setMachineMode(int index) {
        if (this instanceof ModeFilter filter) {
            if (index < 0 || index >= totalMachineMode()) return;
            // The client may receive the selected mode before the list of unlocked modes.
            IGregTechTileEntity base = getBaseMetaTileEntity();
            if ((base == null || base.isServerSide()) && !filter.isMachineModeAvailable(index)) return;
        }
        super.setMachineMode(index);
    }

    @Override
    protected void onStructureCheckFinished(IGregTechTileEntity base) {
        super.onStructureCheckFinished(base);
        if (mMachine) resetUnsupportedMode();
    }

    protected void resetUnsupportedMode() {
        if (this instanceof ModeFilter filter
            && (machineMode < 0 || machineMode >= totalMachineMode() || !filter.isMachineModeAvailable(machineMode))) {
            // Keep the previous selection when switching is temporarily disabled.
            int next = nextMachineMode();
            if (next != machineMode) setMachineMode(next);
        }
    }

    @Override
    public String getMachineModeName() {
        if (machineText == null || totalMachineMode() <= 1) return super.getMachineModeName();
        return machineText.modeName(machineMode);
    }

    @Override
    public int nextMachineMode() {
        if (this instanceof ModeFilter filter) {
            List<Integer> modes = filter.getAvailableMachineModes();
            if (modes.isEmpty()) return machineMode;
            return modes.get((modes.indexOf(machineMode) + 1) % modes.size());
        }
        if ((machineMode + 1) >= totalMachineMode()) {
            return 0;
        }
        return machineMode + 1;
    }

    // endregion

}
