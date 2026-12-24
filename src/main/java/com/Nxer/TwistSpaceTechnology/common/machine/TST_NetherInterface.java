package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.MetaBlockCasing02;
import static com.Nxer.TwistSpaceTechnology.common.recipeMap.GTCMRecipe.NetherInterfaceVisualRecipeMap;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.HatchElement.OutputHatch;
import static gregtech.api.enums.Mods.EtFuturumRequiem;
import static gregtech.api.enums.Mods.ThaumicTinkerer;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_IMPLOSION_COMPRESSOR;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_IMPLOSION_COMPRESSOR_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_IMPLOSION_COMPRESSOR_ACTIVE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_IMPLOSION_COMPRESSOR_GLOW;
import static gregtech.api.util.GTModHandler.getModItem;
import static gregtech.api.util.GTStructureUtility.ofFrame;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.common.api.random.RandomPackageFactory;
import com.Nxer.TwistSpaceTechnology.common.api.random.XSTR;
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

import gregtech.api.GregTechAPI;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.HatchElementBuilder;
import gregtech.api.util.MultiblockTooltipBuilder;

@SkipGenerateDescription
public class TST_NetherInterface extends GTCM_MultiMachineBase<TST_NetherInterface> {

    // #tr name
    // # Nether Interface
    // #zh_CN 地狱接口
    public static final String MACHINE_ID = "NetherInterface";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final int cycleTicks = ticks("cycleTicks", 1200, 1, Integer.MAX_VALUE, "Processing cycle | 处理周期");
        public final int maxParallel = parallel("maxParallel", 64, Integer.MAX_VALUE / 64);
        public final int energyPerParallel = integer(
            "energyPerParallel",
            7680,
            1,
            Integer.MAX_VALUE,
            "EU/t per parallel and base cost unit | 每并行和基础消耗单位的 EU/t");
        public final int waterPerParallel = integer(
            "waterPerParallel",
            16000,
            1,
            Integer.MAX_VALUE,
            "Distilled water per parallel | 每并行蒸馏水消耗");
        public final int outputStacks = integer("outputStacks", 3, 1, 32768, "Output stacks per cycle | 每周期输出物品堆数");
        public final int hellishMetalPercent = integer(
            "hellishMetalPercent",
            30,
            1,
            100,
            "Hellish metal output chance (%) | 地狱金属产出概率 (%)");
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public TST_NetherInterface(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
        registerTooltipCredits(ID.NXER);
    }

    public TST_NetherInterface(String aName) {
        super(aName);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_NetherInterface(mName);
    }
    // endregion

    // region Structure
    private static final int horizontalOffSet = 7;
    private static final int verticalOffSet = 13;
    private static final int depthOffSet = 0;
    private static final String STRUCTURE_PIECE_MAIN = "main";
    private static IStructureDefinition<TST_NetherInterface> STRUCTURE_DEFINITION = null;

    // spotless:off
    private static final String[][] SHAPE_MAIN = new String[][] {
        { "               ", " AAAAAAAAAAAAA ", " AAAAAAAAAAAAA ", " AAAAAAAAAAAAA " },
        { "               ", " A           A ", " CCCCCCCCCCCCC ", " A           A " },
        { "               ", " BCCCCCCCCCCCB ", " CDDDDDDDDDDDC ", " BCCCCCCCCCCCB " },
        { "               ", " BC         CB ", " CD         DC ", " BC         CB " },
        { "               ", " BC         CB ", " CD         DC ", " BC         CB " },
        { "               ", " BC         CB ", " CD         DC ", " BC         CB " },
        { "               ", " BC         CB ", " CD         DC ", " BC         CB " },
        { "               ", " BC         CB ", " CD         DC ", " BC         CB " },
        { "               ", " BC         CB ", " CD         DC ", " BC         CB " },
        { "               ", " BC         CB ", " CD         DC ", " BC         CB " },
        { "               ", " BC         CB ", " CD         DC ", " BC         CB " },
        { "               ", " BC         CB ", " CD         DC ", " BC         CB " },
        { "               ", " BC         CB ", " CD         DC ", " BC         CB " },
        { "      A~A      ", " BCCCCCCCCCCCB ", " CDDDDDDDDDDDC ", " BCCCCCCCCCCCB " },
        { "      AAA      ", "AAAAAAAAAAAAAAA", "ACCCCCCCCCCCCCA", "AAAAAAAAAAAAAAA" },
        { "      AAA      ", "AAAAAAAAAAAAAAA", "AAAAAAAAAAAAAAA", "AAAAAAAAAAAAAAA" } };
    // spotless:on

