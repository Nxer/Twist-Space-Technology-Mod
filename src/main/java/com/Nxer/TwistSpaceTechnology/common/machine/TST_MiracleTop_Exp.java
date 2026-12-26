package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.MiracleTopCompletionUpgradeChip;
import static com.Nxer.TwistSpaceTechnology.common.machine.ValueEnum.Parallel_PerRing_MiracleTop;
import static com.Nxer.TwistSpaceTechnology.common.machine.ValueEnum.RingsAmount_EnablePerfectOverclock_MiracleTop;
import static com.Nxer.TwistSpaceTechnology.common.machine.ValueEnum.SpeedUpMultiplier_PerRing_MiracleTop;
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
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.CORE_OFFSET;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.CORE_PIECE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.CORE_SHAPE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.SAILS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.SAIL_PIECES;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.sailOffset;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.BEAM;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.BOUNDARY_CONSTRICTOR;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.BUBBLE;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.CONSTRICTOR;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.IRIS;
import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormLiteral.SINGULARITY;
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

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;

import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology;
import com.Nxer.TwistSpaceTechnology.common.init.TstBlocks;
import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2.TST_Gui_MiracleTopExp;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase;
import com.Nxer.TwistSpaceTechnology.common.recipeMap.GTCMRecipe;
import com.Nxer.TwistSpaceTechnology.common.tile.TileMiracleTopRender;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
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
import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.structure.error.StructureError;
import gregtech.api.threads.RunnableMachineUpdate;
import gregtech.api.util.GTStructureUtility;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gtPlusPlus.core.block.ModBlocks;
import gtPlusPlus.core.util.minecraft.ItemUtils;
import tectech.thing.block.BlockQuantumGlass;

