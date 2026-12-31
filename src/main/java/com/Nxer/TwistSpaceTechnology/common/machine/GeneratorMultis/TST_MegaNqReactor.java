package com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis;

import static com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorLiteral.SHAPE_MAIN;
import static com.Nxer.TwistSpaceTechnology.util.TSTUtils.tr;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit.Role.ART;
import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.HatchElement.Dynamo;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticDynamo;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.Maintenance;
import static gregtech.api.enums.HatchElement.OutputHatch;
import static gregtech.api.enums.Textures.BlockIcons.NAQUADAH_REACTOR_SOLID_FRONT;
import static gregtech.api.enums.Textures.BlockIcons.NAQUADAH_REACTOR_SOLID_FRONT_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.NAQUADAH_REACTOR_SOLID_FRONT_ACTIVE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.NAQUADAH_REACTOR_SOLID_FRONT_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.getCasingTextureForId;
import static gregtech.api.util.GTStructureUtility.chainAllGlasses;
import static gregtech.common.misc.WirelessNetworkManager.addEUToGlobalEnergyMap;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology;
import com.Nxer.TwistSpaceTechnology.client.render.MegaNqReactorWisps;
import com.Nxer.TwistSpaceTechnology.common.init.TstBlocks;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.Boost;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.Fuel;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.Outcome;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.Plan;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.Request;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.Shortage;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqReactorPlanner.Stock;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.meganqreactor.MegaNqRunBonus;
import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2.TST_Gui_MegaNqReactor;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.TST_GeneratorBase;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineMessage;
import com.Nxer.TwistSpaceTechnology.util.text.TSTMultiblockTooltipBuilder;
import com.cleanroommc.modularui.drawable.UITexture;
import com.github.bsideup.jabel.Desugar;
import com.gtnewhorizon.structurelib.alignment.constructable.IConstructable;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import goodgenerator.api.recipe.GoodGeneratorRecipeMaps;
import goodgenerator.items.GGMaterial;
import goodgenerator.loader.Loaders;
import goodgenerator.main.GGConfigLoader;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.Materials;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatchInput;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.recipe.check.SimpleCheckRecipeResult;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTStructureUtility;
import gregtech.api.util.GTUtility;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.shutdown.ShutDownReasonRegistry;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gregtech.common.render.IMTERenderer;
import gtPlusPlus.xmod.thermalfoundation.fluid.TFFluids;

/**
 * 可使用的激发流体/冷却液与大型硅岩反应堆一致，数值取自 GoodGenerator 的配置。
 * 最大并行可在配置文件中调整。燃料、液空、冷却液或激发液不够撑满时，按撑得住的并行数运行，选哪一档由
 * {@link MegaNqReactorPlanner} 决定。
 * 连续运行可提升发电量，12 小时达到 2.25 倍上限，停机时衰减。
 */
