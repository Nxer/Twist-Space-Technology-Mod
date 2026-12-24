package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.MetaBlockCasing01;
import static com.Nxer.TwistSpaceTechnology.common.misc.StructureErrorDefs.SimpleStructureErrors.multi_Amp_hatch_incompatible;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.Structure.textAnyCasing;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.Structure.textFrontCenter;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.onElementPass;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.Maintenance;
import static gregtech.api.enums.HatchElement.Muffler;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.casingTexturePages;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import com.Nxer.TwistSpaceTechnology.common.init.TstBlocks;
import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.cleanroommc.modularui.drawable.UITexture;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTUtility;
import gregtech.api.util.HatchElementBuilder;
import gregtech.api.util.MultiblockTooltipBuilder;

@SkipGenerateDescription
public class TST_IndustrialMagnetarSeparator extends GTCM_MultiMachineBase<TST_IndustrialMagnetarSeparator> {

    // #tr name
    // # Industrial Magnetar Separator
    // #zh_CN 工业电磁离析机
    public static final String MACHINE_ID = "IndustrialMagnetarSeparator";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final boolean enabled = enable(true);
        public final int parallelMultiplier = integer(
            "parallelMultiplier",
            4,
            1,
            Integer.MAX_VALUE - 1,
            "Parallel multiplier | 并行倍率");
        public final float speedMultiplier = speed(4f);
        public final float euMultiplier = power(0.8f);
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public TST_IndustrialMagnetarSeparator(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
        registerTooltipCredits(ID.GODERIUM);
    }

    public TST_IndustrialMagnetarSeparator(String aName) {
        super(aName);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_IndustrialMagnetarSeparator(this.mName);
    }
    // endregion

    // region Structure
    private static final String STRUCTURE_PIECE_MAIN = "STRUCTURE_PIECE_MAIN";
    private final int horizontalOffSet = 1, verticalOffSet = 1, depthOffSet = 0;
    private static IStructureDefinition<TST_IndustrialMagnetarSeparator> STRUCTURE_DEFINITION = null;

    // spotless:off
    protected final String[][] STRUCTURE = new String[][] {
        { "CCC", "CCC", "CCC" },
        { "C~C", "C-C", "CCC" },
        { "CCC", "CCC", "CCC" } };
    // spotless:on

    @Override
    public IStructureDefinition<TST_IndustrialMagnetarSeparator> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = StructureDefinition.<TST_IndustrialMagnetarSeparator>builder()
                .addShape(STRUCTURE_PIECE_MAIN, transpose(STRUCTURE))
                .addElement(
                    'C',
                    HatchElementBuilder.<TST_IndustrialMagnetarSeparator>builder()
                        .atLeast(InputBus, OutputBus, Maintenance, Muffler, Energy)
                        .adder(TST_IndustrialMagnetarSeparator::addToMachineList)
                        .hint(1)
                        .casingIndex(TstBlocks.MetaBlockCasing01.getTextureIndex(8))
                        .buildAndChain(onElementPass(x -> ++x.mCasing, ofBlock(TstBlocks.MetaBlockCasing01, 8))))
                .build();
        }
        return STRUCTURE_DEFINITION;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        buildPiece(STRUCTURE_PIECE_MAIN, stackSize, hintsOnly, horizontalOffSet, verticalOffSet, depthOffSet);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        int realBudget = elementBudget >= 200 ? elementBudget : Math.min(200, elementBudget * 5);
        return survivalBuildPiece(
            STRUCTURE_PIECE_MAIN,
            stackSize,
            horizontalOffSet,
            verticalOffSet,
            depthOffSet,
            realBudget,
            env,
            false,
            true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack, List<StructureError> errors) {
        mCasing = 0;
        if (!checkPiece(STRUCTURE_PIECE_MAIN, horizontalOffSet, verticalOffSet, depthOffSet, errors)) return;
        checkCasingMin(errors, mCasing, 9);
        checkHasMaintenanceHatch(errors);
        checkHasMufflerHatch(errors);
        if (!mExoticEnergyHatches.isEmpty()) {
            errors.add(multi_Amp_hatch_incompatible);
        }
    }
    // endregion

    // region Processing Logic
    int mCasing = 0;

    @Override
    public RecipeMap<?> getRecipeMap() {
        return RecipeMaps.electroMagneticSeparatorRecipes;
    }

    @Override
    public UITexture[] getMachineModeIcons() {
        return new UITexture[0];
    }

    @Override
    public int getMaxParallelRecipes() {
        return settings().parallelMultiplier * GTUtility.getTier(this.getMaxInputVoltage());
    }

    @Override
    protected float getEuModifier() {
        return settings().euMultiplier;
    }

    @Override
    protected float getSpeedBonus() {
        return 1f / settings().speedMultiplier;
    }

    @Override
    protected boolean isEnablePerfectOverclock() {
        return false;
    }

    @Override
    public int getPollutionPerSecond(final ItemStack aStack) {
        return 300;
    }

    public boolean checkHatch() {
        return mMaintenanceHatches.size() <= 1 && (this.getPollutionPerSecond(null) <= 0 || !mMufflerHatches.isEmpty())
            && mExoticEnergyHatches.isEmpty();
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
            casingTexturePages[115][MetaBlockCasing01.getTextureIndexInPage(8)],
            OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE,
            OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_GLOW,
            OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE,
            OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE_GLOW);
    }

    // endregion

    // region Tooltip

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        var cfg = settings();
        return TEXT.tooltip()
            // spotless:off
            // #tr
            // # Electromagnetic Separator
            // #zh_CN 电磁离析机
            .addMachineType()
            // #tr
            // # Controller block for the Industrial Magnetar Separator
            // #zh_CN 工业电磁离析机的控制方块
            .addControllerInfo()
            // #tr
            // # %s faster than using single block machines of the same voltage
            // #zh_CN 比相同电压的单方块机器快%s
            .addInfo(1, MachineText.percent(cfg.speedMultiplier - 1f))
            // #tr
            // # Only uses %s of the EU/t normally required
            // #zh_CN 只需要使用配方要求功率的%s
            .addInfo(2, MachineText.percent(cfg.euMultiplier))
            // #tr
            // # Processes %s items per voltage tier
            // #zh_CN 每提升一个电压等级，每次运行可以多处理%s个物品
            .addInfo(3, cfg.parallelMultiplier)
            .addPollutionAmount(300)
            .beginStructureBlock(STRUCTURE)
            // #tr
            // # §69x §7Anti-Magnetic Casing (minimum)
            // #zh_CN 剩余方块为§7抗磁机械方块§r(至少§69§r个！)
            .addStructureInfo(1)
            .addController(textFrontCenter)
            .addInputBus(textAnyCasing, 1)
            .addOutputBus(textAnyCasing, 1)
            .addEnergyHatch(textAnyCasing, 1)
            .addMaintenanceHatch(textAnyCasing, 1)
            .addMufflerHatch(textAnyCasing, 1)
            .toolTipFinisher();
        // spotless:on
    }

    // endregion

}
