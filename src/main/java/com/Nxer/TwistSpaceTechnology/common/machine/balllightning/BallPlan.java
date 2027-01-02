package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import static java.math.BigInteger.ZERO;
import static java.math.BigInteger.valueOf;

import java.math.BigInteger;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongUnaryOperator;

import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallPower.Admission;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallPower.Order;
import com.github.bsideup.jabel.Desugar;

/** Reservations here only touch the current input snapshot. Commit once after all priority levels. */
final class BallPlan<K> {

    @Desugar
    record Offer<K> (K recipe, Admission entry, int priority, boolean allowBoost, LongUnaryOperator reserve) {}

    private final BallPower power;
    private final BigInteger prepaid;
    private final BigInteger balance;
    private final BigInteger bound;
    private final Map<K, Long> occupied = new HashMap<>();
    private BigInteger regular = ZERO;

    long slots;
    BigInteger planned = ZERO;
    K longRecipe;
    Order order;
    BigInteger remaining = ZERO;

    BallPlan(BallPower power, BigInteger prepaid, BigInteger balance, long held, K running) {
        this.power = power;
        this.prepaid = prepaid;
        this.balance = balance;
        bound = power.available(prepaid, balance);
        slots = held;
        if (running != null) occupied.put(running, held);
    }

    BigInteger cost() {
        return order != null ? order.cost() : power.fee(slots, prepaid, planned, regular);
    }

    void allocate(List<Offer<K>> offers, int cursor) {
        offers.sort((a, b) -> Integer.compare(b.priority(), a.priority()));
        for (int start = 0; start < offers.size() && planned.compareTo(bound) < 0;) {
            int end = start + 1;
            while (end < offers.size() && offers.get(end)
                .priority()
                == offers.get(start)
                    .priority())
                end++;
            List<Offer<K>> level = offers.subList(start, end);
            Collections.rotate(level, -Math.floorMod(cursor, level.size()));
            for (Offer<K> offer : level) {
                if (occupied.containsKey(offer.recipe())) continue;
                admitFirst(offer);
                if (order != null) return;
            }
            fill(level);
            start = end;
        }
    }

    private void admitFirst(Offer<K> offer) {
        Admission entry = offer.entry();
        long next = slots + entry.slots();
        if (next > power.slotLimit) return;
        BigInteger unit = entry.unit();
        if (planned.add(unit)
            .compareTo(bound) > 0
            || !power.affordable(next, prepaid, balance, planned, regular, unit, offer.allowBoost())) {
            if (planned.signum() != 0 || prepaid.signum() != 0 || unit.compareTo(power.rated.min(bound)) <= 0) return;
            Order quote = power.quote(entry, balance, offer.allowBoost());
            if (quote == null || offer.reserve()
                .applyAsLong(1) == 0) return;
            order = quote;
            longRecipe = offer.recipe();
            slots = next;
            planned = quote.slice();
            remaining = unit.subtract(planned);
            return;
        }
        if (offer.reserve()
            .applyAsLong(1) == 0) return;
        occupied.put(offer.recipe(), entry.slots());
        slots = next;
        add(offer, unit);
    }

    private void fill(List<Offer<K>> offers) {
        BigInteger spare = null;
        boolean boosted = false;
        for (Offer<K> offer : offers) {
            if (planned.compareTo(bound) >= 0) return;
            Long held = occupied.get(offer.recipe());
            if (held == null || offer.entry()
                .slots() > held || slots > power.slotLimit) continue;
            if (spare == null || boosted != offer.allowBoost()) {
                boosted = offer.allowBoost();
                spare = power.additional(slots, prepaid, balance, planned, regular, boosted);
            }
            BigInteger unit = offer.entry()
                .unit();
            long limit = spare.divide(unit)
                .min(valueOf(Long.MAX_VALUE))
                .longValue();
            if (limit <= 0) continue;
            long copies = offer.reserve()
                .applyAsLong(limit);
            if (copies == 0) continue;
            BigInteger added = unit.multiply(valueOf(copies));
            add(offer, added);
            spare = spare.subtract(added);
        }
    }

    private void add(Offer<K> offer, BigInteger amount) {
        planned = planned.add(amount);
        if (!offer.allowBoost()) regular = regular.add(amount);
    }
}
