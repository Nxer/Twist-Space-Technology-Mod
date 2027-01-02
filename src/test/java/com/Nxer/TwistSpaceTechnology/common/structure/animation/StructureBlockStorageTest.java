package com.Nxer.TwistSpaceTechnology.common.structure.animation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import org.junit.jupiter.api.Test;

import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallGeometry.Cell;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallParts;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureBlockStorage.Material;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureBlockStorage.Placement;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.Pos;

class StructureBlockStorageTest {

    private static final Material GLASS = new Material("test:glass", 3);
    private static final Material OTHER = new Material("test:other", 5);
    private static final Pos DROP = new Pos(-500, 38, 201);
    private static final Function<Pos, Pos> WORLD = p -> DROP.offset(p.z(), p.y(), -p.x());

    private final StructureBlockStorage storage = new StructureBlockStorage();
    private final FakeWorld world = new FakeWorld();

    private static class FakeWorld implements StructureBlockStorage.Access {

        final Map<Pos, Material> terrain = new HashMap<>();
        StructureRecoveryData recovery = new StructureRecoveryData("test");
        int attempts, delivered, handoffs, failAt, writes, unavailable;
        Pos failRemoval;
        boolean refuseWrites;
        Runnable onRemove, onRefund;

        @Override
        public boolean vacant(Pos pos) {
            return !terrain.containsKey(pos);
        }

        @Override
        public boolean matches(Pos pos, Material material) {
            return !recovery.reserves(pos) && material.equals(terrain.get(pos));
        }

        @Override
        public boolean remove(Pos pos, Material material) {
            if (pos.equals(failRemoval)) return false;
            if (onRemove != null) onRemove.run();
            return terrain.remove(pos, material);
        }

        @Override
        public Placement place(Pos pos, Material material) {
            if (refuseWrites) {
                unavailable++;
                return Placement.RETRY;
            }
            if (terrain.putIfAbsent(pos, material) != null) return Placement.OCCUPIED;
            writes++;
            return Placement.RESTORED;
        }

        @Override
        public int refund(Pos drop, Material material, int count) {
            assertEquals(DROP, drop);
            if (onRefund != null) onRefund.run();
            if (++attempts == failAt) return 0;
            int sent = Math.min(count, 64);
            delivered += sent;
            return sent;
        }

        @Override
        public void handOff(Pos drop, Map<Pos, Material> remaining) {
            handoffs++;
            recovery.accept(drop, remaining);
        }

        void reloadRecovery() {
            NBTTagCompound tag = new NBTTagCompound();
            recovery.writeToNBT(tag);
            recovery = new StructureRecoveryData("test");
            recovery.readFromNBT(tag);
        }
    }

    private static StructureParts<Pos> layout(int count) {
        List<Pos> cells = new ArrayList<>();
        for (int x = 0; x < count; x++) cells.add(new Pos(x, 0, 0));
        return new StructureParts<>(p -> p, StructureParts.rigid("rotor", cells, 0, 0, 0));
    }

    private void collect(int count) {
        StructureParts<Pos> layout = layout(count);
        layout.candidates.keySet()
            .forEach(p -> world.terrain.put(WORLD.apply(p), GLASS));
        assertTrue(storage.collect(world, DROP, WORLD, layout, p -> GLASS));
        assertTrue(world.terrain.isEmpty());
    }

    private void occupy(int count) {
        for (Pos p : layout(count).candidates.keySet()) world.terrain.put(WORLD.apply(p), OTHER);
    }

    @Test
    void liveOwnerKeepsOnlyRejectedRefundsAcrossSaves() {
        collect(130);
        occupy(130);
        world.failAt = 2;
        storage.restore(world, DROP, WORLD);
        assertEquals(64, world.delivered);
        assertEquals(66, storage.size());
        NBTTagCompound tag = new NBTTagCompound();
        storage.write(tag);
        storage.read(tag);
        storage.restore(world, DROP, WORLD);
        storage.restore(world, DROP, WORLD);
        assertEquals(130, world.delivered);
        assertEquals(0, storage.size());
        assertEquals(130, world.terrain.size());
        assertTrue(
            world.terrain.values()
                .stream()
                .allMatch(OTHER::equals));
    }

    @Test
    void twoRemovalHooksAndReentrantRefundHandOffOnlyOnce() {
        collect(130);
        occupy(130);
        world.failAt = 2;
        world.onRefund = () -> storage.detach(world, DROP, WORLD);
        storage.detach(world, DROP, WORLD);
        storage.detach(world, DROP, WORLD);
        assertFalse(storage.hasBlocks());
        assertEquals(1, world.handoffs);
        assertEquals(64, world.delivered);
        world.reloadRecovery();
        world.recovery.retry(world, p -> false);
        assertEquals(64, world.delivered);
        for (int i = 0; i < 6; i++) world.recovery.retry(world, p -> true);
        world.reloadRecovery();
        world.recovery.retry(world, p -> true);
        assertEquals(130, world.delivered);
        assertTrue(
            world.terrain.values()
                .stream()
                .allMatch(OTHER::equals));
    }

