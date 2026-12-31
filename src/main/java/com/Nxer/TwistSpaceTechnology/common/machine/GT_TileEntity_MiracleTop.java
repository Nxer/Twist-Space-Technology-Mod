package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.MiracleTopCompletionUpgradeChip;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.AIR;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER_OFFSET_A;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER_OFFSET_B;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.CARRIER_OFFSET_C;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.END_CORE_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.MAIN_CORE_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.MIDDLE_CORE_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.RING_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.carrierTubeAir;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.ringCellOffset;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.tubeGlassOf;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry.withoutTubeGlass;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.CARRIER_CELL;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.CARRIER_OFFSET;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.CORE_AIR_PIECE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.CORE_OFFSET;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.CORE_PIECE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.CORE_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.CORE_SHAPE_AIR;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.SAILS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.SAILS_AIR;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.SAIL_AIR_PIECES;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.SAIL_PIECES;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.previewBuildsSecondShape;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.sailOffset;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.BEAM;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.BOUNDARY_CONSTRICTOR;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.BUBBLE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.CONSTRICTOR;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.IRIS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SINGULARITY;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SKELETON;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.isAir;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.Maintenance;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.HatchElement.OutputHatch;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_OFF;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_OFF_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_ON;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FUSION1_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.casingTexturePages;
import static tectech.thing.casing.TTCasingsContainer.sBlockCasingsTT;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import javax.annotation.Nonnull;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;

import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology;
import com.Nxer.TwistSpaceTechnology.common.init.TstBlocks;
import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2.TST_Gui_MiracleTop;
import com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry;
import com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSailMotion;
import com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopTooltipNumbers;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.WirelessEnergyMultiMachineBase;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.processingLogics.GTCM_ProcessingLogic;
import com.Nxer.TwistSpaceTechnology.common.misc.OverclockType;
import com.Nxer.TwistSpaceTechnology.common.recipeMap.GTCMRecipe;
import com.Nxer.TwistSpaceTechnology.common.recipeMap.metadata.CompletionUpgradeRequiredKey;
import com.Nxer.TwistSpaceTechnology.common.tile.TileMiracleTopRender;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineMessage;
import com.Nxer.TwistSpaceTechnology.util.text.TSTMultiblockTooltipBuilder;
import com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization;
import com.cleanroommc.modularui.drawable.UITexture;
import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.IStructureElement;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import gregtech.api.GregTechAPI;
import gregtech.api.casing.Casings;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.SimpleCheckRecipeResult;
import gregtech.api.structure.error.StructureError;
import gregtech.api.threads.RunnableMachineUpdate;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTStructureUtility;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.OverclockCalculator;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gtPlusPlus.core.block.ModBlocks;
import gtPlusPlus.core.util.minecraft.ItemUtils;
import tectech.thing.block.BlockQuantumGlass;

/**
 * Miracle Top with virtualized, rotating outer rings in its first shape.
 * Outer rings contain pure structure blocks only; all hatches are relocated to the 20 positions
 * around the controller and the 21 positions on the rear end cap.
 *
 * <p>
 * Used with a {@link com.Nxer.TwistSpaceTechnology.common.GTCMItemList#MiracleTopCompletionUpgradeChip} it takes its
 * second shape instead and no other: a core right behind the controller with eight Gravity Sails round it, built on
 * the back of the controller whichever way it faces like the stacked rings. That shape is solid, nothing of it is
 * virtualised.
 */
@SkipGenerateDescription
public class GT_TileEntity_MiracleTop extends WirelessEnergyMultiMachineBase<GT_TileEntity_MiracleTop> {

    // #tr name
    // # Miracle Top
    // #zh_CN 奇迹顶点
    public static final String MACHINE_ID = "MiracleTop";

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final int parallelPerRing = parallelPerRing(128, 65536);
        public final int speedPerRing = integer("speedPerRing", 4, 1, 64, "Speed multiplier per ring | 每环速度倍率");
        public final int perfectOverclockRings = integer(
            "perfectOverclockRings",
            8,
            1,
            16,
            "Rings required for perfect overclock | 无损超频所需环数");

