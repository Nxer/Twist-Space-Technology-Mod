package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.common.machine.ValueEnum.SPACE_ELEVATOR_BASE_CASING_INDEX;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_MAX;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofChain;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_OFF;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_OFF_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_ON;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FUSION1_GLOW;
import static gregtech.api.util.GTStructureUtility.chainAllGlasses;
import static gregtech.api.util.GTStructureUtility.ofFrame;
import static gregtech.common.misc.WirelessNetworkManager.addEUToGlobalEnergyMap;
import static tectech.thing.casing.TTCasingsContainer.sBlockCasingsTT;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology;
import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization;
import com.cleanroommc.modularui.drawable.UITexture;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import bartworks.API.BorosilicateGlass;
import bwcrossmod.galacticgreg.VoidMinerUtility;
import galacticgreg.api.ModDimensionDef;
import galacticgreg.api.enums.DimensionDef;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.objects.XSTR;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTUtility;
import gregtech.api.util.HatchElementBuilder;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.shutdown.ShutDownReasonRegistry;

@SkipGenerateDescription
public class TST_StarcoreMiner extends GTCM_MultiMachineBase<TST_StarcoreMiner> {

    // #tr name
    // # Starcore Miner
    // #zh_CN 星核钻机
    public static final String MACHINE_ID = "StarcoreMiner";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final boolean enabled = enable(true);
        public final int heightLimit = integer("heightLimit", 24, 1, 255, "Mining pipe target height | 采矿管道目标高度");
        public final int oreStackSize = integer(
            "oreStackSize",
            131072,
            1,
            Integer.MAX_VALUE,
            "Ore amount per output stack | 每组矿石产量");
        public final int oreStacks = integer("oreStacks", 24, 1, Integer.MAX_VALUE, "Ore stacks per cycle | 每周期矿石组数");
        public final int eut = integer(
            "eut",
            (int) RECIPE_MAX,
            1,
            Integer.MAX_VALUE,
            "Mining energy per tick | 采矿每刻耗电");
        public final int miningTicks = integer(
            "miningTicks",
            128,
            1,
            Integer.MAX_VALUE,
            "Mining cycle in ticks | 采矿周期 (刻)");
        public final boolean debug = bool("debug", false, "Enable debug mode | 启用调试模式");
        public final boolean checkMiningPipe = bool("checkMiningPipe", true, "Check mining pipe structure | 检查采矿管道结构");
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public TST_StarcoreMiner(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
        registerTooltipCredits(ID.NXER);
    }

    public TST_StarcoreMiner(String aName) {
        super(aName);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_StarcoreMiner(this.mName);
    }
    // endregion

    // region Structure
    private static final int horizontalOffSetMain = 10;
    private static final int verticalOffSetMain = 22;
    private static final int depthOffSetMain = 1;
    private static final int horizontalOffSetMiddle = 4;
    private static final int verticalOffSetMiddle = -4;
    private static final int depthOffSetMiddle = -15;
    private static final int horizontalOffSetEnd = 0;
    private static final int depthOffSetEnd = -19;
    private static final String STRUCTURE_PIECE_MAIN = "mainStarcoreMiner";
    private static final String STRUCTURE_PIECE_MIDDLE = "middleStarcoreMiner";
    private static final String STRUCTURE_PIECE_END = "endStarcoreMiner";
    private static IStructureDefinition<TST_StarcoreMiner> STRUCTURE_DEFINITION;

