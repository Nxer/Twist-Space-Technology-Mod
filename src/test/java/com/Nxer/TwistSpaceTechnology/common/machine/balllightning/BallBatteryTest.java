package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import static java.math.BigInteger.ONE;
import static java.math.BigInteger.ZERO;
import static java.math.BigInteger.valueOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.math.BigInteger;
import java.util.Collections;
import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import gregtech.common.misc.GlobalEnergyWorldSavedData;
import gregtech.common.misc.GlobalVariableStorage;
import gregtech.common.misc.WirelessNetworkManager;
import gregtech.common.misc.spaceprojects.SpaceProjectManager;

class BallBatteryTest {

    private final BallBattery battery = new BallBattery();
    private final UUID owner = UUID.randomUUID();
    private final GlobalEnergyWorldSavedData previous = GlobalEnergyWorldSavedData.INSTANCE;

    @BeforeEach
    void connect() {
        GlobalEnergyWorldSavedData.INSTANCE = new GlobalEnergyWorldSavedData();
        battery.connect(Collections.emptyList(), Collections.emptyList(), valueOf(10));
        WirelessNetworkManager.setUserEU(owner, valueOf(12));
    }

    @AfterEach
    void removeTestOwner() {
        GlobalVariableStorage.GlobalEnergy.remove(owner);
        SpaceProjectManager.spaceTeams.remove(owner);
        GlobalEnergyWorldSavedData.INSTANCE = previous;
    }

    @Test
    void useGridThenLocalChargeWithoutSwitchingModes() {
        assertTrue(battery.chargeWireless(owner));
        assertEquals(valueOf(12), battery.balance(owner));
        assertEquals(valueOf(10), battery.balance(null));
        assertTrue(battery.pay(owner, valueOf(5), () -> true));
        assertEquals(ZERO, WirelessNetworkManager.getUserEU(owner));
        assertEquals(valueOf(7), battery.stored());
        assertTrue(battery.pay(owner, valueOf(5), () -> true));
        assertFalse(battery.pay(owner, valueOf(5), () -> fail("Unaffordable orders must not take inputs")));
        assertEquals(valueOf(2), battery.stored());
        WirelessNetworkManager.setUserEU(owner, valueOf(4));
        assertTrue(battery.chargeWireless(owner));
        assertEquals(valueOf(6), battery.stored());
        assertEquals(ZERO, WirelessNetworkManager.getUserEU(owner));
    }

    @Test
    void refundOnlyTheOrderToItsOriginalSources() {
        assertTrue(battery.chargeWireless(owner));
        assertFalse(battery.pay(owner, valueOf(5), () -> {
            assertEquals(ZERO, WirelessNetworkManager.getUserEU(owner));
            assertEquals(valueOf(7), battery.stored());
            return false;
        }));
        assertThrows(
            IllegalStateException.class,
            () -> battery.pay(owner, valueOf(5), () -> { throw new IllegalStateException(); }));
        assertEquals(valueOf(10), battery.stored());
        assertEquals(valueOf(2), WirelessNetworkManager.getUserEU(owner));
    }

    @Test
    void gridOnlyPaymentsCanExceedCapacityAndWiredPaymentsNeverUseTheGrid() {
        BigInteger cost = ONE.shiftLeft(70);
        WirelessNetworkManager.setUserEU(owner, cost.add(valueOf(10)));
        assertTrue(battery.chargeWireless(owner));
        assertFalse(battery.pay(null, cost, () -> fail("Wired orders cannot draw from the grid")));
        assertTrue(battery.pay(null, ONE, () -> true));
        assertTrue(battery.pay(owner, cost, () -> true));
        assertEquals(valueOf(9), battery.stored());
        assertEquals(ZERO, WirelessNetworkManager.getUserEU(owner));
    }

