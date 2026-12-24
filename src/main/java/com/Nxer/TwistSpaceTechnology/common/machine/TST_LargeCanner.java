package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.HatchElement.OutputHatch;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ASSEMBLY_LINE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ASSEMBLY_LINE_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ASSEMBLY_LINE_ACTIVE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ASSEMBLY_LINE_GLOW;
import static gregtech.api.util.GTStructureUtility.ofFrame;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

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

import goodgenerator.loader.Loaders;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.HatchElementBuilder;
import gregtech.api.util.MultiblockTooltipBuilder;

@SkipGenerateDescription
public class TST_LargeCanner extends GTCM_MultiMachineBase<TST_LargeCanner> {

    // #tr name
    // # Large Canner
    // #zh_CN 大型装罐机
    public static final String MACHINE_ID = "LargeCanner";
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
    public TST_LargeCanner(int id) {
        super(id, TEXT);
        registerTooltipCredits(new ID[] { ID.SNOW_DREAM, ID.NXER });
    }

    public TST_LargeCanner(String aName) {
        super(aName, TEXT);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_LargeCanner(this.mName);
    }
    // endregion

    // region Structure
    private static final String STRUCTURE_PIECE_MAIN = "LargeCanner_main";
    private static final int horizontalOffSet = 6;
    private static final int verticalOffSet = 15;
    private static final int depthOffSet = 0;
    private static IStructureDefinition<TST_LargeCanner> STRUCTURE_DEFINITION = null;

    // spotless:off
    private final String[][] shapeMain = new String[][]{
        {"    BBBBB    ","  BBCCCCCBB  "," BBCCCCCCCBB "," BCCCCCCCCCB ","BCCCCCCCCCCCB","BCCCCCCCCCCCB","BCCCCCCCCCCCB","BCCCCCCCCCCCB","BCCCCCCCCCCCB"," BCCCCCCCCCB "," BBCCCCCCCBB ","  BBCCCCCBB  ","    BBBBB    "},
        {"    BBBBB    ","  BB  G  BB  "," BB   G   BB "," B    G    B ","B     G     B","B     G     B","BGGGGG GGGGGB","B     G     B","B     G     B"," B    G    B "," BB   G   BB ","  BB  G  BB  ","    BBBBB    "},
        {"    BBBBB    ","  BB     BB  "," BB       BB "," B         B ","B           B","B     G     B","B    G G    B","B     G     B","B           B"," B         B "," BB       BB ","  BB     BB  ","    BBBBB    "},
        {"    KKKKK    ","  KK     KK  "," KK       KK "," K         K ","K           K","K     G     K","K    G G    K","K     G     K","K           K"," K         K "," KK       KK ","  KK     KK  ","    KKKKK    "},
        {"             ","   K     K   ","             "," K         K ","             ","      G      ","     G G     ","      G      ","             "," K         K ","             ","   K     K   ","             "},
        {"             ","   K     K   ","             "," K         K ","             ","      G      ","     G G     ","      G      ","             "," K         K ","             ","   K     K   ","             "},
        {"             ","   K     K   ","             "," K         K ","             ","     RRR     ","     R R     ","     RRR     ","             "," K         K ","             ","   K     K   ","             "},
        {"             ","   K     K   ","             "," K         K ","     RRR     ","    R   R    ","    R   R    ","    R   R    ","     RRR     "," K         K ","             ","   K     K   ","             "},
        {"    KKKKK    ","  KK     KK  "," K         K "," K         K ","K    RRR    K","K   R   R   K","K   R   R   K","K   R   R   K","K    RRR    K"," K         K "," K         K ","  KK     KK  ","    KKKKK    "},
        {"             ","   K     K   ","             "," K         K ","     RRR     ","    R   R    ","    R   R    ","    R   R    ","     RRR     "," K         K ","             ","   K     K   ","             "},
        {"             ","   K     K   ","             "," K         K ","             ","     RRR     ","     R R     ","     RRR     ","             "," K         K ","             ","   K     K   ","             "},
        {"             ","   K     K   ","             "," K         K ","             ","      G      ","     G G     ","      G      ","             "," K         K ","             ","   K     K   ","             "},
        {"             ","   K     K   ","             "," K         K ","             ","      G      ","     G G     ","      G      ","             "," K         K ","             ","   K     K   ","             "},
        {"    BBBBB    ","  BB     BB  "," BB       BB "," B         B ","B           B","B     G     B","B    G G    B","B     G     B","B           B"," B         B "," BB       BB ","  BB     BB  ","    BBBBB    "},
        {"    BBBBB    ","  BB     BB  "," BB       BB "," B         B ","B           B","B     G     B","B    G G    B","B     G     B","B           B"," B         B "," BB       BB ","  BB     BB  ","    BBBBB    "},
        {"    BB~BB    ","  BB  G  BB  "," BB   G   BB "," B    G    B ","B     G     B","B     G     B","BGGGGG GGGGGB","B     G     B","B     G     B"," B    G    B "," BB   G   BB ","  BB  G  BB  ","    BBBBB    "},
        {"    BBBBB    ","  BBCCCCCBB  "," BBCCCCCCCBB "," BCCCCCCCCCB ","BCCCCCCCCCCCB","BCCCCCCCCCCCB","BCCCCCCCCCCCB","BCCCCCCCCCCCB","BCCCCCCCCCCCB"," BCCCCCCCCCB "," BBCCCCCCCBB ","  BBCCCCCBB  ","    BBBBB    "}
    };
    // spotless:on

