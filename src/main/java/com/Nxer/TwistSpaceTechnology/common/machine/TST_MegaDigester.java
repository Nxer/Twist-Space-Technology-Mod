package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.Structure.textFrontBottom;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.onElementPass;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.Maintenance;
import static gregtech.api.enums.HatchElement.Muffler;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.HatchElement.OutputHatch;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_OIL_CRACKER;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_OIL_CRACKER_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_OIL_CRACKER_ACTIVE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_OIL_CRACKER_GLOW;
import static gregtech.api.util.GTStructureUtility.activeCoils;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;
import static gregtech.api.util.GTStructureUtility.ofCoil;

import java.util.List;

import javax.annotation.Nonnull;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.processingLogics.GTCM_ProcessingLogic;
import com.Nxer.TwistSpaceTechnology.common.misc.OverclockType;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTMultiblockTooltipBuilder;
import com.cleanroommc.modularui.drawable.UITexture;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import gregtech.api.casing.Casings;
import gregtech.api.enums.HeatingCoilLevel;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.common.misc.GTStructureChannels;
import gtnhlanth.api.recipe.LanthanidesRecipeMaps;

@SkipGenerateDescription
public class TST_MegaDigester extends GTCM_MultiMachineBase<TST_MegaDigester> {

    // #tr name
    // # Mega Digester
    // #zh_CN 巨型煮解池
    public static final String MACHINE_ID = "MegaDigester";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final boolean enabled = enable(true);
        public final int parallel = parallel("parallel", 2147483640, Integer.MAX_VALUE);
        public final boolean perfectOverclock = perfectOverclock(true);
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public TST_MegaDigester(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
        registerTooltipCredits(ID.LONEI);
    }

    public TST_MegaDigester(String aName) {
        super(aName);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_MegaDigester(this.mName);
    }
    // endregion

    // region Structure
    private static final String STRUCTURE_PIECE_MAIN = "mainMegaDigester";
    private static final int horizontalOffSet = 6;
    private static final int verticalOffSet = 5;
    private static final int depthOffSet = 0;
    private static IStructureDefinition<TST_MegaDigester> STRUCTURE_DEFINITION = null;

    // spotless:off
    private final String[][] shapeMain = new String[][]{
        { "             ", "   BBBBBBB   ", "  BEAAAAAEB  ", " BEA     AEB ", " BA       AB ", " BA       AB ", " BA       AB ", " BA       AB ", " BA       AB ", " BEA     AEB ", "  BEAAAAAEB  ", "   BEEBBBB   ", "             " },
        { "             ", "  BFFFFFFFB  ", " BBEDDDDDEBB ", " FED     DEF ", " FD       DF ", " FD       DF ", " FD       DF ", " FD       DF ", " FD       DF ", " FED     DEF ", " BBEDDDDDEBB ", "  BFFFFFFFB  ", "             " },
        { "             ", "  BBBBBBBBB  ", " BBEDDDDDEBB ", " BED     DEB ", " BD       DB ", " BD       DB ", " BD       DB ", " BD       DB ", " BD       DB ", " BED     DEB ", " BBEDDDDDEBB ", "  BBBBBBBBB  ", "             " },
        { "  BBBBBBBBB  ", " BBBBBBBBBBB ", "BBBEDDDDDEBBB", "BBED     DEBB", "BBD       DBB", "BBD       DBB", "BBD       DBB", "BBD       DBB", "BBD       DBB", "BBED     DEBB", "BBBEDDDDDEBBB", " BBBBBBBBBBB ", "  BBBBBBBBB  " },
        { "  BGGGGGGGB  ", " BBBBBBBBBBB ", "BBBAAAAAAABBB", "GBACCCCCCCABG", "GBAHHHHHHHABG", "GBACCCCCCHABG", "GBAHHHHHHHABG", "GBAHCCCCCCABG", "GBAHHHHHHHABG", "GBACCCCCCCABG", "BBBAAAAAAABBB", " BBBBBBBBBBB ", "  BGGGGGGGB  " },
        { "  BBBB~BBBB  ", " BBBBBBBBBBB ", "BBBBBBBBBBBBB", "BBBBBBBBBBBBB", "BBBBBBBBBBBBB", "BBBBBBBBBBBBB", "BBBBBBBBBBBBB", "BBBBBBBBBBBBB", "BBBBBBBBBBBBB", "BBBBBBBBBBBBB", "BBBBBBBBBBBBB", " BBBBBBBBBBB ", "  BBBBBBBBB  " }
    };
    // spotless:on

