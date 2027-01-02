package com.Nxer.TwistSpaceTechnology.common.api;

import static com.Nxer.TwistSpaceTechnology.common.api.ModBlocksHandler.resolve;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.fail;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

import org.junit.jupiter.api.Test;

class ModBlocksHandlerTest {

    private final Block air = new Block(Material.air) {};
    private final Block testCasing = new Block(Material.rock) {};

    @Test
    void registeredBlockKeepsMetadataWithoutLoadingTestCasing() {
        Block registered = new Block(Material.rock) {};
        var result = resolve(registered, 14, air, () -> fail("Unexpected fallback"));
        assertSame(registered, result.block());
        assertEquals(14, result.meta());
    }

    @Test
    void missingBlockUsesTestCasingAtMetaZero() {
        var result = resolve(null, 4, air, () -> testCasing);
        assertSame(testCasing, result.block());
        assertEquals(0, result.meta());
    }

    @Test
    void airUsesTestCasingAtMetaZero() {
        var result = resolve(air, 9, air, () -> testCasing);
        assertSame(testCasing, result.block());
        assertEquals(0, result.meta());
    }
}
