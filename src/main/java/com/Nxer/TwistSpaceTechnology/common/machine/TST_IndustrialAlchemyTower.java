package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.common.api.ModBlocksHandler.BlockArcane_1;
import static com.Nxer.TwistSpaceTechnology.common.api.ModBlocksHandler.BlockArcane_4;
import static com.Nxer.TwistSpaceTechnology.common.api.ModBlocksHandler.BlockTranslucent;
import static com.Nxer.TwistSpaceTechnology.common.api.ModBlocksHandler.BlockTravelAnchor;
import static com.Nxer.TwistSpaceTechnology.common.api.ModBlocksHandler.CarvedEminenceStone;
import static com.Nxer.TwistSpaceTechnology.common.api.ModBlocksHandler.EldritchArk;
import static com.Nxer.TwistSpaceTechnology.common.api.ModBlocksHandler.FieryBlock;
import static com.Nxer.TwistSpaceTechnology.util.TSTStructureUtility.StructureDefinitionBuilder;
import static com.Nxer.TwistSpaceTechnology.util.TSTStructureUtility.ofAccurateBlockAdder;
import static com.Nxer.TwistSpaceTechnology.util.TSTStructureUtility.ofAccurateTile;
import static com.Nxer.TwistSpaceTechnology.util.TSTStructureUtility.ofAccurateTileAdder;
import static com.Nxer.TwistSpaceTechnology.util.TSTStructureUtility.ofAccurateTileExt;
import static com.Nxer.TwistSpaceTechnology.util.TSTStructureUtility.ofBlockStrict;
import static com.Nxer.TwistSpaceTechnology.util.TSTStructureUtility.ofBlockStrictExt;
import static com.Nxer.TwistSpaceTechnology.util.TSTStructureUtility.ofVariableBlock;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit.Role.AUTHOR;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit.Role.MAINTAINER;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlocksTiered;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofChain;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofTileAdder;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.withChannel;
import static emt.init.EMTBlocks.electricCloud;
import static goodgenerator.loader.Loaders.essentiaCell;
import static goodgenerator.loader.Loaders.magicCasing;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_GLOW;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;
import static thaumcraft.common.config.ConfigBlocks.blockAiry;
import static thaumcraft.common.config.ConfigBlocks.blockCosmeticOpaque;
import static thaumcraft.common.config.ConfigBlocks.blockCosmeticSolid;
import static thaumcraft.common.config.ConfigBlocks.blockMetalDevice;
import static thaumcraft.common.config.ConfigBlocks.blockSlabStone;
import static thaumcraft.common.config.ConfigBlocks.blockStoneDevice;
import static thaumcraft.common.lib.research.ResearchManager.getResearchForPlayer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

import javax.annotation.Nonnull;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.common.init.TstBlocks;
import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.processingLogics.GTCM_ProcessingLogic;
import com.Nxer.TwistSpaceTechnology.common.misc.OverclockType;
import com.Nxer.TwistSpaceTechnology.common.recipeMap.GTCMRecipe;
import com.Nxer.TwistSpaceTechnology.common.tile.TileArcaneHole;
import com.Nxer.TwistSpaceTechnology.system.Thaumcraft.TCRecipeTools;
import com.Nxer.TwistSpaceTechnology.util.TSTStructureUtility;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.Style;
import com.Nxer.TwistSpaceTechnology.util.text.TSTMultiblockTooltipBuilder;
import com.cleanroommc.modularui.drawable.UITexture;
import com.google.common.collect.ImmutableList;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureUtility;

import emt.tile.TileElectricCloud;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.recipe.check.SimpleCheckRecipeResult;
import gregtech.api.render.TextureFactory;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTUtility;
import gregtech.api.util.MultiblockTooltipBuilder;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.research.ResearchCategories;
import thaumcraft.common.config.ConfigItems;
import thaumcraft.common.tiles.TileCrucible;
import thaumcraft.common.tiles.TileNitor;
import thaumcraft.common.tiles.TileNodeConverter;
import thaumcraft.common.tiles.TileNodeEnergized;
import thaumcraft.common.tiles.TileNodeStabilizer;
import thaumcraft.common.tiles.TileOwned;
import thaumicenergistics.common.blocks.BlockEnum;
import thaumicenergistics.common.storage.EnumEssentiaStorageTypes;
import thaumicenergistics.common.tiles.TileInfusionProvider;

