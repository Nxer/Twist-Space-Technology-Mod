package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlocksTiered;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.withChannel;
import static goodgenerator.loader.Loaders.compactFusionCoil;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.HatchElement.OutputHatch;
import static gregtech.api.util.GTStructureUtility.ofFrame;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import org.apache.commons.lang3.tuple.Pair;

import com.Nxer.TwistSpaceTechnology.common.init.TstBlocks;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BallLightningReactor;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallGeometry.Cell;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallGeometry.Material;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.ManagedStructureElement;
import com.github.bsideup.jabel.Desugar;
import com.gtnewhorizon.structurelib.alignment.constructable.ChannelDataAccessor;
import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.IStructureElement;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import gregtech.api.GregTechAPI;
import gregtech.api.enums.Materials;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.util.HatchElementBuilder;
import gtPlusPlus.core.block.ModBlocks;

public final class BallStructure {

    private static final String FIELD_CHANNEL = "fieldgeneratortier";
    private static final String MATRIX_CHANNEL = "energymatrix";
    private static final String COIL_CHANNEL = "compactcoiltier";
    private static final char OUTER_COIL = 'Z';
    private static final List<Shape> SHAPES = Arrays
        .asList(shape("BallLightningMK1", 1), shape("BallLightningMK2", 2), shape("BallLightningMK3", 3));

    private static IStructureDefinition<TST_BallLightningReactor> definition;

    @Desugar
    public record Part(String name, int a, int b, int c) {}

    @Desugar
    private record Shape(Part part, String[][] rows) {}

    public static Part part(int tier) {
        return SHAPES.get(tier - 1)
            .part();
    }

    public static int requestedTier(ItemStack trigger) {
        return Math.max(1, Math.min(3, trigger.stackSize));
    }

    public static ItemStack triggerForPart(ItemStack trigger, int targetTier, int partTier) {
        ItemStack partTrigger = trigger.copy();
        partTrigger.stackSize = 1;
        if (targetTier == 3 && partTier == 2) ChannelDataAccessor.setChannelData(partTrigger, COIL_CHANNEL, 6);
        return partTrigger;
    }

    public static synchronized IStructureDefinition<TST_BallLightningReactor> definition() {
        if (definition != null) return definition;
        var builder = StructureDefinition.<TST_BallLightningReactor>builder()
            .addChannel(FIELD_CHANNEL, 1, 4)
            .addChannel(MATRIX_CHANNEL, 1, 4)
            .addChannel(COIL_CHANNEL, 1, 6);
        for (Shape shape : SHAPES) builder.addShape(
            shape.part()
                .name(),
            shape.rows());
        for (Material material : Material.values()) {
            if (material == Material.CONTROLLER) continue;
            IStructureElement<TST_BallLightningReactor> element = element(material);
            builder.addElement(
                symbol(material, false),
                material == Material.CHAMBER_GLASS ? managedElement(material, element, false) : element);
            if (material == Material.SHELL || material == Material.TRIM
                || material == Material.RING_GLASS
                || material == Material.COIL) {
                builder.addElement(symbol(material, true), managedElement(material, element, false));
            }
        }
        builder.addElement(
            OUTER_COIL,
            managedElement(Material.COIL, ofBlock(block(Material.COIL, 6), meta(Material.COIL, 6)), true));
        definition = builder.build();
        return definition;
    }

    public static int casingTextureIndex() {
        return TstBlocks.MetaBlockCasing01.getTextureIndex(meta(Material.PORT, 0));
    }

    public static Block block(Material material, int tier) {
        return switch (material) {
            case CONTROLLER -> GregTechAPI.sBlockMachines;
            case PORT, SHELL -> TstBlocks.MetaBlockCasing01;
            case TRIM -> TstBlocks.MetaBlockCasing02;
            case BASIC -> ModBlocks.blockCasingsTieredGTPP;
            case ANTENNA, DYSON_RING, RECEIVER -> GregTechAPI.sBlockCasingsDyson;
            case FRAME, SIDE_FRAME -> GregTechAPI.sBlockFrames;
            case CONSOLE_GLASS, CHAMBER_GLASS, POLE_GLASS, RING_GLASS -> GregTechAPI.sBlockGlass1;
            case FIELD -> TstBlocks.StabilisationFieldGenerator;
            case MATRIX -> TstBlocks.EnergySustainmentMatrix;
            case COIL -> tier == 6 ? TstBlocks.MetaBlockCasing01 : compactFusionCoil;
        };
    }

    public static int meta(Material material, int tier) {
        return switch (material) {
            case CONTROLLER -> 0;
            case PORT, SHELL, ANTENNA -> 1;
            case TRIM -> 2;
            case BASIC -> 9;
            case DYSON_RING -> 8;
            case RECEIVER -> 0;
            case FRAME -> Materials.Neutronium.mMetaItemSubID;
            case SIDE_FRAME -> Materials.SuperconductorUIVBase.mMetaItemSubID;
            case CONSOLE_GLASS, CHAMBER_GLASS, POLE_GLASS, RING_GLASS -> 3;
            case FIELD, MATRIX -> tier;
            case COIL -> tier == 6 ? 2 : Math.max(0, tier - 1);
        };
    }

