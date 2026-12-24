package com.Nxer.TwistSpaceTechnology.common.modularizedMachine;

import static com.Nxer.TwistSpaceTechnology.common.modularizedMachine.ModularizedMachineLogic.ModularizedHatchElement.AllModule;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.HatchElement.OutputHatch;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_OFF;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_OFF_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_ON;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FUSION1_GLOW;
import static gregtech.api.util.GTStructureUtility.chainAllGlasses;
import static gregtech.api.util.GTStructureUtility.ofFrame;
import static tectech.thing.casing.TTCasingsContainer.sBlockCasingsTT;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.ModularizedMachineLogic.MultiExecutionCoreMachineSupportAllModuleBase;
import com.Nxer.TwistSpaceTechnology.common.recipeMap.GTCMRecipe;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import goodgenerator.loader.Loaders;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.HatchElementBuilder;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.common.blocks.BlockCasings4;
import gregtech.common.blocks.BlockCasings8;

@SkipGenerateDescription
public class MM_LargeNeutronOscillator
    extends MultiExecutionCoreMachineSupportAllModuleBase<MM_LargeNeutronOscillator> {

    // #tr name
    // # Large Neutron Oscillator
    // #zh_CN 大型中子振荡器
    public static final String MACHINE_ID = "LargeNeutronOscillator";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final boolean enabled = enable(true);
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    public static boolean isEnabled() {
        return settings().enabled;
    }

    // region Class Constructor
    public MM_LargeNeutronOscillator(int id) {
        super(id, TEXT);
        registerTooltipCredits(ID.NXER);
    }

    public MM_LargeNeutronOscillator(String aName) {
        super(aName, TEXT);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new MM_LargeNeutronOscillator(this.mName);
    }
    // endregion

    // region Structure
    private static final int horizontalOffSet = 3;
    private static final int verticalOffSet = 36;
    private static final int depthOffSet = 1;
    private static final String STRUCTURE_PIECE_MAIN = "main";
    private static IStructureDefinition<MM_LargeNeutronOscillator> STRUCTURE_DEFINITION = null;

    // spotless:off
    private static final String[][] SHAPE_MAIN = new String[][] {
    { "                       ", "           CCCCCCCCCCC ", "           CCCCCCCCCCC ", "           CCCCCCCCCCC ", "           CCCCCCCCCCC ", "           CCCCCCCCCCC ", "           CCCCCCCCCCC ", "           CCCCCCCCCCC ", "           CCCCCCCCCCC ", "           CCCCCCCCCCC ", "           CCCCCCCCCCC ", "           CCCCCCCCCCC ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", "            G       G  ", "           GFFFFFFFFFG ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", " CCCCC      G       G  ", " CCCCC     GFFFFFFFFFG ", " CCCCC      FEFEFEFEF  ", " CCCCC      FFFFFFFFF  ", " CCCCC      FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", " CAAAC      G       G  ", " CDDDC     GFFFFFFFFFG ", " CDDDC      FEFEFEFEF  ", " CDDDC      FFFFFFFFF  ", " CCCCC      FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", " CA~AC      G       G  ", " CDDDC     GFFFFFFFFFG ", " CDDDC      FEFEFEFEF  ", " CDDDC      FFFFFFFFF  ", " CCCCC      FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", " CAAAC      G       G  ", " CDDDC     GFFFFFFFFFG ", " CDDDC      FEFEFEFEF  ", " CDDDC      FFFFFFFFF  ", " CCCCC      FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "            FFFFFFFFF  ", "            FEFEFEFEF  ", "           GFFFFFFFFFG ", "            G       G  ", "                       " },
    { "                       ", " CCCCC     CCCCCCCCCCC ", " CCCCCCCCCCCCCCCCCCCCC ", " CCCCCCCCCCCCCCCCCCCCC ", " CCCCCCCCCCCCCCCCCCCCC ", " CCCCC     CCCCCCCCCCC ", "           CCCCCCCCCCC ", "           CCCCCCCCCCC ", "           CCCCCCCCCCC ", "           CCCCCCCCCCC ", "           CCCCCCCCCCC ", "           CCCCCCCCCCC ", "                       " },
    { "BBBBBBB   BBBBBBBBBBBBB", "BBBBBBBBBBBBBBBBBBBBBBB", "BBBBBBBBBBBBBBBBBBBBBBB", "BBBBBBBBBBBBBBBBBBBBBBB", "BBBBBBBBBBBBBBBBBBBBBBB", "BBBBBBBBBBBBBBBBBBBBBBB", "BBBBBBB   BBBBBBBBBBBBB", "          BBBBBBBBBBBBB", "          BBBBBBBBBBBBB", "          BBBBBBBBBBBBB", "          BBBBBBBBBBBBB", "          BBBBBBBBBBBBB", "          BBBBBBBBBBBBB" } };
    // spotless:on

    @Override
    public IStructureDefinition<MM_LargeNeutronOscillator> getStructureDefinition() {
        if (null == STRUCTURE_DEFINITION) {
            STRUCTURE_DEFINITION = StructureDefinition.<MM_LargeNeutronOscillator>builder()
                .addShape(
                    STRUCTURE_PIECE_MAIN,
                    transpose(
                        // spotless:off
                        SHAPE_MAIN))
                // spotless:on
                .addElement(
                    'A',
                    HatchElementBuilder.<MM_LargeNeutronOscillator>builder()
                        .atLeast(AllModule)
                        .adder(MM_LargeNeutronOscillator::addModularHatchToMachineList)
                        .hint(1)
                        .casingIndex(((BlockCasings4) GregTechAPI.sBlockCasings4).getTextureIndex(1))
                        .buildAndChain(GregTechAPI.sBlockCasings4, 1))
                .addElement(
                    'B',
                    HatchElementBuilder.<MM_LargeNeutronOscillator>builder()
                        .atLeast(Energy.or(ExoticEnergy))
                        .adder(MM_LargeNeutronOscillator::addNormalHatchToMachineList)
                        .hint(2)
                        .casingIndex(((BlockCasings8) GregTechAPI.sBlockCasings8).getTextureIndex(7))
                        .buildAndChain(GregTechAPI.sBlockCasings8, 7))
                .addElement(
                    'C',
                    HatchElementBuilder.<MM_LargeNeutronOscillator>builder()
                        .atLeast(InputHatch, OutputHatch, InputBus, OutputBus)
                        .adder(MM_LargeNeutronOscillator::addNormalHatchToMachineList)
                        .hint(3)
                        .casingIndex(((BlockCasings8) GregTechAPI.sBlockCasings8).getTextureIndex(10))
                        .buildAndChain(GregTechAPI.sBlockCasings8, 10))
                .addElement('D', ofBlock(sBlockCasingsTT, 0))
                .addElement('E', ofBlock(Loaders.speedingPipe, 0))
                .addElement('F', chainAllGlasses())
                .addElement('G', ofFrame(Materials.NaquadahAlloy))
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
    public boolean checkMachineMM(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack,
        List<StructureError> errors) {
        return checkPiece(STRUCTURE_PIECE_MAIN, horizontalOffSet, verticalOffSet, depthOffSet, errors);
    }
    // endregion

    // region Processing Logic

    @Override
    public RecipeMap<?> getRecipeMap() {
        return GTCMRecipe.NeutronActivatorWithEURecipeMap;
    }

    @Override
    public boolean supportsSingleRecipeLocking() {
        return true;
    }

    @Override
    protected boolean canMultiplyModularHatchType() {
        return false;
    }

    // endregion

    // region Textures

    @Override
    public ITexture[] getTexture(IGregTechTileEntity baseMetaTileEntity, ForgeDirection sideDirection,
        ForgeDirection facingDirection, int colorIndex, boolean active, boolean redstoneLevel) {
        return TSTControllerTextures.getTexture(
            sideDirection,
            facingDirection,
            active,
            Textures.BlockIcons.getCasingTextureForId(49),
            OVERLAY_DTPF_OFF,
            OVERLAY_DTPF_OFF_GLOW,
            OVERLAY_DTPF_ON,
            OVERLAY_FUSION1_GLOW);
    }

    // endregion

    // region Tooltip
    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        return TEXT.tooltip()
            // spotless:off
            // #tr
            // # {\WHITE}Modularized Machine {\GRAY}- {\YELLOW}Neutron Activator
            // #zh_CN {\WHITE}模块化机械 {\GRAY}- {\YELLOW}中子活化器
            .addMachineType()
            // #tr
            // # Controller block for the Large Neutron Oscillator
            // #zh_CN 大型中子振荡器的控制器方块
            .addControllerInfo()
            // #tr
            // # {\AQUA}{\UNDERLINE}The more physics you know the less engineering you need.
            // #zh_CN {\AQUA}{\UNDERLINE}掌握的物理学越多， 需要的工程学越少。
            .addInfo(1)

            // #tr
            // # It consumes a lot of electricity to produce large quantities quickly.
            // #zh_CN 通过消耗大量电力来进行快速大批量生产.
            .addInfo(2)

            // #tr
            // # Installing module hatches near the controller block can significantly improve machine performance.
            // #zh_CN 在主机附近安装模块仓室可以显著提升机器性能.
            .addInfo(3)
            .beginStructureBlock(SHAPE_MAIN)
            .addStructureInfo(TSTSharedLocalization.ModularizedMachine.ModularizedMachineSystemDescription01)
            .addStructureInfo(TSTSharedLocalization.ModularizedMachine.ModularizedMachineSystemDescription02)
            .addStructureInfo(TSTSharedLocalization.ModularizedMachine.OverclockControllerDescription)
            .addStructureInfo(TSTSharedLocalization.ModularizedMachine.ParallelControllerDescription)
            .addStructureInfo(TSTSharedLocalization.ModularizedMachine.PowerConsumptionControllerDescription)
            .addStructureInfo(TSTSharedLocalization.ModularizedMachine.SpeedControllerDescription)
            .addStructureInfo(TSTSharedLocalization.ModularizedMachine.ExecutionCoreDescription)
            .addStructureInfo(TSTSharedLocalization.ModularizedMachine.NotMultiplyInstallSameTypeModule)
            .addStructureInfo(TSTSharedLocalization.General.Text_SeparatingLine)

            .addStructureInfo("  " + TSTSharedLocalization.ModularizedMachine.ModularHatch + ": " + TSTSharedLocalization.Structure.textUseBlueprint)
            .addEnergyHatch(TSTSharedLocalization.Structure.textUseBlueprint, 2)
            .addInputHatch(TSTSharedLocalization.Structure.textUseBlueprint, 3)
            .addOutputHatch(TSTSharedLocalization.Structure.textUseBlueprint, 3)
            .addInputBus(TSTSharedLocalization.Structure.textUseBlueprint, 3)
            .addOutputBus(TSTSharedLocalization.Structure.textUseBlueprint, 3)
            .addStructureHint(TSTSharedLocalization.ModularizedMachine.ModularHatchKey, 1)
            .toolTipFinisher();
        // spotless:on
    }

    // endregion

}
