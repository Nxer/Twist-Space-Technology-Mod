package com.Nxer.TwistSpaceTechnology.common.structure.animation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraftforge.common.util.Constants.NBT;

import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureBlockStorage.Access;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureBlockStorage.Material;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.Pos;
import com.github.bsideup.jabel.Desugar;

/** Only unresolved blocks of removed owners live here. Each dimension has its own retry queue. */
public final class StructureRecoveryData extends WorldSavedData {

    private static final String KEY = "TSTStructureRecovery";
    private static final int BATCH_SIZE = 256;
    private final Deque<Batch> pending = new ArrayDeque<>();
    private final Set<Pos> reserved = new HashSet<>();

    // A replacement machine must not collect a newly placed block before the previous owner settles.
    boolean reserves(Pos pos) {
        return reserved.contains(pos);
    }

    @Desugar
    private record Batch(Pos drop, Pos sample, StructureBlockStorage storage) {}

    public StructureRecoveryData(String name) {
        super(name);
    }

    static StructureRecoveryData get(World world) {
        StructureRecoveryData data = (StructureRecoveryData) world.perWorldStorage
            .loadData(StructureRecoveryData.class, KEY);
        if (data == null) {
            data = new StructureRecoveryData(KEY);
            world.perWorldStorage.setData(KEY, data);
        }
        return data;
    }

    void accept(Pos drop, Map<Pos, Material> remaining) {
        Map<Long, Batch> chunks = new HashMap<>();
        reserved.addAll(remaining.keySet());
        remaining.forEach((pos, material) -> {
            long chunk = ((long) (pos.x() >> 4) << 32) | ((pos.z() >> 4) & 0xffffffffL);
            Batch batch = chunks.get(chunk);
            if (batch == null || batch.storage()
                .size() == BATCH_SIZE) {
                batch = new Batch(drop, pos, new StructureBlockStorage());
                chunks.put(chunk, batch);
                pending.addLast(batch);
            }
            batch.storage()
                .add(pos, material);
        });
        markDirty();
    }

    public static void tick(World world) {
        if (world.isRemote || world.getTotalWorldTime() % 20 != 0) return;
        StructureRecoveryData data = get(world);
        if (!data.pending.isEmpty()) data.retry(new StructureWorld(world), p -> world.blockExists(p.x(), p.y(), p.z()));
    }

    void retry(Access access, Predicate<Pos> loaded) {
        // Rotate unavailable chunks to the back. Work is bounded across all machines in this dimension.
        int checks = Math.min(32, pending.size());
        int budget = 4;
        while (checks-- > 0 && budget > 0) {
            Batch batch = pending.removeFirst();
            StructureBlockStorage storage = batch.storage();
            int before = storage.size();
            try {
                if (loaded.test(batch.sample())) {
                    budget--;
                    ArrayList<Pos> positions = new ArrayList<>(storage.positions());
                    try {
                        storage.restore(access, batch.drop(), Function.identity());
                    } finally {
                        for (Pos pos : positions) {
                            if (storage.at(pos) == null) reserved.remove(pos);
                        }
                    }
                }
            } finally {
                if (storage.hasBlocks()) pending.addLast(batch);
                if (before != storage.size()) markDirty();
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList batches = new NBTTagList();
        for (Batch batch : pending) {
            NBTTagCompound entry = new NBTTagCompound();
            Pos drop = batch.drop(), sample = batch.sample();
            entry.setIntArray("origin", new int[] { drop.x(), drop.y(), drop.z(), sample.x(), sample.y(), sample.z() });
            batch.storage()
                .write(entry);
            batches.appendTag(entry);
        }
        tag.setTag("batches", batches);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        pending.clear();
        reserved.clear();
        NBTTagList batches = tag.getTagList("batches", NBT.TAG_COMPOUND);
        for (int i = 0; i < batches.tagCount(); i++) {
            NBTTagCompound entry = batches.getCompoundTagAt(i);
            int[] p = entry.getIntArray("origin");
            if (p.length != 6) continue;
            StructureBlockStorage storage = new StructureBlockStorage();
            storage.read(entry);
            reserved.addAll(storage.positions());
            if (storage.hasBlocks())
                pending.addLast(new Batch(new Pos(p[0], p[1], p[2]), new Pos(p[3], p[4], p[5]), storage));
        }
    }
}
