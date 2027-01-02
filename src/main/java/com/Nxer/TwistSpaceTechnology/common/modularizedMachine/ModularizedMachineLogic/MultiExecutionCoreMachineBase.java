package com.Nxer.TwistSpaceTechnology.common.modularizedMachine.ModularizedMachineLogic;

import static gregtech.api.util.GTUtility.filterValidMTEs;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.annotation.Nonnull;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.ITSTSegmentedFluidInput;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.ITSTSegmentedItemInput;
import com.Nxer.TwistSpaceTechnology.common.misc.CheckRecipeResults.CheckRecipeResults;
import com.Nxer.TwistSpaceTechnology.common.misc.OverclockType;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.ExecutionCores.AdvExecutionCore;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.ExecutionCores.ExecutionCore;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.ExecutionCores.ExecutionCoreOutputBuffer;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.ExecutionCores.IExecutionCore;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.ExecutionCores.PerfectExecutionCore;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.IModularHatch;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;

import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatchInput;
import gregtech.api.metatileentity.implementations.MTEHatchInputBus;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTUtility;
import gregtech.api.util.OverclockCalculator;
import gregtech.api.util.shutdown.ShutDownReason;
import gregtech.api.util.shutdown.ShutDownReasonRegistry;
import gregtech.common.tileentities.machines.IRecipeProcessingAwareHatch;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;

/**
 * The base class of GregTech machine which can use multi Execution Cores to handle multi recipe at same time.
 */
