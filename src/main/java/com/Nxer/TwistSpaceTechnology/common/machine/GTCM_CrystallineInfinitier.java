package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.common.misc.StructureErrorDefs.SimpleStructureErrors.internal_structure_issue;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlocksTiered;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.withChannel;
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
import static gregtech.api.util.GTStructureUtility.chainAllGlasses;
import static gregtech.api.util.GTStructureUtility.ofFrame;
import static tectech.thing.casing.TTCasingsContainer.StabilisationFieldGenerators;
import static tectech.thing.casing.TTCasingsContainer.sBlockCasingsTT;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.processingLogics.GTCM_ProcessingLogic;
import com.Nxer.TwistSpaceTechnology.common.misc.OverclockType;
import com.Nxer.TwistSpaceTechnology.common.recipeMap.GTCMRecipe;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization;
import com.cleanroommc.modularui.drawable.UITexture;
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
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.structure.error.StructureError;
import gregtech.api.structure.error.StructureErrorRegistry;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTUtility;
import gregtech.api.util.HatchElementBuilder;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.common.blocks.BlockCasings8;

@SkipGenerateDescription
public class GTCM_CrystallineInfinitier extends GTCM_MultiMachineBase<GTCM_CrystallineInfinitier> {

    // #tr name
    // # Crystalline Infinitier
    // #zh_CN 无限晶胞
    public static final String MACHINE_ID = "CrystallineInfinitier";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final int autoclaveSpeedMultiplier = integer(
            "autoclaveSpeedMultiplier",
            4,
            1,
            64,
            "Autoclave speed multiplier | 高压釜速度倍率");
        public final int crystalSpeedMultiplier = integer(
            "crystalSpeedMultiplier",
            1,
            1,
            64,
            "Crystalline Infinitier speed multiplier | 晶胞模式速度倍率");
        public final int chemicalBathSpeedMultiplier = integer(
            "chemicalBathSpeedMultiplier",
            16,
            1,
            64,
            "Chemical bath speed multiplier | 化学浸洗机速度倍率");
        public final boolean perfectCrystalRecipeNonCyclized = bool(
            "perfectCrystalRecipeNonCyclized",
            false,
            "Generate direct perfect crystal recipes | 生成完美晶体直接配方");
        public final int parallelMultiplier = integer("parallelMultiplier", 1, 1, 256, "Parallel multiplier | 并行倍率");
        public final int perfectOverclockFieldTier = integer(
            "perfectOverclockFieldTier",
            3,
            1,
            11,
            "Field tier required for perfect overclocking | 无损超频所需力场等级");

        public int speedMultiplier(int mode) {
            return switch (mode) {
                case 1 -> crystalSpeedMultiplier;
                case 2 -> chemicalBathSpeedMultiplier;
                default -> autoclaveSpeedMultiplier;
            };
        }

        public int parallel(int glassTier, int fieldTier, int powerTier) {
            return (int) Math.min(Integer.MAX_VALUE, (long) glassTier * fieldTier * powerTier * parallelMultiplier);
        }
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public GTCM_CrystallineInfinitier(int id) {
        super(id, TEXT);
        registerTooltipCredits(ID.NXER);
    }

    public GTCM_CrystallineInfinitier(String aName) {
        super(aName, TEXT);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new GTCM_CrystallineInfinitier(this.mName);
    }
    // endregion

    // region Structure
    private static final String STRUCTURE_PIECE_MAIN = "mainCrystallineInfinitier";
    private final int horizontalOffSet = 15;
    private final int verticalOffSet = 34;
    private final int depthOffSet = 0;
    private static IStructureDefinition<GTCM_CrystallineInfinitier> STRUCTURE_DEFINITION = null;

