package com.Nxer.TwistSpaceTechnology.system.CircuitConverter.machines;

import static com.Nxer.TwistSpaceTechnology.common.misc.StructureErrorDefs.SimpleStructureErrors.too_more_hatches;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.MachineTooltip.Tooltip_DoNotNeedEnergyHatch;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.MachineTooltip.Tooltip_DoNotNeedMaintenance;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.Structure.textAnyCasing;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_IMPLOSION_COMPRESSOR;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_IMPLOSION_COMPRESSOR_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_IMPLOSION_COMPRESSOR_ACTIVE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_IMPLOSION_COMPRESSOR_GLOW;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTMultiblockTooltipBuilder;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;

import gregtech.api.GregTechAPI;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.objects.ItemData;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTUtility;
import gregtech.api.util.HatchElementBuilder;
import gregtech.api.util.MultiblockTooltipBuilder;

@SkipGenerateDescription
public class TST_CircuitConverter extends GTCM_MultiMachineBase<TST_CircuitConverter> {

    // #tr name
    // # General Circuit Converter
    // #zh_CN 通用电路板转换器
    public static final String MACHINE_ID = "CircuitConverter";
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
    public TST_CircuitConverter(int id) {
        super(id, TEXT);
        registerTooltipCredits(ID.NXER);
    }

    public TST_CircuitConverter(String aName) {
        super(aName, TEXT);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_CircuitConverter(this.mName);
    }
    // endregion

    // region Structure
    private static final String STRUCTURE_PIECE_MAIN = "mainCircuitConverter";
    private final int horizontalOffSet = 1;
    private final int verticalOffSet = 1;
    private final int depthOffSet = 0;

    // spotless:off
    private final String[][] shapeMain = new String[][]{
        {"AAA","AAA","AAA"},
        {"A~A","A A","AAA"},
        {"AAA","AAA","AAA"}
    };
    // spotless:on

    private final IStructureDefinition<TST_CircuitConverter> STRUCTURE = IStructureDefinition
        .<TST_CircuitConverter>builder()
        .addShape(STRUCTURE_PIECE_MAIN, transpose(shapeMain))
        .addElement(
            'A',
            HatchElementBuilder.<TST_CircuitConverter>builder()
                .atLeast(InputBus, OutputBus)
                .adder(TST_CircuitConverter::addInputBusOrOutputBusToMachineList)
                .hint(1)
                .casingIndex(16)
                .buildAndChain(GregTechAPI.sBlockCasings2, 6))
        .build();

    @Override
    public IStructureDefinition<TST_CircuitConverter> getStructureDefinition() {
        return STRUCTURE;
    }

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
        if (mInputBusses.size() + mOutputBusses.size() > 8) {
            errors.add(too_more_hatches);
        }
    }
    // endregion

    // region Processing Logic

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
        return true;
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
        // check input buses
        ArrayList<ItemStack> inputs = getStoredInputsNoSeparation();
        if (inputs.isEmpty()) return CheckRecipeResultRegistry.NO_RECIPE;

        Set<ItemStack> outputs = new HashSet<>();
        // check every input
        for (ItemStack item : inputs) {
            if (GTUtility.isStackInvalid(item)) continue;

            // general convert

            ItemData tPrefixMaterial = GTOreDictUnificator.getAssociation(item);

            if (tPrefixMaterial == null || !tPrefixMaterial.hasValidPrefixMaterialData()) continue;
            if (tPrefixMaterial.mPrefix == OrePrefixes.circuit) {
                outputs.add(GTOreDictUnificator.get(false, item, true));
                item.stackSize = 0;
            }

        }
        // inputs are consumed at this point
        updateSlots();
        if (outputs.isEmpty()) return CheckRecipeResultRegistry.NO_RECIPE;

        mEfficiency = 10000;
        mEfficiencyIncrease = 10000;
        mMaxProgresstime = 20;

        mOutputItems = outputs.toArray(new ItemStack[0]);

        return CheckRecipeResultRegistry.SUCCESSFUL;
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
            Textures.BlockIcons.casingTexturePages[0][16],
            OVERLAY_FRONT_IMPLOSION_COMPRESSOR,
            OVERLAY_FRONT_IMPLOSION_COMPRESSOR_GLOW,
            OVERLAY_FRONT_IMPLOSION_COMPRESSOR_ACTIVE,
            OVERLAY_FRONT_IMPLOSION_COMPRESSOR_ACTIVE_GLOW);
    }

    // endregion

    // region Tooltip

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        final TSTMultiblockTooltipBuilder tt = new TSTMultiblockTooltipBuilder();
        // spotless:off
        // #tr tst.machine.CircuitConverter.tooltip.machine_type
        // # Circuit Converter
        // #zh_CN 电路板转换器
        tt.addMachineType(TSTUtils.tr("tst.machine.CircuitConverter.tooltip.machine_type"))
            // #tr tst.machine.CircuitConverter.tooltip.controller
            // # Controller block for the General Circuit Converter
            // #zh_CN 通用电路板转换器的控制器方块
            .addInfo(TSTUtils.tr("tst.machine.CircuitConverter.tooltip.controller"))
            // #tr tst.machine.CircuitConverter.tooltip.info.01
            // # Transform input circuits to Any Circuit.
            // #zh_CN 将输入的电路板转换成通用电路板.
            .addInfo(TSTUtils.tr("tst.machine.CircuitConverter.tooltip.info.01"))
            .beginStructureBlock(shapeMain)
            // #tr tst.machine.CircuitConverter.tooltip.structure.01
            // # Maximum 8 In/Output Buses.
            // #zh_CN 最多 8 个输入总线或输出总线.
            .addStructureInfo(TSTUtils.tr("tst.machine.CircuitConverter.tooltip.structure.01"))
            .addStructureInfo(Tooltip_DoNotNeedMaintenance)
            .addStructureInfo(Tooltip_DoNotNeedEnergyHatch)
            .addInputBus(textAnyCasing, 1)
            .addOutputBus(textAnyCasing, 1)
            .toolTipFinisher();
        // spotless:on
        return tt;
    }

    // endregion

}