@SkipGenerateDescription
public class TST_IndustrialAlchemyTower extends GTCM_MultiMachineBase<TST_IndustrialAlchemyTower> {

    // region Class Constructor
    public TST_IndustrialAlchemyTower(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
        registerTooltipCredits(AUTHOR, ID.TC_TRAVELER, MAINTAINER, ID.KERIILS);
    }

    public TST_IndustrialAlchemyTower(String aName) {
        super(aName);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_IndustrialAlchemyTower(this.mName);
    }
    // endregion

    // region Structure
    private static final String STRUCTURE_PIECE_MAIN = "main";
    private final int horizontalOffSet = 7;
    private final int verticalOffSet = 15;
    private final int depthOffSet = 1;

    // spotless:off
    @SuppressWarnings("SpellCheckingInspection")
    private static final String[][] shape = new String[][]{
        {"               ","               ","               ","               ","               ","               ","      HHH      ","      H H      ","      HHH      ","               ","               ","               ","               ","               ","               "},
        {"               ","               ","               ","               ","               ","      HHH      ","     H   H     ","     H   H     ","     H   H     ","      HHH      ","               ","               ","               ","               ","               "},
        {"               ","               ","               ","               ","      ONO      ","     O   O     ","    O     O    ","    N     N    ","    O     O    ","     O   O     ","      ONO      ","               ","               ","               ","               "},
        {"               ","               ","               ","               ","     GSSSG     ","    G     G    ","    D     D    ","    D     D    ","    D     D    ","    G     G    ","     GSSSG     ","               ","               ","               ","               "},
        {"               ","               ","               ","               ","     GSSSG     ","    G     G    ","    D     D    ","    D     D    ","    D     D    ","    G     G    ","     GSSSG     ","               ","               ","               ","               "},
        {"               ","               ","               ","               ","     GSSSG     ","    GX   XG    ","    D     D    ","    D  Y  D    ","    D     D    ","    GX   XG    ","     GSSSG     ","               ","               ","               ","               "},
        {"               ","               ","      EEE      ","     EHHHE     ","    EHBBBHE    ","   EHFBBBFHE   ","  EHBBCCCBBHE  ","  EHBBCCCBBHE  ","  EHBBCCCBBHE  ","   EHFBBBFHE   ","    EHBBBHE    ","     EHHHE     ","      EEE      ","               ","               "},
        {"               ","               ","     OONOO     ","    OHQQQHO    ","   OHQQBQQHO   ","  OHQQBCBQQHO  ","  OQQBCCCBQQO  ","  NQBCCCCCBQN  ","  OQQBCCCBQQO  ","  OHQQBCBQQHO  ","   OHQQBQQHO   ","    OHQQQHO    ","     OONOO     ","               ","               "},
        {"               ","               ","     GSSSG     ","    S     S    ","   S       S   ","  G         G  ","  D         D  ","  D         D  ","  D         D  ","  G         G  ","   S       S   ","    S     S    ","     GSSSG     ","               ","               "},
        {"               ","               ","     GSSSG     ","    S     S    ","   S       S   ","  G         G  ","  D         D  ","  D         D  ","  D         D  ","  G         G  ","   S       S   ","    S     S    ","     GSSSG     ","               ","               "},
        {"               ","               ","     GSSSG     ","    S  X  S    ","   S       S   ","  G         G  ","  D         D  ","  DX   X   XD  ","  D         D  ","  G         G  ","   S       S   ","    S  X  S    ","     GSSSG     ","               ","               "},
        {"               ","     EEEEE     ","    EHBBBHE    ","   EBBBFBBBE   ","  EBAABBBAABE  "," EHBABBSBBABHE "," EBBBBSSSBBBBE "," EBFBSSSSSBFBE "," EBBBBSSSBBBBE "," EHBABBSBBABHE ","  EBAABBBAABE  ","   EBBBFBBBE   ","    EHBBBHE    ","     EEEEE     ","               "},
        {"               ","    OOONOOO    ","   OHBBBBBHO   ","  OHBBALABBHO  "," OHBBBAJABBBHO "," OBBBJAJAJBBBO "," OBAAAJJJAAABO "," NBLJJJJJJJLBN "," OBAAAJJJAAABO "," OBBBJAJAJBBBO "," OHBBBAJABBBHO ","  OHBBALABBHO  ","   OHBBBBBHO   ","    OOONOOO    ","               "},
        {"               ","    IGHHHGI    ","   IB     BI   ","  IB       BI  "," IB         BI "," G           G "," H           H "," H           H "," H           H "," G           G "," IB         BI ","  IB       BI  ","   IB     BI   ","    IGHHHGI    ","               "},
        {"               ","     GSSSG     ","    S     S    ","   S       S   ","  S V     V S  "," G           G "," D           D "," D     K     D "," D           D "," G           G ","  S V     V S  ","   S       S   ","    S     S    ","     GSSSG     ","               "},
        {"               ","     GS~SG     ","    S     S    ","   S       S   ","  S W     W S  "," G           G "," D           D "," D     K     D "," D           D "," G           G ","  S W     W S  ","   S       S   ","    S     S    ","     GSSSG     ","               "},
        {"     Z   Z     ","    EGSSSGE    ","   EB     BE   ","  EB       BE  "," EB U     U BE ","ZG           GZ"," D           D "," D     R     D "," D           D ","ZG           GZ"," EB U     U BE ","  EB       BE  ","   EB     BE   ","    EGSSSGE    ","     Z   Z     "},
        {"     NEEEN     ","   OOHHHHHOO   ","  OHMMMMMMMHO  "," OHMMBBBBBMMHO "," OMMBBPPPBBMMO ","NHMBBPPCPPBBMHN","EHMBPPCCCPPBMHE","EHMBPCCCCCPBMHE","EHMBPPCCCPPBMHE","NHMBBPPCPPBBMHN"," OMMBBPPPBBMMO "," OHMMBBBBBMMHO ","  OHMMMMMMMHO  ","   OOHHHHHOO   ","     NEEEN     "}};
    // spotless:on