    @Override
    public IStructureDefinition<TST_NetherInterface> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = StructureDefinition.<TST_NetherInterface>builder()
                .addShape(STRUCTURE_PIECE_MAIN, transpose(SHAPE_MAIN))
                .addElement(
                    'A',
                    HatchElementBuilder.<TST_NetherInterface>builder()
                        .atLeast(InputBus, OutputBus, InputHatch, OutputHatch, Energy.or(ExoticEnergy))
                        .adder(TST_NetherInterface::addToMachineList)
                        .hint(1)
                        .casingIndex(16)
                        .buildAndChain(ofBlock(GregTechAPI.sBlockCasings2, 0)))
                .addElement('B', ofFrame(Materials.Obsidian))
                .addElement('C', ofBlock(MetaBlockCasing02, 5))
                .addElement('D', ofBlock(Blocks.obsidian, 0))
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
        repairMachine();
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
        maxParallel = settings().maxParallel;
        checkPiece(STRUCTURE_PIECE_MAIN, horizontalOffSet, verticalOffSet, depthOffSet, errors);
    }
    // endregion

    // region Processing Logic
    public static RandomPackageFactory<ItemStack> ItemRandomGetter;

    @Override
    public RecipeMap<?> getRecipeMap() {
        return NetherInterfaceVisualRecipeMap;
    }

    @Override
    public boolean supportsMachineModeSwitch() {
        return false;
    }

    @Override
    public UITexture[] getMachineModeIcons() {
        return new UITexture[0];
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

    @Override
    protected boolean supportsCraftingMEBuffer() {
        return false;
    }

    @NotNull
    @Override
    public CheckRecipeResult checkProcessing() {
        long inputEut = getMaxInputEu();
        var cfg = settings();
        if (inputEut < cfg.energyPerParallel * 3L) {
            return CheckRecipeResultRegistry.insufficientPower(cfg.energyPerParallel * 3L);
        }

        int parallel = (int) Math.min(getTrueParallel(), (inputEut / cfg.energyPerParallel) - 2);

        ArrayList<FluidStack> inputFluids = getStoredFluids();
        if (inputFluids.isEmpty()) {
            return CheckRecipeResultRegistry.NO_RECIPE;
        }

        List<FluidStack> distilledWaters = new ArrayList<>();
        long waterAmount = 0;

        for (FluidStack f : inputFluids) {
            if (MiscHelper.distilledWater.isFluidEqual(f)) {
                distilledWaters.add(f);
                waterAmount += f.amount;
            }
        }

        parallel = (int) Math.min(parallel, waterAmount / cfg.waterPerParallel);

        int outputFluidAmount = parallel * cfg.waterPerParallel;

        int waterToCost = outputFluidAmount;
        if (waterToCost <= 0) return CheckRecipeResultRegistry.NO_RECIPE;
        for (FluidStack f : distilledWaters) {
            if (f.amount >= waterToCost) {
                f.amount -= waterToCost;
                break;
            } else {
                waterToCost -= f.amount;
                f.amount = 0;
            }
        }

        mOutputItems = new ItemStack[cfg.outputStacks];

        for (int i = 0; i < mOutputItems.length; i++) {
            ItemStack t = ItemRandomGetter.getOne()
                .copy();
            t.stackSize *= parallel;
            mOutputItems[i] = t;
        }

        if (XSTR.XSTR_INSTANCE.nextInt(10000) < cfg.hellishMetalPercent * 100) {
            mOutputFluids = new FluidStack[2];
            mOutputFluids[0] = Materials.HellishMetal.getMolten(288L * parallel);
            mOutputFluids[1] = Materials.PoorNetherWaste.getFluid(outputFluidAmount);
        } else {
            mOutputFluids = new FluidStack[] { Materials.PoorNetherWaste.getFluid(outputFluidAmount) };
        }

        lEUt = (long) -cfg.energyPerParallel * (2 + parallel);
        mMaxProgresstime = cfg.cycleTicks;
        return CheckRecipeResultRegistry.SUCCESSFUL;
    }

    public static void initStatics() {
        ItemRandomGetter = RandomPackageFactory.<ItemStack>builder()
            .add(
                getModItem(
                    EtFuturumRequiem.ID,
                    "ancient_debris",
                    1,
                    new ItemStack(Blocks.fire).setStackDisplayName("EtFuturumRequiem:ancient_debris")),
                1d)
            .add(ItemList.Heavy_Hellish_Mud.get(48), 49d)
            .add(ItemList.Brittle_Netherite_Scrap.get(64), 30d)
            .add(ItemList.Intensely_Bonded_Netherite_Nanoparticles.get(64), 10d)
            .add(
                getModItem(
                    ThaumicTinkerer.ID,
                    "kamiResource",
                    8,
                    6,
                    new ItemStack(Blocks.fire).setStackDisplayName("ThaumicTinkerer:kamiResource:6")),
                10d)
            .build(new ItemStack[0]);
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
        var cfg = settings();
        return TEXT.tooltip()
            // spotless:off
            // #tr
            // # Otherworld Teleporter
            // #zh_CN 异界传送器
            .addMachineType()
            // #tr
            // # Controller block for the Nether Interface
            // #zh_CN 地狱接口的控制器方块
            .addControllerInfo()
            // #tr
            // # {\BOLD}The imprisoned souls of an ancient civilization now serve you.
            // #zh_CN {\BOLD}古老文明被囚禁的灵魂现在为你效命.
            .addInfo(1)
            // #tr
            // # Build portals and transport the dirty but useful resources of Hell back to you.
            // #zh_CN 构建传送门, 并将地狱那些肮脏但有用的资源传送回来.
            .addInfo(2)
            // #tr
            // # Machine takes %d EU/t to maintain the teleporter, and %d EU/t per parallel.
            // #zh_CN 需要消耗 %d EU/t 维持传送器, 并且每个并行消耗 %d EU/t.
            .addInfo(3, 2L * cfg.energyPerParallel, cfg.energyPerParallel)
            .beginStructureBlock(SHAPE_MAIN)
            .addInputHatch(TSTSharedLocalization.Structure.textUseBlueprint, 1)
            .addOutputHatch(TSTSharedLocalization.Structure.textUseBlueprint, 1)
            .addInputBus(TSTSharedLocalization.Structure.textUseBlueprint, 1)
            .addOutputBus(TSTSharedLocalization.Structure.textUseBlueprint, 1)
            .addEnergyHatch(TSTSharedLocalization.Structure.textUseBlueprint, 1)
            .toolTipFinisher();
        // spotless:on
    }

    // endregion

}
