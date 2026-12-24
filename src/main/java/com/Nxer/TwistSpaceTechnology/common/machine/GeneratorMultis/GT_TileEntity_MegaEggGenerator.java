package com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis;

import static com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit.Role.AUTHOR;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit.Role.MAINTAINER;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.isAir;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofChain;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.onElementPass;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.HatchElement.Dynamo;
import static gregtech.api.enums.HatchElement.ExoticDynamo;
import static gregtech.api.enums.Textures.BlockIcons.MACHINE_CASING_DRAGONEGG;
import static gregtech.api.enums.Textures.BlockIcons.MACHINE_CASING_DRAGONEGG_GLOW;
import static gregtech.api.util.GTStructureUtility.ofFrame;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.common.init.TstBlocks;
import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.TST_GeneratorBase;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineMessage;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.cleanroommc.modularui.drawable.UITexture;
import com.gtnewhorizon.structurelib.alignment.constructable.IConstructable;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.structure.IItemSource;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import goodgenerator.loader.Loaders;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.api.metatileentity.implementations.MTEHatchDynamo;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.structure.error.ErrorType;
import gregtech.api.structure.error.StructureError;
import gregtech.api.structure.error.StructureErrors;
import gregtech.api.util.HatchElementBuilder;
import gregtech.api.util.MultiblockTooltipBuilder;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;
import tectech.thing.casing.TTCasingsContainer;
import tectech.thing.metaTileEntity.hatch.MTEHatchDynamoTunnel;

