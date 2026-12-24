package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.General.Text_SeparatingLine;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.MachineTooltip.Tooltip_DoNotNeedMaintenance;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.Structure.textFrontBottom;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.Structure.textUseBlueprint;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.HatchElement.OutputHatch;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_GLOW;
import static gregtech.api.util.GTStructureUtility.chainAllGlasses;
import static gregtech.api.util.GTStructureUtility.ofFrame;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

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
import gregtech.common.blocks.BlockCasings4;
import gregtech.common.blocks.BlockCasings8;

@SkipGenerateDescription
public class TST_Scavenger extends GTCM_MultiMachineBase<TST_Scavenger> {

    // #tr name
    // # Scavenger
    // #zh_CN 拾荒者
    public static final String MACHINE_ID = "Scavenger";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final float euMultiplier = power(0.6f);
        public final boolean perfectOverclock = perfectOverclock(false);
        public final float speedPerVoltageTier = speedPerVoltageTier(1.25f);
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public TST_Scavenger(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
        registerTooltipCredits(ID.NXER);
    }

    public TST_Scavenger(String aName) {
        super(aName);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_Scavenger(this.mName);
    }
    // endregion

    // region Structure
    private final int horizontalOffSet = 7;
    private final int verticalOffSet = 8;
    private final int depthOffSet = 0;
    private static final String STRUCTURE_PIECE_MAIN = "mainScavenger";
    private static IStructureDefinition<TST_Scavenger> STRUCTURE_DEFINITION = null;

