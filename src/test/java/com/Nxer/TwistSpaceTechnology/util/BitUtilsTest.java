package com.Nxer.TwistSpaceTechnology.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BitUtilsTest {

    @Test
    void encodeHandlesEmptyPartialAndExtremePatterns() {
        assertEquals((byte) 0, BitUtils.encodeBooleansToByte());
        assertEquals((byte) 0b0000_0101, BitUtils.encodeBooleansToByte(true, false, true));
        assertEquals((byte) 0, BitUtils.encodeBooleansToByte(false, false, false, false, false, false, false, false));
        assertEquals((byte) 0xFF, BitUtils.encodeBooleansToByte(true, true, true, true, true, true, true, true));
    }

    @Test
    void highestBitSignBitHandledAsUnsigned() {
        byte encoded = BitUtils.encodeBooleansToByte(false, false, false, false, false, false, false, true);

        assertEquals((byte) 0x80, encoded);
        assertArrayEquals(
            new boolean[] { false, false, false, false, false, false, false, true },
            BitUtils.decodeBooleansFromByte(encoded));
        assertTrue(BitUtils.getBooleanDecodeFromByte(encoded, 7));
        assertFalse(BitUtils.getBooleanDecodeFromByte(encoded, 0));
    }

    @Test
    void allByteValuesRoundTripAndMatchSingleBitDecode() {
        for (int raw = Byte.MIN_VALUE; raw <= Byte.MAX_VALUE; raw++) {
            byte value = (byte) raw;
            boolean[] decoded = BitUtils.decodeBooleansFromByte(value);

            assertEquals(8, decoded.length);
            assertEquals(value, BitUtils.encodeBooleansToByte(decoded));
            for (int bitIndex = 0; bitIndex < 8; bitIndex++) {
                assertEquals(decoded[bitIndex], BitUtils.getBooleanDecodeFromByte(value, bitIndex));
            }
        }
    }

    @Test
    void encodeRejectsMoreThanEightBooleans() {
        assertThrows(
            IllegalArgumentException.class,
            () -> BitUtils.encodeBooleansToByte(true, true, true, true, true, true, true, true, true));
    }

    @Test
    void getBooleanDecodeRejectsOutOfRangeIndex() {
        assertThrows(IllegalArgumentException.class, () -> BitUtils.getBooleanDecodeFromByte((byte) 0, -1));
        assertThrows(IllegalArgumentException.class, () -> BitUtils.getBooleanDecodeFromByte((byte) 0, 8));
        assertThrows(
            IllegalArgumentException.class,
            () -> BitUtils.getBooleanDecodeFromByte((byte) 0, Integer.MIN_VALUE));
        assertThrows(
            IllegalArgumentException.class,
            () -> BitUtils.getBooleanDecodeFromByte((byte) 0, Integer.MAX_VALUE));
    }
}
