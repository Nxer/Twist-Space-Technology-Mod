package com.Nxer.TwistSpaceTechnology.common.structure.animation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants.NBT;

import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.Pos;
import com.github.bsideup.jabel.Desugar;

/**
 * One server-side owner per set of displaced blocks. Persist this with the owner and mark the owner dirty
 * after mutations. Keep the original placement transform until all entries are restored or handed off.
 * Only simple blocks with a matching item and metadata are supported.
 */
public final class StructureBlockStorage {

    @Desugar
    public record Material(String name, int meta) {

        public static Material of(Block block, int meta) {
            if (block == null || block == Blocks.air) return null;
            String id = Block.blockRegistry.getNameForObject(block);
            return id == null ? null : new Material(id, meta);
        }

        Block block() {
            return Block.blockRegistry.containsKey(name) ? (Block) Block.blockRegistry.getObject(name) : null;
        }
    }

    enum Placement {
        RESTORED,
        OCCUPIED,
        RETRY
    }

    interface Access {

        boolean vacant(Pos pos);

        boolean matches(Pos pos, Material material);

        boolean remove(Pos pos, Material material);

        Placement place(Pos pos, Material material);

        int refund(Pos drop, Material material, int count);

        void handOff(Pos drop, Map<Pos, Material> remaining);
    }

    private final Map<Pos, Material> blocks = new LinkedHashMap<>();
    private boolean busy;
    private boolean detaching;
    private Runnable deferredDetach;

    public boolean hasBlocks() {
        return !blocks.isEmpty();
    }

    public int size() {
        return blocks.size();
    }

    public Material at(Pos local) {
        return blocks.get(local);
    }

    /** Check saved materials as well as coordinates before reusing a layout after loading. */
    public <C> boolean matches(StructureParts<C> layout, Function<C, Material> materials) {
        if (blocks.size() != layout.candidates.size()) return false;
        for (Map.Entry<Pos, C> entry : layout.candidates.entrySet()) {
            Material saved = blocks.get(entry.getKey());
            if (saved == null || !saved.equals(materials.apply(entry.getValue()))) return false;
        }
        return true;
    }

    /** A larger layout may add cells, but cannot silently replace a previously stored material. */
    public <C> boolean collect(World world, Pos drop, Function<Pos, Pos> toWorld, StructureParts<C> layout,
        Function<C, Material> materials) {
        if (world == null || world.isRemote || world.restoringBlockSnapshots || world.captureBlockSnapshots)
            return false;
        return collect(new StructureWorld(world), drop, toWorld, layout, materials);
    }

    <C> boolean collect(Access access, Pos drop, Function<Pos, Pos> toWorld, StructureParts<C> layout,
        Function<C, Material> materials) {
        if (busy || !layout.candidates.keySet()
            .containsAll(blocks.keySet())) return false;
        busy = true;
        try {
            Map<Pos, Material> additions = new LinkedHashMap<>();
            Set<Pos> targets = new HashSet<>();
            for (Map.Entry<Pos, C> cell : layout.candidates.entrySet()) {
                Pos local = cell.getKey();
                Pos target = toWorld.apply(local);
                Material material = materials.apply(cell.getValue());
                if (material == null || !targets.add(target)) return false;
                Material previous = blocks.get(local);
                if (previous != null) {
                    if (!previous.equals(material) || !access.vacant(target)) return false;
                } else {
                    if (!access.matches(target, material)) return false;
                    additions.put(local, material);
                }
            }

            StructureBlockStorage removed = new StructureBlockStorage();
            try {
                for (Map.Entry<Pos, Material> cell : additions.entrySet()) {
                    Pos local = cell.getKey();
                    if (deferredDetach != null || !access.remove(toWorld.apply(local), cell.getValue())) {
                        // Undo only this attempt. A failed rollback must still have a live owner.
                        removed.restore(access, drop, toWorld);
                        return false;
                    }
                    removed.blocks.put(local, cell.getValue());
                }
            } finally {
                blocks.putAll(removed.blocks);
            }
            return deferredDetach == null;
        } finally {
            finish();
        }
    }

    /** Retry while the owner remains alive. No chunk is force loaded. */
    public void restore(World world, Pos drop, Function<Pos, Pos> toWorld) {
        if (world != null && !world.isRemote && hasBlocks()) restore(new StructureWorld(world), drop, toWorld);
    }

