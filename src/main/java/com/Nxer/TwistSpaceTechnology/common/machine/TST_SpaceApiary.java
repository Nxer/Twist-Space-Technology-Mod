package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_LuV;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.Structure.textColon;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit.Role.AUTHOR;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit.Role.MAINTAINER;
import static forestry.api.apiculture.BeeManager.beeRoot;
import static net.minecraft.util.StatCollector.translateToLocal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.rewrites.TST_ItemID;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineMessage;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit;
import com.gtnewhorizons.modularui.api.math.Alignment;
import com.gtnewhorizons.modularui.common.internal.network.NetworkUtils;
import com.gtnewhorizons.modularui.common.widget.DynamicPositionedColumn;
import com.gtnewhorizons.modularui.common.widget.FakeSyncWidget;
import com.gtnewhorizons.modularui.common.widget.SlotWidget;
import com.gtnewhorizons.modularui.common.widget.TextWidget;

import forestry.api.apiculture.EnumBeeType;
import forestry.api.apiculture.IAlleleBeeSpecies;
import forestry.api.apiculture.IBee;
import forestry.api.apiculture.IBeeGenome;
import forestry.api.apiculture.IBeeModifier;
import forestry.api.apiculture.IBeekeepingMode;
import forestry.apiculture.genetics.Bee;
import gregtech.api.enums.GTValues;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.util.GTUtility;
import gregtech.api.util.MultiblockTooltipBuilder;
import gtnhintergalactic.tile.multi.elevatormodules.TileEntityModuleBase;
import tectech.thing.metaTileEntity.multi.base.INameFunction;
import tectech.thing.metaTileEntity.multi.base.IStatusFunction;
import tectech.thing.metaTileEntity.multi.base.LedStatus;
import tectech.thing.metaTileEntity.multi.base.Parameters;

public abstract class TST_SpaceApiary extends TileEntityModuleBase implements TSTTooltipCredit {

    // #tr name
    // # Space Apiary
    // #zh_CN 太空蜂箱
    public static final String MACHINE_ID = "SpaceApiary";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        private static final int LIMIT = Integer.MAX_VALUE - 1;
        private static final String DNA_COST = "Liquid DNA per parallel per cycle (L) | 每轮每并行液态 DNA 用量（L）";

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final boolean enabled = enable(true);
        public final int cycleTicks = ticks("cycleTicks", 100, 1, LIMIT, "Processing time per cycle | 每轮处理时间");
        public final boolean consumeDna = bool("consumeDna", true, "Consume liquid DNA | 消耗液态 DNA");
        public final boolean showOutput = bool("showOutput", true, "Show output in the controller | 在控制器中显示产出");

        // #tr tier.1.name
        // # Space Apiray Module MK-I
        // #zh_CN 太空蜂箱模块 MK-I
        public final Tier mk1 = tier(1, 256, 100);

        // #tr tier.2.name
        // # Space Apiray Module MK-II
        // #zh_CN 太空蜂箱模块 MK-II
        public final Tier mk2 = tier(2, 4096, 25);

        // #tr tier.3.name
        // # Space Apiray Module MK-III
        // #zh_CN 太空蜂箱模块 MK-III
        public final Tier mk3 = tier(3, 32768, 5);

        // #tr tier.4.name
        // # Space Apiray Module MK-IV
        // #zh_CN 太空蜂箱模块 MK-IV
        public final Tier mk4 = tier(4, LIMIT, 1);

        private Tier tier(int number, int parallel, int dna) {
            String prefix = "tier" + number;
            String nameKey = tierSection(number);
            int max = parallel(prefix + "Parallel", parallel, LIMIT);
            int cost = integer(prefix + "Dna", dna, 1, LIMIT, DNA_COST);
            return new Tier(number, nameKey, max, cost);
        }

        public static final class Tier {

            public final int number;
            public final String nameKey;
            public final int parallel;
            public final int dna;

