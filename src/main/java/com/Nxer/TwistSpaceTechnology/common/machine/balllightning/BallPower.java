package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import java.math.BigInteger;

import com.github.bsideup.jabel.Desugar;

/** All work, fees and round limits are in EU. Convert to EU/t only for display. */
public final class BallPower {

    public static final long G = 1_000_000_000L;
    public static final int ROUND = 20;
    public static final int CYCLE = 120;
    public static final int NORMAL = 1000;
    public static final int MIN_RATE = 125;
    private static final BigInteger SCALE = BigInteger.valueOf(NORMAL);
    private static final BigInteger PRICE_SCALE = BigInteger.valueOf(1_000_000);

    @Desugar
    public record Admission(long slots, BigInteger unit) {}

    @Desugar
    public record Order(BigInteger slice, BigInteger cost) {}

    public final long field;
    public final BigInteger storage;
    public final BigInteger rated;
    public final long slotLimit;
    private final long entryLimit;
    private final int rate;
    private final BigInteger price;
    private final BigInteger denominator;
    private final BigInteger ratedSquare;

    public static boolean useWireless(int fieldTier, int matrixTier, boolean hasEnergyHatch) {
        return !hasEnergyHatch && (fieldTier == 4 || matrixTier == 4);
    }

    /** rate is in thousandths, zero means unlimited. */
    public BallPower(int fieldTier, int matrixTier, boolean wireless, boolean enabled, int percent, int rate) {
        field = 10 * G << (fieldTier - 1);
        BigInteger laser = BigInteger.ONE.shiftLeft(41 + 4 * (matrixTier - 1));
        storage = laser.multiply(BigInteger.valueOf(480L << (fieldTier - 1)));
        rated = (wireless ? storage : laser.shiftLeft(2)).multiply(BigInteger.valueOf(ROUND));
        this.rate = enabled ? rate : NORMAL;
        long selected = field / 100 * percent;
        slotLimit = Math.min(field, selected);
        entryLimit = enabled && !downclock() ? selected : slotLimit;
        price = downclock()
            ? BigInteger.valueOf(Math.round((1 + Math.log(this.rate / 1000.0) / Math.log(2) / 4) * 1_000_000))
            : PRICE_SCALE;
        ratedSquare = rated.multiply(rated);
        denominator = ratedSquare.multiply(BigInteger.valueOf(field));
    }

    private boolean downclock() {
        return rate > 0 && rate < NORMAL;
    }

    public Admission admit(long base, int voltageGap, int coil, BigInteger raw) {
        return admit(base, voltageGap, coil, raw, true);
    }

    public Admission admit(long base, int voltageGap, int coil, BigInteger raw, boolean allowBoost) {
        if (voltageGap > 1 || base <= 0 || raw.signum() <= 0) return null;
        long demand = voltageGap == 1 ? Math.max(base, 2 * field) : base;
        if (demand > entryLimit || !allowBoost && demand > field) return null;
        BigInteger work = raw.multiply(BigInteger.valueOf(20 - Math.max(0, coil - 1)));
        BigInteger divisor = BigInteger.valueOf(20);
        if (demand > field) {
            work = work.multiply(
                BigInteger.valueOf(demand)
                    .pow(4));
            divisor = divisor.multiply(
                BigInteger.valueOf(field)
                    .pow(4));
        }
        return new Admission(Math.min(field, demand), ceil(work, divisor));
    }

    public BigInteger available(BigInteger prepaid, BigInteger balance) {
        if (rate == 0) return balance;
        return rated.multiply(BigInteger.valueOf(rate))
            .divide(SCALE)
            .subtract(prepaid)
            .max(BigInteger.ZERO);
    }

    public BigInteger discounted(BigInteger work) {
        return downclock() ? ceil(work.multiply(price), PRICE_SCALE) : work;
    }

    public long occupied(long slots, BigInteger work) {
        return fieldDemand(slots, work).min(BigInteger.valueOf(field))
            .longValueExact();
    }

    /** Uncapped display value in field units, using the same squared multiplier as the fee. */
    public BigInteger fieldDemand(long slots, BigInteger work) {
        if (downclock() || work.compareTo(rated) <= 0) return BigInteger.valueOf(slots);
        return ceil(theoretical(slots, work), ratedSquare);
    }

