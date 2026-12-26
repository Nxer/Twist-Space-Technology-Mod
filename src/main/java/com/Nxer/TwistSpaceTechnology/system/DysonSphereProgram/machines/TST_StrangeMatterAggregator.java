package com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines;

import static com.Nxer.TwistSpaceTechnology.common.modularizedMachine.ModularizedMachineLogic.ModularizedHatchElement.PowerConsumptionController;
import static com.Nxer.TwistSpaceTechnology.common.modularizedMachine.ModularizedMachineLogic.ModularizedHatchElement.SpeedController;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_MAX;
import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlocksTiered;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.withChannel;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.HatchElement.OutputHatch;
import static gregtech.api.metatileentity.BaseTileEntity.TOOLTIP_DELAY;
import static gregtech.common.misc.WirelessNetworkManager.addEUToGlobalEnergyMap;
import static gtPlusPlus.core.material.MaterialsElements.STANDALONE.HYPOGEN;
import static tectech.thing.casing.TTCasingsContainer.sBlockCasingsBA0;
import static tectech.thing.casing.TTCasingsContainer.sBlockCasingsTT;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

import org.apache.commons.lang3.tuple.Pair;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.common.init.TstBlocks;
import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2.TST_Gui;
import com.Nxer.TwistSpaceTechnology.common.misc.CheckRecipeResults.CheckRecipeResults;
import com.Nxer.TwistSpaceTechnology.common.misc.MachineShutDownReasons.SimpleShutDownReasons;
import com.Nxer.TwistSpaceTechnology.common.misc.StructureErrorDefs.SimpleStructureErrors;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.ModularizedMachineLogic.ModularHatchTypes;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.ModularizedMachineLogic.ModularizedMachineSupportAllModuleBase;
import com.Nxer.TwistSpaceTechnology.common.recipeMap.GTCMRecipe;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.DysonSphereMachineSettings;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineConfig;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.rewrites.TST_ItemID;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineMessage;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.Style;
import com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization;
import com.cleanroommc.modularui.api.IPanelHandler;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.ButtonWidget;
import com.cleanroommc.modularui.widgets.TextWidget;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;
import com.google.common.collect.ImmutableList;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;
import com.gtnewhorizons.modularui.api.screen.ModularWindow;
import com.gtnewhorizons.modularui.api.screen.UIBuildContext;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import goodgenerator.items.GGMaterial;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.IIconContainer;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatchInput;
import gregtech.api.metatileentity.implementations.MTEHatchInputBus;
import gregtech.api.metatileentity.implementations.MTEHatchMultiInput;
import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.HatchElementBuilder;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.shutdown.ShutDownReasonRegistry;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gregtech.common.tileentities.machines.IRecipeProcessingAwareHatch;
import gregtech.common.tileentities.machines.MTEHatchCraftingInputME;
import gregtech.common.tileentities.machines.MTEHatchInputME;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import tectech.thing.block.BlockQuantumGlass;

@SkipGenerateDescription
public class TST_StrangeMatterAggregator extends ModularizedMachineSupportAllModuleBase<TST_StrangeMatterAggregator> {

    // #tr name
    // # Strange Matter Aggregator
    // #zh_CN 奇异物质聚合器
    public static final String MACHINE_ID = "StrangeMatterAggregator";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends DysonSphereMachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final int structureLoopBuildingLimit = integer(
            "structureLoopBuildingLimit",
            1,
            1,
            64,
            "Extra hologram projector stack limit | 自动搭建投影器堆叠额外限制");

        public final long baseEUt = longValue(
            "baseEUt",
            RECIPE_MAX * 256L,
            1,
            Long.MAX_VALUE,
            "Base power | 基础功耗 (EU/t)");
        public final int baseInput = integer("baseInput", 256, 1, Integer.MAX_VALUE, "Base antimatter input | 基础反物质用量");

        public final RingTier tier1 = new RingTier(1, 120 * 20, 24, 1d);
        public final RingTier tier2 = new RingTier(2, 40 * 20, 144, 0.99d);
        public final RingTier tier3 = new RingTier(3, 10 * 20, 384, 0.9d);

        public final Maintenance spaceTime = new Maintenance("spaceTime", "SpaceTime | 时空", 576, 1000, 256, 144);
        public final Maintenance universium = new Maintenance("universium", "Universium | 宇宙素", 96, 50, 1024, 144);
        public final Maintenance starMatter = new Maintenance(
            "starMatter",
            "Magnetohydrodynamically Constrained Star Matter | 磁流体约束恒星物质",
            16,
            1,
            16384,
            144);

        public RingTier ring(int tier) {
            return switch (tier) {
                case 2 -> tier2;
                case 3 -> tier3;
                default -> tier1;
            };
        }

        public Maintenance maintenance(int tier) {
            return switch (tier) {
                case 2 -> universium;
                case 3 -> starMatter;
                default -> spaceTime;
            };
        }

        public final class RingTier {

            public final int oscillatorTicks;
            public final int maxConsecutivePoints;
            public final double auxiliaryRate;

            private RingTier(int tier, int duration, int points, double rate) {
                section("T" + tier + " rings | T" + tier + " 环");
                String key = "tier" + tier;
                // The constraintor multiplies the base duration by its tier (1 to 3).
                oscillatorTicks = ticks(
                    key + "OscillatorTicks",
                    duration,
                    1,
                    Integer.MAX_VALUE / 3,
                    "Oscillator base duration | 时空振荡器基础耗时");
                maxConsecutivePoints = integer(
                    key + "MaxConsecutivePoints",
                    points,
                    0,
                    Integer.MAX_VALUE,
                    "Merger consecutive point limit | 时空归并器连续运行点数上限");
                auxiliaryRate = positiveDecimal(
                    key + "AuxiliaryRate",
                    rate,
                    "Constraintor auxiliary material consumption | 时空约束器辅助材料消耗倍率");
            }
        }

        public final class Maintenance {

            public final int fluidAmount;
            public final int plasmaMultiplier;
            public final int rodsPerConstrainer;
            public final int byproductAmount;

            private Maintenance(String key, String name, int fluid, int plasma, int rods, int byproduct) {
                section(name);
                fluidAmount = integer(
                    key + "MaintenanceFluid",
                    fluid,
                    1,
                    Integer.MAX_VALUE,
                    "Base maintenance fluid | 基础维护流体用量 (L)");
                plasmaMultiplier = integer(
                    key + "PlasmaMultiplier",
                    plasma,
                    1,
                    Integer.MAX_VALUE / baseInput,
                    "Hydrogen plasma per antimatter | 每份反物质需要的氢等离子体 (L)");
                rodsPerConstrainer = integer(
                    key + "RodsPerConstrainer",
                    rods,
                    1,
                    Integer.MAX_VALUE,
                    "Base rods per annihilation constrainer | 每个湮灭约束器的基础燃料棒产量");
                byproductAmount = integer(
                    key + "ByproductAmount",
                    byproduct,
                    1,
                    Integer.MAX_VALUE,
                    "Base amount per byproduct | 每种副产物的基础产量 (L)");
            }

            public int basePlasma() {
                return baseInput * plasmaMultiplier;
            }
        }

