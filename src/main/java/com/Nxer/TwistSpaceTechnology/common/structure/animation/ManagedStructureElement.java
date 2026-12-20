package com.Nxer.TwistSpaceTechnology.common.structure.animation;

import java.util.List;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.gtnewhorizon.structurelib.structure.AutoPlaceEnvironment;
import com.gtnewhorizon.structurelib.structure.IStructureElement;

/** Keeps hints and material descriptions physical while a stored cell is empty. */
public final class ManagedStructureElement {

    @FunctionalInterface
    public interface CellCheck<T> {

        boolean test(T host, int x, int y, int z);
    }

    /**
     * Ownership must be a read-only lookup in the live owner's storage.
     * Use onChecked to reproduce any tier or counter updates performed by the physical element.
     */
    public static <T> IStructureElement<T> of(IStructureElement<T> physical, CellCheck<T> ownership,
        CellCheck<T> onChecked) {
        return new IStructureElement<>() {

            @Override
            public boolean check(T host, World world, int x, int y, int z) {
                if (!ownership.test(host, x, y, z)) return physical.check(host, world, x, y, z);
                return world.blockExists(x, y, z) && world.getBlock(x, y, z) == Blocks.air
                    && onChecked.test(host, x, y, z);
            }

            @Override
            public boolean spawnHint(T host, World world, int x, int y, int z, ItemStack trigger) {
                return physical.spawnHint(host, world, x, y, z, trigger);
            }

            @Override
            public boolean placeBlock(T host, World world, int x, int y, int z, ItemStack trigger) {
                return ownership.test(host, x, y, z) || physical.placeBlock(host, world, x, y, z, trigger);
            }

            @Override
            public BlocksToPlace getBlocksToPlace(T host, World world, int x, int y, int z, ItemStack trigger,
                AutoPlaceEnvironment env) {
                return physical.getBlocksToPlace(host, world, x, y, z, trigger, env);
            }

            @Override
            public PlaceResult survivalPlaceBlock(T host, World world, int x, int y, int z, ItemStack trigger,
                AutoPlaceEnvironment env) {
                return ownership.test(host, x, y, z) ? PlaceResult.SKIP
                    : physical.survivalPlaceBlock(host, world, x, y, z, trigger, env);
            }

            @Override
            public List<String> getDescription(T host) {
                return physical.getDescription(host);
            }
        };
    }
}
