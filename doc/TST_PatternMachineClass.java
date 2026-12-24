package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.config.ConfigText.NORMAL;
import static com.Nxer.TwistSpaceTechnology.config.ConfigText.PASSIVE;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.MachineTooltip.Tooltip_DoNotNeedMaintenance;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.Structure.getBlueprintWithDot;
import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.Structure.textColon;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.getCasingTextureForId;

import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.UITextures;
import com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2.TST_Gui;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.MachineMessage;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.drawable.UITexture;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.ListWidget;
import com.cleanroommc.modularui.widgets.TextWidget;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;

import gregtech.api.GregTechAPI;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.HatchElementBuilder;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;

/**
 * Copy into common/machine and replace PatternMachineClass throughout the file, including MACHINE_ID.
 * For multiple controllers sharing settings and translations, see TST_SpaceApiary.Settings and apiaryTier().
 */
@SkipGenerateDescription
public class TST_PatternMachineClass extends GTCM_MultiMachineBase<TST_PatternMachineClass> {

    // #tr name
    // # Example Furnace
    // #zh_CN 示例熔炉
    public static final String MACHINE_ID = "PatternMachineClass";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final boolean enabled = enable(true);
        public final float euMultiplier = power(0.8f);
        public final int maxInputBuses = integer("maxInputBuses", 4, 1, 23, "Input bus limit | 输入总线上限");