    @Override
    public IStructureDefinition<TST_StarcoreMiner> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = StructureDefinition.<TST_StarcoreMiner>builder()
                // spotless:off
                .addShape(
                    STRUCTURE_PIECE_MAIN,
                    transpose(
                        new String[][]{
                            {"        GGGGG        ","       GGGGGGG       ","      GGGGGGGGG      ","      GGGGGGGGG      ","      GGGGGGGGG      ","      GGGGGGGGG      ","      GGGGGGGGG      ","       GGGGGGG       ","        GGGGG        ","        GGGGG        ","        GGGGG        ","        GGGGG        ","        GGGGG        ","        GGGGG        ","        GGGGG        ","        GGGGG        ","        GGGGG        ","        GGGGG        ","        GGGGG        ","        GGGGG        ","        GGGGG        ","        GGGGG        ","        GGGGG        ","        GGGGG        ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HGIGH        ","        GGIGG        ","         AIA         ","         AIA         ","         AIA         ","         AIA         ","         AIA         ","         AIA         ","         AIA         ","         AIA         ","         AIA         ","         AIA         ","         AIA         ","         AIA         ","         CCC         ","         CIC         ","         CCC         ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDGDH        ","        GDGDG        ","         DGD         ","         DGD         ","         DGD         ","         DGD         ","         DGD         ","         DGD         ","         DGD         ","         DGD         ","         DGD         ","         DGD         ","         DGD         ","         DGD         ","         CCC         ","         CIC         ","         CCC         ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","         GGG         ","         GIG         ","         GGG         ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","          K          ","         KIK         ","          K          ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","          K          ","         KIK         ","          K          ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","          K          ","         KIK         ","          K          ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","          K          ","         KIK         ","          K          ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","          K          ","         KIK         ","          K          ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","          K          ","         KIK         ","          K          ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","          K          ","         KIK         ","          K          ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","          K          ","         KIK         ","          K          ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","          K          ","         KIK         ","          K          ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","          K          ","         KIK         ","          K          ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","          K          ","         KIK         ","          K          ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","          K          ","         KIK         ","          K          ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","          K          ","         KIK         ","          K          ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","          K          ","         KIK         ","          K          ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","          K          ","         KIK         ","          K          ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","                     ","        BBBBB        ","      BBBBBBBBB      ","     BBB     BBB     ","    BBB       BBB    ","    BB         BB    ","   BB           BB   ","   BB     K     BB   ","   BB    KIK    BB   ","   BB     K     BB   ","   BB           BB   ","    BB         BB    ","    BBB       BBB    ","     BBB     BBB     ","      BBBBBBBBB      ","        BBBBB        ","                     ","                     ","                     "},
                            {"                     ","                     ","        G   G        ","        HHAHH        ","         GIG         ","        HDADH        ","        G   G        ","                     ","                     ","                     ","                     ","                     ","        EEEEE        ","      EEEEEEEEE      ","    EEEEEEEEEEEEE    ","    EEEEEEEEEEEEE    ","   EEEEEFFFFFEEEEE   ","   EEEEFF   FFEEEE   ","  EEEEFF     FFEEEE  ","  EEEEF   K   FEEEE  ","  EEEEF  KIK  FEEEE  ","  EEEEF   K   FEEEE  ","  EEEEFF     FFEEEE  ","   EEEEFF   FFEEEE   ","   EEEEEFFFFFEEEEE   ","    EEEEEEEEEEEEE    ","    EEEEEEEEEEEEE    ","      EEEEEEEEE      ","        EEEEE        ","                     ","                     "},
                            {"                     ","         LLL         ","        GGGGG        ","       HHGGGHH       ","         GIG         ","       HHGGGHH       ","        GLLLG        ","        G   G        ","                     ","                     ","                     ","                     ","        EEEEE        ","      EEEEEEEEE      ","    EEEEEEEEEEEEE    ","    EEEEEEEEEEEEE    ","   EEEEEFFFFFEEEEE   ","   EEEEFFFFFFFEEEE   ","  EEEEFFF   FFFEEEE  ","  EEEEFF  K  FFEEEE  ","  EEEEFF KIK FFEEEE  ","  EEEEFF  K  FFEEEE  ","  EEEEFFF   FFFEEEE  ","   EEEEFFFFFFFEEEE   ","   EEEEEFFFFFEEEEE   ","    EEEEEEEEEEEEE    ","    EEEEEEEEEEEEE    ","      EEEEEEEEE      ","        EEEEE        ","                     ","                     "},
                            {"                     ","         L~L         ","        GGIGG        ","      HHHGIGHHH      ","         GIG         ","      HHHGGGHHH      ","        GLLLG        ","        G   G        ","        G   G        ","                     ","                     ","                     ","        EEEEE        ","      EEEEEEEEE      ","    EEEEEEEEEEEEE    ","    EEEEEEEEEEEEE    ","   EEEEEFFFFFEEEEE   ","   EEEEFFFFFFFEEEE   ","  EEEEFFF   FFFEEEE  ","  EEEEFF  K  FFEEEE  ","  EEEEFF KIK FFEEEE  ","  EEEEFF  K  FFEEEE  ","  EEEEFFF   FFFEEEE  ","   EEEEFFFFFFFEEEE   ","   EEEEEFFFFFEEEEE   ","    EEEEEEEEEEEEE    ","    EEEEEEEEEEEEE    ","      EEEEEEEEE      ","        EEEEE        ","                     ","                     "},
                            {"                     ","         LLL         ","        GGGGG        ","     HHHHGGGHHHH     ","         GGG         ","     HHHHGGGHHHH     ","        GLLLG        ","        G   G        ","        G   G        ","        G   G        ","                     ","                     ","        EEEEE        ","      EEEEEEEEE      ","    EEEEEEEEEEEEE    ","    EEEEEEEEEEEEE    ","   EEEEEFFFFFEEEEE   ","   EEEEFFFFFFFEEEE   ","  EEEEFFF   FFFEEEE  ","  EEEEFF  K  FFEEEE  ","  EEEEFF KIK FFEEEE  ","  EEEEFF  K  FFEEEE  ","  EEEEFFF   FFFEEEE  ","   EEEEFFFFFFFEEEE   ","   EEEEEFFFFFEEEEE   ","    EEEEEEEEEEEEE    ","    EEEEEEEEEEEEE    ","      EEEEEEEEE      ","        EEEEE        ","                     ","                     "},
                            {"                     ","       JJLLLJJ       ","      JJJJJJJJJ      ","     HHHHJJJHHHH     ","      JJJJJJJJJ      ","     HHHHJJJHHHH     ","      JJJJJJJJJ      ","      JJJJJJJJJ      ","      JJJJJJJJJ      ","      JJJJJJJJJ      ","      JJJJJJJJJ      ","      JJJJJJJJJ      ","    JJJJJJJJJJJJJ    ","   JJJJJJJJJJJJJJJ   ","  JJJJJJJJJJJJJJJJJ  ","  JJJJJJJJJJJJJJJJJ  "," JJJJJJJFFFFFJJJJJJJ "," JJJJJJFFFFFFFJJJJJJ ","JJJJJJFFF   FFFJJJJJJ","JJJJJJFF  K  FFJJJJJJ","JJJJJJFF KIK FFJJJJJJ","JJJJJJFF  K  FFJJJJJJ","JJJJJJFFF   FFFJJJJJJ"," JJJJJJFFFFFFFJJJJJJ "," JJJJJJJFFFFFJJJJJJJ ","  JJJJJJJJJJJJJJJJJ  ","  JJJJJJJJJJJJJJJJJ  ","   JJJJJJJJJJJJJJJ   ","    JJJJJJJJJJJJJ    ","      JJJJJJJJJ      ","        JJJJJ        "},
                            {"                     ","       JJLLLJJ       ","      JJJJJJJJJ      ","     HHHHJJJHHHH     ","      JJJJJJJJJ      ","     HHHHJJJHHHH     ","      JJJJJJJJJ      ","      JJJJJJJJJ      ","      JJJJJJJJJ      ","      JJJJJJJJJ      ","      JJJJJJJJJ      ","      JJJJJJJJJ      ","    JJJJJJJJJJJJJ    ","   JJJJJJJJJJJJJJJ   ","  JJJJJJJJJJJJJJJJJ  ","  JJJJJJJJJJJJJJJJJ  "," JJJJJJJFFFFFJJJJJJJ "," JJJJJJFFFFFFFJJJJJJ ","JJJJJJFFF   FFFJJJJJJ","JJJJJJFF  K  FFJJJJJJ","JJJJJJFF KIK FFJJJJJJ","JJJJJJFF  K  FFJJJJJJ","JJJJJJFFF   FFFJJJJJJ"," JJJJJJFFFFFFFJJJJJJ "," JJJJJJJFFFFFJJJJJJJ ","  JJJJJJJJJJJJJJJJJ  ","  JJJJJJJJJJJJJJJJJ  ","   JJJJJJJJJJJJJJJ   ","    JJJJJJJJJJJJJ    ","      JJJJJJJJJ      ","        JJJJJ        "}
                        }))
                .addShape(
                    STRUCTURE_PIECE_MIDDLE,
                    transpose(
                        new String[][]{
                            {"  FFFFF  "," FFFFFFF ","FFF   FFF","FF  K  FF","FF KIK FF","FF  K  FF","FFF   FFF"," FFFFFFF ","  FFFFF  "}
                        }))
                // spotless:on
                .addShape(STRUCTURE_PIECE_END, new String[][] { { "Z" } })
                .addElement('A', chainAllGlasses())
                .addElement('B', ofBlock(GregTechAPI.sBlockCasings1, 11))
                .addElement('C', ofBlock(GregTechAPI.sBlockCasings1, 14))
                .addElement('D', ofBlock(GregTechAPI.sBlockCasings2, 15))
                .addElement('E', ofBlock(GregTechAPI.sBlockCasings8, 7))
                .addElement('F', ofBlock(GregTechAPI.sBlockCasings8, 10))
                .addElement('G', ofBlock(GregTechAPI.sBlockCasingsSE, 0))
                .addElement('H', ofBlock(GregTechAPI.sBlockCasingsSE, 1))
                .addElement('I', ofBlock(sBlockCasingsTT, 8))
                .addElement('J', ofBlock(GregTechAPI.sBlockCasingsDyson, 9))
                .addElement(
                    'K',
                    ofChain(
                        BorosilicateGlass.ofBoroGlassAnyTier(),
                        ofFrame(Materials.NaquadahAlloy),
                        ofBlock(GregTechAPI.sBlockCasings8, 10)))
                .addElement(
                    'L',
                    HatchElementBuilder.<TST_StarcoreMiner>builder()
                        .atLeast(InputBus, InputHatch, OutputBus, Energy.or(ExoticEnergy))
                        .adder(TST_StarcoreMiner::addToMachineList)
                        .hint(1)
                        .casingIndex(SPACE_ELEVATOR_BASE_CASING_INDEX)
                        .buildAndChain(GregTechAPI.sBlockCasingsSE, 0))
                .addElement('Z', ofBlock(Blocks.bedrock, 0))
                .build();
        }
        return STRUCTURE_DEFINITION;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        this.buildPiece(
            STRUCTURE_PIECE_MAIN,
            stackSize,
            hintsOnly,
            horizontalOffSetMain,
            verticalOffSetMain,
            depthOffSetMain);
        int piece = stackSize.stackSize;
        for (int i = 0; i < piece; i++) {
            this.buildPiece(
                STRUCTURE_PIECE_MIDDLE,
                stackSize,
                hintsOnly,
                horizontalOffSetMiddle,
                verticalOffSetMiddle - i,
                depthOffSetMiddle);
        }
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        int builtMain = survivalBuildPiece(
            STRUCTURE_PIECE_MAIN,
            stackSize,
            horizontalOffSetMain,
            verticalOffSetMain,
            depthOffSetMain,
            elementBudget,
            env,
            false,
            true);

        // Construct Pipe Structure
        int piece = stackSize.stackSize - 1;
        int builtMiddle = 0;
        int builtMiddleCurrent = 0;
        boolean triedBuiltMiddle = false;

        if (piece > 0) {
            for (int i = 0; i < piece; i++) {
                builtMiddleCurrent = survivalBuildPiece(
                    STRUCTURE_PIECE_MIDDLE,
                    stackSize,
                    horizontalOffSetMiddle,
                    verticalOffSetMiddle - i,
                    depthOffSetMiddle,
                    elementBudget,
                    env,
                    false,
                    true);
                if (builtMiddleCurrent != -1) {
                    // if a piece has been built, mark the signal to confirm whether structure has been built complete
                    builtMiddle += builtMiddleCurrent;
                    triedBuiltMiddle = true;
                }
            }
        }

        if (builtMiddle == 0 && !triedBuiltMiddle) builtMiddle = -1;

        // building finished
        if (builtMain == -1 && builtMiddle == -1) return -1;

        // only Main finished
        if (builtMain == -1 && builtMiddle >= 0) return builtMiddle;

        // only Middle finished
        if (builtMiddle == -1 && builtMain >= 0) return builtMain;

        // building
        return builtMain + builtMiddle;
    }

    @Override
    public void checkMachine(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack, List<StructureError> errors) {
        var cfg = settings();
        repairMachine();
        if (!checkPiece(STRUCTURE_PIECE_MAIN, horizontalOffSetMain, verticalOffSetMain, depthOffSetMain, errors)) {
            IGregTechTileEntity b = getBaseMetaTileEntity();
            TwistSpaceTechnology.LOG.info(
                "TST: Starcore Miner check main structure failed at x=" + b
                    .getXCoord() + " y=" + b.getYCoord() + " z=" + b.getZCoord());
            return;
        }
        if (cfg.checkMiningPipe) {
            IGregTechTileEntity b = getBaseMetaTileEntity();
            int y_value = b.getYCoord();
            if (y_value > cfg.heightLimit) {
                int needPiece = y_value - cfg.heightLimit;
                int p = 0;
                for (; p < needPiece; p++) {
                    if (checkPiece(
                        STRUCTURE_PIECE_MIDDLE,
                        horizontalOffSetMiddle,
                        verticalOffSetMiddle - p,
                        depthOffSetMiddle,
                        errors)) continue;

                    // or check if stopped by a bedrock block
                    if (checkPiece(
                        STRUCTURE_PIECE_END,
                        horizontalOffSetEnd,
                        verticalOffSetMiddle - p,
                        depthOffSetEnd,
                        errors)) {
                        errors.clear();
                        break;
                    } else {
                        TwistSpaceTechnology.LOG.info(
                            "TST: Starcore Miner check main structure failed at x=" + b
                                .getXCoord() + " y=" + b.getYCoord() + " z=" + b.getZCoord() + " p=" + p);
                        return;
                    }
                }
            }
        }

        isWirelessMode = this.mEnergyHatches.isEmpty() && this.mExoticEnergyHatches.isEmpty();
    }
    // endregion

    // region Processing Logic
    protected ModDimensionDef dimensionDef;
    protected VoidMinerUtility.DropMap dropMap = null;
    protected VoidMinerUtility.DropMap extraDropMap = null;
    protected float totalWeight = 0;
    protected boolean canVoidMine = true;
    protected boolean isWirelessMode = false;
    protected UUID ownerUUID;
    protected int oreStackSize = settings().oreStackSize;

    @Override
    public UITexture[] getMachineModeIcons() {
        return new UITexture[0];
    }

    @Override
    public int getMaxParallelRecipes() {
        return 1;
    }

    @Override
    protected float getSpeedBonus() {
        return 1;
    }

    @Override
    protected boolean isEnablePerfectOverclock() {
        return false;
    }

    @Override
    public boolean isRotationChangeAllowed() {
        return false;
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

    @NotNull
    @Override
    public CheckRecipeResult checkProcessing() {
        var cfg = settings();
        if (dropMap == null || totalWeight == 0) {
            TwistSpaceTechnology.LOG.info(
                "WARNING! Starcore Miner dropmap = null when checkProcessing ! Dim = "
                    + getBaseMetaTileEntity().getWorld().provider.dimensionId);
            TwistSpaceTechnology.LOG.info("In dimension : " + getBaseMetaTileEntity().getWorld().provider.dimensionId);
            TwistSpaceTechnology.LOG.info("dropMap : " + dropMap);
            TwistSpaceTechnology.LOG.info("totalWeight : " + totalWeight);
            TwistSpaceTechnology.LOG.info("extraDropMap : " + extraDropMap);
            if (cfg.debug) {
                TwistSpaceTechnology.LOG.info("Trying to re-generate drop map.");

                // TODO Debug Regeneration
            }
        }

        if (this.totalWeight != 0.f) {

            if (isWirelessMode) {
                lEUt = 0;
                if (!addEUToGlobalEnergyMap(ownerUUID, -1L * cfg.miningTicks * cfg.eut)) {
                    this.stopMachine(ShutDownReasonRegistry.POWER_LOSS);
                    return CheckRecipeResultRegistry.insufficientPower((long) cfg.miningTicks * cfg.eut);
                }
            } else {
                lEUt = -cfg.eut;
            }

            ItemStack controllerSlot = getControllerSlot();
            if (controllerSlot != null && MiscHelper.ASTRAL_ARRAY_FABRICATOR.isItemEqual(controllerSlot)
                && controllerSlot.stackSize > 0) {
                oreStackSize = cfg.oreStackSize * 2 * (int) Math.ceil(Math.pow(controllerSlot.stackSize, 1.5d));
            } else {
                oreStackSize = cfg.oreStackSize;
            }

            mOutputItems = new ItemStack[cfg.oreStacks];
            for (int i = 0; i < cfg.oreStacks; i++) {
                mOutputItems[i] = generateOneStackOre();
            }
            updateSlots();
            mMaxProgresstime = cfg.miningTicks;
            mEfficiency = 10000;
            mEfficiencyIncrease = 10000;

            return CheckRecipeResultRegistry.SUCCESSFUL;
        }

        this.stopMachine(ShutDownReasonRegistry.CRITICAL_NONE);
        return CheckRecipeResultRegistry.NO_RECIPE;
    }

    @Override
    public void onFirstTick(IGregTechTileEntity aBaseMetaTileEntity) {
        super.onFirstTick(aBaseMetaTileEntity);
        ownerUUID = aBaseMetaTileEntity.getOwnerUuid();

        if (aBaseMetaTileEntity.isServerSide()) {
            initDropMap();
        }

    }

    protected void initDropMap() {
        this.dropMap = null;
        this.extraDropMap = null;
        this.totalWeight = 0;
        this.canVoidMine = false;

        dimensionDef = DimensionDef.getDefForWorld(getBaseMetaTileEntity().getWorld());

        if (dimensionDef == null || !dimensionDef.canBeVoidMined()) return;

        this.canVoidMine = true;

        this.dropMap = VoidMinerUtility.dropMapsByDimName
            .getOrDefault(dimensionDef.getDimensionName(), new VoidMinerUtility.DropMap());
        this.extraDropMap = VoidMinerUtility.extraDropsByDimName
            .getOrDefault(dimensionDef.getDimensionName(), new VoidMinerUtility.DropMap());

        this.dropMap.isDistributionCached(this.extraDropMap);

        this.totalWeight = dropMap.getTotalWeight() + extraDropMap.getTotalWeight();
    }

    private ItemStack generateOneStackOre() {
        ItemStack nextOre = nextOre();
        nextOre.stackSize = oreStackSize;
        return nextOre;
    }

    /**
     * method used to pick the next ore in the dropMap.
     *
     * @return the chosen ore
     */
    private ItemStack nextOre() {
        float currentWeight = 0.f;
        while (true) {
            float randomNumber = XSTR.XSTR_INSTANCE.nextFloat() * this.totalWeight;
            for (Map.Entry<GTUtility.ItemId, Float> entry : this.dropMap.getInternalMap()
                .entrySet()) {
                currentWeight += entry.getValue();
                if (randomNumber < currentWeight) return entry.getKey()
                    .getItemStack();
            }
            for (Map.Entry<GTUtility.ItemId, Float> entry : this.extraDropMap.getInternalMap()
                .entrySet()) {
                currentWeight += entry.getValue();
                if (randomNumber < currentWeight) return entry.getKey()
                    .getItemStack();
            }
        }
    }

    // endregion

    // region NBT

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);
        aNBT.setBoolean("isWirelessMode", isWirelessMode);
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);
        isWirelessMode = aNBT.getBoolean("isWirelessMode");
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
            Textures.BlockIcons.getCasingTextureForId(SPACE_ELEVATOR_BASE_CASING_INDEX),
            OVERLAY_DTPF_OFF,
            OVERLAY_DTPF_OFF_GLOW,
            OVERLAY_DTPF_ON,
            OVERLAY_FUSION1_GLOW);
    }

    // endregion

    // region Tooltip

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        var cfg = settings();
        return TEXT.tooltip()
            // spotless:off
            // #tr
            // # Void Miner
            // #zh_CN 虚空采矿场
            .addMachineType()
            // #tr
            // # Controller block for the Starcore Miner
            // #zh_CN 星核钻机的控制器方块
            .addControllerInfo()
            .addInfo(" ")
            // #tr
            // # {\ITALIC} " Do you sell them ? "
            // #zh_CN {\ITALIC} " Do you sell them ? "
            .addInfo(1)
            // #tr
            // # {\ITALIC} " I'm afraid not. "
            // #zh_CN {\ITALIC} " I'm afraid not. "
            .addInfo(2)
            // #tr
            // # {\ITALIC} " But, maybe we could make a deal ? "
            // #zh_CN {\ITALIC} " But, maybe we could make a deal ? "
            .addInfo(3)
            .addInfo(" ")
            // #tr
            // # To the depths, to gather for you the deepest riches of the planet.
            // #zh_CN 直达深处, 为你采集这个星球最深层的财富.
            .addInfo(4)
            // #tr
            // # Each run produces %s types of ore, %s of each type,
            // #zh_CN 每次运行产出 %s 种矿石, 每种 %s 个,
            .addInfo(5, cfg.oreStacks, cfg.oreStackSize)
            // #tr
            // # {\SPACE}{\SPACE}and takes %s ticks, %s EU/t.
            // #zh_CN {\SPACE}{\SPACE}耗时 %s 刻, 耗电 %s EU/t.
            .addInfo(6, cfg.miningTicks, cfg.eut)
            // #tr
            // # The mining access portion of the structure needs to extend at least to a height of %s below.
            // #zh_CN 结构中采矿通道部分需要至少延伸至高度%s以下.
            .addInfo(7, cfg.heightLimit)
            // #tr
            // # Put §b§l§oAstral Array Fabricator§7 into controller slot then machine can further increase ore production.
            // #zh_CN 控制器内放入 {\AQUA}{\BOLD}{\ITALIC}星阵{\GRAY} 可以进一步提高矿石产量.
            .addInfo(8)
            .addInfo(TSTSharedLocalization.MachineTooltip.Tooltips_JoinWirelessNetWithoutEnergyHatch)
            .beginStructureBlock("31x21x(26+1xn)", false)
            .addStructureInfo(TSTSharedLocalization.MachineTooltip.Tooltip_DoNotNeedMaintenance)
            .addOutputBus(TSTSharedLocalization.Structure.textUseBlueprint, 1)
            .addEnergyHatch(TSTSharedLocalization.Structure.textUseBlueprint, 1)
            .toolTipFinisher();
        // spotless:on
    }

    // endregion

}
