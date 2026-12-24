package com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2;

import static com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2.TST_Gui_BallLightning.RateField.validate;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class BallLightningRateFieldTest {

    @Test
    void onlyExplicitZeroRemovesTheLimit() {
        assertEquals(0, validate("0", 0, 8));
        assertEquals(0, validate(" 0 ", 0, 8));
        assertEquals(8, validate("", 0, 8));
        assertEquals(8, validate("invalid", 0, 8));
        assertEquals(8, validate("1-1", 0, 8));
        assertEquals(8, validate("-1", -1, 8));
        assertEquals(8, validate("1/0", Double.POSITIVE_INFINITY, 8));
        assertEquals(8, validate("0/0", Double.NaN, 8));
    }

    @Test
    void validNumbersRestoreTheLimitAndKeepExistingBounds() {
        assertEquals(0, validate("", 0, 0));
        assertEquals(0.125, validate("0.0001", 0.0001, 0));
        assertEquals(0.25, validate("1/4", 0.25, 0));
        assertEquals(1, validate("1", 1, 0));
        assertEquals(8, validate("8", 8, 0));
        assertEquals(2147483.647, validate("1e12", 1e12, 8));
    }
}