    @Test
    void recoveryUsesOriginalWorldCoordinatesAndLimitsWork() {
        collect(1400);
        world.refuseWrites = true;
        storage.detach(world, DROP, WORLD);
        assertEquals(1400, world.unavailable);
        world.reloadRecovery();
        world.refuseWrites = false;
        world.recovery.retry(world, p -> true);
        assertTrue(world.writes > 0 && world.writes <= 4 * 16);
        world.reloadRecovery();
        for (int i = 0; i < 30; i++) world.recovery.retry(world, p -> true);
        assertEquals(1400, world.writes);
        for (Pos p : layout(1400).candidates.keySet()) assertEquals(GLASS, world.terrain.get(WORLD.apply(p)));
        assertEquals(0, world.delivered);
    }

    @Test
    void recreatedMachineWaitsForTheOldRefundWithoutOverwritingNewBlocks() {
        collect(1);
        Pos source = WORLD.apply(new Pos(0, 0, 0));
        world.refuseWrites = true;
        storage.detach(world, DROP, WORLD);
        assertTrue(world.recovery.reserves(source));
        world.reloadRecovery();
        world.refuseWrites = false;
        world.terrain.put(source, OTHER);
        assertFalse(storage.collect(world, DROP, WORLD, layout(1), p -> OTHER));
        world.failAt = 1;
        world.recovery.retry(world, p -> true);
        assertTrue(world.recovery.reserves(source));
        world.recovery.retry(world, p -> true);
        assertFalse(world.recovery.reserves(source));
        assertEquals(1, world.delivered);
        assertEquals(OTHER, world.terrain.get(source));
        assertTrue(storage.collect(world, DROP, WORLD, layout(1), p -> OTHER));
    }

    @Test
    void failedUpgradeRetainsOriginalTierAndUnresolvedRollback() {
        collect(1);
        StructureParts<Pos> expanded = layout(3);
        assertFalse(storage.collect(world, DROP, WORLD, expanded, p -> GLASS));
        assertFalse(storage.collect(world, DROP, WORLD, layout(1), p -> OTHER));
        Pos one = WORLD.apply(new Pos(1, 0, 0)), two = WORLD.apply(new Pos(2, 0, 0));
        world.terrain.put(one, GLASS);
        world.terrain.put(two, GLASS);
        world.failRemoval = two;
        assertFalse(storage.collect(world, DROP, WORLD, expanded, p -> GLASS));
        assertTrue(storage.matches(layout(1), p -> GLASS));
        assertEquals(GLASS, world.terrain.get(one));
        world.refuseWrites = true;
        assertFalse(storage.collect(world, DROP, WORLD, expanded, p -> GLASS));
        assertEquals(2, storage.size());
        assertNull(storage.at(new Pos(2, 0, 0)));
        world.refuseWrites = false;
        storage.restore(world, DROP, WORLD);
        assertEquals(3, world.terrain.size());
        assertEquals(0, world.delivered);
    }

    @Test
    void hostRemovedDuringCollectionReleasesAcquiredCells() {
        world.onRemove = () -> storage.detach(world, DROP, WORLD);
        StructureParts<Pos> layout = layout(3);
        layout.candidates.keySet()
            .forEach(p -> world.terrain.put(WORLD.apply(p), GLASS));
        assertFalse(storage.collect(world, DROP, WORLD, layout, p -> GLASS));
        assertEquals(3, world.terrain.size());
        assertFalse(storage.hasBlocks());
        assertEquals(0, world.delivered);
    }

    @Test
    void reactorUpgradeAndDirectRemovalKeepEverySourceAndMaterial() {
        Function<Cell, Material> palette = cell -> new Material(
            "test:casing",
            cell.material()
                .ordinal());
        Map<Pos, Material> original = new HashMap<>();
        for (int tier = 1; tier <= 3; tier++) {
            StructureParts<Cell> layout = BallParts.layout(tier);
            layout.candidates.forEach((pos, cell) -> {
                Pos target = WORLD.apply(pos);
                Material material = palette.apply(cell);
                if (original.put(target, material) == null) world.terrain.put(target, material);
            });
            assertTrue(storage.collect(world, DROP, WORLD, layout, palette));
            assertTrue(world.terrain.isEmpty());
            NBTTagCompound saved = new NBTTagCompound();
            storage.write(saved);
            storage.read(saved);
            assertTrue(storage.matches(layout, palette));
        }
        assertEquals(18242, original.size());
        storage.detach(world, DROP, WORLD);
        storage.detach(world, DROP, WORLD);
        assertEquals(original, world.terrain);
        assertEquals(0, world.handoffs);
        assertEquals(0, world.delivered);
    }

    @Test
    void oldPackedPositionsAndWideCoordinatesRetainMaterialIdentity() {
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagList list = new NBTTagList();
        NBTTagCompound item = new NBTTagCompound();
        item.setString("block", "test:glass");
        item.setInteger("meta", 3);
        item.setIntArray("positions", new int[] { 0x0080FF, 0xFF8000 });
        list.appendTag(item);
        tag.setTag("materials", list);
        storage.read(tag);
        assertEquals(GLASS, storage.at(new Pos(-128, 0, 127)));
        assertEquals(GLASS, storage.at(new Pos(127, 0, -128)));
        storage.add(new Pos(128, 0, 127), GLASS);
        storage.add(new Pos(1, 0, 1), OTHER);
        storage.write(tag);
        storage.read(tag);
        assertEquals(4, storage.size());
        assertEquals(GLASS, storage.at(new Pos(128, 0, 127)));
        assertEquals(GLASS, storage.at(new Pos(-128, 0, 127)));
        assertEquals(OTHER, storage.at(new Pos(1, 0, 1)));
    }
}