    private BigInteger theoretical(long slots, BigInteger work) {
        return ratedSquare.multiply(BigInteger.valueOf(slots - G))
            .add(
                work.multiply(work)
                    .multiply(BigInteger.valueOf(G)));
    }

    /** Provisional loss curve: theoretical occupancy / rated field, applied once to the new work. */
    public BigInteger fee(long slots, BigInteger prepaid, BigInteger work) {
        return fee(slots, prepaid, work, BigInteger.ZERO);
    }

    /** Only opted-in work pays the surcharge. Downclocking still applies once to the whole batch. */
    BigInteger fee(long slots, BigInteger prepaid, BigInteger work, BigInteger regular) {
        if (downclock()) return discounted(work);
        return regular.add(priceAt(slots, prepaid.add(work), work.subtract(regular)));
    }

    boolean lossless(long slots, BigInteger total) {
        return total.compareTo(rated) <= 0 || theoretical(slots, total).compareTo(denominator) <= 0;
    }

    private BigInteger priceAt(long slots, BigInteger total, BigInteger work) {
        if (total.compareTo(rated) <= 0 || downclock()) return discounted(work);
        BigInteger occupancy = theoretical(slots, total);
        if (occupancy.compareTo(denominator) <= 0) return work;
        return ceil(work.multiply(occupancy), denominator);
    }

    /** Find the fewest affordable whole rounds. A boost that would not advance delivery costs nothing. */
    public Order quote(Admission entry, BigInteger balance) {
        return quote(entry, balance, true);
    }

    Order quote(Admission entry, BigInteger balance, boolean allowBoost) {
        BigInteger unit = entry.unit();
        if (!allowBoost) balance = balance.min(unit);
        if (discounted(unit).compareTo(balance) > 0) return null;
        BigInteger cap = available(BigInteger.ZERO, balance).min(unit);
        BigInteger low = ceil(unit, cap);
        BigInteger high = ceil(unit, rated.min(cap));
        while (low.compareTo(high) < 0) {
            BigInteger rounds = low.add(high)
                .shiftRight(1);
            if (priceAt(entry.slots(), ceil(unit, rounds), unit).compareTo(balance) > 0) {
                low = rounds.add(BigInteger.ONE);
            } else high = rounds;
        }
        BigInteger slice = ceil(unit, low).max(rated.min(cap));
        return new Order(slice, priceAt(entry.slots(), slice, unit));
    }

    public BigInteger budget(long slots, BigInteger prepaid, BigInteger balance) {
        return additional(slots, prepaid, balance, BigInteger.ZERO, BigInteger.ZERO, true);
    }

    /** Invert the price for a fixed set of recipes. Never rescan inventories while sizing a batch. */
    BigInteger additional(long slots, BigInteger prepaid, BigInteger balance, BigInteger planned, BigInteger regular,
        boolean allowBoost) {
        BigInteger bound = available(prepaid, balance);
        if (downclock()) return bound.min(
            balance.multiply(PRICE_SCALE)
                .divide(price))
            .subtract(planned);
        BigInteger high = bound.min(balance)
            .subtract(planned);
        if (high.signum() <= 0) return BigInteger.ZERO;
        if (affordable(slots, prepaid, balance, planned, regular, high, allowBoost)) return high;
        BigInteger low = BigInteger.ZERO;
        while (high.subtract(low)
            .compareTo(BigInteger.ONE) > 0) {
            BigInteger mid = high.add(low)
                .shiftRight(1);
            if (affordable(slots, prepaid, balance, planned, regular, mid, allowBoost)) low = mid;
            else high = mid;
        }
        return low;
    }

    boolean affordable(long slots, BigInteger prepaid, BigInteger balance, BigInteger planned, BigInteger regular,
        BigInteger extra, boolean allowBoost) {
        BigInteger next = planned.add(extra);
        if (!allowBoost && !lossless(slots, prepaid.add(next))) return false;
        if (allowBoost && regular.signum() > 0 && !lossless(slots, prepaid.add(regular))) return false;
        return fee(slots, prepaid, next, allowBoost ? regular : regular.add(extra)).compareTo(balance) <= 0;
    }

    private static BigInteger ceil(BigInteger value, BigInteger divisor) {
        return value.add(divisor)
            .subtract(BigInteger.ONE)
            .divide(divisor);
    }
}