    // spotless:off
	public static final String[][] shape = new String[][]{
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              BBB              ","            BBBBBBB            ","           BBBBBBBBB           ","          BBBBBBBBBBB          ","          BBBBBBBBBBB          ","         BBBBBBBBBBBBB         ","         BBBBBBBBBBBBB         ","         BBBBBBBBBBBBB         ","          BBBBBBBBBBB          ","          BBBBBBBBBBB          ","           BBBBBBBBB           ","            BBBBBBB            ","              BBB              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","          G   CDC   G          ","          B   DED   B          ","          G   CDC   G          ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","          G   CDC   G          ","          B   DED   B          ","          G   CDC   G          ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","          G   CDC   G          ","          B   DED   B          ","          G   CDC   G          ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","          G   CDC   G          ","          B   DED   B          ","          G   CDC   G          ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","               A               ","         G    AAA    G         ","         B   AAEAA   B         ","         G    AAA    G         ","               A               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","              AAA              ","             AA AA             ","         G  AA   AA  G         ","         B  A     A  B         ","         G  AA   AA  G         ","             AA AA             ","              AAA              ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","             AAAAA             ","            AA   AA            ","           AA     AA           ","         G A       A G         ","         B A       A B         ","         G A       A G         ","           AA     AA           ","            AA   AA            ","             AAAAA             ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","              AAA              ","            AA   AA            ","           A       A           ","           A       A           ","        G A         A G        ","        B A         A B        ","        G A         A G        ","           A       A           ","           A       A           ","            AA   AA            ","              AAA              ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","             AAAAA             ","           AA     AA           ","           A       A           ","          A         A          ","        G A         A G        ","        B A         A B        ","        G A         A G        ","          A         A          ","           A       A           ","           AA     AA           ","             AAAAA             ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","              AAA              ","            AA   AA            ","           A       A           ","          A         A          ","          A         A          ","        GA           AG        ","        BA           AB        ","        GA           AG        ","          A         A          ","          A         A          ","           A       A           ","            AA   AA            ","              AAA              ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","             AAAAA             ","           AA     AA           ","          A         A          ","          A         A          ","         A           A         ","       G A           A G       ","       B A           A B       ","       G A           A G       ","         A           A         ","          A         A          ","          A         A          ","           AA     AA           ","             AAAAA             ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","            AAAAAAA            ","           A       A           ","          A         A          ","         A           A         ","         A           A         ","       G A           A G       ","       B A           A B       ","       G A           A G       ","         A           A         ","         A           A         ","          A         A          ","           A       A           ","            AAAAAAA            ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","              AAA              ","            AA   AA            ","          AA       AA          ","          A         A          ","         A           A         ","         A           A         ","       GA             AG       ","       BA             AB       ","       GA             AG       ","         A           A         ","         A           A         ","          A         A          ","          AA       AA          ","            AA   AA            ","              AAA              ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","             AAAAA             ","           AA     AA           ","          A         A          ","         A           A         ","         A           A         ","        A             A        ","      G A             A G      ","      B A             A B      ","      G A             A G      ","        A             A        ","         A           A         ","         A           A         ","          A         A          ","           AA     AA           ","             AAAAA             ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","             AAAAA             ","           AA     AA           ","          A         A          ","         A           A         ","         A           A         ","        A             A        ","      G A             A G      ","      B A             A B      ","      G A             A G      ","        A             A        ","         A           A         ","         A           A         ","          A         A          ","           AA     AA           ","             AAAAA             ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","             AAAAA             ","           AA     AA           ","          A         A          ","         A           A         ","         A           A         ","        A             A        ","      G A             A G      ","      B A             A B      ","      G A             A G      ","        A             A        ","         A           A         ","         A           A         ","          A         A          ","           AA     AA           ","             AAAAA             ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","              GBG              ","             DDDDD             ","           DDAAAAADD           ","          DAA     AAD          ","         DA         AD         ","        DA           AD        ","        DA           AD        ","       DA             AD       ","     GGDA             ADGG     ","     BBDA      F      ADBB     ","     GGDA             ADGG     ","       DA             AD       ","        DA           AD        ","        DA           AD        ","         DA         AD         ","          DAA     AAD          ","           DDAAAAADD           ","             DDDDD             ","              GBG              ","              GBG              ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","              GBG              ","                               ","             AAAAA             ","           AA     AA           ","          A         A          ","         A           A         ","         A           A         ","        A             A        ","     GG A             A GG     ","     BB A             A BB     ","     GG A             A GG     ","        A             A        ","         A           A         ","         A           A         ","          A         A          ","           AA     AA           ","             AAAAA             ","                               ","              GBG              ","              GBG              ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","              GBG              ","                               ","             AAAAA             ","           AA     AA           ","          A         A          ","         A           A         ","         A           A         ","        A             A        ","     GG A             A GG     ","     BB A             A BB     ","     GG A             A GG     ","        A             A        ","         A           A         ","         A           A         ","          A         A          ","           AA     AA           ","             AAAAA             ","                               ","              GBG              ","              GBG              ","                               ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","              GBG              ","                               ","             AAAAA             ","           AA     AA           ","          A         A          ","         A           A         ","         A           A         ","        A             A        ","    G G A             A G G    ","    B B A             A B B    ","    G G A             A G G    ","        A             A        ","         A           A         ","         A           A         ","          A         A          ","           AA     AA           ","             AAAAA             ","                               ","              GBG              ","                               ","              GBG              ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","              GBG              ","              AAA              ","            AA   AA            ","          AA       AA          ","          A         A          ","         A           A         ","         A           A         ","    G  GA             AG  G    ","    B  BA             AB  B    ","    G  GA             AG  G    ","         A           A         ","         A           A         ","          A         A          ","          AA       AA          ","            AA   AA            ","              AAA              ","              GBG              ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","              GBG              ","                               ","            AAAAAAA            ","           A       A           ","          A         A          ","         A           A         ","         A           A         ","    G  G A           A G  G    ","    B  B A           A B  B    ","    G  G A           A G  G    ","         A           A         ","         A           A         ","          A         A          ","           A       A           ","            AAAAAAA            ","                               ","              GBG              ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","              GBG              ","                               ","             AAAAA             ","           AA     AA           ","          A         A          ","          A         A          ","         A           A         ","   G   G A           A G   G   ","   B   B A           A B   B   ","   G   G A           A G   G   ","         A           A         ","          A         A          ","          A         A          ","           AA     AA           ","             AAAAA             ","                               ","              GBG              ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","              GBG              ","              AAA              ","            AA   AA            ","           A       A           ","          A         A          ","          A         A          ","   G    GA           AG    G   ","   B    BA           AB    B   ","   G    GA           AG    G   ","          A         A          ","          A         A          ","           A       A           ","            AA   AA            ","              AAA              ","              GBG              ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","              GBG              ","                               ","             AAAAA             ","           AA     AA           ","           A       A           ","          A         A          ","   G    G A         A G    G   ","   B    B A         A B    B   ","   G    G A         A G    G   ","          A         A          ","           A       A           ","           AA     AA           ","             AAAAA             ","                               ","              GBG              ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               "},
		{"                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","              AAA              ","            AA   AA            ","           A       A           ","           A       A           ","  G     G A         A G     G  ","  B     B A         A B     B  ","  G     G A         A G     G  ","           A       A           ","           A       A           ","            AA   AA            ","              AAA              ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               "},
		{"                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","             AAAAA             ","            AA   AA            ","           AA     AA           ","  G      G A       A G      G  ","  B      B A       A B      B  ","  G      G A       A G      G  ","           AA     AA           ","            AA   AA            ","             AAAAA             ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               "},
		{"                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","              AAA              ","             AA AA             ","  G      G  AA   AA  G      G  ","  B      B  A     A  B      B  ","  G      G  AA   AA  G      G  ","             AA AA             ","              AAA              ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               "},
		{"                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","               A               "," G       G    AAA    G       G "," B       B   AAEAA   B       B "," G       G    AAA    G       G ","               A               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               "},
		{"                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               "," G        G   CDC   G        G "," B        B   DED   B        B "," G        G   CDC   G        G ","                               ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               "},
		{"                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","              CCC              "," G        G  CCDCC  G        G "," B        B  CDEDC  B        B "," G        G  CCDCC  G        G ","              CCC              ","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               "},
		{"                               ","             BBBBB             ","             BBBBB             ","             BBBBB             ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","              GBG              ","                               ","                               ","BBB           CCC           BBB","BBB       G  CCDCC  G       BBB","BBB       B  CDEDC  B       BBB","BBB       G  CCDCC  G       BBB","BBB           CCC           BBB","                               ","                               ","              GBG              ","                               ","                               ","                               ","                               ","                               ","                               ","                               ","             BBBBB             ","             BBBBB             ","             BBBBB             "},
		{"              BBB              ","             BBBBB             ","             BBBBB             ","             BBBBB             ","                               ","                               ","                               ","                               ","                               ","                               ","             BBBBB             ","             BGBGB             ","             BBBBB             ","                               ","BBB      BBB  CCC  BBB      BBB","BBB      BGB CCDCC BGB      BBB","BBB      BBB CDEDC BBB      BBB","BBB      BGB CCDCC BGB      BBB","BBB      BBB  CCC  BBB      BBB","                               ","             BBBBB             ","             BGBGB             ","             BBBBB             ","                               ","                               ","                               ","                               ","                               ","                               ","             BBBBB             ","             BBBBB             ","             BBBBB             "},
		{"              B~B              ","             BBBBB             ","             BBBBB             ","             BBBBB             ","             BBBBB             ","            BBBBBBB            ","            BBBBBBB            ","            BBBBBBB            ","           BBBBBBBBB           ","           BBBBBBBBB           ","          BBBBBBBBBBB          ","         BBBBBBBBBBBBB         ","       BBBBBBBBBBBBBBBBB       ","    BBBBBBBBBBBBBBBBBBBBBBB    ","BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB","BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB","BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB","BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB","BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB","    BBBBBBBBBBBBBBBBBBBBBBB    ","       BBBBBBBBBBBBBBBBB       ","         BBBBBBBBBBBBB         ","          BBBBBBBBBBB          ","           BBBBBBBBB           ","           BBBBBBBBB           ","            BBBBBBB            ","            BBBBBBB            ","            BBBBBBB            ","             BBBBB             ","             BBBBB             ","             BBBBB             ","             BBBBB             "},
		{"              BBB              ","             BBBBB             ","             BBBBB             ","             BBBBB             ","             BBBBB             ","            BBBBBBB            ","            BBBBBBB            ","            BBBBBBB            ","           BBBBBBBBB           ","           BBBBBBBBB           ","          BBBBBBBBBBB          ","         BBBBBBBBBBBBB         ","       BBBBBBBBBBBBBBBBB       ","    BBBBBBBBBBBBBBBBBBBBBBB    ","BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB","BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB","BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB","BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB","BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB","    BBBBBBBBBBBBBBBBBBBBBBB    ","       BBBBBBBBBBBBBBBBB       ","         BBBBBBBBBBBBB         ","          BBBBBBBBBBB          ","           BBBBBBBBB           ","           BBBBBBBBB           ","            BBBBBBB            ","            BBBBBBB            ","            BBBBBBB            ","             BBBBB             ","             BBBBB             ","             BBBBB             ","             BBBBB             "}
	};
    // spotless:on

