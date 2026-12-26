package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.General.Text_SeparatingLine;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.Structure.textFrontBottom;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.Structure.textUseBlueprint;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlocksTiered;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.withChannel;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.Maintenance;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_GLOW;
import static gregtech.api.util.GTStructureUtility.chainAllGlasses;
import static gregtech.api.util.GTStructureUtility.ofFrame;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.processingLogics.GTCM_ProcessingLogic;
import com.Nxer.TwistSpaceTechnology.common.misc.OverclockType;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineMessage;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.google.common.collect.ImmutableList;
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
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTUtility;
import gregtech.api.util.HatchElementBuilder;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.common.blocks.BlockCasings2;
import gregtech.common.blocks.BlockCasings8;

@SkipGenerateDescription
public class TST_MegaMacerator extends GTCM_MultiMachineBase<TST_MegaMacerator> {

    // #tr name
    // # "Mini" Household Cell Fragmentizer
    // #zh_CN "小型"家用破壁机
    public static final String MACHINE_ID = "MegaMacerator";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final int tier1Parallel = parallel("tier1Parallel", 128, Integer.MAX_VALUE - 1);
        public final int tier2Parallel = parallel("tier2Parallel", 32768, Integer.MAX_VALUE - 1);
        public final float speedMultiplier = speed(8f);
        public final boolean perfectOverclock = perfectOverclock(false);

        public int parallel(int tier) {
            return switch (tier) {
                case 1 -> tier1Parallel;
                case 2 -> tier2Parallel;
                case 3 -> Integer.MAX_VALUE;
                default -> -1;
            };
        }

