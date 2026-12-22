package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import static java.math.BigInteger.ZERO;
import static java.math.BigInteger.valueOf;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;

import net.minecraft.nbt.NBTTagCompound;

import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.common.misc.WirelessNetworkManager;
import tectech.thing.metaTileEntity.hatch.MTEHatchEnergyTunnel;

public final class BallBattery {

    private static final BigInteger MAX_LONG = valueOf(Long.MAX_VALUE);
    private final List<MTEHatch> ordinary = new ArrayList<>();
    private final List<MTEHatch> lasers = new ArrayList<>();
    private BigInteger stored = ZERO;
    private BigInteger capacity = ZERO;
    private BigInteger sampleStart;
    private long buffered;
    private long room;
    private int ticks;

    public void connect(List<? extends MTEHatch> regular, List<MTEHatch> exotic, BigInteger limit) {
        ordinary.clear();
        lasers.clear();
        ordinary.addAll(regular);
        for (MTEHatch hatch : exotic) {
            (hatch instanceof MTEHatchEnergyTunnel ? lasers : ordinary).add(hatch);
        }
        capacity = limit;
        stored = stored.min(capacity);
        updateRoom();
    }

    public int voltageTier() {
        int best = -1;
        for (MTEHatch hatch : ordinary) if (hatch.isValid()) best = Math.max(best, hatch.mTier);
        for (MTEHatch hatch : lasers) if (hatch.isValid()) best = Math.max(best, hatch.mTier);
        return best;
    }

    private void updateRoom() {
        room = capacity.subtract(stored)
            .min(MAX_LONG)
            .longValue();
        buffered = Math.min(buffered, room);
    }

    public boolean chargeWireless(UUID owner) {
        if (owner == null || room == 0) return false;
        // Ordinary hatches have already paid for the buffered EU awaiting the next 20-tick deposit.
        BigInteger missing = capacity.subtract(stored)
            .subtract(valueOf(buffered));
        if (missing.signum() <= 0) return false;
        BigInteger amount = missing.min(WirelessNetworkManager.getUserEU(owner));
        if (amount.signum() <= 0 || !WirelessNetworkManager.addEUToGlobalEnergyMap(owner, amount.negate()))
            return false;
        stored = stored.add(amount);
        updateRoom();
        return true;
    }

    public boolean tick(boolean wireless) {
        ++ticks;
        if (!wireless && ticks % 4 == 0) drawOrdinary(4);
        if (ticks < BallPower.ROUND) return false;
        deposit(wireless);
        return true;
    }

    /** Close a partial idle interval only when work starts, or when resuming an old off-phase save. */
    public void startWiredRound() {
        if (ticks == 0) return;
        if (ticks % 4 != 0) drawOrdinary(ticks % 4);
        deposit(false);
        sampleStart = null;
    }

    private void drawOrdinary(int interval) {
        for (MTEHatch hatch : ordinary) {
            if (buffered == room) break;
            buffered += draw(hatch, room - buffered, interval);
        }
    }

    private void deposit(boolean wireless) {
        if (buffered != 0) {
            stored = stored.add(valueOf(buffered));
            buffered = 0;
        }
        if (!wireless) {
            for (MTEHatch hatch : lasers) {
                long free = capacity.subtract(stored)
                    .min(MAX_LONG)
                    .longValue();
                if (free == 0) break;
                stored = stored.add(valueOf(draw(hatch, free, ticks)));
            }
        }
        ticks = 0;
        updateRoom();
    }

    private static long draw(MTEHatch hatch, long free, int interval) {
        if (free <= 0 || !hatch.isValid()) return 0;
        IGregTechTileEntity tile = hatch.getBaseMetaTileEntity();
        long limit = Math.min(free, tile.getStoredEU());
        long volts = hatch.maxEUInput();
        long amps = hatch.maxWorkingAmperesIn();
        if (limit <= 0 || volts <= 0 || amps <= 0) return 0;
        if (volts <= limit / amps / interval) limit = volts * amps * interval;
        return tile.decreaseStoredEnergyUnits(limit, false) ? limit : 0;
    }

    public BigInteger stored() {
        return stored;
    }

    /** Difference between complete rounds. A partial interval has no per-second rate. */
    public BigInteger sampleChange(boolean reset) {
        BigInteger previous = sampleStart;
        sampleStart = ticks == 0 ? stored : null;
        return reset || previous == null ? ZERO : stored.subtract(previous);
    }

    BigInteger balance(UUID network) {
        return network == null ? stored : stored.add(WirelessNetworkManager.getUserEU(network));
    }

    /** Charge the grid first. Only the order payment is reversible, never the preceding top-up. */
    boolean pay(UUID network, BigInteger cost, BooleanSupplier takeInputs) {
        if (cost.signum() < 0) return false;
        BigInteger grid = network == null ? ZERO : cost.min(WirelessNetworkManager.getUserEU(network));
        BigInteger local = cost.subtract(grid);
        if (local.compareTo(stored) > 0) return false;
        if (grid.signum() > 0 && !WirelessNetworkManager.addEUToGlobalEnergyMap(network, grid.negate())) return false;
        stored = stored.subtract(local);
        boolean committed = false;
        try {
            committed = takeInputs.getAsBoolean();
            return committed;
        } finally {
            if (!committed) {
                stored = stored.add(local);
                if (grid.signum() > 0) WirelessNetworkManager.addEUToGlobalEnergyMap(network, grid);
            }
            if (local.signum() > 0) updateRoom();
        }
    }

    public void save(NBTTagCompound tag) {
        tag.setByteArray("storedEU", stored.toByteArray());
        tag.setLong("bufferedEU", buffered);
        tag.setInteger("chargeTicks", ticks);
    }

    public void load(NBTTagCompound tag) {
        sampleStart = null;
        stored = number(tag, "storedEU");
        buffered = Math.max(0L, tag.getLong("bufferedEU"));
        ticks = Math.floorMod(tag.getInteger("chargeTicks"), BallPower.ROUND);
    }

    static BigInteger number(NBTTagCompound tag, String name) {
        byte[] bytes = tag.getByteArray(name);
        return bytes.length == 0 ? ZERO : new BigInteger(bytes).max(ZERO);
    }
}
