package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.Test;

import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallInventory.Preview;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallInventory.Product;

class BallPreviewTest {

    @Test
    void idleTerminalHasNoOutputRowsOrRate() {
        BallJobs jobs = new BallJobs();
        assertSame(Preview.EMPTY, jobs.preview());
        assertFalse(jobs.showRate());
    }

    @Test
    void previewCopiesTemplatesAndKeepsExactLongAmounts() {
        ItemStack item = new ItemStack(new Item(), 1, 0);
        Preview preview = Preview
            .capture(Collections.singletonList(new Product<>(item, Long.MAX_VALUE)), Collections.emptyList());
        var row = preview.items()
            .get(0);
        assertNotSame(item, row.itemStack());
        assertEquals(Long.MAX_VALUE, row.stackSize());
        row.itemStack().stackSize = 7;
        assertEquals(1, item.stackSize);
        assertEquals(0, preview.hidden());
    }

    @Test
    void theDisplayLimitDoesNotTruncateTheDeliveryBuffer() {
        List<Product<ItemStack>> items = new ArrayList<>();
        Item item = new Item();
        for (int i = 0; i < 11; i++) items.add(new Product<>(new ItemStack(item, 1, i), i + 1L));
        Preview preview = Preview.capture(items, Collections.emptyList());
        assertEquals(
            8,
            preview.items()
                .size());
        assertEquals(3, preview.hidden());
        assertEquals(11, items.size());
        assertThrows(UnsupportedOperationException.class, preview.items()::clear);
        items.clear();
        assertEquals(
            8,
            preview.items()
                .size());
        assertSame(Preview.EMPTY, Preview.capture(items, Collections.emptyList()));
    }
}