    // spotless:off
    private final String[][] shapeMain = new String[][]{
        {"               ","     DDDDD     ","   DDDCCCDDD   ","  DDCCCCCCCDD  ","  DCCCCCCCCCD  "," DDCCCCCCCCCDD "," DCCCCCCCCCCCD "," DCCCCCCCCCCCD "," DCCCCCCCCCCCD "," DDCCCCCCCCCDD ","  DCCCCCCCCCD  ","  DDCCCCCCCDD  ","   DDDCCCDDD   ","     DDDDD     ","               "},
        {"               ","     AAAAA     ","   AAEEEEEAA   ","  AEEEEEEEEEA  ","  AEEEEEEEEEA  "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA ","  AEEEEEEEEEA  ","  AEEEEEEEEEA  ","   AAEEEEEAA   ","     AAAAA     ","               "},
        {"               ","     AAAAA     ","   AAEEEEEAA   ","  AEEEEEEEEEA  ","  AEEEEEEEEEA  "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA ","  AEEEEEEEEEA  ","  AEEEEEEEEEA  ","   AAEEEEEAA   ","     AAAAA     ","               "},
        {"               ","     AAAAA     ","   AAEEEEEAA   ","  AEEEEEEEEEA  ","  AEEEEEEEEEA  "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA ","  AEEEEEEEEEA  ","  AEEEEEEEEEA  ","   AAEEEEEAA   ","     AAAAA     ","               "},
        {"               ","     AAAAA     ","   AAEEEEEAA   ","  AEEEEEEEEEA  ","  AEEEEEEEEEA  "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA ","  AEEEEEEEEEA  ","  AEEEEEEEEEA  ","   AAEEEEEAA   ","     AAAAA     ","               "},
        {"               ","     AAAAA     ","   AAEEEEEAA   ","  AEEEEEEEEEA  ","  AEEEEEEEEEA  "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA ","  AEEEEEEEEEA  ","  AEEEEEEEEEA  ","   AAEEEEEAA   ","     AAAAA     ","               "},
        {"               ","     AAAAA     ","   AAEEEEEAA   ","  AEEEEEEEEEA  ","  AEEEEEEEEEA  "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA ","  AEEEEEEEEEA  ","  AEEEEEEEEEA  ","   AAEEEEEAA   ","     AAAAA     ","               "},
        {"               ","     AAAAA     ","   AAEEEEEAA   ","  AEEEEEEEEEA  ","  AEEEEEEEEEA  "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA "," AEEEEEEEEEEEA ","  AEEEEEEEEEA  ","  AEEEEEEEEEA  ","   AAEEEEEAA   ","     AAAAA     ","               "},
        {"     BB~BB     ","   BBBBBBBBB   ","  BBBBBBBBBBB  "," BBBBBBBBBBBBB "," BBBBBBBBBBBBB ","BBBBBBBBBBBBBBB","BBBBBBBBBBBBBBB","BBBBBBBBBBBBBBB","BBBBBBBBBBBBBBB","BBBBBBBBBBBBBBB"," BBBBBBBBBBBBB "," BBBBBBBBBBBBB ","  BBBBBBBBBBB  ","   BBBBBBBBB   ","     BBBBB     "}
    };
    // spotless:on

    @Override
    public IStructureDefinition<TST_Scavenger> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = StructureDefinition.<TST_Scavenger>builder()
                .addShape(STRUCTURE_PIECE_MAIN, transpose(shapeMain))
                .addElement('A', ofBlock(GregTechAPI.sBlockCasings8, 7))
                .addElement(
                    'B',
                    HatchElementBuilder.<TST_Scavenger>builder()
                        .atLeast(OutputBus, OutputHatch, Energy.or(ExoticEnergy))
                        .adder(TST_Scavenger::addToMachineList)
                        .hint(2)
                        .casingIndex(((BlockCasings8) GregTechAPI.sBlockCasings8).getTextureIndex(7))
                        .buildAndChain(GregTechAPI.sBlockCasings8, 7))
                .addElement(
                    'C',
                    HatchElementBuilder.<TST_Scavenger>builder()
                        .atLeast(InputBus, InputHatch)
                        .adder(TST_Scavenger::addToMachineList)
                        .hint(1)
                        .casingIndex(((BlockCasings8) GregTechAPI.sBlockCasings8).getTextureIndex(7))
                        .buildAndChain(chainAllGlasses(), ofBlock(GregTechAPI.sBlockCasings4, 14)))
                .addElement(
                    'D',
                    HatchElementBuilder.<TST_Scavenger>builder()
                        .atLeast(InputBus, InputHatch)
                        .adder(TST_Scavenger::addToMachineList)
                        .hint(1)
                        .casingIndex(((BlockCasings4) GregTechAPI.sBlockCasings4).getTextureIndex(14))
                        .buildAndChain(GregTechAPI.sBlockCasings4, 14))
                .addElement('E', ofFrame(Materials.Osmiridium))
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
        if (!checkPiece(STRUCTURE_PIECE_MAIN, horizontalOffSet, verticalOffSet, depthOffSet, errors)) return;
        this.speedBonus = (float) Math.pow(1d / settings().speedPerVoltageTier, getTotalPowerTier());
    }
    // endregion

    // region Processing Logic

    @Override
    public RecipeMap<?> getRecipeMap() {
        return RecipeMaps.sifterRecipes;
    }

    @Override
    public UITexture[] getMachineModeIcons() {
        return new UITexture[0];
    }

    @Override
    public int getMaxParallelRecipes() {
        return Integer.MAX_VALUE;
    }

    @Override
    protected float getEuModifier() {
        return settings().euMultiplier;
    }

    @Override
    protected boolean isEnablePerfectOverclock() {
        return settings().perfectOverclock;
    }

    @Override
    public boolean supportsInputSeparation() {
        return false;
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
            Textures.BlockIcons.getCasingTextureForId(183),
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
        var tt = TEXT.tooltip();
        // spotless:off
        // #tr
        // # Sifter
        // #zh_CN 筛选机
        tt.addMachineType()
            // #tr
            // # Controller block for the Scavenger
            // #zh_CN 拾荒者的控制器方块
            .addControllerInfo()
            // #tr
            // # {\BOLD}I like pigs. Dogs look up to us. Cats look down on us. Pigs treat us as equals.
            // #zh_CN {\BOLD}我喜欢猪. 狗崇拜人类. 猫鄙视人类. 猪对我们一视同仁.
            .addInfo(1)
            // #tr
            // # Has parallel equivalent to Perfect Overclock.
            // #zh_CN 拥有与无损超频等效的并行.
            .addInfo(2)
            // #tr
            // # Only uses {\RED}%s{\GRAY} of the EU/t normally required.
            // #zh_CN 只需要使用配方要求功率的{\RED}%s{\GRAY} .
            .addInfo(3, MachineText.percent(cfg.euMultiplier))
            // #tr
            // # Additional {\RED}%s{\GRAY} reduction in time per Voltage Tier, multiplication calculus.
            // #zh_CN 电压每提高1级, 额外降低{\RED}%s{\GRAY}配方耗时, 叠乘计算.
            .addInfo(4, MachineText.durationReduction(cfg.speedPerVoltageTier));
        if (cfg.perfectOverclock) {
            // #tr
            // # Enables Perfect Overclocking.
            // #zh_CN 启用无损超频.
            tt.addInfo(5);
        }
        tt.beginStructureBlock(shapeMain)
            .addController(textFrontBottom)
            .addInputHatch(textUseBlueprint, 1)
            .addOutputHatch(textUseBlueprint, 2)
            .addInputBus(textUseBlueprint, 1)
            .addOutputBus(textUseBlueprint, 2)
            .addEnergyHatch(textUseBlueprint, 2)
            .addStructureInfo(Text_SeparatingLine)
            .addStructureInfo(Tooltip_DoNotNeedMaintenance)
            .toolTipFinisher();
        // spotless:on
        return tt;
    }

    // endregion

}
