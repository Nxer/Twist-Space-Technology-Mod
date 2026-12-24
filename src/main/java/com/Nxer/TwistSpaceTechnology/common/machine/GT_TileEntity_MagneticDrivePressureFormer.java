package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.common.misc.StructureErrorDefs.SimpleStructureErrors.internal_structure_issue;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.withChannel;
import static goodgenerator.loader.Loaders.compactFusionCoil;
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
import static gregtech.api.util.GTStructureUtility.ofCoil;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigText;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineMessage;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization;
import com.cleanroommc.modularui.drawable.UITexture;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import gregtech.api.GregTechAPI;
import gregtech.api.enums.HeatingCoilLevel;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.structure.error.StructureError;
import gregtech.api.structure.error.StructureErrors;
import gregtech.api.util.HatchElementBuilder;
import gregtech.api.util.MultiblockTooltipBuilder;

@SkipGenerateDescription
public class GT_TileEntity_MagneticDrivePressureFormer
    extends GTCM_MultiMachineBase<GT_TileEntity_MagneticDrivePressureFormer> {

    // #tr name
    // # Magnetic Drive Pressure Former
    // #zh_CN 磁驱压力成型机
    public static final String MACHINE_ID = "MagneticDrivePressureFormer";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        {
            section(ConfigText.GENERAL.text);
        }

        public final int parallel = parallel("parallel", 1024, 65536);
        public final float euMultiplier = power(0.75f);
        public final int coilSpeedFactor = integer(
            "coilSpeedFactor",
            1,
            1,
            256,
            "Mode speed × (1 + coil tier × this value) | 实际速度倍率 = 模式速度倍率 × (1 + 线圈等级 × 此值)");
        public final int laserGlassTier = integer(
            "laserGlassTier",
            10,
            1,
            12,
            "Minimum glass tier for laser hatches | 激光仓最低玻璃等级");

        {
            section("Extruder | 压模模式");
        }

        public final double extruderSpeedMultiplier = baseSpeed("extruderSpeedMultiplier", 8.0);
        public final int extruderPerfectOcCoilTier = integer(
            "extruderPerfectOcCoilTier",
            11,
            0,
            13,
            "Minimum coil tier for perfect overclocking | 无损超频最低线圈等级");

        {
            section("Other modes | 其他模式");
        }

        public final double otherSpeedMultiplier = baseSpeed("otherSpeedMultiplier", 16.0);

        private double baseSpeed(String key, double fallback) {
            return decimal(key, fallback, 1.0, 256.0, ConfigText.SPEED.text);
        }

        public double speedMultiplier(boolean extruder, int coilTier) {
            double base = extruder ? extruderSpeedMultiplier : otherSpeedMultiplier;
            return base * (1 + coilTier * coilSpeedFactor);
        }

        public double durationMultiplier(boolean extruder, int coilTier) {
            return 1d / speedMultiplier(extruder, coilTier);
        }
    }

    public enum Message implements MachineMessage {

        // #tr
        // # Glass Tier
        // #zh_CN 玻璃等级
        GLASS_TIER,

        // #tr
        // # Coil Level
        // #zh_CN 线圈等级
        COIL_LEVEL,

        // #tr
        // # Enabled Perfect Overclock
        // #zh_CN 已启用无损超频
        PERFECT_OVERCLOCK
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public GT_TileEntity_MagneticDrivePressureFormer(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
        registerTooltipCredits(ID.NXER);
    }

    public GT_TileEntity_MagneticDrivePressureFormer(String aName) {
        super(aName);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new GT_TileEntity_MagneticDrivePressureFormer(this.mName);
    }
    // endregion

    // region Structure
    private final int horizontalOffSet = 7;
    private final int verticalOffSet = 7;
    private final int depthOffSet = 0;
    private static final String STRUCTURE_PIECE_MAIN = "main";

    // spotless:off
    private final String[][] shape = new String[][]{
        {"     DDDDD     ","       D       ","       D       ","       D       ","     DDDDD     ","       D       ","       D       ","       D       ","     DDDDD     ","       D       ","       D       ","       D       ","       D       ","       D       ","       D       ","       D       ","     DDDDD     ","       D       ","       D       ","       D       ","     DDDDD     ","       D       ","       D       ","       D       ","     DDDDD     "},
        {"   DDFFDFFDD   ","     FFFFF     ","     FFFFF     ","     FFFFF     ","   DDFFFFFDD   ","     AAAAA     ","     AAAAA     ","     AAAAA     ","   DDAAAAADD   ","     AAAAA     ","     AAAAA     ","     AAAAA     ","     AAAAA     ","     AAAAA     ","     AAAAA     ","     AAAAA     ","   DDAAAAADD   ","     AAAAA     ","     AAAAA     ","     AAAAA     ","   DDFFFFFDD   ","     FFFFF     ","     FFFFF     ","     FFFFF     ","   DDFFDFFDD   "},
        {"  DFFFFDFFFFD  ","   FFBBBBBFF   ","   FFBBBBBFF   ","   FFBBBBBFF   ","  DFF     FFD  ","   AA     AA   ","   AA     AA   ","   AA     AA   ","  DAA     AAD  ","   AA     AA   ","   AA     AA   ","   AA     AA   ","   AA     AA   ","   AA     AA   ","   AA     AA   ","   AA     AA   ","  DAA     AAD  ","   AA     AA   ","   AA     AA   ","   AA     AA   ","  DFF     FFD  ","   FFBBBBBFF   ","   FFBBBBBFF   ","   FFBBBBBFF   ","  DFFFFDFFFFD  "},
        {" DFFFFFDFFFFFD ","  FBBBBBBBBBF  ","  FBBBBBBBBBF  ","  FBBBBBBBBBF  "," DF         FD ","  A         A  ","  A         A  ","  A         A  "," DA         AD ","  A         A  ","  A         A  ","  A         A  ","  A         A  ","  A         A  ","  A         A  ","  A         A  "," DA         AD ","  A         A  ","  A         A  ","  A         A  "," DF         FD ","  FBBBBBBBBBF  ","  FBBBBBBBBBF  ","  FBBBBBBBBBF  "," DFFFFFDFFFFFD "},
        {" DFFFFFDFFFFFD ","  FBBB   BBBF  ","  FBBB   BBBF  ","  FBBB   BBBF  "," DF         FD ","  A         A  ","  A         A  ","  A         A  "," DA   EEE   AD ","  A         A  ","  A   EEE   A  ","  A         A  ","  A         A  ","  A         A  ","  A   EEE   A  ","  A         A  "," DA   EEE   AD ","  A         A  ","  A         A  ","  A         A  "," DF         FD ","  FBBB   BBBF  ","  FBBB   BBBF  ","  FBBB   BBBF  "," DFFFFFDFFFFFD "},
        {"DFFFFFDDDFFFFFD"," FBBB     BBBF "," FBBB     BBBF "," FBBB     BBBF ","DF           FD"," A           A "," A           A "," A           A ","DA   E   E   AD"," A           A "," A   E   E   A "," A           A "," A           A "," A           A "," A   E   E   A "," A           A ","DA   E   E   AD"," A           A "," A           A "," A           A ","DF           FD"," FBBB     BBBF "," FBBB     BBBF "," FBBB     BBBF ","DFFFFFDDDFFFFFD"},
        {"DFFFFDDDDDFFFFD"," FBB   C   BBF "," FBB   C   BBF "," FBB   C   BBF ","DF     C     FD"," A     C     A "," A     C     A "," A     C     A ","DA  E  C  E  AD"," A     C     A "," A  E FFF E  A "," A           A "," A           A "," A           A "," A  E FFF E  A "," A     C     A ","DA  E  C  E  AD"," A     C     A "," A     C     A "," A     C     A ","DF     C     FD"," FBB   C   BBF "," FBB   C   BBF "," FBB   C   BBF ","DFFFFDDDDDFFFFD"},
        {"DDDDDDD~DDDDDDD","DFBB  CCC  BBFD","DFBB  CCC  BBFD","DFBB  CCC  BBFD","DF    CCC    FD","DA    CCC    AD","DA    CCC    AD","DA    CCC    AD","DA  E CCC E  AD","DA    CCC    AD","DA  E FFF E  AD","DA           AD","DA           AD","DA           AD","DA  E FFF E  AD","DA    CCC    AD","DA  E CCC E  AD","DA    CCC    AD","DA    CCC    AD","DA    CCC    AD","DF    CCC    FD","DFBB  CCC  BBFD","DFBB  CCC  BBFD","DFBB  CCC  BBFD","DDDDDDDFDDDDDDD"},
        {"DFFFFDDDDDFFFFD"," FBB   C   BBF "," FBB   C   BBF "," FBB   C   BBF ","DF     C     FD"," A     C     A "," A     C     A "," A     C     A ","DA  E  C  E  AD"," A     C     A "," A  E FFF E  A "," A           A "," A           A "," A           A "," A  E FFF E  A "," A     C     A ","DA  E  C  E  AD"," A     C     A "," A     C     A "," A     C     A ","DF     C     FD"," FBB   C   BBF "," FBB   C   BBF "," FBB   C   BBF ","DFFFFDDDDDFFFFD"},
        {"DFFFFFDDDFFFFFD"," FBBB     BBBF "," FBBB     BBBF "," FBBB     BBBF ","DF           FD"," A           A "," A           A "," A           A ","DA   E   E   AD"," A           A "," A   E   E   A "," A           A "," A           A "," A           A "," A   E   E   A "," A           A ","DA   E   E   AD"," A           A "," A           A "," A           A ","DF           FD"," FBBB     BBBF "," FBBB     BBBF "," FBBB     BBBF ","DFFFFFDDDFFFFFD"},
        {" DFFFFFDFFFFFD ","  FBBB   BBBF  ","  FBBB   BBBF  ","  FBBB   BBBF  "," DF         FD ","  A         A  ","  A         A  ","  A         A  "," DA   EEE   AD ","  A         A  ","  A   EEE   A  ","  A         A  ","  A         A  ","  A         A  ","  A   EEE   A  ","  A         A  "," DA   EEE   AD ","  A         A  ","  A         A  ","  A         A  "," DF         FD ","  FBBB   BBBF  ","  FBBB   BBBF  ","  FBBB   BBBF  "," DFFFFFDFFFFFD "},
        {" DFFFFFDFFFFFD ","  FBBBBBBBBBF  ","  FBBBBBBBBBF  ","  FBBBBBBBBBF  "," DF         FD ","  A         A  ","  A         A  ","  A         A  "," DA         AD ","  A         A  ","  A         A  ","  A         A  ","  A         A  ","  A         A  ","  A         A  ","  A         A  "," DA         AD ","  A         A  ","  A         A  ","  A         A  "," DF         FD ","  FBBBBBBBBBF  ","  FBBBBBBBBBF  ","  FBBBBBBBBBF  "," DFFFFFDFFFFFD "},
        {"  DFFFFDFFFFD  ","   FFBBBBBFF   ","   FFBBBBBFF   ","   FFBBBBBFF   ","  DFF     FFD  ","   AA     AA   ","   AA     AA   ","   AA     AA   ","  DAA     AAD  ","   AA     AA   ","   AA     AA   ","   AA     AA   ","   AA     AA   ","   AA     AA   ","   AA     AA   ","   AA     AA   ","  DAA     AAD  ","   AA     AA   ","   AA     AA   ","   AA     AA   ","  DFF     FFD  ","   FFBBBBBFF   ","   FFBBBBBFF   ","   FFBBBBBFF   ","  DFFFFDFFFFD  "},
        {"   DDFFDFFDD   ","     FFFFF     ","     FFFFF     ","     FFFFF     ","   DDFFFFFDD   ","     AAAAA     ","     AAAAA     ","     AAAAA     ","   DDAAAAADD   ","     AAAAA     ","     AAAAA     ","     AAAAA     ","     AAAAA     ","     AAAAA     ","     AAAAA     ","     AAAAA     ","   DDAAAAADD   ","     AAAAA     ","     AAAAA     ","     AAAAA     ","   DDFFFFFDD   ","     FFFFF     ","     FFFFF     ","     FFFFF     ","   DDFFDFFDD   "},
        {"     DDDDD     ","       D       ","       D       ","       D       ","     DDDDD     ","       D       ","       D       ","       D       ","     DDDDD     ","       D       ","       D       ","       D       ","       D       ","       D       ","       D       ","       D       ","     DDDDD     ","       D       ","       D       ","       D       ","     DDDDD     ","       D       ","       D       ","       D       ","     DDDDD     "}
    };
    // spotless:on

    private static IStructureDefinition<GT_TileEntity_MagneticDrivePressureFormer> STRUCTURE_DEFINITION = null;

    @Override
    public IStructureDefinition<GT_TileEntity_MagneticDrivePressureFormer> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = StructureDefinition.<GT_TileEntity_MagneticDrivePressureFormer>builder()
                .addShape(STRUCTURE_PIECE_MAIN, transpose(shape))
                .addElement('A', chainAllGlasses(-1, (te, t) -> te.glassTier = t, te -> te.glassTier))
                .addElement('B', ofBlock(compactFusionCoil, 0))
                .addElement('C', ofBlock(GregTechAPI.sBlockCasings2, 5))
                .addElement(
                    'D',
                    HatchElementBuilder.<GT_TileEntity_MagneticDrivePressureFormer>builder()
                        .atLeast(InputBus, OutputBus, InputHatch, OutputHatch)
                        .adder(GT_TileEntity_MagneticDrivePressureFormer::addToMachineList)
                        .hint(1)
                        .casingIndex(62)
                        .buildAndChain(GregTechAPI.sBlockCasings4, 14))
                .addElement(
                    'E',
                    withChannel(
                        "coil",
                        ofCoil(
                            GT_TileEntity_MagneticDrivePressureFormer::setCoilLevel,
                            GT_TileEntity_MagneticDrivePressureFormer::getCoilLevel)))
                .addElement(
                    'F',
                    HatchElementBuilder.<GT_TileEntity_MagneticDrivePressureFormer>builder()
                        .atLeast(Energy.or(ExoticEnergy))
                        .adder(GT_TileEntity_MagneticDrivePressureFormer::addToMachineList)
                        .hint(2)
                        .casingIndex(183)
                        .buildAndChain(GregTechAPI.sBlockCasings8, 7))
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
        this.glassTier = -1;
        this.coilLevel = HeatingCoilLevel.None;
        if (!checkPiece(STRUCTURE_PIECE_MAIN, horizontalOffSet, verticalOffSet, depthOffSet, errors)) return;
        if (this.glassTier <= 0) {
            errors.add(internal_structure_issue);
            return;
        }
        int requiredGlassTier = settings().laserGlassTier;
        if (this.glassTier < requiredGlassTier) {
            for (MTEHatch hatch : this.mExoticEnergyHatches) {
                if (hatch.getConnectionType() == MTEHatch.ConnectionType.LASER) {
                    errors.add(StructureErrors.glassTierNotEnough(requiredGlassTier));
                    return;
                }
            }
        }
    }
    // endregion

    // region Processing Logic
    /**
     * Use to check recipe in mode.
     * <li>0 = Extruder
     * <li>1 = Bending Machine
     * <li>2 = Forming Press
     * <li>3 = Forge Hammer
     */
    public int glassTier;

    public HeatingCoilLevel coilLevel = HeatingCoilLevel.None;

    public static final UITexture[] tMachineModeIcons = new UITexture[] {
        GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_PACKAGER, GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_BENDING,
        GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_FORMING, GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_COMPRESSING };

    @Override
    public RecipeMap<?> getRecipeMap() {
        switch (machineMode) {
            case 1:
                return RecipeMaps.benderRecipes;
            case 2:
                return RecipeMaps.formingPressRecipes;
            case 3:
                return RecipeMaps.hammerRecipes;
            default:
                return RecipeMaps.extruderRecipes;
        }
    }

    @NotNull
    @Override
    public Collection<RecipeMap<?>> getAvailableRecipeMaps() {
        return Arrays.asList(
            RecipeMaps.benderRecipes,
            RecipeMaps.formingPressRecipes,
            RecipeMaps.hammerRecipes,
            RecipeMaps.extruderRecipes);
    }

    @Override
    public int totalMachineMode() {
        /*
         * 0 - Extruder
         * 1 - Bending Machine
         * 2 - Forming Press
         * 3 - Forge Hammer
         */
        return 4;
    }

    @Override
    public UITexture[] getMachineModeIcons() {
        return tMachineModeIcons;
    }

    @Override
    public String getMachineModeName() {
        // #tr mode.0
        // # Mode: Extruder
        // #zh_CN 压模机模式

        // #tr mode.1
        // # Mode: Bending Machine
        // #zh_CN 卷板机模式

        // #tr mode.2
        // # Mode: Forming Press
        // #zh_CN 冲压机床模式

        // #tr mode.3
        // # Mode: Forge Hammer
        // #zh_CN 锻造锤模式
        return TEXT.tr("mode." + machineMode);
    }

    @Override
    public int getMaxParallelRecipes() {
        return settings().parallel;
    }

    @Override
    protected float getEuModifier() {
        return settings().euMultiplier;
    }

    @Override
    protected float getSpeedBonus() {
        return (float) settings().durationMultiplier(machineMode == 0, coilLevel.getTier());
    }

    @Override
    protected boolean isEnablePerfectOverclock() {
        return machineMode != 0 || coilLevel.getTier() >= settings().extruderPerfectOcCoilTier;
    }

    public HeatingCoilLevel getCoilLevel() {
        return coilLevel;
    }

    public void setCoilLevel(HeatingCoilLevel coilLevel) {
        this.coilLevel = coilLevel;
    }

    // Scanner Info
    @Override
    public String[] getInfoData() {
        return TSTUtils.buildInfoData(super.getInfoData(), info -> {
            info.add(Message.GLASS_TIER.scan(Integer.toString(glassTier)));
            info.add(Message.COIL_LEVEL.scan(Integer.toString(coilLevel.getTier())));
            info.add(Message.PERFECT_OVERCLOCK.scan(Boolean.toString(isEnablePerfectOverclock())));
        });
    }

    // endregion

    // region NBT

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);

        aNBT.setByte("mode", (byte) machineMode);
    }

    @Override
    public void loadNBTData(final NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);

        machineMode = aNBT.getByte("mode");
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
            Textures.BlockIcons.getCasingTextureForId(62),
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
        String coil = HeatingCoilLevel.getFromTier((byte) cfg.extruderPerfectOcCoilTier)
            .getName();
        return TEXT.tooltip()
            // spotless:off
            // #tr
            // # Extruder | Bending Machine | Forming Press | Forge Hammer
            // #zh_CN 压模机 | 卷板机 | 冲压机床 | 锻造锤
            .addMachineType()
            // #tr
            // # Controller block for the Magnetic Drive Pressure Former.
            // #zh_CN 磁驱压力成型机的控制器方块
            .addControllerInfo()
            // #tr
            // # {\AQUA}Simple applications of Maxwell's equations.
            // #zh_CN {\AQUA}麦克斯韦方程的简单应用.
            .addInfo(1)
            // #tr
            // # No difficulty ! No hurry !
            // #zh_CN 轻而易举, 从容不迫！
            .addInfo(2)
            // #tr
            // # {\GOLD}Extruder Mode:
            // #zh_CN {\GOLD}压模机模式:
            .addInfo(3)
            // #tr
            // # {\RED}%sx{\GRAY} speed | Perfect overclocking with %s coils or better
            // #zh_CN %s倍速 | %s线圈及以上解锁无损超频
            .addInfo(4, multiplier(cfg.extruderSpeedMultiplier), coil)
            // #tr
            // # {\GOLD}Bending and Forming Press and Forge Hammer Mode:
            // #zh_CN {\GOLD}卷板机|冲压机床|锻造锤模式:
            .addInfo(5)
            // #tr
            // # {\RED}%sx{\GRAY} speed | Enable Perfect Overclock
            // #zh_CN %s倍速 | 无损超频
            .addInfo(6, multiplier(cfg.otherSpeedMultiplier))
            .addSeparator()
            // #tr
            // # {\AQUA}%sx{\GRAY} Parallel.
            // #zh_CN {\AQUA}%sx{\GRAY} 并行.
            .addInfo(7, cfg.parallel)
            // #tr
            // # Extra {\RED}+%s{\GRAY} speed multiplier per Coil Level.
            // #zh_CN 线圈等级每提高1级, 额外加速{\RED}%s{\GRAY}, 线圈加速部分独立计算.
            .addInfo(8, cfg.coilSpeedFactor * 100 + "%")
            // #tr
            // # Laser energy hatches require %s glass or better.
            // #zh_CN %s 级及以上玻璃解锁激光仓.
            .addInfo(9, TSTUtils.getPowerTierName(cfg.laserGlassTier))
            .beginStructureBlock(shape)
            .addController(TSTSharedLocalization.Structure.textTopCenter)
            // #tr
            // # Frame location, Osmiridium Casing.
            // #zh_CN 框架位置, 铱锇机械方块.
            .addInputHatch(TEXT.structure(1), 1)
            .addOutputHatch(TEXT.structure(1), 1)
            .addInputBus(TEXT.structure(1), 1)
            .addOutputBus(TEXT.structure(1), 1)
            // #tr
            // # The white, Iridium Casing, and the bottom center.
            // #zh_CN 铱强化机械方块, 和机器底层中心.
            .addEnergyHatch(TEXT.structure(2), 2)
            .toolTipFinisher();
        // spotless:on
    }

    private static String multiplier(double speed) {
        return BigDecimal.valueOf(speed)
            .stripTrailingZeros()
            .toPlainString();
    }

    // endregion

    // region Hatch Registration

    @Override
    public boolean addToMachineList(IGregTechTileEntity aTileEntity, int aBaseCasingIndex) {
        return super.addToMachineList(aTileEntity, aBaseCasingIndex)
            || addExoticEnergyInputToMachineList(aTileEntity, aBaseCasingIndex);
    }

    // endregion

}