/**
 * Experimental Miracle Top with FoG-style virtualized rotating outer rings.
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
public class TST_MiracleTop_Exp extends GTCM_MultiMachineBase<TST_MiracleTop_Exp> {

    // region Class Constructor
    public TST_MiracleTop_Exp(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
        registerTooltipCredits(ID.NXER);
    }

    public TST_MiracleTop_Exp(String aName) {
        super(aName);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_MiracleTop_Exp(this.mName);
    }
    // endregion

    // region Structure
    private static final int baseHorizontalOffSet = 10;
    private static final int baseVerticalOffSet = 10;
    private static final int baseDepthOffSet = 0;

    private static final String STRUCTURE_PIECE_MAIN_CORE = "mainCoreMiracleTopExp";
    private static final String STRUCTURE_PIECE_MIDDLE_CORE = "middleCoreMiracleTopExp";
    private static final String STRUCTURE_PIECE_END_CORE = "endCoreMiracleTopExp";
    private static final String STRUCTURE_PIECE_RING = "ringMiracleTopExp";
    private static final String STRUCTURE_PIECE_RING_AIR = "ringAirMiracleTopExp";
    private static final String STRUCTURE_PIECE_MAIN_CORE_WITHOUT_TUBE = "mainCoreNoTubeMiracleTopExp";
    private static final String STRUCTURE_PIECE_MIDDLE_CORE_WITHOUT_TUBE = "middleCoreNoTubeMiracleTopExp";
    private static final String STRUCTURE_PIECE_TUBE = "tubeMiracleTopExp";
    private static final String STRUCTURE_PIECE_TUBE_AIR = "tubeAirMiracleTopExp";
    private static final String STRUCTURE_PIECE_MIDDLE_TUBE = "middleTubeMiracleTopExp";
    private static final String STRUCTURE_PIECE_MIDDLE_TUBE_AIR = "middleTubeAirMiracleTopExp";

    public static final double MIN_RING_SPEED = 0.0;
    public static final double MAX_RING_SPEED = 30.0;
    private static final float DEFAULT_RING_SPEED = 1.0F;
    public static final double MIN_BARRIER_OPACITY = 0.0;
    public static final double MAX_BARRIER_OPACITY = 1.0;
    public static final double MIN_BARRIER_SCALE = 0.25;
    public static final double MAX_BARRIER_SCALE = 4.0;
    public static final double MIN_BARRIER_MEMBRANE = 0.0;
    public static final double MAX_BARRIER_MEMBRANE = 1.0;
    /**
     * Force field as first drawn: a turn in 36 seconds, the lattice at its own strength and size, and a film of a
     * fifth between its lines.
     */
    public static final float DEFAULT_BARRIER_SPEED = 0.5F;
    public static final float DEFAULT_BARRIER_OPACITY = 1.0F;
    public static final float DEFAULT_BARRIER_SCALE = 1.0F;
    public static final float DEFAULT_BARRIER_MEMBRANE = 0.2F;
    private static IStructureDefinition<TST_MiracleTop_Exp> STRUCTURE_DEFINITION = null;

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
    public IStructureDefinition<TST_MiracleTop_Exp> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            // Both shapes live in one definition. The preview browses them by trigger stack, on a machine of its own
            // that has no chip to ask about.
            StructureDefinition.Builder<TST_MiracleTop_Exp> builder = StructureDefinition.<TST_MiracleTop_Exp>builder()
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
                .addShape(CORE_PIECE, transpose(CORE_SHAPE));
            for (int sail = 0; sail < SAIL_PIECES.length; sail++) {
                builder.addShape(SAIL_PIECES[sail], transpose(SAILS[sail]));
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
                    GTStructureUtility.buildHatchAdder(TST_MiracleTop_Exp.class)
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
    private static IStructureElement<TST_MiracleTop_Exp> ringElement(char symbol) {
        return ofBlock(ringBlock(symbol).getLeft(), ringBlock(symbol).getRight());
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        if (!hintsOnly && renderActive) return;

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
        return GregTechAPI.isDummyWorld(getBaseMetaTileEntity().getWorld()) ? stackSize.stackSize >= SECOND_FORM_TIER
            : secondFormUnlocked;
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
        repairMachine();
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

        this.amountRings = 1;

        if (!checkPiece(STRUCTURE_PIECE_MAIN_CORE, baseHorizontalOffSet, baseVerticalOffSet, baseDepthOffSet, errors)
            || !checkPiece(STRUCTURE_PIECE_RING, baseHorizontalOffSet, baseVerticalOffSet, baseDepthOffSet, errors)) {
            return;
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
            return;
        }

        this.amountRings++;
        structureChecked = true;
        applyRingParameters();
    }

    private void checkMachineVirtualized(List<StructureError> errors) {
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
                "MiracleTopExp: the render carrier at ({}, {}, {}) in dimension {} was removed from outside "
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
        enablePerfectOverclock = amountRings >= RingsAmount_EnablePerfectOverclock_MiracleTop;
        speedBonus = 1.0F / (amountRings * SpeedUpMultiplier_PerRing_MiracleTop);
        maxParallel = amountRings * Parallel_PerRing_MiracleTop;
    }

    /**
     * The second shape: the core right behind the controller and the eight sails round it. Every piece is looked at,
     * so that whatever is wrong with it is reported. It has no rings: {@link #structureChecked} stays false and
     * nothing is ever virtualised. No values are tied to it yet, so the ring values are left as they are.
     */
    private void checkMachineSecondForm(List<StructureError> errors) {
        checkPiece(CORE_PIECE, CORE_OFFSET[0], CORE_OFFSET[1], CORE_OFFSET[2], errors);
        for (int sail = 0; sail < SAIL_PIECES.length; sail++) {
            int[] offset = sailOffset(sail);
            checkPiece(SAIL_PIECES[sail], offset[0], offset[1], offset[2], errors);
        }
    }
    // endregion

    // region Second shape
    /**
     * Structure level the preview shows the second shape at: NEI offers a trigger stack of this size. The first shape
     * takes the levels below it, a ring each, and is complete with sixteen rings at {@code SECOND_FORM_TIER - 1}. The
     * preview stops at the first level that lays out nothing new, so the second shape has to follow right there.
     */
    public static final int SECOND_FORM_TIER = 16;

    /**
     * Whether the completion chip has been used on this controller. From then on it only knows the second shape, the
     * core with the eight sails. There is no way back.
     */
    private boolean secondFormUnlocked = false;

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
        // #tr tst.machine.MiracleTopExp.second_form.upgraded
        // # The controller now takes its second shape. Take the rings down and build the Gravity Sails.
        // #zh_CN 主机已切换为第二形态. 请拆下叠层环，搭建引力帆.
        aPlayer.addChatMessage(new ChatComponentText(TSTUtils.tr("tst.machine.MiracleTopExp.second_form.upgraded")));
    }
    // endregion

    // region Dynamic Ring Rendering Lifecycle
    private boolean renderActive = false;
    private boolean rendererDisabled = false;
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
    private float oddRingSpeed = DEFAULT_RING_SPEED;
    private float evenRingSpeed = DEFAULT_RING_SPEED;
    private boolean alternateDirection = true;
    private float barrierSpeed = DEFAULT_BARRIER_SPEED;
    private float barrierOpacity = DEFAULT_BARRIER_OPACITY;
    private float barrierScale = DEFAULT_BARRIER_SCALE;
    private float barrierMembrane = DEFAULT_BARRIER_MEMBRANE;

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

    /** Cell of the invisible carrier block, for a machine standing with {@code facing}. */
    private ChunkCoordinates getRenderPos(ExtendedFacing facing) {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        int[] worldOffset = new int[3];
        facing.getWorldOffset(new int[] { CARRIER_OFFSET_A, CARRIER_OFFSET_B, CARRIER_OFFSET_C }, worldOffset);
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
            // controller's ring only has the five slices behind its casing plate, and the last ring is the end cap and
            // has no tube at all, hence one shape for the first ring and none for the last. The first of these pieces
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
        } finally {
            RunnableMachineUpdate.setEnabled(wasUpdateEnabled);
        }

        this.renderedRings = this.amountRings;
        this.renderedFacing = getExtendedFacing();
        this.renderActive = true;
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
            if (facing.equals(getExtendedFacing())) {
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
        if (te instanceof TileMiracleTopRender renderTile) {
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
            createRenderer();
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
            // #tr tst.machine.MiracleTopExp.animation.enabled
            // # Dynamic structure animation enabled.
            // #zh_CN 动态结构动画已开启.
            aPlayer.addChatMessage(new ChatComponentText(TSTUtils.tr("tst.machine.MiracleTopExp.animation.enabled")));
        } else {
            rendererDisabled = true;
            if (renderActive) {
                destroyRenderer();
            }
            // #tr tst.machine.MiracleTopExp.animation.disabled
            // # Dynamic structure animation disabled.
            // #zh_CN 动态结构动画已关闭.
            aPlayer.addChatMessage(new ChatComponentText(TSTUtils.tr("tst.machine.MiracleTopExp.animation.disabled")));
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
        return StatCollector.translateToLocal("tst.machine.MiracleTop.mode." + machineMode);
    }

    @Override
    public String[] getInfoData() {
        String[] origin = super.getInfoData();
        String[] ret = new String[origin.length + 1];
        System.arraycopy(origin, 0, ret, 0, origin.length);
        ret[origin.length] = "Speed up multiplier: " + this.amountRings * SpeedUpMultiplier_PerRing_MiracleTop;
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
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);
        machineMode = aNBT.getByte("mode");
        amountRings = aNBT.getInteger("amountRings");
        renderActive = aNBT.getBoolean("renderActive");
        rendererDisabled = aNBT.getBoolean("rendererDisabled");
        renderedRings = aNBT.getInteger("renderedRings");
        int facing = aNBT.getInteger("renderedFacing");
        renderedFacing = renderActive && facing >= 0 && facing < ExtendedFacing.VALUES.length
            ? ExtendedFacing.VALUES[facing]
            : null;
        oddRingSpeed = aNBT.hasKey("oddRingSpeed") ? aNBT.getFloat("oddRingSpeed") : DEFAULT_RING_SPEED;
        evenRingSpeed = aNBT.hasKey("evenRingSpeed") ? aNBT.getFloat("evenRingSpeed") : DEFAULT_RING_SPEED;
        alternateDirection = !aNBT.hasKey("alternateDirection") || aNBT.getBoolean("alternateDirection");
        // A machine saved before the force field had settings keeps the ones it was first drawn with.
        barrierSpeed = aNBT.hasKey("barrierSpeed") ? aNBT.getFloat("barrierSpeed") : DEFAULT_BARRIER_SPEED;
        barrierOpacity = aNBT.hasKey("barrierOpacity") ? aNBT.getFloat("barrierOpacity") : DEFAULT_BARRIER_OPACITY;
        barrierScale = aNBT.hasKey("barrierScale") ? aNBT.getFloat("barrierScale") : DEFAULT_BARRIER_SCALE;
        // A machine saved before the film had a strength starts with the one it is first drawn with.
        barrierMembrane = aNBT.hasKey("barrierMembrane") ? aNBT.getFloat("barrierMembrane") : DEFAULT_BARRIER_MEMBRANE;
        secondFormUnlocked = aNBT.getBoolean("secondFormUnlocked");
    }

    @Override
    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        return new TST_Gui_MiracleTopExp(this).withMachineModeIcons(getMachineModeIcons());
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
    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        final TSTMultiblockTooltipBuilder tt = new TSTMultiblockTooltipBuilder();
        // spotless:off
        tt.addMachineType(TSTUtils.tr("tst.machine.MiracleTop.tooltip.machine_type"))
            // #tr tst.machine.MiracleTopExp.tooltip.info.01
            // # Experimental controller block for the Miracle Top with dynamic rotating rings.
            // #zh_CN 带动态旋转外环特效的奇迹顶点试验型控制器方块.
            .addInfo(TSTUtils.tr("tst.machine.MiracleTopExp.tooltip.info.01"))
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.04"))
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.05"))
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.06"))
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.07"))
            .addInfo(TSTUtils.tr("tst.machine.MiracleTop.tooltip.info.08"))
            // #tr tst.machine.MiracleTopExp.tooltip.info.02
            // # Right-click controller with a screwdriver to toggle dynamic structure animation.
            // #zh_CN 使用螺丝刀右键控制器可开关动态结构动画.
            .addInfo(TSTUtils.tr("tst.machine.MiracleTopExp.tooltip.info.02"))
            // #tr tst.machine.MiracleTopExp.tooltip.info.03
            // # Right-click the controller with a Miracle Top Completion Upgrade Chip to switch it to its second shape.
            // #zh_CN 手持奇迹顶点完备化升级芯片右键主机，可将其切换为第二形态.
            .addInfo(TSTUtils.tr("tst.machine.MiracleTopExp.tooltip.info.03"))
            .beginStructureBlock("(3+8xn)x21x21", false)
            .addController(TSTSharedLocalization.Structure.textFrontCenter)
            // #tr tst.machine.MiracleTopExp.tooltip.structure.01
            // # 20 blocks around the controller or 21 blocks on the rear end cap.
            // #zh_CN 主机周围的20个方块或末尾结构尾端面的21个方块.
            .addMaintenanceHatch(TSTUtils.tr("tst.machine.MiracleTopExp.tooltip.structure.01"), 1)
            .addInputHatch(TSTUtils.tr("tst.machine.MiracleTopExp.tooltip.structure.01"), 1)
            .addOutputHatch(TSTUtils.tr("tst.machine.MiracleTopExp.tooltip.structure.01"), 1)
            .addInputBus(TSTUtils.tr("tst.machine.MiracleTopExp.tooltip.structure.01"), 1)
            .addOutputBus(TSTUtils.tr("tst.machine.MiracleTopExp.tooltip.structure.01"), 1)
            .addEnergyHatch(TSTUtils.tr("tst.machine.MiracleTopExp.tooltip.structure.01"), 1)
            .toolTipFinisher();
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
