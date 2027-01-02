package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.IntUnaryOperator;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.processingLogics.TSTMEOutputTransaction;

import appeng.api.storage.data.IAEFluidStack;
import appeng.api.storage.data.IAEItemStack;
import gregtech.api.interfaces.IOutputBus;
import gregtech.api.interfaces.IOutputHatch;
import gregtech.api.interfaces.tileentity.IVoidable;
import gregtech.api.util.FluidEjectionHelper;
import gregtech.api.util.GTUtility;
import gregtech.api.util.ItemEjectionHelper;
import gregtech.common.tileentities.machines.outputme.MTEHatchOutputBusME;
import gregtech.common.tileentities.machines.outputme.MTEHatchOutputME;

final class BallOutput {

    private final List<TSTMEOutputTransaction<GTUtility.ItemId, ItemStack, IAEItemStack>> meItems = new ArrayList<>();
    private final List<TSTMEOutputTransaction<GTUtility.FluidId, FluidStack, IAEFluidStack>> meFluids = new ArrayList<>();
    private final ItemEjectionHelper normalItems;
    private final FluidEjectionHelper normalFluids;
    private final boolean protectItems;
    private final boolean protectFluids;

    BallOutput(IVoidable machine, boolean preflight) {
        protectItems = machine.protectsExcessItem();
        protectFluids = machine.protectsExcessFluid();
        // Only protected outputs limit a batch. At delivery always try every eligible port first.
        normalItems = preflight && !protectItems ? null : collectBuses(machine, preflight);
        normalFluids = preflight && !protectFluids ? null : collectHatches(machine, preflight);
    }

    // Request exact accepted amounts even when voiding. Recheck ME cell capacity before committing long stacks.
    private ItemEjectionHelper collectBuses(IVoidable machine, boolean preflight) {
        List<IOutputBus> buses = new ArrayList<>();
        for (IOutputBus bus : machine.getOutputBusses()) {
            if (bus instanceof MTEHatchOutputBusME me) {
                meItems.add(TSTMEOutputTransaction.forItems(me, true, true));
            } else {
                buses.add(bus);
            }
        }
        return buses.isEmpty() ? null : new ItemEjectionHelper(buses, true, preflight);
    }

    private FluidEjectionHelper collectHatches(IVoidable machine, boolean preflight) {
        List<IOutputHatch> hatches = new ArrayList<>();
        for (IOutputHatch hatch : machine.getOutputHatches()) {
            if (hatch instanceof MTEHatchOutputME me) {
                meFluids.add(TSTMEOutputTransaction.forFluids(me, true, true));
            } else {
                hatches.add(hatch);
            }
        }
        return hatches.isEmpty() ? null : new FluidEjectionHelper(hatches, true, preflight);
    }

    long remainder(ItemStack template, long amount) {
        long remaining = amount;
        for (var me : meItems) {
            remaining -= me.reserve(template, remaining);
            if (remaining == 0) return 0;
        }
        return finish(
            remaining,
            protectItems,
            normalItems == null ? null
                : offered -> normalItems.ejectItems(Collections.singletonList(template), offered));
    }

    long remainder(FluidStack template, long amount) {
        long remaining = amount;
        for (var me : meFluids) {
            remaining -= me.reserve(template, remaining);
            if (remaining == 0) return 0;
        }
        return finish(
            remaining,
            protectFluids,
            normalFluids == null ? null
                : offered -> normalFluids.ejectFluids(Collections.singletonList(template), offered));
    }

    // Bound calls to legacy int-only ports. Only the protected remainder needs another delivery attempt.
    static long finish(long remaining, boolean protect, IntUnaryOperator eject) {
        for (int chunk = 0; eject != null && remaining > 0 && chunk < 64; chunk++) {
            int offered = (int) Math.min(Integer.MAX_VALUE, remaining);
            int accepted = eject.applyAsInt(offered);
            remaining -= accepted;
            if (accepted < offered) break;
        }
        return protect ? remaining : 0;
    }

    void commit() {
        meItems.forEach(TSTMEOutputTransaction::commit);
        meFluids.forEach(TSTMEOutputTransaction::commit);
        if (normalItems != null) normalItems.commit();
        if (normalFluids != null) normalFluids.commit();
    }
}