    private static IStructureElement<TST_BallLightningReactor> element(Material material) {
        return switch (material) {
            case PORT -> HatchElementBuilder.<TST_BallLightningReactor>builder()
                .atLeast(InputBus, OutputBus, InputHatch, OutputHatch, Energy.or(ExoticEnergy))
                .allowOnly(ForgeDirection.NORTH)
                .casingIndex(casingTextureIndex())
                .hint(1)
                .buildAndChain(block(material, 0), meta(material, 0));
            case FIELD -> withChannel(
                FIELD_CHANNEL,
                upgradeBlocks(
                    material,
                    TST_BallLightningReactor::setFieldTier,
                    TST_BallLightningReactor::getFieldTier));
            case MATRIX -> withChannel(
                MATRIX_CHANNEL,
                upgradeBlocks(
                    material,
                    TST_BallLightningReactor::setMatrixTier,
                    TST_BallLightningReactor::getMatrixTier));
            case COIL -> withChannel(COIL_CHANNEL, coilElement());
            case FRAME -> ofFrame(Materials.Neutronium);
            case SIDE_FRAME -> ofFrame(Materials.SuperconductorUIVBase);
            default -> ofBlock(block(material, 0), meta(material, 0));
        };
    }

    private static IStructureElement<TST_BallLightningReactor> upgradeBlocks(Material material,
        BiConsumer<TST_BallLightningReactor, Integer> setter, Function<TST_BallLightningReactor, Integer> getter) {
        Block block = block(material, 0);
        return ofBlocksTiered(
            (candidate, meta) -> candidate == block && meta >= 1 && meta <= 4 ? meta : null,
            Arrays.asList(Pair.of(block, 1), Pair.of(block, 2), Pair.of(block, 3), Pair.of(block, 4)),
            0,
            setter,
            getter);
    }

    private static IStructureElement<TST_BallLightningReactor> coilElement() {
        List<Pair<Block, Integer>> variants = new ArrayList<>();
        for (int tier = 1; tier <= 6; tier++)
            variants.add(Pair.of(block(Material.COIL, tier), meta(Material.COIL, tier)));
        return ofBlocksTiered((block, meta) -> {
            if (block == compactFusionCoil && meta >= 0 && meta < 5) return meta + 1;
            return block == TstBlocks.MetaBlockCasing01 && meta == 2 ? 6 : null;
        }, variants, 0, TST_BallLightningReactor::setCoilTier, TST_BallLightningReactor::getCoilTier);
    }

    private static IStructureElement<TST_BallLightningReactor> managedElement(Material material,
        IStructureElement<TST_BallLightningReactor> physical, boolean outer) {
        return ManagedStructureElement.of(physical, BallStructure::stored, (host, x, y, z) -> {
            if (material != Material.COIL) return true;
            int tier = host.getRingStorage()
                .coilTier();
            if (outer) return tier == 6;
            if (host.getCoilTier() != 0) return host.getCoilTier() == tier;
            host.setCoilTier(tier);
            return true;
        });
    }

    private static boolean stored(TST_BallLightningReactor host, int x, int y, int z) {
        return host.getRingStorage()
            .contains(host.getBaseMetaTileEntity(), x, y, z);
    }

    public static int[] worldPosition(IGregTechTileEntity base, ExtendedFacing facing, int x, int y, int z) {
        int[] world = new int[3];
        facing.getWorldOffset(new int[] { x, -y, z }, world);
        world[0] += base.getXCoord();
        world[1] += base.getYCoord();
        world[2] += base.getZCoord();
        return world;
    }

    private static char symbol(Material material, boolean rotating) {
        return (char) ((rotating ? 'a' : 'A') + material.ordinal());
    }

    private static Shape shape(String name, int tier) {
        List<Cell> cells = BallGeometry.part(tier);
        int xMin = cells.stream()
            .mapToInt(Cell::x)
            .min()
            .getAsInt();
        int xMax = cells.stream()
            .mapToInt(Cell::x)
            .max()
            .getAsInt();
        int yMin = cells.stream()
            .mapToInt(Cell::y)
            .min()
            .getAsInt();
        int yMax = cells.stream()
            .mapToInt(Cell::y)
            .max()
            .getAsInt();
        int zMin = cells.stream()
            .mapToInt(Cell::z)
            .min()
            .getAsInt();
        int zMax = cells.stream()
            .mapToInt(Cell::z)
            .max()
            .getAsInt();
        char[][][] blocks = new char[zMax - zMin + 1][yMax - yMin + 1][xMax - xMin + 1];
        for (char[][] slice : blocks) {
            for (char[] row : slice) Arrays.fill(row, ' ');
        }
        for (Cell cell : cells) {
            char token = cell.material() == Material.CONTROLLER ? '~'
                : tier == 3 && cell.material() == Material.COIL ? OUTER_COIL : symbol(cell.material(), cell.rotating());
            blocks[cell.z() - zMin][yMax - cell.y()][cell.x() - xMin] = token;
        }
        String[][] rows = new String[blocks.length][blocks[0].length];
        for (int z = 0; z < blocks.length; z++) {
            for (int y = 0; y < blocks[z].length; y++) rows[z][y] = new String(blocks[z][y]);
        }
        return new Shape(new Part(name, -xMin, yMax, -zMin), rows);
    }
}
