package com.Nxer.TwistSpaceTechnology.common.structure.animation;

import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureBlockStorage.Material;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureBlockStorage.Placement;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.Pos;

/** Server world adapter. Callbacks may change the next block even after a successful preflight. */
final class StructureWorld implements StructureBlockStorage.Access {

    private final World world;
    private final StructureRecoveryData recovery;

    StructureWorld(World world) {
        this.world = world;
        this.recovery = StructureRecoveryData.get(world);
    }

    private boolean available(Pos pos) {
        return !world.restoringBlockSnapshots && !world.captureBlockSnapshots
            && world.blockExists(pos.x(), pos.y(), pos.z());
    }

    @Override
    public boolean vacant(Pos pos) {
        return available(pos) && world.getBlock(pos.x(), pos.y(), pos.z()) == Blocks.air
            && world.getTileEntity(pos.x(), pos.y(), pos.z()) == null;
    }

    @Override
    public boolean matches(Pos pos, Material material) {
        if (recovery.reserves(pos) || !available(pos)) return false;
        int x = pos.x(), y = pos.y(), z = pos.z();
        Block block = material.block();
        return block != null && block != Blocks.air
            && world.getBlock(x, y, z) == block
            && world.getBlockMetadata(x, y, z) == material.meta()
            && world.getTileEntity(x, y, z) == null
            && Item.getItemFromBlock(block) != null;
    }

    @Override
    public boolean remove(Pos pos, Material material) {
        return matches(pos, material) && world.setBlock(pos.x(), pos.y(), pos.z(), Blocks.air, 0, 2);
    }

    @Override
    public Placement place(Pos pos, Material material) {
        if (!available(pos)) return Placement.RETRY;
        Block block = material.block();
        if (block == null || block == Blocks.air) return Placement.RETRY;
        int x = pos.x(), y = pos.y(), z = pos.z();
        if (world.getBlock(x, y, z) != Blocks.air || world.getTileEntity(x, y, z) != null) return Placement.OCCUPIED;
        return world.setBlock(x, y, z, block, material.meta(), 2) ? Placement.RESTORED : Placement.RETRY;
    }

    @Override
    public int refund(Pos drop, Material material, int count) {
        if (!available(drop)) return 0;
        Block block = material.block();
        if (block == null || block == Blocks.air) return 0;
        ItemStack stack = new ItemStack(block, 1, material.meta());
        Item item = stack.getItem();
        if (item == null) return 0;
        int size = Math.min(count, stack.getMaxStackSize());
        if (size <= 0) return 0;
        stack.stackSize = size;
        EntityItem original = new EntityItem(world, drop.x() + .5, drop.y() + 1, drop.z() + .5, stack);
        // Forge cancels the original join event when it substitutes a custom item entity.
        Entity custom = item.hasCustomEntity(stack) ? item.createEntity(world, original, stack) : null;
        return world.spawnEntityInWorld(custom == null ? original : custom) ? size : 0;
    }

    @Override
    public void handOff(Pos drop, Map<Pos, Material> remaining) {
        recovery.accept(drop, remaining);
    }
}