        public final Mode normal = mode(NORMAL, 64, 2f);
        public final Mode passive = mode(PASSIVE, 16, 4f);
    }

    public enum Message implements MachineMessage {

        // #tr
        // # Input buses
        // #zh_CN 输入总线数量
        INPUT_BUS_COUNT
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public TST_PatternMachineClass(int id, String name, String regionalName) {
        super(id, name, regionalName);
        // Add the actual contributors here, e.g. registerTooltipCredits(ID.YOUR_ID).
    }

    public TST_PatternMachineClass(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new TST_PatternMachineClass(mName);
    }
    // endregion

    // region Structure
    // Replace the sample casing, shape and controller offsets together.
    private static final int X = 1;
    private static final int Y = 1;
    private static final int Z = 0;
    private static final String MAIN = "main";
    private static final int CASING_TEXTURE = 48;

    // spotless:off
    private static final String[][] SHAPE = {
        { "CCC", "CCC", "CCC" },
        { "C~C", "C-C", "CCC" },
        { "CCC", "CCC", "CCC" }
    };
    // spotless:on

    private static IStructureDefinition<TST_PatternMachineClass> structure;

    @Override
    public IStructureDefinition<TST_PatternMachineClass> getStructureDefinition() {
        if (structure == null) {
            structure = IStructureDefinition.<TST_PatternMachineClass>builder()
                .addShape(MAIN, transpose(SHAPE))
                .addElement(
                    'C',
                    HatchElementBuilder.<TST_PatternMachineClass>builder()
                        .atLeast(InputBus, OutputBus, Energy.or(ExoticEnergy))
                        .hint(1)
                        .casingIndex(CASING_TEXTURE)
                        .buildAndChain(GregTechAPI.sBlockCasings4, 0))
                .build();
        }
        return structure;
    }

    @Override
    public void construct(ItemStack stack, boolean hintsOnly) {
        buildPiece(MAIN, stack, hintsOnly, X, Y, Z);
    }

    @Override
    public int survivalConstruct(ItemStack stack, int budget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        return survivalBuildPiece(MAIN, stack, X, Y, Z, budget, env, false, true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity tile, ItemStack stack, List<StructureError> errors) {
        repairMachine();
        if (!checkPiece(MAIN, X, Y, Z, errors)) return;
        checkHasInputBus(errors);
        checkHasOutputBus(errors);
        checkHasAnyEnergy(errors);
        checkHatchMax(errors, InputBus, settings().maxInputBuses);
    }
    // endregion

    // region Processing Logic
    @Override
    public RecipeMap<?> getRecipeMap() {
        return RecipeMaps.alloySmelterRecipes;
    }

    @Override
    public int totalMachineMode() {
        return 2;
    }

    @Override
    public UITexture[] getMachineModeIcons() {
        return new UITexture[] { UITextures.SBF_ModeBase, UITextures.SBF_ModePassive };
    }

    @Override
    public String getMachineModeName() {
        // #tr mode.0
        // # Normal Mode
        // #zh_CN 普通模式

        // #tr mode.1
        // # Passive Mode
        // #zh_CN 被动模式
        return TEXT.tr(machineMode == 1 ? "mode.1" : "mode.0");
    }

    private MachineSettings.Mode currentMode() {
        var cfg = settings();
        return machineMode == 1 ? cfg.passive : cfg.normal;
    }

    @Override
    public int getMaxParallelRecipes() {
        return currentMode().parallel;
    }

    @Override
    protected float getSpeedBonus() {
        // GT expects a duration multiplier.
        return 1f / currentMode().speedMultiplier;
    }

    @Override
    protected float getEuModifier() {
        return settings().euMultiplier;
    }

    private int inputBusCount() {
        return mInputBusses.size();
    }

    // Optional terminal line. Remove getGui() and Gui together to use the default GUI.
    @Override
    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        return new Gui(this).withMachineModeIcons(getMachineModeIcons());
    }

    private static final class Gui extends TST_Gui<TST_PatternMachineClass> {

        private Gui(TST_PatternMachineClass machine) {
            super(machine);
        }

        @Override
        protected void registerSyncValues(PanelSyncManager manager) {
            super.registerSyncValues(manager);
            manager.syncValue("inputBusCount", new IntSyncValue(multiblock::inputBusCount));
        }

        @Override
        protected void addMachineStatus(ListWidget<IWidget, ?> terminal, PanelSyncManager manager) {
            IntSyncValue count = manager.findSyncHandler("inputBusCount", IntSyncValue.class);
            terminal.child(
                new TextWidget<>(IKey.dynamic(() -> Message.INPUT_BUS_COUNT.tr() + textColon + count.getIntValue()))
                    .fullWidth());
        }
    }

    @Override
    public void getWailaNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x, int y,
        int z) {
        super.getWailaNBTData(player, tile, tag, world, x, y, z);
        tag.setInteger("inputBusCount", inputBusCount());
    }

    @Override
    public void getWailaBody(ItemStack stack, List<String> tip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        super.getWailaBody(stack, tip, accessor, config);
        NBTTagCompound tag = accessor.getNBTData();
        tip.add(Message.INPUT_BUS_COUNT.waila(Integer.toString(tag.getInteger("inputBusCount"))));
    }

    @Override
    public String[] getInfoData() {
        return TSTUtils.buildInfoData(super.getInfoData(), info -> {
            info.add(Message.INPUT_BUS_COUNT.scan(Integer.toString(inputBusCount())));
        });
    }

    // endregion

    // region Textures

    @Override
    public ITexture[] getTexture(IGregTechTileEntity tile, ForgeDirection side, ForgeDirection facing, int colorIndex,
        boolean active, boolean redstone) {
        return TSTControllerTextures.getTexture(
            side,
            facing,
            active,
            getCasingTextureForId(CASING_TEXTURE),
            OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE,
            OVERLAY_FRONT_ELECTRIC_BLAST_FURNACE_ACTIVE);
    }

    // endregion

    // region Tooltip

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        var cfg = settings();
        return TEXT.tooltip()
            // spotless:off
            // #tr
            // # Alloy Smelter
            // #zh_CN 合金炉
            .addMachineType()
            // #tr
            // # Controller block for the Example Furnace
            // #zh_CN 示例熔炉的控制方块
            .addControllerInfo()
            // #tr
            // # Max parallels: %sx (Normal), %sx (Passive)
            // #zh_CN 最大并行: 普通模式 %sx, 被动模式 %sx
            .addInfo(1, cfg.normal.parallel, cfg.passive.parallel)
            // #tr
            // # Processing speed: %s
            // #zh_CN 处理速度: %s
            .addInfo(2, TEXT.speed(cfg.normal, cfg.passive))
            .beginStructureBlock(SHAPE)
            // #tr
            // # Up to %s input buses.
            // #zh_CN 最多安装 %s 个输入总线.
            .addStructureInfo(1, cfg.maxInputBuses)
            .addStructureInfo(Tooltip_DoNotNeedMaintenance)
            .addInputBus("", getBlueprintWithDot(1), 1)
            .addOutputBus("", getBlueprintWithDot(1), 1)
            .addEnergyHatch("", getBlueprintWithDot(1), 1)
            .toolTipFinisher();
        // spotless:on
    }

    // endregion

}
