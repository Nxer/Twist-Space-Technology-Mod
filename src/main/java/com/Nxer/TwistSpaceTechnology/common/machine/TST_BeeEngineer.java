package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit.Role.AUTHOR;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit.Role.MAINTAINER;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static forestry.api.apiculture.BeeManager.beeRoot;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ASSEMBLY_LINE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ASSEMBLY_LINE_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ASSEMBLY_LINE_ACTIVE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ASSEMBLY_LINE_GLOW;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;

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

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import forestry.api.apiculture.EnumBeeType;
import forestry.api.apiculture.IBee;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.Materials;
import gregtech.api.enums.SoundResource;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.HatchElementBuilder;
import gregtech.api.util.MultiblockTooltipBuilder;

@SkipGenerateDescription
public class TST_BeeEngineer extends GTCM_MultiMachineBase<TST_BeeEngineer> {

    // #tr name
    // # Bee Engineer (Prototype)
    // #zh_CN 蜜蜂操纵者 (Prototype)
    public static final String MACHINE_ID = "BeeEngineer";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final double chance = decimal("chance", 0.4d, "Drone transformation success chance | 雄蜂转化成功概率");
        public final double enhancedChance = decimal(
            "enhancedChance",
            0.8d,
            "Success chance with UU matter | 使用 UU 物质时的成功概率");
        public final int honeyCost = integer(
            "honeyCost",
            128000,
            0,
            Integer.MAX_VALUE,
            "Honey per transformation (L) | 每次转化消耗蜂蜜 (L)");
        public final int uuCost = integer(
            "uuCost",
            32000,
            0,
            Integer.MAX_VALUE,
            "UU matter per enhancement (L) | 每次强化消耗 UU 物质 (L)");
        public final int processTicks = ticks("processTicks", 200, 1, 65536 * 20, "Transformation time | 转化时间");
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public TST_BeeEngineer(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
        registerTooltipCredits(AUTHOR, ID.RH_NU, MAINTAINER, ID.NXER);
    }

    public TST_BeeEngineer(String aName) {
        super(aName);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_BeeEngineer(mName);
    }
    // endregion

    // region Structure
    private static final String STRUCTURE_PIECE_MAIN = "STRUCTURE_PIECE_MAIN_BE";
    private final int hOffset = 1, vOffset = 1, dOffset = 0;
    private static final int CASING_INDEX = 10;
    private static IStructureDefinition<TST_BeeEngineer> STRUCTURE_DEF = null;

    // spotless:off
    protected final String[][] STRUCTURE = new String[][]{
        {"CCC", "CCC", "CCC"},
        {"C~C", "C C", "CCC"},
        {"CCC", "CCC", "CCC"}
    };
    // spotless:on