    private int casingAmount = 0;
    private HeatingCoilLevel coilLevel = HeatingCoilLevel.None;

    @Override
    public IStructureDefinition<TST_MegaDigester> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = StructureDefinition.<TST_MegaDigester>builder()
                .addShape(STRUCTURE_PIECE_MAIN, transpose(shapeMain))
                .addElement('A', Casings.HeatProofMachineCasing.asElement())
                .addElement(
                    'B',
                    buildHatchAdder(TST_MegaDigester.class)

                        .atLeast(
                            InputHatch.or(OutputHatch)
                                .or(InputBus)
                                .or(OutputBus)
                                .or(Maintenance)
                                .or(Muffler)
                                .or(Energy)
                                .or(ExoticEnergy))
                        .casingIndex(48)
                        .hint(1)
                        .buildAndChain(
                            onElementPass(
                                TST_MegaDigester::onCasingAdded,
                                Casings.RobustTungstenSteelMachineCasing.asElement())))
                .addElement('C', Casings.CleanStainlessSteelMachineCasing.asElement())
                .addElement(
                    'D',
                    GTStructureChannels.HEATING_COIL
                        .use(activeCoils(ofCoil(TST_MegaDigester::setCoilLevel, TST_MegaDigester::getCoilLevel))))
                .addElement('E', Casings.SuperAirFilterTurbineCasing.asElement())
                .addElement('F', Casings.SuperAirFilterVentCasing.asElement())
                .addElement('G', Casings.IncoloyDSFluidContainmentBlock.asElement())
                .addElement('H', Casings.ReinforcedPlasmaTurbineCasing.asElement())
                .build();
        }
        return STRUCTURE_DEFINITION;
    }

    private void onCasingAdded() {
        casingAmount++;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        buildPiece(STRUCTURE_PIECE_MAIN, stackSize, hintsOnly, horizontalOffSet, verticalOffSet, depthOffSet);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (this.mMachine) return -1;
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
        repairMachine();
        casingAmount = 0;
        coilLevel = HeatingCoilLevel.None;
        if (!checkPiece(STRUCTURE_PIECE_MAIN, horizontalOffSet, verticalOffSet, depthOffSet, errors)) return;
        checkCasingMin(errors, casingAmount, 300);
    }

    public HeatingCoilLevel getCoilLevel() {
        return coilLevel;
    }

    public void setCoilLevel(HeatingCoilLevel coilLevel) {
        this.coilLevel = coilLevel;
    }
    // endregion

    // region Processing Logic

    @Override
    public RecipeMap<?> getRecipeMap() {
        return LanthanidesRecipeMaps.digesterRecipes;
    }

    @Override
    public UITexture[] getMachineModeIcons() {
        return new UITexture[0];
    }

    @Override
    public int getMaxParallelRecipes() {
        return settings().parallel;
    }

    @Override
    protected boolean isEnablePerfectOverclock() {
        return settings().perfectOverclock;
    }

    // Initial speed is 100%, and each coil tier adds another 100%.
    @Override
    protected float getSpeedBonus() {
        return 1F / (coilLevel.getTier() + 1);
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new GTCM_ProcessingLogic() {

            @Nonnull
            @Override
            public CheckRecipeResult process() {
                setEuModifier(getEuModifier());
                setSpeedBonus(getSpeedBonus());
                setOverclockType(
                    isEnablePerfectOverclock() ? OverclockType.PerfectOverclock : OverclockType.NormalOverclock);
                return super.process();
            }

            @Nonnull
            @Override
            protected CheckRecipeResult validateRecipe(@Nonnull GTRecipe recipe) {
                return recipe.mSpecialValue <= getCoilLevel().getHeat() ? CheckRecipeResultRegistry.SUCCESSFUL
                    : CheckRecipeResultRegistry.insufficientHeat(recipe.mSpecialValue);
            }

        }.setMaxParallelSupplier(this::getTrueParallel);
    }

    @Override
    public int getPollutionPerSecond(ItemStack aStack) {
        return 0;
    }
    // endregion

    // region Textures

    @Override
    public ITexture[] getTexture(IGregTechTileEntity aBaseMetaTileEntity, ForgeDirection side, ForgeDirection aFacing,
        int colorIndex, boolean aActive, boolean redstoneLevel) {
        return TSTControllerTextures.getTexture(
            side,
            aFacing,
            aActive,
            Textures.BlockIcons.getCasingTextureForId(48),
            OVERLAY_FRONT_OIL_CRACKER,
            OVERLAY_FRONT_OIL_CRACKER_GLOW,
            OVERLAY_FRONT_OIL_CRACKER_ACTIVE,
            OVERLAY_FRONT_OIL_CRACKER_ACTIVE_GLOW);
    }

    // endregion

    // region Tooltip

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        final TSTMultiblockTooltipBuilder tt = TEXT.tooltip();
        // spotless:off
        // #tr
        // # Digester
        // #zh_CN 煮解池
        tt.addMachineType()
            // #tr
            // # Controller block for the Mega Digester
            // #zh_CN 巨型煮解池的控制方块
            .addControllerInfo()
            // #tr
            // # §6All things dissolve, all slurries boil.§7
            // #zh_CN §6万物溶解，群浆沸腾§7
            .addInfo(1);
        if (settings().perfectOverclock) {
            // #tr
            // # Performs {\LIGHT_PURPLE}Perfect Overclocking{\GRAY}.
            // #zh_CN 执行§d无损超频§7.
            tt.addInfo(2);
        }
        // #tr
        // # Initial speed is {\AQUA}100%{\GRAY}, each coil tier adds {\AQUA}100%{\GRAY} speed.
        // #zh_CN 初始速度为§b100%§7，每提升一级线圈等级增加§b100%§7速度.
        tt.addInfo(3)
            // #tr
            // # Max parallel: %s
            // #zh_CN 最大并行: %s
            .addInfo(4, settings().parallel)
            .beginStructureBlock(13, 6, 13, true)
            .addController(textFrontBottom)
            .addCasing("300-370", Casings.RobustTungstenSteelMachineCasing.getLocalizedName(), false)
            .addCasing("52", Casings.HeatProofMachineCasing.getLocalizedName(), false)
            .addCasing("72", TSTUtils.tr("GT5U.MBTT.Tiers.Coil"), false)
            .addCasing("26", Casings.CleanStainlessSteelMachineCasing.getLocalizedName(), false)
            .addCasing("34", Casings.SuperAirFilterTurbineCasing.getLocalizedName(), false)
            .addCasing("28", Casings.SuperAirFilterVentCasing.getLocalizedName(), false)
            .addCasing("28", Casings.IncoloyDSFluidContainmentBlock.getLocalizedName(), false)
            .addCasing("23", Casings.ReinforcedPlasmaTurbineCasing.getLocalizedName(), false)
            // #tr
            // # Any Robust Tungstensteel Casing
            // #zh_CN 任意钨钢机械方块
            .addEnergyHatch("0+", TEXT.structure(1), 1)
            .addMaintenanceHatch("0+", TEXT.structure(1), 1)
            .addMufflerHatch("0+", TEXT.structure(1), 1)
            .addInputAny("0+", TEXT.structure(1), 1)
            .addOutputAny("0+", TEXT.structure(1), 1)
            .addStructureInfo("")
            .addSubChannel(GTStructureChannels.HEATING_COIL)
            .toolTipFinisher();
        // spotless:on
        return tt;
    }

    // endregion

}