    void restore(Access access, Pos drop, Function<Pos, Pos> toWorld) {
        if (busy || blocks.isEmpty()) return;
        busy = true;
        try {
            Map<Material, List<Pos>> refunds = new HashMap<>();
            Iterator<Map.Entry<Pos, Material>> it = blocks.entrySet()
                .iterator();
            while (it.hasNext()) {
                Map.Entry<Pos, Material> entry = it.next();
                Pos local = entry.getKey();
                Placement result = access.place(toWorld.apply(local), entry.getValue());
                if (result == Placement.RESTORED) it.remove();
                else if (result == Placement.OCCUPIED)
                    refunds.computeIfAbsent(entry.getValue(), ignored -> new ArrayList<>())
                        .add(local);
            }
            for (Map.Entry<Material, List<Pos>> refund : refunds.entrySet()) {
                List<Pos> positions = refund.getValue();
                int sent = 0;
                while (sent < positions.size()) {
                    int count = access.refund(drop, refund.getKey(), positions.size() - sent);
                    if (count <= 0) break;
                    for (int i = 0; i < count; i++) blocks.remove(positions.get(sent++));
                }
            }
        } finally {
            finish();
        }
    }

    /** Final removal only. Transfer unresolved positions to dimension storage in absolute coordinates. */
    public void detach(World world, Pos drop, Function<Pos, Pos> toWorld) {
        if (world != null && !world.isRemote) detach(new StructureWorld(world), drop, toWorld);
    }

    void detach(Access access, Pos drop, Function<Pos, Pos> toWorld) {
        if (detaching) return;
        if (busy) {
            deferredDetach = () -> detach(access, drop, toWorld);
            return;
        }
        if (!hasBlocks()) return;
        detaching = true;
        try {
            try {
                restore(access, drop, toWorld);
            } finally {
                if (hasBlocks()) {
                    Map<Pos, Material> pending = new LinkedHashMap<>();
                    blocks.forEach((local, block) -> pending.put(toWorld.apply(local), block));
                    access.handOff(drop, pending);
                    blocks.clear();
                }
            }
        } finally {
            detaching = false;
        }
    }

    private void finish() {
        busy = false;
        if (deferredDetach != null) {
            Runnable next = deferredDetach;
            deferredDetach = null;
            next.run();
        }
    }

    Set<Pos> positions() {
        return blocks.keySet();
    }

    void add(Pos pos, Material material) {
        blocks.put(pos, material);
    }

    /** Preserve the compact local coordinate format. Wider and absolute coordinates use full triples. */
    public void write(NBTTagCompound tag) {
        Map<Material, List<Pos>> grouped = new LinkedHashMap<>();
        blocks.forEach(
            (pos, block) -> grouped.computeIfAbsent(block, ignored -> new ArrayList<>())
                .add(pos));
        NBTTagList materials = new NBTTagList();
        grouped.forEach((block, cells) -> {
            NBTTagCompound material = new NBTTagCompound();
            material.setString("block", block.name());
            material.setInteger("meta", block.meta());
            boolean compact = cells.stream()
                .allMatch(p -> fits(p.x()) && fits(p.y()) && fits(p.z()));
            int[] positions = new int[cells.size() * (compact ? 1 : 3)];
            int i = 0;
            for (Pos p : cells) {
                if (compact) positions[i++] = (p.x() + 128) << 16 | (p.y() + 128) << 8 | p.z() + 128;
                else {
                    positions[i++] = p.x();
                    positions[i++] = p.y();
                    positions[i++] = p.z();
                }
            }
            material.setIntArray(compact ? "positions" : "xyz", positions);
            materials.appendTag(material);
        });
        tag.setTag("materials", materials);
    }

    private static boolean fits(int coordinate) {
        return coordinate >= -128 && coordinate < 128;
    }

    public void read(NBTTagCompound tag) {
        blocks.clear();
        NBTTagList materials = tag.getTagList("materials", NBT.TAG_COMPOUND);
        for (int i = 0; i < materials.tagCount(); i++) {
            NBTTagCompound material = materials.getCompoundTagAt(i);
            Material block = new Material(material.getString("block"), material.getInteger("meta"));
            for (int pos : material.getIntArray("positions"))
                add(new Pos((pos >>> 16) - 128, ((pos >>> 8) & 255) - 128, (pos & 255) - 128), block);
            int[] xyz = material.getIntArray("xyz");
            for (int j = 0; j + 2 < xyz.length; j += 3) add(new Pos(xyz[j], xyz[j + 1], xyz[j + 2]), block);
        }
    }
}