    @Test
    void firstOrderAlignsTheNextDepositWithoutLosingBufferedEnergy() {
        for (int offset = 1; offset < BallPower.ROUND; offset++) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setByteArray("storedEU", valueOf(8).toByteArray());
            tag.setLong("bufferedEU", 2);
            tag.setInteger("chargeTicks", offset);
            battery.load(tag);
            battery.connect(Collections.emptyList(), Collections.emptyList(), valueOf(10));

            assertEquals(valueOf(8), battery.balance(null));
            assertTrue(battery.pay(null, valueOf(3), () -> true));
            battery.startWiredRound();
            assertEquals(valueOf(7), battery.stored());
            for (int tick = 1; tick <= BallPower.ROUND; tick++) {
                assertEquals(tick == BallPower.ROUND, battery.tick(false));
            }
            assertEquals(valueOf(7), battery.stored());
            assertEquals(ZERO, battery.sampleChange(false));

            assertTrue(battery.pay(null, valueOf(3), () -> true));
            battery.startWiredRound();
            for (int tick = 1; tick <= BallPower.ROUND; tick++) {
                assertEquals(tick == BallPower.ROUND, battery.tick(false));
            }
            assertEquals(valueOf(4), battery.stored());
            assertEquals(valueOf(-3), battery.sampleChange(false));
        }
    }

    @Test
    void wiredDisplayNetsDepositsAndPaymentsRegardlessOfTheirOrder() {
        for (int paymentTick = 1; paymentTick <= BallPower.ROUND; paymentTick++) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setByteArray("storedEU", valueOf(6).toByteArray());
            tag.setLong("bufferedEU", 4);
            battery.load(tag);
            battery.connect(Collections.emptyList(), Collections.emptyList(), valueOf(10));
            assertEquals(ZERO, battery.sampleChange(true));
            for (int tick = 1; tick <= BallPower.ROUND; tick++) {
                assertEquals(tick == BallPower.ROUND, battery.tick(false));
                if (tick == paymentTick) assertTrue(battery.pay(null, valueOf(5), () -> true));
            }
            assertEquals(valueOf(5), battery.stored());
            assertEquals(ONE.negate(), battery.sampleChange(false));
            for (int tick = 0; tick < BallPower.ROUND; tick++) battery.tick(false);
            assertEquals(ZERO, battery.sampleChange(false));
        }
    }

    @Test
    void skipPartialMeterIntervalsAndIgnoreGridPayments() {
        for (int tick = 0; tick < 7; tick++) battery.tick(false);
        assertTrue(battery.chargeWireless(owner));
        assertEquals(ZERO, battery.sampleChange(true));
        assertTrue(battery.pay(owner, valueOf(5), () -> true));
        for (int tick = 7; tick < BallPower.ROUND; tick++) battery.tick(true);
        assertEquals(ZERO, battery.sampleChange(false));
        WirelessNetworkManager.setUserEU(owner, valueOf(10));
        for (int tick = 0; tick < BallPower.ROUND; tick++) battery.tick(true);
        assertTrue(battery.chargeWireless(owner));
        assertTrue(battery.pay(owner, valueOf(4), () -> true));
        assertEquals(valueOf(3), battery.sampleChange(false));
        assertEquals(valueOf(10), battery.stored());
    }

    @Test
    void pendingHatchDepositIsNeitherToppedUpNorSpendable() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setLong("bufferedEU", 4);
        battery.load(tag);
        battery.connect(Collections.emptyList(), Collections.emptyList(), valueOf(10));
        assertTrue(battery.chargeWireless(owner));
        assertEquals(valueOf(6), battery.stored());
        assertEquals(valueOf(12), battery.balance(owner));
        assertFalse(battery.pay(owner, valueOf(13), () -> fail("Pending deposit cannot fund an order")));
        for (int tick = 0; tick < BallPower.ROUND; tick++) battery.tick(true);
        assertEquals(valueOf(10), battery.stored());
        assertEquals(valueOf(6), WirelessNetworkManager.getUserEU(owner));
    }
}
