package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.common.misc.StructureErrorDefs.SimpleStructureErrors.multi_Amp_hatch_incompatible;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.onElementPass;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.withChannel;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.intellij.lang.annotations.MagicConstant;
import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.common.block.meta.multiuse.BlockMultiUseCore;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.processingLogics.GTCM_ProcessingLogic;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineMessage;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTSharedFormat;
import com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit;
import com.cleanroommc.modularui.drawable.UITexture;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;
import com.gtnewhorizon.structurelib.structure.StructureUtility;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.HatchElement;
import gregtech.api.enums.TAE;
import gregtech.api.enums.VoltageIndex;
import gregtech.api.interfaces.IIconContainer;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.recipe.metadata.CompressionTierKey;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTStructureUtility;
import gregtech.api.util.GTUtility;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gtPlusPlus.core.block.ModBlocks;
import gtPlusPlus.xmod.gregtech.api.metatileentity.implementations.base.GTPPMultiBlockBase;
import gtPlusPlus.xmod.gregtech.common.blocks.textures.TexturesGtBlock;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;

@SkipGenerateDescription
public class TST_ManufacturingCenter extends GTPPMultiBlockBase<TST_ManufacturingCenter>
    implements ISurvivalConstructable, TSTTooltipCredit {

    // #tr name
    // # Manufacturing Center
    // #zh_CN 加工中心
    public static final String MACHINE_ID = "ManufacturingCenter";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final double baseSpeedBonus = nonNegativeFloat("baseSpeedBonus", 0.2f, "Base speed bonus | 基础速度加成");
        public final double speedPerCoreTier = nonNegativeFloat(
            "speedPerCoreTier",
            0.5f,
            "Speed increase per core tier | 每级核心速度增量");
        // Even the highest core tier must leave a positive EU cost.
        public final double powerReductionPerCoreTier = floating(
            "powerReductionPerCoreTier",
            0.15f,
            0f,
            Math.nextDown(1f / (VoltageIndex.UV - LOWEST_CORE_TIER)),
            "Power reduction per core tier | 每级核心功耗减免");
        public final int parallelPerVoltageTier = integer(
            "parallelPerVoltageTier",
            2,
            1,
            Integer.MAX_VALUE,
            "Parallel per voltage tier | 每级电压并行");

        public int parallel(int voltageTier) {
            return (int) Math.min(Integer.MAX_VALUE, (long) parallelPerVoltageTier * voltageTier);
        }

        public double durationMultiplier(int coreTier) {
            return 1.0 / (1 + baseSpeedBonus + speedPerCoreTier * (coreTier - LOWEST_CORE_TIER));
        }

        public double euMultiplier(int coreTier) {
            return 1.0 - powerReductionPerCoreTier * Math.max(0, coreTier - LOWEST_CORE_TIER);
        }
    }

    public enum Message implements MachineMessage {

        // #tr
        // # Machine-Mode
        // #zh_CN 机器模式
        MACHINE_MODE,

        // #tr
        // # Core-Tier
        // #zh_CN 核心等级
        CORE_TIER
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public TST_ManufacturingCenter(int id) {
        this(id, "Name" + MACHINE_ID, TEXT.tr("name"));
    }

    public TST_ManufacturingCenter(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
        registerTooltipCredits(ID.TASKEREN);
    }

    public TST_ManufacturingCenter(String aName) {
        super(aName);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_ManufacturingCenter(mName);
    }
    // endregion

    // region Structure
    private static IStructureDefinition<TST_ManufacturingCenter> StructureDef = null;

    // spotless:off
    private static final String[][] SHAPE_MAIN = new String[][]{
        {"CCC","CCC","CCC"},
        {"C~C","CAC","CCC"},
        {"CCC","CCC","CCC"}
    };
    // spotless:on

    @Override
    public IStructureDefinition<TST_ManufacturingCenter> getStructureDefinition() {
        if (StructureDef == null) {
            StructureDef = StructureDefinition.<TST_ManufacturingCenter>builder()
                .addShape("main", StructureUtility.transpose(SHAPE_MAIN))
                .addElement(
                    'C',
                    GTStructureUtility.buildHatchAdder(TST_ManufacturingCenter.class)
                        .atLeast(
                            HatchElement.InputBus,
                            HatchElement.OutputBus,
                            HatchElement.InputHatch,
                            HatchElement.OutputHatch,
                            HatchElement.Energy,
                            HatchElement.Maintenance,
                            HatchElement.Muffler)
                        .casingIndex(getTextureIndex())
                        .hint(1)
                        .buildAndChain(
                            onElementPass((te) -> te.casingCount++, ofBlock(ModBlocks.blockCasings3Misc, 2))))
                .addElement(
                    'A',
                    withChannel(
                        "core",
                        BlockMultiUseCore.ofMultiUseCore(-1, (te, tier) -> te.coreTier = tier, (te) -> te.coreTier)))
                .build();
        }

        return StructureDef;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        buildPiece("main", stackSize, hintsOnly, 1, 1, 0);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        return survivalBuildPiece("main", stackSize, 1, 1, 0, elementBudget, env, false, true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack, List<StructureError> errors) {
        casingCount = 0;
        coreTier = -1;
        if (!checkPiece("main", 1, 1, 0, errors)) return;
        checkCasingMin(errors, casingCount, 6);
        if (!mExoticEnergyHatches.isEmpty()) {
            errors.add(multi_Amp_hatch_incompatible);
        }
    }
    // endregion

    // region Processing Logic
    @MagicConstant(valuesFromClass = VoltageIndex.class)
    private static final int LOWEST_CORE_TIER = VoltageIndex.IV;

    public int coreTier = -1;
    public int casingCount = 0;
    private static final BiMap<Integer, ManufacturingMachineType> MODES = HashBiMap.create();

    static {
        MODES.put(0, ManufacturingMachineType.of(RecipeMaps.compressorRecipes));
        MODES.put(1, ManufacturingMachineType.of(RecipeMaps.latheRecipes));
        MODES.put(2, ManufacturingMachineType.of(RecipeMaps.polarizerRecipes));
        MODES.put(3, ManufacturingMachineType.of(RecipeMaps.fermentingRecipes));
        MODES.put(4, ManufacturingMachineType.of(RecipeMaps.fluidExtractionRecipes));
        MODES.put(5, ManufacturingMachineType.of(RecipeMaps.extractorRecipes));
        MODES.put(6, ManufacturingMachineType.of(RecipeMaps.laserEngraverRecipes));
        MODES.put(7, ManufacturingMachineType.of(RecipeMaps.autoclaveRecipes));
        MODES.put(8, ManufacturingMachineType.of(RecipeMaps.fluidSolidifierRecipes));
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return getRecipeMapAtCurrentMode();
    }

    @Override
    public @NotNull Collection<RecipeMap<?>> getAvailableRecipeMaps() {
        return Arrays.asList(
            RecipeMaps.compressorRecipes,
            RecipeMaps.latheRecipes,
            RecipeMaps.polarizerRecipes,
            RecipeMaps.fermentingRecipes,
            RecipeMaps.fluidExtractionRecipes,
            RecipeMaps.extractorRecipes,
            RecipeMaps.laserEngraverRecipes,
            RecipeMaps.autoclaveRecipes,
            RecipeMaps.fluidSolidifierRecipes);
    }

    @Override
    public boolean supportsMachineModeSwitch() {
        return true;
    }

    @Override
    public void setMachineMode(int index) {
        machineMode = index % getMachineModesCount();
    }

    @Override
    public String getMachineModeName() {
        return machineModeName(getMachineMode());
    }

    @Override
    public int getMaxParallelRecipes() {
        return settings().parallel(GTUtility.getTier(getMaxInputVoltage()));
    }

    @Override
    public int getMaxEfficiency(ItemStack aStack) {
        return 10000;
    }

    @Override
    public int getPollutionPerSecond(ItemStack aStack) {
        return 200;
    }

    @Override
    public boolean supportsInputSeparation() {
        return true;
    }

    @Override
    public boolean supportsSingleRecipeLocking() {
        return true;
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new GTCM_ProcessingLogic() {

            @Override
            protected @NotNull CheckRecipeResult validateRecipe(@NotNull GTRecipe recipe) {

                // check core tier
                if (GTUtility.getTier(recipe.mEUt) > coreTier) {
                    return CheckRecipeResultRegistry.insufficientMachineTier(GTUtility.getTier(recipe.mEUt));
                }

                if (recipe.getMetadataOrDefault(CompressionTierKey.INSTANCE, 0) > 0) {
                    return CheckRecipeResultRegistry.NO_RECIPE;
                }

                return super.validateRecipe(recipe);
            }
        }.setMaxParallelSupplier(this::getMaxParallelRecipes);
    }

    protected void setProcessingLogicPower(ProcessingLogic logic) {
        logic.setAvailableVoltage(getAverageInputVoltage());
        logic.setAvailableAmperage(getMaxInputAmps());
        logic.setAmperageOC(mEnergyHatches.size() > 1);
        var cfg = settings();
        logic.setSpeedBonus(cfg.durationMultiplier(coreTier));
        logic.setEuModifier(cfg.euMultiplier(coreTier));
    }

    private RecipeMap<?> getRecipeMapAtCurrentMode() {
        if (!MODES.containsKey(machineMode)) {
            machineMode = 0;
        }

        return MODES.get(machineMode).recipeMap;
    }

    private long getMaxVoltageTierAtCurrentMode() {
        return GTValues.V[coreTier];
    }

    @Override
    @Deprecated
    public String getMachineType() {
        return null;
    }

    @Override
    public int getRecipeCatalystPriority() {
        return -10;
    }

    @Override
    public String[] getInfoData() {
        return TSTUtils.buildInfoData(super.getInfoData(), info -> {
            info.add(Message.MACHINE_MODE.scan(getMachineModeName()));
            info.add(Message.CORE_TIER.scan(GTUtility.getColoredTierNameFromTier((byte) coreTier)));
        });
    }

    @Override
    public void onModeChangeByScrewdriver(ForgeDirection side, EntityPlayer aPlayer, float aX, float aY, float aZ) {
        setMachineMode(nextMachineMode());
        GTUtility.sendChatTrans(
            aPlayer,
            String.format(StatCollector.translateToLocal("GT5U.MULTI_MACHINE_CHANGE"), getMachineModeName()));
    }

    private static int getMachineModesCount() {
        return MODES.size();
    }

    @Override
    public int getMachineMode() {
        return machineMode;
    }

    private static String machineModeName(int mode) {
        return StatCollector.translateToLocal(MODES.getOrDefault(mode, MODES.get(0)).unlocalizedName);
    }

    @Override
    public int nextMachineMode() {
        return getMachineMode() + 1 % getMachineModesCount();
    }

    public UITexture[] getMachineModeIcons() {
        return new UITexture[] { GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_COMPRESSING, // Compressor
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_BENDING, // Lathe
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_POLARIZER, // Magnetic
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_STEAM, // Fermenting
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_LPF_FLUID, // Fluid Extractor
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_UNPACKAGER, // Extract
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_COLLIDER, // Laser Engraver
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_DISTILLING, // Autoclave
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_FORMING // Solidifier
        };
    }

    @Override
    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        MTEMultiBlockBaseGui<?> gui = super.getGui();
        if (supportsMachineModeSwitch()) {
            return gui.withMachineModeIcons(getMachineModeIcons());
        } else {
            return gui;
        }
    }

    @Override
    public void getWailaNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x, int y,
        int z) {
        super.getWailaNBTData(player, tile, tag, world, x, y, z);
        tag.setInteger("mode", machineMode);
    }

    @Override
    public void getWailaBody(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        super.getWailaBody(itemStack, currentTip, accessor, config);
        var tag = accessor.getNBTData();
        int mode = tag.hasKey("mode") ? tag.getInteger("mode") : getMachineMode();
        currentTip.add(Message.MACHINE_MODE.waila(machineModeName(mode)));
    }

    // endregion

    // region NBT

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);
    }

    // endregion

    // region Textures

    @Override
    protected int getCasingTextureId() {
        return getTextureIndex();
    }

    public int getTextureIndex() {
        return TAE.getIndexFromPage(2, 2);
    }

    @Override
    protected IIconContainer getActiveOverlay() {
        return TexturesGtBlock.oMCACokeOvenActive;
    }

    @Override
    protected IIconContainer getInactiveOverlay() {
        return TexturesGtBlock.oMCACokeOven;
    }

    @Override
    protected IIconContainer getActiveGlowOverlay() {
        return TexturesGtBlock.oMCACokeOvenActiveGlow;
    }

    @Override
    protected IIconContainer getInactiveGlowOverlay() {
        return TexturesGtBlock.oMCACokeOvenGlow;
    }

    // endregion

    // region Tooltip

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        var cfg = settings();
        var tt = TEXT.tooltip();

        TSTSharedFormat.setDefaultColor(EnumChatFormatting.GRAY);

        // spotless:off
        // #tr
        // # Manufacturing Center | Nine in One
        // #zh_CN 加工中心 | 九合一
        tt.addMachineType()
            // #tr
            // # Controller block for the Manufacturing Center
            // #zh_CN 加工中心的控制器方块
            .addControllerInfo()
            // #tr
            // # A Combination of Machines.
            // #zh_CN 一些机器的组合。
            .addInfo(1)
            // #tr
            // # Recipe voltages are limited by the §aMultiUse Core§7.
            // #zh_CN §a多功能核心§7限制配方电压等级。
            .addInfo(2)
            // #tr
            // # Manufacturing Center cannot handle recipes over %s.
            // #zh_CN 加工中心不能制作%s及以上的配方。
            .addInfo(3, TSTSharedFormat.getTierName(VoltageIndex.UHV))
            // #tr
            // # §b%s§7 faster than single blocks.
            // #zh_CN 比单方块机器快§b%s§7。
            .addInfo(4, TSTSharedFormat.percentage(cfg.baseSpeedBonus * 100))
            // #tr
            // # Each Core Tier over %s gains §b%s§7 Speed Bonus comparing to single block machines.
            // #zh_CN 每级超过%s的核心等级获得§b%s§7的速度提升。
            .addInfo(5,
                    TSTSharedFormat.getTierName(LOWEST_CORE_TIER),
                    TSTSharedFormat.percentage(cfg.speedPerCoreTier * 100))
            // #tr
            // # Each Core Tier over %s gains §b%s§7 EU/t Reduction.
            // #zh_CN 每级超过%s的核心等级获得§b%s§7的能量减免。
            .addInfo(6,
                    TSTSharedFormat.getTierName(LOWEST_CORE_TIER),
                    TSTSharedFormat.percentage(cfg.powerReductionPerCoreTier * 100))
            // #tr
            // # Max parallel is §b%sx§7 max voltage tier.
            // #zh_CN 最大并行为§b%sx§7最大电压等级。
            .addInfo(7, cfg.parallelPerVoltageTier)
            .addPollutionAmount(getPollutionPerSecond(null))
            .beginStructureBlock(SHAPE_MAIN)
            .addController("Front Center")
            .addOtherStructurePart("MultiUse Core", "At Center")
            .addCasingInfoMin("Multi-Use Casings", 6, false)
            .addInputBus("Any Casing", 1)
            .addOutputBus("Any Casing", 1)
            .addInputHatch("Any Casing", 1)
            .addOutputHatch("Any Casing", 1)
            .addEnergyHatch("Any Casing", 1)
            .addMaintenanceHatch("Any Casing", 1)
            .addMufflerHatch("Any Casing", 1)
            .toolTipFinisher();
        // spotless:on

        return tt;
    }

    // endregion

    // region Nested Classes

    private static final class ManufacturingMachineType {

        private final String typeName;
        private final RecipeMap<?> recipeMap;
        private final String unlocalizedName;

        private ManufacturingMachineType(String typeName, RecipeMap<?> recipeMap, String unlocalizedName) {
            this.typeName = typeName;
            this.recipeMap = recipeMap;
            this.unlocalizedName = unlocalizedName;
        }

        public static ManufacturingMachineType of(RecipeMap<?> recipeMap) {
            var recipeMapNameParts = recipeMap.unlocalizedName.split("\\.");
            return new ManufacturingMachineType(
                recipeMapNameParts[recipeMapNameParts.length - 1],
                recipeMap,
                recipeMap.unlocalizedName);
        }

        public String typeName() {
            return typeName;
        }

        public RecipeMap<?> recipeMap() {
            return recipeMap;
        }

        public String unlocalizedName() {
            return unlocalizedName;
        }

        @Override
        public boolean equals(Object obj) {
            if (obj == this) return true;
            if (obj == null || obj.getClass() != this.getClass()) return false;
            var that = (ManufacturingMachineType) obj;
            return Objects.equals(this.typeName, that.typeName) && Objects.equals(this.recipeMap, that.recipeMap)
                && Objects.equals(this.unlocalizedName, that.unlocalizedName);
        }

        @Override
        public int hashCode() {
            return Objects.hash(typeName, recipeMap, unlocalizedName);
        }

        @Override
        public String toString() {
            return "ManufacturingMachineType[" + "typeName="
                + typeName
                + ", "
                + "recipeMap="
                + recipeMap
                + ", "
                + "unlocalizedName="
                + unlocalizedName
                + ']';
        }

    }

    // endregion

}