    @Override
    public IStructureDefinition<GTCM_CrystallineInfinitier> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = StructureDefinition.<GTCM_CrystallineInfinitier>builder()
                .addShape(STRUCTURE_PIECE_MAIN, transpose(shape))
                .addElement('A', chainAllGlasses(-1, (te, t) -> te.glassTier = t, te -> te.glassTier))
                .addElement(
                    'B',
                    HatchElementBuilder.<GTCM_CrystallineInfinitier>builder()
                        .atLeast(Energy.or(ExoticEnergy))
                        .adder(GTCM_CrystallineInfinitier::addToMachineList)
                        .hint(1)
                        .casingIndex(((BlockCasings8) GregTechAPI.sBlockCasings8).getTextureIndex(10))
                        .buildAndChain(GregTechAPI.sBlockCasings8, 10))
                .addElement(
                    'C',
                    HatchElementBuilder.<GTCM_CrystallineInfinitier>builder()
                        .atLeast(InputBus, OutputBus, InputHatch, OutputHatch)
                        .adder(GTCM_CrystallineInfinitier::addToMachineList)
                        .hint(2)
                        .casingIndex(1028)
                        .buildAndChain(sBlockCasingsTT, 4))
                .addElement(
                    'D',
                    withChannel(
                        "fieldgeneratortier",
                        ofBlocksTiered(
                            GTCM_CrystallineInfinitier::getBlockFieldGeneratorTier,
                            ImmutableList.of(
                                Pair.of(sBlockCasingsTT, 6),
                                Pair.of(sBlockCasingsTT, 14),
                                Pair.of(StabilisationFieldGenerators, 0),
                                Pair.of(StabilisationFieldGenerators, 1),
                                Pair.of(StabilisationFieldGenerators, 2),
                                Pair.of(StabilisationFieldGenerators, 3),
                                Pair.of(StabilisationFieldGenerators, 4),
                                Pair.of(StabilisationFieldGenerators, 5),
                                Pair.of(StabilisationFieldGenerators, 6),
                                Pair.of(StabilisationFieldGenerators, 7),
                                Pair.of(StabilisationFieldGenerators, 8)),
                            -1,
                            (m, t) -> m.fieldGeneratorTier = t,
                            m -> m.fieldGeneratorTier)))
                .addElement('E', ofBlock(sBlockCasingsTT, 8))
                .addElement('F', ofBlock(sBlockCasingsTT, 9))
                .addElement('G', ofFrame(Materials.NaquadahAlloy))
                .build();
        }
        return STRUCTURE_DEFINITION;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        this.buildPiece(STRUCTURE_PIECE_MAIN, stackSize, hintsOnly, horizontalOffSet, verticalOffSet, depthOffSet);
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
        this.fieldGeneratorTier = -1;
        this.glassTier = -1;
        if (!checkPiece(STRUCTURE_PIECE_MAIN, horizontalOffSet, verticalOffSet, depthOffSet, errors)) return;
        if (this.fieldGeneratorTier == 0 || this.glassTier <= 0) {
            errors.add(internal_structure_issue);
            return;
        }

        if (glassTier < 12) {
            for (MTEHatch hatch : this.mExoticEnergyHatches) {
                if (this.glassTier < hatch.mTier) {
                    errors.add(StructureErrorRegistry.ENERGY_TIER_EXCEED_GLASS);
                    return;
                }
            }
        }

        euModifier = 1.0F / Math.max(fieldGeneratorTier, 1);
        maxParallel = settings().parallel(glassTier, fieldGeneratorTier, getTotalPowerTier());
        enablePerfectOverclock = fieldGeneratorTier >= settings().perfectOverclockFieldTier;

    }
    // endregion

    // region Processing Logic
    public int glassTier = -1;
    private int fieldGeneratorTier = -1;

    public static final UITexture[] tMachineModeIcons = {
        // #tr mode.0
        // # Mode: Autoclave
        // #zh_CN 高压釜模式
        GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_BENDING,

        // #tr mode.1
        // # Mode: Crystalline Forge
        // #zh_CN 晶胞铸造器模式
        GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_SINGULARITY,

        // #tr mode.2
        // # Mode: Chemical Bath
        // #zh_CN 化学浸洗机模式
        GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_LPF_FLUID };

    @Override
    public RecipeMap<?> getRecipeMap() {
        return switch (machineMode) {
            case 1 -> GTCMRecipe.CrystallineInfinitierRecipeMap;
            case 2 -> RecipeMaps.chemicalBathRecipes;
            default -> RecipeMaps.autoclaveRecipes;
        };
    }

    @NotNull
    @Override
    public Collection<RecipeMap<?>> getAvailableRecipeMaps() {
        return Arrays.asList(
            RecipeMaps.autoclaveRecipes,
            RecipeMaps.chemicalBathRecipes,
            GTCMRecipe.CrystallineInfinitierRecipeMap);
    }

    @Override
    protected float getSpeedBonus() {
        return 1f / settings().speedMultiplier(machineMode);
    }

    @Override
    public UITexture[] getMachineModeIcons() {
        return tMachineModeIcons;
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new GTCM_ProcessingLogic() {

            @NotNull
            @Override
            protected CheckRecipeResult validateRecipe(@NotNull GTRecipe recipe) {
                if (recipe.mSpecialValue > fieldGeneratorTier) {
                    return CheckRecipeResultRegistry.insufficientMachineTier(recipe.mSpecialValue);
                }
                return CheckRecipeResultRegistry.SUCCESSFUL;
            }

            @NotNull
            @Override
            public CheckRecipeResult process() {

                setEuModifier(getEuModifier());
                setSpeedBonus(getSpeedBonus());
                setOverclockType(
                    isEnablePerfectOverclock() ? OverclockType.PerfectOverclock : OverclockType.NormalOverclock);
                return super.process();
            }

        }.setMaxParallelSupplier(this::getTrueParallel);
    }

    public static Integer getBlockFieldGeneratorTier(Block block, int meta) {
        if (block == sBlockCasingsTT) {
            return switch (meta) {
                case 6 -> 1;
                case 14 -> 2;
                default -> null;
            };
        }
        if (block == StabilisationFieldGenerators) {
            return meta + 3;
        }
        return null;
    }

    // endregion

    // region NBT

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);

        aNBT.setInteger("fieldGeneratorTier", fieldGeneratorTier);
        aNBT.setInteger("glassTier", glassTier);
        aNBT.setByte("mode", (byte) machineMode);
    }

    @Override
    public void loadNBTData(final NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);

        fieldGeneratorTier = aNBT.getInteger("fieldGeneratorTier");
        glassTier = aNBT.getInteger("glassTier");
        machineMode = aNBT.getByte("mode");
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
            Textures.BlockIcons.getCasingTextureForId(GTUtility.getCasingTextureIndex(GregTechAPI.sBlockCasings8, 10)),
            OVERLAY_FRONT_ASSEMBLY_LINE,
            OVERLAY_FRONT_ASSEMBLY_LINE_GLOW,
            OVERLAY_FRONT_ASSEMBLY_LINE_ACTIVE,
            OVERLAY_FRONT_ASSEMBLY_LINE_ACTIVE_GLOW);
    }

    // endregion

    // region Tooltip

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        var cfg = settings();
        var tt = TEXT.tooltip();
        // spotless:off
        // #tr
        // # Autoclave | Crystalline Infinitier | Chemical Bath
        // #zh_CN 高压釜 | 晶胞铸造器 | 化学浸洗机
        tt.addMachineType()
            // #tr
            // # Controller block for the Crystalline Infinitier
            // #zh_CN 无限晶胞的控制器方块
            .addControllerInfo()
            // #tr
            // # {\GREEN}They're here. Grow and multiply without end.
            // #zh_CN {\GREEN}它在这里. 生生不息.
            .addInfo(1)
            // #tr
            // # With Gravitation Tech as a medium, we can control growth of crystalline cells more conveniently.
            // #zh_CN 有了引力科技作为媒介, 我们可以更方便的控制晶胞的生长.
            .addInfo(2)
            // #tr
            // # Higher glass tier, higher field generator tier, higher voltage tier means higher value of parallel.
            // #zh_CN 更高的玻璃等级, 力场发生器等级, 电压等级意味着更多的并行数.
            .addInfo(3)
            // #tr
            // # And higher field generator tier means lower Energy cost.
            // #zh_CN 同时更高的力场发生器等级让耗电变得更低.
            .addInfo(4);
        if (cfg.perfectOverclockFieldTier == 3) {
            // #tr
            // # Crude Stabilisation Field Generator enable Perfect Overclock.
            // #zh_CN 粗制稳定力场发生器等级+启用无损超频.
            tt.addInfo(5);
        } else {
            // #tr
            // # Field generator tier %d enables Perfect Overclock.
            // #zh_CN 力场发生器等级 %d 启用无损超频.
            tt.addInfo(7, cfg.perfectOverclockFieldTier);
        }
        // #tr
        // # Speed: Autoclave {\RED}%s{\GRAY} | Crystalline Infinitier {\RED}%s{\GRAY} | Chemical Bath {\RED}%s{\GRAY}.
        // #zh_CN 速度: 高压釜 {\RED}%s{\GRAY} | 晶胞铸造器 {\RED}%s{\GRAY} | 化学浸洗机 {\RED}%s{\GRAY}.
        tt.addInfo(
            6,
            MachineText.percent(cfg.autoclaveSpeedMultiplier),
            MachineText.percent(cfg.crystalSpeedMultiplier),
            MachineText.percent(cfg.chemicalBathSpeedMultiplier))
            .addInfo(TSTSharedLocalization.MachineTooltip.Tooltip_GlassTierLimitEnergyHatchTier)
            .addInfo(TSTSharedLocalization.MachineTooltip.textScrewdriverChangeMode)
            .beginStructureBlock(shape)
            .addInputHatch(TSTSharedLocalization.Structure.textUseBlueprint, 2)
            .addOutputHatch(TSTSharedLocalization.Structure.textUseBlueprint, 2)
            .addInputBus(TSTSharedLocalization.Structure.textUseBlueprint, 2)
            .addOutputBus(TSTSharedLocalization.Structure.textUseBlueprint, 2)
            .addEnergyHatch(TSTSharedLocalization.Structure.textUseBlueprint, 1)
            .toolTipFinisher();
        // spotless:on
        return tt;
    }

    // endregion

}