    @Override
    public IStructureDefinition<TST_LargeCanner> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = IStructureDefinition.<TST_LargeCanner>builder()
                .addShape(STRUCTURE_PIECE_MAIN, transpose(shapeMain))
                .addElement('G', ofBlock(GregTechAPI.sBlockCasings2, 15))
                .addElement('K', ofFrame(Materials.NaquadahAlloy))
                .addElement('C', ofBlock(GregTechAPI.sBlockCasings8, 0))
                .addElement('R', ofBlock(Loaders.MAR_Casing, 0))
                .addElement(
                    'B',
                    HatchElementBuilder.<TST_LargeCanner>builder()
                        .atLeast(InputHatch, OutputHatch, InputBus, OutputBus, Energy.or(ExoticEnergy))
                        .adder(TST_LargeCanner::addToMachineList)
                        .hint(1)
                        .casingIndex(48)
                        .buildAndChain(GregTechAPI.sBlockCasings4, 0))
                .build();
        }
        return STRUCTURE_DEFINITION;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        repairMachine();
        buildPiece(STRUCTURE_PIECE_MAIN, stackSize, hintsOnly, horizontalOffSet, verticalOffSet, depthOffSet);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (this.mMachine) return -1;
        return this.survivalBuildPiece(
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
        checkPiece(STRUCTURE_PIECE_MAIN, horizontalOffSet, verticalOffSet, depthOffSet, errors);
    }
    // endregion

    // region Processing Logic

    // process
    @Override
    public RecipeMap<?> getRecipeMap() {
        return RecipeMaps.cannerRecipes;
    }

    @Override
    public int getMaxParallelRecipes() {
        return Integer.MAX_VALUE;
    }

    @Override
    protected boolean isEnablePerfectOverclock() {
        return true;
    }

    // endregion

    // region NBT

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);
        aNBT.setBoolean("fluidMode", machineMode == 1);
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);
        machineMode = aNBT.getBoolean("fluidMode") ? 1 : 0;
    }

    // endregion

    // region Textures

    @Override
    public ITexture[] getTexture(IGregTechTileEntity aBaseMetaTileEntity, ForgeDirection side, ForgeDirection facing,
        int aColorIndex, boolean aActive, boolean aRedstone) {
        return TSTControllerTextures.getTexture(
            side,
            facing,
            aActive,
            Textures.BlockIcons.getCasingTextureForId(48),
            OVERLAY_FRONT_ASSEMBLY_LINE,
            OVERLAY_FRONT_ASSEMBLY_LINE_GLOW,
            OVERLAY_FRONT_ASSEMBLY_LINE_ACTIVE,
            OVERLAY_FRONT_ASSEMBLY_LINE_ACTIVE_GLOW);
    }

    // endregion

    // region Tooltip

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        final TSTMultiblockTooltipBuilder tt = new TSTMultiblockTooltipBuilder();
        // spotless:off
        // #tr tst.machine.LargeCanner.tooltip.machine_type
        // # Fluid/Solid Canner
        // #zh_CN 流体/固体装罐机
        tt.addMachineType(TSTUtils.tr("tst.machine.LargeCanner.tooltip.machine_type"))
            // #tr tst.machine.LargeCanner.tooltip.controller
            // # Controller block for the Large Canner
            // #zh_CN 大型灌装机的控制方块
            .addInfo(TSTUtils.tr("tst.machine.LargeCanner.tooltip.controller"))
            // #tr tst.machine.LargeCanner.tooltip.info.01
            // # "Use unimaginable force to press items into containers!"
            // #zh_CN "使用超乎想象的力量把物品压入容器中！”
            .addInfo(TSTUtils.tr("tst.machine.LargeCanner.tooltip.info.01"))
            // #tr tst.machine.LargeCanner.tooltip.info.02
            // # Having almost infinite parallelism!
            // #zh_CN 拥有近乎无限的并行！
            .addInfo(TSTUtils.tr("tst.machine.LargeCanner.tooltip.info.02"))
            // #tr tst.machine.LargeCanner.tooltip.info.03
            // # Please use a screwdriver to switch modes.
            // #zh_CN 请使用螺丝刀来切换模式。
            .addInfo(TSTUtils.tr("tst.machine.LargeCanner.tooltip.info.03"))
            .beginStructureBlock(shapeMain)
            .addInputBus(TSTSharedLocalization.Structure.textUseBlueprint)
            .addOutputBus(TSTSharedLocalization.Structure.textUseBlueprint)
            .addInputHatch(TSTSharedLocalization.Structure.textUseBlueprint)
            .addOutputHatch(TSTSharedLocalization.Structure.textUseBlueprint)
            .addEnergyHatch(TSTSharedLocalization.Structure.textUseBlueprint)
            .toolTipFinisher();
        // spotless:on
        return tt;
    }

    // endregion

}
