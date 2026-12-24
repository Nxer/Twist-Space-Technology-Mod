package com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis;

import static com.Nxer.TwistSpaceTechnology.common.machine.MiscHelper.steam;
import static com.Nxer.TwistSpaceTechnology.common.misc.StructureErrorDefs.SimpleStructureErrors.hatch_tier_incompatible;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofChain;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.onElementPass;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.GregTechAPI.sBlockCasings2;
import static gregtech.api.enums.HatchElement.Dynamo;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_GLOW;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;
import static gregtech.api.util.GTStructureUtility.filterByMTETier;
import static gregtech.api.util.GTStructureUtility.ofFrame;
import static gregtech.api.util.GTUtility.validMTEList;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nonnull;

import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;

import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTMultiblockTooltipBuilder;
import com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;
import com.gtnewhorizons.modularui.common.widget.DynamicPositionedColumn;
import com.gtnewhorizons.modularui.common.widget.FakeSyncWidget;
import com.gtnewhorizons.modularui.common.widget.SlotWidget;
import com.gtnewhorizons.modularui.common.widget.TextWidget;

import gregtech.api.GregTechAPI;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatchDynamo;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.common.blocks.BlockCasings2;

@SkipGenerateDescription
public class TST_SteamBasicGenerator extends GTCM_MultiMachineBase<TST_SteamBasicGenerator> {