            private Tier(int number, String nameKey, int parallel, int dna) {
                this.number = number;
                this.nameKey = nameKey;
                this.parallel = parallel;
                this.dna = dna;
            }
        }
    }

    public enum Message implements MachineMessage {

        // #tr
        // # Progress
        // #zh_CN 进度
        PROGRESS
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    public static boolean isEnabled() {
        return settings().enabled;
    }

    // region Class Constructor
    public TST_SpaceApiary(int aID, String aName, String aNameRegional, int tTier, int tModuleTier, int tMinMotorTier,
        int bufferSizeMultiplier) {
        super(aID, aName, aNameRegional, tTier, tModuleTier, tMinMotorTier, bufferSizeMultiplier);
        registerTooltipCredits(AUTHOR, ID.KISARACHAN, MAINTAINER, ID.NXER);
    }

    public TST_SpaceApiary(String aName, int tTier, int tModuleTier, int tMinMotorTier, int bufferSizeMultiplier) {
        super(aName, tTier, tModuleTier, tMinMotorTier, bufferSizeMultiplier);
    }
    // endregion

    // region Processing Logic
    private static final INameFunction<TST_SpaceApiary> PARALLEL_SETTING_NAME = (base,
        p) -> translateToLocal("gt.blockmachines.multimachine.project.ig.pump.cfgi.2") + " " + (p.hatchId() / 2 + 1);

    // Parallels
    private static final IStatusFunction<TST_SpaceApiary> PARALLEL_STATUS = (base, p) -> LedStatus
        .fromLimitsInclusiveOuterBoundary(p.get(), 0, 1, 100, base.getMaxParallels());

    Parameters.Group.ParameterIn[] parallelSettings;

    private final Fluid liquddna = FluidRegistry.getFluid("liquiddna") != null ? FluidRegistry.getFluid("liquiddna")
        : FluidRegistry.getFluid("water");

    protected World world;
    protected float voltageTierExact;

    protected abstract Settings.Tier apiaryTier();

    final HashMap<TST_ItemID, Double> dropProgress = new HashMap<>();

    public double getVoltageTierExact() {
        return Math.log((double) GTValues.V[6] / 8d) / Math.log(4d) + 1e-8d;
    }

    @Override
    public void onFirstTick_EM(IGregTechTileEntity aBaseMetaTileEntity) {
        super.onFirstTick_EM(aBaseMetaTileEntity);
        if (aBaseMetaTileEntity.isServerSide()) {
            world = getBaseMetaTileEntity().getWorld();
            voltageTierExact = (float) getVoltageTierExact();
        }
    }

    @Override
    public @NotNull CheckRecipeResult checkProcessing_EM() {
        ItemStack controllerStack = getControllerSlot();
        if (controllerStack == null || beeRoot.getType(controllerStack) != EnumBeeType.QUEEN) {
            return CheckRecipeResultRegistry.NO_RECIPE;
        }

        var cfg = settings();
        int mParallel = getCurrentParallel();
        if (RECIPE_LuV * mParallel > getEUVar()) {
            return CheckRecipeResultRegistry.insufficientPower(RECIPE_LuV * mParallel);
        }

        if (cfg.consumeDna && !consumeLiquidDNA()) return CheckRecipeResultRegistry.NO_FUEL_FOUND;

        updateSlots();

        List<ItemStack> outputs = new ArrayList<>();
        TST_SpaceApiary.BeeSimulator beeSimulator = new TST_SpaceApiary.BeeSimulator(
            controllerStack,
            world,
            voltageTierExact);

        for (ItemStack outItems : beeSimulator.getDrops(this, 6400)) {
            if (outItems == null || outItems.stackSize < 1) continue;
            long amount = (long) outItems.stackSize * mParallel;
            if (amount <= Integer.MAX_VALUE) {
                outputs.add(GTUtility.copyAmountUnsafe((int) amount, outItems));
            } else {
                while (amount >= Integer.MAX_VALUE) {
                    outputs.add(GTUtility.copyAmountUnsafe(Integer.MAX_VALUE, outItems));
                    amount -= Integer.MAX_VALUE;
                }
                if (amount > 0) {
                    outputs.add(GTUtility.copyAmountUnsafe((int) amount, outItems));
                }
            }
        }

        this.lEUt = -RECIPE_LuV * mParallel;
        this.mEfficiency = 10000;
        this.mEfficiencyIncrease = 10000;
        this.mMaxProgresstime = cfg.cycleTicks;
        this.mOutputItems = outputs.toArray(new ItemStack[0]);

        return CheckRecipeResultRegistry.SUCCESSFUL;

    }

    private boolean consumeLiquidDNA() {
        if (getStoredFluids().isEmpty()) return false;
        int consumeAmount = getCurrentParallel() * apiaryTier().dna;
        for (FluidStack fluid : getStoredFluids()) {
            if (fluid.getFluid() == liquddna) {
                if (fluid.amount >= consumeAmount) {
                    fluid.amount -= consumeAmount;
                    return true;
                }
            }
        }
        return false;
    }

    protected int getCurrentParallel() {
        return Math.min((int) parallelSettings[0].get(), getMaxParallels());
    }

    protected int getMaxParallels() {
        return apiaryTier().parallel;
    }

    @Override
    protected void parametersInstantiation_EM() {
        super.parametersInstantiation_EM();
        parallelSettings = new Parameters.Group.ParameterIn[1];
        parallelSettings[0] = parametrization.getGroup(0, false)
            .makeInParameter(0, 1, PARALLEL_SETTING_NAME, PARALLEL_STATUS);
    }

    @Override
    protected void drawTexts(DynamicPositionedColumn screenElements, SlotWidget inventorySlot) {
        super.drawTexts(screenElements, inventorySlot);
        if (settings().showOutput) {
            screenElements.widget(
                TextWidget.dynamicString(this::generateRecipeInfo)
                    .setSynced(false)
                    .setDefaultColor(COLOR_TEXT_WHITE.get())
                    .setTextAlignment(Alignment.CenterLeft)
                    .setEnabled(widget -> mMachine && mOutputItems != null && mOutputItems.length > 0))
                .widget(new FakeSyncWidget.IntegerSyncer(() -> mProgresstime, val -> mProgresstime = val))
                .widget(new FakeSyncWidget.IntegerSyncer(() -> mMaxProgresstime, val -> mMaxProgresstime = val))
                .widget(
                    new FakeSyncWidget.ListSyncer<>(
                        () -> mOutputItems != null ? Arrays.asList(mOutputItems) : Collections.emptyList(),
                        val -> mOutputItems = val.toArray(new ItemStack[0]),
                        NetworkUtils::writeItemStack,
                        NetworkUtils::readItemStack));
        }
    }

    private String generateRecipeInfo() {
        StringBuilder ret = new StringBuilder(Message.PROGRESS.tr()).append(textColon)
            .append(String.format("%,.2f", (double) mProgresstime / 20))
            .append("s / ")
            .append(String.format("%,.2f", (double) mMaxProgresstime / 20))
            .append("s (")
            .append(String.format("%,.1f", (double) mProgresstime / mMaxProgresstime * 100))
            .append("%)\n");
        if (mOutputItems != null) {
            for (ItemStack outputItem : mOutputItems) {
                String ItemDisplayName = outputItem.getDisplayName();
                ret.append(" - ")
                    .append(ItemDisplayName)
                    .append(String.format(" x %d", outputItem.stackSize))
                    .append("\n");
            }
        }
        return ret.toString();
    }

    // endregion

    // region Tooltip

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        var tier = apiaryTier();
        var tt = TEXT.tooltip()
            // spotless:off
            // #tr
            // # Module that adds Space Apiary Operations to the Space Elevator
            // #zh_CN 将太空蜂箱功能添加到太空电梯
            .addInfo(1);
        switch (tier.number) {
            // #tr
            // # {\LIGHT_PURPLE}{\BOLD}Time to let the lazy bees absorb some cosmic rays.
            // #zh_CN {\LIGHT_PURPLE}{\BOLD}该让懒惰的蜜蜂们晒晒太阳了
            case 1 -> tt.addInfo(2);
            // #tr
            // # {\LIGHT_PURPLE}{\BOLD}Surrender to the hive mind..
            // #zh_CN {\LIGHT_PURPLE}{\BOLD}臣服于蜂巢思维..
            case 2 -> tt.addInfo(3);
            // #tr
            // # {\LIGHT_PURPLE}{\BOLD}The Great Creator of the Void!
            // #zh_CN {\LIGHT_PURPLE}{\BOLD}伟大的虚空造物主!
            case 3 -> tt.addInfo(4);
            // #tr
            // # {\LIGHT_PURPLE}{\BOLD}Bees give birth to all things to nourish humanity.
            // #zh_CN {\LIGHT_PURPLE}{\BOLD}Bee生万物以养人
            case 4 -> tt.addInfo(5);
        }
        // #tr
        // # Accurately distort bee working progress in low-gravity environments.
        // #zh_CN 在低重力环境中精准扭曲蜜蜂工作时间.
        tt.addInfo(6)
            // #tr
            // # Need queen bee in controller slot.
            // #zh_CN 需要在控制器中放入蜂后.
            .addInfo(7);
        if (settings().consumeDna) {
            // #tr
            // # Consumes {\GOLD}1A-LuV{\GRAY} per parallel and {\GOLD}%sL{\GRAY} liquid DNA per parallel per run.
            // #zh_CN 每并行消耗 {\GOLD}1A-LuV{\GRAY}, 每轮每并行消耗 {\GOLD}%sL{\GRAY} 液态 DNA.
            tt.addInfo(8, tier.dna);
        } else {
            // #tr
            // # Consumes {\GOLD}1A-LuV{\GRAY} per parallel.
            // #zh_CN 每并行消耗 {\GOLD}1A-LuV{\GRAY}.
            tt.addInfo(9);
        }
        // #tr
        // # Max parallels: {\AQUA}%s{\GRAY}
        // #zh_CN 最大并行: {\AQUA}%s{\GRAY}
        tt.addInfo(10, tier.parallel);
        if (tier.number == 4) {
            // #tr
            // # But humans have nothing to repay the bees.
            // #zh_CN 人无一物以报Bee.
            tt.addInfo(11);
        }
        return tt.addInfo(translateToLocal("gt.blockmachines.multimachine.project.ig.motorT" + tier.number))
            .beginStructureBlock(1, 5, 2, false)
            .addCasingInfoRange(translateToLocal("gt.blockcasings.ig.0.name"), 0, 9, false)
            .addOutputBus(translateToLocal("ig.elevator.structure.AnyBaseCasingWith1Dot"), 1)
            .addInputHatch(translateToLocal("ig.elevator.structure.AnyBaseCasingWith1Dot"), 1)
            .toolTipFinisher();
        // spotless:on
    }

    // endregion

    // region Nested Classes

    @SkipGenerateDescription
    public static class TST_SpaceApiaryT1 extends TST_SpaceApiary {

        // region Class Constructor
        public TST_SpaceApiaryT1(int id) {
            this(id, "Name" + MACHINE_ID + "T1", TSTUtils.tr(settings().mk1.nameKey));
        }

        public TST_SpaceApiaryT1(int aID, String aName, String aNameRegional) {
            super(
                aID,
                aName,
                aNameRegional,
                MODULE_VOLTAGE_TIER,
                MODULE_TIER,
                MINIMUM_MOTOR_TIER,
                settings().mk1.parallel);
        }

        public TST_SpaceApiaryT1(String aName) {
            super(aName, MODULE_VOLTAGE_TIER, MODULE_TIER, MINIMUM_MOTOR_TIER, settings().mk1.parallel);
        }

        @Override
        public IMetaTileEntity newMetaEntity(IGregTechTileEntity iGregTechTileEntity) {
            return new TST_SpaceApiaryT1(mName);
        }
        // endregion

        // region Processing Logic
        protected static final int MODULE_VOLTAGE_TIER = 10;
        protected static final int MODULE_TIER = 1;
        protected static final int MINIMUM_MOTOR_TIER = 1;

        @Override
        protected Settings.Tier apiaryTier() {
            return settings().mk1;
        }

        @Override
        public double getVoltageTierExact() {
            return Math.log((double) GTValues.V[8] / 8d) / Math.log(4d) + 1e-8d; // UV Tier
        }

        // endregion
    }

    @SkipGenerateDescription
    public static class TST_SpaceApiaryT2 extends TST_SpaceApiary {

        // region Class Constructor
        public TST_SpaceApiaryT2(int id) {
            this(id, "Name" + MACHINE_ID + "T2", TSTUtils.tr(settings().mk2.nameKey));
        }

        public TST_SpaceApiaryT2(int aID, String aName, String aNameRegional) {
            super(
                aID,
                aName,
                aNameRegional,
                MODULE_VOLTAGE_TIER,
                MODULE_TIER,
                MINIMUM_MOTOR_TIER,
                settings().mk2.parallel);
        }

        public TST_SpaceApiaryT2(String aName) {
            super(aName, MODULE_VOLTAGE_TIER, MODULE_TIER, MINIMUM_MOTOR_TIER, settings().mk2.parallel);
        }

        @Override
        public IMetaTileEntity newMetaEntity(IGregTechTileEntity iGregTechTileEntity) {
            return new TST_SpaceApiaryT2(mName);
        }
        // endregion

        // region Processing Logic
        protected static final int MODULE_VOLTAGE_TIER = 14;
        protected static final int MODULE_TIER = 2;
        protected static final int MINIMUM_MOTOR_TIER = 2;

        @Override
        protected Settings.Tier apiaryTier() {
            return settings().mk2;
        }

        @Override
        public double getVoltageTierExact() {
            return Math.log((double) GTValues.V[9] / 8d) / Math.log(4d) + 1e-8d; // UHV Tier
        }

        // endregion
    }

    @SkipGenerateDescription
    public static class TST_SpaceApiaryT3 extends TST_SpaceApiary {

        // region Class Constructor
        public TST_SpaceApiaryT3(int id) {
            this(id, "Name" + MACHINE_ID + "T3", TSTUtils.tr(settings().mk3.nameKey));
        }

        public TST_SpaceApiaryT3(int aID, String aName, String aNameRegional) {
            super(
                aID,
                aName,
                aNameRegional,
                MODULE_VOLTAGE_TIER,
                MODULE_TIER,
                MINIMUM_MOTOR_TIER,
                settings().mk3.parallel);
        }

        public TST_SpaceApiaryT3(String aName) {
            super(aName, MODULE_VOLTAGE_TIER, MODULE_TIER, MINIMUM_MOTOR_TIER, settings().mk3.parallel);
        }

        @Override
        public IMetaTileEntity newMetaEntity(IGregTechTileEntity iGregTechTileEntity) {
            return new TST_SpaceApiaryT3(mName);
        }
        // endregion

        // region Processing Logic
        protected static final int MODULE_VOLTAGE_TIER = 18;
        protected static final int MODULE_TIER = 3;
        protected static final int MINIMUM_MOTOR_TIER = 3;

        @Override
        protected Settings.Tier apiaryTier() {
            return settings().mk3;
        }

        @Override
        public double getVoltageTierExact() {
            return Math.log((double) GTValues.V[10] / 8d) / Math.log(4d) + 1e-8d; // UEV Tier
        }

        // endregion
    }

    @SkipGenerateDescription
    public static class TST_SpaceApiaryT4 extends TST_SpaceApiary {

        // region Class Constructor
        public TST_SpaceApiaryT4(int id) {
            this(id, "Name" + MACHINE_ID + "T4", TSTUtils.tr(settings().mk4.nameKey));
        }

        public TST_SpaceApiaryT4(int aID, String aName, String aNameRegional) {
            super(
                aID,
                aName,
                aNameRegional,
                MODULE_VOLTAGE_TIER,
                MODULE_TIER,
                MINIMUM_MOTOR_TIER,
                settings().mk4.parallel);
        }

        public TST_SpaceApiaryT4(String aName) {
            super(aName, MODULE_VOLTAGE_TIER, MODULE_TIER, MINIMUM_MOTOR_TIER, settings().mk4.parallel);
        }

        @Override
        public IMetaTileEntity newMetaEntity(IGregTechTileEntity iGregTechTileEntity) {
            return new TST_SpaceApiaryT4(mName);
        }
        // endregion

        // region Processing Logic
        protected static final int MODULE_VOLTAGE_TIER = 25;
        protected static final int MODULE_TIER = 4;
        protected static final int MINIMUM_MOTOR_TIER = 4;

        @Override
        protected Settings.Tier apiaryTier() {
            return settings().mk4;
        }

        @Override
        public double getVoltageTierExact() {
            return Math.log((double) Integer.MAX_VALUE / 8d) / Math.log(4d) + 1e-8d; // MAX Tier
        }

        // endregion
    }

    // from kubatech, modified
    private static class BeeSimulator {

        final ItemStack queenStack;
        boolean isValid;
        List<TST_SpaceApiary.BeeSimulator.BeeDrop> drops = new ArrayList<>();
        List<TST_SpaceApiary.BeeSimulator.BeeDrop> specialDrops = new ArrayList<>();
        float beeSpeed;

        float maxBeeCycles;
        private static IBeekeepingMode mode;

        public BeeSimulator(ItemStack queenStack, World world, float t) {
            isValid = false;
            this.queenStack = queenStack.copy();
            this.queenStack.stackSize = 1;
            generate(world, t);
            isValid = true;
            // queenStack.stackSize--;
        }

        public void generate(World world, float t) {
            if (mode == null) mode = beeRoot.getBeekeepingMode(world);
            drops.clear();
            specialDrops.clear();
            if (beeRoot.getType(this.queenStack) != EnumBeeType.QUEEN) return;
            IBee queen = beeRoot.getMember(this.queenStack);
            IBeeModifier beeModifier = mode.getBeeModifier();
            float mod = beeModifier.getLifespanModifier(null, null, 1.f);
            int h = queen.getMaxHealth();
            maxBeeCycles = (float) h / (1.f / mod);
            IBeeGenome genome = queen.getGenome();
            IAlleleBeeSpecies primary = genome.getPrimary();
            beeSpeed = genome.getSpeed();
            genome.getPrimary()
                .getProductChances()
                .forEach((key, value) -> drops.add(new TST_SpaceApiary.BeeSimulator.BeeDrop(key, value, beeSpeed, t)));
            genome.getSecondary()
                .getProductChances()
                .forEach(
                    (key, value) -> drops.add(new TST_SpaceApiary.BeeSimulator.BeeDrop(key, value / 2.f, beeSpeed, t)));
            primary.getSpecialtyChances()
                .forEach(
                    (key, value) -> specialDrops
                        .add(new TST_SpaceApiary.BeeSimulator.BeeDrop(key, value, beeSpeed, t)));
        }

        static final Map<TST_ItemID, ItemStack> dropstacks = new HashMap<>();

        public List<ItemStack> getDrops(final TST_SpaceApiary MTE, final double timePassed) {
            drops.forEach(d -> {
                MTE.dropProgress.merge(d.id, d.getAmount(timePassed / 550d), Double::sum);
                if (!dropstacks.containsKey(d.id)) dropstacks.put(d.id, d.stack);
            });
            specialDrops.forEach(d -> {
                MTE.dropProgress.merge(d.id, d.getAmount(timePassed / 550d), Double::sum);
                if (!dropstacks.containsKey(d.id)) dropstacks.put(d.id, d.stack);
            });
            List<ItemStack> currentDrops = new ArrayList<>();
            MTE.dropProgress.entrySet()
                .forEach(e -> {
                    double v = e.getValue();
                    long size = (long) v;
                    ItemStack stack;
                    while (size > 0) {
                        if (size > Integer.MAX_VALUE) {
                            stack = dropstacks.get(e.getKey())
                                .copy();
                            stack.stackSize = Integer.MAX_VALUE;
                            currentDrops.add(stack);
                            size -= Integer.MAX_VALUE;
                            v -= Integer.MAX_VALUE;
                        } else {
                            stack = dropstacks.get(e.getKey())
                                .copy();
                            stack.stackSize = (int) size;
                            currentDrops.add(stack);
                            v -= size;
                            size = 0;
                        }
                    }
                    e.setValue(v);
                });
            return currentDrops;
        }

        private static class BeeDrop {

            private static final float MAX_PRODUCTION_MODIFIER_FROM_UPGRADES = 17.19926784f; // 4*1.2^8
            final ItemStack stack;
            double amount;
            final TST_ItemID id;

            final float chance;
            final float beeSpeed;
            float t;

            public BeeDrop(ItemStack stack, float chance, float beeSpeed, float t) {
                this.stack = stack;
                this.chance = chance;
                this.beeSpeed = beeSpeed;
                this.t = t;
                id = TST_ItemID.create(this.stack);
                evaluate();
            }

            public void evaluate() {

                this.amount = Bee.getFinalChance(
                    chance,
                    beeSpeed,
                    MAX_PRODUCTION_MODIFIER_FROM_UPGRADES + mode.getBeeModifier()
                        .getProductionModifier(null, MAX_PRODUCTION_MODIFIER_FROM_UPGRADES),
                    t);
            }

            public double getAmount(double speedModifier) {
                return amount * speedModifier;
            }

            @Override
            public int hashCode() {
                return id.hashCode();
            }
        }
    }

    // endregion

}
