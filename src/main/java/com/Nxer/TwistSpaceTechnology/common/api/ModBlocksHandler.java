package com.Nxer.TwistSpaceTechnology.common.api;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import com.Nxer.TwistSpaceTechnology.common.init.TstBlocks;
import com.Nxer.TwistSpaceTechnology.util.TSTStructureUtility;
import com.github.bsideup.jabel.Desugar;
import com.gtnewhorizon.structurelib.structure.IStructureElement;
import com.gtnewhorizon.structurelib.structure.StructureUtility;

import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.enums.Mods;

public final class ModBlocksHandler {

    @Desugar
    public record ModBlock(Block block, int meta) {

        public ItemStack stack(int amount) {
            return new ItemStack(block, amount, meta);
        }

        public <T> IStructureElement<T> ofBlock() {
            return StructureUtility.ofBlock(block, meta);
        }

        public <T> IStructureElement<T> ofVariableBlock(String channel, List<ItemStack> alternatives) {
            return TSTStructureUtility.ofVariableBlock(channel, block, meta, alternatives);
        }
    }

    public static ModBlock getModBlock(Mods mod, String name) {
        return getModBlock(mod, name, 0);
    }

    public static ModBlock getModBlock(Mods mod, String name, int meta) {
        Block block = mod.isModLoaded() ? GameRegistry.findBlock(mod.ID, name) : null;
        return resolve(block, meta, Blocks.air, () -> TstBlocks.MetaBlockCasing01);
    }

    static ModBlock resolve(@Nullable Block block, int meta, Block air, Supplier<Block> testCasing) {
        return block == null || block == air ? new ModBlock(testCasing.get(), 0) : new ModBlock(block, meta);
    }
}