        public float durationMultiplier(int glassTier, int recipeTier) {
            return glassTier >= 12 || glassTier > recipeTier ? 1f / speedMultiplier : 1f;
        }
    }

    public enum Message implements MachineMessage {

        // #tr
        // # Glass Tier
        // #zh_CN 玻璃等级
        GLASS_TIER,

        // #tr
        // # Block Level
        // #zh_CN 方块等级
        BLOCK_LEVEL
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public TST_MegaMacerator(int id) {
        super(id, TEXT);
        registerTooltipCredits(ID.GODERIUM);
    }

    public TST_MegaMacerator(String aName) {
        super(aName, TEXT);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_MegaMacerator(this.mName);
    }
    // endregion

    // region Structure
    protected final int horizontalOffSet = 8;
    protected final int verticalOffSet = 25;
    protected final int depthOffSet = 1;
    protected static final String STRUCTURE_PIECE_MAIN = "mainMegaMacerator";
    protected static final String STRUCTURE_PIECE_OLD = "oldMegaMacerator";
    protected static IStructureDefinition<TST_MegaMacerator> STRUCTURE_DEFINITION = null;

    // spotless:off
    protected static final String[][] shape = new String[][]{
        {"                 ","                 ","                 ","                 ","                 ","      FFFFF      ","     FFFFFFF     ","     FFFFFFF     ","     FFFFFFF     ","     FFFFFFF     ","     FFFFFFF     ","      FFFFF      ","                 ","                 ","                 ","                 ","                 "},
        {"                 ","                 ","      FFFFF      ","    FFFFFFFFF    ","   FFFFFFFFFFF   ","   FFF     FFF   ","  FFF       FFF  ","  FFF       FFF  ","  FFF       FFF  ","  FFF       FFF  ","  FFF       FFF  ","   FFF     FFF   ","   FFFFFFFFFFF   ","    FFFFFFFFF    ","      FFFFF      ","                 ","                 "},
        {"      FFFFF      ","    FFFFFFFFF    ","   FFFCCCCCFFF   ","  FFCC     CCFF  "," FFC         CFF "," FFC         CFF ","FFC           CFF","FFC           CFF","FFC           CFF","FFC           CFF","FFC           CFF"," FFC         CFF "," FFC         CFF ","  FFCC     CCFF  ","   FFFCCCCCFFF   ","    FFFFFFFFF    ","      FFFFF      "},
        {"                 ","      DbbbD      ","    IbbbbbbbI    ","   bbb     bbb   ","  Ib         bI  ","  bb         bb  "," Db    EEE    bD "," bb   ECCCE   bb "," bb   ECCCE   bb "," bb   ECCCE   bb "," Db    EEE    bD ","  bb         bb  ","  Ib         bI  ","   bbb     bbb   ","    IbbbbbbbI    ","      DbbbD      ","                 "},
        {"      DDDDD      ","    DDDDDDDDD    ","   DDDDDDDDDDD   ","  DDDDDDDDDDDDD  "," DDDDDDDDDDDDDDD "," DDDDDDDDDDDDDDD ","DDDDDDDDDDDDDDDDD","DDDDDDDDDDDDDDDDD","DDDDDDDDCDDDDDDDD","DDDDDDDDDDDDDDDDD","DDDDDDDDDDDDDDDDD"," DDDDDDDDDDDDDDD "," DDDDDDDDDDDDDDD ","  DDDDDDDDDDDDD  ","   DDDDDDDDDDD   ","    DDDDDDDDD    ","      DDDDD      "},
        {"                 ","      FFFFF      ","    FF     FF    ","   F         F   ","  F           F  ","  F           F  "," F             F "," F             F "," F      C      F "," F             F "," F             F ","  F           F  ","  F           F  ","   F         F   ","    FF     FF    ","      FFFFF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D         D   ","  F           F  ","  H       G   H  "," F   GG   G    F "," A     G G     A "," A      C      A "," A     G G     A "," F    G   GG   F ","  H   G       H  ","  F           F  ","   D         D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D      G  D   ","  F       G   F  ","  H  GG   GG  H  "," F GGGGG  GG   F "," A     GGGG    A "," A     GCG     A "," A    GGGG     A "," F   GG  GGGGG F ","  H  GG   GG  H  ","  F   G       F  ","   D  G      D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH    GHF    ","   D      G  D   ","  F       GG  F  ","  H GGG  GGG  H  "," FGGGGGG GGG   F "," A   GGGGGG    A "," A     GCG     A "," A    GGGGGG   A "," F   GGG GGGGGGF ","  H  GGG  GGG H  ","  F  GG       F  ","   D  G      D   ","    FHG    HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D      G  D   ","  F       G   F  ","  H  GG   GG  H  "," F GGGGG  GG   F "," A     GGGG    A "," A     GCG     A "," A    GGGG     A "," F   GG  GGGGG F ","  H  GG   GG  H  ","  F   G       F  ","   D  G      D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D         D   ","  F           F  ","  H       G   H  "," F   GG   G    F "," A     G G     A "," A      C      A "," A     G G     A "," F    G   GG   F ","  H   G       H  ","  F           F  ","   D         D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D         D   ","  F           F  ","  H           H  "," F             F "," A             A "," A      C      A "," A             A "," F             F ","  H           H  ","  F           F  ","   D         D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D         D   ","  F           F  ","  H       G   H  "," F   GG   G    F "," A     G G     A "," A      C      A "," A     G G     A "," F    G   GG   F ","  H   G       H  ","  F           F  ","   D         D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D      G  D   ","  F       G   F  ","  H  GG   GG  H  "," F GGGGG  GG   F "," A     GGGG    A "," A     GCG     A "," A    GGGG     A "," F   GG  GGGGG F ","  H  GG   GG  H  ","  F   G       F  ","   D  G      D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH    GHF    ","   D      G  D   ","  F       GG  F  ","  H GGG  GGG  H  "," FGGGGGG GGG   F "," A   GGGGGG    A "," A     GCG     A "," A    GGGGGG   A "," F   GGG GGGGGGF ","  H  GGG  GGG H  ","  F  GG       F  ","   D  G      D   ","    FHG    HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D      G  D   ","  F       G   F  ","  H  GG   GG  H  "," F GGGGG  GG   F "," A     GGGG    A "," A     GCG     A "," A    GGGG     A "," F   GG  GGGGG F ","  H  GG   GG  H  ","  F   G       F  ","   D  G      D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D         D   ","  F           F  ","  H       G   H  "," F   GG   G    F "," A     G G     A "," A      C      A "," A     G G     A "," F    G   GG   F ","  H   G       H  ","  F           F  ","   D         D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D         D   ","  F           F  ","  H  C     C  H  "," F             F "," A             A "," A      C      A "," A             A "," F             F ","  H  C     C  H  ","  F           F  ","   D         D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   DGGG   GGGD   ","  FGGGGG GGGGGF  ","  HGGCGG GGCGGH  "," F GGGGG GGGGG F "," A  GGG   GGG  A "," A      C      A "," A  GGG   GGG  A "," F GGGGG GGGGG F ","  HGGCGG GGCGGH  ","  FGGGGG GGGGGF  ","   DGGG   GGGD   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D         D   ","  F           F  ","  H  C     C  H  "," F     GGG     F "," A    GGGGG    A "," A    GGCGG    A "," A    GGGGG    A "," F     GGG     F ","  H  C     C  H  ","  F           F  ","   D         D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   DGGG   GGGD   ","  FGGGGG GGGGGF  ","  HGGCGG GGCGGH  "," F GGGGG GGGGG F "," A  GGG   GGG  A "," A      C      A "," A  GGG   GGG  A "," F GGGGG GGGGG F ","  HGGCGG GGCGGH  ","  FGGGGG GGGGGF  ","   DGGG   GGGD   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D         D   ","  F           F  ","  H  C     C  H  "," F     GGG     F "," A    GGGGG    A "," A    GGCGG    A "," A    GGGGG    A "," F     GGG     F ","  H  C     C  H  ","  F           F  ","   D         D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FFFFF      ","    FF     FF    ","   DGGG   GGGD   ","  FGGGGG GGGGGF  ","  FGGCGG GGCGGF  "," F GGGGG GGGGG F "," F  GGG   GGG  F "," F      C      F "," F  GGG   GGG  F "," F GGGGG GGGGG F ","  FGGCGG GGCGGF  ","  FGGGGG GGGGGF  ","   DGGG   GGGD   ","    FF     FF    ","      FFFFF      ","                 "},
        {"      DDDDD      ","    DDDDDDDDD    ","   DDDDDDDDDDD   ","  DDDDDDDDDDDDD  "," DDDDDDDDDDDDDDD "," DDDDCDDDDDCDDDD ","DDDDDDDDDDDDDDDDD","DDDDDDDDDDDDDDDDD","DDDDDDDDCDDDDDDDD","DDDDDDDDDDDDDDDDD","DDDDDDDDDDDDDDDDD"," DDDDCDDDDDCDDDD "," DDDDDDDDDDDDDDD ","  DDDDDDDDDDDDD  ","   DDDDDDDDDDD   ","    DDDDDDDDD    ","      DDDDD      "},
        {"                 ","      DBBBD      ","    HBBBBBBBH    ","   BBBEEEEEBBB   ","  HBEEEEEEEEEBH  ","  BBECEEEEECEBB  "," DBEEEEEEEEEEEBD "," BBEEEECCCEEEEBB ","  BEEEECCCEEEEB  "," BBEEEECCCEEEEBB "," DBEEEEEEEEEEEBD ","  BBECEEEEECEBB  ","  HBEEEEEEEEEBH  ","   BBBEEEEEBBB   ","    HBBBBBBBH    ","      DB BD      ","                 "},
        {"                 ","      DB~BD      ","    HBBBBBBBH    ","   BBB     BBB   ","  HBFFF   FFFBH  ","  BBFCFFFFFCFBB  "," DB FFFEEEFFF BD "," BB  FEEEEEF  BB ","  B  FEECEEF  B  "," BB  FEEEEEF  BB "," DB FFFEEEFFF BD ","  BBFCFFFFFCFBB  ","  HBFFF   FFFBH  ","   BBB     BBB   ","    HBBBBBBBH    ","      DB BD      ","                 "},
        {"                 ","      DBBBD      ","    HBBBBBBBH    ","   BBB     BBB   ","  HBFFF   FFFBH  ","  BBFCFFFFFCFBB  "," DB FFFCCCFFF BD "," BB  FCCCCCF  BB ","  B  FCCCCCF  B  "," BB  FCCCCCF  BB "," DB FFFCCCFFF BD ","  BBFCFFFFFCFBB  ","  HBFFF   FFFBH  ","   BBB     BBB   ","    HBBBBBBBH    ","      DB BD      ","                 "},
        {"      DDDDD      ","    DDDDDDDDD    ","  DDDDDDDDDDDDD  ","  DDDDDDDDDDDDD  "," DDDDDDDDDDDDDDD "," DDDDDDDDDDDDDDD ","DDDDDDDDDDDDDDDDD","DDDDDDDDDDDDDDDDD","DDDDDDDDDDDDDDDDD","DDDDDDDDDDDDDDDDD","DDDDDDDDDDDDDDDDD"," DDDDDDDDDDDDDDD "," DDDDDDDDDDDDDDD ","  DDDDDDDDDDDDD  ","  DDDDDDDDDDDDD  ","    DDDDDDDDD    ","      DDDDD      "}
    };

    protected static final String[][] shapeOld = new String[][]{
        {"                 ","                 ","                 ","                 ","                 ","      FFFFF      ","     FFFFFFF     ","     FFFFFFF     ","     FFFFFFF     ","     FFFFFFF     ","     FFFFFFF     ","      FFFFF      ","                 ","                 ","                 ","                 ","                 "},
        {"                 ","                 ","      FFFFF      ","    FFFFFFFFF    ","   FFFFFFFFFFF   ","   FFF     FFF   ","  FFF       FFF  ","  FFF       FFF  ","  FFF       FFF  ","  FFF       FFF  ","  FFF       FFF  ","   FFF     FFF   ","   FFFFFFFFFFF   ","    FFFFFFFFF    ","      FFFFF      ","                 ","                 "},
        {"      FFFFF      ","    FFFFFFFFF    ","   FFFCCCCCFFF   ","  FFCC     CCFF  "," FFC         CFF "," FFC         CFF ","FFC           CFF","FFC           CFF","FFC           CFF","FFC           CFF","FFC           CFF"," FFC         CFF "," FFC         CFF ","  FFCC     CCFF  ","   FFFCCCCCFFF   ","    FFFFFFFFF    ","      FFFFF      "},
        {"                 ","      DbbbD      ","    IbbbbbbbI    ","   bbb     bbb   ","  Ib         bI  ","  bb         bb  "," bb    EEE    bb "," bb   ECCCE   bb "," bb   ECCCE   bb "," bb   ECCCE   bb "," bb    EEE    bb ","  bb         bb  ","  Ib         bI  ","   bbb     bbb   ","    IbbbbbbbI    ","      DbbbD      ","                 "},
        {"      DDDDD      ","    DDDDDDDDD    ","   DDDDDDDDDDD   ","  DDDDDDDDDDDDD  "," DDDDDDDDDDDDDDD "," DDDDDDDDDDDDDDD ","DDDDDDDDDDDDDDDDD","DDDDDDDDDDDDDDDDD","DDDDDDDDCDDDDDDDD","DDDDDDDDDDDDDDDDD","DDDDDDDDDDDDDDDDD"," DDDDDDDDDDDDDDD "," DDDDDDDDDDDDDDD ","  DDDDDDDDDDDDD  ","   DDDDDDDDDDD   ","    DDDDDDDDD    ","      DDDDD      "},
        {"                 ","      FFFFF      ","    FF     FF    ","   F         F   ","  F           F  ","  F           F  "," F             F "," F             F "," F      C      F "," F             F "," F             F ","  F           F  ","  F           F  ","   F         F   ","    FF     FF    ","      FFFFF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D         D   ","  F           F  ","  H       G   H  "," F   GG   G    F "," A     G G     A "," A      C      A "," A     G G     A "," F    G   GG   F ","  H   G       H  ","  F           F  ","   D         D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D      G  D   ","  F       G   F  ","  H  GG   GG  H  "," F GGGGG  GG   F "," A     GGGG    A "," A     GCG     A "," A    GGGG     A "," F   GG  GGGGG F ","  H  GG   GG  H  ","  F   G       F  ","   D  G      D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH    GHF    ","   D      G  D   ","  F       GG  F  ","  H GGG  GGG  H  "," FGGGGGG GGG   F "," A   GGGGGG    A "," A     GCG     A "," A    GGGGGG   A "," F   GGG GGGGGGF ","  H  GGG  GGG H  ","  F  GG       F  ","   D  G      D   ","    FHG    HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D      G  D   ","  F       G   F  ","  H  GG   GG  H  "," F GGGGG  GG   F "," A     GGGG    A "," A     GCG     A "," A    GGGG     A "," F   GG  GGGGG F ","  H  GG   GG  H  ","  F   G       F  ","   D  G      D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D         D   ","  F           F  ","  H       G   H  "," F   GG   G    F "," A     G G     A "," A      C      A "," A     G G     A "," F    G   GG   F ","  H   G       H  ","  F           F  ","   D         D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D         D   ","  F           F  ","  H           H  "," F             F "," A             A "," A      C      A "," A             A "," F             F ","  H           H  ","  F           F  ","   D         D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D         D   ","  F           F  ","  H       G   H  "," F   GG   G    F "," A     G G     A "," A      C      A "," A     G G     A "," F    G   GG   F ","  H   G       H  ","  F           F  ","   D         D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D      G  D   ","  F       G   F  ","  H  GG   GG  H  "," F GGGGG  GG   F "," A     GGGG    A "," A     GCG     A "," A    GGGG     A "," F   GG  GGGGG F ","  H  GG   GG  H  ","  F   G       F  ","   D  G      D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH    GHF    ","   D      G  D   ","  F       GG  F  ","  H GGG  GGG  H  "," FGGGGGG GGG   F "," A   GGGGGG    A "," A     GCG     A "," A    GGGGGG   A "," F   GGG GGGGGGF ","  H  GGG  GGG H  ","  F  GG       F  ","   D  G      D   ","    FHG    HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D      G  D   ","  F       G   F  ","  H  GG   GG  H  "," F GGGGG  GG   F "," A     GGGG    A "," A     GCG     A "," A    GGGG     A "," F   GG  GGGGG F ","  H  GG   GG  H  ","  F   G       F  ","   D  G      D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D         D   ","  F           F  ","  H       G   H  "," F   GG   G    F "," A     G G     A "," A      C      A "," A     G G     A "," F    G   GG   F ","  H   G       H  ","  F           F  ","   D         D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D         D   ","  F           F  ","  H  C     C  H  "," F             F "," A             A "," A      C      A "," A             A "," F             F ","  H  C     C  H  ","  F           F  ","   D         D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   DGGG   GGGD   ","  FGGGGG GGGGGF  ","  HGGCGG GGCGGH  "," F GGGGG GGGGG F "," A  GGG   GGG  A "," A      C      A "," A  GGG   GGG  A "," F GGGGG GGGGG F ","  HGGCGG GGCGGH  ","  FGGGGG GGGGGF  ","   DGGG   GGGD   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D         D   ","  F           F  ","  H  C     C  H  "," F     GGG     F "," A    GGGGG    A "," A    GGCGG    A "," A    GGGGG    A "," F     GGG     F ","  H  C     C  H  ","  F           F  ","   D         D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   DGGG   GGGD   ","  FGGGGG GGGGGF  ","  HGGCGG GGCGGH  "," F GGGGG GGGGG F "," A  GGG   GGG  A "," A      C      A "," A  GGG   GGG  A "," F GGGGG GGGGG F ","  HGGCGG GGCGGH  ","  FGGGGG GGGGGF  ","   DGGG   GGGD   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FAAAF      ","    FH     HF    ","   D         D   ","  F           F  ","  H  C     C  H  "," F     GGG     F "," A    GGGGG    A "," A    GGCGG    A "," A    GGGGG    A "," F     GGG     F ","  H  C     C  H  ","  F           F  ","   D         D   ","    FH     HF    ","      FAAAF      ","                 "},
        {"                 ","      FFFFF      ","    FF     FF    ","   DGGG   GGGD   ","  FGGGGG GGGGGF  ","  FGGCGG GGCGGF  "," F GGGGG GGGGG F "," F  GGG   GGG  F "," F      C      F "," F  GGG   GGG  F "," F GGGGG GGGGG F ","  FGGCGG GGCGGF  ","  FGGGGG GGGGGF  ","   FGGG   GGGF   ","    FF     FF    ","      FFFFF      ","                 "},
        {"      DDDDD      ","    DDDDDDDDD    ","   DDDDDDDDDDD   ","  DDDDDDDDDDDDD  "," DDDDDDDDDDDDDDD "," DDDDCDDDDDCDDDD ","DDDDDDDDDDDDDDDDD","DDDDDDDDDDDDDDDDD","DDDDDDDDCDDDDDDDD","DDDDDDDDDDDDDDDDD","DDDDDDDDDDDDDDDDD"," DDDDCDDDDDCDDDD "," DDDDDDDDDDDDDDD ","  DDDDDDDDDDDDD  ","   DDDDDDDDDDD   ","    DDDDDDDDD    ","      DDDDD      "},
        {"                 ","      DBBBD      ","    HBBBBBBBH    ","   BBBEEEEEBBB   ","  HBEEEEEEEEEBH  ","  BBECEEEEECEBB  "," DBEEEEEEEEEEEBD "," BBEEEECCCEEEEBB ","  BEEEECCCEEEEB  "," BBEEEECCCEEEEBB "," DBEEEEEEEEEEEBD ","  BBECEEEEECEBB  ","  HBEEEEEEEEEBH  ","   BBBEEEEEBBB   ","    HBBBBBBBH    ","      DB BD      ","                 "},
        {"                 ","      DB~BD      ","    HBBBBBBBH    ","   BBB     BBB   ","  HBFFF   FFFBH  ","  BBFCFFFFFCFBB  "," DB FFFEEEFFF BD "," BB  FEEEEEF  BB ","  B  FEECEEF  B  "," BB  FEEEEEF  BB "," DB FFFEEEFFF BD ","  BBFCFFFFFCFBB  ","  HBFFF   FFFBH  ","   BBB     BBB   ","    HBBBBBBBH    ","      DB BD      ","                 "},
        {"                 ","      DBBBD      ","    HBBBBBBBH    ","   BBB     BBB   ","  HBFFF   FFFBH  ","  BBFCFFFFFCFBB  "," DB FFFCCCFFF BD "," BB  FCCCCCF  BB ","  B  FCCCCCF  B  "," BB  FCCCCCF  BB "," DB FFFCCCFFF BD ","  BBFCFFFFFCFBB  ","  HBFFF   FFFBH  ","   BBB     BBB   ","    HBBBBBBBH    ","      DB BD      ","                 "},
        {"      DDDDD      ","    DDDDDDDDD    ","  DDDDDDDDDDDDD  ","  DDDDDDDDDDDDD  "," DDDDDDDDDDDDDDD "," DDDDDDDDDDDDDDD ","DDDDDDDDDDDDDDDDD","DDDDDDDDDDDDDDDDD","DDDDDDDDDDDDDDDDD","DDDDDDDDDDDDDDDDD","DDDDDDDDDDDDDDDDD"," DDDDDDDDDDDDDDD "," DDDDDDDDDDDDDDD ","  DDDDDDDDDDDDD  ","  DDDDDDDDDDDDD  ","    DDDDDDDDD    ","      DDDDD      "}
    };
    // spotless:on

    @Override
    public IStructureDefinition<TST_MegaMacerator> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = StructureDefinition.<TST_MegaMacerator>builder()
                .addShape(STRUCTURE_PIECE_MAIN, transpose(shape))
                .addShape(STRUCTURE_PIECE_OLD, transpose(shapeOld))
                .addElement('A', chainAllGlasses(-1, (te, t) -> te.glassTier = t, te -> te.glassTier))
                .addElement(
                    'B',
                    HatchElementBuilder.<TST_MegaMacerator>builder()
                        .atLeast(InputBus, OutputBus, Maintenance)
                        .adder(TST_MegaMacerator::addToMachineList)
                        .hint(2)
                        .casingIndex(((BlockCasings2) GregTechAPI.sBlockCasings2).getTextureIndex(0))
                        .buildAndChain(GregTechAPI.sBlockCasings2, 0))
                .addElement('b', ofBlock(GregTechAPI.sBlockCasings2, 0))
                .addElement('C', ofBlock(GregTechAPI.sBlockCasings2, 8))
                .addElement(
                    'D',
                    HatchElementBuilder.<TST_MegaMacerator>builder()
                        .atLeast(Energy.or(ExoticEnergy))
                        .adder(TST_MegaMacerator::addToMachineList)
                        .hint(1)
                        .casingIndex(((BlockCasings8) GregTechAPI.sBlockCasings8).getTextureIndex(3))
                        .buildAndChain(GregTechAPI.sBlockCasings8, 3))
                .addElement('E', ofBlock(GregTechAPI.sBlockCasings8, 7))
                .addElement('F', ofBlock(GregTechAPI.sBlockCasings8, 10))
                // .addElement('G', ofBlock(WerkstoffLoader.BWBlocks, 10097))
                .addElement(
                    'G',
                    withChannel(
                        "structureblock",
                        ofBlocksTiered(
                            TST_MegaMacerator::getTierOfBlock,
                            ImmutableList.of(
                                Pair.of(GregTechAPI.sBlockMetal2, 9),
                                Pair.of(GregTechAPI.sBlockMetal5, 2),
                                Pair.of(GregTechAPI.sBlockMetal9, 8)),
                            -1,
                            (m, t) -> m.mBlockTier = t,
                            m -> m.mBlockTier)))

                .addElement('H', ofFrame(Materials.NaquadahAlloy))
                .addElement('I', ofFrame(Materials.CosmicNeutronium))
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
        mBlockTier = -1;
        glassTier = -1;
        checkPiece(STRUCTURE_PIECE_MAIN, horizontalOffSet, verticalOffSet, depthOffSet, errors);
    }
    // endregion

    // region Processing Logic
    protected int mBlockTier = 0;
    public int mRecipeTier = 1;
    public int glassTier;

    @Override
    public RecipeMap<?> getRecipeMap() {
        return RecipeMaps.maceratorRecipes;
    }

    @Override
    public int getMaxParallelRecipes() {
        return settings().parallel(mBlockTier);
    }

    @Override
    protected float getSpeedBonus() {
        return settings().durationMultiplier(glassTier, mRecipeTier);
    }

    @Override
    protected boolean isEnablePerfectOverclock() {
        return settings().perfectOverclock;
    }

    @Override
    public boolean supportsInputSeparation() {
        return false;
    }

    protected ProcessingLogic createProcessingLogic() {
        return new GTCM_ProcessingLogic() {

            @NotNull
            @Override
            protected CheckRecipeResult validateRecipe(@NotNull GTRecipe recipe) {
                mRecipeTier = GTUtility.getTier(recipe.mEUt);
                if (glassTier < 12 && glassTier < mRecipeTier) {
                    return CheckRecipeResultRegistry.insufficientMachineTier(mRecipeTier);
                }
                setSpeedBonus(getSpeedBonus());
                setOverclockType(
                    isEnablePerfectOverclock() ? OverclockType.PerfectOverclock : OverclockType.NormalOverclock);
                return CheckRecipeResultRegistry.SUCCESSFUL;
            }

        }.setMaxParallelSupplier(this::getMaxParallelRecipes);
    }

    public static Integer getTierOfBlock(Block block, int meta) {
        if (block == null) {
            return null;
        }
        if (block == GregTechAPI.sBlockMetal2 && meta == 9) {
            return 1; // Damascus Steel
        }
        if (block == GregTechAPI.sBlockMetal5 && meta == 2) {
            return 2; // Neutronium
        }
        if (block == GregTechAPI.sBlockMetal9 && meta == 8) {
            return 3; // Universium
        }
        return null;
    }

    // Scanner Info
    @Override
    public String[] getInfoData() {
        return TSTUtils.buildInfoData(super.getInfoData(), info -> {
            info.add(Message.GLASS_TIER.scan(String.valueOf(glassTier)));
            info.add(Message.BLOCK_LEVEL.scan(String.valueOf(mBlockTier)));
        });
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
            Textures.BlockIcons.getCasingTextureForId(GTUtility.getCasingTextureIndex(GregTechAPI.sBlockCasings2, 0)),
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
            // # Macerator
            // #zh_CN Macerator
            .addMachineType()
            // #tr
            // # Controller block for the "Mini" Household Cell Fragmentizer
            // #zh_CN "小型"家用破壁机的控制方块
            .addControllerInfo()
            // #tr
            // # Squeezed Collision of Material.
            // #zh_CN {\GOLD}物质的挤压碰撞
            .addInfo(1)
            // #tr
            // # This is way better than a forge hammer.
            // #zh_CN 这玩意可比锻造锤好用多了
            .addInfo(2)
            // #tr
            // # Max parallels: {\AQUA}%s / %s / %s{\GRAY}.
            // #zh_CN 最大并行: {\AQUA}%s / %s / %s{\GRAY}.
            .addInfo(3, cfg.tier1Parallel, cfg.tier2Parallel, Integer.MAX_VALUE)
            // #tr
            // # Tier is determined by containment block: Damascus Steel, Neutronium, Universium.
            // #zh_CN 取决于可选方块:大马士革钢、中子、宇宙素
            .addInfo(4)
            // #tr
            // # The max voltage tier is limited by the glass tier.
            // #zh_CN 玻璃等级限制可执行配方等级
            .addInfo(5)
            // #tr
            // # Speed: {\RED}%s{\GRAY} when glass tier > recipe tier or glass tier >= 12.
            // #zh_CN 玻璃等级高于配方等级或达到 12 级时, 运行速度为{\RED}%s{\GRAY}.
            .addInfo(6, MachineText.percent(cfg.speedMultiplier))
            .beginStructureBlock(shape)
            .addController(textFrontBottom)
            .addInputBus(textUseBlueprint, 2)
            .addOutputBus(textUseBlueprint, 2)
            .addMaintenanceHatch(textUseBlueprint, 2)
            .addEnergyHatch(textUseBlueprint, 1)
            .addStructureInfo(Text_SeparatingLine)
            .toolTipFinisher();
        // spotless:on
    }

    // endregion

}
