package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import org.junit.jupiter.api.Test;

import gregtech.api.enums.VoidingMode;
import gregtech.api.interfaces.IOutputBus;
import gregtech.api.interfaces.IOutputHatch;
import gregtech.api.interfaces.tileentity.IVoidable;
import gregtech.api.util.GTUtility;

class BallOutputTest {

    private static final long BATCH = 918_373_085_564L;

    @Test
    void missingPortsOnlyBlockProtectedProducts() {
        for (int flags = 0; flags < 4; flags++) {
            for (boolean preflight : new boolean[] { true, false }) {
                Ports ports = new Ports();
                ports.items = (flags & 1) != 0;
                ports.fluids = (flags & 2) != 0;
                BallOutput output = new BallOutput(ports, preflight);
                assertEquals(ports.items ? BATCH : 0, output.remainder((ItemStack) null, BATCH));
                assertEquals(ports.fluids ? BATCH : 0, output.remainder((FluidStack) null, BATCH));
                assertEquals(!preflight || ports.items, ports.checkedBuses);
                assertEquals(!preflight || ports.fluids, ports.checkedHatches);
                if (!preflight) output.commit();
            }
        }
    }

    @Test
    void voidingStillFillsTheBusAndProtectionKeepsOnlyTheRemainder() {
        for (boolean protect : new boolean[] { true, false }) {
            AtomicLong accepted = new AtomicLong();
            long left = BallOutput.finish(3_000_000_000L, protect, offered -> {
                int stored = Math.min(47, offered);
                accepted.addAndGet(stored);
                return stored;
            });
            assertEquals(47, accepted.get());
            assertEquals(protect ? 3_000_000_000L - 47 : 0, left);
            assertEquals(0, BallOutput.finish(left, protect, offered -> {
                accepted.addAndGet(offered);
                return offered;
            }));
            assertEquals(protect ? 3_000_000_000L : 47, accepted.get());
        }
    }

    @Test
    void largeDeliveriesRespectThePerRoundCallLimit() {
        long limit = 64L * Integer.MAX_VALUE;
        long pending = BallOutput.finish(BATCH, true, offered -> offered);
        assertEquals(BATCH - limit, pending);
        assertEquals(pending, BallOutput.finish(pending, true, offered -> 0));
        assertEquals(0, BallOutput.finish(pending, false, offered -> 0));
    }

    // GT's mode enum initializes the client textures. Exercise the two server-side flags independently.
    private static final class Ports implements IVoidable {

        private boolean items;
        private boolean fluids;
        private boolean checkedBuses;
        private boolean checkedHatches;

        @Override
        public boolean supportsVoidProtection() {
            return true;
        }

        @Override
        public boolean protectsExcessItem() {
            return items;
        }

        @Override
        public boolean protectsExcessFluid() {
            return fluids;
        }

        @Override
        public VoidingMode getVoidingMode() {
            throw new AssertionError();
        }

        @Override
        public void setVoidingMode(VoidingMode mode) {
            throw new AssertionError();
        }

        @Override
        public List<IOutputBus> getOutputBusses() {
            checkedBuses = true;
            return Collections.emptyList();
        }

        @Override
        public List<IOutputHatch> getOutputHatches() {
            checkedHatches = true;
            return Collections.emptyList();
        }

        @Override
        public boolean canDumpItemToME(List<GTUtility.ItemId> outputs) {
            return false;
        }

        @Override
        public boolean canDumpFluidToME(List<GTUtility.FluidId> outputs) {
            return false;
        }
    }
}