@SkipGenerateDescription
public class TST_MegaNqReactor extends TST_GeneratorBase<TST_MegaNqReactor>
    implements IConstructable, ISurvivalConstructable, IMTERenderer {

    // #tr name
    // # Mega Naquadah Reactor
    // #zh_CN 巨型硅岩反应堆
    public static final String MACHINE_ID = "MegaNqReactor";

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final int parallel = parallel("parallel", 1000, Integer.MAX_VALUE);
    }

    public enum Message implements MachineMessage {

        // #tr
        // # Running Time:
        // #zh_CN 持续运行时间:
        GUI_RUNNING_TIME,

        // #tr
        // # Runtime Bonus
        // #zh_CN 持续运行奖励
        GUI_RUNTIME_BONUS,

        // #tr
        // # Current Output:
        // #zh_CN 当前输出:
        GUI_CURRENT_OUTPUT,

        // #tr
        // # Output:
        // #zh_CN 发电量:
        GUI_OUTPUT,

        // #tr
        // # Base
        // #zh_CN 基础
        GUI_OUTPUT_BASE,

        // #tr
        // # Efficiency
        // #zh_CN 效率
        GUI_OUTPUT_EFFICIENCY,

        // #tr
        // # Coefficient
        // #zh_CN 系数
        GUI_OUTPUT_COEFFICIENT,

        // #tr
        // # Parallel
        // #zh_CN 并行
        GUI_OUTPUT_PARALLEL,

        // #tr
        // # Fuel:
        // #zh_CN 燃料消耗:
        GUI_FUEL_CONSUMPTION,

        // #tr
        // # Left Click to increase voltage unit
        // #zh_CN 左键提高电压单位
        GUI_VOLTAGE_UNIT_LEFT_CLICK,

        // #tr
        // # Right Click to decrease voltage unit
        // #zh_CN 右键降低电压单位
        GUI_VOLTAGE_UNIT_RIGHT_CLICK
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public TST_MegaNqReactor(int id) {
        super(id, settings().text);
        registerTooltipCredits(ID.LONEI, ART, ID.HUAN_F);
    }

    public TST_MegaNqReactor(String name) {
        super(name, settings().text);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_MegaNqReactor(this.mName);
    }

    // endregion

    // region Structure

    protected static final String STRUCTURE_PIECE_MAIN = "STRUCTURE_PIECE_MAIN_MNG";
    protected final int hOffset = 15, vOffset = 25, dOffset = 1;
    protected static IStructureDefinition<TST_MegaNqReactor> STRUCTURE_DEFINITION = null;

    @Override
    public IStructureDefinition<TST_MegaNqReactor> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = StructureDefinition.<TST_MegaNqReactor>builder()
                .addShape(STRUCTURE_PIECE_MAIN, transpose(SHAPE_MAIN))
                .addElement(
                    'D',
                    GTStructureUtility.buildHatchAdder(TST_MegaNqReactor.class)
                        .casingIndex(GTUtility.getCasingTextureIndex(GregTechAPI.sBlockCasings8, 3))
                        .hint(1)
                        .atLeast(ExoticDynamo.or(Dynamo), ExoticEnergy.or(Energy), InputHatch, OutputHatch, Maintenance)
                        .buildAndChain(GregTechAPI.sBlockCasings8, 3))
                .addElement('A', chainAllGlasses())
                .addElement('B', ofBlock(Loaders.MAR_Casing, 0))
                .addElement('C', ofBlock(GregTechAPI.sBlockCasings1, 14))
                .addElement('E', ofBlock(GregTechAPI.sBlockCasings9, 14))
                .addElement('F', ofBlock(TstBlocks.MetaBlockCasing02, 2))
                .build();
        }
        return STRUCTURE_DEFINITION;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        buildPiece(STRUCTURE_PIECE_MAIN, stackSize, hintsOnly, hOffset, vOffset, dOffset);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (mMachine) {
            return -1;
        }
        return survivalBuildPiece(
            STRUCTURE_PIECE_MAIN,
            stackSize,
            hOffset,
            vOffset,
            dOffset,
            elementBudget,
            env,
            false,
            true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack, List<StructureError> errors) {
        if (checkPiece(STRUCTURE_PIECE_MAIN, hOffset, vOffset, dOffset, errors)) {
            checkHasInputHatch(errors);
            checkHasOutputHatch(errors);
            updateCoreFxCenter();
        }
    }

    // endregion

    // region Processing Logic

    /** Output per voltage unit the GUI may show, from IV upwards: the tiers of {@link GTValues#V}. */
    protected static final int OUTPUT_UNIT_FIRST_TIER = 8;
    protected static final int OUTPUT_UNIT_LAST_TIER_EXCLUSIVE = 15;
    public static final long[] OUTPUT_UNIT_VALUES = Arrays
        .copyOfRange(GTValues.V, OUTPUT_UNIT_FIRST_TIER, OUTPUT_UNIT_LAST_TIER_EXCLUSIVE);
    public static final String[] OUTPUT_UNIT_NAMES = Arrays
        .stream(GTValues.VN, OUTPUT_UNIT_FIRST_TIER, OUTPUT_UNIT_LAST_TIER_EXCLUSIVE)
        .map(name -> name + "/t")
        .toArray(String[]::new);

    /**
     * What one parallel burns per second of the fluids that come in two strengths, as in the Large Naquadah Reactor.
     */
    protected static final int LOW_AMOUNT_PER_SECOND = 20;
    protected static final int HIGH_AMOUNT_PER_SECOND = 1000;
    protected static final int HIGH_EXCITED_AMOUNT_PER_SECOND = 180;

    /** The run the reactor is on, or its last one; null until it has run once. Shown in the GUI and saved. */
    @Desugar
    public record LastRun(int baseOutput, int parallel, int coolantEfficiency, int excitedMultiplier, String fuelName,
        long fuelAmount, long outputEUt) {}

    /**
     * A coolant or an excited liquid: the fluid one parallel burns per second and where its value sits in the
     * configuration.
     */
    @Desugar
    private record FluidTier(FluidStack template, int configIndex) {}

    // #tr GT5U.gui.text.recipe_result.tst.meganqreactor.no_liquid_air
    // # Insufficient Liquid Air
    // #zh_CN 液态空气不足
    private static final CheckRecipeResult NO_LIQUID_AIR = SimpleCheckRecipeResult
        .ofFailure("tst.meganqreactor.no_liquid_air");

    /** Built the first time a run is planned, when every fluid exists. */
    private static List<FluidTier> coolantTiers;
    private static List<FluidTier> excitedTiers;

    protected final MegaNqRunBonus runBonus = new MegaNqRunBonus();
    protected LastRun lastRun;
    protected int outputUnitIndex = 0;
    protected double coreFxX;
    protected double coreFxY;
    protected double coreFxZ;
    protected boolean isRenderActive = false;
    /** Where the core is seen from the controller: 15 blocks behind it and 12 above it. */
    protected static final double CORE_BACK_OFFSET = 15.0D;
    protected static final double CORE_UP_OFFSET = 12.0D;

    @Override
    public RecipeMap<?> getRecipeMap() {
        return GoodGeneratorRecipeMaps.naquadahReactorFuels;
    }

    @Override
    public UITexture[] getMachineModeIcons() {
        return new UITexture[0];
    }

    @Override
    public boolean supportsVoidProtection() {
        return false;
    }

    @Override
    public boolean supportsInputSeparation() {
        return false;
    }

    @Override
    public boolean supportsBatchMode() {
        return false;
    }

    @Override
    public boolean supportsSingleRecipeLocking() {
        return false;
    }

    @Override
    public @NotNull CheckRecipeResult checkProcessing() {
        FluidInventoryView fluids = FluidInventoryView.of(getStoredFluids());
        GTRecipe recipe = GoodGeneratorRecipeMaps.naquadahReactorFuels.findRecipeQuery()
            .fluids(fluids.toFluidArray())
            .find();
        FluidStack fuelFluid = fuelOf(recipe);
        if (fuelFluid == null) {
            return CheckRecipeResultRegistry.NO_FUEL_FOUND;
        }

        Outcome<FluidStack> outcome = MegaNqReactorPlanner.plan(
            new Request<>(
                settings().parallel,
                new Fuel(fuelFluid.amount, largestOutput(recipe), recipe.mSpecialValue, recipe.mDuration),
                new Stock(fluids.amountOf(fuelFluid), fluids.amountOf(liquidAir())),
                GGConfigLoader.LiquidAirConsumptionPerSecond,
                boostOptions(coolantTiers(), GGConfigLoader.CoolantEfficiency, fluids),
                boostOptions(excitedTiers(), GGConfigLoader.ExcitedLiquidCoe, fluids)));
        if (!outcome.found()) {
            return resultOf(outcome.shortage());
        }

        Plan<FluidStack> plan = outcome.plan();
        if (!consume(recipe, plan)) {
            return CheckRecipeResultRegistry.INTERNAL_ERROR;
        }
        startRun(fuelFluid, recipe, plan);
        return CheckRecipeResultRegistry.GENERATING;
    }

    /** The one fluid the fuel recipe is made of; null when there is no recipe or no fluid in it. */
    @Nullable
    protected static FluidStack fuelOf(@Nullable GTRecipe recipe) {
        if (recipe == null || recipe.mFluidInputs == null || recipe.mFluidInputs.length == 0) {
            return null;
        }
        return recipe.mFluidInputs[0];
    }

    /**
     * What the terminal says when nothing can be planned: liquid air has a line of its own, fuel keeps the usual one.
     */
    @Nonnull
    protected static CheckRecipeResult resultOf(@Nonnull Shortage shortage) {
        switch (shortage) {
            case LIQUID_AIR:
                return NO_LIQUID_AIR;
            case INVALID_RECIPE:
                return CheckRecipeResultRegistry.INTERNAL_ERROR;
            default:
                return CheckRecipeResultRegistry.NO_FUEL_FOUND;
        }
    }

    /** Draws everything the run needs: all of it, or nothing. */
    protected boolean consume(GTRecipe recipe, Plan<FluidStack> plan) {
        Map<Fluid, Long> needs = new HashMap<>();
        addNeed(needs, recipe.mFluidInputs[0], plan.fuelAmount());
        addNeed(needs, liquidAir(), plan.liquidAirAmount());
        if (plan.coolant() != null) {
            addNeed(
                needs,
                plan.coolant()
                    .fluid(),
                plan.coolantAmount());
        }
        if (plan.excitedLiquid() != null) {
            addNeed(
                needs,
                plan.excitedLiquid()
                    .fluid(),
                plan.excitedAmount());
        }

        List<FluidStack> stacks = new ArrayList<>(needs.size());
        for (Map.Entry<Fluid, Long> need : needs.entrySet()) {
            if (need.getValue() > Integer.MAX_VALUE) {
                return false;
            }
            stacks.add(
                new FluidStack(
                    need.getKey(),
                    need.getValue()
                        .intValue()));
        }
        // Gone through as a simulation first, so that a run never loses part of its inputs.
        for (FluidStack stack : stacks) {
            if (!depleteInput(stack, true)) {
                return false;
            }
        }
        for (FluidStack stack : stacks) {
            depleteInput(stack);
        }
        updateInputHatchFluids();
        return true;
    }

    protected static void addNeed(Map<Fluid, Long> needs, @Nullable FluidStack fluid, long amount) {
        if (fluid != null && amount > 0) {
            needs.merge(fluid.getFluid(), amount, Long::sum);
        }
    }

    protected void updateInputHatchFluids() {
        for (MTEHatchInput inputHatch : GTUtility.validMTEList(mInputHatches)) {
            inputHatch.updateSlots();
        }
    }

    /** The inputs of the run are paid; this commits the reactor to it and pays its output out. */
    protected void startRun(FluidStack fuelFluid, GTRecipe recipe, Plan<FluidStack> plan) {
        // The bonus as it stands when the run starts; the run itself is credited afterwards.
        long output = plan.outputEUt(runBonus.multiplier());
        lastRun = new LastRun(
            recipe.mSpecialValue,
            plan.parallel(),
            plan.coolantEfficiency(),
            plan.excitedMultiplier(),
            fuelFluid.getLocalizedName(),
            plan.fuelAmount(),
            output);

        mMaxProgresstime = recipe.mDuration;
        mEfficiency = 10000;
        mEfficiencyIncrease = 10000;
        mOutputFluids = scaleOutputs(recipe.mFluidOutputs, plan.batch());
        if (hasDynamoHatches()) {
            lEUt = output;
        } else {
            lEUt = 0;
            payWireless(output * mMaxProgresstime);
        }
        runBonus.credit(mMaxProgresstime);
    }

    /** Whether the run is to be handed to dynamo hatches; without any, the reactor works wirelessly. */
    protected boolean hasDynamoHatches() {
        return !(mDynamoHatches.isEmpty() && mExoticDynamoHatches.isEmpty());
    }

    /** Wireless mode: the output of the whole run goes into the owner's wireless EU network at once. */
    protected void payWireless(long eu) {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        UUID owner = base.getOwnerUuid();
        if (owner == null) {
            TwistSpaceTechnology.LOG.warn(
                "MegaNqReactor: the controller at ({}, {}, {}) in dimension {} has no owner;"
                    + " {} EU of a wireless run are lost.",
                base.getXCoord(),
                base.getYCoord(),
                base.getZCoord(),
                base.getWorld().provider.dimensionId,
                eu);
            return;
        }
        addEUToGlobalEnergyMap(owner, BigInteger.valueOf(eu));
    }

    /** The recipe's outputs scaled by the run. Every one of them fits one stack, see {@link MegaNqReactorPlanner}. */
    @Nullable
    protected static FluidStack[] scaleOutputs(@Nullable FluidStack[] outputs, long batch) {
        if (outputs == null) {
            return null;
        }
        List<FluidStack> scaled = new ArrayList<>(outputs.length);
        for (FluidStack output : outputs) {
            if (output != null) {
                scaled.add(new FluidStack(output.getFluid(), (int) (output.amount * batch)));
            }
        }
        return scaled.isEmpty() ? null : scaled.toArray(new FluidStack[0]);
    }

    protected static int largestOutput(GTRecipe recipe) {
        int largest = 1;
        if (recipe.mFluidOutputs != null) {
            for (FluidStack output : recipe.mFluidOutputs) {
                if (output != null) {
                    largest = Math.max(largest, output.amount);
                }
            }
        }
        return largest;
    }

    @Nullable
    protected static FluidStack liquidAir() {
        return Materials.LiquidAir.getFluid(1);
    }

    private static List<FluidTier> coolantTiers() {
        if (coolantTiers == null) {
            coolantTiers = Arrays.asList(
                new FluidTier(materialFluid(Materials.Time, LOW_AMOUNT_PER_SECOND), 0),
                new FluidTier(new FluidStack(TFFluids.fluidCryotheum, HIGH_AMOUNT_PER_SECOND), 1),
                new FluidTier(materialFluid(Materials.SuperCoolant, HIGH_AMOUNT_PER_SECOND), 2),
                new FluidTier(GTModHandler.getIC2Coolant(HIGH_AMOUNT_PER_SECOND), 3));
        }
        return coolantTiers;
    }

    private static List<FluidTier> excitedTiers() {
        if (excitedTiers == null) {
            excitedTiers = Arrays.asList(
                new FluidTier(materialFluid(Materials.Space, LOW_AMOUNT_PER_SECOND), 0),
                new FluidTier(GGMaterial.atomicSeparationCatalyst.getMolten(LOW_AMOUNT_PER_SECOND), 1),
                new FluidTier(materialFluid(Materials.Naquadah, LOW_AMOUNT_PER_SECOND), 2),
                new FluidTier(materialFluid(Materials.Uranium235, HIGH_EXCITED_AMOUNT_PER_SECOND), 3),
                new FluidTier(materialFluid(Materials.Caesium, HIGH_EXCITED_AMOUNT_PER_SECOND), 4));
        }
        return excitedTiers;
    }

    /** The tiers whose fluid exists, with the value the configuration gives them and what the hatches hold of them. */
    protected static List<Boost<FluidStack>> boostOptions(List<FluidTier> tiers, int[] values,
        FluidInventoryView fluids) {
        List<Boost<FluidStack>> options = new ArrayList<>(tiers.size());
        for (FluidTier tier : tiers) {
            FluidStack template = tier.template();
            if (template != null && tier.configIndex() < values.length) {
                options
                    .add(new Boost<>(template, values[tier.configIndex()], template.amount, fluids.amountOf(template)));
            }
        }
        return options;
    }

    /** The fluid of a material in whatever state it has: molten, liquid or gaseous. */
    @Nullable
    protected static FluidStack materialFluid(@Nonnull Materials material, int amount) {
        FluidStack stack = material.getMolten(amount);
        if (stack != null) {
            return stack;
        }
        stack = material.getFluid(amount);
        return stack != null ? stack : material.getGas(amount);
    }

    public double getRuntimeBonus() {
        return runBonus.multiplier();
    }

    public long getRunTimeTicks() {
        return runBonus.ticks();
    }

    public int getOutputUnitIndex() {
        return outputUnitIndex;
    }

    public void setOutputUnitIndex(int index) {
        this.outputUnitIndex = Math.max(0, Math.min(index, OUTPUT_UNIT_NAMES.length - 1));
    }

    public int getBasicOutput() {
        return lastRun == null ? 0 : lastRun.baseOutput();
    }

    public int getCoolantEfficiency() {
        return lastRun == null ? MegaNqReactorPlanner.NO_COOLANT_EFFICIENCY : lastRun.coolantEfficiency();
    }

    public int getExcitedMultiplier() {
        return lastRun == null ? MegaNqReactorPlanner.NO_EXCITED_MULTIPLIER : lastRun.excitedMultiplier();
    }

    public int getParallel() {
        return lastRun == null ? 0 : lastRun.parallel();
    }

    public String getFuelName() {
        return lastRun == null ? "" : lastRun.fuelName();
    }

    public long getFuelAmount() {
        return lastRun == null ? 0 : lastRun.fuelAmount();
    }

    /** Output per tick while a run is going. An idle reactor shows 0, whatever its last run made. */
    public long getCurrentOutput() {
        return mMaxProgresstime > 0 && lastRun != null ? lastRun.outputEUt() : 0;
    }

    @Override
    protected boolean filtersFluid() {
        return false;
    }

    @Override
    public void onPostTick(IGregTechTileEntity aBaseMetaTileEntity, long aTick) {
        super.onPostTick(aBaseMetaTileEntity, aTick);
        if (aBaseMetaTileEntity.isServerSide() && mMaxProgresstime <= 0) {
            runBonus.forgetIdleTick();
        }
    }

    /**
     * What the input hatches hold at the moment, one figure per fluid. A snapshot that is only read: the inputs of a
     * run are drawn from the hatches themselves.
     */
    protected static final class FluidInventoryView {

        private final Map<Fluid, Long> amounts = new HashMap<>();
        private final List<FluidStack> stacks = new ArrayList<>();

        @Nonnull
        protected static FluidInventoryView of(List<FluidStack> stored) {
            FluidInventoryView view = new FluidInventoryView();
            for (FluidStack stack : stored) {
                view.add(stack);
            }
            return view;
        }

        protected void add(@Nullable FluidStack stack) {
            if (stack == null || stack.amount <= 0 || stack.getFluid() == null) {
                return;
            }
            Long amount = amounts.get(stack.getFluid());
            if (amount == null) {
                stacks.add(stack.copy());
                amounts.put(stack.getFluid(), (long) stack.amount);
            } else {
                amounts.put(stack.getFluid(), amount + stack.amount);
            }
        }

        /** How much is stored of the fluid; fluids split over several hatches are counted together. */
        protected long amountOf(@Nullable FluidStack template) {
            if (template == null || template.getFluid() == null) {
                return 0L;
            }
            Long amount = amounts.get(template.getFluid());
            return amount == null ? 0L : amount;
        }

        /** One stack per fluid holding all that is stored of it, for a recipe lookup that matches stack by stack. */
        @Nonnull
        protected FluidStack[] toFluidArray() {
            List<FluidStack> merged = new ArrayList<>(stacks.size());
            for (FluidStack stack : stacks) {
                FluidStack copy = stack.copy();
                copy.amount = (int) Math.min(Integer.MAX_VALUE, amountOf(copy));
                merged.add(copy);
            }
            return merged.toArray(new FluidStack[0]);
        }
    }

    // endregion

    // region Render

    @Override
    public void onValueUpdate(byte aValue) {
        isRenderActive = (aValue & 0x01) != 0;
    }

    @Override
    public byte getUpdateData() {
        byte data = 0;
        if (getBaseMetaTileEntity().isActive()) {
            data |= 0x01;
        }
        return data;
    }

    @Override
    public boolean addEnergyOutput(long EU) {
        if (EU <= 0) {
            return true;
        }
        boolean result = super.addEnergyOutput(EU);
        if (!result) {
            stopMachine(ShutDownReasonRegistry.INSUFFICIENT_DYNAMO);
        }
        return result;
    }

    protected void updateCoreFxCenter() {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        if (base == null) {
            return;
        }
        ForgeDirection back = getExtendedFacing().getRelativeBackInWorld();
        ForgeDirection up = getExtendedFacing().getRelativeUpInWorld();
        coreFxX = base.getXCoord() + 0.5D + CORE_BACK_OFFSET * back.offsetX + CORE_UP_OFFSET * up.offsetX;
        coreFxY = base.getYCoord() + 0.5D + CORE_BACK_OFFSET * back.offsetY + CORE_UP_OFFSET * up.offsetY;
        coreFxZ = base.getZCoord() + 0.5D + CORE_BACK_OFFSET * back.offsetZ + CORE_UP_OFFSET * up.offsetZ;
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox(int x, int y, int z) {
        updateCoreFxCenter();
        return AxisAlignedBB
            .getBoundingBox(coreFxX - 7, coreFxY - 7, coreFxZ - 7, coreFxX + 7, coreFxY + 7, coreFxZ + 7);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderTESR(double x, double y, double z, float timeSinceLastTick) {
        if (!isRenderActive) return;
        IGregTechTileEntity base = getBaseMetaTileEntity();
        updateCoreFxCenter();
        MegaNqReactorWisps.render(
            x + (coreFxX - base.getXCoord()),
            y + (coreFxY - base.getYCoord()),
            z + (coreFxZ - base.getZCoord()),
            base.getWorld()
                .getTotalWorldTime(),
            timeSinceLastTick);
    }

    // endregion

    // region UI

    // The recipe text of the base GUI stays on, unlike in the Large Naquadah Reactor: its progress line and its
    // output rows are where the run's time and product show.

    @Override
    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        return new TST_Gui_MegaNqReactor(this);
    }

    // endregion

    // region NBT

    /** The tags the last run is saved under. */
    protected static final String[] LAST_RUN_KEYS = { "mbasicOutput", "mParallel", "mCoolantEfficiency",
        "mExcitedMultiplier", "mFuelName", "mFuelAmount", "currentEUt" };

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        aNBT.setLong("mRunTimeTicks", runBonus.ticks());
        if (lastRun != null) {
            aNBT.setInteger("mbasicOutput", lastRun.baseOutput());
            aNBT.setInteger("mParallel", lastRun.parallel());
            aNBT.setInteger("mCoolantEfficiency", lastRun.coolantEfficiency());
            aNBT.setInteger("mExcitedMultiplier", lastRun.excitedMultiplier());
            aNBT.setString("mFuelName", lastRun.fuelName());
            aNBT.setLong("mFuelAmount", lastRun.fuelAmount());
            aNBT.setLong("currentEUt", lastRun.outputEUt());
        } else {
            for (String key : LAST_RUN_KEYS) {
                aNBT.removeTag(key);
            }
        }
        super.saveNBTData(aNBT);
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        runBonus.setTicks(aNBT.getLong("mRunTimeTicks"));
        if (aNBT.hasKey("mbasicOutput")) {
            lastRun = new LastRun(
                aNBT.getInteger("mbasicOutput"),
                aNBT.getInteger("mParallel"),
                aNBT.getInteger("mCoolantEfficiency"),
                aNBT.getInteger("mExcitedMultiplier"),
                aNBT.getString("mFuelName"),
                aNBT.getLong("mFuelAmount"),
                aNBT.getLong("currentEUt"));
        } else {
            lastRun = null;
        }
        super.loadNBTData(aNBT);
    }

    // endregion

    // region Textures

    @Override
    public ITexture[] getTexture(IGregTechTileEntity aBaseMetaTileEntity, ForgeDirection side, ForgeDirection facing,
        int colorIndex, boolean aActive, boolean redstoneLevel) {
        return TSTControllerTextures.getTexture(
            side,
            facing,
            aActive,
            getCasingTextureForId(GTUtility.getCasingTextureIndex(GregTechAPI.sBlockCasings8, 3)),
            NAQUADAH_REACTOR_SOLID_FRONT,
            NAQUADAH_REACTOR_SOLID_FRONT_GLOW,
            NAQUADAH_REACTOR_SOLID_FRONT_ACTIVE,
            NAQUADAH_REACTOR_SOLID_FRONT_ACTIVE_GLOW);
    }

    // endregion

    // region Tooltip

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        final TSTMultiblockTooltipBuilder tt = new TSTMultiblockTooltipBuilder();
        // spotless:off
        // #tr tst.machine.MegaNqReactor.tooltip.machine_type
        // # Naquadah Reactor,LNR
        // #zh_CN 大型硅岩反应堆
        tt.addMachineType(tr("tst.machine.MegaNqReactor.tooltip.machine_type"))
            // #tr tst.machine.MegaNqReactor.tooltip.controller
            // # Controller block for the Mega Naquadah Reactor
            // #zh_CN 巨型硅岩反应堆的控制器方块
            .addInfo(tr("tst.machine.MegaNqReactor.tooltip.controller"))
            // #tr tst.machine.MegaNqReactor.tooltip.info.01
            // # §aHuman resource Friendly!
            // #zh_CN §a人力友好型!
            .addInfo(tr("tst.machine.MegaNqReactor.tooltip.info.01"))
            // #tr tst.machine.MegaNqReactor.tooltip.info.02
            // # Similar to §5LNR§7, Maximum of§b %s §7parallels
            // #zh_CN 就像§5大型硅岩反应堆§7一样, 但是拥有%s并行
            .addInfo(tr("tst.machine.MegaNqReactor.tooltip.info.02", formatNumber(settings().parallel)))
            // #tr tst.machine.MegaNqReactor.tooltip.info.03
            // # §aContinuous operation increases power output
            // #zh_CN §a连续运行可提升发电量!
            .addInfo(tr("tst.machine.MegaNqReactor.tooltip.info.03"))
            // #tr tst.machine.MegaNqReactor.tooltip.info.04
            // # Up to §52.25x§7. Max in 12h, decays when idle.
            // #zh_CN 最多 §52.25x§7, 12小时达上限, 停机时衰减.
            .addInfo(tr("tst.machine.MegaNqReactor.tooltip.info.04"))
            // #tr tst.machine.MegaNqReactor.tooltip.info.05
            // # §bWithout a dynamo hatch, energy is output directly to the wireless EU network.§7
            // #zh_CN §b未安装动力仓时，能量将直接输出到无线EU网络§7.
            .addInfo(tr("tst.machine.MegaNqReactor.tooltip.info.05"))
            // #tr tst.machine.MegaNqReactor.tooltip.info.06
            // # §cWith dynamo hatches, ensure sufficient capacity or the machine will shut down.§7
            // #zh_CN §c安装动力仓时请保证容量足够, 否则机器会停机§7.
            .addInfo(tr("tst.machine.MegaNqReactor.tooltip.info.06"))
            .beginStructureBlock(SHAPE_MAIN)
            .toolTipFinisher();
        // spotless:on
        return tt;
    }

    // endregion

}
