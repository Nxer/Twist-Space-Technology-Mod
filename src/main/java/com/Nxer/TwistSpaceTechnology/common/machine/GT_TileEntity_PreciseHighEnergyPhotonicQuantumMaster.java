package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.PhotonControllerUpgrade;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofChain;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.onElementPass;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.Maintenance;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.HatchElement.OutputHatch;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_GLOW;
import static tectech.thing.casing.TTCasingsContainer.sBlockCasingsTT;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.common.recipeMap.GTCMRecipe;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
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
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTStructureUtility;
import gregtech.api.util.MultiblockTooltipBuilder;

@SkipGenerateDescription
public class GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster
    extends GTCM_MultiMachineBase<GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster> {

    // #tr name
    // # Precise High-Energy Photonic Quantum Master
    // #zh_CN 精密高能光量子掌控者
    public static final String MACHINE_ID = "PreciseHighEnergyPhotonicQuantumMaster";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final int laserParallel = integer("laserParallel", 256, 1, 65536, "Laser engraver parallel | 激光蚀刻并行");
        public final int laserSpeedMultiplier = integer(
            "laserSpeedMultiplier",
            2,
            1,
            256,
            "Laser engraver speed multiplier | 激光蚀刻速度倍率");
        public final int photonParallel = integer(
            "photonParallel",
            16,
            1,
            65536,
            "Photon controller parallel | 光子掌控并行");
        public final int photonSpeedMultiplier = integer(
            "photonSpeedMultiplier",
            1,
            1,
            256,
            "Photon controller speed multiplier | 光子掌控速度倍率");
        public final int[] upgradeSpeedIncrements = intTable(
            "upgradeSpeedIncrements",
            new int[] { 100, 200, 300, 400, 500, 1000, 2000, 4000, 7000, 10000, 14000, 19000, 25000, 32000 },
            14,
            "Upgrade speed increments (LV to MAX) | 各级升级方块速度增量（LV 至 MAX）");
    }

    public enum Message implements MachineMessage {

        // #tr
        // # Total Speed Increment
        // #zh_CN 总速度增量
        TOTAL_SPEED_INCREMENT,

        // #tr
        // # Perfect Overclock
        // #zh_CN 无损超频
        PERFECT_OVERCLOCK
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
        registerTooltipCredits(ID.NXER);
    }

    public GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster(String aName) {
        super(aName);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster(this.mName);
    }
    // endregion

    // region Structure
    private static final String STRUCTURE_PIECE_MAIN = "main";

    // spotless:off
    private static final String[][] shape = new String[][] {
        { "               ", "DDDDDDDDDDDDDDD", "DDDDDDDDDDDDDDD", "               ", "               ", "               ", "DDDDDDDDDDDDDDD", "DDDDDDDDDDDDDDD", "     DDDDD     " },
        { "     DDDDD     ", "D   DCCCCCD   D", "DEEEEEEEEEEEEED", "DXXXXXXXXXXXXXD", "DXXXXXXXXXXXXXD", "DXXXXXXXXXXXXXD", "DEEEEEEEEEEEEED", "DDDDDCCCCCDDDDD", "     DAAAD     " },
        { "     DMMMD     ", "DDDDDCCCCCDDDDD", "DBBBBBBBBBBBBBD", " I           I ", " I           I ", " I           I ", "DBBBBBBBBBBBBBD", "DDDDDCCCCCDDDDD", "DDDDDDAAADDDDDD" },
        { "     DM~MD     ", "DDDDDCCCCCDDDDD", "DCCCCCCCCCCCCCD", " I           I ", " I           I ", " I           I ", "DCCCCCCCCCCCCCD", "DDDDDCCCCCDDDDD", "DAAAAAAAAAAAAAD" },
        { "     DMMMD     ", "DDDDDCCCCCDDDDD", "DBBBBBBBBBBBBBD", " I           I ", " I           I ", " I           I ", "DBBBBBBBBBBBBBD", "DDDDDCCCCCDDDDD", "DDDDDDAAADDDDDD" },
        { "     DDDDD     ", "D   DCCCCCD   D", "DEEEEEEEEEEEEED", "DXXXXXXXXXXXXXD", "DXXXXXXXXXXXXXD", "DXXXXXXXXXXXXXD", "DEEEEEEEEEEEEED", "DDDDDCCCCCDDDDD", "     DAAAD     " },
        { "               ", "DDDDDDDDDDDDDDD", "DDDDDDDDDDDDDDD", "               ", "               ", "               ", "DDDDDDDDDDDDDDD", "DDDDDDDDDDDDDDD", "     DDDDD     " } };
    // spotless:on

    private static final int horizontalOffSet = 7;
    private static final int verticalOffSet = 3;
    private static final int depthOffSet = 0;
    private static IStructureDefinition<GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster> STRUCTURE_DEFINITION = null;

    /**
     * Due to limitation of Java type system, you might need to do an unchecked cast. HOWEVER, the returned
     * IStructureDefinition is expected to be evaluated against current instance only, and should not be used against
     * other instances, even for those of the same class.
     */
    @Override
    public IStructureDefinition<GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = StructureDefinition.<GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster>builder()
                .addShape(STRUCTURE_PIECE_MAIN, transpose(shape))
                .addElement('B', ofBlock(GregTechAPI.sBlockCasings2, 5))
                .addElement('C', ofBlock(GregTechAPI.sBlockCasings2, 9))
                .addElement('D', ofBlock(GregTechAPI.sBlockCasings8, 7))
                .addElement('E', ofBlock(GregTechAPI.sBlockCasings9, 1))
                .addElement(
                    'M',
                    GTStructureUtility.buildHatchAdder(GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster.class)
                        .atLeast(Maintenance)
                        .hint(1)
                        .casingIndex(183)
                        .buildAndChain(GregTechAPI.sBlockCasings8, 7))
                .addElement(
                    'I',
                    GTStructureUtility.buildHatchAdder(GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster.class)
                        .atLeast(InputBus, InputHatch, OutputBus, OutputHatch)
                        .hint(2)
                        .casingIndex(183)
                        .buildAndChain(GregTechAPI.sBlockCasings8, 7))
                .addElement(
                    'X',
                    GTStructureUtility.buildHatchAdder(GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster.class)
                        .atLeast(Energy.or(ExoticEnergy))
                        .hint(3)
                        .casingIndex(1024)
                        .buildAndChain(sBlockCasingsTT, 0))
                .addElement(
                    'A',
                    ofChain(
                        onElementPass(
                            x -> x.totalSpeedIncrement += settings().upgradeSpeedIncrements[0],
                            ofBlock(PhotonControllerUpgrade, 0)),
                        onElementPass(
                            x -> x.totalSpeedIncrement += settings().upgradeSpeedIncrements[1],
                            ofBlock(PhotonControllerUpgrade, 1)),
                        onElementPass(
                            x -> x.totalSpeedIncrement += settings().upgradeSpeedIncrements[2],
                            ofBlock(PhotonControllerUpgrade, 2)),
                        onElementPass(
                            x -> x.totalSpeedIncrement += settings().upgradeSpeedIncrements[3],
                            ofBlock(PhotonControllerUpgrade, 3)),
                        onElementPass(
                            x -> x.totalSpeedIncrement += settings().upgradeSpeedIncrements[4],
                            ofBlock(PhotonControllerUpgrade, 4)),
                        onElementPass(
                            x -> x.totalSpeedIncrement += settings().upgradeSpeedIncrements[5],
                            ofBlock(PhotonControllerUpgrade, 5)),
                        onElementPass(
                            x -> x.totalSpeedIncrement += settings().upgradeSpeedIncrements[6],
                            ofBlock(PhotonControllerUpgrade, 6)),
                        onElementPass(
                            x -> x.totalSpeedIncrement += settings().upgradeSpeedIncrements[7],
                            ofBlock(PhotonControllerUpgrade, 7)),
                        onElementPass(
                            x -> x.totalSpeedIncrement += settings().upgradeSpeedIncrements[8],
                            ofBlock(PhotonControllerUpgrade, 8)),
                        onElementPass(
                            x -> x.totalSpeedIncrement += settings().upgradeSpeedIncrements[9],
                            ofBlock(PhotonControllerUpgrade, 9)),
                        onElementPass(
                            x -> x.totalSpeedIncrement += settings().upgradeSpeedIncrements[10],
                            ofBlock(PhotonControllerUpgrade, 10)),
                        onElementPass(x -> {
                            x.totalSpeedIncrement += settings().upgradeSpeedIncrements[11];
                            x.enablePerfectOverclock = true;
                        }, ofBlock(PhotonControllerUpgrade, 11)),
                        onElementPass(x -> {
                            x.totalSpeedIncrement += settings().upgradeSpeedIncrements[12];
                            x.enablePerfectOverclock = true;
                        }, ofBlock(PhotonControllerUpgrade, 12)),
                        onElementPass(x -> {
                            x.totalSpeedIncrement += settings().upgradeSpeedIncrements[13];
                            x.enablePerfectOverclock = true;
                        }, ofBlock(PhotonControllerUpgrade, 13)),
                        ofBlock(GregTechAPI.sBlockCasings8, 7)))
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

    /**
     * Checks the Machine. You have to assign the MetaTileEntities for the Hatches here.
     *
     * @param aBaseMetaTileEntity
     * @param aStack
     */
    @Override
    public void checkMachine(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack, List<StructureError> errors) {
        repairMachine();
        this.totalSpeedIncrement = 0;
        this.enablePerfectOverclock = false;
        if (!checkPiece(STRUCTURE_PIECE_MAIN, horizontalOffSet, verticalOffSet, depthOffSet, errors)) {
            return;
        }

        speedBonus = 10000F / (10000F + totalSpeedIncrement);

    }
    // endregion

    // region Processing Logic
    protected int totalSpeedIncrement = 0;

    public static final UITexture[] tMachineModeIcons = new UITexture[] {
        GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_COMPRESSING, GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_SINGULARITY };

    @Override
    public RecipeMap<?> getRecipeMap() {
        if (machineMode == 1) {
            return GTCMRecipe.PreciseHighEnergyPhotonicQuantumMasterRecipeMap;
        }
        return RecipeMaps.laserEngraverRecipes;
    }

    @NotNull
    @Override
    public Collection<RecipeMap<?>> getAvailableRecipeMaps() {
        return Arrays
            .asList(GTCMRecipe.PreciseHighEnergyPhotonicQuantumMasterRecipeMap, RecipeMaps.laserEngraverRecipes);
    }

    @Override
    public int totalMachineMode() {
        /*
         * 0 - Laser Engraver
         * 1 - Photon Manipulator
         */
        return 2;
    }

    @Override
    public UITexture[] getMachineModeIcons() {
        return tMachineModeIcons;
    }

    @Override
    public String getMachineModeName() {
        // #tr mode.0
        // # Mode: Laser Engraver
        // #zh_CN 激光蚀刻机模式

        // #tr mode.1
        // # Mode: Photon Manipulator
        // #zh_CN 光子掌控者模式
        return TEXT.tr("mode." + machineMode);
    }

    @Override
    public int getMaxParallelRecipes() {
        return machineMode == 1 ? settings().photonParallel : settings().laserParallel;
    }

    @Override
    protected float getSpeedBonus() {
        return speedBonus / (machineMode == 1 ? settings().photonSpeedMultiplier : settings().laserSpeedMultiplier);
    }

    @Override
    public String[] getInfoData() {
        return TSTUtils.buildInfoData(super.getInfoData(), info -> {
            info.add(Message.TOTAL_SPEED_INCREMENT.scan(Integer.toString(totalSpeedIncrement)));
            info.add(Message.PERFECT_OVERCLOCK.scan(Boolean.toString(enablePerfectOverclock)));
        });
    }

    // endregion

    // region NBT

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);

        aNBT.setBoolean("mode", machineMode == 1);
        aNBT.setInteger("totalSpeedIncrement", totalSpeedIncrement);
    }

    @Override
    public void loadNBTData(final NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);

        machineMode = aNBT.getBoolean("mode") ? 1 : 0;
        totalSpeedIncrement = aNBT.getInteger("totalSpeedIncrement");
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

    // tooltips
    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        var cfg = settings();
        var tt = TEXT.tooltip();
        // spotless:off
        // #tr
        // # Photon Controller/Laser Engraver
        // #zh_CN 光子掌控者/激光蚀刻机
        tt.addMachineType()
            // #tr
            // # Controller block for the Precise High-Energy Photonic Quantum Master
            // #zh_CN 精密高能光量子掌控者的控制器方块
            .addControllerInfo()
            // #tr
            // # {\BLUE}Prism tank in order, sir.
            // #zh_CN {\BLUE}Prism tank in order, sir.
            .addInfo(1)
            // #tr
            // # Control Photons on the scale of 10⁻² meters.
            // #zh_CN 在10¯¹² m 尺度上掌控光子.
            .addInfo(2)
            // #tr
            // # Install Photonic Intensifier on the back side of the structure to dramatically increase production speeds.
            // #zh_CN 可以在机器背面对应位置安装光量子增幅器,大幅提高处理速度.
            .addInfo(3)
            // #tr
            // # Multi upgrade modules can be stacked. Also can be uninstalled. Replace using normal Casing.
            // #zh_CN 多个光量子增幅器效果可以叠加,当然也可以不安装,使用强化镀铱机械方块占位.
            .addInfo(4)
            // #tr
            // # Use screwdriver to change mode.
            // #zh_CN 使用螺丝刀切换模式.
            .addInfo(5)
            // #tr
            // # {\GOLD}Photon Controller mode:
            // #zh_CN {\GOLD}光子掌控者模式:
            .addInfo(6)
            // #tr
            // # {\AQUA}%sx{\GRAY} Parallel | Speed: {\RED}%s{\GRAY}
            // #zh_CN {\AQUA}%sx{\GRAY} 并行 | 速度: {\RED}%s{\GRAY}
            .addInfo(7, cfg.photonParallel, MachineText.percent(cfg.photonSpeedMultiplier))
            // #tr
            // # {\GOLD}Laser Engraver mode:
            // #zh_CN {\GOLD}激光蚀刻机模式:
            .addInfo(8)
            // #tr
            // # {\AQUA}%sx{\GRAY} Parallel | Speed: {\RED}%s{\GRAY}
            // #zh_CN {\AQUA}%sx{\GRAY} 并行 | 速度: {\RED}%s{\GRAY}
            .addInfo(9, cfg.laserParallel, MachineText.percent(cfg.laserSpeedMultiplier))
            .beginStructureBlock(shape)
            .addController(TSTSharedLocalization.Structure.textFrontCenter)
            .addCasingInfoRange(TSTSharedLocalization.Structure.textCasingAdvIrPlated, 296, 347, false)
            .addCasingInfoRange(TSTSharedLocalization.Structure.textCasingTT_0, 0, 78, false)
            // #tr
            // # Upgrade module casing at backside area wrapped by AdvIrPlated Casing
            // #zh_CN Upgrade module casing at backside area wrapped by AdvIrPlated Casing
            .addCasingInfoRange(TEXT.structure(1), 0, 25, false)
            .addInputHatch(TSTSharedLocalization.Structure.textCenterOfLRSides, 2)
            .addOutputHatch(TSTSharedLocalization.Structure.textCenterOfLRSides, 2)
            .addInputBus(TSTSharedLocalization.Structure.textCenterOfLRSides, 2)
            .addOutputBus(TSTSharedLocalization.Structure.textCenterOfLRSides, 2)
            // #tr
            // # High Power Casing area of up and down side
            // #zh_CN 上下两侧的超能机械方块区域
            .addEnergyHatch(TEXT.structure(2), 3)
            .toolTipFinisher();
        // spotless:on
        return tt;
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