    // #tr name
    // # Basic Steam Generator
    // #zh_CN 基础蒸汽发电机
    public static final String MACHINE_ID = "SteamBasicGenerator";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final boolean enabled = enable(true);
    }

    public static boolean isEnabled() {
        return TstConfig.machine(Settings.class).enabled;
    }

    // region Class Constructor
    public TST_SteamBasicGenerator(int id) {
        super(id, TEXT);
        registerTooltipCredits(ID.EVGEN_WAR_GOLD);
    }

    public TST_SteamBasicGenerator(String aName) {
        super(aName, TEXT);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_SteamBasicGenerator(this.mName);
    }
    // endregion

    // region Structure
    private static final String STRUCTURE_PIECE_MAIN = "mainSteamBasicGenerator";
    private final int horizontalOffSet = 2;
    private final int verticalOffSet = 2;
    private final int depthOffSet = 1;
    private final int mainTextureID = ((BlockCasings2) sBlockCasings2).getTextureIndex(0);
    private static IStructureDefinition<TST_SteamBasicGenerator> STRUCTURE_DEFINITION = null;

    // spotless:off
    private final String[][] shapeMain = new String[][]{
        {"     ", " C C ", "  A  ", " C C ", "     "},
        {"C   C", "  A  ", " ABA ", "  A  ", "C   C"},
        {"C   C", "  ~  ", " ABA ", "  A  ", "C   C"},
        {"C   C", " AAA ", " AAA ", " AAA ", "C   C"}
    };
    // spotless:on

    @Override
    public IStructureDefinition<TST_SteamBasicGenerator> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = StructureDefinition.<TST_SteamBasicGenerator>builder()
                .addShape(STRUCTURE_PIECE_MAIN, transpose(shapeMain))
                .addElement(
                    'A',
                    ofChain(
                        buildHatchAdder(TST_SteamBasicGenerator.class).atLeast(Dynamo)
                            .hatchItemFilterAnd(t -> filterByMTETier(1, 1))
                            .casingIndex(mainTextureID)
                            .hint(1)
                            .build(),
                        buildHatchAdder(TST_SteamBasicGenerator.class).atLeast(InputHatch)
                            .casingIndex(mainTextureID)
                            .hint(1)
                            .build(),
                        onElementPass(x -> ++x.mCasing, ofBlock(sBlockCasings2, 0))))
                .addElement('B', ofBlock(GregTechAPI.sBlockCasings3, 14))
                .addElement('C', ofFrame(Materials.Bronze))
                .build();
        }
        return STRUCTURE_DEFINITION;
    }

    @Override
    public void construct(ItemStack itemStack, boolean b) {
        buildPiece(STRUCTURE_PIECE_MAIN, itemStack, b, horizontalOffSet, verticalOffSet, depthOffSet);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        return survivalBuildPiece(
            STRUCTURE_PIECE_MAIN,
            stackSize,
            horizontalOffSet,
            verticalOffSet,
            depthOffSet,
            elementBudget,
            env,
            false,
            true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack, List<StructureError> errors) {
        this.mCasing = 0;

        if (!checkPiece(STRUCTURE_PIECE_MAIN, horizontalOffSet, verticalOffSet, depthOffSet, errors)) return;
        DYNAMO_EUT = getDynamoOutputEUt();
        checkHasInputHatch(errors);
        checkCasingMin(errors, mCasing, 2);
        checkHatchMin(errors, Dynamo, 1);
        checkHatchMax(errors, Dynamo, 8);
        if (!hasValidDynamos()) {
            errors.add(hatch_tier_incompatible);
        }
    }

    /**
     * Either 1 to 8 LV dynamo hatches, or a single 1A MV or HV dynamo hatch.
     */
    private boolean hasValidDynamos() {
        if (setDynamoTier(1, true)) return true;
        if (mDynamoHatches.size() != 1) return false;
        MTEHatchDynamo dynamo = mDynamoHatches.get(0);
        int tier = dynamo.getTierForStructure();
        return (tier == 2 || tier == 3) && dynamo.maxAmperesOut() == 1;
    }
    // endregion

    // region Processing Logic
    // 225 / 8 = 28.125 L/s of steam per EU/t, i.e. 0.711 EU per litre:
    // one steel Large Solar Boiler (14,400 L/s) runs one HV dynamo (512 EU/t).
    private static final long STEAM_PER_SEC_PER_EUT_NUMERATOR = 225;
    private static final long STEAM_PER_SEC_PER_EUT_DENOMINATOR = 8;
    private long DYNAMO_EUT = 0;
    private int mCasing = 0;
    public FluidStack steamFluid = steam;

    private long getDynamoOutputEUt() {
        long eut = 0;
        for (MTEHatchDynamo dynamo : validMTEList(mDynamoHatches)) {
            eut += dynamo.maxEUOutput() * dynamo.maxAmperesOut();
        }
        return eut;
    }

    private static long getSteamPerSecond(long eut) {
        return eut * STEAM_PER_SEC_PER_EUT_NUMERATOR / STEAM_PER_SEC_PER_EUT_DENOMINATOR;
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

    @Nonnull
    @Override
    public CheckRecipeResult checkProcessing() {
        final ArrayList<FluidStack> storedFluids = super.getStoredFluids();
        final long eut = getDynamoOutputEUt();
        for (FluidStack hatchFluid : storedFluids) {
            if (hatchFluid.isFluidEqual(steamFluid) && steamFluid != null) {
                steamFluid.amount = (int) getSteamPerSecond(eut);
                if (getAllMaxDynamoBuffer() != getAllDynamoBuffer()) {
                    if (super.depleteInput(steamFluid, true) && super.depleteInput(steamFluid)) {
                        super.lEUt = eut;
                        super.mMaxProgresstime = 20;
                        super.mEfficiency = getMaxEfficiency(null);
                        return CheckRecipeResultRegistry.GENERATING;
                    }
                }
            }
        }
        super.lEUt = 0;
        super.mEfficiency = 0;
        super.mMaxProgresstime = 0;
        return CheckRecipeResultRegistry.NO_FUEL_FOUND;
    }

    @Override
    protected void drawTexts(DynamicPositionedColumn screenElements, SlotWidget inventorySlot) {
        super.drawTexts(screenElements, inventorySlot);
        screenElements.widget(
            new TextWidget().setStringSupplier(
                () -> EnumChatFormatting.WHITE
                    // spotless:off
                    // #tr tst.machine.SteamBasicGenerator.gui.steam_consumption
                    // # Steam consumption:
                    // #zh_CN 蒸汽消耗 :
                    + TSTUtils.tr("tst.machine.SteamBasicGenerator.gui.steam_consumption")
                    + " "
                    + EnumChatFormatting.GOLD
                    + numberFormat.format(getSteamPerSecond(DYNAMO_EUT))
                    + EnumChatFormatting.WHITE
                    // #tr tst.shared.unit.per_second
                    // # /s
                    // #zh_CN /s
                    + TSTUtils.tr("tst.shared.unit.per_second")
                    + EnumChatFormatting.RESET)
                .setEnabled(DYNAMO_EUT != 0))
            .widget(
                new TextWidget().setStringSupplier(
                    () -> EnumChatFormatting.WHITE
                        // #tr tst.machine.SteamBasicGenerator.gui.current_generation
                        // # Currently generates:
                        // #zh_CN 当前发电 :
                        + TSTUtils.tr("tst.machine.SteamBasicGenerator.gui.current_generation")
                        + " "
                        + EnumChatFormatting.GOLD
                        + numberFormat.format(DYNAMO_EUT)
                        + EnumChatFormatting.WHITE
                        // #tr tst.machine.SteamBasicGenerator.gui.eu_per_tick_unit
                        // # eu/t
                        // #zh_CN eu/t
                        + TSTUtils.tr("tst.machine.SteamBasicGenerator.gui.eu_per_tick_unit")
                        + EnumChatFormatting.RESET)
                    .setEnabled(widget -> getBaseMetaTileEntity().isActive()))
            .widget(new FakeSyncWidget.LongSyncer(() -> DYNAMO_EUT, val -> DYNAMO_EUT = val));
                    // spotless:on
    }

    // endregion

    // region Textures

    @Override
    public ITexture[] getTexture(IGregTechTileEntity aBaseMetaTileEntity, ForgeDirection side, ForgeDirection facing,
        int colorIndex, boolean aActive, boolean aRedstone) {
        return TSTControllerTextures.getTexture(
            side,
            facing,
            aActive,
            Textures.BlockIcons.getCasingTextureForId(mainTextureID),
            OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE,
            OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_GLOW,
            OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE,
            OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE_GLOW);
    }

    // endregion

    // region Tooltip

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        final TSTMultiblockTooltipBuilder tt = new TSTMultiblockTooltipBuilder();
        // spotless:off
        // #tr tst.machine.SteamBasicGenerator.tooltip.machine_type
        // # Steam generator
        // #zh_CN 蒸汽发电机
        tt.addMachineType(TSTUtils.tr("tst.machine.SteamBasicGenerator.tooltip.machine_type"))
            // #tr tst.machine.SteamBasicGenerator.tooltip.info.01
            // # Converts steam into EU
            // #zh_CN 将蒸汽转换成EU
            .addInfo(TSTUtils.tr("tst.machine.SteamBasicGenerator.tooltip.info.01"))
            // #tr tst.machine.SteamBasicGenerator.tooltip.info.02
            // # Base rate:§6 1L of Steam -> 0.71 EU§7
            // #zh_CN 基础比率:§6 1L 蒸汽 -> 0.71 EU§7
            .addInfo(TSTUtils.tr("tst.machine.SteamBasicGenerator.tooltip.info.02"))
            // #tr tst.machine.SteamBasicGenerator.tooltip.info.03
            // # Fuel Efficiency:§c 142%§7
            // #zh_CN 燃料效率:§c 142%§7
            .addInfo(TSTUtils.tr("tst.machine.SteamBasicGenerator.tooltip.info.03"))
            // #tr tst.machine.SteamBasicGenerator.tooltip.info.04
            // # Accepts 1 to 8 LV dynamo hatches, or a single 1A MV or HV dynamo hatch
            // #zh_CN 兼容1-8个LV动力仓，或1个1A的MV或HV动力仓
            .addInfo(TSTUtils.tr("tst.machine.SteamBasicGenerator.tooltip.info.04"))
            .beginStructureBlock(shapeMain)
            .addInputHatch(TSTSharedLocalization.Structure.textUseBlueprint, 1)
            .addDynamoHatch(TSTSharedLocalization.Structure.textUseBlueprint, 1)
            .toolTipFinisher();
        // spotless:on
        return tt;
    }

    // endregion

}
