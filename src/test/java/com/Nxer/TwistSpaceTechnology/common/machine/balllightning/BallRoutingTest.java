package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import static com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallPower.G;
import static com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallRouting.JOINT;
import static java.math.BigInteger.ONE;
import static java.math.BigInteger.ZERO;
import static java.math.BigInteger.valueOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;

import org.junit.jupiter.api.Test;

import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallPlan.Offer;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallPower.Admission;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallRouting.Rule;

class BallRoutingTest {

    private final BallPower power = new BallPower(1, 1, false, true, 200, 4000);
    private final BigInteger rated = power.rated;

    @Test
    void unpaintedUsesUnlockedMapsAndSingleModeOverridesTheGroup() {
        BallRouting routing = new BallRouting();
        routing.set(1, new Rule(2, -25, false));
        routing.set(-1, new Rule(3, 500, true));
        for (int tier = 1; tier <= 3; tier++) {
            assertTrue(routing.matches(-1, JOINT, tier, 0));
            assertFalse(routing.matches(-1, JOINT, tier, 1));
            assertEquals(tier >= 2, routing.matches(-1, JOINT, tier, 2));
            assertEquals(tier == 3, routing.matches(-1, JOINT, tier, 3));
            assertFalse(routing.matches(1, JOINT, tier, 0));
            assertTrue(routing.matches(1, 0, tier, 0));
            assertFalse(routing.matches(1, 0, tier, 2));
            assertEquals(tier >= 2, routing.matches(1, JOINT, tier, 2));
        }
    }

    @Test
    void groupSelectorSkipsLegacyAndLockedModesInBothDirections() {
        for (int tier = 1; tier <= 3; tier++) {
            int mode = 0;
            for (int i = 0; i < tier; i++) {
                int next = BallRouting.nextMode(mode, tier, false);
                assertTrue(BallRouting.unlocked(next, tier));
                assertEquals(mode, BallRouting.nextMode(next, tier, true));
                mode = next;
            }
            assertEquals(0, mode);
        }
        assertEquals(2, BallRouting.nextMode(0, 3, false));
        assertEquals(3, BallRouting.nextMode(2, 3, false));
        assertEquals(0, BallRouting.nextMode(3, 2, false));
    }

    @Test
    void allDyesAndTheUnpaintedGroupSurviveReload() {
        BallRouting routing = new BallRouting();
        for (int i = -1; i < 16; i++) routing.set(i, new Rule(i < 0 ? 0 : 3, i - 8, i % 2 == 0));
        BallRouting copy = new BallRouting();
        copy.load(routing.save());
        for (int i = -1; i < 16; i++) assertEquals(routing.get(i), copy.get(i));
        copy.load(new BallRouting().save());
        assertEquals(new Rule(0, 0, true), copy.get(15));
    }

    private static final class Stock {

        long left;

        Stock(long left) {
            this.left = left;
        }

        Offer<String> offer(String recipe, int priority, long slots, BigInteger unit, boolean boost) {
            return new Offer<>(recipe, new Admission(slots, unit), priority, boost, max -> {
                long copies = Math.min(left, max);
                left -= copies;
                return copies;
            });
        }
    }

    @SafeVarargs
    private final BallPlan<String> run(int cursor, BigInteger balance, Offer<String>... offers) {
        BallPlan<String> plan = new BallPlan<>(power, ZERO, balance, 0, null);
        plan.allocate(new ArrayList<>(Arrays.asList(offers)), cursor);
        assertTrue(
            plan.cost()
                .compareTo(balance) <= 0);
        return plan;
    }

    @Test
    void lowPriorityOnlyConsumesTheRemainderAndBlockedOrdersDoNotStarveIt() {
        Stock orders = new Stock(3);
        Stock passive = new Stock(10);
        BallPlan<String> plan = run(
            1,
            valueOf(5),
            passive.offer("fusion", -10, G, ONE, true),
            new Stock(0).offer("blocked", Integer.MAX_VALUE, power.field, ONE, true),
            orders.offer("arc", 10, G, ONE, false));
        assertEquals(0, orders.left);
        assertEquals(8, passive.left);
        assertEquals(2 * G, plan.slots);
        assertEquals(valueOf(5), plan.cost());
    }

    @Test
    void equalPrioritiesRotateAndReserveOnePerRecipeBeforeFilling() {
        for (int cursor = 0; cursor < 2; cursor++) {
            Stock a = new Stock(10);
            Stock b = new Stock(10);
            run(cursor, valueOf(5), a.offer("arc", 0, G, ONE, false), b.offer("plasma", 0, G, ONE, true));
            assertEquals(cursor == 0 ? 6 : 9, a.left);
            assertEquals(cursor == 0 ? 9 : 6, b.left);
        }
    }

    @Test
    void sameRecipeDifferentColorsPayOneSlotAndCompetingMapsCannotDoubleSpend() {
        Stock shared = new Stock(3);
        Stock second = new Stock(4);
        BallPlan<String> plan = run(
            0,
            valueOf(20),
            shared.offer("arc", 1, G, ONE, false),
            second.offer("arc", 0, G, ONE, true),
            shared.offer("plasma", 0, 2 * G, ONE, true));
        assertEquals(G, plan.slots);
        assertEquals(valueOf(7), plan.cost());
        assertEquals(0, shared.left + second.left);
    }

    @Test
    void regularGroupPaysNoSurchargeWhenAnotherGroupBoosts() {
        Stock regular = new Stock(1);
        Stock boost = new Stock(4);
        BallPlan<String> plan = run(
            0,
            rated.multiply(valueOf(10)),
            regular.offer("arc", 1, G, rated, false),
            boost.offer("fusion", 0, G, rated, true));
        assertEquals(rated.shiftLeft(2), plan.planned);
        assertEquals(
            rated.add(
                rated.multiply(valueOf(51))
                    .divide(valueOf(10))),
            plan.cost());
        assertEquals(1, boost.left);
        assertNull(power.admit(G, 1, 1, ONE, false));
        assertNull(power.admit(11 * G, 0, 1, ONE, false));
    }

    @Test
    void forbiddenBoostCannotTriggerLossOrUseAnotherGroupsOverTierPermission() {
        Stock normal = new Stock(4);
        BallPlan<String> plan = run(0, rated.multiply(valueOf(10)), normal.offer("arc", 0, G, rated, false));
        assertEquals(rated.multiply(valueOf(3)), plan.planned);
        assertEquals(plan.planned, plan.cost());
        Stock over = new Stock(2);
        Stock other = new Stock(5);
        plan = run(0, valueOf(100), over.offer("over", 1, power.field, ONE, true), other.offer("arc", 0, G, ONE, true));
        assertEquals(5, other.left);
        assertEquals(power.field, plan.slots);
    }

    @Test
    void prepaidLongOrderKeepsItsSliceAndPaysOnlyOnce() {
        BigInteger amount = rated.multiply(valueOf(8));
        BallPlan<String> first = run(0, amount.shiftLeft(2), new Stock(1).offer("arc", 1, G, amount, false));
        assertEquals(amount, first.cost());
        assertEquals(amount, first.planned.add(first.remaining));
        assertTrue(power.lossless(G, first.planned));
        BallPlan<String> next = new BallPlan<>(power, first.planned, rated.multiply(valueOf(100)), G, "arc");
        next.allocate(new ArrayList<>(Arrays.asList(new Stock(20).offer("arc", 0, G, rated, true))), 0);
        assertEquals(G, next.slots);
        assertEquals(rated, next.planned);
        assertEquals(power.fee(G, first.planned, rated), next.cost());
    }
}
