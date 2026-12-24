package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.common.misc.StructureErrorDefs.SimpleStructureErrors.tiered_structure_issue;
import static com.Nxer.TwistSpaceTechnology.util.TSTUtils.NEGATIVE_ONE;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlocksTiered;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.withChannel;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.casingTexturePages;
import static gregtech.common.misc.WirelessNetworkManager.addEUToGlobalEnergyMap;
import static tectech.thing.casing.TTCasingsContainer.sBlockCasingsTT;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import javax.annotation.Nonnull;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.util.ForgeDirection;

import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.processingLogics.GTCM_ProcessingLogic;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineMessage;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization;
import com.cleanroommc.modularui.drawable.UITexture;
import com.google.common.collect.ImmutableList;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import gregtech.api.GregTechAPI;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.HatchElementBuilder;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.OverclockCalculator;
import tectech.thing.block.BlockQuantumGlass;

@SkipGenerateDescription
public class TST_HephaestusAtelier extends GTCM_MultiMachineBase<TST_HephaestusAtelier> {

    // #tr name
    // # Hephaestus' Atelier
    // #zh_CN 赫菲斯托斯的工坊
    public static final String MACHINE_ID = "HephaestusAtelier";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final int eutPerParallel = integer(
            "eutPerParallel",
            7,
            1,
            30,
            "Furnace EU/t per parallel | 熔炉每并行耗电 EU/t");
        public final int furnaceTicks = ticks("furnaceTicks", 512, 1, 32767, "Furnace processing time | 熔炉处理时间");
        public final int euPerSmelting = integer(
            "euPerSmelting",
            2048,
            1,
            32767,
            "Wireless energy per smelted item | 无线模式每件熔炼耗电");
        public final int tier2WirelessTicks = ticks(
            "tier2WirelessTicks",
            256,
            1,
            32767,
            "Tier 2 wireless processing time | 二级无线处理时间");
        public final int tier3WirelessTicks = ticks(
            "tier3WirelessTicks",
            20,
            1,
            32767,
            "Tier 3 wireless processing time | 三级无线处理时间");
        public final int wirelessBatchLimit = integer(
            "wirelessBatchLimit",
            1024,
            1,
            Integer.MAX_VALUE,
            "Wireless alloy smelter batch limit | 无线合金炉批次数上限");
    }

    public enum Message implements MachineMessage {

        // #tr
        // # Coil Tier
        // #zh_CN 线圈等级
        COIL_TIER
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public TST_HephaestusAtelier(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
        registerTooltipCredits(ID.NXER);
    }

    public TST_HephaestusAtelier(String aName) {
        super(aName);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_HephaestusAtelier(this.mName);
    }
    // endregion

    // region Structure
    private final int horizontalOffSet = 16;
    private final int verticalOffSet = 5;
    private final int depthOffSet = 0;
    private static final String STRUCTURE_PIECE_MAIN = "mainHephaestusAtelier";
    private static IStructureDefinition<TST_HephaestusAtelier> STRUCTURE_DEFINITION = null;

    // spotless:off
    private static final String[][] SHAPE_MAIN = new String[][]{
        {"                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","               DDD               ","              DDDDD              ","              DDDDD              ","              DDDDD              ","               DDD               ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 "},
        {"                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","              DDDDD              ","             DD B DD             ","             D BBB D             ","             DBBBBBD             ","             D BBB D             ","             DD B DD             ","              DDDDD              ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 "},
        {"                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","              DDDDD              ","             D BBB D             ","            D BB BB D            ","            DBBCCCBBD            ","            DB CCC BD            ","            DBBCCCBBD            ","            D BB BB D            ","             D BBB D             ","              DDDDD              ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 "},
        {"                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","               DDD               ","             DD B DD             ","            D BB BB D            ","            DBCCCCCBD            ","           D BC   CB D           ","           DB C   C BD           ","           D BC   CB D           ","            DBCCCCCBD            ","            D BB BB D            ","             DD B DD             ","               DDD               ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 "},
        {"                                 ","             AAAAAAA             ","          AAA       AAA          ","        AA             AA        ","       A                 A       ","      A                   A      ","     A                     A     ","    A                       A    ","   A                         A   ","   A                         A   ","  A                           A  ","  A           DDDDD           A  ","  A          D BBB D          A  "," A          DBBCCCBBD          A "," A         D BC   CB D         A "," A         DBC     CBD         A "," A         DBC     CBD         A "," A         DBC     CBD         A "," A         D BC   CB D         A "," A          DBBCCCBBD          A ","  A          D BBB D          A  ","  A           DDDDD           A  ","  A                           A  ","   A                         A   ","   A                         A   ","    A                       A    ","     A                     A     ","      A                   A      ","       A                 A       ","        AA             AA        ","          AAA       AAA          ","             AAAAAAA             ","                                 "},
        {"             AAA~AAA             ","          AAAEEEEEEEAAA          ","        AAEEE       EEEAA        ","       AEE             EEA       ","      AE                 EA      ","     AE                   EA     ","    AE                     EA    ","   AE                       EA   ","  AE                         EA  ","  AE                         EA  "," AE                           EA "," AE           DDDDD           EA "," AE          DBBBBBD          EA ","AE          DB CCC BD          EA","AE         DB C   C BD         EA","AE         DBC     CBD         EA","AE         DBC     CBD         EA","AE         DBC     CBD         EA","AE         DB C   C BD         EA","AE          DB CCC BD          EA"," AE          DBBBBBD          EA "," AE           DDDDD           EA "," AE                           EA ","  AE                         EA  ","  AE                         EA  ","   AE                       EA   ","    AE                     EA    ","     AE                   EA     ","      AE                 EA      ","       AEE             EEA       ","        AAEEE       EEEAA        ","          AAAEEEEEEEAAA          ","             AAAAAAA             "},
        {"                                 ","             AAAAAAA             ","          AAA       AAA          ","        AA             AA        ","       A                 A       ","      A                   A      ","     A                     A     ","    A                       A    ","   A                         A   ","   A                         A   ","  A                           A  ","  A           DDDDD           A  ","  A          D BBB D          A  "," A          DBBCCCBBD          A "," A         D BC   CB D         A "," A         DBC     CBD         A "," A         DBC     CBD         A "," A         DBC     CBD         A "," A         D BC   CB D         A "," A          DBBCCCBBD          A ","  A          D BBB D          A  ","  A           DDDDD           A  ","  A                           A  ","   A                         A   ","   A                         A   ","    A                       A    ","     A                     A     ","      A                   A      ","       A                 A       ","        AA             AA        ","          AAA       AAA          ","             AAAAAAA             ","                                 "},
        {"                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","               DDD               ","             DD B DD             ","            D BB BB D            ","            DBCCCCCBD            ","           D BC   CB D           ","           DB C   C BD           ","           D BC   CB D           ","            DBCCCCCBD            ","            D BB BB D            ","             DD B DD             ","               DDD               ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 "},
        {"                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","              DDDDD              ","             D BBB D             ","            D BB BB D            ","            DBBCCCBBD            ","            DB CCC BD            ","            DBBCCCBBD            ","            D BB BB D            ","             D BBB D             ","              DDDDD              ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 "},
        {"                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","              DDDDD              ","             DD B DD             ","             D BBB D             ","             DBBBBBD             ","             D BBB D             ","             DD B DD             ","              DDDDD              ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 "},
        {"                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","               DDD               ","              DDDDD              ","              DDDDD              ","              DDDDD              ","               DDD               ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 ","                                 "}
    };
    // spotless:on

    @Override
    public IStructureDefinition<TST_HephaestusAtelier> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = StructureDefinition.<TST_HephaestusAtelier>builder()
                .addShape(STRUCTURE_PIECE_MAIN, transpose(SHAPE_MAIN))
                .addElement(
                    'A',
                    HatchElementBuilder.<TST_HephaestusAtelier>builder()
                        .atLeast(InputBus, OutputBus, Energy.or(ExoticEnergy))
                        .adder(TST_HephaestusAtelier::addToMachineList)
                        .hint(1)
                        .casingIndex(11)
                        .buildAndChain(GregTechAPI.sBlockCasings1, 11))
                .addElement('B', ofBlock(sBlockCasingsTT, 4))
                .addElement('C', ofBlock(sBlockCasingsTT, 7))
                .addElement('D', ofBlock(BlockQuantumGlass.INSTANCE, 0))
                .addElement(
                    'E',
                    withChannel(
                        "fieldcoil",
                        ofBlocksTiered(
                            TST_HephaestusAtelier::getBlockTier,
                            ImmutableList.of(
                                Pair.of(sBlockCasingsTT, 7),
                                Pair.of(sBlockCasingsTT, 14),
                                Pair.of(sBlockCasingsTT, 10)),
                            -1,
                            (m, t) -> m.coilTier = t,
                            m -> m.coilTier)))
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
    public void checkMachine(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack, List<StructureError> errors) {
        repairMachine();
        coilTier = -1;
        if (!checkPiece(STRUCTURE_PIECE_MAIN, horizontalOffSet, verticalOffSet, depthOffSet, errors)) return;
        if (coilTier < 1) {
            errors.add(tiered_structure_issue);
            return;
        }
        if (coilTier == 1) {
            checkHasAnyEnergy(errors);
            maxEut = (long) (15d / 16 * getMaxInputEu());
            maxProcessNormalModeFurnace = (int) Math.min(Integer.MAX_VALUE, (maxEut / settings().eutPerParallel));
        }

    }
    // endregion

    // region Processing Logic

    protected int coilTier = -1;
    protected int maxProcessNormalModeFurnace = 0;
    protected long maxEut = 0;
    protected UUID ownerUUID;
    protected boolean startRecipeProcessing = false;

    public static final UITexture[] tMachineModeIcons = new UITexture[] {
        GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_LPF_METAL, GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_STEAM };

    @Override
    public RecipeMap<?> getRecipeMap() {
        return machineMode == 1 ? RecipeMaps.alloySmelterRecipes : RecipeMaps.furnaceRecipes;
    }

    @NotNull
    @Override
    public Collection<RecipeMap<?>> getAvailableRecipeMaps() {
        return Arrays.asList(RecipeMaps.alloySmelterRecipes, RecipeMaps.furnaceRecipes);
    }

    @Override
    public int totalMachineMode() {
        /*
         * 0 - Furnace
         * 1 - Alloy Smelter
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
        // # Mode : Furnace
        // #zh_CN 模式: 熔炉

        // #tr mode.1
        // # Mode : Alloy Smelter
        // #zh_CN 模式: 合金冶炼炉
        return TEXT.tr("mode." + machineMode);
    }

    @Override
    public int getMaxParallelRecipes() {
        return Integer.MAX_VALUE;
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
    public boolean supportsBatchMode() {
        return false;
    }

    @Override
    public boolean supportsSingleRecipeLocking() {
        return false;
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new GTCM_ProcessingLogic() {

            @Nonnull
            @Override
            protected OverclockCalculator createOverclockCalculator(@Nonnull GTRecipe recipe) {
                return isWirelessMode() ? OverclockCalculator.ofNoOverclock(recipe)
                    : super.createOverclockCalculator(recipe);
            }

        }.setMaxParallelSupplier(this::getTrueParallel)
            .enablePerfectOverclock();
    }

    @Override
    protected void setProcessingLogicPower(ProcessingLogic logic) {
        logic.setAvailableVoltage(isWirelessMode() ? Long.MAX_VALUE : getMaxInputEu());
        logic.setAvailableAmperage(1);
        logic.setAmperageOC(true);
    }

    @NotNull
    @Override
    public CheckRecipeResult checkProcessing() {
        lEUt = 0;
        return machineMode == 1 ? checkProcessingAlloySmelter() : checkProcessingFurnace();
    }

    @Override
    public String[] getInfoData() {
        return TSTUtils.buildInfoData(super.getInfoData(), info -> {
            info.add(Message.COIL_TIER.scan(Integer.toString(coilTier)));
            if (coilTier > 1) {
                info.add(
                    "" + EnumChatFormatting.RED
                        + EnumChatFormatting.BOLD
                        + TSTSharedLocalization.MachineInfo.Info_Wireless_mode_enabled);
            }
        });
    }

    protected boolean isWirelessMode() {
        return coilTier > 1;
    }

    public CheckRecipeResult checkProcessingAlloySmelter() {
        if (!isWirelessMode()) return super.checkProcessing();
        setupProcessingLogic(processingLogic);
        return wirelessAlloySmelter();
    }

    public CheckRecipeResult wirelessAlloySmelter() {

        clearProcessingOutputs();
        boolean succeeded = false;
        long usedEU = 0;
        CheckRecipeResult powerOff = CheckRecipeResultRegistry.SUCCESSFUL;

        int batchLimit = settings().wirelessBatchLimit;
        for (int i = 0; i < batchLimit; i++) {
            tryStartRecipeProcessing();
            CheckRecipeResult r = doCheckRecipe();
            if (!r.wasSuccessful()) break;

            // check overflow long integer in origin result
            if (Long.MAX_VALUE / processingLogic.getCalculatedEut() <= processingLogic.getDuration()) {
                // already overflow
                BigInteger consumeEU = BigInteger.valueOf(processingLogic.getCalculatedEut())
                    .multiply(BigInteger.valueOf(processingLogic.getDuration()));
                if (!addEUToGlobalEnergyMap(ownerUUID, consumeEU.multiply(NEGATIVE_ONE))) {
                    powerOff = CheckRecipeResultRegistry.insufficientPower(consumeEU.longValue());
                    break;
                }
            } else {
                long costEU = processingLogic.getCalculatedEut() * processingLogic.getDuration();
                if (Long.MAX_VALUE - costEU <= usedEU) {
                    BigInteger consumeEU = BigInteger.valueOf(costEU)
                        .add(BigInteger.valueOf(usedEU));
                    usedEU = 0;
                    if (!addEUToGlobalEnergyMap(ownerUUID, consumeEU.multiply(NEGATIVE_ONE))) {
                        powerOff = CheckRecipeResultRegistry.insufficientPower(consumeEU.longValue());
                        break;
                    }
                } else {
                    usedEU += costEU;
                }
            }

            mergeProcessingOutputs(processingLogic);
            succeeded = true;
            endRecipeProcessing();
        }

        updateSlots();
        if (!succeeded) {
            return powerOff.wasSuccessful() ? CheckRecipeResultRegistry.NO_RECIPE : powerOff;
        }
        if (usedEU > 0) {
            if (!addEUToGlobalEnergyMap(ownerUUID, -usedEU)) {
                return CheckRecipeResultRegistry.insufficientPower(usedEU);
            }
        }

        mEfficiency = 10000;
        mEfficiencyIncrease = 10000;

        // set processing time
        mMaxProgresstime = coilTier > 2 ? settings().tier3WirelessTicks : settings().tier2WirelessTicks;
        return powerOff;
    }

    protected void tryStartRecipeProcessing() {
        if (!startRecipeProcessing) startRecipeProcessing();
    }

    @Override
    public void startRecipeProcessing() {
        startRecipeProcessing = true;
        super.startRecipeProcessing();
    }

    @Override
    public void endRecipeProcessing() {
        startRecipeProcessing = false;
        super.endRecipeProcessing();
    }

    public CheckRecipeResult checkProcessingFurnace() {
        ArrayList<ItemStack> inputItems = getStoredInputsNoSeparation();
        if (inputItems.isEmpty()) return CheckRecipeResultRegistry.NO_RECIPE;

        setupProcessingLogic(processingLogic);
        if (isWirelessMode()) {
            // wireless
            return wirelessFurnace(inputItems);
        } else {
            // normal
            return normalFurnace(inputItems);
        }
    }

    public CheckRecipeResult wirelessFurnace(ArrayList<ItemStack> inputItems) {
        List<ItemStackLong> outputs = new ArrayList<>();
        long smeltedAmount = 0;
        for (ItemStack items : inputItems) {
            ItemStack smeltedOutput = GTModHandler.getSmeltingOutput(items, false, null);
            if (smeltedOutput == null) {
                // move to outputs
                outputs.add(new ItemStackLong(items.copy(), items.stackSize));
                items.stackSize = 0;
            } else {
                outputs.add(new ItemStackLong(smeltedOutput, (long) items.stackSize * smeltedOutput.stackSize));
                smeltedAmount += items.stackSize;
                items.stackSize = 0;
            }
        }

        clearProcessingOutputs();
        mergeOutputItems(outputs);
        updateSlots();

        // no smelting, just move garbage
        if (smeltedAmount == 0) {
            mMaxProgresstime = 20;
            return CheckRecipeResultRegistry.SUCCESSFUL;
        }

        // consume EU
        BigInteger consumeEU = BigInteger.valueOf(smeltedAmount)
            .multiply(BigInteger.valueOf(settings().euPerSmelting));
        if (!addEUToGlobalEnergyMap(ownerUUID, consumeEU.multiply(NEGATIVE_ONE))) {
            return CheckRecipeResultRegistry.insufficientPower(consumeEU.longValue());
        }

        // set processing time
        if (coilTier > 2) {
            // t3 coil
            mMaxProgresstime = settings().tier3WirelessTicks;
        } else {
            // t2 coil
            mMaxProgresstime = settings().tier2WirelessTicks;
        }

        return CheckRecipeResultRegistry.SUCCESSFUL;
    }

    public CheckRecipeResult normalFurnace(ArrayList<ItemStack> inputItems) {
        int canProcess = maxProcessNormalModeFurnace;
        List<ItemStackLong> outputs = new ArrayList<>();
        for (ItemStack items : inputItems) {
            if (canProcess <= 0) break;

            ItemStack smeltedOutput = GTModHandler.getSmeltingOutput(items, false, null);
            if (smeltedOutput == null) {
                // move to outputs
                outputs.add(new ItemStackLong(items.copy(), items.stackSize));
                items.stackSize = 0;
            } else {
                if (canProcess >= items.stackSize) {
                    outputs.add(new ItemStackLong(smeltedOutput, (long) items.stackSize * smeltedOutput.stackSize));
                    canProcess -= items.stackSize;
                    items.stackSize = 0;
                } else {
                    outputs.add(new ItemStackLong(smeltedOutput, (long) canProcess * smeltedOutput.stackSize));
                    items.stackSize -= canProcess;
                    canProcess = 0;
                    break;
                }
            }
        }

        clearProcessingOutputs();
        mergeOutputItems(outputs);
        updateSlots();
        // no smelting, just move garbage
        if (canProcess == maxProcessNormalModeFurnace) {
            mMaxProgresstime = 20;
            return CheckRecipeResultRegistry.SUCCESSFUL;
        }

        long maxEut = getMaxInputEu();

        OverclockCalculator calculator = new OverclockCalculator()
            .setRecipeEUt((long) settings().eutPerParallel * (maxProcessNormalModeFurnace - canProcess))
            .setEUt(maxEut)
            .setDuration(settings().furnaceTicks)
            .setDurationDecreasePerOC(4)
            .calculate();

        lEUt = -calculator.getConsumption();
        mMaxProgresstime = calculator.getDuration();

        return CheckRecipeResultRegistry.SUCCESSFUL;
    }

    @Override
    protected long getActualEnergyUsage() {
        return -this.lEUt;
    }

    @Override
    public void onFirstTick(IGregTechTileEntity aBaseMetaTileEntity) {
        super.onFirstTick(aBaseMetaTileEntity);
        this.ownerUUID = aBaseMetaTileEntity.getOwnerUuid();
    }

    private static Integer getBlockTier(Block block, int meta) {
        if (sBlockCasingsTT == block) {
            return switch (meta) {
                case 7 -> 1;
                case 14 -> 2;
                case 10 -> 3;
                default -> null;
            };
        } else {
            return null;
        }
    }

    // endregion

    // region NBT

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);
        aNBT.setByte("mode", (byte) machineMode);
        aNBT.setInteger("coilTier", coilTier);
        aNBT.setInteger("maxProcessNormalModeFurnace", maxProcessNormalModeFurnace);
        aNBT.setLong("maxEut", maxEut);
        aNBT.setBoolean("startRecipeProcessing", startRecipeProcessing);
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);
        machineMode = aNBT.getByte("mode");
        coilTier = aNBT.getInteger("coilTier");
        maxProcessNormalModeFurnace = aNBT.getInteger("maxProcessNormalModeFurnace");
        maxEut = aNBT.getLong("maxEut");
        startRecipeProcessing = aNBT.getBoolean("startRecipeProcessing");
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
            casingTexturePages[0][11],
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
            // # Furnace | Alloy Smelter
            // #zh_CN 熔炉 | 合金炉
            .addMachineType()
            // #tr
            // # Controller block for the Hephaestus' Atelier
            // #zh_CN 赫菲斯托斯的工坊的控制器方块
            .addControllerInfo()
            // #tr
            // # {\DARK_RED}{\ITALIC}“And first Hephaestus makes a great and massive shield ...
            // #zh_CN {\DARK_RED}{\ITALIC}“最先，火神赫菲斯托斯做了一个超级厉害的巨大盾牌 ...
            .addInfo(1)
            // #tr
            // # {\DARK_RED}{\ITALIC}{\SPACE}{\SPACE}{\SPACE}{\SPACE}... And he forged on the shield two noble cities.”
            // #zh_CN {\DARK_RED}{\ITALIC}{\SPACE}{\SPACE}{\SPACE}{\SPACE}... 他在盾牌上锻造了两座宏伟城市。”
            .addInfo(2)
            // #tr
            // # Even in the future, the most primitive means of smelting will be needed.
            // #zh_CN 即使是在未来, 这最原始的冶炼手段也是有需要的.
            .addInfo(3)
            // #tr
            // # Parallelism across recipes is possible, even using Crafting Input hatches.
            // #zh_CN 可以跨配方并行, 即便使用样板输入仓室.
            .addInfo(4)
            // #tr
            // # The machine will adjust its operation according to the installed coil level.
            // #zh_CN 机器将根据线圈等级调整自身运行状态.
            .addInfo(5)
            .addInfo(TSTSharedLocalization.MachineTooltip.textScrewdriverChangeMode)
            // #tr
            // # {\GOLD} ----- T1 Coil : Molecular Coil -----
            // #zh_CN {\GOLD} ----- T1 线圈 : 分子线圈 -----
            .addInfo(6)
            // #tr
            // # Like other normal machine, use energy from energy hatches and do overclock.
            // #zh_CN 和其他普通机器一样, 使用能源仓获取能源, 进行超频.
            .addInfo(7)
            // #tr
            // # {\AQUA}2.1G{\GRAY} parallel. Furnace mode every item smelting consume {\GOLD}%s EU/t{\GRAY} and {\GOLD}%s ticks{\GRAY}.
            // #zh_CN {\AQUA}2.1G{\GRAY} 并行. 熔炉模式每冶炼一个物品消耗 {\GOLD}%s EU/t{\GRAY} 和耗时 {\GOLD}%s 刻{\GRAY}.
            .addInfo(8, cfg.eutPerParallel, cfg.furnaceTicks)
            // #tr
            // # {\GOLD} ----- T2 Coil : Ultimate Containment Field Generator -----
            // #zh_CN {\GOLD} ----- T2 线圈 : 终极遏制场发生器 -----
            .addInfo(9)
            // #tr
            // # Directly consume energy from wireless EU net.
            // #zh_CN 直接从无线EU网络获取能量.(无线模式).
            .addInfo(10)
            // #tr
            // # {\AQUA}Infinite parallel{\GRAY}. Furnace mode every item smelting consume %s EU.
            // #zh_CN 无限并行. 熔炉模式每冶炼一个物品消耗 {\GOLD}%s EU{\GRAY}.
            .addInfo(11, cfg.euPerSmelting)
            // #tr
            // # Processing time is fixed at {\GOLD}%s ticks{\GRAY}.
            // #zh_CN 每次运行时间固定为 {\GOLD}%s 刻{\GRAY}.
            .addInfo(12, cfg.tier2WirelessTicks)
            // #tr
            // # {\GOLD} ----- T3 Coil : Teleportation Casing -----
            // #zh_CN {\GOLD} ----- T3 线圈 : 传输机械方块 -----
            .addInfo(13)
            // #tr
            // # Processing time {\GOLD}%s ticks{\GRAY}.
            // #zh_CN 每次运行时间固定为 {\GOLD}%s 刻{\GRAY}.
            .addInfo(14, cfg.tier3WirelessTicks)
            // #tr
            // # Otherwise same as T2.
            // #zh_CN 其他方面与 T2 相同.
            .addInfo(15)
            .beginStructureBlock(SHAPE_MAIN)
            // #tr
            // # Must install energy hatch when in T1.
            // #zh_CN T1等级线圈(普通模式)时必须安装能源仓.
            .addStructureInfo(1)
            .addStructureInfo(TSTSharedLocalization.MachineTooltip.Tooltip_DoNotNeedMaintenance)

            .addController(TSTSharedLocalization.Structure.textFrontCenter)
            .addInputBus(TSTSharedLocalization.Structure.textAnyCasing, 1)
            .addOutputBus(TSTSharedLocalization.Structure.textAnyCasing, 1)
            .addEnergyHatch(TSTSharedLocalization.Structure.textAnyCasing, 1)
            .toolTipFinisher();
        // spotless:on
    }

    // endregion

}