    private static IStructureDefinition<TST_IndustrialAlchemyTower> STRUCTURE_DEFINITION = null;

    @Override
    public IStructureDefinition<TST_IndustrialAlchemyTower> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            var channel = "chisel";
            var list = ImmutableList.of(
                TSTUtils.newItemWithMeta(blockCosmeticSolid, 6),
                TSTUtils.newItemWithMeta(BlockArcane_1.getLeft(), BlockArcane_1.getRight()),
                TSTUtils.newItemWithMeta(BlockArcane_4.getLeft(), BlockArcane_4.getRight()));
            STRUCTURE_DEFINITION = StructureDefinitionBuilder(TST_IndustrialAlchemyTower.class)
                .addShape(STRUCTURE_PIECE_MAIN, transpose(shape))
                .addElement(
                    'A',
                    withChannel(
                        "essentia_cell",
                        ofBlocksTiered(
                            (a, b) -> a == essentiaCell ? b + 1 : 0,
                            ImmutableList.of(
                                Pair.of(essentiaCell, 0),
                                Pair.of(essentiaCell, 1),
                                Pair.of(essentiaCell, 2),
                                Pair.of(essentiaCell, 3)),
                            -1,
                            (x, y) -> x.essentiaCellTier = y,
                            x -> x.essentiaCellTier)))
                .addElement(
                    'B',
                    ofChain(
                        buildHatchAdder(TST_IndustrialAlchemyTower.class).atLeast(InputBus, OutputBus, Energy)
                            .adder(TST_IndustrialAlchemyTower::addToMachineList)
                            .casingIndex(1536)
                            .hint(1)
                            .buildAndChain(magicCasing, 0),
                        ofAccurateTileAdder(
                            TST_IndustrialAlchemyTower::addInfusionProvider,
                            BlockEnum.INFUSION_PROVIDER.getBlock(),
                            0),
                        ofAccurateBlockAdder(
                            TST_IndustrialAlchemyTower::addTravelAnchor,
                            BlockTravelAnchor.getLeft(),
                            BlockTravelAnchor.getRight())))
                .addElement('C', ofBlock(FieryBlock.getLeft(), FieryBlock.getRight()))
                .addElement(
                    'D',
                    ofChain(
                        ofAccurateTileAdder(TST_IndustrialAlchemyTower::addCosmeticOpaque, blockCosmeticOpaque, 2),
                        ofAccurateTile(TileArcaneHole.class, TstBlocks.BlockArcaneHole, 0)))
                .addElement('E', ofBlockStrict(blockSlabStone, 0))
                .addElement('F', ofBlock(blockCosmeticSolid, 0))
                .addElement('G', ofVariableBlock(channel, blockCosmeticSolid, 6, list))
                .addElement('H', ofBlock(blockCosmeticSolid, 7))
                .addElement('I', ofBlockStrictExt(blockSlabStone, 8, blockSlabStone, 0))
                .addElement('J', ofBlock(blockMetalDevice, 3))
                .addElement('K', ofBlock(blockMetalDevice, 9))
                .addElement('L', ofBlock(BlockTranslucent.getLeft(), BlockTranslucent.getRight()))
                .addElement('M', ofBlock(BlockTranslucent.getLeft(), BlockTranslucent.getRight()))
                .addElement('N', ofVariableBlock(channel, BlockArcane_1.getLeft(), BlockArcane_1.getRight(), list))
                .addElement('O', ofVariableBlock(channel, BlockArcane_4.getLeft(), BlockArcane_4.getRight(), list))
                .addElement('P', ofBlock(EldritchArk.getLeft(), EldritchArk.getRight()))
                .addElement('Q', ofBlock(CarvedEminenceStone.getLeft(), CarvedEminenceStone.getRight()))
                .addElement('R', ofAccurateTile(TileCrucible.class, blockMetalDevice, 0))
                .addElement(
                    'S',
                    ofAccurateTileAdder(TST_IndustrialAlchemyTower::addCosmeticOpaque, blockCosmeticOpaque, 2))
                .addElement('U', ofAccurateTile(TileNodeStabilizer.class, blockStoneDevice, 10))
                .addElement('V', ofAccurateTile(TileNodeConverter.class, blockStoneDevice, 11))
                .addElement(
                    'W',
                    ofChain(
                        ofTileAdder(TST_IndustrialAlchemyTower::addNodeEnergized, blockAiry, 0),
                        StructureUtility.isAir()))
                .addElement('X', ofAccurateTile(TileElectricCloud.class, electricCloud, 0))
                .addElement('Y', TSTStructureUtility.CommonElements.BlockBeacon.get())
                .addElement('Z', ofAccurateTileExt(TileNitor.class, blockAiry, 1, ConfigItems.itemResource, 1))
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
        essentiaCellTier = -1;
        repairMachine();
        if (!checkPiece(STRUCTURE_PIECE_MAIN, horizontalOffSet, verticalOffSet, depthOffSet, errors)) return;
        checkHasAnyEnergy(errors);
        doPeriodicChecks |= !mTileInfusionProvider.isEmpty();
    }

    @Override
    public void clearHatches() {
        super.clearHatches();
        mTileInfusionProvider.clear();
        mNodeEnergized.clear();
    }
    // endregion

    // region Processing Logic
    private double mSpeedBonus;
    private int essentiaCellTier = -1;
    private final ItemStack EssentiaCell_Creative = EnumEssentiaStorageTypes.Type_Creative.getCell();
    private final ItemStack ProofOfHeroes = GTCMItemList.ProofOfHeroes.get(1, 0);
    protected ArrayList<TileInfusionProvider> mTileInfusionProvider = new ArrayList<>();
    protected ArrayList<TileNodeEnergized> mNodeEnergized = new ArrayList<>();
    protected ArrayList<String> Research = new ArrayList<>();

    public static final CheckRecipeResult Essentia_InsentiaL = SimpleCheckRecipeResult
        .ofFailurePersistOnShutdown("Essentiainsentia");

    public static final CheckRecipeResult Research_not_completed = SimpleCheckRecipeResult
        .ofFailurePersistOnShutdown("Research_not_completed");

    @Override
    public RecipeMap<?> getRecipeMap() {
        return GTCMRecipe.IndustrialAlchemyTowerRecipeMap;
    }

    @Override
    public UITexture[] getMachineModeIcons() {
        return new UITexture[0];
    }

    @Override
    public int getMaxParallelRecipes() {
        if (getControllerSlot() == null) {
            return getmParallel();
        } else if (getControllerSlot().isItemEqual(ProofOfHeroes)) {
            return Integer.MAX_VALUE;
        } else return getmParallel();
    }

    @Override
    protected float getSpeedBonus() {
        mSpeedBonus = 0.0;
        countSpeedBonus();
        return (float) mSpeedBonus;
    }

    @Override
    protected boolean isEnablePerfectOverclock() {
        return mSpeedBonus == (double) 1 / 11.4514;
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new GTCM_ProcessingLogic() {

            final HashMap<Aspect, TileInfusionProvider> aspectProvider = new HashMap<>();
            AspectList aspects = null;

            @NotNull
            @Override
            public CheckRecipeResult process() {
                setSpeedBonus(getSpeedBonus());
                setOverclockType(
                    isEnablePerfectOverclock() ? OverclockType.PerfectOverclock : OverclockType.NormalOverclock);
                return super.process();
            }

            @Nonnull
            @Override
            protected CheckRecipeResult validateRecipe(@NotNull GTRecipe recipe) {
                aspectProvider.clear();
                aspects = null;
                TCRecipeTools.CrucibleCraftingRecipe recipe1 = recipe.getMetadata(TCRecipeTools.CRUCIBLE_RECIPE);
                if (recipe1 == null) return CheckRecipeResultRegistry.NO_RECIPE;
                if (!isResearchComplete(recipe1.getResearch())) return Research_not_completed;
                if (!(getControllerSlot() == null)) {
                    if (getControllerSlot().isItemEqual(EssentiaCell_Creative)
                        || getControllerSlot().isItemEqual(ProofOfHeroes)) {
                        return CheckRecipeResultRegistry.SUCCESSFUL;
                    }
                }

                aspects = recipe1.getInputAspects();
                if (aspects.visSize() == 0) {
                    return CheckRecipeResultRegistry.SUCCESSFUL;
                }
                if (mTileInfusionProvider.isEmpty()) {
                    return Essentia_InsentiaL;
                }

                HashMap<Aspect, Integer> aspectMaxParallel = new HashMap<>();
                for (Aspect aspect : aspects.getAspects()) {
                    int amount = aspects.getAmount(aspect);
                    if (amount <= 0) {
                        continue;
                    }

                    for (TileInfusionProvider hatch : mTileInfusionProvider) {
                        int possibleParallel = GTUtility.safeInt(hatch.getAspectAmountInNetwork(aspect) / amount, 1);
                        if (possibleParallel <= 0) {
                            continue;
                        }

                        if (possibleParallel > aspectMaxParallel.computeIfAbsent(aspect, k -> 0)) {
                            aspectMaxParallel.put(aspect, possibleParallel);
                            aspectProvider.put(aspect, hatch);
                        }
                    }

                    if (aspectMaxParallel.getOrDefault(aspect, 0) == 0) {
                        return Essentia_InsentiaL;
                    }
                }
                maxParallel = Integer.min(Collections.min(aspectMaxParallel.values()), maxParallel);

                return CheckRecipeResultRegistry.SUCCESSFUL;
            }

            @NotNull
            @Override
            protected CheckRecipeResult onRecipeStart(@NotNull GTRecipe recipe) {
                for (Aspect aspect : aspectProvider.keySet()) {
                    aspectProvider.get(aspect)
                        .takeFromContainer(aspect, aspects.getAmount(aspect) * getCurrentParallels());
                }
                return super.onRecipeStart(recipe);
            }
        }.setMaxParallelSupplier(this::getMaxParallelRecipes);
    }

    // WIP
    @Override
    public @NotNull CheckRecipeResult checkProcessing() {
        return super.checkProcessing();
    }

    public boolean isResearchComplete(String key) {
        if (!key.startsWith("@") && ResearchCategories.getResearch(key) == null) {
            return false;
        } else {
            return this.Research != null && !this.Research.isEmpty() && this.Research.contains(key);
        }
    }

    private String getUsername() {
        return this.getBaseMetaTileEntity()
            .getOwnerName();
    }

    private void countSpeedBonus() {
        if (mNodeEnergized.isEmpty()) {
            mSpeedBonus = 1.0;
            return;
        } else if (mNodeEnergized.size() < 4) {
            mSpeedBonus = 1 - mNodeEnergized.size() * 0.1;
            return;
        } else {
            int fire = getMaxPurityNodeAmount(mNodeEnergized, Aspect.FIRE);
            int air = getMaxPurityNodeAmount(mNodeEnergized, Aspect.AIR);
            int order = getMaxPurityNodeAmount(mNodeEnergized, Aspect.ORDER);
            int entropy = getMaxPurityNodeAmount(mNodeEnergized, Aspect.ENTROPY);
            List<Integer> data = Arrays.asList(fire, air, order, entropy, 10);
            int min = Collections.min(data);
            int max = Collections.max(data);
            double baseSpeedBonus = 1 / 11.4514 + (0.7 - 1 / 11.4514) * (1 - Math.pow(Math.E, min - 10));
            double punishSpeedBonus = (0.7 - baseSpeedBonus) * (max - min) / max;
            mSpeedBonus = baseSpeedBonus + punishSpeedBonus;
            return;
        }
    }

    private int findMaxIndex(ArrayList<Double> arrayList) {
        int index = 0;
        for (int i = 1; i < arrayList.size(); i++) {
            if (arrayList.get(i) > arrayList.get(index)) {
                index = i;
            }
        }
        return index;
    }

    private int getMaxPurityNodeAmount(ArrayList<TileNodeEnergized> mNodeEnergized, Aspect aspect) {
        ArrayList<Double> Purity = new ArrayList<>();
        for (TileNodeEnergized node : mNodeEnergized) {
            AspectList aspects = node.getAspects();
            double sum = 0;
            for (Aspect a : node.getAspects()
                .getPrimalAspects()) {
                sum += aspects.getAmount(a);
            }
            double sAspect = node.getAspects()
                .getAmount(aspect);
            Purity.add(sAspect / sum);
        }
        return mNodeEnergized.get(findMaxIndex(Purity))
            .getAspects()
            .getAmount(aspect);
    }

    private int getmParallel() {
        return (int) Math.pow(essentiaCellTier, 5);
    }

    @Override
    public String[] getInfoData() {
        return super.getInfoData();
    }

    private String getPlayName() {
        return this.getBaseMetaTileEntity()
            .getOwnerName();
    }

    public boolean addTravelAnchor(Block block, int meta) {
        if (block instanceof ITileEntityProvider) {
            return block.getClass()
                .getSimpleName()
                .equals("BlockTravelAnchor");
        } else return block == Blocks.stone; // dev environment subs
    }

    public boolean addCosmeticOpaque(TileEntity tileEntity) {
        if (tileEntity instanceof TileOwned tileOwned) {
            if (getPlayName() != null && Objects.equals(tileOwned.owner, "")) {
                tileOwned.owner = getPlayName();
            }
            return true;
        }
        return false;
    }

    public final boolean addNodeEnergized(TileEntity aTileEntity) {
        if (aTileEntity instanceof TileNodeEnergized) {
            if (!(mNodeEnergized.size() == 4)) {
                return this.mNodeEnergized.add((TileNodeEnergized) aTileEntity);
            } else return true;
        }
        return false;
    }

    public boolean addInfusionProvider(TileEntity aTileEntity) {
        if (aTileEntity instanceof TileInfusionProvider) {
            return this.mTileInfusionProvider.add((TileInfusionProvider) aTileEntity);
        }
        return false;
    }

    @Override
    public void onPreTick(IGregTechTileEntity aBaseMetaTileEntity, long aTick) {
        if (aTick % 100 == 0) {
            super.onPreTick(aBaseMetaTileEntity, aTick);
            if (aBaseMetaTileEntity.isServerSide()) {
                // Infusion providers and energized nodes do not send GT machine updates.
                if (aTick % 200 == 0 && mUpdate <= 0 && mStartUpCheck < 0) mUpdate = 1;
                ArrayList<String> list = getResearchForPlayer(getUsername());
                if ((this.Research == null && list != null)
                    || (list != null && !list.isEmpty() && this.Research.size() != list.size())) {
                    this.Research = list;
                }
            }
        }
    }

    // endregion

    // region NBT

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        NBTTagList nbtTagList = new NBTTagList();
        for (String string : Research) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("ResearchName", string);
            nbtTagList.appendTag(tag);
        }
        aNBT.setTag("Research", nbtTagList);
        aNBT.setInteger("essentiaCellTier", this.essentiaCellTier);
        aNBT.setDouble("mSpeedBonus", this.mSpeedBonus);
        super.saveNBTData(aNBT);
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        this.Research.clear();
        for (int i = 0; i < aNBT.getTagList("Research", 10)
            .tagCount(); i++) {
            if (aNBT.getTagList("Research", 10)
                .getCompoundTagAt(i)
                .hasKey("ResearchName")) {
                this.Research.add(
                    aNBT.getTagList("Research", 10)
                        .getCompoundTagAt(i)
                        .getString("ResearchName"));
            }
        }
        this.essentiaCellTier = aNBT.getInteger("essentiaCellTier");
        this.mSpeedBonus = aNBT.getDouble("mSpeedBonus");
        super.loadNBTData(aNBT);
    }

    // endregion

    // region Textures

    @Override
    public ITexture[] getTexture(IGregTechTileEntity baseMetaTileEntity, ForgeDirection side, ForgeDirection facing,
        int colorIndex, boolean active, boolean redstoneLevel) {
        return TSTControllerTextures.getTexture(
            side,
            facing,
            active,
            TextureFactory.of(blockMetalDevice, 9),
            OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE,
            OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_GLOW,
            OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE,
            OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE_GLOW);
    }

    // endregion

    // region Tooltip

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        final TSTMultiblockTooltipBuilder tt = new TSTMultiblockTooltipBuilder();
        // spotless:off
        // #tr tst.machine.IndustrialAlchemyTower.tooltip.machine_type
        // # Alchemy Tower
        // #zh_CN 炼金塔
        tt.addMachineType(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.machine_type"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.controller
            // # Controller block for the Industrial Alchemy Tower
            // #zh_CN 工业炼金塔的控制器方块
            .addInfo(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.controller"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.01
            // # Gurgling
            // #zh_CN 咕噜咕噜
            .addInfo(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.01"))
            .addInfo("")
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.02
            // # Supply essentia through Infusion Providers.
            // #zh_CN 通过注魔供应器供给源质.
            .addInfo(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.02"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.03
            // # Base parallels = (Essentia Diffusion Cell tier)^5 (§b1§7 / §b32§7 / §b243§7 / §b1024§7).
            // #zh_CN 基础并行 = 源质扩散单元等级的五次方 (§b1§7 / §b32§7 / §b243§7 / §b1024§7).
            .addInfo(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.03"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.04
            // # Uses 4/2 overclocking by default and perfect 4/4 at maximum speed.
            // #zh_CN 默认 4/2 超频, 达到最高速时启用 4/4 无损超频.
            .addInfo(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.04"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.05
            // # §bEnergized Nodes speed up alchemy.§7 No bonus without nodes.
            // #zh_CN §b安装充能节点可加速炼金.§7 无充能节点时不加速.
            .addInfo(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.05"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.07
            // # With 1-3 nodes, each cuts 10% off the base processing time.
            // #zh_CN 安装 1-3 个节点时, 每个节点缩短 10% 的基础耗时.
            .addInfo(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.07"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.08
            // # With 4 nodes, the tower checks Aer, Ignis, Perditio and Ordo.
            // #zh_CN 装满 4 个节点后, 炼金塔分别检查风、火、混沌和秩序.
            .addInfo(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.08"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.09
            // # Each reading comes from the node with the highest share of that aspect.
            // #zh_CN 每种要素取其占比最高的节点, 以该要素的点数作为读数.
            .addInfo(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.09"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.10
            // # The tower reaches maximum speed when all four readings are exactly 10.
            // #zh_CN 这 4 个读数均为 10 点时, 炼金塔达到最高速.
            .addInfo(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.10"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.11
            // # Readings above or below 10 reduce the bonus.
            // #zh_CN 读数高于或低于 10 点都会降低加速效果.
            .addInfo(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.11"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.12
            // # Let m and M be the minimum and maximum of the four readings and 10.
            // #zh_CN 将 4 个读数与 10 一起比较, 最小值记为 m, 最大值记为 M.
            .addInfo(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.12"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.13
            // # T is the duration multiplier at maximum speed.
            // #zh_CN T 为最高速时的耗时系数.
            .addInfo(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.13"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.14
            // # Duration multiplier = 0.7 - (0.7 - T) x exp(m - 10) x m / M
            // #zh_CN 耗时系数 = 0.7 - (0.7 - T) x exp(m - 10) x m / M
            .addInfo(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.14"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.15
            // # A Thaumometric Essentia Cell in the controller removes the essentia cost.
            // #zh_CN 将魔导源质存储元件放入控制器可免除源质消耗.
            .addInfo(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.15"))
            .addSeparator()
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.16
            // # Use {\BLUE}channel:{\YELLOW}chisel{\GRAY} to auto-convert Chisel blocks. Check NEI for valid variants.
            // #zh_CN 搭建时可用 {\BLUE}信道:{\YELLOW}chisel{\GRAY} 自动转换凿子方块, 可在 NEI 预览可用方块.
            .addInfo(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.16"))
            .beginStructureBlock(shape)
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.17
            // # Infusion Provider
            // #zh_CN 注魔供应器

            // #tr tst.machine.IndustrialAlchemyTower.tooltip.structure.01
            // # §bAny Magic Casing
            // #zh_CN §b任意魔法机械方块
            .addOtherStructurePart(
                TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.17"),
                TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.structure.01"))
            .addInputBus(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.structure.01"))
            .addOutputBus(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.structure.01"))
            .addEnergyHatch(TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.structure.01"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.structure.02
            // # Travel Anchor
            // #zh_CN 旅行锚
            .addOtherStructurePart(
                TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.structure.02"),
                TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.structure.01"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.18
            // # Essentia Diffusion Cell
            // #zh_CN 源质扩散单元

            // #tr tst.machine.IndustrialAlchemyTower.tooltip.structure.03
            // # §bIn the platform above the controller
            // #zh_CN §b控制器上方的平台内
            .addOtherStructurePart(
                TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.18"),
                TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.structure.03"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.info.19
            // # §l§dArcane Empty Space
            // #zh_CN §l§d奥术裂隙

            // #tr tst.machine.IndustrialAlchemyTower.tooltip.structure.04
            // # §bCan replace Warded Glass on both sides of the tower
            // #zh_CN §b可替换机器两侧的守卫者玻璃
            .addOtherStructurePart(
                TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.info.19"),
                TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.structure.04"))
            // #tr tst.machine.IndustrialAlchemyTower.tooltip.structure.05
            // # Energized Node
            // #zh_CN 充能节点

            // #tr tst.machine.IndustrialAlchemyTower.tooltip.structure.06
            // # §bBetween an Advanced Node Stabilizer and a Node Transducer
            // #zh_CN §b高级节点稳定器与节点换能器之间
            .addOtherStructurePart(
                TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.structure.05"),
                TSTUtils.tr("tst.machine.IndustrialAlchemyTower.tooltip.structure.06"))
            .toolTipFinisher();
        // spotless:on
        return tt;
    }

    @Override
    public Style getTooltipCreditStyle() {
        return Style.INFUSION;
    }

    // endregion

}