        public final int wirelessBatchTicks = ticks(
            "wirelessBatchTicks",
            64,
            1,
            72000,
            "Second shape, wireless mode: ticks per batch. Type: int");
        public final List<String> completionUpgradeRequiredOutputs = stringList(
            "completionUpgradeRequiredOutputs",
            new String[] { "dreamcraft:PlanckCircuit", "gregtech:gt.metaitem.03:32279" },
            "First outputs of the recipes that need the Completion Upgrade, each as modid:registeredName[:meta] with the meta the game shows for the item. Only generated recipes are marked. Type: string list");
        public final boolean structureAnimation = bool(
            "structureAnimation",
            true,
            "Dynamic structure animation, of either shape: whether a controller starts with it on. Type: boolean");
        public final float ringSpeed = floating(
            "ringSpeed",
            1F,
            0F,
            30F,
            "Rings: turn of a ring per tick, in degrees, the odd and the even rings alike. Type: double");
        public final boolean ringsAlternateDirection = bool(
            "ringsAlternateDirection",
            true,
            "Rings: whether the even rings turn against the odd ones by default. Type: boolean");
        public final float barrierSpeed = floating(
            "barrierSpeed",
            0.5F,
            0F,
            30F,
            "Force field of the rings: turn per tick, in degrees. Type: double");
        public final int barrierOpacity = integer(
            "barrierOpacity",
            100,
            0,
            100,
            "Force field of the rings: opacity, in percent. Type: int");
        public final int barrierScale = integer(
            "barrierScale",
            100,
            25,
            400,
            "Force field of the rings: pattern size, in percent. Type: int");
        public final int barrierMembrane = integer(
            "barrierMembrane",
            20,
            0,
            100,
            "Force field of the rings: film strength, in percent. Type: int");
        public final float sphereFieldSpeed = floating(
            "sphereFieldSpeed",
            0.5F,
            0F,
            30F,
            "Force field sphere: turn per tick, in degrees. Type: double");
        public final int sphereFieldOpacity = integer(
            "sphereFieldOpacity",
            100,
            0,
            100,
            "Force field sphere: opacity, in percent. Type: int");
        public final int sphereFieldScale = integer(
            "sphereFieldScale",
            100,
            25,
            400,
            "Force field sphere: pattern size, in percent. Type: int");
        public final int sphereFieldMembrane = integer(
            "sphereFieldMembrane",
            20,
            0,
            100,
            "Force field sphere: film strength, in percent. Type: int");
        public final float sphereRadius = floating(
            "sphereRadius",
            3.5F,
            0.5F,
            15F,
            "Force field sphere: radius, in blocks. Type: double");
        public final boolean sailsTurning = bool(
            "sailsTurning",
            true,
            "Gravity Sails: whether the whole turns by default. Type: boolean");
        public final float sailsTurningSpeed = floating(
            "sailsTurningSpeed",
            0.2F,
            0F,
            10F,
            "Gravity Sails: turn of the whole per tick, in degrees. Type: double");
        public final float sailsTurningTilt = floating(
            "sailsTurningTilt",
            0F,
            0F,
            180F,
            "Gravity Sails: how far the axis leans from straight up, in degrees. Type: double");
        public final float sailsTurningAzimuth = floating(
            "sailsTurningAzimuth",
            0F,
            0F,
            360F,
            "Gravity Sails: where the axis leans to, 0 south, 90 west. Type: double");
        public final boolean sailsTwisting = bool(
            "sailsTwisting",
            true,
            "Gravity Sails: whether the halves twist by default. Type: boolean");
        public final float sailsTwistingSpeed = floating(
            "sailsTwistingSpeed",
            2F,
            0.1F,
            30F,
            "Gravity Sails: turn of a twist per tick, in degrees. Type: double");
        public final boolean sailsTwistRandomWait = bool(
            "sailsTwistRandomWait",
            true,
            "Gravity Sails: whether twists wait a random length by default, as against a fixed one. Type: boolean");
        public final int sailsTwistWait = integer(
            "sailsTwistWait",
            200,
            0,
            72000,
            "Gravity Sails: fixed wait between two twists, in ticks. Type: int");
        public final int sailsTwistLeastWait = integer(
            "sailsTwistLeastWait",
            100,
            0,
            72000,
            "Gravity Sails: shortest wait between two twists, in ticks. Type: int");
        public final int sailsTwistLongestWait = integer(
            "sailsTwistLongestWait",
            400,
            0,
            72000,
            "Gravity Sails: longest wait between two twists, in ticks. Type: int");
    }

    public enum Message implements MachineMessage {

        // #tr
        // # Speed up multiplier
        // #zh_CN 速度倍率
        SPEED_MULTIPLIER
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    // region Class Constructor
    public GT_TileEntity_MiracleTop(int id) {
        super(id, settings().text);
        registerTooltipCredits(ID.NXER);
    }

    public GT_TileEntity_MiracleTop(String aName) {
        super(aName, settings().text);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new GT_TileEntity_MiracleTop(this.mName);
    }
    // endregion

    // region Structure
    private static final int baseHorizontalOffSet = 10;
    private static final int baseVerticalOffSet = 10;
    private static final int baseDepthOffSet = 0;

    private static final String STRUCTURE_PIECE_MAIN_CORE = "mainCoreMiracleTop";
    private static final String STRUCTURE_PIECE_MIDDLE_CORE = "middleCoreMiracleTop";
    private static final String STRUCTURE_PIECE_END_CORE = "endCoreMiracleTop";
    private static final String STRUCTURE_PIECE_RING = "ringMiracleTop";
    private static final String STRUCTURE_PIECE_RING_AIR = "ringAirMiracleTop";
    private static final String STRUCTURE_PIECE_MAIN_CORE_WITHOUT_TUBE = "mainCoreNoTubeMiracleTop";
    private static final String STRUCTURE_PIECE_MIDDLE_CORE_WITHOUT_TUBE = "middleCoreNoTubeMiracleTop";
    private static final String STRUCTURE_PIECE_TUBE = "tubeMiracleTop";
    private static final String STRUCTURE_PIECE_TUBE_AIR = "tubeAirMiracleTop";
    private static final String STRUCTURE_PIECE_MIDDLE_TUBE = "middleTubeMiracleTop";
    private static final String STRUCTURE_PIECE_MIDDLE_TUBE_AIR = "middleTubeAirMiracleTop";

    /**
     * Bounds of the settings of the first shape, for the settings to clamp what is entered by. The entries of
     * {@code Config} that give the defaults keep the same bounds, written out there.
     */
    public static final double MIN_RING_SPEED = 0.0;
    public static final double MAX_RING_SPEED = 30.0;
    public static final double MIN_BARRIER_OPACITY = 0.0;
    public static final double MAX_BARRIER_OPACITY = 1.0;
    public static final double MIN_BARRIER_SCALE = 0.25;
    public static final double MAX_BARRIER_SCALE = 4.0;
    public static final double MIN_BARRIER_MEMBRANE = 0.0;
    public static final double MAX_BARRIER_MEMBRANE = 1.0;
    private static IStructureDefinition<GT_TileEntity_MiracleTop> STRUCTURE_DEFINITION = null;

    /** Air, in the alphabet of the shapes that name it. */
    private static final char AIR_CELL = 'L';

    /** Only the quantum glass of the tube around the centre column, of ring 0 and of a middle ring. */
    private static final String[][] TUBE_MAIN = tubeGlassOf(MAIN_CORE_SHAPE);
    private static final String[][] TUBE_MIDDLE = tubeGlassOf(MIDDLE_CORE_SHAPE);
    /**
     * The tube while the machine is virtualised. Ring 0 keeps one cell: the carrier block stands there in place of its
     * glass, so the structure check requires the carrier and virtualising places it, see
     * {@link com.Nxer.TwistSpaceTechnology.common.block.BlockMiracleTopRender}.
     */
    private static final String[][] TUBE_MAIN_AIR = carrierTubeAir(TUBE_MAIN, AIR_CELL);
    private static final String[][] TUBE_MIDDLE_AIR = withoutTubeGlass(TUBE_MIDDLE, AIR_CELL);
    /** The shaft pieces as they stand while the machine is virtualised: tube glass gone, all else in place. */
    private static final String[][] MAIN_CORE_WITHOUT_TUBE = withoutTubeGlass(MAIN_CORE_SHAPE, AIR_CELL);
    private static final String[][] MIDDLE_CORE_WITHOUT_TUBE = withoutTubeGlass(MIDDLE_CORE_SHAPE, AIR_CELL);

    private static String[][] buildAirRingShape() {
        String[][] shape = RING_SHAPE;
        String[][] air = new String[shape.length][shape[0].length];
        for (int b = 0; b < shape.length; b++) {
            for (int c = 0; c < shape[b].length; c++) {
                air[b][c] = shape[b][c].replace('A', 'L')
                    .replace('D', 'L')
                    .replace('E', 'L');
            }
        }
        return air;
    }

    @Override
    public IStructureDefinition<GT_TileEntity_MiracleTop> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            // Both shapes live in one definition. The preview browses them by trigger stack, on a machine of its own
            // that has no chip to ask about.
            StructureDefinition.Builder<GT_TileEntity_MiracleTop> builder = StructureDefinition
                .<GT_TileEntity_MiracleTop>builder()
                .addShape(STRUCTURE_PIECE_MAIN_CORE, transpose(MAIN_CORE_SHAPE))
                .addShape(STRUCTURE_PIECE_MIDDLE_CORE, transpose(MIDDLE_CORE_SHAPE))
                .addShape(STRUCTURE_PIECE_END_CORE, transpose(END_CORE_SHAPE))
                .addShape(STRUCTURE_PIECE_RING, transpose(RING_SHAPE))
                .addShape(STRUCTURE_PIECE_RING_AIR, transpose(buildAirRingShape()))
                // Virtualised state of the shaft, and the tube glass that state leaves out.
                .addShape(STRUCTURE_PIECE_MAIN_CORE_WITHOUT_TUBE, transpose(MAIN_CORE_WITHOUT_TUBE))
                .addShape(STRUCTURE_PIECE_MIDDLE_CORE_WITHOUT_TUBE, transpose(MIDDLE_CORE_WITHOUT_TUBE))
                .addShape(STRUCTURE_PIECE_TUBE, transpose(TUBE_MAIN))
                .addShape(STRUCTURE_PIECE_TUBE_AIR, transpose(TUBE_MAIN_AIR))
                .addShape(STRUCTURE_PIECE_MIDDLE_TUBE, transpose(TUBE_MIDDLE))
                .addShape(STRUCTURE_PIECE_MIDDLE_TUBE_AIR, transpose(TUBE_MIDDLE_AIR))
                .addShape(CORE_PIECE, transpose(CORE_SHAPE))
                // The second shape as it stands while the machine is virtualised.
                .addShape(CORE_AIR_PIECE, transpose(CORE_SHAPE_AIR));
            for (int sail = 0; sail < SAIL_PIECES.length; sail++) {
                builder.addShape(SAIL_PIECES[sail], transpose(SAILS[sail]));
                builder.addShape(SAIL_AIR_PIECES[sail], transpose(SAILS_AIR[sail]));
            }
            STRUCTURE_DEFINITION = builder.addElement('A', ringElement('A'))
                .addElement('B', ofBlock(sBlockCasingsTT, 7))
                .addElement('C', ofBlock(sBlockCasingsTT, 9))
                .addElement('D', ringElement('D'))
                .addElement('E', ringElement('E'))
                .addElement('L', isAir())
                .addElement(CARRIER, ofBlock(TstBlocks.BlockMiracleTopRender, 0))
                // The second shape. Its casing, air and hatch cells go by the symbols of the first.
                .addElement(CONSTRICTOR, ofBlock(TstBlocks.MetaBlockGlow01, 1))
                .addElement(BOUNDARY_CONSTRICTOR, ofBlock(TstBlocks.MetaBlockGlow01, 2))
                .addElement(BEAM, ofBlock(TstBlocks.MetaBlockGlow01, 3))
                .addElement(SINGULARITY, ofBlock(TstBlocks.MetaBlockGlow01, 4))
                .addElement(IRIS, ofBlock(TstBlocks.MetaBlockGlass01, 1))
                .addElement(BUBBLE, Casings.ElectromagneticWaveguide.asElement())
                .addElement(
                    'H',
                    GTStructureUtility.buildHatchAdder(GT_TileEntity_MiracleTop.class)
                        .atLeast(Maintenance, InputBus, InputHatch, OutputBus, OutputHatch, Energy.or(ExoticEnergy))
                        .hint(1)
                        .casingIndex(1028)
                        .buildAndChain(sBlockCasingsTT, 4))
                .build();
        }
        return STRUCTURE_DEFINITION;
    }

    /**
     * Block of a cell, by its symbol in
     * {@link com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopRingGeometry#RING_SHAPE}. The tube
     * glass uses the same symbols.
     */
    private static Pair<Block, Integer> ringBlock(char symbol) {
        return switch (symbol) {
            case 'A' -> Pair.of((Block) sBlockCasingsTT, 4);
            case 'D' -> Pair.of((Block) ModBlocks.blockCasings4Misc, 4);
            default -> Pair.of((Block) BlockQuantumGlass.INSTANCE, 0);
        };
    }

    /** Structure element of a ring cell, so that the structure check and the ring restore agree on its block. */
    private static IStructureElement<GT_TileEntity_MiracleTop> ringElement(char symbol) {
        return ofBlock(ringBlock(symbol).getLeft(), ringBlock(symbol).getRight());
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        if (!hintsOnly && renderActive) return;
        notePreviewTrigger(stackSize);

        if (buildsSecondForm(stackSize)) {
            buildSecondForm(stackSize, hintsOnly);
            return;
        }

        buildPiece(
            STRUCTURE_PIECE_MAIN_CORE,
            stackSize,
            hintsOnly,
            baseHorizontalOffSet,
            baseVerticalOffSet,
            baseDepthOffSet);
        buildPiece(
            STRUCTURE_PIECE_RING,
            stackSize,
            hintsOnly,
            baseHorizontalOffSet,
            baseVerticalOffSet,
            baseDepthOffSet);

        int pointer = 1;
        for (; pointer < Math.min(15, stackSize.stackSize); pointer++) {
            int depth = baseDepthOffSet - pointer * 8;
            buildPiece(
                STRUCTURE_PIECE_MIDDLE_CORE,
                stackSize,
                hintsOnly,
                baseHorizontalOffSet,
                baseVerticalOffSet,
                depth);
            buildPiece(STRUCTURE_PIECE_RING, stackSize, hintsOnly, baseHorizontalOffSet, baseVerticalOffSet, depth);
        }

        int endDepth = baseDepthOffSet - pointer * 8;
        buildPiece(STRUCTURE_PIECE_END_CORE, stackSize, hintsOnly, baseHorizontalOffSet, baseVerticalOffSet, endDepth);
        buildPiece(STRUCTURE_PIECE_RING, stackSize, hintsOnly, baseHorizontalOffSet, baseVerticalOffSet, endDepth);
    }

    /**
     * Whether a build with a trigger stack of this size lays out the second shape.
     *
     * @return {@code true} for the second shape, {@code false} for the stacked rings
     */
    private boolean buildsSecondForm(ItemStack stackSize) {
        // A preview browses the shapes by trigger stack, on a machine of its own that has no chip to ask about.
        // A controller standing in the world builds the shape it knows, whatever stack the projector was given.
        return GregTechAPI.isDummyWorld(getBaseMetaTileEntity().getWorld())
            ? previewBuildsSecondShape(stackSize.stackSize)
            : secondFormUnlocked;
    }

    private void notePreviewTrigger(ItemStack trigger) {
        if (GregTechAPI.isDummyWorld(getBaseMetaTileEntity().getWorld())) previewTriggerSize = trigger.stackSize;
    }

    /** Lays the second shape out, for real or as hints. */
    private void buildSecondForm(ItemStack stackSize, boolean hintsOnly) {
        buildPiece(CORE_PIECE, stackSize, hintsOnly, CORE_OFFSET[0], CORE_OFFSET[1], CORE_OFFSET[2]);
        for (int sail = 0; sail < SAIL_PIECES.length; sail++) {
            int[] offset = sailOffset(sail);
            buildPiece(SAIL_PIECES[sail], stackSize, hintsOnly, offset[0], offset[1], offset[2]);
        }
    }

    /**
     * The second shape built out of what the builder has on him.
     *
     * @return blocks placed by this call when the budget ran out, or -1 once there was nothing left to place
     */
    private int survivalBuildSecondForm(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        int built = survivalBuildPiece(
            CORE_PIECE,
            stackSize,
            CORE_OFFSET[0],
            CORE_OFFSET[1],
            CORE_OFFSET[2],
            elementBudget,
            env,
            false,
            true);
        if (built >= 0) return built;
        for (int sail = 0; sail < SAIL_PIECES.length; sail++) {
            int[] offset = sailOffset(sail);
            built = survivalBuildPiece(
                SAIL_PIECES[sail],
                stackSize,
                offset[0],
                offset[1],
                offset[2],
                elementBudget,
                env,
                false,
                true);
            if (built >= 0) return built;
        }
        return -1;
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (this.mMachine || this.renderActive) return -1;
        notePreviewTrigger(stackSize);

        if (buildsSecondForm(stackSize)) {
            return survivalBuildSecondForm(stackSize, elementBudget, env);
        }

        int built = survivalBuildPiece(
            STRUCTURE_PIECE_MAIN_CORE,
            stackSize,
            baseHorizontalOffSet,
            baseVerticalOffSet,
            baseDepthOffSet,
            elementBudget,
            env,
            false,
            true);
        if (built >= 0) return built;

        built = survivalBuildPiece(
            STRUCTURE_PIECE_RING,
            stackSize,
            baseHorizontalOffSet,
            baseVerticalOffSet,
            baseDepthOffSet,
            elementBudget,
            env,
            false,
            true);
        if (built >= 0) return built;

        int middleRings = Math.min(14, stackSize.stackSize - 1);
        int pointer = 1;
        while (pointer <= middleRings) {
            int depth = baseDepthOffSet - pointer * 8;
            built = survivalBuildPiece(
                STRUCTURE_PIECE_MIDDLE_CORE,
                stackSize,
                baseHorizontalOffSet,
                baseVerticalOffSet,
                depth,
                elementBudget,
                env,
                false,
                true);
            if (built >= 0) return built;

            built = survivalBuildPiece(
                STRUCTURE_PIECE_RING,
                stackSize,
                baseHorizontalOffSet,
                baseVerticalOffSet,
                depth,
                elementBudget,
                env,
                false,
                true);
            if (built >= 0) return built;
            pointer++;
        }

        int endDepth = baseDepthOffSet - pointer * 8;
        built = survivalBuildPiece(
            STRUCTURE_PIECE_END_CORE,
            stackSize,
            baseHorizontalOffSet,
            baseVerticalOffSet,
            endDepth,
            elementBudget,
            env,
            false,
            true);
        if (built >= 0) return built;

        return survivalBuildPiece(
            STRUCTURE_PIECE_RING,
            stackSize,
            baseHorizontalOffSet,
            baseVerticalOffSet,
            endDepth,
            elementBudget,
            env,
            false,
            true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack, List<StructureError> errors) {
        // A preview builds its shape on a machine of its own and runs this on the way, after every piece it placed.
        // All it asks is whether the shape it laid out stands.
        if (GregTechAPI.isDummyWorld(aBaseMetaTileEntity.getWorld())) {
            checkPreviewedShape(errors);
            return;
        }

        repairMachine();
        // The second shape is wireless mode and no other shape is. Every check sets it anew, whatever the file saved.
        wirelessMode = secondFormUnlocked;
        // Reset on every check and only set again when the structure passed under the facing of this very moment.
        structureChecked = false;

        if (renderActive) {
            checkMachineVirtualized(errors);
            return;
        }

        if (secondFormUnlocked) {
            checkMachineSecondForm(errors);
            return;
        }

        if (!firstShapeStands(errors)) return;

        structureChecked = true;
        applyRingParameters();
    }

    /**
     * A preview lays out its shape by trigger stack and checks it after every piece it places, on a machine of its own
     * that has no chip, no animation and nothing to repair. Only the shape it laid out is looked at. Nothing of a
     * machine standing in the world is done here, and nothing is tied to the shape: the preview only shows it.
     * <p>
     * A check that passes takes the hatches of the shape into the machine. GregTech gives a hatch the casing texture
     * of the machine as it does, which is what the preview shows in place of the hatches it laid out.
     */
    private void checkPreviewedShape(List<StructureError> errors) {
        if (previewBuildsSecondShape(previewTriggerSize)) {
            secondShapeStands(errors);
        } else {
            firstShapeStands(errors);
        }
    }

    /**
     * Whether the stacked rings stand complete, from the main core to the end piece, counting the rings there are into
     * {@link #amountRings}. A check that runs while the rings are still being built stops at the first middle ring
     * that is missing; what that leaves behind is cleared, so that nothing buries what is wrong with the end piece.
     */
    private boolean firstShapeStands(List<StructureError> errors) {
        this.amountRings = 1;

        if (!checkPiece(STRUCTURE_PIECE_MAIN_CORE, baseHorizontalOffSet, baseVerticalOffSet, baseDepthOffSet, errors)
            || !checkPiece(STRUCTURE_PIECE_RING, baseHorizontalOffSet, baseVerticalOffSet, baseDepthOffSet, errors)) {
            return false;
        }

        while (amountRings <= 14) {
            int depth = baseDepthOffSet - this.amountRings * 8;
            if (checkPiece(STRUCTURE_PIECE_MIDDLE_CORE, baseHorizontalOffSet, baseVerticalOffSet, depth, errors)
                && checkPiece(STRUCTURE_PIECE_RING, baseHorizontalOffSet, baseVerticalOffSet, depth, errors)) {
                this.amountRings++;
            } else {
                break;
            }
        }

        errors.clear();

        int endDepth = baseDepthOffSet - this.amountRings * 8;
        if (!checkPiece(STRUCTURE_PIECE_END_CORE, baseHorizontalOffSet, baseVerticalOffSet, endDepth, errors)
            || !checkPiece(STRUCTURE_PIECE_RING, baseHorizontalOffSet, baseVerticalOffSet, endDepth, errors)) {
            return false;
        }

        this.amountRings++;
        return true;
    }

    private void checkMachineVirtualized(List<StructureError> errors) {
        if (secondFormUnlocked) {
            checkSecondFormVirtualized(errors);
            return;
        }
        if (renderedRings < 2 || renderedRings > 16) {
            failVirtualisedStructure();
            return;
        }

        if (!checkPiece(
            STRUCTURE_PIECE_MAIN_CORE_WITHOUT_TUBE,
            baseHorizontalOffSet,
            baseVerticalOffSet,
            baseDepthOffSet,
            errors)
            || !checkPiece(STRUCTURE_PIECE_RING_AIR, baseHorizontalOffSet, baseVerticalOffSet, baseDepthOffSet, errors)
            || !checkPiece(
                STRUCTURE_PIECE_TUBE_AIR,
                baseHorizontalOffSet,
                baseVerticalOffSet,
                baseDepthOffSet,
                errors)) {
            failVirtualisedStructure();
            return;
        }

        for (int i = 1; i < renderedRings - 1; i++) {
            int depth = baseDepthOffSet - i * 8;
            if (!checkPiece(
                STRUCTURE_PIECE_MIDDLE_CORE_WITHOUT_TUBE,
                baseHorizontalOffSet,
                baseVerticalOffSet,
                depth,
                errors)
                || !checkPiece(STRUCTURE_PIECE_RING_AIR, baseHorizontalOffSet, baseVerticalOffSet, depth, errors)
                || !checkPiece(
                    STRUCTURE_PIECE_MIDDLE_TUBE_AIR,
                    baseHorizontalOffSet,
                    baseVerticalOffSet,
                    depth,
                    errors)) {
                failVirtualisedStructure();
                return;
            }
        }

        int endDepth = baseDepthOffSet - (renderedRings - 1) * 8;
        if (!checkPiece(STRUCTURE_PIECE_END_CORE, baseHorizontalOffSet, baseVerticalOffSet, endDepth, errors)
            || !checkPiece(STRUCTURE_PIECE_RING_AIR, baseHorizontalOffSet, baseVerticalOffSet, endDepth, errors)) {
            failVirtualisedStructure();
            return;
        }

        this.amountRings = renderedRings;
        structureChecked = true;
        applyRingParameters();
        ensureRendererSynced();
    }

    /**
     * The virtualised structure no longer stands: a block turned up in the room the rings were hollowed out of, in the
     * force field, or the carrier is gone. Put the solid structure back, which writes over whatever is in its cells,
     * and check again on the next tick.
     * <p>
     * The second check matters: GregTech only checks a structure when a machine block nearby changed, and the restore
     * leaves those updates switched off on purpose. Without it the machine would stand there complete but unformed
     * until something else happened to it.
     * <p>
     * The carrier being gone is not passed over the way a stray block is. It has no selection box and drops nothing,
     * so a player does not get at it by hand: something from outside the machine took it, a command, another tool or a
     * blast. The animation is switched off together with the rings being put back and a line goes into the log. The
     * next
     * check then forms the machine solid, and nothing virtualises it again until a player turns the animation on in the
     * settings.
     */
    private void failVirtualisedStructure() {
        if (!isCarrierInPlace()) {
            IGregTechTileEntity base = getBaseMetaTileEntity();
            ChunkCoordinates carrier = getRenderPos(renderFacing());
            TwistSpaceTechnology.LOG.warn(
                "MiracleTop: the render carrier at ({}, {}, {}) in dimension {} was removed from outside "
                    + "the machine. Dynamic structure animation is now off;"
                    + " turn it on in the settings to virtualise the structure again.",
                carrier.posX,
                carrier.posY,
                carrier.posZ,
                base.getWorld().provider.dimensionId);
            rendererDisabled = true;
        }
        destroyRenderer();
        setStructureUpdateTime(1);
    }

    /** Whether the carrier block still stands in its cell. Only a virtualised machine has one. */
    private boolean isCarrierInPlace() {
        ChunkCoordinates carrier = getRenderPos(renderFacing());
        return getBaseMetaTileEntity().getWorld()
            .getBlock(carrier.posX, carrier.posY, carrier.posZ) == TstBlocks.BlockMiracleTopRender;
    }

    private void applyRingParameters() {
        enablePerfectOverclock = amountRings >= settings().perfectOverclockRings;
        speedBonus = 1.0F / (amountRings * settings().speedPerRing);
        maxParallel = amountRings * settings().parallelPerRing;
    }

    /**
     * The second shape: the core right behind the controller and the eight sails round it. Every piece is looked at,
     * so that whatever is wrong with it is reported. No values are tied to it yet, so the ring values are left as
     * they are.
     */
    private void checkMachineSecondForm(List<StructureError> errors) {
        if (secondShapeStands(errors)) structureChecked = true;
    }

    /** Whether the second shape stands: the core right behind the controller and the eight sails round it. */
    private boolean secondShapeStands(List<StructureError> errors) {
        boolean intact = checkPiece(CORE_PIECE, CORE_OFFSET[0], CORE_OFFSET[1], CORE_OFFSET[2], errors);
        for (int sail = 0; sail < SAIL_PIECES.length; sail++) {
            int[] offset = sailOffset(sail);
            intact &= checkPiece(SAIL_PIECES[sail], offset[0], offset[1], offset[2], errors);
        }
        return intact;
    }

    /**
     * The second shape as it stands while the machine is virtualised: the sails and the bubble gone, the carrier in
     * the middle of where the bubble was. Every piece is looked at, so that whatever is wrong with it is reported,
     * a stray block in the room a sail was taken out of included. A room that fails ends the way the first shape's
     * does, see {@link #failVirtualisedStructure}.
     */
    private void checkSecondFormVirtualized(List<StructureError> errors) {
        boolean intact = checkPiece(CORE_AIR_PIECE, CORE_OFFSET[0], CORE_OFFSET[1], CORE_OFFSET[2], errors);
        for (int sail = 0; sail < SAIL_AIR_PIECES.length; sail++) {
            int[] offset = sailOffset(sail);
            intact &= checkPiece(SAIL_AIR_PIECES[sail], offset[0], offset[1], offset[2], errors);
        }
        if (!intact) {
            failVirtualisedStructure();
            return;
        }
        structureChecked = true;
        ensureRendererSynced();
    }
    // endregion

    // region Second shape
    /**
     * Whether the completion chip has been used on this controller. From then on it only knows the second shape, the
     * core with the eight sails. There is no way back.
     */
    private boolean secondFormUnlocked = false;

    /**
     * Trigger stack the preview is building with. A preview has no chip to ask about, so the shape is chosen by the
     * stack; the build is handed that stack, the structure check it runs after every piece is not, so the stack is
     * kept here for it. Only ever written in a preview world.
     */
    private int previewTriggerSize = 0;

    /** Whether the completion chip has been used on this controller: then it knows the second shape only. */
    public boolean isSecondFormUnlocked() {
        return secondFormUnlocked;
    }

    @Override
    public boolean onRightclick(IGregTechTileEntity aBaseMetaTileEntity, EntityPlayer aPlayer, ForgeDirection side,
        float aX, float aY, float aZ) {
        if (!secondFormUnlocked && !aPlayer.isSneaking()
            && MiracleTopCompletionUpgradeChip.equal(aPlayer.getHeldItem())) {
            useCompletionChip(aPlayer);
            return true;
        }
        return super.onRightclick(aBaseMetaTileEntity, aPlayer, side, aX, aY, aZ);
    }

    /**
     * The completion chip: from now on the controller only knows the second shape. A first shape standing round it is
     * left where it is, and the check that follows unforms the machine, until the player takes the rings down and
     * builds the sails.
     * <p>
     * A virtualised shape is put back first. Rings cannot stay hollowed out under a shape that has no rings, and they
     * have to go back while the controller still faces the way they were built. Whatever passed a check before did so
     * for the other shape, so {@link #structureChecked} is withdrawn with it: nothing is virtualised again.
     */
    private void useCompletionChip(EntityPlayer aPlayer) {
        if (renderActive) {
            destroyRenderer();
        }
        secondFormUnlocked = true;
        structureChecked = false;
        aPlayer.setCurrentItemOrArmor(0, ItemUtils.depleteStack(aPlayer.getHeldItem(), 1));
        IGregTechTileEntity base = getBaseMetaTileEntity();
        if (!base.isServerSide()) return;
        markDirty();
        aPlayer.inventory.markDirty();
        // The shape changed under the controller: have it looked at within the next few ticks.
        mUpdated = true;
        // #tr tst.machine.MiracleTop.second_form.upgraded
        // # The controller now takes its second shape. Take the rings down and build the Gravity Sails.
        // #zh_CN 主机已切换为第二形态. 请拆下叠层环，搭建引力帆.
        aPlayer.addChatMessage(new ChatComponentText(TSTUtils.tr("tst.machine.MiracleTop.second_form.upgraded")));
    }

    /**
     * The mark of the completion chip on the controller as an item. A controller taken up in survival keeps it, and
     * set down again it takes its second shape at once, the way a Swelegfyr Blast Furnace keeps its tier and an
     * Industrial Macerator its own: GregTech hands the item's tag to {@link #initDefaultModes} on placing the
     * controller, and asks {@link #setItemNBT} for such a tag when it is taken up.
     */
    private static final String SECOND_FORM_ITEM_TAG = "secondFormUnlocked";

    @Override
    public void initDefaultModes(NBTTagCompound aNBT) {
        super.initDefaultModes(aNBT);
        if (aNBT != null) {
            secondFormUnlocked = aNBT.getBoolean(SECOND_FORM_ITEM_TAG);
        }
    }

    @Override
    public void setItemNBT(NBTTagCompound aNBT) {
        super.setItemNBT(aNBT);
        if (secondFormUnlocked) {
            aNBT.setBoolean(SECOND_FORM_ITEM_TAG, true);
        }
    }

    @Override
    public void addAdditionalTooltipInformation(ItemStack stack, List<String> tooltip) {
        super.addAdditionalTooltipInformation(stack, tooltip);
        if (stack.hasTagCompound() && stack.getTagCompound()
            .hasKey(SECOND_FORM_ITEM_TAG)) {
            // Right under the item name, so that a controller which has had its chip is told from one that has not at
            // a glance.
            // #tr tst.machine.MiracleTop.tooltip.second_form
            // # Upgraded to the second shape with the Completion Upgrade Chip
            // #zh_CN 已使用完备化升级芯片升级至第二形态
            tooltip.add(1, EnumChatFormatting.AQUA + TSTUtils.tr("tst.machine.MiracleTop.tooltip.second_form"));
        }
    }
    // endregion

    // region Dynamic Ring Rendering Lifecycle
    private boolean renderActive = false;
    // The settings of the first shape, as the config gives them until the player sets the machine's own.
    private boolean rendererDisabled = !settings().structureAnimation;
    private int renderedRings = 0;
    /**
     * Facing the carrier and the rings were virtualised under. Putting them back has to use it, not whatever the
     * controller faces by then. Null while the machine is solid, or for a machine virtualised before this was saved.
     */
    private ExtendedFacing renderedFacing = null;
    /**
     * The structure, solid or virtualised, passed its last check under the facing the controller has right now. This,
     * not {@code mMachine}, is what lets {@link #onPostTick} virtualise: GregTech keeps {@code mMachine} true for up
     * to 50 ticks after the controller was turned, and virtualising in that window hollows the rings out along the
     * new facing.
     */
    private boolean structureChecked = false;
    private float oddRingSpeed = (float) settings().ringSpeed;
    private float evenRingSpeed = (float) settings().ringSpeed;
    private boolean alternateDirection = settings().ringsAlternateDirection;
    private float barrierSpeed = (float) settings().barrierSpeed;
    private float barrierOpacity = settings().barrierOpacity / 100F;
    private float barrierScale = settings().barrierScale / 100F;
    private float barrierMembrane = settings().barrierMembrane / 100F;

    // region Second shape: parameters
    /**
     * Bounds of the settings of the second shape, for the settings to clamp what is entered by. The entries of
     * {@code Config} that give the defaults keep the same bounds, written out there.
     */
    public static final double MIN_SAILS_TURNING_SPEED = 0.0, MAX_SAILS_TURNING_SPEED = 10.0;
    public static final double MIN_AXIS_TILT = 0.0, MAX_AXIS_TILT = 180.0;
    public static final double MIN_AXIS_AZIMUTH = 0.0, MAX_AXIS_AZIMUTH = 360.0;
    public static final double MIN_TWIST_SPEED = 0.1, MAX_TWIST_SPEED = 30.0;
    public static final int MIN_TWIST_WAIT = 0, MAX_TWIST_WAIT = 72000;
    public static final double MIN_SPHERE_FIELD_OPACITY = 0.0, MAX_SPHERE_FIELD_OPACITY = 1.0;
    public static final double MIN_SPHERE_FIELD_SCALE = 0.25, MAX_SPHERE_FIELD_SCALE = 4.0;
    public static final double MIN_SPHERE_FIELD_MEMBRANE = 0.0, MAX_SPHERE_FIELD_MEMBRANE = 1.0;
    public static final double MIN_SPHERE_RADIUS = 0.5, MAX_SPHERE_RADIUS = 15.0;

    /**
     * Facing the carrier of the second shape goes by, whichever way the controller faces: the shape is the same from
     * every side.
     */
    public static final ExtendedFacing SECOND_FORM_FACING = ExtendedFacing.DEFAULT;

    // The force field sphere round the core. Speeds in degrees per tick; opacity, pattern size and film in shares.
    private float sphereFieldSpeed = (float) settings().sphereFieldSpeed;
    private float sphereFieldOpacity = settings().sphereFieldOpacity / 100F;
    private float sphereFieldScale = settings().sphereFieldScale / 100F;
    private float sphereFieldMembrane = settings().sphereFieldMembrane / 100F;
    private float sphereRadius = (float) settings().sphereRadius;
    // The turn of the whole about one axis through the middle of the bubble.
    private boolean sailsTurning = settings().sailsTurning;
    private float sailsTurningSpeed = (float) settings().sailsTurningSpeed;
    private float sailsTurningTilt = (float) settings().sailsTurningTilt;
    private float sailsTurningAzimuth = (float) settings().sailsTurningAzimuth;
    // The twists of the halves of the cube. Waits in ticks.
    private boolean sailsTwisting = settings().sailsTwisting;
    private float sailsTwistingSpeed = (float) settings().sailsTwistingSpeed;
    private boolean twistRandomWait = settings().sailsTwistRandomWait;
    private int twistWait = settings().sailsTwistWait;
    private int twistLeastWait = settings().sailsTwistLeastWait;
    private int twistLongestWait = settings().sailsTwistLongestWait;
    /**
     * World tick the sequence of twists runs from: the one the machine was virtualised at, or the one its twists were
     * last set at. Every client works the sequence out from this tick and the settings, so all of them see the same
     * twists.
     */
    private long twistStartTick;
    /**
     * How far the whole had turned, in degrees, at {@link #turnStartTick}. Switched off, this is where it stands;
     * switched on, it goes on from there, see {@link MiracleTopSailMotion#turnDegrees}.
     */
    private float sailsTurnAngle;
    /**
     * World tick the turn of the whole counts on from: the one the machine was virtualised at, or the one the turn was
     * last switched on or off, or its speed last set. The server notes it, and every client works out alike how far
     * the whole has turned since.
     */
    private long turnStartTick;
    // endregion

    public boolean isAnimationEnabled() {
        return !rendererDisabled;
    }

    public void setAnimationEnabled(boolean enabled) {
        boolean disable = !enabled;
        if (this.rendererDisabled == disable) return;
        this.rendererDisabled = disable;
        if (disable && renderActive) {
            destroyRenderer();
        }
    }

    public boolean isAlternateDirection() {
        return alternateDirection;
    }

    public void setAlternateDirection(boolean alternateDirection) {
        if (this.alternateDirection == alternateDirection) return;
        this.alternateDirection = alternateDirection;
        if (renderActive) {
            ensureRendererSynced();
        }
    }

    public double getOddRingSpeed() {
        return oddRingSpeed;
    }

    public void setOddRingSpeed(double speed) {
        float clamped = (float) Math.max(MIN_RING_SPEED, Math.min(MAX_RING_SPEED, speed));
        if (Float.compare(this.oddRingSpeed, clamped) == 0) return;
        this.oddRingSpeed = clamped;
        if (renderActive) {
            ensureRendererSynced();
        }
    }

    public double getEvenRingSpeed() {
        return evenRingSpeed;
    }

    public void setEvenRingSpeed(double speed) {
        float clamped = (float) Math.max(MIN_RING_SPEED, Math.min(MAX_RING_SPEED, speed));
        if (Float.compare(this.evenRingSpeed, clamped) == 0) return;
        this.evenRingSpeed = clamped;
        if (renderActive) {
            ensureRendererSynced();
        }
    }

    /** Turn of the force field per tick, in degrees. */
    public double getBarrierSpeed() {
        return barrierSpeed;
    }

    public void setBarrierSpeed(double speed) {
        float clamped = (float) Math.max(MIN_RING_SPEED, Math.min(MAX_RING_SPEED, speed));
        if (Float.compare(this.barrierSpeed, clamped) == 0) return;
        this.barrierSpeed = clamped;
        if (renderActive) {
            ensureRendererSynced();
        }
    }

    /** Share of the lattice's own alpha the force field is drawn with, 0 to 1. */
    public double getBarrierOpacity() {
        return barrierOpacity;
    }

    public void setBarrierOpacity(double opacity) {
        float clamped = (float) Math.max(MIN_BARRIER_OPACITY, Math.min(MAX_BARRIER_OPACITY, opacity));
        if (Float.compare(this.barrierOpacity, clamped) == 0) return;
        this.barrierOpacity = clamped;
        if (renderActive) {
            ensureRendererSynced();
        }
    }

    /** Size of the hexagons of the force field relative to the texture, 1 being as drawn. */
    public double getBarrierScale() {
        return barrierScale;
    }

    public void setBarrierScale(double scale) {
        float clamped = (float) Math.max(MIN_BARRIER_SCALE, Math.min(MAX_BARRIER_SCALE, scale));
        if (Float.compare(this.barrierScale, clamped) == 0) return;
        this.barrierScale = clamped;
        if (renderActive) {
            ensureRendererSynced();
        }
    }

    /** Alpha of the film between the lines of the lattice, 0 to 1. The force field opacity scales it along. */
    public double getBarrierMembrane() {
        return barrierMembrane;
    }

    public void setBarrierMembrane(double membrane) {
        float clamped = (float) Math.max(MIN_BARRIER_MEMBRANE, Math.min(MAX_BARRIER_MEMBRANE, membrane));
        if (Float.compare(this.barrierMembrane, clamped) == 0) return;
        this.barrierMembrane = clamped;
        if (renderActive) {
            ensureRendererSynced();
        }
    }

    // region Second shape: settings

    /** The value kept within its bounds. */
    private static float clamp(double value, double least, double longest) {
        return (float) Math.max(least, Math.min(longest, value));
    }

    /** The value kept within its bounds, as a whole number of ticks. */
    private static int clampTicks(double value) {
        return (int) clamp(value, MIN_TWIST_WAIT, MAX_TWIST_WAIT);
    }

    /**
     * The twists were set: their sequence begins anew at this tick. It has to be one tick for every client alike, so
     * it is the server that notes it, and the settings carry it to the clients from there.
     */
    private void twistsBeginAnew() {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        if (base != null && base.getWorld() != null && base.isServerSide()) {
            this.twistStartTick = base.getWorld()
                .getTotalWorldTime();
        }
        if (renderActive) {
            ensureRendererSynced();
        }
    }

    /**
     * Something the turn depends on is about to change, see {@link #anchorTheTurn(long)}: the turn is anchored at this
     * tick, the change is made, and only then are the carriers told. The order is the point. Told before the change
     * was made, they kept drawing the whole by what it was, a click behind: the switch seemed to do nothing, and the
     * whole stopped a click later, where the click before had left it.
     */
    private void changeTheTurn(Runnable change) {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        if (base != null && base.getWorld() != null && base.isServerSide()) {
            anchorTheTurn(
                base.getWorld()
                    .getTotalWorldTime());
        }
        change.run();
        if (renderActive) {
            ensureRendererSynced();
        }
    }

    /**
     * The turn is about to stop, or to go on at another speed: what the whole has turned by {@code tick} is kept as the
     * angle it stands at, and from here the turn counts on. So it stops where it is, goes on from there when switched
     * back on, and does not jump when its speed is set. The server works it out, for the same reason as with
     * {@link #twistsBeginAnew}.
     */
    private void anchorTheTurn(long tick) {
        this.sailsTurnAngle = (float) MiracleTopSailMotion
            .turnDegrees(this.sailsTurning, this.sailsTurningSpeed, this.sailsTurnAngle, this.turnStartTick, tick, 0F);
        this.turnStartTick = tick;
    }

    /** Turn of the force field sphere per tick, in degrees. */
    public double getSphereFieldSpeed() {
        return sphereFieldSpeed;
    }

    public void setSphereFieldSpeed(double speed) {
        float clamped = clamp(speed, MIN_RING_SPEED, MAX_RING_SPEED);
        if (Float.compare(this.sphereFieldSpeed, clamped) == 0) return;
        this.sphereFieldSpeed = clamped;
        if (renderActive) {
            ensureRendererSynced();
        }
    }

    /** Share of the lattice's own alpha the sphere is drawn with, 0 to 1. */
    public double getSphereFieldOpacity() {
        return sphereFieldOpacity;
    }

    public void setSphereFieldOpacity(double opacity) {
        float clamped = clamp(opacity, MIN_SPHERE_FIELD_OPACITY, MAX_SPHERE_FIELD_OPACITY);
        if (Float.compare(this.sphereFieldOpacity, clamped) == 0) return;
        this.sphereFieldOpacity = clamped;
        if (renderActive) {
            ensureRendererSynced();
        }
    }

    /** Size of the hexagons of the sphere relative to the texture, 1 being as drawn. */
    public double getSphereFieldScale() {
        return sphereFieldScale;
    }

    public void setSphereFieldScale(double scale) {
        float clamped = clamp(scale, MIN_SPHERE_FIELD_SCALE, MAX_SPHERE_FIELD_SCALE);
        if (Float.compare(this.sphereFieldScale, clamped) == 0) return;
        this.sphereFieldScale = clamped;
        if (renderActive) {
            ensureRendererSynced();
        }
    }

    /** Alpha of the film between the lines of the lattice of the sphere, 0 to 1. */
    public double getSphereFieldMembrane() {
        return sphereFieldMembrane;
    }

    public void setSphereFieldMembrane(double membrane) {
        float clamped = clamp(membrane, MIN_SPHERE_FIELD_MEMBRANE, MAX_SPHERE_FIELD_MEMBRANE);
        if (Float.compare(this.sphereFieldMembrane, clamped) == 0) return;
        this.sphereFieldMembrane = clamped;
        if (renderActive) {
            ensureRendererSynced();
        }
    }

    /** Radius of the force field sphere, in blocks. */
    public double getSphereRadius() {
        return sphereRadius;
    }

    public void setSphereRadius(double radius) {
        float clamped = clamp(radius, MIN_SPHERE_RADIUS, MAX_SPHERE_RADIUS);
        if (Float.compare(this.sphereRadius, clamped) == 0) return;
        this.sphereRadius = clamped;
        if (renderActive) {
            ensureRendererSynced();
        }
    }

    public boolean isSailsTurning() {
        return sailsTurning;
    }

    public void setSailsTurning(boolean turning) {
        if (this.sailsTurning == turning) return;
        // While it was turning, the whole stops where it has got to; switched on again, it goes on from there.
        changeTheTurn(() -> this.sailsTurning = turning);
    }

    /** Turn of the whole of the sails per tick, in degrees. */
    public double getSailsTurningSpeed() {
        return sailsTurningSpeed;
    }

    public void setSailsTurningSpeed(double speed) {
        float clamped = clamp(speed, MIN_SAILS_TURNING_SPEED, MAX_SAILS_TURNING_SPEED);
        if (Float.compare(this.sailsTurningSpeed, clamped) == 0) return;
        // By another speed the whole would jump to where that speed has it by now; it turns on from where it stands.
        changeTheTurn(() -> this.sailsTurningSpeed = clamped);
    }

    /** How far the axis the whole turns about leans from straight up, in degrees. */
    public double getSailsTurningTilt() {
        return sailsTurningTilt;
    }

    public void setSailsTurningTilt(double tilt) {
        float clamped = clamp(tilt, MIN_AXIS_TILT, MAX_AXIS_TILT);
        if (Float.compare(this.sailsTurningTilt, clamped) == 0) return;
        this.sailsTurningTilt = clamped;
        // About another axis the whole stands turned by as much as before: how far it has turned does not depend on
        // where the axis leans.
        if (renderActive) {
            ensureRendererSynced();
        }
    }

    /** Where the axis the whole turns about leans to, in degrees: 0 south, 90 west, 180 north, 270 east. */
    public double getSailsTurningAzimuth() {
        return sailsTurningAzimuth;
    }

    public void setSailsTurningAzimuth(double azimuth) {
        float clamped = clamp(azimuth, MIN_AXIS_AZIMUTH, MAX_AXIS_AZIMUTH);
        if (Float.compare(this.sailsTurningAzimuth, clamped) == 0) return;
        this.sailsTurningAzimuth = clamped;
        if (renderActive) {
            ensureRendererSynced();
        }
    }

    public boolean isSailsTwisting() {
        return sailsTwisting;
    }

    public void setSailsTwisting(boolean twisting) {
        if (this.sailsTwisting == twisting) return;
        this.sailsTwisting = twisting;
        twistsBeginAnew();
    }

    /** Turn of a twist per tick, in degrees. */
    public double getSailsTwistingSpeed() {
        return sailsTwistingSpeed;
    }

    public void setSailsTwistingSpeed(double speed) {
        float clamped = clamp(speed, MIN_TWIST_SPEED, MAX_TWIST_SPEED);
        if (Float.compare(this.sailsTwistingSpeed, clamped) == 0) return;
        this.sailsTwistingSpeed = clamped;
        twistsBeginAnew();
    }

    /** Whether twists wait a length drawn from a range, as against the one fixed length. */
    public boolean isTwistRandomWait() {
        return twistRandomWait;
    }

    public void setTwistRandomWait(boolean random) {
        if (this.twistRandomWait == random) return;
        this.twistRandomWait = random;
        twistsBeginAnew();
    }

    /** Ticks from one twist being done to the next beginning, when the wait is the fixed length. */
    public int getTwistWait() {
        return twistWait;
    }

    public void setTwistWait(double wait) {
        int clamped = clampTicks(wait);
        if (this.twistWait == clamped) return;
        this.twistWait = clamped;
        twistsBeginAnew();
    }

    public int getTwistLeastWait() {
        return twistLeastWait;
    }

    public void setTwistLeastWait(double wait) {
        int clamped = clampTicks(wait);
        if (this.twistLeastWait == clamped) return;
        this.twistLeastWait = clamped;
        twistsBeginAnew();
    }

    public int getTwistLongestWait() {
        return twistLongestWait;
    }

    public void setTwistLongestWait(double wait) {
        int clamped = clampTicks(wait);
        if (this.twistLongestWait == clamped) return;
        this.twistLongestWait = clamped;
        twistsBeginAnew();
    }

    // endregion

    /**
     * Cell of the invisible carrier block, for a machine standing with {@code facing}. The first shape keeps it in a
     * cell of the tube glass of the controller's ring, the second in the middle of the bubble, straight behind the
     * controller.
     */
    private ChunkCoordinates getRenderPos(ExtendedFacing facing) {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        int[] worldOffset = new int[3];
        int[] cell = secondFormUnlocked ? CARRIER_OFFSET
            : new int[] { CARRIER_OFFSET_A, CARRIER_OFFSET_B, CARRIER_OFFSET_C };
        facing.getWorldOffset(cell, worldOffset);
        return new ChunkCoordinates(
            base.getXCoord() + worldOffset[0],
            base.getYCoord() + worldOffset[1],
            base.getZCoord() + worldOffset[2]);
    }

    private void createRenderer() {
        World world = getBaseMetaTileEntity().getWorld();
        if (!(world instanceof WorldServer) || world.isRemote) return;

        boolean wasUpdateEnabled = RunnableMachineUpdate.isEnabled();
        RunnableMachineUpdate.setEnabled(false);
        try {
            if (secondFormUnlocked) {
                writeSecondForm(getExtendedFacing(), true, world);
            } else {
                for (int i = 0; i < this.amountRings; i++) {
                    buildPiece(
                        STRUCTURE_PIECE_RING_AIR,
                        null,
                        false,
                        baseHorizontalOffSet,
                        baseVerticalOffSet,
                        baseDepthOffSet - i * 8);
                }
                // The quantum glass around the centre column gives way to the force field the client draws there. The
                // controller's ring only has the five slices behind its casing plate, and the last ring is the end cap
                // and
                // has no tube at all, hence one shape for the first ring and none for the last. The first of these
                // pieces
                // puts the carrier in place of one glass cell.
                for (int i = 0; i < tubeRingCount(this.amountRings); i++) {
                    buildPiece(
                        i == 0 ? STRUCTURE_PIECE_TUBE_AIR : STRUCTURE_PIECE_MIDDLE_TUBE_AIR,
                        null,
                        false,
                        baseHorizontalOffSet,
                        baseVerticalOffSet,
                        baseDepthOffSet - i * 8);
                }
            }
        } finally {
            RunnableMachineUpdate.setEnabled(wasUpdateEnabled);
        }

        this.renderedRings = secondFormUnlocked ? 0 : this.amountRings;
        this.renderedFacing = getExtendedFacing();
        this.renderActive = true;
        // The twists and the turn of the second shape start now, so that every client sees them from the beginning.
        if (secondFormUnlocked) {
            this.twistStartTick = world.getTotalWorldTime();
            // The whole goes on turning from where it had got to while it was solid.
            anchorTheTurn(this.twistStartTick);
        }
        syncRenderTileEntity(getRenderPos(this.renderedFacing));
    }

    private void destroyRenderer() {
        World world = getBaseMetaTileEntity().getWorld();
        if (world == null || world.isRemote) return;

        // Every position below follows the facing the rings were virtualised under. The current facing would do as
        // long as the controller stands still, but once it has been turned it points at cells that were never part of
        // the machine: the rings would be rebuilt through foreign blocks. The carrier goes with the tube: it stands in
        // one of its cells, and the glass is written back over it.
        ExtendedFacing facing = renderFacing();

        int ringsToRestore = this.renderedRings > 0 ? this.renderedRings : this.amountRings;
        boolean wasUpdateEnabled = RunnableMachineUpdate.isEnabled();
        RunnableMachineUpdate.setEnabled(false);
        try {
            if (secondFormUnlocked) {
                // Cell by cell under the facing the sails were virtualised under, whichever way the controller faces
                // by now: the second shape is written the same way going out and coming back.
                writeSecondForm(facing, false, world);
            } else if (facing.equals(getExtendedFacing())) {
                for (int i = 0; i < ringsToRestore; i++) {
                    buildPiece(
                        STRUCTURE_PIECE_RING,
                        null,
                        false,
                        baseHorizontalOffSet,
                        baseVerticalOffSet,
                        baseDepthOffSet - i * 8);
                }
                for (int i = 0; i < tubeRingCount(ringsToRestore); i++) {
                    buildPiece(
                        i == 0 ? STRUCTURE_PIECE_TUBE : STRUCTURE_PIECE_MIDDLE_TUBE,
                        null,
                        false,
                        baseHorizontalOffSet,
                        baseVerticalOffSet,
                        baseDepthOffSet - i * 8);
                }
            } else {
                restoreRingsUnder(facing, ringsToRestore, world);
            }
        } finally {
            RunnableMachineUpdate.setEnabled(wasUpdateEnabled);
        }

        this.renderActive = false;
        this.renderedRings = 0;
        this.renderedFacing = null;
    }

    /**
     * Puts the rings and the tube glass back for a controller that was turned after virtualising them. StructureLib
     * only builds along the current facing, so this walks the cells under the recorded one directly, with the same
     * cells and block update flag {@code buildPiece} uses.
     */
    private void restoreRingsUnder(ExtendedFacing facing, int rings, World world) {
        for (int ring = 0; ring < rings; ring++) {
            restoreShapeUnder(facing, ring, RING_SHAPE, world);
        }
        for (int ring = 0; ring < tubeRingCount(rings); ring++) {
            restoreShapeUnder(facing, ring, ring == 0 ? TUBE_MAIN : TUBE_MIDDLE, world);
        }
    }

    private void restoreShapeUnder(ExtendedFacing facing, int ring, String[][] shape, World world) {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        for (int b = 0; b < shape.length; b++) {
            for (int c = 0; c < shape[b].length; c++) {
                for (int a = 0; a < shape[b][c].length(); a++) {
                    char symbol = shape[b][c].charAt(a);
                    if (symbol == AIR) continue;
                    int[] offset = ringCellOffset(facing, ring, a, b, c);
                    Pair<Block, Integer> block = ringBlock(symbol);
                    world.setBlock(
                        base.getXCoord() + offset[0],
                        base.getYCoord() + offset[1],
                        base.getZCoord() + offset[2],
                        block.getLeft(),
                        block.getRight(),
                        2);
                }
            }
        }
    }

    /** Rings that carry tube glass: every ring but the end cap. A formed machine always has the controller's ring. */
    private static int tubeRingCount(int rings) {
        return Math.max(rings, 2) - 1;
    }

    /**
     * Block of a cell of the second shape by its symbol: what the structure check looks for there, and what putting
     * the shape back writes.
     */
    private static Pair<Block, Integer> secondFormBlock(char symbol) {
        return switch (symbol) {
            case SKELETON -> Pair.of((Block) sBlockCasingsTT, 4);
            case CONSTRICTOR -> Pair.of(TstBlocks.MetaBlockGlow01, 1);
            case BOUNDARY_CONSTRICTOR -> Pair.of(TstBlocks.MetaBlockGlow01, 2);
            case IRIS -> Pair.of(TstBlocks.MetaBlockGlass01, 1);
            case BEAM -> Pair.of(TstBlocks.MetaBlockGlow01, 3);
            case SINGULARITY -> Pair.of(TstBlocks.MetaBlockGlow01, 4);
            default -> throw new IllegalArgumentException("no block for the cell '" + symbol + "' of the second shape");
        };
    }

    /**
     * Takes the second shape out of the world for the animation, or puts it back, for a controller facing
     * {@code facing}. Taken out, the eight sails and the bubble are gone and the carrier stands in the middle of the
     * room the bubble leaves; put back, every block of them is written over whatever came to stand in its cell since.
     * The frame, the rods, the gap and the controller are not touched either way.
     * <p>
     * Written cell by cell rather than piece by piece. The core piece counts cells a hatch may stand in among its
     * own, and building the piece would put casing there over the hatch. And a restore has to follow the facing the
     * shape was virtualised under, which the pieces only follow while the controller still faces that way.
     */
    private void writeSecondForm(ExtendedFacing facing, boolean takenOut, World world) {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        int x = base.getXCoord(), y = base.getYCoord(), z = base.getZCoord();
        int[] cell = new int[3], at = new int[3];
        Pair<Block, Integer> waveguide = Pair
            .of(Casings.ElectromagneticWaveguide.getBlock(), Casings.ElectromagneticWaveguide.getBlockMeta());
        Pair<Block, Integer> carrier = Pair.of(TstBlocks.BlockMiracleTopRender, 0);
        Pair<Block, Integer> empty = Pair.of((Block) Blocks.air, 0);
        for (int b = 0; b < CORE_SHAPE.length; b++) {
            for (int c = 0; c < CORE_SHAPE[b].length; c++) {
                for (int a = 0; a < CORE_SHAPE[b][c].length(); a++) {
                    if (CORE_SHAPE[b][c].charAt(a) != BUBBLE) continue;
                    cell[0] = a - CORE_OFFSET[0];
                    cell[1] = b - CORE_OFFSET[1];
                    cell[2] = c - CORE_OFFSET[2];
                    facing.getWorldOffset(cell, at);
                    // The middle cell of the bubble is where the carrier stands while the shape is taken out.
                    boolean middle = a == CARRIER_CELL && b == CARRIER_CELL && c == CARRIER_CELL;
                    Pair<Block, Integer> block = !takenOut ? waveguide : middle ? carrier : empty;
                    world.setBlock(x + at[0], y + at[1], z + at[2], block.getLeft(), block.getRight(), 2);
                }
            }
        }
        for (int sail = 0; sail < SAILS.length; sail++) {
            String[][] shape = SAILS[sail];
            int[] offsets = sailOffset(sail);
            for (int b = 0; b < shape.length; b++) {
                for (int c = 0; c < shape[b].length; c++) {
                    for (int a = 0; a < shape[b][c].length(); a++) {
                        char symbol = shape[b][c].charAt(a);
                        if (symbol == AIR) continue;
                        cell[0] = a - offsets[0];
                        cell[1] = b - offsets[1];
                        cell[2] = c - offsets[2];
                        facing.getWorldOffset(cell, at);
                        // A blank cell is left alone both ways: a block that stands there was never the machine's.
                        Pair<Block, Integer> block = takenOut ? empty : secondFormBlock(symbol);
                        world.setBlock(x + at[0], y + at[1], z + at[2], block.getLeft(), block.getRight(), 2);
                    }
                }
            }
        }
    }

    /** Facing the carrier and the rings belong to: the one they were virtualised under. */
    private ExtendedFacing renderFacing() {
        return renderedFacing != null ? renderedFacing : getExtendedFacing();
    }

    /**
     * Hands the carrier the current parameters. Nothing here places a carrier: the structure check is what keeps it in
     * its cell, see {@link com.Nxer.TwistSpaceTechnology.common.block.BlockMiracleTopRender}, so a missing one is
     * its business, not a setter's.
     */
    private void ensureRendererSynced() {
        World world = getBaseMetaTileEntity().getWorld();
        if (world == null || world.isRemote) return;
        syncRenderTileEntity(getRenderPos(renderFacing()));
    }

    private void syncRenderTileEntity(ChunkCoordinates pos) {
        World world = getBaseMetaTileEntity().getWorld();
        if (world == null) return;
        TileEntity te = world.getTileEntity(pos.posX, pos.posY, pos.posZ);
        if (!(te instanceof TileMiracleTopRender renderTile)) return;
        // The carrier is told where its controller stands, for the day something from outside takes it: see
        // BlockMiracleTopRender.
        IGregTechTileEntity base = getBaseMetaTileEntity();
        renderTile.setHost(base.getXCoord(), base.getYCoord(), base.getZCoord());
        if (secondFormUnlocked) {
            renderTile.setSecondFormParameters(
                renderFacing(),
                this.sphereFieldSpeed,
                this.sphereFieldOpacity,
                this.sphereFieldScale,
                this.sphereFieldMembrane,
                this.sphereRadius,
                this.sailsTurning,
                this.sailsTurningSpeed,
                this.sailsTurningTilt,
                this.sailsTurningAzimuth,
                this.sailsTwisting,
                this.sailsTwistingSpeed,
                this.twistRandomWait,
                this.twistWait,
                this.twistLeastWait,
                this.twistLongestWait,
                this.twistStartTick,
                this.turnStartTick,
                this.sailsTurnAngle);
            return;
        }
        renderTile.setRenderParameters(
            this.renderedRings,
            renderFacing(),
            this.oddRingSpeed,
            this.evenRingSpeed,
            this.alternateDirection,
            this.barrierSpeed,
            this.barrierOpacity,
            this.barrierScale,
            this.barrierMembrane);
    }

    @Override
    public boolean isFlipChangeAllowed() {
        if (mMachine || renderActive) return false;
        return super.isFlipChangeAllowed();
    }

    @Override
    public boolean isRotationChangeAllowed() {
        if (mMachine || renderActive) return false;
        return super.isRotationChangeAllowed();
    }

    @Override
    public void onPostTick(IGregTechTileEntity aBaseMetaTileEntity, long aTick) {
        super.onPostTick(aBaseMetaTileEntity, aTick);
        // structureChecked rather than mMachine alone: see the field.
        if (aBaseMetaTileEntity.isServerSide() && structureChecked && mMachine && !renderActive && !rendererDisabled) {
            // Whether the rings may be hollowed out is settled by a check made at this very moment, not by the last
            // one: structure checks run only when something sets them going, and the world may have changed since in
            // a way the controller never heard of. The rings give way on the strength of this one alone. A machine
            // that fails it is unformed like any other, and every block stays where it is.
            if (checkStructure(true, aBaseMetaTileEntity)) {
                createRenderer();
            }
        }
    }

    @Override
    public boolean onWrenchRightClick(ForgeDirection side, ForgeDirection wrenchingSide, EntityPlayer entityPlayer,
        float aX, float aY, float aZ, ItemStack aTool) {
        // GregTech turns the controller inside the super call, and the structure check that unforms the machine only
        // follows up to 50 ticks later. Put the solid rings back now, while the controller still points the way they
        // were built in; that later check then unforms the machine exactly like it does for any other multi.
        // A click on the front face rotates the controller in place instead; that path is closed while formed, see
        // isRotationChangeAllowed.
        if (renderActive && wrenchingSide != getBaseMetaTileEntity().getFrontFacing()
            && getBaseMetaTileEntity().isValidFacing(wrenchingSide)) {
            destroyRenderer();
        }
        return super.onWrenchRightClick(side, wrenchingSide, entityPlayer, aX, aY, aZ, aTool);
    }

    @Override
    public void onFacingChange() {
        super.onFacingChange();
        // Whatever passed a check before did so under the old facing. Nothing is virtualised again until the structure
        // has passed a check under the new one.
        structureChecked = false;
        // The controller got turned while the rings were still virtualised, on a path that does not go through
        // onWrenchRightClick. Put them back where they came from.
        if (renderActive) {
            destroyRenderer();
        }
    }

    @Override
    public void onBlockDestroyed() {
        super.onBlockDestroyed();
        if (renderActive) {
            destroyRenderer();
        }
    }

    @Override
    public void onScrewdriverRightClick(ForgeDirection side, EntityPlayer aPlayer, float aX, float aY, float aZ,
        ItemStack aTool) {
        if (rendererDisabled) {
            rendererDisabled = false;
            // #tr tst.machine.MiracleTop.animation.enabled
            // # Dynamic structure animation enabled.
            // #zh_CN 动态结构动画已开启.
            aPlayer.addChatMessage(new ChatComponentText(TSTUtils.tr("tst.machine.MiracleTop.animation.enabled")));
        } else {
            rendererDisabled = true;
            if (renderActive) {
                destroyRenderer();
            }
            // #tr tst.machine.MiracleTop.animation.disabled
            // # Dynamic structure animation disabled.
            // #zh_CN 动态结构动画已关闭.
            aPlayer.addChatMessage(new ChatComponentText(TSTUtils.tr("tst.machine.MiracleTop.animation.disabled")));
        }
    }
    // endregion

    // region Processing Logic
    public static final UITexture[] tMachineModeIcons = new UITexture[] {
        GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_COMPRESSING, GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_BENDING };

    public int amountRings = 1;

    @Override
    public RecipeMap<?> getRecipeMap() {
        return machineMode == 0 ? GTCMRecipe.MiracleTopRecipeMap : GTCMRecipe.QuantumInversionRecipeMap;
    }

    @NotNull
    @Override
    public Collection<RecipeMap<?>> getAvailableRecipeMaps() {
        return Arrays.asList(GTCMRecipe.MiracleTopRecipeMap, GTCMRecipe.QuantumInversionRecipeMap);
    }

    @Override
    public int totalMachineMode() {
        return 2;
    }

    @Override
    public UITexture[] getMachineModeIcons() {
        return tMachineModeIcons;
    }

    @Override
    public String getMachineModeName() {
        // #tr tst.machine.MiracleTop.mode.0
        // # Mode: Miracle Top (Circuit Assembler)
        // #zh_CN 电路装配模式

        // #tr tst.machine.MiracleTop.mode.1
        // # Mode: Gravitation Inversion
        // #zh_CN 引力逆变模式
        return StatCollector.translateToLocal("tst.machine.MiracleTop.mode." + machineMode);
    }

    /**
     * The processing logic of the wireless base as it is written there, with one check more: a recipe that takes the
     * Completion Upgrade is refused outside the second shape, and the controller says so.
     */
    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new GTCM_ProcessingLogic() {

            @NotNull
            @Override
            public CheckRecipeResult process() {
                setEuModifier(getEuModifier());
                setSpeedBonus(getSpeedBonus());
                setOverclockType(
                    isEnablePerfectOverclock() ? OverclockType.PerfectOverclock : OverclockType.NormalOverclock);
                return super.process();
            }

            @Nonnull
            @Override
            protected OverclockCalculator createOverclockCalculator(@Nonnull GTRecipe recipe) {
                return wirelessMode ? OverclockCalculator.ofNoOverclock(recipe)
                    : super.createOverclockCalculator(recipe);
            }

            @Nonnull
            @Override
            protected CheckRecipeResult validateRecipe(@Nonnull GTRecipe recipe) {
                if (!wirelessMode && recipe.getMetadataOrDefault(CompletionUpgradeRequiredKey.INSTANCE, false)) {
                    return REQUIRES_COMPLETION_UPGRADE;
                }
                return super.validateRecipe(recipe);
            }
        }.setMaxParallelSupplier(this::getTrueParallel);
    }

    /** What the controller answers when its first shape is given a recipe that takes the Completion Upgrade. */
    // #tr GT5U.gui.text.recipe_result.tst.requires_completion_upgrade
    // # Requires the Completion Upgrade (second shape) to run this recipe
    // #zh_CN 需要完备化升级（第二形态）才能运行此配方
    private static final CheckRecipeResult REQUIRES_COMPLETION_UPGRADE = SimpleCheckRecipeResult
        .ofFailure(CompletionUpgradeRequiredKey.RESULT_KEY);

    // Wireless mode: the parallel has no limit, a batch takes a fixed time whatever the recipe, and the EU comes from
    // the owner's wireless network at the recipe's own numbers. So there is nothing there to speed up, to discount or
    // to overclock.
    @Override
    public int getMaxParallelRecipes() {
        return wirelessMode ? Integer.MAX_VALUE : super.getMaxParallelRecipes();
    }

    @Override
    protected float getEuModifier() {
        return wirelessMode ? 1 : super.getEuModifier();
    }

    @Override
    protected float getSpeedBonus() {
        return wirelessMode ? 1 : super.getSpeedBonus();
    }

    @Override
    protected boolean isEnablePerfectOverclock() {
        return !wirelessMode && super.isEnablePerfectOverclock();
    }

    @Override
    public int getWirelessModeProcessingTime() {
        return settings().wirelessBatchTicks;
    }

    /** How the controller tells the player it is in wireless mode, and how long a batch takes there. */
    // #tr tst.machine.MiracleTop.info.wireless_mode
    // # Wireless mode: %s ticks per batch
    // #zh_CN 无线模式：每批 %s tick
    @Override
    public String[] getInfoData() {
        String[] origin = super.getInfoData();
        String[] ret = new String[origin.length + 1];
        System.arraycopy(origin, 0, ret, 0, origin.length);
        ret[origin.length] = wirelessMode
            ? TSTUtils.tr("tst.machine.MiracleTop.info.wireless_mode", settings().wirelessBatchTicks)
            : Message.SPEED_MULTIPLIER.scan(String.valueOf(amountRings * settings().speedPerRing));
        return ret;
    }
    // endregion

    // region NBT
    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);
        aNBT.setByte("mode", (byte) machineMode);
        aNBT.setInteger("amountRings", amountRings);
        aNBT.setBoolean("renderActive", renderActive);
        aNBT.setBoolean("rendererDisabled", rendererDisabled);
        aNBT.setInteger("renderedRings", renderedRings);
        if (renderedFacing != null) aNBT.setInteger("renderedFacing", renderedFacing.ordinal());
        aNBT.setFloat("oddRingSpeed", oddRingSpeed);
        aNBT.setFloat("evenRingSpeed", evenRingSpeed);
        aNBT.setBoolean("alternateDirection", alternateDirection);
        aNBT.setFloat("barrierSpeed", barrierSpeed);
        aNBT.setFloat("barrierOpacity", barrierOpacity);
        aNBT.setFloat("barrierScale", barrierScale);
        aNBT.setFloat("barrierMembrane", barrierMembrane);
        aNBT.setBoolean("secondFormUnlocked", secondFormUnlocked);
        aNBT.setFloat("sphereFieldSpeed", sphereFieldSpeed);
        aNBT.setFloat("sphereFieldOpacity", sphereFieldOpacity);
        aNBT.setFloat("sphereFieldScale", sphereFieldScale);
        aNBT.setFloat("sphereFieldMembrane", sphereFieldMembrane);
        aNBT.setFloat("sphereRadius", sphereRadius);
        aNBT.setBoolean("sailsTurning", sailsTurning);
        aNBT.setFloat("sailsTurningSpeed", sailsTurningSpeed);
        aNBT.setFloat("sailsTurningTilt", sailsTurningTilt);
        aNBT.setFloat("sailsTurningAzimuth", sailsTurningAzimuth);
        aNBT.setBoolean("sailsTwisting", sailsTwisting);
        aNBT.setFloat("sailsTwistingSpeed", sailsTwistingSpeed);
        aNBT.setBoolean("twistRandomWait", twistRandomWait);
        aNBT.setInteger("twistWait", twistWait);
        aNBT.setInteger("twistLeastWait", twistLeastWait);
        aNBT.setInteger("twistLongestWait", twistLongestWait);
        aNBT.setLong("twistStartTick", twistStartTick);
        aNBT.setLong("turnStartTick", turnStartTick);
        aNBT.setFloat("sailsTurnAngle", sailsTurnAngle);
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);
        machineMode = aNBT.getByte("mode");
        amountRings = aNBT.getInteger("amountRings");
        renderActive = aNBT.getBoolean("renderActive");
        rendererDisabled = aNBT.hasKey("rendererDisabled") ? aNBT.getBoolean("rendererDisabled")
            : !settings().structureAnimation;
        renderedRings = aNBT.getInteger("renderedRings");
        int facing = aNBT.getInteger("renderedFacing");
        renderedFacing = renderActive && facing >= 0 && facing < ExtendedFacing.VALUES.length
            ? ExtendedFacing.VALUES[facing]
            : null;
        // A machine saved before a setting of the first shape existed starts with the one the config gives.
        oddRingSpeed = aNBT.hasKey("oddRingSpeed") ? aNBT.getFloat("oddRingSpeed") : (float) settings().ringSpeed;
        evenRingSpeed = aNBT.hasKey("evenRingSpeed") ? aNBT.getFloat("evenRingSpeed") : (float) settings().ringSpeed;
        alternateDirection = aNBT.hasKey("alternateDirection") ? aNBT.getBoolean("alternateDirection")
            : settings().ringsAlternateDirection;
        barrierSpeed = aNBT.hasKey("barrierSpeed") ? aNBT.getFloat("barrierSpeed") : (float) settings().barrierSpeed;
        barrierOpacity = aNBT.hasKey("barrierOpacity") ? aNBT.getFloat("barrierOpacity")
            : settings().barrierOpacity / 100F;
        barrierScale = aNBT.hasKey("barrierScale") ? aNBT.getFloat("barrierScale") : settings().barrierScale / 100F;
        barrierMembrane = aNBT.hasKey("barrierMembrane") ? aNBT.getFloat("barrierMembrane")
            : settings().barrierMembrane / 100F;
        secondFormUnlocked = aNBT.getBoolean("secondFormUnlocked");
        // A machine saved before the second shape had settings keeps the ones it starts with.
        sphereFieldSpeed = aNBT.hasKey("sphereFieldSpeed") ? aNBT.getFloat("sphereFieldSpeed")
            : (float) settings().sphereFieldSpeed;
        sphereFieldOpacity = aNBT.hasKey("sphereFieldOpacity") ? aNBT.getFloat("sphereFieldOpacity")
            : settings().sphereFieldOpacity / 100F;
        sphereFieldScale = aNBT.hasKey("sphereFieldScale") ? aNBT.getFloat("sphereFieldScale")
            : settings().sphereFieldScale / 100F;
        sphereFieldMembrane = aNBT.hasKey("sphereFieldMembrane") ? aNBT.getFloat("sphereFieldMembrane")
            : settings().sphereFieldMembrane / 100F;
        sphereRadius = aNBT.hasKey("sphereRadius") ? aNBT.getFloat("sphereRadius") : (float) settings().sphereRadius;
        sailsTurning = aNBT.hasKey("sailsTurning") ? aNBT.getBoolean("sailsTurning") : settings().sailsTurning;
        sailsTurningSpeed = aNBT.hasKey("sailsTurningSpeed") ? aNBT.getFloat("sailsTurningSpeed")
            : (float) settings().sailsTurningSpeed;
        sailsTurningTilt = aNBT.hasKey("sailsTurningTilt") ? aNBT.getFloat("sailsTurningTilt")
            : (float) settings().sailsTurningTilt;
        sailsTurningAzimuth = aNBT.hasKey("sailsTurningAzimuth") ? aNBT.getFloat("sailsTurningAzimuth")
            : (float) settings().sailsTurningAzimuth;
        sailsTwisting = aNBT.hasKey("sailsTwisting") ? aNBT.getBoolean("sailsTwisting") : settings().sailsTwisting;
        sailsTwistingSpeed = aNBT.hasKey("sailsTwistingSpeed") ? aNBT.getFloat("sailsTwistingSpeed")
            : (float) settings().sailsTwistingSpeed;
        twistRandomWait = aNBT.hasKey("twistRandomWait") ? aNBT.getBoolean("twistRandomWait")
            : settings().sailsTwistRandomWait;
        twistWait = aNBT.hasKey("twistWait") ? aNBT.getInteger("twistWait") : settings().sailsTwistWait;
        twistLeastWait = aNBT.hasKey("twistLeastWait") ? aNBT.getInteger("twistLeastWait")
            : settings().sailsTwistLeastWait;
        twistLongestWait = aNBT.hasKey("twistLongestWait") ? aNBT.getInteger("twistLongestWait")
            : settings().sailsTwistLongestWait;
        twistStartTick = aNBT.getLong("twistStartTick");
        turnStartTick = aNBT.getLong("turnStartTick");
        sailsTurnAngle = aNBT.getFloat("sailsTurnAngle");
    }

    @Override
    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        return new TST_Gui_MiracleTop(this).withMachineModeIcons(getMachineModeIcons());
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
            casingTexturePages[0][12],
            OVERLAY_DTPF_OFF,
            OVERLAY_DTPF_OFF_GLOW,
            OVERLAY_DTPF_ON,
            OVERLAY_FUSION1_GLOW);
    }
    // endregion

    // region Tooltip
    /**
     * Four parts: what the controller is, the first shape, the upgrade to the second shape, and the second shape. The
     * structure guide names the blocks of both shapes; GregTech shows it while LSHIFT is held and writes the lines
     * about holding the key, the hint blocks and the hologram projector itself. The figures come from
     * {@link MiracleTopTooltipNumbers} and the configuration, so the text follows them.
     */
    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        final TSTMultiblockTooltipBuilder tt = new TSTMultiblockTooltipBuilder();
        // One step of indentation more than GregTech gives a structure line.
        final String indent = "   ";
        // spotless:off
        // The two lines on hatch slots stand in the text and again in the structure guide.
        // #tr tst.machine.MiracleTop.tooltip.info.10
        // # Hatch slots: the §e%1$s§7 blocks around the controller, or the §e%2$s§7 on the rear end cap.
        // #zh_CN 仓室位置: 主机周围的 §e%1$s§7 格, 或末尾结构尾端面的 §e%2$s§7 格.
        final String hatchSlotsFirstShape = TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.10",
            MiracleTopTooltipNumbers.hatchCellsRoundController(), MiracleTopTooltipNumbers.hatchCellsOnEndCap());
        // #tr tst.machine.MiracleTop.tooltip.info.15
        // # Hatch slots: the §e%1$s§7 Molecular Casing blocks of the core frame, and the §e%2$s§7 rods.
        // #zh_CN 仓室位置: 中心框架 §e%1$s§7 格分子机械方块位置, 以及 §e%2$s§7 根连杆.
        final String hatchSlotsSecondShape = TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.15",
            MiracleTopTooltipNumbers.frameHatchCells(), MiracleTopTooltipNumbers.rodCells());

        // 1. What the controller is.
        // #tr tst.machine.MiracleTop.tooltip.machine_type
        // # Circuit Assembler/Gravitation Breaker
        // #zh_CN 电路组装机/引力驱使核心
        tt.addMachineType(TSTUtils.tr("tst.machine.MiracleTop.tooltip.machine_type"))
            // #tr tst.machine.MiracleTop.tooltip.controller
            // # Controller block for the Miracle Top.
            // #zh_CN 奇迹顶点的控制器方块.
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.controller"))
            // #tr tst.machine.MiracleTop.tooltip.info.01
            // # §dI never think about the future, because it will come sooner or later.
            // #zh_CN §d我从不思考未来, 因为未来迟早会来.
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.01"))
            // #tr tst.machine.MiracleTop.tooltip.info.02
            // # For absolute precision and efficiency, please abandon traditional manufacturing methods.
            // #zh_CN 为了绝对的精准和高效, 请放弃传统的制造思路.
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.02"))
            // #tr tst.machine.MiracleTop.tooltip.info.03
            // # Right-click controller with a screwdriver to toggle dynamic structure animation.
            // #zh_CN 使用螺丝刀右键控制器可开关动态结构动画.
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.03"))
            .addSeparator()
            // 2. The first shape.
            // #tr tst.machine.MiracleTop.tooltip.info.04
            // # §e§lFirst shape · Stacked Rings
            // #zh_CN §e§l第一形态 · 叠层环
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.04"))
            // #tr tst.machine.MiracleTop.tooltip.info.05
            // # The machine consists of a ring section and a conveying section.
            // #zh_CN 整个机器由环部分和传输部分组成.
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.05"))
            // #tr tst.machine.MiracleTop.tooltip.info.06
            // # The number of rings is variable:  Maximum §6%1$s§7 rings, Minimum §6%2$s§7 rings (the first and the last).
            // #zh_CN 环的数量是可变的:  最多§6%1$s§7环, 最少§6%2$s§7环(第一个环和最后一个环).
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.06",
                MiracleTopRingGeometry.MAX_RINGS, MiracleTopRingGeometry.MIN_RINGS))
            // #tr tst.machine.MiracleTop.tooltip.info.07
            // # Total speed multiplier is equal to §c%s%%§7 x num of rings.
            // #zh_CN 速度倍率 = 环数 x §c%s%%§7.
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.07",
                MiracleTopTooltipNumbers.speedPercent(settings().speedPerRing)))
            // #tr tst.machine.MiracleTop.tooltip.info.08
            // # Enable Perfect overclock when num of rings >= §c%s§7.
            // #zh_CN 环数大于等于§c%s§7时开启无损超频.
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.08",
                settings().perfectOverclockRings))
            // #tr tst.machine.MiracleTop.tooltip.info.09
            // # §b%sx§7 Parallel per Ring.
            // #zh_CN 每环 §b%sx§7 并行.
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.09", settings().parallelPerRing))
            .addInfo(hatchSlotsFirstShape);

        // 3. The upgrade to the second shape, between two separator lines.
        tt.addSeparator();
        // #tr tst.machine.MiracleTop.tooltip.info.11
        // # Use the §e§lMiracle Top Completion Upgrade Chip§r§7 to upgrade the machine to its second shape.
        // #zh_CN 使用§e§l奇迹顶点完备化升级芯片§r§7将机器升级至第二形态.
        tt.addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.11"))
            // #tr tst.machine.MiracleTop.tooltip.info.12
            // # §8Hold the chip and right-click the controller block to upgrade; the upgrade is irreversible.
            // #zh_CN §8手持升级芯片右键主机方块进行不可逆的升级.
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.12"));
        tt.addSeparator();

        // 4. The second shape.
        // #tr tst.machine.MiracleTop.tooltip.info.13
        // # §e§lSecond shape · Gravity Sails
        // #zh_CN §e§l第二形态 · 引力帆
        tt.addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.13"))
            // #tr tst.machine.MiracleTop.tooltip.info.14
            // # A core holding the spatial bubble, with eight Gravity Sails round it.
            // #zh_CN 包着空间泡的核心与环绕它的八片引力帆.
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.14"))
            .addInfo(hatchSlotsSecondShape)
            // #tr tst.machine.MiracleTop.tooltip.info.16
            // # §bWireless mode§7: uses energy straight from the wireless EU network.
            // #zh_CN §b无线模式§7: 直接使用无线电网中的能量.
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.16"))
            // #tr tst.machine.MiracleTop.tooltip.info.17
            // # Each run takes a fixed §e%ss§7, unlimited parallel, across recipes.
            // #zh_CN 每次运行固定耗时 §e%ss§7, 无限并行, 跨配方并行.
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.17",
                MiracleTopTooltipNumbers.seconds(settings().wirelessBatchTicks)))
            // #tr tst.machine.MiracleTop.tooltip.info.18
            // # Recipes that take the Completion Upgrade run in this shape only.
            // #zh_CN 需要完备化升级的配方只能在此形态下运行.
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.18"));

        // Structure guide, shown while LSHIFT is held. Both shapes go by their size, the first as a formula in n.
        // #tr tst.machine.MiracleTop.tooltip.structure.01
        // # (first shape)
        // #zh_CN (第一形态)
        final String firstShapeTag = TSTUtils.tr("tst.machine.MiracleTop.tooltip.structure.01");
        // #tr tst.machine.MiracleTop.tooltip.structure.02
        // # (second shape)
        // #zh_CN (第二形态)
        final String secondShapeTag = TSTUtils.tr("tst.machine.MiracleTop.tooltip.structure.02");
        final int secondShapeSize = MiracleTopTooltipNumbers.secondShapeSize();
        tt.beginColoredStructureBlock(
            EnumChatFormatting.GOLD + "(" + MiracleTopRingGeometry.RING_DEPTH + "+"
                + MiracleTopRingGeometry.RING_DEPTH_STEP + EnumChatFormatting.GREEN + "n" + EnumChatFormatting.GOLD
                + ")x" + MiracleTopRingGeometry.RING_SIZE + "x" + MiracleTopRingGeometry.RING_SIZE
                + EnumChatFormatting.GRAY + " " + firstShapeTag + EnumChatFormatting.GRAY + ", "
                + EnumChatFormatting.GOLD + secondShapeSize + "x" + secondShapeSize + "x" + secondShapeSize
                + EnumChatFormatting.GRAY + " " + secondShapeTag,
            false);
        // #tr tst.machine.MiracleTop.tooltip.structure.03
        // # front center of the first shape; on the outward face of the core in the second
        // #zh_CN 第一形态在前端面中央, 第二形态在核心朝外一面的中央
        tt.addController(TSTUtils.tr("tst.machine.MiracleTop.tooltip.structure.03"));
        // #tr tst.machine.MiracleTop.tooltip.structure.04
        // # §bFirst shape · Stacked Rings§7 (§an§7 = rings - 1, %1$s-%2$s rings)
        // #zh_CN §b第一形态 · 叠层环§7 (§an§7 = 环数 - 1, 共 %1$s-%2$s 环)
        tt.addStructureInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.structure.04",
            MiracleTopRingGeometry.MIN_RINGS, MiracleTopRingGeometry.MAX_RINGS));
        // #tr tst.machine.MiracleTop.tooltip.structure.05
        // # Each ring: §e%1$s§f x Molecular Casing, §e%2$s§f x Quantum Force Transformer Coil Casings, §e%3$s§f x Quantum Glass
        // #zh_CN 每个环: §e%1$s§f x 分子机械方块, §e%2$s§f x 量子操纵者线圈方块, §e%3$s§f x 量子玻璃
        tt.addStructureInfo(indent + TSTUtils.tr("tst.machine.MiracleTop.tooltip.structure.05",
            MiracleTopTooltipNumbers.ringCasingCells(), MiracleTopTooltipNumbers.ringCoilCells(),
            MiracleTopTooltipNumbers.ringGlassCells()));
        // #tr tst.machine.MiracleTop.tooltip.structure.06
        // # Shaft: Molecular Casings and Molecular Coils at both ends, Spacetime Altering Casings in between, wrapped in Quantum Glass
        // #zh_CN 主轴: 两端为分子机械方块与分子线圈, 中段为时空扭曲机械方块, 外面包管状量子玻璃
        tt.addStructureInfo(indent + TSTUtils.tr("tst.machine.MiracleTop.tooltip.structure.06"));
        tt.addStructureInfo(indent + hatchSlotsFirstShape);
        // #tr tst.machine.MiracleTop.tooltip.structure.07
        // # §bSecond shape · Gravity Sails§7
        // #zh_CN §b第二形态 · 引力帆§7
        tt.addStructureInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.structure.07"));
        // #tr tst.machine.MiracleTop.tooltip.structure.08
        // # Core: Molecular Casing shell, one block of air inside it, the bubble (§e%s§f x Electromagnetic Waveguide) at the center
        // #zh_CN 核心: 分子机械方块外壳, 内留一格空隙, 中心是空间泡 (§e%s§f x 电磁波导)
        tt.addStructureInfo(indent + TSTUtils.tr("tst.machine.MiracleTop.tooltip.structure.08",
            MiracleTopTooltipNumbers.bubbleCells()));
        // #tr tst.machine.MiracleTop.tooltip.structure.09
        // # Gravity Sails x%s:
        // #zh_CN 引力帆 x%s:
        tt.addStructureInfo(indent + TSTUtils.tr("tst.machine.MiracleTop.tooltip.structure.09",
            MiracleTopTooltipNumbers.sailCount()));
        // #tr tst.machine.MiracleTop.tooltip.structure.10
        // # §e%s§f x Molecular Casing
        // #zh_CN §e%s§f x 分子机械方块
        tt.addStructureInfo(indent + indent + TSTUtils.tr("tst.machine.MiracleTop.tooltip.structure.10",
            MiracleTopTooltipNumbers.sailCells(SKELETON)));
        // #tr tst.machine.MiracleTop.tooltip.structure.11
        // # §e%s§f x Gravity Constrictor
        // #zh_CN §e%s§f x 引力约束器
        tt.addStructureInfo(indent + indent + TSTUtils.tr("tst.machine.MiracleTop.tooltip.structure.11",
            MiracleTopTooltipNumbers.sailCells(CONSTRICTOR)));
        // #tr tst.machine.MiracleTop.tooltip.structure.12
        // # §e%s§f x Force Field Boundary Constrictor
        // #zh_CN §e%s§f x 力场边界约束器
        tt.addStructureInfo(indent + indent + TSTUtils.tr("tst.machine.MiracleTop.tooltip.structure.12",
            MiracleTopTooltipNumbers.sailCells(BOUNDARY_CONSTRICTOR)));
        // #tr tst.machine.MiracleTop.tooltip.structure.13
        // # §e%s§f x Gravity Iris
        // #zh_CN §e%s§f x 引力虹膜
        tt.addStructureInfo(indent + indent + TSTUtils.tr("tst.machine.MiracleTop.tooltip.structure.13",
            MiracleTopTooltipNumbers.sailCells(IRIS)));
        // #tr tst.machine.MiracleTop.tooltip.structure.14
        // # §e%1$s§f x Gravity Beam, §e%2$s§f x Gravity Singularity
        // #zh_CN §e%1$s§f x 引力束, §e%2$s§f x 引力奇点
        tt.addStructureInfo(indent + indent + TSTUtils.tr("tst.machine.MiracleTop.tooltip.structure.14",
            MiracleTopTooltipNumbers.sailCells(BEAM), MiracleTopTooltipNumbers.sailCells(SINGULARITY)));
        tt.addStructureInfo(indent + hatchSlotsSecondShape);

        // The hatches stand on hint dot 1 in both shapes.
        tt.addMaintenanceHatch("1", TSTSharedLocalization.Structure.textUseBlueprint, 1);
        tt.addInputHatch("1", TSTSharedLocalization.Structure.textUseBlueprint, 1);
        tt.addOutputHatch("1", TSTSharedLocalization.Structure.textUseBlueprint, 1);
        tt.addInputBus("1", TSTSharedLocalization.Structure.textUseBlueprint, 1);
        tt.addOutputBus("1", TSTSharedLocalization.Structure.textUseBlueprint, 1);
        tt.addEnergyHatch("1", TSTSharedLocalization.Structure.textUseBlueprint, 1);
        tt.toolTipFinisher();
        // spotless:on
        return tt;
    }
    // endregion

    // region Hatch Registration
    @Override
    public boolean addToMachineList(IGregTechTileEntity aTileEntity, int aBaseCasingIndex) {
        return addExoticEnergyInputToMachineList(aTileEntity, aBaseCasingIndex)
            || super.addToMachineList(aTileEntity, aBaseCasingIndex);
    }
    // endregion
}