        @Override
        protected boolean isCraftingEnabled(MachineConfig machines) {
            return super.isCraftingEnabled(machines) && machines.controllers.enabled;
        }
    }

    public enum Message implements MachineMessage {

        // #tr
        // # SpaceTime Oscillator {\RED}Tier
        // #zh_CN 时空振荡器{\RED}等级
        INFO_OSCILLATOR_TIER,

        // #tr
        // # SpaceTime Oscillator {\BLUE}Rings
        // #zh_CN 时空振荡器{\BLUE}环数
        INFO_OSCILLATOR_PIECE,

        // #tr
        // # SpaceTime Constraintor {\RED}Tier
        // #zh_CN 时空约束器{\RED}等级
        INFO_CONSTRAINTOR_TIER,

        // #tr
        // # SpaceTIme Constraintor {\BLUE}Rings
        // #zh_CN 时空约束器{\BLUE}环数
        INFO_CONSTRAINTOR_PIECE,

        // #tr
        // # SpaceTime Merger {\RED}Tier
        // #zh_CN 时空归并器{\RED}等级
        INFO_MERGER_TIER,

        // #tr
        // # SpaceTime Merger {\BLUE}Rings
        // #zh_CN 时空归并器{\BLUE}环数
        INFO_MERGER_PIECE,

        // #tr
        // # {\BLUE}Total Rings
        // #zh_CN {\BLUE}总环数
        INFO_TOTAL_RINGS,

        // #tr
        // # Continuous Running Points
        // #zh_CN 连续运行点数
        INFO_CONSECUTIVE_POINT,

        // #tr
        // # Auto Building Configuration Menu
        // #zh_CN 自动搭建配置菜单
        GUI_BUILDING_TITLE,

        // #tr
        // # The machine will build the oscillator ring, constraintor ring, and merger ring in a set number of cycles.
        // #zh_CN 机器将按照设定数量的振荡器环, 约束器环, 归并器环依次循环搭建.
        GUI_STRUCTURE_DESCRIPTION,

        // #tr
        // # Oscillator
        // #zh_CN 时空振荡器
        GUI_OSCILLATOR_PIECE_NEED,

        // #tr
        // # Constraintor
        // #zh_CN 时空约束器
        GUI_CONSTRAINTOR_PIECE_NEED,

        // #tr
        // # Merger
        // #zh_CN 时空归并器
        GUI_MERGER_PIECE_NEED,

        // #tr
        // # Running Configuration Menu
        // #zh_CN 运行配置菜单
        GUI_RUNNING_TITLE,

        // spotless:off
        // #tr
        // # Set SpaceTime Maintenance Fluid Tier: 1-Molten SpaceTime, 2-Molten Universium, 3-MagnetoConstrainedStarMatter
        // #zh_CN 设置时空维护流体等级: 1-熔融时空, 2-熔融宇宙素, 3-磁流体约束恒星物质
        GUI_RUNNING_DESCRIPTION
        // spotless:on
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public TST_StrangeMatterAggregator(int id) {
        super(id, TEXT);
        registerTooltipCredits(ID.NXER);
    }

    public TST_StrangeMatterAggregator(String aName) {
        super(aName, TEXT);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_StrangeMatterAggregator(this.mName);
    }
    // endregion

    // region Structure
    protected static final int horizontalOffSet_main = 8;
    protected static final int verticalOffSet_main = 8;
    protected static final int depthOffSet_main = 0;
    protected static final int horizontalOffSet_ring = 17;
    protected static final int verticalOffSet_ring = 17;
    protected static final int depthOffSet_ring_first = -4;
    protected static final int depthOffSet_ring_distance = 16;
    protected static final String STRUCTURE_PIECE_MAIN = "main";
    protected static final String STRUCTURE_PIECE_RING_O = "ringOscillator";
    protected static final String STRUCTURE_PIECE_RING_C = "ringConstraintor";
    protected static final String STRUCTURE_PIECE_RING_M = "ringMerger";
    protected static final String STRUCTURE_PIECE_END = "end";
    protected static IStructureDefinition<TST_StrangeMatterAggregator> STRUCTURE_DEFINITION = null;

    protected String[] buildingRingPieceArray = new String[] { STRUCTURE_PIECE_RING_O, STRUCTURE_PIECE_RING_C,
        STRUCTURE_PIECE_RING_M };

    // spotless:off
    protected static final String[][] shapeMain = new String[][]{
        {"                 ","                 ","       CCC       ","                 "},
        {"                 ","       BBB       ","     CCAAACC     ","       BBB       "},
        {"                 ","     BBBFBBB     ","    CAACCCAAC    ","     BBGGGBB     "},
        {"                 ","    BBBBBBBBB    ","   CACCCCCCCAC   ","    BGG   GGB    "},
        {"       BBB       ","   BBBBBBBBBBB   ","  CACCCCFCCCCAC  ","   BG       GB   "},
        {"       BJB       ","  BBBFBBBBBFBBB  "," CACCFCCCCCFCCAC ","  BG         GB  "},
        {"      BBBBB      ","  BBBBBBBBBBBBB  "," CACCCCCCCCCCCAC ","  BG         GB  "},
        {"    BBBHHHBBB    "," BBBBBBBBBBBBBBB ","CACCCCCCCCCCCCCAC"," BG    D D    GB "},
        {"    BIBH~HBKB    "," BFBBBBBBBBBBBFB ","CACCFCCCCCCCFCCAC"," BG     E     GB "},
        {"    BBBHHHBBB    "," BBBBBBBBBBBBBBB ","CACCCCCCCCCCCCCAC"," BG    D D    GB "},
        {"      BBBBB      ","  BBBBBBBBBBBBB  "," CACCCCCCCCCCCAC ","  BG         GB  "},
        {"       BJB       ","  BBBFBBBBBFBBB  "," CACCFCCCCCFCCAC ","  BG         GB  "},
        {"       BBB       ","   BBBBBBBBBBB   ","  CACCCCFCCCCAC  ","   BG       GB   "},
        {"                 ","    BBBBBBBBB    ","   CACCCCCCCAC   ","    BGG   GGB    "},
        {"                 ","     BBBFBBB     ","    CAACCCAAC    ","     BBGGGBB     "},
        {"                 ","       BBB       ","     CCAAACC     ","       BBB       "},
        {"                 ","                 ","       CCC       ","                 "}
    };

    protected static final String[][] shapeRing_SpaceTimeOscillator = new String[][]{
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","               AAAAA               ","               AAAAA               ","               AAAAA               ","                                   ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","               BBBBB               ","            AAAAAAAAAAA            ","            AAAAAAAAAAA            ","            AAAAAAAAAAA            ","               BBBBB               ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","            BBB     BBB            ","          AAAAACCCCCAAAAA          ","          AAAAACCCCCAAAAA          ","          AAAAACCCCCAAAAA          ","            BBB     BBB            ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","          BB           BB          ","        AAAACCC     CCCAAAA        ","        AAAACCC     CCCAAAA        ","        AAAACCC     CCCAAAA        ","          BB           BB          ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","        BB               BB        ","       AAACC           CCAAA       ","       AAACC           CCAAA       ","       AAACC           CCAAA       ","        BB               BB        ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","       B                   B       ","      AACC       A       CCAA      ","      AACC      ADA      CCAA      ","      AACC       A       CCAA      ","       B                   B       ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","      B         BBB         B      ","     AAC       BFAFB       CAA     ","     AAC       BAAAB       CAA     ","     AAC       BFAFB       CAA     ","      B         BBB         B      ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                BBB                ","              BBCCCBB              ","     B        BCCCCCB        B     ","    AAC      BCCAAACCB      CAA    ","    AAC      BCCACACCB      CAA    ","    AAC      BCCAAACCB      CAA    ","     B        BCCCCCB        B     ","              BBCCCBB              ","                BBB                ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                BBB                ","              BB   BB              ","             B       B             ","    B        B       B        B    ","   AAC      B   AAA   B      CAA   ","   AAC      B   ACA   B      CAA   ","   AAC      B   AAA   B      CAA   ","    B        B       B        B    ","             B       B             ","              BB   BB              ","                BBB                ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","    B           XXX           B    ","   AAC         XDEDX         CAA   ","   AAC         XEEEX         CAA   ","   AAC         XDEDX         CAA   ","    B           XXX           B    ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","   B                           B   ","  AAC                         CAA  ","  AAC                         CAA  ","  AAC                         CAA  ","   B                           B   ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","   B            GGG            B   ","  AAC           GGG           CAA  ","  AAC           GGG           CAA  ","  AAC           GGG           CAA  ","   B            GGG            B   ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                "},
        {"              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","  B           GG   GG           B  "," AAC    B     GG   GG     B    CAA "," AAC    B     GG   GG     B    CAA "," AAC    B     GG   GG     B    CAA ","  B           GG   GG           B  ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              "},
        {"             G       G             ","             G       G             ","             G       G             ","             G       G             ","             G       G             ","        B    G       G    B        ","  B     B    G       G    B     B  "," AAC   B     G       G     B   CAA "," AAC   B     G       G     B   CAA "," AAC   B     G       G     B   CAA ","  B     B    G       G    B     B  ","        B    G       G    B        ","             G       G             ","             G       G             ","             G       G             ","             G       G             "},
        {"            G         G            ","            G         G            ","            G         G            ","            G         G            ","        B   G         G   B        ","       B    G         G    B       ","  B    B    G         G    B    B  "," AAC   C    G         G    C   CAA "," AAC   C    G         G    C   CAA "," AAC   C    G         G    C   CAA ","  B    B    G         G    B    B  ","       B    G         G    B       ","        B   G         G   B        ","            G         G            ","            G         G            ","            G         G            "},
        {"            G         G            ","            G         G            ","            G         G            ","            G         G            ","        B   G         G   B        ","       B    G         G    B       "," B     C    G         G    C     B ","AAC   BC X  G         G  X CB   CAA","AAC   BC X  G         G  X CB   CAA","AAC   BC X  G         G  X CB   CAA"," B     C    G         G    C     B ","       B    G         G    B       ","        B   G         G   B        ","            G         G            ","            G         G            ","            G         G            "},
        {"           G           G           ","           G    D D    G           ","           G           G           ","        B  G    D D    G  B        ","       B   G           G   B       ","       C   G    D D    G   C       "," B    BC X G           G X CB    B ","AAC   FAAD G    D D    G DAAF   CAA","AAC  AAAAE G           G EAAAA  CAA","AAC   FAAD G    D D    G DAAF   CAA"," B    BC X G           G X CB    B ","       C   G    D D    G   C       ","       B   G           G   B       ","        B  G    D D    G  B        ","           G           G           ","           G    D D    G           "},
        {"           G     E     G           ","           G     E     G           ","           G     E     G           ","        B  G     E     G  B        ","       B   G     E     G   B       ","       C   G     E     G   C       "," B    BC X G     E     G X CB    B ","AAC  AAAAE G     E     G EAAAA  CAA","AAC  DACCE G     E     G ECCAD  CAA","AAC  AAAAE G     E     G EAAAA  CAA"," B    BC X G     E     G X CB    B ","       C   G     E     G   C       ","       B   G     E     G   B       ","        B  G     E     G  B        ","           G     E     G           ","           G     E     G           "},
        {"           G           G           ","           G    D D    G           ","           G           G           ","        B  G    D D    G  B        ","       B   G           G   B       ","       C   G    D D    G   C       "," B    BC X G           G X CB    B ","AAC   FAAD G    D D    G DAAF   CAA","AAC  AAAAE G           G EAAAA  CAA","AAC   FAAD G    D D    G DAAF   CAA"," B    BC X G           G X CB    B ","       C   G    D D    G   C       ","       B   G           G   B       ","        B  G    D D    G  B        ","           G           G           ","           G    D D    G           "},
        {"            G         G            ","            G         G            ","            G         G            ","            G         G            ","        B   G         G   B        ","       B    G         G    B       "," B     C    G         G    C     B ","AAC   BC X  G         G  X CB   CAA","AAC   BC X  G         G  X CB   CAA","AAC   BC X  G         G  X CB   CAA"," B     C    G         G    C     B ","       B    G         G    B       ","        B   G         G   B        ","            G         G            ","            G         G            ","            G         G            "},
        {"            G         G            ","            G         G            ","            G         G            ","            G         G            ","        B   G         G   B        ","       B    G         G    B       ","  B    B    G         G    B    B  "," AAC   C    G         G    C   CAA "," AAC   C    G         G    C   CAA "," AAC   C    G         G    C   CAA ","  B    B    G         G    B    B  ","       B    G         G    B       ","        B   G         G   B        ","            G         G            ","            G         G            ","            G         G            "},
        {"             G       G             ","             G       G             ","             G       G             ","             G       G             ","             G       G             ","        B    G       G    B        ","  B     B    G       G    B     B  "," AAC   B     G       G     B   CAA "," AAC   B     G       G     B   CAA "," AAC   B     G       G     B   CAA ","  B     B    G       G    B     B  ","        B    G       G    B        ","             G       G             ","             G       G             ","             G       G             ","             G       G             "},
        {"              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","  B           GG   GG           B  "," AAC    B     GG   GG     B    CAA "," AAC    B     GG   GG     B    CAA "," AAC    B     GG   GG     B    CAA ","  B           GG   GG           B  ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              "},
        {"                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","   B            GGG            B   ","  AAC           GGG           CAA  ","  AAC           GGG           CAA  ","  AAC           GGG           CAA  ","   B            GGG            B   ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","   B                           B   ","  AAC                         CAA  ","  AAC                         CAA  ","  AAC                         CAA  ","   B                           B   ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","    B           XXX           B    ","   AAC         XDEDX         CAA   ","   AAC         XEEEX         CAA   ","   AAC         XDEDX         CAA   ","    B           XXX           B    ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                BBB                ","              BB   BB              ","             B       B             ","    B        B       B        B    ","   AAC      B   AAA   B      CAA   ","   AAC      B   ACA   B      CAA   ","   AAC      B   AAA   B      CAA   ","    B        B       B        B    ","             B       B             ","              BB   BB              ","                BBB                ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                BBB                ","              BBCCCBB              ","     B        BCCCCCB        B     ","    AAC      BCCAAACCB      CAA    ","    AAC      BCCACACCB      CAA    ","    AAC      BCCAAACCB      CAA    ","     B        BCCCCCB        B     ","              BBCCCBB              ","                BBB                ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","      B         BBB         B      ","     AAC       BFAFB       CAA     ","     AAC       BAAAB       CAA     ","     AAC       BFAFB       CAA     ","      B         BBB         B      ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","       B                   B       ","      AACC       A       CCAA      ","      AACC      ADA      CCAA      ","      AACC       A       CCAA      ","       B                   B       ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","        BB               BB        ","       AAACC           CCAAA       ","       AAACC           CCAAA       ","       AAACC           CCAAA       ","        BB               BB        ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","          BB           BB          ","        AAAACCC     CCCAAAA        ","        AAAACCC     CCCAAAA        ","        AAAACCC     CCCAAAA        ","          BB           BB          ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","            BBB     BBB            ","          AAAAACCCCCAAAAA          ","          AAAAACCCCCAAAAA          ","          AAAAACCCCCAAAAA          ","            BBB     BBB            ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","               BBBBB               ","            AAAAAAAAAAA            ","            AAAAAAAAAAA            ","            AAAAAAAAAAA            ","               BBBBB               ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","               AAAAA               ","               AAAAA               ","               AAAAA               ","                                   ","                                   ","                                   ","                                   ","                                   ","                                   "}
    };

    protected static final String[][] shapeRing_SpaceTimeConstraintor = new String[][]{
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","               AAAAA               ","               AAAAA               ","               AAAAA               ","                                   ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","               BBBBB               ","            AAAAAAAAAAA            ","            AAAAAAAAAAA            ","            AAAAAAAAAAA            ","               BBBBB               ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","            BBB     BBB            ","          AAAAACCCCCAAAAA          ","          AAAAACCCCCAAAAA          ","          AAAAACCCCCAAAAA          ","            BBB     BBB            ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","          BB           BB          ","        AAAACCC     CCCAAAA        ","        AAAACCC     CCCAAAA        ","        AAAACCC     CCCAAAA        ","          BB           BB          ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","        BB               BB        ","       AAACC           CCAAA       ","       AAACC           CCAAA       ","       AAACC           CCAAA       ","        BB               BB        ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","       B                   B       ","      AACC       A       CCAA      ","      AACC      ADA      CCAA      ","      AACC       A       CCAA      ","       B                   B       ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","      B         BBB         B      ","     AAC       BFAFB       CAA     ","     AAC       BAAAB       CAA     ","     AAC       BFAFB       CAA     ","      B         BBB         B      ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                BBB                ","              BBCCCBB              ","     B        BCCCCCB        B     ","    AAC      BCCAAACCB      CAA    ","    AAC      BCCACACCB      CAA    ","    AAC      BCCAAACCB      CAA    ","     B        BCCCCCB        B     ","              BBCCCBB              ","                BBB                ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                BBB                ","              BB   BB              ","             B       B             ","    B        B       B        B    ","   AAC      B   AAA   B      CAA   ","   AAC      B   ACA   B      CAA   ","   AAC      B   AAA   B      CAA   ","    B        B       B        B    ","             B       B             ","              BB   BB              ","                BBB                ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","    B           YYY           B    ","   AAC         YDEDY         CAA   ","   AAC         YEEEY         CAA   ","   AAC         YDEDY         CAA   ","    B           YYY           B    ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","   B                           B   ","  AAC                         CAA  ","  AAC                         CAA  ","  AAC                         CAA  ","   B                           B   ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","   B            GGG            B   ","  AAC           GGG           CAA  ","  AAC           GGG           CAA  ","  AAC           GGG           CAA  ","   B            GGG            B   ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                "},
        {"              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","  B           GG   GG           B  "," AAC    B     GG   GG     B    CAA "," AAC    B     GG   GG     B    CAA "," AAC    B     GG   GG     B    CAA ","  B           GG   GG           B  ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              "},
        {"             G       G             ","             G       G             ","             G       G             ","             G       G             ","             G       G             ","        B    G       G    B        ","  B     B    G       G    B     B  "," AAC   B     G       G     B   CAA "," AAC   B     G       G     B   CAA "," AAC   B     G       G     B   CAA ","  B     B    G       G    B     B  ","        B    G       G    B        ","             G       G             ","             G       G             ","             G       G             ","             G       G             "},
        {"            G         G            ","            G         G            ","            G         G            ","            G         G            ","        B   G         G   B        ","       B    G         G    B       ","  B    B    G         G    B    B  "," AAC   C    G         G    C   CAA "," AAC   C    G         G    C   CAA "," AAC   C    G         G    C   CAA ","  B    B    G         G    B    B  ","       B    G         G    B       ","        B   G         G   B        ","            G         G            ","            G         G            ","            G         G            "},
        {"            G         G            ","            G         G            ","            G         G            ","            G         G            ","        B   G         G   B        ","       B    G         G    B       "," B     C    G         G    C     B ","AAC   BC Y  G         G  Y CB   CAA","AAC   BC Y  G         G  Y CB   CAA","AAC   BC Y  G         G  Y CB   CAA"," B     C    G         G    C     B ","       B    G         G    B       ","        B   G         G   B        ","            G         G            ","            G         G            ","            G         G            "},
        {"           G           G           ","           G    D D    G           ","           G           G           ","        B  G    D D    G  B        ","       B   G           G   B       ","       C   G    D D    G   C       "," B    BC Y G           G Y CB    B ","AAC   FAAD G    D D    G DAAF   CAA","AAC  AAAAE G           G EAAAA  CAA","AAC   FAAD G    D D    G DAAF   CAA"," B    BC Y G           G Y CB    B ","       C   G    D D    G   C       ","       B   G           G   B       ","        B  G    D D    G  B        ","           G           G           ","           G    D D    G           "},
        {"           G     E     G           ","           G     E     G           ","           G     E     G           ","        B  G     E     G  B        ","       B   G     E     G   B       ","       C   G     E     G   C       "," B    BC Y G     E     G Y CB    B ","AAC  AAAAE G     E     G EAAAA  CAA","AAC  DACCE G     E     G ECCAD  CAA","AAC  AAAAE G     E     G EAAAA  CAA"," B    BC Y G     E     G Y CB    B ","       C   G     E     G   C       ","       B   G     E     G   B       ","        B  G     E     G  B        ","           G     E     G           ","           G     E     G           "},
        {"           G           G           ","           G    D D    G           ","           G           G           ","        B  G    D D    G  B        ","       B   G           G   B       ","       C   G    D D    G   C       "," B    BC Y G           G Y CB    B ","AAC   FAAD G    D D    G DAAF   CAA","AAC  AAAAE G           G EAAAA  CAA","AAC   FAAD G    D D    G DAAF   CAA"," B    BC Y G           G Y CB    B ","       C   G    D D    G   C       ","       B   G           G   B       ","        B  G    D D    G  B        ","           G           G           ","           G    D D    G           "},
        {"            G         G            ","            G         G            ","            G         G            ","            G         G            ","        B   G         G   B        ","       B    G         G    B       "," B     C    G         G    C     B ","AAC   BC Y  G         G  Y CB   CAA","AAC   BC Y  G         G  Y CB   CAA","AAC   BC Y  G         G  Y CB   CAA"," B     C    G         G    C     B ","       B    G         G    B       ","        B   G         G   B        ","            G         G            ","            G         G            ","            G         G            "},
        {"            G         G            ","            G         G            ","            G         G            ","            G         G            ","        B   G         G   B        ","       B    G         G    B       ","  B    B    G         G    B    B  "," AAC   C    G         G    C   CAA "," AAC   C    G         G    C   CAA "," AAC   C    G         G    C   CAA ","  B    B    G         G    B    B  ","       B    G         G    B       ","        B   G         G   B        ","            G         G            ","            G         G            ","            G         G            "},
        {"             G       G             ","             G       G             ","             G       G             ","             G       G             ","             G       G             ","        B    G       G    B        ","  B     B    G       G    B     B  "," AAC   B     G       G     B   CAA "," AAC   B     G       G     B   CAA "," AAC   B     G       G     B   CAA ","  B     B    G       G    B     B  ","        B    G       G    B        ","             G       G             ","             G       G             ","             G       G             ","             G       G             "},
        {"              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","  B           GG   GG           B  "," AAC    B     GG   GG     B    CAA "," AAC    B     GG   GG     B    CAA "," AAC    B     GG   GG     B    CAA ","  B           GG   GG           B  ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              "},
        {"                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","   B            GGG            B   ","  AAC           GGG           CAA  ","  AAC           GGG           CAA  ","  AAC           GGG           CAA  ","   B            GGG            B   ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","   B                           B   ","  AAC                         CAA  ","  AAC                         CAA  ","  AAC                         CAA  ","   B                           B   ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","    B           YYY           B    ","   AAC         YDEDY         CAA   ","   AAC         YEEEY         CAA   ","   AAC         YDEDY         CAA   ","    B           YYY           B    ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                BBB                ","              BB   BB              ","             B       B             ","    B        B       B        B    ","   AAC      B   AAA   B      CAA   ","   AAC      B   ACA   B      CAA   ","   AAC      B   AAA   B      CAA   ","    B        B       B        B    ","             B       B             ","              BB   BB              ","                BBB                ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                BBB                ","              BBCCCBB              ","     B        BCCCCCB        B     ","    AAC      BCCAAACCB      CAA    ","    AAC      BCCACACCB      CAA    ","    AAC      BCCAAACCB      CAA    ","     B        BCCCCCB        B     ","              BBCCCBB              ","                BBB                ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","      B         BBB         B      ","     AAC       BFAFB       CAA     ","     AAC       BAAAB       CAA     ","     AAC       BFAFB       CAA     ","      B         BBB         B      ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","       B                   B       ","      AACC       A       CCAA      ","      AACC      ADA      CCAA      ","      AACC       A       CCAA      ","       B                   B       ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","        BB               BB        ","       AAACC           CCAAA       ","       AAACC           CCAAA       ","       AAACC           CCAAA       ","        BB               BB        ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","          BB           BB          ","        AAAACCC     CCCAAAA        ","        AAAACCC     CCCAAAA        ","        AAAACCC     CCCAAAA        ","          BB           BB          ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","            BBB     BBB            ","          AAAAACCCCCAAAAA          ","          AAAAACCCCCAAAAA          ","          AAAAACCCCCAAAAA          ","            BBB     BBB            ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","               BBBBB               ","            AAAAAAAAAAA            ","            AAAAAAAAAAA            ","            AAAAAAAAAAA            ","               BBBBB               ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","               AAAAA               ","               AAAAA               ","               AAAAA               ","                                   ","                                   ","                                   ","                                   ","                                   ","                                   "}
    };

    protected static final String[][] shapeRing_SpaceTimeMerger = new String[][]{
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","               AAAAA               ","               AAAAA               ","               AAAAA               ","                                   ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","               BBBBB               ","            AAAAAAAAAAA            ","            AAAAAAAAAAA            ","            AAAAAAAAAAA            ","               BBBBB               ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","            BBB     BBB            ","          AAAAACCCCCAAAAA          ","          AAAAACCCCCAAAAA          ","          AAAAACCCCCAAAAA          ","            BBB     BBB            ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","          BB           BB          ","        AAAACCC     CCCAAAA        ","        AAAACCC     CCCAAAA        ","        AAAACCC     CCCAAAA        ","          BB           BB          ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","        BB               BB        ","       AAACC           CCAAA       ","       AAACC           CCAAA       ","       AAACC           CCAAA       ","        BB               BB        ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","       B                   B       ","      AACC       A       CCAA      ","      AACC      ADA      CCAA      ","      AACC       A       CCAA      ","       B                   B       ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","      B         BBB         B      ","     AAC       BFAFB       CAA     ","     AAC       BAAAB       CAA     ","     AAC       BFAFB       CAA     ","      B         BBB         B      ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                BBB                ","              BBCCCBB              ","     B        BCCCCCB        B     ","    AAC      BCCAAACCB      CAA    ","    AAC      BCCACACCB      CAA    ","    AAC      BCCAAACCB      CAA    ","     B        BCCCCCB        B     ","              BBCCCBB              ","                BBB                ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                BBB                ","              BB   BB              ","             B       B             ","    B        B       B        B    ","   AAC      B   AAA   B      CAA   ","   AAC      B   ACA   B      CAA   ","   AAC      B   AAA   B      CAA   ","    B        B       B        B    ","             B       B             ","              BB   BB              ","                BBB                ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","    B           ZZZ           B    ","   AAC         ZDEDZ         CAA   ","   AAC         ZEEEZ         CAA   ","   AAC         ZDEDZ         CAA   ","    B           ZZZ           B    ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","   B                           B   ","  AAC                         CAA  ","  AAC                         CAA  ","  AAC                         CAA  ","   B                           B   ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","   B            GGG            B   ","  AAC           GGG           CAA  ","  AAC           GGG           CAA  ","  AAC           GGG           CAA  ","   B            GGG            B   ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                "},
        {"              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","  B           GG   GG           B  "," AAC    B     GG   GG     B    CAA "," AAC    B     GG   GG     B    CAA "," AAC    B     GG   GG     B    CAA ","  B           GG   GG           B  ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              "},
        {"             G       G             ","             G       G             ","             G       G             ","             G       G             ","             G       G             ","        B    G       G    B        ","  B     B    G       G    B     B  "," AAC   B     G       G     B   CAA "," AAC   B     G       G     B   CAA "," AAC   B     G       G     B   CAA ","  B     B    G       G    B     B  ","        B    G       G    B        ","             G       G             ","             G       G             ","             G       G             ","             G       G             "},
        {"            G         G            ","            G         G            ","            G         G            ","            G         G            ","        B   G         G   B        ","       B    G         G    B       ","  B    B    G         G    B    B  "," AAC   C    G         G    C   CAA "," AAC   C    G         G    C   CAA "," AAC   C    G         G    C   CAA ","  B    B    G         G    B    B  ","       B    G         G    B       ","        B   G         G   B        ","            G         G            ","            G         G            ","            G         G            "},
        {"            G         G            ","            G         G            ","            G         G            ","            G         G            ","        B   G         G   B        ","       B    G         G    B       "," B     C    G         G    C     B ","AAC   BC Z  G         G  Z CB   CAA","AAC   BC Z  G         G  Z CB   CAA","AAC   BC Z  G         G  Z CB   CAA"," B     C    G         G    C     B ","       B    G         G    B       ","        B   G         G   B        ","            G         G            ","            G         G            ","            G         G            "},
        {"           G           G           ","           G    D D    G           ","           G           G           ","        B  G    D D    G  B        ","       B   G           G   B       ","       C   G    D D    G   C       "," B    BC Z G           G Z CB    B ","AAC   FAAD G    D D    G DAAF   CAA","AAC  AAAAE G           G EAAAA  CAA","AAC   FAAD G    D D    G DAAF   CAA"," B    BC Z G           G Z CB    B ","       C   G    D D    G   C       ","       B   G           G   B       ","        B  G    D D    G  B        ","           G           G           ","           G    D D    G           "},
        {"           G     E     G           ","           G     E     G           ","           G     E     G           ","        B  G     E     G  B        ","       B   G     E     G   B       ","       C   G     E     G   C       "," B    BC Z G     E     G Z CB    B ","AAC  AAAAE G     E     G EAAAA  CAA","AAC  DACCE G     E     G ECCAD  CAA","AAC  AAAAE G     E     G EAAAA  CAA"," B    BC Z G     E     G Z CB    B ","       C   G     E     G   C       ","       B   G     E     G   B       ","        B  G     E     G  B        ","           G     E     G           ","           G     E     G           "},
        {"           G           G           ","           G    D D    G           ","           G           G           ","        B  G    D D    G  B        ","       B   G           G   B       ","       C   G    D D    G   C       "," B    BC Z G           G Z CB    B ","AAC   FAAD G    D D    G DAAF   CAA","AAC  AAAAE G           G EAAAA  CAA","AAC   FAAD G    D D    G DAAF   CAA"," B    BC Z G           G Z CB    B ","       C   G    D D    G   C       ","       B   G           G   B       ","        B  G    D D    G  B        ","           G           G           ","           G    D D    G           "},
        {"            G         G            ","            G         G            ","            G         G            ","            G         G            ","        B   G         G   B        ","       B    G         G    B       "," B     C    G         G    C     B ","AAC   BC Z  G         G  Z CB   CAA","AAC   BC Z  G         G  Z CB   CAA","AAC   BC Z  G         G  Z CB   CAA"," B     C    G         G    C     B ","       B    G         G    B       ","        B   G         G   B        ","            G         G            ","            G         G            ","            G         G            "},
        {"            G         G            ","            G         G            ","            G         G            ","            G         G            ","        B   G         G   B        ","       B    G         G    B       ","  B    B    G         G    B    B  "," AAC   C    G         G    C   CAA "," AAC   C    G         G    C   CAA "," AAC   C    G         G    C   CAA ","  B    B    G         G    B    B  ","       B    G         G    B       ","        B   G         G   B        ","            G         G            ","            G         G            ","            G         G            "},
        {"             G       G             ","             G       G             ","             G       G             ","             G       G             ","             G       G             ","        B    G       G    B        ","  B     B    G       G    B     B  "," AAC   B     G       G     B   CAA "," AAC   B     G       G     B   CAA "," AAC   B     G       G     B   CAA ","  B     B    G       G    B     B  ","        B    G       G    B        ","             G       G             ","             G       G             ","             G       G             ","             G       G             "},
        {"              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","  B           GG   GG           B  "," AAC    B     GG   GG     B    CAA "," AAC    B     GG   GG     B    CAA "," AAC    B     GG   GG     B    CAA ","  B           GG   GG           B  ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              ","              GG   GG              "},
        {"                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","   B            GGG            B   ","  AAC           GGG           CAA  ","  AAC           GGG           CAA  ","  AAC           GGG           CAA  ","   B            GGG            B   ","                GGG                ","                GGG                ","                GGG                ","                GGG                ","                GGG                "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","   B                           B   ","  AAC                         CAA  ","  AAC                         CAA  ","  AAC                         CAA  ","   B                           B   ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","    B           ZZZ           B    ","   AAC         ZDEDZ         CAA   ","   AAC         ZEEEZ         CAA   ","   AAC         ZDEDZ         CAA   ","    B           ZZZ           B    ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                BBB                ","              BB   BB              ","             B       B             ","    B        B       B        B    ","   AAC      B   AAA   B      CAA   ","   AAC      B   ACA   B      CAA   ","   AAC      B   AAA   B      CAA   ","    B        B       B        B    ","             B       B             ","              BB   BB              ","                BBB                ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                BBB                ","              BBCCCBB              ","     B        BCCCCCB        B     ","    AAC      BCCAAACCB      CAA    ","    AAC      BCCACACCB      CAA    ","    AAC      BCCAAACCB      CAA    ","     B        BCCCCCB        B     ","              BBCCCBB              ","                BBB                ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","      B         BBB         B      ","     AAC       BFAFB       CAA     ","     AAC       BAAAB       CAA     ","     AAC       BFAFB       CAA     ","      B         BBB         B      ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","       B                   B       ","      AACC       A       CCAA      ","      AACC      ADA      CCAA      ","      AACC       A       CCAA      ","       B                   B       ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","        BB               BB        ","       AAACC           CCAAA       ","       AAACC           CCAAA       ","       AAACC           CCAAA       ","        BB               BB        ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","          BB           BB          ","        AAAACCC     CCCAAAA        ","        AAAACCC     CCCAAAA        ","        AAAACCC     CCCAAAA        ","          BB           BB          ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","            BBB     BBB            ","          AAAAACCCCCAAAAA          ","          AAAAACCCCCAAAAA          ","          AAAAACCCCCAAAAA          ","            BBB     BBB            ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","               BBBBB               ","            AAAAAAAAAAA            ","            AAAAAAAAAAA            ","            AAAAAAAAAAA            ","               BBBBB               ","                                   ","                                   ","                                   ","                                   ","                                   "},
        {"                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","                                   ","               AAAAA               ","               AAAAA               ","               AAAAA               ","                                   ","                                   ","                                   ","                                   ","                                   ","                                   "}
    };

    protected static final String[][] shapeEnd = new String[][]{
        {"                 ","                 ","       CCC       ","                 "},
        {"                 ","       BBB       ","     CCAAACC     ","       BBB       "},
        {"       GGG       ","     BBGGGBB     ","    CAACCCAAC    ","     BBBFBBB     "},
        {"     GG   GG     ","    BGG   GGB    ","   CACCCCCCCAC   ","    BBBBBBBBB    "},
        {"    G       G    ","   BG       GB   ","  CACCCCFCCCCAC  ","   BBBBBBBBBBB   "},
        {"   G         G   ","  BG         GB  "," CACCFCCCCCFCCAC ","  BBBFBBBBBFBBB  "},
        {"   G         G   ","  BG         GB  "," CACCCCCCCCCCCAC ","  BBBBBBBBBBBBB  "},
        {"  G           G  "," BG    D D    GB ","CACCCCCCCCCCCCCAC"," BBBBBBBBBBBBBBB "},
        {"  G     E     G  "," BG     E     GB ","CACCFCCCCCCCFCCAC"," BFBBBBBBBBBBBFB "},
        {"  G           G  "," BG    D D    GB ","CACCCCCCCCCCCCCAC"," BBBBBBBBBBBBBBB "},
        {"   G         G   ","  BG         GB  "," CACCCCCCCCCCCAC ","  BBBBBBBBBBBBB  "},
        {"   G         G   ","  BG         GB  "," CACCFCCCCCFCCAC ","  BBBFBBBBBFBBB  "},
        {"    G       G    ","   BG       GB   ","  CACCCCFCCCCAC  ","   BBBBBBBBBBB   "},
        {"     GG   GG     ","    BGG   GGB    ","   CACCCCCCCAC   ","    BBBBBBBBB    "},
        {"       GGG       ","     BBGGGBB     ","    CAACCCAAC    ","     BBBFBBB     "},
        {"                 ","       BBB       ","     CCAAACC     ","       BBB       "},
        {"                 ","                 ","       CCC       ","                 "}
    };
    // spotless:on

    @Override
    public IStructureDefinition<TST_StrangeMatterAggregator> getStructureDefinition() {
        if (null == STRUCTURE_DEFINITION) {
            STRUCTURE_DEFINITION = StructureDefinition.<TST_StrangeMatterAggregator>builder()
                .addShape(STRUCTURE_PIECE_MAIN, transpose(shapeMain))
                .addShape(STRUCTURE_PIECE_RING_O, transpose(shapeRing_SpaceTimeOscillator))
                .addShape(STRUCTURE_PIECE_RING_C, transpose(shapeRing_SpaceTimeConstraintor))
                .addShape(STRUCTURE_PIECE_RING_M, transpose(shapeRing_SpaceTimeMerger))
                .addShape(STRUCTURE_PIECE_END, transpose(shapeEnd))
                .addElement('A', ofBlock(sBlockCasingsBA0, 10))
                .addElement('B', ofBlock(sBlockCasingsBA0, 11))
                .addElement('C', ofBlock(sBlockCasingsBA0, 12))
                .addElement('D', ofBlock(sBlockCasingsTT, 9))
                .addElement('E', ofBlock(sBlockCasingsTT, 10))
                .addElement('F', ofBlock(sBlockCasingsTT, 14))
                .addElement('G', ofBlock(BlockQuantumGlass.INSTANCE, 0))
                .addElement(
                    'H',
                    HatchElementBuilder.<TST_StrangeMatterAggregator>builder()
                        .atLeast(OutputBus, OutputHatch, SpeedController, PowerConsumptionController)
                        .adder(TST_StrangeMatterAggregator::addToMachineList)
                        .hint(1)
                        .casingIndex(1024)
                        .buildAndChain(ofBlock(sBlockCasingsBA0, 12)))
                .addElement(
                    'I',
                    HatchElementBuilder.<TST_StrangeMatterAggregator>builder()
                        .atLeast(InputHatch)
                        .adder(TST_StrangeMatterAggregator::addSpaceTimeMaintenanceConsumablesInputHatchToMachineList)
                        .hint(3)
                        .casingIndex(1024)
                        .buildAndChain(ofBlock(sBlockCasingsBA0, 12)))
                .addElement(
                    'J',
                    HatchElementBuilder.<TST_StrangeMatterAggregator>builder()
                        .atLeast(InputBus, InputHatch)
                        .adder(TST_StrangeMatterAggregator::addToMachineList)
                        .hint(2)
                        .casingIndex(1024)
                        .buildAndChain(ofBlock(sBlockCasingsBA0, 12)))
                .addElement(
                    'K',
                    HatchElementBuilder.<TST_StrangeMatterAggregator>builder()
                        .atLeast(InputBus)
                        .adder(TST_StrangeMatterAggregator::addCoreElementInputBusToMachineList)
                        .hint(4)
                        .casingIndex(1024)
                        .buildAndChain(ofBlock(sBlockCasingsBA0, 12)))
                .addElement(
                    'X',
                    withChannel(
                        "oscillator",
                        ofBlocksTiered(
                            TST_StrangeMatterAggregator::getSpaceTimeOscillatorTier,
                            ImmutableList.of(
                                Pair.of(TstBlocks.SpaceTimeOscillator, 0),
                                Pair.of(TstBlocks.SpaceTimeOscillator, 1),
                                Pair.of(TstBlocks.SpaceTimeOscillator, 2)),
                            -1,
                            (m, t) -> m.oscillatorTier = t,
                            m -> m.oscillatorTier)))
                .addElement(
                    'Y',
                    withChannel(
                        "constraintor",
                        ofBlocksTiered(
                            TST_StrangeMatterAggregator::getSpaceTimeConstraintorTier,
                            ImmutableList.of(
                                Pair.of(TstBlocks.SpaceTimeConstraintor, 0),
                                Pair.of(TstBlocks.SpaceTimeConstraintor, 1),
                                Pair.of(TstBlocks.SpaceTimeConstraintor, 2)),
                            -1,
                            (m, t) -> m.constraintorTier = t,
                            m -> m.constraintorTier)))
                .addElement(
                    'Z',
                    withChannel(
                        "merger",
                        ofBlocksTiered(
                            TST_StrangeMatterAggregator::getSpaceTimeMergerTier,
                            ImmutableList.of(
                                Pair.of(TstBlocks.SpaceTimeMerger, 0),
                                Pair.of(TstBlocks.SpaceTimeMerger, 1),
                                Pair.of(TstBlocks.SpaceTimeMerger, 2)),
                            -1,
                            (m, t) -> m.mergerTier = t,
                            m -> m.mergerTier)))
                .build();

        }
        return STRUCTURE_DEFINITION;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        buildPiece(
            STRUCTURE_PIECE_MAIN,
            stackSize,
            hintsOnly,
            horizontalOffSet_main,
            verticalOffSet_main,
            depthOffSet_main);

        int limit = stackSize.stackSize;
        if (buildingRingPieceArray.length > 3) limit = settings().structureLoopBuildingLimit;

        int offset = 0;
        for (int i = 0; i < limit; i++) {
            for (int j = 0; j < buildingRingPieceArray.length; j++) {
                buildPiece(
                    buildingRingPieceArray[j],
                    stackSize,
                    hintsOnly,
                    horizontalOffSet_ring,
                    verticalOffSet_ring,
                    depthOffSet_ring_first - offset * depthOffSet_ring_distance);

                offset++;
            }
        }

        buildPiece(
            STRUCTURE_PIECE_END,
            stackSize,
            hintsOnly,
            horizontalOffSet_main,
            verticalOffSet_main,
            depthOffSet_ring_first - offset * depthOffSet_ring_distance);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (this.mMachine) return -1;

        int built = survivalBuildPiece(
            STRUCTURE_PIECE_MAIN,
            stackSize,
            horizontalOffSet_main,
            verticalOffSet_main,
            depthOffSet_main,
            elementBudget,
            env,
            false,
            true);

        if (built >= 0) return built;

        int limit = stackSize.stackSize;
        if (buildingRingPieceArray.length > 3) limit = settings().structureLoopBuildingLimit;

        int offset = 0;

        for (int i = 0; i < limit; i++) {
            for (int j = 0; j < buildingRingPieceArray.length; j++) {
                built = survivalBuildPiece(
                    buildingRingPieceArray[j],
                    stackSize,
                    horizontalOffSet_ring,
                    verticalOffSet_ring,
                    depthOffSet_ring_first - offset * depthOffSet_ring_distance,
                    elementBudget,
                    env,
                    false,
                    true);
                if (built >= 0) return built;
                offset++;
            }
        }

        return survivalBuildPiece(
            STRUCTURE_PIECE_END,
            stackSize,
            horizontalOffSet_main,
            verticalOffSet_main,
            depthOffSet_ring_first - depthOffSet_ring_distance * offset,
            elementBudget,
            env,
            false,
            true);

    }

    @Override
    public void checkMachine(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack, List<StructureError> errors) {
        super.checkMachine(aBaseMetaTileEntity, aStack, errors);
        lastKnownMachineState = mMachine;
        structureCheckPassed = mMachine;
    }

    @Override
    public boolean checkMachineMM(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack,
        List<StructureError> errors) {

        oscillatorTier = -1;
        oscillatorPiece = 0;
        constraintorTier = -1;
        constraintorPiece = 0;
        mergerTier = -1;
        mergerPiece = 0;
        rings = 0;

        if (!checkPiece(STRUCTURE_PIECE_MAIN, horizontalOffSet_main, verticalOffSet_main, depthOffSet_main, errors)) {
            return false;
        }

        while (true) {
            int depth = depthOffSet_ring_first - rings * depthOffSet_ring_distance;

            int tempOPieces = oscillatorPiece;
            int tempCPieces = constraintorPiece;
            int tempMPieces = mergerPiece;

            // Use a temporary error list for ring type probing at this depth.
            // Only the successful match's errors are kept; failed probe errors
            // are discarded to avoid polluting the structure check result.
            List<StructureError> probeErrors = new ArrayList<>();

            boolean isOscillator = checkRingWithTierVerification(
                STRUCTURE_PIECE_RING_O,
                horizontalOffSet_ring,
                verticalOffSet_ring,
                depth,
                RingType.OSCILLATOR,
                probeErrors);

            boolean isConstraintor = false;
            if (!isOscillator) {
                probeErrors.clear();
                isConstraintor = checkRingWithTierVerification(
                    STRUCTURE_PIECE_RING_C,
                    horizontalOffSet_ring,
                    verticalOffSet_ring,
                    depth,
                    RingType.CONSTRAINTOR,
                    probeErrors);
            }

            boolean isMerger = false;
            if (!isOscillator && !isConstraintor) {
                probeErrors.clear();
                isMerger = checkRingWithTierVerification(
                    STRUCTURE_PIECE_RING_M,
                    horizontalOffSet_ring,
                    verticalOffSet_ring,
                    depth,
                    RingType.MERGER,
                    probeErrors);
            }

            if (!isOscillator && !isConstraintor && !isMerger) {
                break;
            }

            if (isOscillator) {
                oscillatorPiece = tempOPieces + 1;
            } else if (isConstraintor) {
                constraintorPiece = tempCPieces + 1;
            } else {
                mergerPiece = tempMPieces + 1;
            }

            rings++;
        }
        // Print out all the missing ring information.
        boolean hasMissingRing = false;

        if (oscillatorPiece < 1 || oscillatorTier < 1) {
            errors.add(SimpleStructureErrors.missing_oscillator_ring);
            hasMissingRing = true;
        }
        if (constraintorPiece < 1 || constraintorTier < 1) {
            errors.add(SimpleStructureErrors.missing_constraintor_ring);
            hasMissingRing = true;
        }
        if (mergerPiece < 1 || mergerTier < 1) {
            errors.add(SimpleStructureErrors.missing_merger_ring);
            hasMissingRing = true;
        }

        if (hasMissingRing) {
            return false;
        }

        if (!checkPiece(
            STRUCTURE_PIECE_END,
            horizontalOffSet_main,
            verticalOffSet_main,
            depthOffSet_ring_first - rings * depthOffSet_ring_distance,
            errors)) {
            return false;
        }

        calculateParametersWithStructure();
        if (!wirelessMode && getMaxInputEu() < settings().baseEUt) {
            return false;
        }

        return true;
    }
    // endregion

    // region Processing Logic
    // Both arrays use maintenance fluid tier minus one.
    protected static Fluid[] SpaceTimeMaintenanceConsumablesFluids;
    protected static Fluid[][] ByproductFluids;

    protected static TST_ItemID CoreElement;
    protected static TST_ItemID AnnihilationConstrainer;
    protected static TST_ItemID AntiMatter;
    protected static TST_ItemID Tesseract;
    protected static TST_ItemID StellarFrame;
    protected static Fluid HydrogenPlasma;
    protected UUID ownerUUID;
    protected MTEHatchInput SpaceTimeMaintenanceConsumablesInputHatch;
    protected MTEHatchInputBus CoreElementInputBus;

    // Save the result of the last checkMachine operation, which will be used to restore the mMachine that was reset by
    // the framework in the onPostTick function.
    protected boolean lastKnownMachineState = false;

    // Track whether the last checkMachineMM call actually passed.
    // When false, onPostTick must NOT restore mMachine.
    protected boolean structureCheckPassed = false;

    // about structure
    protected int oscillatorPieceNeed = 1;

    protected int constraintorPieceNeed = 1;
    protected int mergerPieceNeed = 1;

    // about running
    protected int spaceTimeMaintenanceFluidTier = 1;

    // by UI settings
    /**
     * Current SpaceTime Maintenance Fluid, set by UI
     */
    protected Fluid spaceTimeMaintenanceFluidInUse;

    /**
     * Maintenance Fluid consumption amount per run
     */
    protected int maintenanceFluidConsumption = settings().spaceTime.fluidAmount;

    /**
     * Byproduct fluids output base amount set by structure and maintenance fluid tier.
     * <p>
     * Actual output amount is this * consecutivePoint
     */
    protected long byproductOutputBaseAmount = 0;

    protected int oscillatorTier = -1;
    protected int oscillatorPiece = 0;
    protected int constraintorTier = -1;
    protected int constraintorPiece = 0;
    protected int mergerTier = -1;
    protected int mergerPiece = 0;
    protected int rings = 0;
    protected boolean wirelessMode = false;

    /**
     * Maximum number of consecutive running points
     */
    protected int maxConsecutivePoint = settings().tier1.maxConsecutivePoints;

    /**
     * The auxiliary materials are like StellarConstructionFrameMaterial, Tesseract,
     */
    protected double auxiliaryMaterialConsumptionRate = settings().tier1.auxiliaryRate;

    /**
     * Basic recipe time cost
     */
    protected int recipeTime = settings().tier1.oscillatorTicks;

    /**
     * Basic EU/t of running
     */
    protected long powerConsumption = settings().baseEUt;

    /**
     * Basic amount of input materials, for example inputFactor = 256 then input 256 anti-matter and hydrogen plasma can
     * make one recipe
     */
    protected double inputFactor = settings().baseInput;

    /**
     * How many parallels one tesseract can hold.
     */
    protected int tesseractFactor = settings().spaceTime.rodsPerConstrainer;

    /**
     * How many fuel rods one Annihilation Constrainer or one Core Element can produce.
     */
    protected long constrainerFactor = settings().spaceTime.rodsPerConstrainer;

    /**
     * Fluid's multiplier of amount about inputFactor, for example inputFactor = 10, fluidConsumptionFactor = 1000 then
     * fluid amount = 10 * 1000
     */
    protected int fluidConsumptionFactor = settings().spaceTime.plasmaMultiplier;

    /**
     * Current consecutive running point
     */
    protected int consecutivePoint = 0;

    private static final Collection<ModularHatchTypes> supportedModularHatchTypes = ImmutableList
        .of(ModularHatchTypes.POWER_CONSUMPTION_CONTROLLER, ModularHatchTypes.SPEED_CONTROLLER);

    @Override
    public RecipeMap<?> getRecipeMap() {
        return GTCMRecipe.StrangeMatterAggregatorRecipeMap;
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

    public static void initStatics() {
        // spotless:off
        SpaceTimeMaintenanceConsumablesFluids = new Fluid[] {
            Materials.SpaceTime.getMolten(1).getFluid(),
            Materials.Universium.getMolten(1).getFluid(),
            Materials.MHDCSM.getMolten(1).getFluid()
        };

        ByproductFluids = new Fluid[][] {
            new Fluid[] { Materials.Infinity.getMolten(1).getFluid(), HYPOGEN.getFluid() },
            new Fluid[] { Materials.SpaceTime.getMolten(1).getFluid(), GGMaterial.shirabon.getMolten(1).getFluid() },
            new Fluid[] { Materials.Universium.getMolten(1).getFluid() }
        };

        CoreElement = TST_ItemID.create(GTCMItemList.CoreElement.get(1));
        AnnihilationConstrainer = TST_ItemID.create(GTCMItemList.AnnihilationConstrainer.get(1));
        AntiMatter = TST_ItemID.create(GTCMItemList.Antimatter.get(1));
        Tesseract = TST_ItemID.create(ItemList.Tesseract.get(1));
        StellarFrame = TST_ItemID.create(GTCMItemList.StellarConstructionFrameMaterial.get(1));

        HydrogenPlasma = Materials.Hydrogen.getPlasma(1).getFluid();
        // spotless:on
    }

    protected void calculateParametersWithStructure() {

        // set wireless mode
        wirelessMode = mEnergyHatches.isEmpty() && mExoticEnergyHatches.isEmpty();

        var cfg = settings();
        maxConsecutivePoint = cfg.ring(mergerTier).maxConsecutivePoints;
        consecutivePoint = Math.min(consecutivePoint, maxConsecutivePoint);
        auxiliaryMaterialConsumptionRate = cfg.ring(constraintorTier).auxiliaryRate;
        recipeTime = constraintorTier * cfg.ring(oscillatorTier).oscillatorTicks;
        inputFactor = 1d + (cfg.baseInput - 1) / Math.pow(oscillatorPiece, 0.5);
        powerConsumption = (long) (mergerTier * Math.pow(mergerPiece, 0.7d) * cfg.baseEUt);

        calculateParametersWithSettings();
    }

    protected void calculateParametersWithSettings() {
        if (1 > spaceTimeMaintenanceFluidTier || 3 < spaceTimeMaintenanceFluidTier) {
            spaceTimeMaintenanceFluidTier = 1;
        }

        final int tierIndex = spaceTimeMaintenanceFluidTier - 1;

        spaceTimeMaintenanceFluidInUse = SpaceTimeMaintenanceConsumablesFluids[tierIndex];
        var maintenance = settings().maintenance(spaceTimeMaintenanceFluidTier);
        maintenanceFluidConsumption = (int) Math
            .max(1d, maintenance.fluidAmount * Math.pow(oscillatorTier * oscillatorPiece, 0.8d) / constraintorPiece);

        tesseractFactor = maintenance.rodsPerConstrainer;
        constrainerFactor = (long) oscillatorTier * oscillatorPiece
            * constraintorTier
            * constraintorPiece
            * mergerTier
            * mergerPiece
            * tesseractFactor;
        fluidConsumptionFactor = maintenance.plasmaMultiplier;
        byproductOutputBaseAmount = (long) mergerPiece * maintenance.byproductAmount;
    }

    @Override
    public void onFirstTick(IGregTechTileEntity aBaseMetaTileEntity) {
        super.onFirstTick(aBaseMetaTileEntity);
        if (aBaseMetaTileEntity.isServerSide()) {
            this.ownerUUID = aBaseMetaTileEntity.getOwnerUuid();
        }
    }

    @Override
    public void onPostTick(IGregTechTileEntity aBaseMetaTileEntity, long aTick) {
        super.onPostTick(aBaseMetaTileEntity, aTick);

        if (aBaseMetaTileEntity.isServerSide()) {
            if (consecutivePoint != 0 && !aBaseMetaTileEntity.isActive()) {
                consecutivePoint = 0;
            }

            // The `super.onPostTick()` method of the framework will reset `mMachine`, and here it is restoring it.
            // Only restore if the last structure check actually passed.
            if (!mMachine && lastKnownMachineState && structureCheckPassed) {
                mMachine = true;
            }
            lastKnownMachineState = mMachine;

            if (mMachine) {
                if (!aBaseMetaTileEntity.isActive() && mMaxProgresstime > 0) {
                    aBaseMetaTileEntity.setActive(true);
                }
                if (aBaseMetaTileEntity.isActive() && mMaxProgresstime <= 0) {
                    aBaseMetaTileEntity.setActive(false);
                }
            } else {
                if (aBaseMetaTileEntity.isActive()) {
                    aBaseMetaTileEntity.setActive(false);
                }
            }

        }
    }

    private BigInteger wirelessCost() {
        // Preserve the original float rounding for ordinary recipes.
        if (powerConsumption <= Long.MAX_VALUE / recipeTime) {
            float cost = getEuModifier() * (powerConsumption * recipeTime);
            if (cost < Long.MAX_VALUE) return BigInteger.valueOf((long) cost);
        }
        return BigDecimal.valueOf(powerConsumption)
            .multiply(BigDecimal.valueOf(recipeTime))
            .multiply(BigDecimal.valueOf(getEuModifier()))
            .toBigInteger();
    }

    protected CheckRecipeResult setRunning() {
        if (wirelessMode) {
            lEUt = 0;
            BigInteger cost = wirelessCost();
            if (!addEUToGlobalEnergyMap(ownerUUID, cost.negate())) {
                return CheckRecipeResultRegistry.insufficientPower(
                    cost.min(BigInteger.valueOf(Long.MAX_VALUE))
                        .longValue());
            }
        } else {
            lEUt = -(long) (getEuModifier() * powerConsumption);
        }
        mMaxProgresstime = (int) Math.max(1, recipeTime * getSpeedBonus());
        return CheckRecipeResultRegistry.SUCCESSFUL;
    }

    @Override
    public CheckRecipeResult checkProcessingMM() {
        // try consume space-time maintenance fluid
        if (!consumeSpaceTimeMaintenanceFluid()) {
            consecutivePoint = 0;
            stopMachine(SimpleShutDownReasons.NoSpaceTimeMaintenanceFluidInput);
            return CheckRecipeResults.NoSpaceTimeMaintenanceFluidInput;
        }

        // check Core Element and Annihilation Constrainer inputs
        Pair<List<ItemStack>, List<ItemStack>> coreElementsAndAnnihilationConstrainers = getCoreElementAndAnnihilationConstrainerStacks();
        List<ItemStack> annihilationConstrainerStacks = coreElementsAndAnnihilationConstrainers.getRight();
        if (annihilationConstrainerStacks.isEmpty()) {
            return CheckRecipeResults.NoAnnihilationConstrainerInput;
        }

        // check normal inputs
        List<ItemStack> allInputItems = getStoredInputsNoSeparation();
        List<FluidStack> allInputFluids = getStoredFluidsWithDualInput();
        if (allInputItems.isEmpty() || allInputFluids.isEmpty()) {
            return CheckRecipeResultRegistry.NO_RECIPE;
        }

        // total annihilation constrainer amount
        long annihilationConstrainerAmount = 0;
        for (ItemStack i : annihilationConstrainerStacks) {
            annihilationConstrainerAmount += i.stackSize;
        }

        // total core element amount
        long coreElementAmount = 0;
        List<ItemStack> coreElementStacks = coreElementsAndAnnihilationConstrainers.getLeft();
        for (ItemStack i : coreElementStacks) {
            coreElementAmount += i.stackSize;
        }

        // iterate general fluid inputs
        List<FluidStack> hydrogenPlasma = new ArrayList<>();
        long hydrogenPlasmaAmount = 0;

        for (FluidStack f : allInputFluids) {
            if (null == f && 0 >= f.amount) continue;
            if (f.getFluid() == HydrogenPlasma) {
                hydrogenPlasma.add(f);
                hydrogenPlasmaAmount += f.amount;
            }
        }

        // check general fluid inputs
        double recipeHydrogenPlasma = inputFactor * fluidConsumptionFactor;
        if (hydrogenPlasmaAmount < recipeHydrogenPlasma) {
            return CheckRecipeResultRegistry.NO_RECIPE;
        }

        // iterate general item inputs
        List<ItemStack> antiMatters = new ArrayList<>();
        long antiMatterAmount = 0;
        List<ItemStack> stellarFrames = new ArrayList<>();
        long stellarFramesAmount = 0;
        List<ItemStack> tesseracts = new ArrayList<>();
        long tesseractAmount = 0;

        for (ItemStack i : allInputItems) {
            if (null == i || 0 >= i.stackSize) continue;
            if (AntiMatter.equalItemStack(i)) {
                antiMatters.add(i);
                antiMatterAmount += i.stackSize;
            } else if (StellarFrame.equalItemStack(i)) {
                stellarFrames.add(i);
                stellarFramesAmount += i.stackSize;
            } else if (Tesseract.equalItemStack(i)) {
                tesseracts.add(i);
                tesseractAmount += i.stackSize;
            }
        }

        // check general item inputs
        if (antiMatterAmount < inputFactor || stellarFramesAmount < 1 || tesseractAmount < 1) {
            return CheckRecipeResultRegistry.NO_RECIPE;
        }

        // how many anti matter rod can produce
        long antiMatterRodMaxOutput = annihilationConstrainerAmount * constrainerFactor;

        // output rod amount of one recipe
        long rodAmountRecipe = 1L + consecutivePoint;

        // set power and progressing time which means process succeed to start
        CheckRecipeResult setPower = setRunning();
        if (!setPower.wasSuccessful()) {
            consecutivePoint = 0;
            stopMachine(ShutDownReasonRegistry.POWER_LOSS);
            return setPower;
        }

        // now everything is ready

        // check how many recipe can do limited by annihilation constrainer amount
        // parallel limit = (constrainer * rod can produce) / recipe rod output
        double parallel = ((double) antiMatterRodMaxOutput / rodAmountRecipe);

        // check how many recipe can do limited by anti matter amount
        parallel = Math.min(parallel, antiMatterAmount / inputFactor);

        // check hydrogen plasma
        parallel = Math.min(parallel, hydrogenPlasmaAmount / recipeHydrogenPlasma);

        // check tesseract
        parallel = Math.min(parallel, tesseractAmount * tesseractFactor / auxiliaryMaterialConsumptionRate);

        // check stellar frame can do how many rods
        long rodsMax = (long) (stellarFramesAmount / auxiliaryMaterialConsumptionRate);
        long tParallel = rodsMax / rodAmountRecipe;

        // final parallel to process
        parallel = Math.min(parallel, tParallel);

        if (parallel < 1) return CheckRecipeResultRegistry.NO_RECIPE;

        // rod amount of output
        long outputRodAmount = (long) (parallel * rodAmountRecipe);

        // anti matter consumption calculated by parallel
        long consumeAntiMatter = Math.max(1, (long) (parallel * inputFactor));
        for (ItemStack i : antiMatters) {
            // if (null == i || i.stackSize <= 0) continue;
            if (i.stackSize >= consumeAntiMatter) {
                i.stackSize -= (int) consumeAntiMatter;
                break;
            } else {
                consumeAntiMatter -= i.stackSize;
                i.stackSize = 0;
            }
        }

        // annihilation constrainer consumption calculated by output amount
        long consumeAnnihilationConstrainer = (long) Math
            .max(1, Math.ceil((double) outputRodAmount / constrainerFactor));
        long annihilationConstrainerToConsume = consumeAnnihilationConstrainer;
        for (ItemStack i : annihilationConstrainerStacks) {
            // if (null == i || i.stackSize <= 0) continue;
            if (i.stackSize >= annihilationConstrainerToConsume) {
                i.stackSize -= (int) annihilationConstrainerToConsume;
                break;
            } else {
                annihilationConstrainerToConsume -= i.stackSize;
                i.stackSize = 0;
            }
        }

        // hydrogen plasma consumption calculated by parallel
        long consumeHydrogenPlasma = (long) (Math.max(1, parallel * recipeHydrogenPlasma));
        for (FluidStack f : hydrogenPlasma) {
            // if (null == f || f.amount <= 0) continue;
            if (f.amount >= consumeHydrogenPlasma) {
                f.amount -= (int) consumeHydrogenPlasma;
                break;
            } else {
                consumeHydrogenPlasma -= f.amount;
                f.amount = 0;
            }
        }

        // tesseract consumption calculated by parallel
        long consumeTesseract = (long) (Math.max(1, parallel * auxiliaryMaterialConsumptionRate / tesseractFactor));
        for (ItemStack i : tesseracts) {
            // if (null == i || i.stackSize <= 0) continue;
            if (i.stackSize >= consumeTesseract) {
                i.stackSize -= (int) consumeTesseract;
                break;
            } else {
                consumeTesseract -= i.stackSize;
                i.stackSize = 0;
            }
        }

        // stellar frame consumption calculated by output amount
        long consumeStellarFrame = (long) Math.max(1, auxiliaryMaterialConsumptionRate * outputRodAmount);
        for (ItemStack i : stellarFrames) {
            // if (null == i || i.stackSize <= 0) continue;
            if (i.stackSize >= consumeStellarFrame) {
                i.stackSize -= (int) consumeStellarFrame;
                break;
            } else {
                consumeStellarFrame -= i.stackSize;
                i.stackSize = 0;
            }
        }

        // output productions
        List<ItemStack> outputItems = new ArrayList<>();
        long byproductAmount = byproductOutputBaseAmount * consecutivePoint;

        // check Core Element
        if (coreElementAmount > 0) {
            // byproduct * 2
            byproductAmount *= 2;

            // calculate Core Element
            long toConsume = 0;
            if (coreElementAmount >= consumeAnnihilationConstrainer) {
                // all output is advanced production
                toConsume = consumeAnnihilationConstrainer;

                // output strange annihilation fuel rods
                if (outputRodAmount > Integer.MAX_VALUE) {
                    int stack = (int) (outputRodAmount / Integer.MAX_VALUE);
                    int remainder = (int) (outputRodAmount % Integer.MAX_VALUE);
                    for (int i = 0; i < stack; i++) {
                        outputItems.add(GTCMItemList.StrangeAnnihilationFuelRod.get(Integer.MAX_VALUE));
                    }
                    outputItems.add(GTCMItemList.StrangeAnnihilationFuelRod.get(remainder));
                } else {
                    outputItems.add(GTCMItemList.StrangeAnnihilationFuelRod.get((int) outputRodAmount));
                }

            } else {
                // a part of StrangeAnnihilationFuelRod, a part of AntimatterFuelRod
                long strangeRod = coreElementAmount * constrainerFactor;
                long antiMatterRod = outputRodAmount - strangeRod;

                toConsume = coreElementAmount;

                // output strange annihilation fuel rods
                if (strangeRod > Integer.MAX_VALUE) {
                    int stack = (int) (strangeRod / Integer.MAX_VALUE);
                    int remainder = (int) (strangeRod % Integer.MAX_VALUE);
                    for (int i = 0; i < stack; i++) {
                        outputItems.add(GTCMItemList.StrangeAnnihilationFuelRod.get(Integer.MAX_VALUE));
                    }
                    outputItems.add(GTCMItemList.StrangeAnnihilationFuelRod.get(remainder));
                } else {
                    outputItems.add(GTCMItemList.StrangeAnnihilationFuelRod.get((int) strangeRod));
                }

                // output anti matter fuel rods
                if (antiMatterRod > Integer.MAX_VALUE) {
                    int stack = (int) (antiMatterRod / Integer.MAX_VALUE);
                    int remainder = (int) (antiMatterRod % Integer.MAX_VALUE);
                    for (int i = 0; i < stack; i++) {
                        outputItems.add(GTCMItemList.AntimatterFuelRod.get(Integer.MAX_VALUE));
                    }
                    outputItems.add(GTCMItemList.AntimatterFuelRod.get(remainder));
                } else {
                    outputItems.add(GTCMItemList.AntimatterFuelRod.get((int) antiMatterRod));
                }

            }

            // consume Core Element items
            if (0 < toConsume) {
                for (ItemStack i : coreElementStacks) {
                    if (i.stackSize >= toConsume) {
                        i.stackSize -= (int) toConsume;
                        break;
                    } else {
                        toConsume -= i.stackSize;
                        i.stackSize = 0;
                    }
                }
            }

        } else {

            // output anti matter fuel rods
            if (outputRodAmount > Integer.MAX_VALUE) {
                int stack = (int) (outputRodAmount / Integer.MAX_VALUE);
                int remainder = (int) (outputRodAmount % Integer.MAX_VALUE);
                for (int i = 0; i < stack; i++) {
                    outputItems.add(GTCMItemList.AntimatterFuelRod.get(Integer.MAX_VALUE));
                }
                outputItems.add(GTCMItemList.AntimatterFuelRod.get(remainder));
            } else {
                outputItems.add(GTCMItemList.AntimatterFuelRod.get((int) outputRodAmount));
            }
        }

        List<FluidStack> outputFluids = new ArrayList<>();
        if (consecutivePoint > 0) {
            // output byproduct
            Fluid[] byproducts = ByproductFluids[spaceTimeMaintenanceFluidTier - 1];
            if (byproductAmount > Integer.MAX_VALUE) {
                int stack = (int) (byproductAmount / Integer.MAX_VALUE);
                int remainder = (int) (byproductAmount % Integer.MAX_VALUE);
                for (int i = 0; i < byproducts.length; i++) {
                    for (int j = 0; j < stack; j++) {
                        outputFluids.add(new FluidStack(byproducts[i], Integer.MAX_VALUE));
                    }
                    outputFluids.add(new FluidStack(byproducts[i], remainder));
                }
            } else {
                for (int i = 0; i < byproducts.length; i++) {
                    outputFluids.add(new FluidStack(byproducts[i], (int) byproductAmount));
                }
            }

        }

        // actually output
        if (!outputItems.isEmpty()) {
            mOutputItems = outputItems.toArray(new ItemStack[0]);
        }
        if (!outputFluids.isEmpty()) {
            mOutputFluids = outputFluids.toArray(new FluidStack[0]);
        }

        updateSlots();

        // handle consecutivePoint
        if (consecutivePoint < maxConsecutivePoint) {
            consecutivePoint++;
        } else {
            consecutivePoint = maxConsecutivePoint;
        }
        return CheckRecipeResultRegistry.SUCCESSFUL;
    }

    @Override
    public void updateSlots() {
        super.updateSlots();
        if (null != SpaceTimeMaintenanceConsumablesInputHatch && SpaceTimeMaintenanceConsumablesInputHatch.isValid())
            SpaceTimeMaintenanceConsumablesInputHatch.updateSlots();
        if (null != CoreElementInputBus && CoreElementInputBus.isValid()) CoreElementInputBus.updateSlots();
    }

    @Override
    public void startRecipeProcessing() {
        super.startRecipeProcessing();
        if (null != SpaceTimeMaintenanceConsumablesInputHatch && SpaceTimeMaintenanceConsumablesInputHatch.isValid()) {
            if (SpaceTimeMaintenanceConsumablesInputHatch instanceof IRecipeProcessingAwareHatch aware) {
                aware.startRecipeProcessing();
            }
        }
        if (null != CoreElementInputBus && CoreElementInputBus.isValid()) {
            if (CoreElementInputBus instanceof IRecipeProcessingAwareHatch aware) {
                aware.startRecipeProcessing();
            }
        }
    }

    @Override
    public void endRecipeProcessing() {
        super.endRecipeProcessing();
        if (null != SpaceTimeMaintenanceConsumablesInputHatch && SpaceTimeMaintenanceConsumablesInputHatch.isValid()) {
            if (SpaceTimeMaintenanceConsumablesInputHatch instanceof IRecipeProcessingAwareHatch aware) {
                setResultIfFailure(aware.endRecipeProcessing(this));
            }
        }
        if (null != CoreElementInputBus && CoreElementInputBus.isValid()) {
            if (CoreElementInputBus instanceof IRecipeProcessingAwareHatch aware) {
                setResultIfFailure(aware.endRecipeProcessing(this));
            }
        }
    }

    /**
     * Get Core Element and Annihilation Constrainer items from the Left input bus.
     *
     * @return Pair left is the List of Core Element, right is Annihilation Constrainer. If items get failed, return
     *         empty list.
     */
    protected Pair<List<ItemStack>, List<ItemStack>> getCoreElementAndAnnihilationConstrainerStacks() {
        if (null == CoreElementInputBus || !CoreElementInputBus.isValid()
            || CoreElementInputBus instanceof MTEHatchCraftingInputME)
            return Pair.of(Collections.emptyList(), Collections.emptyList());
        List<ItemStack> coreElements = new ArrayList<>();
        List<ItemStack> annihilationConstrainers = new ArrayList<>();

        IGregTechTileEntity te = CoreElementInputBus.getBaseMetaTileEntity();
        for (int i = te.getSizeInventory() - 1; i >= 0; i--) {
            ItemStack itemStack = te.getStackInSlot(i);
            if (itemStack != null && itemStack.stackSize > 0) {
                if (CoreElement.equalItemStack(itemStack)) {
                    coreElements.add(itemStack);
                } else if (AnnihilationConstrainer.equalItemStack(itemStack)) {
                    annihilationConstrainers.add(itemStack);
                }
            }
        }

        return Pair.of(
            coreElements.isEmpty() ? Collections.emptyList() : coreElements,
            annihilationConstrainers.isEmpty() ? Collections.emptyList() : annihilationConstrainers);
    }

    protected boolean consumeSpaceTimeMaintenanceFluid() {
        if (null == SpaceTimeMaintenanceConsumablesInputHatch || !SpaceTimeMaintenanceConsumablesInputHatch.isValid()) {
            return false;
        }
        if (SpaceTimeMaintenanceConsumablesInputHatch instanceof MTEHatchMultiInput m) {
            // multi fluid input hatch
            ArrayList<FluidStack> matchedFluidStacks = new ArrayList<>();
            int matchedAmount = 0;
            for (FluidStack f : m.getStoredFluid()) {
                if (f.getFluid() == spaceTimeMaintenanceFluidInUse) {
                    matchedFluidStacks.add(f);
                    matchedAmount += f.amount;
                    if (matchedAmount >= maintenanceFluidConsumption) break;
                }
            }
            if (matchedAmount >= maintenanceFluidConsumption) {
                int toConsume = maintenanceFluidConsumption;
                for (FluidStack f : matchedFluidStacks) {
                    if (f.amount >= toConsume) {
                        f.amount -= toConsume;
                        return true;
                    } else {
                        toConsume -= f.amount;
                        f.amount = 0;
                    }
                }
            }
            return false;

        } else if (SpaceTimeMaintenanceConsumablesInputHatch instanceof MTEHatchInputME me) {
            // me input hatch
            for (FluidStack f : me.getStoredFluids()) {
                if (null != f && f.getFluid() == spaceTimeMaintenanceFluidInUse) {
                    if (f.amount >= maintenanceFluidConsumption) {
                        f.amount -= maintenanceFluidConsumption;
                        return true;
                    } else {
                        return false;
                    }
                }
            }

            return false;
        } else {
            // normal input hatch
            FluidStack f = SpaceTimeMaintenanceConsumablesInputHatch.getFillableStack();
            if (null != f && f.getFluid() == spaceTimeMaintenanceFluidInUse
                && f.amount >= maintenanceFluidConsumption) {
                f.amount -= maintenanceFluidConsumption;
                return true;
            } else {
                return false;
            }
        }
    }

    @Override
    public void getWailaBody(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        super.getWailaBody(itemStack, currentTip, accessor, config);
        final NBTTagCompound tag = accessor.getNBTData();
        if (tag.getBoolean("isActive")) {
            currentTip.add(Message.INFO_CONSECUTIVE_POINT.waila(String.valueOf(tag.getInteger("consecutivePoint"))));
            currentTip.add(
                "" + EnumChatFormatting.AQUA
                    + TSTSharedLocalization.MachineInfo.CurrentPowerConsumption
                    + EnumChatFormatting.GRAY
                    + " : "
                    + EnumChatFormatting.WHITE
                    + formatNumber(tag.getLong("powerConsumption"))
                    + " EU/t");
        }
    }

    @Override
    public void getWailaNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x, int y,
        int z) {
        super.getWailaNBTData(player, tile, tag, world, x, y, z);
        final IGregTechTileEntity tileEntity = getBaseMetaTileEntity();
        if (tileEntity != null) {
            if (tileEntity.isActive()) {
                tag.setInteger("consecutivePoint", consecutivePoint);
                tag.setLong("powerConsumption", (long) (powerConsumption * getEuModifier()));
            }
        }
    }

    @Override
    public String[] getInfoData() {
        return TSTUtils.buildInfoData(super.getInfoData(), info -> {
            info.add(Message.INFO_OSCILLATOR_TIER.scan(String.valueOf(oscillatorTier)));
            info.add(Message.INFO_OSCILLATOR_PIECE.scan(String.valueOf(oscillatorPiece)));
            info.add(Message.INFO_CONSTRAINTOR_TIER.scan(String.valueOf(constraintorTier)));
            info.add(Message.INFO_CONSTRAINTOR_PIECE.scan(String.valueOf(constraintorPiece)));
            info.add(Message.INFO_MERGER_TIER.scan(String.valueOf(mergerTier)));
            info.add(Message.INFO_MERGER_PIECE.scan(String.valueOf(mergerPiece)));
            info.add(Message.INFO_TOTAL_RINGS.scan(String.valueOf(rings)));
            info.add(Message.INFO_CONSECUTIVE_POINT.scan(String.valueOf(consecutivePoint)));
        });
    }

    @Override
    public Collection<ModularHatchTypes> getSupportedModularHatchTypes() {
        return supportedModularHatchTypes;
    }

    @Override
    protected boolean canMultiplyModularHatchType() {
        return false;
    }

    private boolean checkRingWithTierVerification(String pieceName, int x, int y, int z, RingType type,
        List<StructureError> errors) {
        int savedOTier = oscillatorTier;
        int savedCTier = constraintorTier;
        int savedMTier = mergerTier;

        boolean result = checkPiece(pieceName, x, y, z, errors);
        if (!result) return false;

        boolean tierValid;
        switch (type) {
            case OSCILLATOR:
                tierValid = oscillatorTier >= 1 && oscillatorTier <= 3;
                break;
            case CONSTRAINTOR:
                tierValid = constraintorTier >= 1 && constraintorTier <= 3;
                break;
            case MERGER:
                tierValid = mergerTier >= 1 && mergerTier <= 3;
                break;
            default:
                tierValid = false;
        }

        if (!tierValid) {
            oscillatorTier = savedOTier;
            constraintorTier = savedCTier;
            mergerTier = savedMTier;
            return false;
        }

        return true;
    }

    protected void flushBuildingRingPieceArray() {
        buildingRingPieceArray = new String[oscillatorPieceNeed + constraintorPieceNeed + mergerPieceNeed];
        int p = 0;
        for (; p < oscillatorPieceNeed; p++) {
            buildingRingPieceArray[p] = STRUCTURE_PIECE_RING_O;
        }
        int oc = oscillatorPieceNeed + constraintorPieceNeed;
        for (; p < oc; p++) {
            buildingRingPieceArray[p] = STRUCTURE_PIECE_RING_C;
        }
        int ocm = oc + mergerPieceNeed;
        for (; p < ocm; p++) {
            buildingRingPieceArray[p] = STRUCTURE_PIECE_RING_M;
        }
    }

    public static Integer getSpaceTimeOscillatorTier(Block b, int m) {
        if (b != TstBlocks.SpaceTimeOscillator) return null;
        return m + 1;
    }

    public static Integer getSpaceTimeConstraintorTier(Block b, int m) {
        if (b != TstBlocks.SpaceTimeConstraintor) return null;
        return m + 1;
    }

    public static Integer getSpaceTimeMergerTier(Block b, int m) {
        if (b != TstBlocks.SpaceTimeMerger) return null;
        return m + 1;
    }

    @Override
    protected MTEMultiBlockBaseGui<?> getGui() {
        TST_StrangeMatterAggregator self = this;
        return new TST_Gui<TST_StrangeMatterAggregator>(this) {

            @Override
            public Flow createLeftPanelGapRow(ModularPanel panel, PanelSyncManager syncManager) {
                return super.createLeftPanelGapRow(panel, syncManager)
                    .child(self.createStructureConfigButton(syncManager, panel))
                    .child(self.createRunningConfigButton(syncManager, panel));
            }
        };
    }

    @Override
    public void addUIWidgets(ModularWindow.Builder builder, UIBuildContext buildContext) {
        super.addUIWidgets(builder, buildContext);
    }

    private IWidget createStructureConfigButton(PanelSyncManager syncManager, ModularPanel parent) {
        IPanelHandler panelHandler = syncManager.syncedPanel(
            "structureConfigPanel",
            true,
            (p_syncManager, syncHandler) -> createStructureConfigPanel(p_syncManager, parent));
        return new ButtonWidget<>().size(18, 18)
            .marginLeft(4)
            .overlay(GTGuiTextures.OVERLAY_BUTTON_CYCLIC)
            .onMousePressed(d -> {
                if (panelHandler.isPanelOpen()) {
                    panelHandler.closePanel();
                } else {
                    panelHandler.openPanel();
                }
                return true;
            })

            .tooltipBuilder(t -> t.addLine(IKey.dynamic(Message.GUI_BUILDING_TITLE::tr)))
            .tooltipShowUpTimer(TOOLTIP_DELAY);
    }

    private ModularPanel createStructureConfigPanel(PanelSyncManager syncManager, ModularPanel parent) {
        IntSyncValue oscillatorSyncer = new IntSyncValue(() -> oscillatorPieceNeed, val -> {
            oscillatorPieceNeed = val;
            flushBuildingRingPieceArray();
        }).allowC2S();
        syncManager.syncValue("oscillatorPieceNeedSyncer", oscillatorSyncer);

        IntSyncValue constraintorSyncer = new IntSyncValue(() -> constraintorPieceNeed, val -> {
            constraintorPieceNeed = val;
            flushBuildingRingPieceArray();
        }).allowC2S();
        syncManager.syncValue("constraintorPieceNeedSyncer", constraintorSyncer);

        IntSyncValue mergerSyncer = new IntSyncValue(() -> mergerPieceNeed, val -> {
            mergerPieceNeed = val;
            flushBuildingRingPieceArray();
        }).allowC2S();
        syncManager.syncValue("mergerPieceNeedSyncer", mergerSyncer);

        ModularPanel panel = new ModularPanel("structureConfigPanel").relative(parent)
            .leftRel(1)
            .topRel(0)
            .size(240, 80);

        // spotless:off

        panel.child(
            new TextWidget<>(IKey.dynamic(Message.GUI_STRUCTURE_DESCRIPTION::tr))
                .textAlign(Alignment.Center)
                .left(20)
                .top(10)
                .size(200, 14));

        panel.child(
            new TextWidget<>(IKey.dynamic(Message.GUI_OSCILLATOR_PIECE_NEED::tr))
                .textAlign(Alignment.Center)
                .left(0)
                .top(36)
                .size(100, 14));
        panel.child(
            new TextFieldWidget().value(oscillatorSyncer)
                .setTextAlignment(Alignment.Center)
                .numbersInt(1, 64)
                .left(30)
                .top(52)
                .size(40, 18));

        panel.child(
            new TextWidget<>(IKey.dynamic(Message.GUI_CONSTRAINTOR_PIECE_NEED::tr))
                .textAlign(Alignment.Center)
                .left(70)
                .top(36)
                .size(100, 14));
        panel.child(
            new TextFieldWidget().value(constraintorSyncer)
                .setTextAlignment(Alignment.Center)
                .numbersInt(1, 64)
                .left(100)
                .top(52)
                .size(40, 18));

        panel.child(
            new TextWidget<>(IKey.dynamic(Message.GUI_MERGER_PIECE_NEED::tr)).textAlign(Alignment.Center)
                .left(140)
                .top(36)
                .size(100, 14));
        // spotless:on
        panel.child(
            new TextFieldWidget().value(mergerSyncer)
                .setTextAlignment(Alignment.Center)
                .numbersInt(1, 64)
                .left(170)
                .top(52)
                .size(40, 18));

        return panel;
    }

    private IWidget createRunningConfigButton(PanelSyncManager syncManager, ModularPanel parent) {
        IPanelHandler panelHandler = syncManager.syncedPanel(
            "runningConfigPanel",
            true,
            (p_syncManager, syncHandler) -> createRunningConfigPanel(p_syncManager, parent));
        return new ButtonWidget<>().size(18, 18)
            .marginLeft(4)
            .overlay(GTGuiTextures.OVERLAY_BUTTON_CYCLIC)
            .onMousePressed(d -> {
                if (panelHandler.isPanelOpen()) {
                    panelHandler.closePanel();
                } else {
                    panelHandler.openPanel();
                }
                return true;
            })

            .tooltipBuilder(t -> t.addLine(IKey.dynamic(Message.GUI_RUNNING_TITLE::tr)))
            .tooltipShowUpTimer(TOOLTIP_DELAY);
    }

    private ModularPanel createRunningConfigPanel(PanelSyncManager syncManager, ModularPanel parent) {
        IntSyncValue fluidTierSyncer = new IntSyncValue(() -> spaceTimeMaintenanceFluidTier, val -> {
            spaceTimeMaintenanceFluidTier = val;
            calculateParametersWithSettings();
        }).allowC2S();
        syncManager.syncValue("fluidTierSyncer", fluidTierSyncer);

        ModularPanel panel = new ModularPanel("runningConfigPanel").relative(parent)
            .leftRel(1)
            .topRel(0)
            .size(240, 80);

        // spotless:off

        // spotless:on
        panel.child(
            new TextWidget<>(IKey.dynamic(Message.GUI_RUNNING_DESCRIPTION::tr)).textAlign(Alignment.Center)
                .left(20)
                .top(10)
                .size(200, 14));

        // Fluid tier input
        panel.child(
            new TextFieldWidget().value(fluidTierSyncer)
                .setTextAlignment(Alignment.Center)
                .numbersInt(1, 3)
                .left(100)
                .top(36)
                .size(40, 18));

        return panel;
    }

    // endregion

    // region NBT

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);

        // UI Structure
        aNBT.setInteger("oscillatorPieceNeed", oscillatorPieceNeed);
        aNBT.setInteger("constraintorPieceNeed", constraintorPieceNeed);
        aNBT.setInteger("mergerPieceNeed", mergerPieceNeed);

        // UI Running
        aNBT.setInteger("spaceTimeMaintenanceFluidTier", spaceTimeMaintenanceFluidTier);

        // Structure
        aNBT.setInteger("oscillatorTier", oscillatorTier);
        aNBT.setInteger("oscillatorPiece", oscillatorPiece);
        aNBT.setInteger("constraintorTier", constraintorTier);
        aNBT.setInteger("constraintorPiece", constraintorPiece);
        aNBT.setInteger("mergerTier", mergerTier);
        aNBT.setInteger("mergerPiece", mergerPiece);
        aNBT.setInteger("rings", rings);
        aNBT.setBoolean("wirelessMode", wirelessMode);

        // Running
        aNBT.setInteger("consecutivePoint", consecutivePoint);

    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);

        // UI Structure
        oscillatorPieceNeed = aNBT.getInteger("oscillatorPieceNeed");
        constraintorPieceNeed = aNBT.getInteger("constraintorPieceNeed");
        mergerPieceNeed = aNBT.getInteger("mergerPieceNeed");

        // UI Running
        spaceTimeMaintenanceFluidTier = aNBT.getInteger("spaceTimeMaintenanceFluidTier");

        // Structure
        oscillatorTier = aNBT.getInteger("oscillatorTier");
        oscillatorPiece = aNBT.getInteger("oscillatorPiece");
        constraintorTier = aNBT.getInteger("constraintorTier");
        constraintorPiece = aNBT.getInteger("constraintorPiece");
        mergerTier = aNBT.getInteger("mergerTier");
        mergerPiece = aNBT.getInteger("mergerPiece");
        rings = aNBT.getInteger("rings");
        wirelessMode = aNBT.getBoolean("wirelessMode");

        // Running
        consecutivePoint = aNBT.getInteger("consecutivePoint");

        flushBuildingRingPieceArray();
    }

    // endregion

    // region Textures
    protected static IIconContainer ActiveFace;
    protected static IIconContainer InactiveFace;

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister aBlockIconRegister) {
        ActiveFace = Textures.BlockIcons.custom("gtnhcommunitymod:ModularHatchOverlay/OVERLAY_ControlCore_Per_on");
        InactiveFace = Textures.BlockIcons.custom("gtnhcommunitymod:ModularHatchOverlay/OVERLAY_ControlCore_Per_off");
        super.registerIcons(aBlockIconRegister);
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity baseMetaTileEntity, ForgeDirection side, ForgeDirection facing,
        int colorIndex, boolean active, boolean redstoneLevel) {
        return TSTControllerTextures
            .getTexture(side, facing, active, Textures.BlockIcons.casingTexturePages[8][12], InactiveFace, ActiveFace);
    }

    // endregion

    // region Tooltip

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        var cfg = settings();
        return TEXT.tooltip()
            // spotless:off
            // #tr
            // # {\WHITE}Modularized Machine {\GRAY}- {\YELLOW}Strange Matter Aggregator
            // #zh_CN {\WHITE}模块化机械 {\GRAY}- {\YELLOW}奇异物质聚合器
            .addMachineType()
            // #tr
            // # Controller block for the Strange Matter Aggregator
            // #zh_CN 奇异物质聚合器的控制器方块
            .addControllerInfo()
            // #tr
            // # {\ITALIC}{\DARK_BLUE}Life is like Ephemera in the world, a drop in the sea.
            // #zh_CN {\ITALIC}{\DARK_BLUE}寄蜉蝣于天地，渺沧海之一粟。
            .addInfo(1)
            // #tr
            // # Creation of specialized space-time, efficient manipulation of strange matter.
            // #zh_CN 创建专用的时空, 高效地操作奇异物质.
            .addInfo(2)
            // #tr
            // # The machines are stacked, and each layer can be fitted with one type of Space-Time Operator Cube.
            // #zh_CN 机器是叠层结构, 每层可以安装一种时空操作器方块.
            .addInfo(3)
            // #tr
            // # Higher tier, more rings, more benefits, but also costs.
            // #zh_CN 更高等级, 更多层数, 更多收益, 同时也有代价.
            .addInfo(4)
            // #tr
            // # {\SPACE}{\SPACE}{\SPACE}{\SPACE}{\BLUE}---------------- {\GOLD}SpaceTime Oscillator {\BLUE}----------------
            // #zh_CN {\SPACE}{\SPACE}{\SPACE}{\SPACE}{\BLUE}---------------- {\GOLD}时空振荡器 {\BLUE}----------------
            .addInfo(5)
            // #tr
            // # Base run time: the higher the tier the shorter the run time
            // #zh_CN 基础运行耗时：等级越高, 耗时越短
            .addInfo(6)
            // #tr
            // # Basic materials consumption: the higher the number of rings, the lower the amount consumed
            // #zh_CN 基础原料消耗：层数越多, 消耗量越少
            .addInfo(7)
            // #tr
            // # SpaceTime maintenance fluid consumption: more rings more consumed
            // #zh_CN 时空维护流体消耗：层数越多, 消耗量越多
            .addInfo(8)
            // #tr
            // # Core element and annihilation constrainer consumption: higher tier, more rings, lower consumption rate
            // #zh_CN 核心素和湮灭约束器消耗：等级越高, 层数越多, 消耗率越低
            .addInfo(9)
            // #tr
            // # {\SPACE}{\SPACE}{\SPACE}{\SPACE}{\BLUE}---------------- {\GOLD}SpaceTime Constraintor {\BLUE}----------------
            // #zh_CN {\SPACE}{\SPACE}{\SPACE}{\SPACE}{\BLUE}---------------- {\GOLD}时空约束器 {\BLUE}----------------
            .addInfo(10)
            // #tr
            // # Consumption rate of auxiliary materials: the higher the level, the lower the consumption rate
            // #zh_CN 辅助材料消耗率：等级越高, 消耗率越低
            .addInfo(11)
            // #tr
            // # Actual running time: the higher the tier the longer the actual running time is
            // #zh_CN 实际运行耗时：等级越高, 实际运行耗时越长
            .addInfo(12)
            // #tr
            // # SpaceTime maintenance fluid consumption: the more rings you have the less you consume
            // #zh_CN 时空维护流体消耗：层数越多, 消耗量越少
            .addInfo(13)
            // #tr
            // # {\SPACE}{\SPACE}{\SPACE}{\SPACE}{\BLUE}---------------- {\GOLD}SpaceTime Merger {\BLUE}----------------
            // #zh_CN {\SPACE}{\SPACE}{\SPACE}{\SPACE}{\BLUE}---------------- {\GOLD}时空归并器 {\BLUE}----------------
            .addInfo(14)
            // #tr
            // # Maximum Continuous Running Points: The higher the tier, the higher the Continuous Running Points limit!
            // #zh_CN 最大连续运行点数：等级越高, 连续运行点数上限越高
            .addInfo(15)
            // #tr
            // # Byproduct outputs: the more rings the more outputs
            // #zh_CN 副产物产出：层数越多, 产量越大
            .addInfo(16)
            // #tr
            // # Power Consumption: higher tier, more rings, the higher the power consumption
            // #zh_CN 耗电：等级越高层数越多耗电越高
            .addInfo(17)
            // #tr
            // # {\SPACE}{\SPACE}{\SPACE}{\SPACE}{\BLUE}---------------- {\AQUA}{\BOLD}SpaceTime Maintenance Fluid {\RESET}{\BLUE}----------------
            // #zh_CN {\SPACE}{\SPACE}{\SPACE}{\SPACE}{\BLUE}---------------- {\AQUA}{\BOLD}时空维护流体 {\RESET}{\BLUE}----------------
            .addInfo(18)
            // #tr
            // # Setting the used SpaceTime maintenance fluid tier within the machine UI:
            // #zh_CN 在主机UI内设置使用的时空维护流体:
            .addInfo(19)
            // #tr
            // # {\SPACE}T1 = %sL Molten SpaceTime | T2 = %sL Molten Universium | T3 = %sL Molten Magnetohydrodynamically Constrained Star Matter
            // #zh_CN {\SPACE}T1 = %sL 熔融时空 | T2 = %sL 熔融宇宙素 | T3 = %sL 熔融磁流体约束恒星物质
            .addInfo(20, cfg.spaceTime.fluidAmount, cfg.universium.fluidAmount, cfg.starMatter.fluidAmount)
            // #tr
            // # Using Advanced SpaceTime Maintenance Fluid increases num of fuel rods can be crafted per Annihilation Constrainer and Core Element,
            // #zh_CN 使用高级时空维护流体可以提高每个湮灭约束器和核心素可以制作的燃料棒数量,
            .addInfo(21)
            // #tr
            // # {\SPACE} and reduce the consumption of fluid materials and auxiliary materials. The type of byproducts depends on the SpaceTime maintenance fluid used.
            // #zh_CN {\SPACE}并降低辅助材料和流体原料的消耗量. 副产物类型取决于使用的时空维护流体.
            .addInfo(22)
            // #tr
            // # T1: Molten Infinity and Molten Hypogen; T2: Molten SpaceTime and Molten Shirabon; T3: Molten Universium;
            // #zh_CN T1: 熔融无尽和熔融海珀珍; T2: 熔融时空和熔融调律源金; T3: 熔融宇宙素;
            .addInfo(23)
            .addInfo(EnumChatFormatting.GOLD + TSTSharedLocalization.General.Text_SeparatingLine)
            // #tr
            // # {\WHITE}{\BOLD}Continuous Operation{\RESET}{\WHITE} will produce by-products and more of the main product.
            // #zh_CN {\WHITE}{\BOLD}连续运行{\RESET}{\WHITE}时将产出副产物和更多的主产物.
            .addInfo(24)
            // #tr
            // # For each successful run, {\WHITE}Continuous Running Points{\GRAY} is increased by one.
            // #zh_CN 每次成功运行时, {\WHITE}连续运行点数{\GRAY}加一.
            .addInfo(25)
            // #tr
            // # Continuous provision of sufficient space-time maintenance fluid to maintain continuous operation. Otherwise, operation is interrupted.
            // #zh_CN 持续提供充足的时空维护流体可保持连续运行状态. 否则中断运行.
            .addInfo(26)
            // #tr
            // # {\WHITE}Provide {\YELLOW}{\BOLD}Core Elements {\WHITE}to obtain t2 products
            // #zh_CN {\WHITE}提供{\YELLOW}{\BOLD}核心素{\WHITE}获得二级产物
            .addInfo(27)
            // #tr
            // # If input Core Element, machine will consume Core Element and output a portion of T2 product instead part primary product.
            // #zh_CN 如果有核心素输入则会消耗核心素并将一部分主产物替换为二级产物.
            .addInfo(28)
            // #tr
            // # At the same time, byproduct yields are doubled.
            // #zh_CN 同时副产物产量翻倍.
            .addInfo(29)
            .addInfo(TSTSharedLocalization.ModularizedMachine.InstallingModuleNearControllerImproveMachine)
            .beginStructureBlock("(8+16xn)x35x35", false)
            .addStructureInfo(TSTSharedLocalization.ModularizedMachine.ModularizedMachineSystemDescription01)
            .addStructureInfo(TSTSharedLocalization.ModularizedMachine.ModularizedMachineSystemDescription02)
            .addStructureInfo(TSTSharedLocalization.ModularizedMachine.PowerConsumptionControllerDescription)
            .addStructureInfo(TSTSharedLocalization.ModularizedMachine.SpeedControllerDescription)
            .addStructureInfo(TSTSharedLocalization.ModularizedMachine.NotMultiplyInstallSameTypeModuleAll)
            .addStructureInfo(TSTSharedLocalization.General.Text_SeparatingLine)
            // #tr
            // # {\WHITE}{\BOLD}Setting up auto-build rules for multi-rings structures within the controller UI.
            // #zh_CN {\WHITE}{\BOLD}在主机UI内设置多环结构的自动搭建规则.
            .addStructureInfo(1)
            // #tr
            // # Input Hatch of SpaceTime Maintenance Fluid
            // #zh_CN 时空维护流体输入仓
            .addOtherStructurePart(TEXT.structure(2),
            // #tr
            // # Left area beside the controller block
            // #zh_CN 主方块左侧区域
                TEXT.structure(3), 3)
            // #tr
            // # Input Bus of Core Element and Annihilation Constrainer
            // #zh_CN 核心素和湮灭约束器输入总线
            .addOtherStructurePart(TEXT.structure(4),
            // #tr
            // # Right area beside the controller block
            // #zh_CN 主方块右侧区域
                TEXT.structure(5), 4)
            .addInputHatch(TSTSharedLocalization.Structure.textUseBlueprint, 2)
            .addInputBus(TSTSharedLocalization.Structure.textUseBlueprint, 2)
            .addOtherStructurePart(TSTSharedLocalization.ModularizedMachine.ModularHatch, TSTSharedLocalization.Structure.textUseBlueprint, 1)
            .addOutputBus(TSTSharedLocalization.Structure.textUseBlueprint, 1)
            .addOutputHatch(TSTSharedLocalization.Structure.textUseBlueprint, 1)
            .addEnergyHatch(TSTSharedLocalization.Structure.textUseBlueprint, 1)
            .toolTipFinisher();
        // spotless:on
    }

    @Override
    public Style getTooltipCreditStyle() {
        return Style.DYSON_SPHERE;
    }

    @Override
    public Tag[] getTooltipCreditTags() {
        return new Tag[] { Tag.DYSON_SPHERE, Tag.MODULARIZED };
    }

    // endregion

    // region Hatch Registration

    public boolean addSpaceTimeMaintenanceConsumablesInputHatchToMachineList(IGregTechTileEntity aTileEntity,
        int aBaseCasingIndex) {
        if (aTileEntity == null) return false;
        IMetaTileEntity aMetaTileEntity = aTileEntity.getMetaTileEntity();
        if (aMetaTileEntity == null) return false;
        if (aMetaTileEntity instanceof MTEHatchInput hatch) {
            hatch.updateTexture(aBaseCasingIndex);
            hatch.updateCraftingIcon(this.getMachineCraftingIcon());
            setHatchRecipeMap(hatch);
            SpaceTimeMaintenanceConsumablesInputHatch = hatch;
            return true;
        }
        return false;
    }

    public boolean addCoreElementInputBusToMachineList(IGregTechTileEntity aTileEntity, int aBaseCasingIndex) {
        if (aTileEntity == null) return false;
        IMetaTileEntity aMetaTileEntity = aTileEntity.getMetaTileEntity();
        if (aMetaTileEntity == null) return false;

        if (aMetaTileEntity instanceof MTEHatchInputBus hatch) {
            hatch.updateTexture(aBaseCasingIndex);
            hatch.updateCraftingIcon(this.getMachineCraftingIcon());
            hatch.mRecipeMap = getRecipeMap();
            CoreElementInputBus = hatch;
            return true;
        }
        return false;
    }

    // endregion

    // region Nested Classes

    private enum RingType {
        OSCILLATOR,
        CONSTRAINTOR,
        MERGER
    }

    // endregion

}