    @Override
    public IStructureDefinition<TST_BeeEngineer> getStructureDefinition() {
        if (STRUCTURE_DEF == null) {
            STRUCTURE_DEF = StructureDefinition.<TST_BeeEngineer>builder()
                .addShape(STRUCTURE_PIECE_MAIN, transpose(STRUCTURE))
                .addElement(
                    'C',
                    HatchElementBuilder.<TST_BeeEngineer>builder()
                        .atLeast(InputBus, InputHatch, OutputBus)
                        .adder(TST_BeeEngineer::addToMachineList)
                        .hint(1)
                        .casingIndex(CASING_INDEX)
                        .buildAndChain(GregTechAPI.sBlockCasings1, 10))
                .build();
        }
        return STRUCTURE_DEF;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        this.buildPiece(STRUCTURE_PIECE_MAIN, stackSize, hintsOnly, hOffset, vOffset, dOffset);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        return survivalBuildPiece(
            STRUCTURE_PIECE_MAIN,
            stackSize,
            hOffset,
            vOffset,
            dOffset,
            elementBudget,
            env,
            false,
            true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack, List<StructureError> errors) {
        repairMachine();
        checkPiece(STRUCTURE_PIECE_MAIN, hOffset, vOffset, dOffset, errors);
    }
    // endregion

    // region Processing Logic
    private static FluidStack HONEY;
    private static FluidStack UUM;

    @Override
    public UITexture[] getMachineModeIcons() {
        return new UITexture[0];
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
    @NotNull
    public CheckRecipeResult checkProcessing() {
        var cfg = settings();
        List<ItemStack> inputStacks = getStoredInputs();
        List<FluidStack> inputFluid = getStoredFluids();
        // check no input
        if (inputStacks.isEmpty() || inputFluid.isEmpty()) return CheckRecipeResultRegistry.NO_RECIPE;

        // check honey liquid and uu matter liquid input, store fluids info
        List<FluidStack> honeyStacks = new ArrayList<>();
        boolean honeyEnough = false;
        List<FluidStack> uuStacks = new ArrayList<>();
        boolean uuProvided = false;
        {
            long honeyAmount = 0;
            long uuAmount = 0;
            for (FluidStack fluidStack : inputFluid) {
                if (fluidStack == null || fluidStack.amount < 1) continue;
                if (!honeyEnough && fluidStack.isFluidEqual(HONEY)) {
                    honeyStacks.add(fluidStack);
                    honeyAmount += fluidStack.amount;
                    if (honeyAmount >= cfg.honeyCost) honeyEnough = true;
                }
                if (!uuProvided && fluidStack.isFluidEqual(UUM)) {
                    uuStacks.add(fluidStack);
                    uuAmount += fluidStack.amount;
                    if (uuAmount >= cfg.uuCost) uuProvided = true;
                }
                if (honeyEnough && uuProvided) break;
            }

            // check no honey input
            if (!honeyEnough) {
                if (honeyAmount == 0) {
                    return CheckRecipeResultRegistry.NO_FUEL_FOUND;
                } else {
                    return CheckRecipeResultRegistry.insufficientStartupPower((int) (cfg.honeyCost - honeyAmount));
                }
            }

        }

        // check bee input and processing
        for (ItemStack itemStack : inputStacks) {
            if (itemStack == null || itemStack.stackSize < 1 || beeRoot.getType(itemStack) != EnumBeeType.DRONE)
                continue;

            // process

            // consume honey
            {
                int needHoney = cfg.honeyCost;
                for (FluidStack honeyStack : honeyStacks) {
                    if (honeyStack.amount >= needHoney) {
                        honeyStack.amount -= needHoney;
                        needHoney = 0;
                        break;
                    } else if (honeyStack.amount > 0) {
                        needHoney -= honeyStack.amount;
                        honeyStack.amount = 0;
                    }
                }
                // honey should be enough in checking before here
                if (needHoney > 0) return CheckRecipeResultRegistry.INTERNAL_ERROR;
            }

            double successRate = cfg.chance;
            // consume UU
            if (uuProvided) {
                int needUU = cfg.uuCost;
                for (FluidStack uuStack : uuStacks) {
                    if (uuStack.amount >= needUU) {
                        uuStack.amount -= needUU;
                        needUU = 0;
                        break;
                    } else if (uuStack.amount > 0) {
                        needUU -= uuStack.amount;
                        uuStack.amount = 0;
                    }
                }

                // UU should be enough here but still make a check
                if (needUU == 0) {
                    successRate = cfg.enhancedChance;
                }
            }

            // consume the drone bee
            itemStack.stackSize -= 1;

            if (Math.random() <= successRate) {
                IBee bee = beeRoot.getMember(itemStack);
                mOutputItems = new ItemStack[] { beeRoot.getMemberStack(bee.copy(), EnumBeeType.PRINCESS.ordinal()) };
            }

            mEfficiencyIncrease = 10000;
            mMaxProgresstime = cfg.processTicks;

            return CheckRecipeResultRegistry.SUCCESSFUL;
        }

        // check no bees
        return CheckRecipeResultRegistry.NO_RECIPE;
    }

    @Override
    public void onFirstTick(IGregTechTileEntity aBaseMetaTileEntity) {
        super.onFirstTick(aBaseMetaTileEntity);
        if (HONEY == null) {
            HONEY = Materials.Honey.getFluid(1);
        }
        if (UUM == null) {
            UUM = Materials.UUMatter.getFluid(1);
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected SoundResource getActivitySoundLoop() {
        return SoundResource.GT_MACHINES_MEGA_INDUSTRIAL_APIARY_LOOP;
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
            Textures.BlockIcons.getCasingTextureForId(CASING_INDEX),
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
        return TEXT.tooltip()
            // spotless:off
            // #tr
            // # Bee Engineer
            // #zh_CN 蜜蜂操纵者
            .addMachineType()
            // #tr
            // # Controller of the Bee Engineer
            // #zh_CN 蜜蜂操纵者的控制器
            .addControllerInfo()
            // #tr
            // # Still in test.
            // #zh_CN 其实还在测试中.
            .addInfo(1)
            // #tr
            // # Transforming drones into princesses.
            // #zh_CN 将雄蜂转化为公主蜂.
            .addInfo(2)
            // #tr
            // # Who knows how many drones became stepping stones for the Last Queen?
            // #zh_CN 谁知道有多少雄蜂成为了蜂后的垫脚石？
            .addInfo(3)
            // #tr
            // # Cost {\GOLD}%s L{\GRAY} Honey to transform a drone into princess, with {\RED}%s{\GRAY} success chance.
            // #zh_CN 消耗{\GOLD}%s L{\GRAY}蜂蜜, 将雄蜂转化为公主蜂, 成功几率为{\RED}%s{\GRAY}.
            .addInfo(4, cfg.honeyCost, MachineText.percent((float) cfg.chance))
            // #tr
            // # Will try to consume {\GOLD}%s L{\GRAY} UUM (if exists) to set success rate to {\RED}%s{\GRAY}.
            // #zh_CN 将尝试消耗{\GOLD}%s L{\GRAY}的UU物质(如果存在)以将成功率设为{\RED}%s{\GRAY}.
            .addInfo(5, cfg.uuCost, MachineText.percent((float) cfg.enhancedChance))
            // #tr
            // # In case of failure, all consumed ingredients will not be returned.
            // #zh_CN 在失败的情况下, 所有投入的原料都不会返还.
            .addInfo(6)
            .beginStructureBlock(STRUCTURE)
            .addInputBus(TSTSharedLocalization.Structure.textUseBlueprint)
            .addInputHatch(TSTSharedLocalization.Structure.textUseBlueprint)
            .addOutputBus(TSTSharedLocalization.Structure.textUseBlueprint)
            .toolTipFinisher();
        // spotless:on
    }

    // endregion

}