public abstract class MultiExecutionCoreMachineBase<T extends MultiExecutionCoreMachineBase<T>>
    extends ModularizedMachineBase<T> implements IModularizedMachine.ISupportExecutionCore, IExecutionCore {

    protected MultiExecutionCoreMachineBase(int id, MachineText text) {
        super(id, text);
    }

    protected MultiExecutionCoreMachineBase(String name, MachineText text) {
        super(name, text);
    }

    public MultiExecutionCoreMachineBase(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
    }

    public MultiExecutionCoreMachineBase(String aName) {
        super(aName);
    }

    // region Modular and preparing

    /**
     * A collector contains all perfect execution cores.
     */
    protected final Collection<PerfectExecutionCore> perfectExecutionCores = new ArrayList<>();

    /**
     * A collector contains all advanced execution cores.
     */
    protected final Collection<AdvExecutionCore> advExecutionCores = new ArrayList<>();

    /**
     * A collector contains all normal execution cores.
     */
    protected final Collection<ExecutionCore> executionCores = new ArrayList<>();

    /**
     * A collector contains all storage input buses and hatches (ME) to conveniently handle ME network.
     */
    protected final Collection<IRecipeProcessingAwareHatch> MEInputHatches = new ArrayList<>();

    /**
     * Moved from Utils.
     */
    private static <T extends Collection<?>> T filterValidMTE(T metaTileEntities) {
        metaTileEntities.removeIf(o -> {
            if (o == null) {
                return true;
            }
            if (o instanceof MetaTileEntity mte) {
                return !mte.isValid();
            }
            return false;
        });
        return metaTileEntities;
    }

    @Override
    public void resetModularHatchCollections() {
        super.resetModularHatchCollections();
        perfectExecutionCores.clear();
        advExecutionCores.clear();
        executionCores.clear();
        MEInputHatches.clear();
    }

    /**
     * Quickly process by using local collectors to get ME input hatches.
     */
    @Override
    public void startRecipeProcessing() {
        startedRecipeProcessing = true;
        if (MEInputHatches.isEmpty()) return;
        for (IRecipeProcessingAwareHatch hatch : filterValidMTE(MEInputHatches)) {
            hatch.startRecipeProcessing();
            // This fast path skips GTCM's start method, so mark TST segmented inputs here.
            if (hatch instanceof ITSTSegmentedItemInput segmentedInput) segmentedInput.setTSTSegmentedInputMode();
            if (hatch instanceof ITSTSegmentedFluidInput segmentedInput) segmentedInput.setTSTSegmentedInputMode();
        }
    }

    /**
     * Quickly process by using local collectors to get ME input hatches.
     */
    @Override
    public void endRecipeProcessing() {
        startedRecipeProcessing = false;
        if (MEInputHatches.isEmpty()) return;
        for (IRecipeProcessingAwareHatch hatch : filterValidMTE(MEInputHatches)) {
            setResultIfFailure(hatch.endRecipeProcessing(this));
        }
    }

    @Override
    public void checkMachine(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack, List<StructureError> errors) {
        super.checkMachine(aBaseMetaTileEntity, aStack, errors);
        if (!errors.isEmpty()) return;

        // 2.5% for wire loss
        maxEutCanUse = (long) (0.975d * getMaxInputEu());

        // collect ME input hatches to easier flush
        for (MTEHatchInputBus hatch : filterValidMTEs(mInputBusses)) {
            if (hatch instanceof IRecipeProcessingAwareHatch aware) {
                MEInputHatches.add(aware);
            }
        }
        for (MTEHatchInput hatch : filterValidMTEs(mInputHatches)) {
            if (hatch instanceof IRecipeProcessingAwareHatch aware) {
                MEInputHatches.add(aware);
            }
        }

        // collect execution core module hatches and setup
        Collection<IModularHatch> allExecutionCores = modularHatches.get(ModularHatchTypes.EXECUTION_CORE);
        if (allExecutionCores != null && !allExecutionCores.isEmpty()) {
            for (IModularHatch hatch : allExecutionCores) {
                if (hatch == null) continue;
                if (hatch instanceof PerfectExecutionCore perfectExecutionCore) {
                    perfectExecutionCores.add(perfectExecutionCore);
                    perfectExecutionCore.setup(this);
                } else if (hatch instanceof AdvExecutionCore advExecutionCore) {
                    advExecutionCores.add(advExecutionCore);
                    advExecutionCore.setup(this);
                } else if (hatch instanceof ExecutionCore executionCore) {
                    executionCores.add(executionCore);
                    executionCore.setup(this);
                }
            }
        }

    }

    @Override
    public Collection<IExecutionCore> getIdleNormalExecutionCores() {
        Collection<IExecutionCore> cores = new ArrayList<>();
        for (ExecutionCore executionCore : executionCores) {
            if (executionCore != null && executionCore.isIdle()) {
                cores.add(executionCore);
            }
        }
        return cores;
    }

    @Override
    public Collection<IExecutionCore> getIdleAdvancedExecutionCores() {
        Collection<IExecutionCore> cores = new ArrayList<>();
        for (AdvExecutionCore executionCore : advExecutionCores) {
            if (executionCore != null && executionCore.isIdle()) {
                cores.add(executionCore);
            }
        }
        return cores;
    }

    @Override
    public Collection<IExecutionCore> getIdlePerfectExecutionCores() {
        Collection<IExecutionCore> cores = new ArrayList<>();
        for (PerfectExecutionCore executionCore : perfectExecutionCores) {
            if (executionCore != null && executionCore.isIdle()) {
                cores.add(executionCore);
            }
        }
        return cores;
    }

    @Override
    public Collection<IExecutionCore> getAllWorkingExecutionCoresToBoost() {
        Collection<IExecutionCore> cores = new ArrayList<>();
        if (this.isWorking()) {
            cores.add(this);
        }
        for (ExecutionCore executionCore : executionCores) {
            if (executionCore.isWorking()) {
                cores.add(executionCore);
            }
        }
        for (AdvExecutionCore executionCore : advExecutionCores) {
            if (executionCore.isWorking()) {
                cores.add(executionCore);
            }
        }
        return cores;
    }

    @Override
    public int getParallelOfEveryNormalExecutionCore() {
        if (executionCores.isEmpty()) return getMaxParallelRecipes();
        int coreAmount = executionCores.size() + 1;
        int totalParallel = getMaxParallelRecipes();
        if (coreAmount >= totalParallel) return 1;
        return 1 + totalParallel / coreAmount;
    }

    @Override
    public IModularizedMachine.ISupportExecutionCore getMainMachine() {
        return this;
    }

    // endregion

    // region Of an Execution core

    protected final ExecutionCoreOutputBuffer outputBuffer = new ExecutionCoreOutputBuffer();
    protected int eMaxProgressingTime;
    protected int eProgressedTime;
    protected int eBoostedTime;
    protected long eEut;

    @Override
    public ExecutionCoreOutputBuffer getOutputBuffer() {
        return outputBuffer;
    }

    @Override
    public long getEut() {
        return eEut;
    }

    @Override
    public void onPreTick(IGregTechTileEntity aBaseMetaTileEntity, long aTick) {
        super.onPreTick(aBaseMetaTileEntity, aTick);

        if (aBaseMetaTileEntity.isServerSide()) {

            runExecutionCoreTick(aBaseMetaTileEntity, aTick);

            if (aBaseMetaTileEntity.isAllowedToWork() && needToCheckRecipe) doCheckRecipeForExecutionCores();

        }
    }

    public void runExecutionCoreTick(IGregTechTileEntity aBaseMetaTileEntity, long aTick) {
        if (!aBaseMetaTileEntity.isServerSide()) return;
        if (eMaxProgressingTime > 0) {
            if (eProgressedTime < eMaxProgressingTime) {
                eProgressedTime++;
            } else {
                // output and finish this work
                outputBuffer.mergeInto(this);

                if (useMainMachinePower()) {
                    if (!this.tryDecreaseUsedEut(eEut)) {
                        TwistSpaceTechnology.LOG.info(
                            "ERROR: Execution core try decrease used EU/t failed at x" + aBaseMetaTileEntity.getXCoord()
                                + " y"
                                + aBaseMetaTileEntity.getYCoord()
                                + " z"
                                + aBaseMetaTileEntity.getZCoord());
                    }
                }

                eMaxProgressingTime = 0;
                eProgressedTime = 0;
                eBoostedTime = 0;
                eEut = 0;

                this.forceCheckProcessing();

            }
        }
    }

    @Override
    public IExecutionCore boostTick(int tick) {
        eProgressedTime += tick;
        eBoostedTime += tick;
        return this;
    }

    @Override
    public int getNeedProgressingTime() {
        return eMaxProgressingTime - eProgressedTime;
    }

    @Override
    public boolean done() {
        // do nothing
        return true;
    }

    @Override
    public boolean useMainMachinePower() {
        return true;
    }

    // region waila

    public void processWailaBody(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {

        final NBTTagCompound tag = accessor.getNBTData();

        if (tag.getBoolean("isActive")) {
            currentTip.add(EnumChatFormatting.AQUA +
            // #tr tst.modular.shared.waila.boost_power
            // # Power for boosting
            // #zh_CN 已用于加速的功率
                TSTUtils.tr("tst.modular.shared.waila.boost_power")
                + EnumChatFormatting.GRAY
                + " : "
                + tag.getLong("eutForBoostLastTick")
                + " EU/t");
        }

        int maxProgressingTime = tag.getInteger("maxProgressingTime");
        if (maxProgressingTime > 0) {
            // spotless:off
            currentTip.add(
                // #tr tst.modular.shared.waila.basic_max_progressing_time
                // # Total basic max progressing time
                // #zh_CN 配方总基础耗时
                TSTUtils.tr("tst.modular.shared.waila.basic_max_progressing_time") + " : "
                    + maxProgressingTime + " tick ("
                    + (maxProgressingTime / 20) + "s)");
            int progressedTime = tag.getInteger("progressedTime");
            currentTip.add(
                // #tr tst.modular.shared.waila.progressed_time
                // # Progressed time
                // #zh_CN 已执行时间
                TSTUtils.tr("tst.modular.shared.waila.progressed_time") + " : "
                    + progressedTime + " tick ("
                    + (progressedTime / 20) + "s)"
            );
            int boostedTime = tag.getInteger("boostedTime");
            currentTip.add(
                // #tr tst.modular.shared.waila.boosted_time
                // # Boosted time
                // #zh_CN 已加速时间
                TSTUtils.tr("tst.modular.shared.waila.boosted_time") + " : "
                    + boostedTime + " tick ("
                    + (boostedTime / 20) + "s)"
            );
            currentTip.add(
                // #tr tst.modular.shared.waila.basic_power_consumption
                // # Basic power consumption
                // #zh_CN 基础功率
                TSTUtils.tr("tst.modular.shared.waila.basic_power_consumption") + " : "
                    + tag.getLong("usingEut") + " EU/t"
            );
        } else {
            // #tr tst.modular.shared.waila.execution_core_idle
            // # This {\WHITE}Execution Core{\GRAY} is idle.
            // #zh_CN 此{\WHITE}执行核心{\GRAY}处于空闲状态
            currentTip.add(TSTUtils.tr("tst.modular.shared.waila.execution_core_idle"));
        }
        // spotless:on
    }

    @Override
    public void getWailaBody(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        super.getWailaBody(itemStack, currentTip, accessor, config);

        processWailaBody(itemStack, currentTip, accessor, config);

    }

    @Override
    public void getWailaNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x, int y,
        int z) {
        super.getWailaNBTData(player, tile, tag, world, x, y, z);
        final IGregTechTileEntity tileEntity = getBaseMetaTileEntity();
        if (tileEntity != null) {
            tag.setInteger("maxProgressingTime", eMaxProgressingTime);
            if (eMaxProgressingTime > 0) {
                tag.setInteger("outputItemStackAmount", outputBuffer.getItemOutputCount());
                tag.setInteger("outputFluidStackAmount", outputBuffer.getFluidOutputCount());
                tag.setInteger("progressedTime", eProgressedTime);
                tag.setInteger("boostedTime", eBoostedTime);
                tag.setLong("usingEut", eEut);
                tag.setLong("eutForBoostLastTick", eutForBoostLastTick);
            }
        }
    }
    // endregion

    @Override
    public boolean setup(ISupportExecutionCore mainMachine) {
        return true;
    }

    @Override
    public void reset() {
        outputBuffer.clear();
        eMaxProgressingTime = 0;
        eProgressedTime = 0;
        eBoostedTime = 0;
        eEut = 0;
    }

    @Override
    public void shutDown() {
        outputBuffer.clear();
        eMaxProgressingTime = 0;
        eProgressedTime = 0;
        eBoostedTime = 0;
        eEut = 0;
    }

    @Override
    public boolean isIdle() {
        return this.eMaxProgressingTime < 1;
    }

    @Override
    public boolean isWorking() {
        return this.eMaxProgressingTime > 0;
    }

    @Override
    public IExecutionCore setMaxProgressingTime(int maxProgressingTime) {
        this.eMaxProgressingTime = maxProgressingTime;
        return this;
    }

    @Override
    public IExecutionCore setEut(long eut) {
        this.eEut = eut;
        return this;
    }

    // endregion

    // region Logic

    protected static final int[] progressingTick = { 1, 5, 10, 20, 32, 64, 128, 192, 256, 512 };
    protected byte progressingTickIndex = 5;
    protected boolean startedRecipeProcessing = false;
    protected boolean needToCheckRecipe = true;
    protected long maxEutCanUse = 0;
    protected long eutForBoostLastTick = 0;
    protected boolean isNoOverclockCalculator = false;
    protected CheckRecipeResult lastCheck = CheckRecipeResultRegistry.NO_RECIPE;

    protected abstract OverclockType getOverclockType();

    protected int getBaseProgressingTick() {
        return progressingTick[progressingTickIndex];
    }

    @Override
    public boolean onWireCutterRightClick(ForgeDirection side, ForgeDirection wrenchingSide, EntityPlayer aPlayer,
        float aX, float aY, float aZ, ItemStack aTool) {
        if (getBaseMetaTileEntity().isServerSide()) {
            this.progressingTickIndex = (byte) ((this.progressingTickIndex + 1) % 10);
            // #tr tst.machine.MultiExecutionCoreMachineBase.message.progressing_tick_index
            // # The base run cycle time is set to{\SPACE}
            // #zh_CN 基础运行循环时间设置为{\SPACE}
            GTUtility.sendChatTrans(
                aPlayer,
                StatCollector
                    .translateToLocal("tst.machine.MultiExecutionCoreMachineBase.message.progressing_tick_index")
                    + getBaseProgressingTick()
                    + " tick");

            return true;
        }
        return false;
    }

    @Override
    public String[] getInfoData() {
        String[] origin = super.getInfoData();
        String[] ret = new String[origin.length + 1];
        System.arraycopy(origin, 0, ret, 0, origin.length);

        ret[origin.length] = getOverclockType().getDescription();

        return ret;
    }

    public boolean tryUseEut(long eut) {
        long canUse = getEutCanUse();
        if (canUse >= eut) {
            lEUt -= eut;
            return true;
        }
        return false;
    }

    public boolean tryDecreaseUsedEut(long eut) {
        if ((-lEUt) >= eut) {
            lEUt += eut;
            return true;
        }
        return false;
    }

    @Override
    public boolean onRunningTick(ItemStack aStack) {

        // TODO boost execution core progressing
        long eutForBoostLastTick = boostExecutionCoreProcessing();

        // EU costing
        if (this.lEUt < 0) {
            if (!drainEnergyInput(getActualEnergyUsage())) {
                shutDownAllExecutionCore();
                stopMachine(ShutDownReasonRegistry.POWER_LOSS);
                return false;
            }
        }

        tryDecreaseUsedEut(eutForBoostLastTick);
        return true;
    }

    @Override
    public void stopMachine(@NotNull ShutDownReason reason) {
        eutForBoostLastTick = 0;
        super.stopMachine(reason);
    }

    /**
     * Use idle EUt to boost execution cores working.
     *
     * @return The value of EUt used for boosting.
     */
    protected long boostExecutionCoreProcessing() {

        eutForBoostLastTick = 0;
        Collection<IExecutionCore> workingCores = getAllWorkingExecutionCoresToBoost();
        if (workingCores.isEmpty()) {
            return 0;
        }

        int workingCoreWaitBoostAmount = workingCores.size();
        long maxEUtCanUse = getEutCanUse();
        if (maxEUtCanUse < workingCoreWaitBoostAmount) return 0;

        boolean perfectOverclock = getOverclockType().isPerfectOverclock();

        for (IExecutionCore executionCore : workingCores) {
            long maxAverageEUtCanUse = maxEUtCanUse / workingCoreWaitBoostAmount;
            workingCoreWaitBoostAmount--;
            int maxTickCanBoost = executionCore.getNeedProgressingTime();
            if (maxTickCanBoost < 1) continue;

            long thisCoreEUt = executionCore.getEut();
            long thisCoreUsed = 0;

            // Zero (or negative) EUt cores cannot be boosted: extra multiplier would divide by zero.
            if (thisCoreEUt < 1) continue;

            long eutExtraMultiplier = maxAverageEUtCanUse / thisCoreEUt;

            int boostedTick;
            if (perfectOverclock) {
                if (eutExtraMultiplier > maxTickCanBoost) {
                    boostedTick = maxTickCanBoost;
                } else {
                    boostedTick = (int) eutExtraMultiplier;
                }
                thisCoreUsed = boostedTick * thisCoreEUt;

            } else {
                long eutMultiplier = eutExtraMultiplier + 1;
                int canOverclockTimes = (int) Math
                    .min(Math.log(eutMultiplier) / TSTUtils.LOG4, Math.log(maxTickCanBoost) / TSTUtils.LOG2);
                boostedTick = (int) Math.pow(2, canOverclockTimes) - 1;
                thisCoreUsed = (long) ((Math.pow(4, canOverclockTimes) - 1) * thisCoreEUt);
            }

            maxEUtCanUse -= thisCoreUsed;
            eutForBoostLastTick += thisCoreUsed;
            tryUseEut(thisCoreUsed);
            executionCore.boostTick(boostedTick);
        }

        return eutForBoostLastTick;
    }

    protected void shutDownAllExecutionCore() {
        this.shutDown();
        for (IExecutionCore executionCore : executionCores) {
            executionCore.shutDown();
        }
        for (IExecutionCore executionCore : advExecutionCores) {
            executionCore.shutDown();
        }
    }

    protected void resetAllExecutionCore() {
        this.reset();
        for (IExecutionCore executionCore : executionCores) {
            executionCore.reset();
        }
        for (IExecutionCore executionCore : advExecutionCores) {
            executionCore.reset();
        }
        for (IExecutionCore executionCore : perfectExecutionCores) {
            executionCore.reset();
        }
        resetModularHatchCollections();
    }

    @Override
    public void onBlockDestroyed() {
        resetAllExecutionCore();
        super.onBlockDestroyed();
    }

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);
        aNBT.setByte("progressingTickIndex", progressingTickIndex);
        aNBT.setBoolean("startedRecipeProcessing", startedRecipeProcessing);
        aNBT.setLong("maxEutCanUse", maxEutCanUse);
        aNBT.setLong("eutForBoostLastTick", eutForBoostLastTick);
        aNBT.setBoolean("isNoOverclockCalculator", isNoOverclockCalculator);
        aNBT.setInteger("eMaxProgressingTime", eMaxProgressingTime);
        aNBT.setInteger("eProgressedTime", eProgressedTime);
        aNBT.setInteger("eBoostedTime", eBoostedTime);
        aNBT.setLong("eEut", eEut);
        outputBuffer.saveNBTData(aNBT);
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);
        progressingTickIndex = aNBT.getByte("progressingTickIndex");
        startedRecipeProcessing = aNBT.getBoolean("startedRecipeProcessing");
        maxEutCanUse = aNBT.getLong("maxEutCanUse");
        eutForBoostLastTick = aNBT.getLong("eutForBoostLastTick");
        isNoOverclockCalculator = aNBT.getBoolean("isNoOverclockCalculator");
        eMaxProgressingTime = aNBT.getInteger("eMaxProgressingTime");
        eProgressedTime = aNBT.getInteger("eProgressedTime");
        eBoostedTime = aNBT.getInteger("eBoostedTime");
        eEut = aNBT.getLong("eEut");
        outputBuffer.loadNBTData(aNBT, "eOutput");
    }

    public long getEutCanUse() {
        return maxEutCanUse + lEUt;
    }

    public long getEutCanUse(int coreAmount) {
        return (maxEutCanUse + lEUt) / coreAmount;
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new MultiExecutionProcessingLogic() {

            @NotNull
            @Override
            public CheckRecipeResult process() {

                setEuModifier(getEuModifier());
                setSpeedBonus(getSpeedBonus());
                setOverclock(getOverclockType().timeReduction, getOverclockType().powerIncrease);
                return super.process();
            }

            @Nonnull
            @Override
            protected OverclockCalculator createOverclockCalculator(@Nonnull GTRecipe recipe) {
                if (isNoOverclockCalculator) {
                    return OverclockCalculator.ofNoOverclock(recipe);
                } else {
                    return super.createOverclockCalculator(recipe);
                }
            }

        };
    }

    @Override
    protected void setupProcessingLogic(ProcessingLogic logic) {
        super.setupProcessingLogic(logic);
        logic.setVoidProtection(false, false);
        logic.setRecipeLocking(this, false);
        logic.setMaxParallel(getParallelOfEveryNormalExecutionCore());
    }

    @Override
    protected void setProcessingLogicPower(ProcessingLogic logic) {
        logic.setAvailableVoltage(getEutCanUse());
        logic.setAvailableAmperage(1);
    }

    protected void setupProcessingLogicWirelessEU(ProcessingLogic logic) {
        setupProcessingLogic(logic);
        logic.setMaxParallel(Integer.MAX_VALUE);
    }

    @Override
    public @NotNull CheckRecipeResult checkProcessingMM() {
        doCheckRecipeForExecutionCores();

        mMaxProgresstime = getBaseProgressingTick();

        mEfficiency = 10000;
        mEfficiencyIncrease = 10000;
        updateSlots();
        return CheckRecipeResultRegistry.SUCCESSFUL;
    }

    @Override
    public void forceCheckProcessing() {
        needToCheckRecipe = true;
    }

    public void doCheckRecipeForExecutionCores() {
        needToCheckRecipe = false;
        if (checkProcessingForPerfectExecutionCore() == CheckRecipeResults.SetProcessingFailed) {
            disableWorking();
            this.setResultIfFailure(CheckRecipeResults.SetProcessingFailed);
            return;
        }
        if (checkProcessingForAdvancedExecutionCore() == CheckRecipeResults.SetProcessingFailed) {
            disableWorking();
            this.setResultIfFailure(CheckRecipeResults.SetProcessingFailed);
            return;
        }
        lastCheck = checkProcessingForNormalExecutionCore();
    }

    public @NotNull CheckRecipeResult checkProcessingForNormalExecutionCore() {
        Collection<IExecutionCore> idleExecutionCores = getIdleNormalExecutionCores();
        // main machine is also a normal execution core.
        if (this.isIdle()) idleExecutionCores.add(this);
        if (idleExecutionCores.isEmpty()) {
            return CheckRecipeResults.NoIdleExecutionCore;
        }

        // set overclock open
        this.isNoOverclockCalculator = false;
        setupProcessingLogic(processingLogic);
        int idleAmount = idleExecutionCores.size();
        boolean flag = false;
        for (IExecutionCore executionCore : idleExecutionCores) {
            processingLogic.setAvailableVoltage(getEutCanUse(idleAmount));
            idleAmount--;
            CheckRecipeResult result = checkExecutionCoreProcessing(executionCore);
            if (result == CheckRecipeResults.SetProcessingFailed) return result;
            if (!result.wasSuccessful()) {
                break;
            } else {
                flag = true;
            }
        }

        return flag ? CheckRecipeResultRegistry.SUCCESSFUL : CheckRecipeResultRegistry.NO_RECIPE;
    }

    /**
     * Use main machine power parameters to check recipe and setup advanced execution cores.
     * But the real power consumption is handled by advanced execution core internal.
     *
     * @return If there is a new processing has been set. Or some processing set failed.
     */
    public @NotNull CheckRecipeResult checkProcessingForAdvancedExecutionCore() {
        Collection<IExecutionCore> idleExecutionCores = getIdleAdvancedExecutionCores();
        if (idleExecutionCores.isEmpty()) {
            return CheckRecipeResults.NoIdleExecutionCore;
        }

        // set overclock open
        this.isNoOverclockCalculator = false;
        setupProcessingLogic(processingLogic);
        boolean flag = false;
        for (IExecutionCore executionCore : idleExecutionCores) {
            CheckRecipeResult result = checkExecutionCoreProcessing(executionCore);
            if (result == CheckRecipeResults.SetProcessingFailed) return result;
            if (!result.wasSuccessful()) {
                break;
            } else {
                flag = true;
            }
        }

        return flag ? CheckRecipeResultRegistry.SUCCESSFUL : CheckRecipeResultRegistry.NO_RECIPE;
    }

    /**
     * Make Perfect Execution Cores as a real Wireless EU net joining machine to find and process recipe.
     *
     * @return If there is a new processing has been set. Or some processing set failed.
     */
    public CheckRecipeResult checkProcessingForPerfectExecutionCore() {
        Collection<IExecutionCore> idleExecutionCores = getIdlePerfectExecutionCores();
        if (idleExecutionCores.isEmpty()) {
            return CheckRecipeResults.NoIdleExecutionCore;
        }

        // set overclock close
        this.isNoOverclockCalculator = true;
        setupProcessingLogicWirelessEU(processingLogic);
        // set wireless EU net mode to find recipe
        processingLogic.setAvailableVoltage(Long.MAX_VALUE);
        // flag to show has do a new recipe processing
        boolean flag = false;
        for (IExecutionCore executionCore : idleExecutionCores) {
            CheckRecipeResult result = checkExecutionCoreProcessing(executionCore);
            if (result == CheckRecipeResults.SetProcessingFailed) return result;
            if (!result.wasSuccessful()) {
                break;
            } else {
                flag = true;
            }
        }

        return flag ? CheckRecipeResultRegistry.SUCCESSFUL : CheckRecipeResultRegistry.NO_RECIPE;
    }

    /**
     * Others were all prepared enough, then check recipe for every execution core.
     *
     * @param executionCore Check recipe for this execution core.
     */
    protected CheckRecipeResult checkExecutionCoreProcessing(IExecutionCore executionCore) {
        if (!startedRecipeProcessing) startRecipeProcessing();
        CheckRecipeResult result = doCheckRecipe();
        if (result.wasSuccessful()) {
            // set basic parameters to execution core
            boolean success = executionCore.setProcessing(processingLogic);
            if (!success) {
                updateSlots();
                endRecipeProcessing();
                return CheckRecipeResults.SetProcessingFailed;
            }

            // set power parameters of this controller
            if (executionCore.useMainMachinePower()) {
                tryUseEut(processingLogic.getCalculatedEut());
            }
        }
        updateSlots();
        endRecipeProcessing();
        return result;
    }

    /**
     * Multi Execution Core Machine will all not support void protection.
     */
    @Override
    public boolean supportsVoidProtection() {
        return false;
    }

    @Override
    public boolean supportsSingleRecipeLocking() {
        return false;
    }

    // endregion

}