@SkipGenerateDescription
public class GT_TileEntity_MegaEggGenerator extends TST_GeneratorBase<GT_TileEntity_MegaEggGenerator>
    implements IConstructable, ISurvivalConstructable {

    // #tr name
    // # Tower of Abstraction
    // #zh_CN 抽象之塔
    public static final String MACHINE_ID = "MegaEggGenerator";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final int laserPieces = integer(
            "laserPieces",
            16,
            1,
            Integer.MAX_VALUE,
            "Pieces required for laser dynamos | 解锁激光动力仓所需层数");
        public final int dynamoLimit = integer(
            "dynamoLimit",
            1,
            1,
            Integer.MAX_VALUE,
            "Maximum dynamo hatches | 动力仓数量上限");
        public final long creeperEggEu = longValue(
            "creeperEggEu",
            512L,
            Long.MIN_VALUE,
            Long.MAX_VALUE,
            "Creeper egg EU/t | 爬行者蛋发电量 EU/t");
        public final long dragonEggEu = longValue(
            "dragonEggEu",
            2048L,
            Long.MIN_VALUE,
            Long.MAX_VALUE,
            "Dragon egg EU/t | 龙蛋发电量 EU/t");
        public final long infinityEggEu = longValue(
            "infinityEggEu",
            16384L,
            Long.MIN_VALUE,
            Long.MAX_VALUE,
            "Infinity egg EU/t | 无限之蛋发电量 EU/t");
        public final int piecesEfficiency = integer(
            "piecesEfficiency",
            200,
            0,
            Integer.MAX_VALUE,
            "Efficiency bonus per power of two pieces | 层数每翻倍的最大效率加成");
        public final int infinityEggEfficiency = integer(
            "infinityEggEfficiency",
            100,
            0,
            Integer.MAX_VALUE,
            "Efficiency bonus per infinity egg | 每个无限之蛋的最大效率加成");
        public final int emptyEfficiencyLoss = integer(
            "emptyEfficiencyLoss",
            500,
            0,
            Integer.MAX_VALUE,
            "Efficiency loss per empty slot | 每个空位的最大效率损失");
        public final double overallMultiplier = decimal("overallMultiplier", 1.0D, "Overall EU/t multiplier | 总发电倍率");
        public final boolean allowRotation = bool("allowRotation", false, "Allow rotation | 允许旋转");

        public long outputEUt(int creeperEggs, int dragonEggs, int infinityEggs) {
            long baseEUt = creeperEggEu * creeperEggs + dragonEggEu * dragonEggs + infinityEggEu * infinityEggs;
            return scaledEUt(baseEUt);
        }

        private long scaledEUt(long baseEUt) {
            return overallMultiplier == 1d ? baseEUt : (long) (baseEUt * overallMultiplier);
        }
    }

    public enum Message implements MachineMessage {
        // #tr
        // # The number of infinite eggs exceeds the number of pieces.
        // #zh_CN 无限之蛋数量超过了层数
        TOO_MANY_INFINITY_EGGS,

        // #tr
        // # The number of pieces does not meet the requirement for using the laser hatches.
        // #zh_CN 未达到允许使用激光仓的层数要求
        LASER_PIECES_REQUIRED,

        // #tr
        // # Infinity Eggs
        // #zh_CN 无限之蛋
        INFINITY_EGGS,

        // #tr
        // # Dragon Eggs
        // #zh_CN 龙蛋
        DRAGON_EGGS,

        // #tr
        // # Creeper Eggs
        // #zh_CN 爬行者蛋
        CREEPER_EGGS,

        // #tr
        // # Air Voids
        // #zh_CN 空位
        AIR_VOIDS,

        // #tr
        // # Pieces
        // #zh_CN 层数
        PIECES,

        // #tr
        // # Generating Power
        // #zh_CN 发电功率
        GENERATING_POWER,

        // #tr
        // # Efficiency
        // #zh_CN 效率
        EFFICIENCY,

        // #tr
        // # Possibly Generating EUt
        // #zh_CN 可能发电量 EU/t
        POSSIBLE_OUTPUT,

        // #tr
        // # Max
        // #zh_CN 最大
        MAX,

        // #tr
        // # Incr.
        // #zh_CN 增量
        INCREMENT,

        // #tr
        // # Dynamo or TT Dynamo, up to %s
        // #zh_CN 动力仓或TecTech动力仓,最多%s个
        DYNAMO_DESCRIPTION,

        // #tr
        // # Any Magical Casing.
        // #zh_CN 任何魔法机械外壳
        DYNAMO_POSITION
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public GT_TileEntity_MegaEggGenerator(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
        registerTooltipCredits(AUTHOR, ID.RH_NU, MAINTAINER, ID.TASKEREN);
    }

    public GT_TileEntity_MegaEggGenerator(String aName) {
        super(aName);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new GT_TileEntity_MegaEggGenerator(this.mName);
    }
    // endregion

    // region Structure
    private IStructureDefinition<GT_TileEntity_MegaEggGenerator> structureDef = null;
    private static final String STRUCTURE_PIECE_BASE = "baseEggGenerator";
    private static final String STRUCTURE_PIECE_MIDDLE = "middleEggGenerator";
    private static final String STRUCTURE_PIECE_TOP = "topEggGenerator";
    private final int horizontalOffSet = 7;
    private final int verticalOffSet = 0;
    private final int depthOffSet = 6;

    // spotless:off
	private final String[][] shapeBase = new String[][]{
        {"               ","      AAA      ","    AA   AA    ","   A       A   ","  A         A  ","  A         A  "," A    G~G    A "," A    GGG    A "," A    GGG    A ","  A         A  ","  A         A  ","   A       A   ","    AA   AA    ","      AAA      ","               "}
    };

	private final String[][] shapeMiddle = new String[][]{
        {"               ","      AAA      ","    AAK KAA    ","   AK     KA   ","  AK       KA  ","  A         A  "," AK    D    KA "," A    DFD    A "," AK    D    KA ","  A         A  ","  AK       KA  ","   AK     KA   ","    AAK KAA    ","      AAA      ","               "},
        {"      AAA      ","    AABBBAA    ","   ABBCACBBA   ","  ABCA   ACBA  "," ABC       CBA "," ABA       ABA ","ABC    D    CBA","ABA   DFD   ABA","ABC    D    CBA"," ABA       ABA "," ABC       CBA ","  ABCA   ACBA  ","   ABBCACBBA   ","    AABBBAA    ","      AAA      "}
    };

	private final String[][] shapeTop = new String[][]{
        {"               ","               ","               ","               ","               ","               ","               ","       F       ","               ","               ","               ","               ","               ","               ","               "}
    };
    // spotless:on

    @Override
    public IStructureDefinition<GT_TileEntity_MegaEggGenerator> getStructureDefinition() {
        if (structureDef == null) {
            structureDef = StructureDefinition.<GT_TileEntity_MegaEggGenerator>builder()
                .addShape(STRUCTURE_PIECE_BASE, transpose(shapeBase))
                .addShape(STRUCTURE_PIECE_MIDDLE, transpose(shapeMiddle))
                .addShape(STRUCTURE_PIECE_TOP, transpose(shapeTop))
                .addElement(
                    'A',
                    HatchElementBuilder.<GT_TileEntity_MegaEggGenerator>builder()
                        .atLeast(Dynamo.or(ExoticDynamo))
                        .adder(GT_TileEntity_MegaEggGenerator::addToMachineList)
                        .casingIndex(1536)
                        .hint(1)
                        .buildAndChain(Loaders.magicCasing, 0))
                .addElement('B', ofFrame(Materials.Trinium))
                .addElement('C', ofBlock(Loaders.essentiaCell, 0))
                .addElement('D', ofFrame(Materials.Iridium))
                .addElement('F', ofBlock(TTCasingsContainer.sBlockCasingsBA0, 8))
                .addElement('G', ofBlock(GregTechAPI.sBlockCasings8, 7))
                .addElement(
                    'K',
                    ofChain(
                        onElementPass(k -> ++k.mAirPosed, isAir()),
                        onElementPass(k -> ++k.mCreeperEggs, ofBlock(MarsBlocks.creeperEgg, 0)),
                        onElementPass(k -> ++k.mDragonEggs, ofBlock(Blocks.dragon_egg, 0)),
                        onElementPass(k -> ++k.mInfinityEggs, ofBlock(InfinityEgg(), 0))))
                .build();
        }
        return structureDef;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        this.buildPiece(STRUCTURE_PIECE_BASE, stackSize, hintsOnly, horizontalOffSet, verticalOffSet, depthOffSet);
        int piece = stackSize.stackSize;
        for (int i = 1; i <= piece; i++) {
            this.buildPiece(
                STRUCTURE_PIECE_MIDDLE,
                stackSize,
                hintsOnly,
                horizontalOffSet,
                verticalOffSet + i * 2,
                depthOffSet);
        }
        this.buildPiece(
            STRUCTURE_PIECE_TOP,
            stackSize,
            hintsOnly,
            horizontalOffSet,
            verticalOffSet + piece * 2 + 1,
            depthOffSet);
    }

    @Override
    @SuppressWarnings("deprecation")
    public int survivalConstruct(ItemStack stackSize, int elementBudget, IItemSource source, EntityPlayerMP actor) {
        if (this.mMachine) return -1;
        int built = 0;

        built += survivalBuildPiece(
            STRUCTURE_PIECE_BASE,
            stackSize,
            horizontalOffSet,
            verticalOffSet,
            depthOffSet,
            elementBudget,
            source,
            actor,
            false,
            true);

        int piece = stackSize.stackSize;
        for (int i = 1; i <= piece; i++) {
            built += survivalBuildPiece(
                STRUCTURE_PIECE_MIDDLE,
                stackSize,
                horizontalOffSet,
                verticalOffSet + i * 2,
                depthOffSet,
                elementBudget,
                source,
                actor,
                false,
                true);
        }

        built += survivalBuildPiece(
            STRUCTURE_PIECE_TOP,
            stackSize,
            horizontalOffSet,
            verticalOffSet + piece * 2 + 1,
            depthOffSet,
            elementBudget,
            source,
            actor,
            false,
            true);

        return built;
    }

    @Override
    public void checkMachine(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack, List<StructureError> errors) {
        var cfg = settings();
        // No need for the maintenance hatches!
        repairMachine();

        // Initialize
        this.mInfinityEggs = 0;
        this.mDragonEggs = 0;
        this.mCreeperEggs = 0;
        this.mAirPosed = 0;
        this.mPieces = 0;
        // Main checks
        if (!checkAllPieces(errors)) return;
        if (!checkInfinityEgg()) {
            errors.add(StructureErrors.of(Message.TOO_MANY_INFINITY_EGGS.key()));
        }
        int dynamoCount = mDynamoHatches.size() + mExoticDynamoHatches.size();
        if (dynamoCount == 0) {
            errors.add(StructureErrors.hatchCount(ErrorType.TOO_FEW, Dynamo, 0, 1));
        } else if (dynamoCount > cfg.dynamoLimit) {
            errors.add(StructureErrors.hatchCount(ErrorType.TOO_MANY, Dynamo, dynamoCount, cfg.dynamoLimit));
        }
        if (!checkLaser()) {
            errors.add(StructureErrors.of(Message.LASER_PIECES_REQUIRED.key()));
        }

        initValues();
    }

    /**
     * Check main structure of pieces.
     *
     * @return If pieces are all set
     */
    private boolean checkAllPieces(List<StructureError> errors) {
        if (!checkPiece(STRUCTURE_PIECE_BASE, horizontalOffSet, verticalOffSet, depthOffSet, errors)) {
            return false;
        }
        // checkPiece reports the first mismatch into the error list and already counts eggs / registers hatches
        // for every element it passes, so probing for one more piece must not leak any of that into the real
        // state.
        final List<StructureError> probeErrors = new ArrayList<>();
        while (checkNextMiddlePiece(probeErrors)) {
            this.mPieces++;
        }
        if (this.mPieces < 1) {
            // the first middle piece is mandatory, so the failed probe did find a real structure error
            errors.addAll(probeErrors);
            return false;
        }
        return checkPiece(
            STRUCTURE_PIECE_TOP,
            horizontalOffSet,
            verticalOffSet + this.mPieces * 2 + 1,
            depthOffSet,
            errors);
    }

    /**
     * Check whether a complete middle piece follows the pieces checked so far. A failed probe leaves no trace:
     * its error goes to {@code probeErrors} instead of the real error list, and the egg counters and hatch lists
     * it touched are rolled back.
     *
     * @param probeErrors receives the error of the failed probe, if any
     * @return If the next middle piece is complete
     */
    private boolean checkNextMiddlePiece(List<StructureError> probeErrors) {
        final int airPosed = this.mAirPosed;
        final int creeperEggs = this.mCreeperEggs;
        final int dragonEggs = this.mDragonEggs;
        final int infinityEggs = this.mInfinityEggs;
        final List<MTEHatchDynamo> dynamoHatches = new ArrayList<>(this.mDynamoHatches);
        final List<MTEHatch> exoticDynamoHatches = new ArrayList<>(this.mExoticDynamoHatches);
        if (checkPiece(
            STRUCTURE_PIECE_MIDDLE,
            horizontalOffSet,
            verticalOffSet + (this.mPieces + 1) * 2,
            depthOffSet,
            probeErrors)) {
            return true;
        }
        this.mAirPosed = airPosed;
        this.mCreeperEggs = creeperEggs;
        this.mDragonEggs = dragonEggs;
        this.mInfinityEggs = infinityEggs;
        this.mDynamoHatches.clear();
        this.mDynamoHatches.addAll(dynamoHatches);
        this.mExoticDynamoHatches.clear();
        this.mExoticDynamoHatches.addAll(exoticDynamoHatches);
        return false;
    }

    /**
     * Check Infinity egg num.
     *
     * @return If Infinity egg num is allowed
     */
    private boolean checkInfinityEgg() {
        return mInfinityEggs <= mPieces;
    }

    /**
     * Check Laser hatch when pieces are fewer than 16.
     *
     * @return If laser is allowed
     */
    @SuppressWarnings("deprecation")
    private boolean checkLaser() {
        if (mPieces < settings().laserPieces) {
            for (MTEHatch tHatch : mExoticDynamoHatches) {
                if (tHatch instanceof MTEHatchDynamoTunnel) {
                    return false;
                }
            }
        }
        return true;
    }
    // endregion

    // region Processing Logic
    private int mPieces = 1;
    private int mInfinityEggs = 0;
    private int mDragonEggs = 0;
    private int mCreeperEggs = 0;
    private int mAirPosed = 0;
    private long genPower = 0L;
    private int efficiencyIncrement = 1;

    @Override
    public UITexture[] getMachineModeIcons() {
        return new UITexture[0];
    }

    /**
     * 2% max efficiency buff every 2^n pieces.
     * 1% max efficiency every 1 infinity egg.
     */
    @SuppressWarnings("deprecation")
    private int getMaxEfficiency() {
        var cfg = settings();
        return Math.max(
            0,
            10000 + cfg.piecesEfficiency * (int) (Math.log(mPieces) / Math.log(2))
                + cfg.infinityEggEfficiency * mInfinityEggs
                - cfg.emptyEfficiencyLoss * mAirPosed);
    }

    @Override
    public int getMaxEfficiency(ItemStack aStack) {
        return getMaxEfficiency();
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isRotationChangeAllowed() {
        return settings().allowRotation;
    }

    @Override
    @NotNull
    public CheckRecipeResult checkProcessing() {
        this.mMaxProgresstime = 20;
        this.lEUt = Math.abs(genPower);
        this.mEfficiencyIncrease = efficiencyIncrement;
        return CheckRecipeResultRegistry.GENERATING;
    }

    /**
     * This efficiency increase is calculated per 20 Tick run
     * When Infinity eggs exist, every infinity egg give 100t efficiency increase boost.
     * Dragon eggs will give 1t efficiency increase boost for each pairs, but cap at 50 in total.
     * AS FOR CreeperEggs, who will use them?
     */
    private void updateEfficiencyIncrement() {
        efficiencyIncrement = 20;
        if (mInfinityEggs != 0) {
            efficiencyIncrement += mInfinityEggs * 100;
        }
        if (mDragonEggs != 0) {
            if (mDragonEggs < 100) {
                efficiencyIncrement += mDragonEggs / 2;
            } else {
                efficiencyIncrement += 50;
            }
        }
    }

    /**
     * @return the total output EUt
     */
    private long getOutputEUt() {
        return settings().outputEUt(mCreeperEggs, mDragonEggs, mInfinityEggs);
    }

    /**
     * 1A HV Crepper egg
     * 1A EV Dragon egg
     * 2A IV Infinite egg
     * Can be defined in config
     * 2024.1.21 Fix vol explode
     */
    private void updateOutput() {
        genPower = getOutputEUt();
    }

    /**
     * Calls for initializing the output values (volt, amp) and efficiency increment.
     */
    private void initValues() {
        this.updateOutput();
        this.updateEfficiencyIncrement();
    }

    /**
     * I have to add this shit to deal with runtime conflicts that have nothing to do with TST.
     */
    private Block InfinityEgg() {
        if (Mods.Witchery.isModLoaded()) {
            return Block.getBlockFromName(Mods.Witchery.ID + ":infinityegg");
            // Witchery.Blocks.INFINITY_EGG;
        } else return TstBlocks.PhotonControllerUpgrade;
    }

    @Override
    public String[] getInfoData() {
        return TSTUtils.buildInfoData(super.getInfoData(), info -> {
            info.add(Message.INFINITY_EGGS.scan(Integer.toString(mInfinityEggs)));
            info.add(Message.DRAGON_EGGS.scan(Integer.toString(mDragonEggs)));
            info.add(Message.CREEPER_EGGS.scan(Integer.toString(mCreeperEggs)));
            info.add(Message.AIR_VOIDS.scan(Integer.toString(mAirPosed)));
            info.add(Message.PIECES.scan(Integer.toString(mPieces)));
            info.add(Message.GENERATING_POWER.scan(Long.toString(genPower)));
            info.add(
                Message.EFFICIENCY.scan(
                    mEfficiency + " ("
                        + String.format("%.2f%%", (double) mEfficiency * 100 / getMaxEfficiency())
                        + ", "
                        + Message.MAX.tr()
                        + ": "
                        + getMaxEfficiency()
                        + ", "
                        + Message.INCREMENT.tr()
                        + ": "
                        + efficiencyIncrement
                        + ")"));
            info.add(
                Message.POSSIBLE_OUTPUT
                    .scan((genPower * mEfficiency) / 10000 + " (" + Message.MAX.tr() + ": " + getOutputEUt() + ")"));
        });
    }

    // endregion

    // region NBT

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);
        aNBT.setInteger("mInfinityEggs", mInfinityEggs);
        aNBT.setInteger("mDragonEggs", mDragonEggs);
        aNBT.setInteger("mCrepperEggs", mCreeperEggs);
        aNBT.setInteger("mAirPosed", mAirPosed);
        aNBT.setInteger("mPieces", mPieces);
    }

    @Override
    public void loadNBTData(final NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);
        mInfinityEggs = aNBT.getInteger("mInfinityEggs");
        mDragonEggs = aNBT.getInteger("mDragonEggs");
        mCreeperEggs = aNBT.getInteger("mCrepperEggs");
        mAirPosed = aNBT.getInteger("mAirPosed");
        mPieces = aNBT.getInteger("mPieces");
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
            MACHINE_CASING_DRAGONEGG,
            MACHINE_CASING_DRAGONEGG,
            MACHINE_CASING_DRAGONEGG_GLOW);
    }

    // endregion

    // region Tooltip

    @SuppressWarnings("deprecation")
    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        var cfg = settings();
        return TEXT.tooltip()
            // spotless:off
            // #tr
            // # Magical Energy Absorber
            // #zh_CN 魔法能源吸收者
            .addMachineType()
            // #tr
            // # Controller block for the Tower of Abstraction
            // #zh_CN 抽象之塔的控制器
            .addControllerInfo()
            // #tr
            // # This is where the {\RED}ulti{\AQUA}mate{\GOLD} des{\BLUE}tiny{\GRAY} of the Dragon's Children lies.
            // #zh_CN 这是龙之子嗣的{\RED}终{\AQUA}极{\GOLD}宿{\BLUE}命{\GRAY}所在.
            .addInfo(1)
            // #tr
            // # With the help of the Magic Egg, it draws in endless magical power as effortlessly as a soul-sucking sorcerer.
            // #zh_CN 借助魔法之卵，汲取无尽魔力，如同{\GOLD}{\ITALIC}{\BOLD}吸魂巫师{\GRAY}般不费吹灰之力。
            .addInfo(2)
            // #tr
            // # Every dragon egg generates {\GOLD}%s EU/t{\GRAY} & every creeper's generates {\GOLD}%s EU/t{\GRAY}.
            // #zh_CN 每个龙蛋将产生{\GOLD}%s EU/t{\GRAY},而爬行者蛋产生{\GOLD}%s EU/t{\GRAY}.
            .addInfo(3, cfg.scaledEUt(cfg.dragonEggEu), cfg.scaledEUt(cfg.creeperEggEu))
            // #tr
            // # Infinity egg generates {\GOLD}%s EU/t{\GRAY}, but you can put only one for one each piece you add.
            // #zh_CN 每个无限之蛋产生{\GOLD}%s EU/t{\GRAY},但无限之蛋的总数不得多于层数.
            .addInfo(4, cfg.scaledEUt(cfg.infinityEggEu))
            // #tr
            // # But quantitative change leads to qualitative change,
            // #zh_CN 数量积累至一定阶段，便能引发{\BOLD}{\ITALIC}{\GOLD}质的飞跃,
            .addInfo(5)
            // #tr
            // # Every 2^n pieces give {\RED}%s%%{\GRAY} max efficiency bonus, and every infinity egg gives {\RED}%s%%{\GRAY}.
            // #zh_CN 每2^n层提供{\RED}%s%%{\GRAY}的最大效率加成,而每个无限之蛋提高{\RED}%s%%{\GRAY}.
            .addInfo(6, cfg.piecesEfficiency / 100.0, cfg.infinityEggEfficiency / 100.0)
            // #tr
            // # You can also put nothing on the egg pos, but every empty pos decreases {\RED}%s%%{\GRAY} max efficiency.
            // #zh_CN 在这能量的殿堂里，每一个未被诸蛋之力占据的空缺，都将令整体的效率减损{\RED}%s%%{\GRAY}。
            .addInfo(7, cfg.emptyEfficiencyLoss / 100.0)
            // #tr
            // # Warm-up process for 0.01% per second as base, each pair of Dragon Eggs add 0.01% but limit for 50 pairs, each Infinity Egg add {\RED}1%{\GRAY} with no limits.
            // #zh_CN 基础预热速度0.01%每秒，一对龙蛋增加0.01%但最多只计算50对，无限之蛋增加{\RED}1%{\GRAY}且无加速上限.
            .addInfo(8)
            // #tr
            // # With only Creeper Eggs, warm-up time depends on the maximum efficiency.
            // #zh_CN 如果仅有爬行者蛋, 预热时间取决于最大效率.
            .addInfo(9)
            // #tr
            // # Whether it is the {\DARK_PURPLE} Dragon Egg, {\DARK_GREEN} Creeper Egg, or the {\GOLD}Egg of Infinity, {\GRAY}only their presence can drive the full circulation of power.
            // #zh_CN 无论是{\DARK_PURPLE}龙蛋{\RESET}、{\GREEN}爬行者蛋{\GRAY}，抑或是{\ITALIC}{\GOLD}无尽之蛋{\GRAY}，唯有它们的存在，方能驱动力量的完满流转。
            .addInfo(10)
            .beginStructureBlock("15x15x(2+2xn)", false)
            // #tr
            // # Lasers unlock at >=%s pieces.
            // #zh_CN 激光在%s层及以上解锁.
            .addStructureInfo(1, cfg.laserPieces)
            // #tr
            // # No need for maintenance hatch.
            // #zh_CN 不需要维护仓.
            .addStructureInfo(2)
            .addOtherStructurePart(Message.DYNAMO_DESCRIPTION.tr(cfg.dynamoLimit), Message.DYNAMO_POSITION.tr(), 1)
            .toolTipFinisher();
        // spotless:on
    }

    // endregion

}
