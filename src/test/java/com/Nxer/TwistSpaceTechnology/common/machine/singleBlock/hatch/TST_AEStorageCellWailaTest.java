package com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;

import org.junit.jupiter.api.Test;

class TST_AEStorageCellWailaTest {

    @Test
    void preservesFluidTypeAndLongAmountAcrossNbtTransfer() throws IOException {
        NBTTagCompound tag = new NBTTagCompound();
        TST_AEStorageCellHelper.writeWailaStacks(
            tag,
            new String[] { "water", null, "lava" },
            new long[] { Long.MAX_VALUE, 100, 0 },
            name -> {
                NBTTagCompound fluid = new NBTTagCompound();
                fluid.setString("FluidName", name);
                fluid.setInteger("Amount", 1);
                return fluid;
            });

        NBTTagCompound received = CompressedStreamTools
            .readCompressed(new ByteArrayInputStream(CompressedStreamTools.compress(tag)));
        assertEquals(1, received.getInteger("stackCount"));
        NBTTagList stacks = received.getTagList("stacks", Constants.NBT.TAG_COMPOUND);
        assertEquals(1, stacks.tagCount());
        NBTTagCompound water = stacks.getCompoundTagAt(0);
        assertEquals("water", water.getString("FluidName"));
        assertEquals(1, water.getInteger("Amount"));
        assertEquals(Long.MAX_VALUE, water.getLong("pullableAmount"));
    }

    @Test
    void keepsTopTenInStableOrderAndClearsStaleEntries() {
        NBTTagCompound tag = new NBTTagCompound();
        Integer[] slots = new Integer[16];
        long[] amounts = new long[slots.length];
        for (int i = 0; i < slots.length; i++) {
            slots[i] = i;
            amounts[i] = (long) Integer.MAX_VALUE + i / 2;
        }
        TST_AEStorageCellHelper.writeWailaStacks(tag, slots, amounts, slot -> {
            NBTTagCompound item = new NBTTagCompound();
            item.setInteger("slot", slot);
            return item;
        });
        assertEquals(16, tag.getInteger("stackCount"));
        NBTTagList stacks = tag.getTagList("stacks", Constants.NBT.TAG_COMPOUND);
        assertEquals(10, stacks.tagCount());
        int[] expected = { 14, 15, 12, 13, 10, 11, 8, 9, 6, 7 };
        for (int i = 0; i < expected.length; i++) {
            NBTTagCompound entry = stacks.getCompoundTagAt(i);
            assertEquals(expected[i], entry.getInteger("slot"));
            assertEquals(amounts[expected[i]], entry.getLong("pullableAmount"));
        }

        Arrays.fill(amounts, 0);
        TST_AEStorageCellHelper.writeWailaStacks(tag, slots, amounts, slot -> new NBTTagCompound());
        assertEquals(0, tag.getInteger("stackCount"));
        assertEquals(
            0,
            tag.getTagList("stacks", Constants.NBT.TAG_COMPOUND)
                .tagCount());
    }
}
