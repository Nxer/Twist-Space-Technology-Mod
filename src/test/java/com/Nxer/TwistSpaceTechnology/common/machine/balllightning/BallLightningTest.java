package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;

import org.junit.jupiter.api.Test;

import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallMotion.Layer;
import com.Nxer.TwistSpaceTechnology.common.tile.BallLightningRenderTile;

class BallLightningTest {

    private static final long G = BallPower.G;

    @Test
    void installedEnergyHatchesTakePriorityOverWirelessPower() {
        for (int field = 1; field <= 4; field++) {
            for (int matrix = 1; matrix <= 4; matrix++) {
                assertFalse(BallPower.useWireless(field, matrix, true));
                assertEquals(field == 4 || matrix == 4, BallPower.useWireless(field, matrix, false));
            }
        }
    }

    @Test
    void storageAndDischargeUseSeparateUnits() {
        for (int field = 1; field <= 4; field++) {
            for (int matrix = 1; matrix <= 4; matrix++) {
                BallPower wired = new BallPower(field, matrix, false, false, 100, 1000);
                BallPower wireless = new BallPower(field, matrix, true, false, 100, 1000);
                BigInteger laser = ONE.shiftLeft(41 + 4 * (matrix - 1));
                assertEquals(laser.multiply(valueOf(80)), wired.rated);
                assertEquals(wired.rated.multiply(valueOf(6L << (field - 1))), wired.storage);
                assertEquals(wired.storage.multiply(valueOf(20)), wireless.rated);
            }
        }
        BallPower top = new BallPower(4, 4, true, false, 100, 1000);
        assertEquals(new BigInteger("34587645138205409280"), top.storage);
        assertEquals(new BigInteger("691752902764108185600"), top.rated);
    }

    @Test
    void overTierUsesOnePenaltyAndOneRealChamber() {
        BallPower p = new BallPower(1, 1, false, true, 200, 1000);
        assertEquals(
            valueOf(7500),
            p.admit(G, 0, 6, valueOf(10000))
                .unit());
        assertEquals(
            valueOf(50625),
            p.admit(15 * G, 0, 1, valueOf(10000))
                .unit());
        BallPower.Admission over = p.admit(15 * G, 1, 6, valueOf(10000));
        assertEquals(valueOf(120000), over.unit());
        assertEquals(10 * G, over.slots());
        assertEquals(10 * G, p.slotLimit);
        assertNull(p.admit(20 * G + 1, 0, 1, ONE));
        assertNull(p.admit(G, 2, 1, ONE));
        assertNull(new BallPower(1, 1, false, true, 199, 1000).admit(G, 1, 1, ONE));
        assertNull(new BallPower(1, 1, false, false, 200, 0).admit(11 * G, 0, 1, ONE));
    }

    @Test
    void oneSquareForTheWholeRoundAndNoRepeatBilling() {
        BallPower p = new BallPower(1, 1, false, true, 100, 0);
        BigInteger triple = p.rated.multiply(valueOf(3));
        assertEquals(triple, p.fee(2 * G, ZERO, triple));
        assertEquals(5 * G, p.occupied(2 * G, p.rated.shiftLeft(1)));
        assertEquals(10 * G, p.occupied(3 * G, triple));
        assertEquals(
            triple.multiply(valueOf(11))
                .divide(valueOf(10)),
            p.fee(3 * G, ZERO, triple));
        assertEquals(p.rated, p.fee(2 * G, p.rated.shiftLeft(1), p.rated));
        assertEquals(p.rated, p.fee(p.field, ZERO, p.rated));
        assertEquals(
            p.rated.multiply(valueOf(64))
                .divide(valueOf(10)),
            p.fee(G, ZERO, p.rated.shiftLeft(2)));
    }

    @Test
    void chamberReadoutKeepsTheUncappedDemandSeparateFromPhysicalOccupancy() {
        BallPower p = new BallPower(4, 4, true, true, 100, 0);
        long base = 16 * G;
        assertEquals(valueOf(base), p.fieldDemand(base, p.rated));
        assertEquals(valueOf(64 * G), p.fieldDemand(base, p.rated.multiply(valueOf(7))));
        BigInteger over = p.rated.multiply(valueOf(9));
        assertEquals(valueOf(96 * G), p.fieldDemand(base, over));
        assertEquals(80 * G, p.occupied(base, over));
        assertEquals(80 * G, p.slotLimit);
        assertEquals(
            over.multiply(valueOf(6))
                .divide(valueOf(5)),
            p.fee(base, ZERO, over));
        BigInteger huge = p.rated.shiftLeft(40);
        assertTrue(
            p.fieldDemand(base, huge)
                .compareTo(valueOf(Long.MAX_VALUE)) > 0);
        assertEquals(p.field, p.occupied(base, huge));
    }

    @Test
    void balanceInversionCannotOverdrawOrRefreshPrepaidWork() {
        for (int factor : new int[] { 0, 125, 250, 500, 1000, 3340, 12000 }) {
            BallPower p = new BallPower(4, 4, true, true, 200, factor);
            BigInteger paid = p.rated.shiftRight(4);
            for (int exponent = 0; exponent <= 90; exponent += 5) {
                BigInteger balance = ONE.shiftLeft(exponent)
                    .add(valueOf(321));
                BigInteger amount = p.budget(8 * G, paid, balance);
                assertTrue(
                    p.fee(8 * G, paid, amount)
                        .compareTo(balance) <= 0);
                assertTrue(
                    amount.compareTo(p.available(paid, balance)) >= 0 || p.fee(8 * G, paid, amount.add(ONE))
                        .compareTo(balance) > 0);
            }
        }
    }

    @Test
    void downclockNeverBuysMoreCopiesOrUnlocksAnOverTierRecipe() {
        for (int i = 0; i <= 3; i++) {
            BallPower p = new BallPower(1, 2, false, true, 200, 1000 >> i);
            BigInteger work = p.budget(G, ZERO, p.storage);
            assertEquals(p.rated.shiftRight(i), work);
            assertEquals(
                work.multiply(valueOf(4 - i))
                    .shiftRight(2),
                p.fee(G, ZERO, work));
            if (i != 0) assertNull(p.admit(G, 1, 6, ONE));
        }
        BallPower normal = new BallPower(1, 2, false, false, 50, 125);
        assertEquals(valueOf(23), normal.fee(G, ZERO, valueOf(23)));
        assertEquals(5 * G, normal.slotLimit);
    }

    @Test
    void longOrderPaysOnceAndOnlyBoostsToMeetAnEarlierBoundary() {
        BallPower p = new BallPower(1, 1, false, true, 100, 0);
        BigInteger unit = p.rated.multiply(valueOf(15))
            .shiftRight(1);
        BallPower.Admission entry = new BallPower.Admission(p.field, unit);
        assertNull(p.quote(entry, unit.subtract(ONE)));
        BallPower.Order normal = p.quote(entry, unit);
        assertEquals(unit, normal.cost());
        assertEquals(p.rated, normal.slice());
        assertEquals(
            p.rated.shiftRight(1),
            unit.subtract(
                normal.slice()
                    .multiply(valueOf(7))));
        BallPower.Order faster = p.quote(entry, unit.multiply(valueOf(2)));
        assertEquals(unit.divide(valueOf(3)), faster.slice());
        assertEquals(
            unit.multiply(valueOf(61))
                .divide(valueOf(40)),
            faster.cost());
        BallPower.Order free = p.quote(new BallPower.Admission(2 * G, unit), unit);
        assertEquals(unit.divide(valueOf(3)), free.slice());
        assertEquals(unit, free.cost());
    }

    @Test
    void prepaidWorkDoesNotConsumeNewBalanceWhenUncapped() {
        BallPower uncapped = new BallPower(1, 1, false, true, 100, 0);
        BigInteger small = valueOf(1000);
        assertEquals(small, uncapped.budget(2 * G, uncapped.rated, small));
        BallPower fixed = new BallPower(1, 1, false, true, 100, 1000);
        assertEquals(ZERO, fixed.budget(2 * G, fixed.rated, small));
        assertEquals(small, fixed.budget(2 * G, fixed.rated.subtract(small), fixed.storage));
    }

    @Test
    void upgradesDoNotOverlapOrOccupyTheRenderer() {
        Set<List<Integer>> blocks = new HashSet<>();
        for (int tier = 1; tier <= 3; tier++) {
            int coils = 0;
            int ports = 0;
            int fields = 0;
            int matrices = 0;
            for (BallGeometry.Cell cell : BallGeometry.part(tier)) {
                assertTrue(blocks.add(Arrays.asList(cell.x(), cell.y(), cell.z())));
                switch (cell.material()) {
                    case COIL -> {
                        coils++;
                        assertTrue(cell.rotating());
                    }
                    case PORT -> ports++;
                    case FIELD -> fields++;
                    case MATRIX -> matrices++;
                    default -> {}
                }
            }
            assertEquals(tier == 1 ? 0 : 34, coils);
            assertEquals(tier == 1 ? 6 : 0, ports);
            assertEquals(tier == 1 ? 2 : 0, fields);
            assertEquals(tier == 1 ? 2 : 0, matrices);
        }
        assertFalse(
            blocks.contains(Arrays.asList(BallGeometry.CENTER_X, BallGeometry.CENTER_Y, BallGeometry.CENTER_Z)));
    }

    @Test
    void onlyTheChamberAndRotorsLeaveTheWorld() {
        int[] expected = { 186, 4631, 13425 };
        int console = 0, poles = 0;
        for (int tier = 1; tier <= 3; tier++) {
            int managed = 0;
            for (BallGeometry.Cell cell : BallGeometry.part(tier)) {
                if (cell.material() == BallGeometry.Material.CONSOLE_GLASS) console++;
                if (cell.material() == BallGeometry.Material.POLE_GLASS) poles++;
                if (!cell.managed()) continue;
                managed++;
                if (tier == 1) {
                    assertEquals(BallGeometry.Material.CHAMBER_GLASS, cell.material());
                    assertTrue(Math.abs(cell.y() - BallGeometry.CENTER_Y) <= 4);
                    assertFalse(cell.rotating());
                } else assertTrue(cell.rotating());
            }
            assertEquals(expected[tier - 1], managed);
        }
        assertEquals(14, console);
        assertEquals(48, poles);
    }

    @Test
    void rotorsClearEachOtherEvenAtDifferentAngles() {
        Map<Integer, Integer> innerRadius = new HashMap<>();
        for (BallGeometry.Cell cell : BallGeometry.part(2)) {
            if (cell.rotating()) innerRadius.merge(cell.y(), radiusSquared(cell, 1), Math::max);
        }
        for (BallGeometry.Cell cell : BallGeometry.part(3)) {
            for (int y = cell.y() - 1; y <= cell.y() + 1; y++) {
                assertTrue(radiusSquared(cell, -1) > innerRadius.getOrDefault(y, -1), cell::toString);
            }
        }
    }

    @Test
    void oppositeRotationsAndPausesAreIndependentOfTheSixSecondPulse() {
        BallMotion running = BallMotion.STOPPED.change(0, true, 0);
        assertEquals(1, running.speed(24), 1e-8);
        assertEquals(-90, running.innerAt(144) - running.innerAt(24), 1e-8);
        assertEquals(60, running.outerAt(144) - running.outerAt(24), 1e-8);
        assertEquals(180, running.outerAt(156) - running.innerAt(156), 1e-8);
        BallMotion paused = running.change(144, true, Layer.INNER_SPIN.set(0, false));
        assertEquals(running.innerAt(144), paused.innerAt(264), 1e-8);
        assertEquals(running.outerAt(264), paused.outerAt(264), 1e-8);
        BallMotion resumed = paused.change(264, true, 0);
        assertEquals(paused.innerAt(264), resumed.innerAt(264), 1e-8);
        assertEquals(-90, resumed.innerAt(384) - resumed.innerAt(264), 1e-8);
        BallMotion off = resumed.change(384, false, 0);
        assertEquals(off.outerAt(408), off.outerAt(800), 1e-8);
        assertEquals(off.innerAt(408), off.innerAt(800), 1e-8);
        BallMotion reversed = off.change(396, true, 0);
        assertEquals(off.speed(396), reversed.speed(396), 1e-8);
        assertEquals(off.innerAt(396), reversed.innerAt(396), 1e-8);
    }

    @Test
    void hidingOneLayerLeavesEveryOtherLayerEnabled() {
        for (Layer hidden : Layer.values()) {
            int mask = hidden.set(0, false);
            for (Layer layer : Layer.values()) assertEquals(layer != hidden, layer.enabled(mask));
            assertEquals(0, hidden.set(mask, true));
        }
    }

    @Test
    void boundsCoverTheConsoleAndBothRotorsEvenBeforeTierSync() {
        BallLightningRenderTile anchor = new BallLightningRenderTile();
        NBTTagCompound update = new NBTTagCompound();
        update.setInteger("x", BallGeometry.CENTER_X);
        update.setInteger("y", BallGeometry.CENTER_Y);
        update.setInteger("z", BallGeometry.CENTER_Z);
        for (int tier = 0; tier <= 3; tier++) {
            update.setInteger("tier", tier);
            anchor.readFromNBT(update);
            AxisAlignedBB box = anchor.getRenderBoundingBox();
            // A camera inside the box cannot cull the anchor by looking down at the console.
            assertTrue(box.isVecInside(Vec3.createVectorHelper(.5, -2 + 1.62, -1)), "tier " + tier);
            for (int part = 1; part <= 3; part++) {
                for (BallGeometry.Cell cell : BallGeometry.part(part)) {
                    double radius = Math.sqrt(radiusSquared(cell, 1)) / 2;
                    assertTrue(box.minY <= cell.y() && box.maxY >= cell.y() + 1);
                    assertTrue(box.minX <= anchor.xCoord + .5 - radius && box.maxX >= anchor.xCoord + .5 + radius);
                    assertTrue(box.minZ <= anchor.zCoord + .5 - radius && box.maxZ >= anchor.zCoord + .5 + radius);
                }
            }
        }
    }

    @Test
    void rotorsClearTheFixedAxisThroughoutAFullTurn() {
        Map<Integer, Integer> fixedRadius = new HashMap<>();
        List<BallGeometry.Cell> moving = new ArrayList<>();
        int[] glassCount = { 248, 654, 976 };
        int[] rotorSize = { 0, 4631, 13425 };
        for (int tier = 1; tier <= 3; tier++) {
            int glass = 0;
            int before = moving.size();
            for (BallGeometry.Cell cell : BallGeometry.part(tier)) {
                if (cell.material()
                    .glass()) glass++;
                if (cell.rotating()) moving.add(cell);
                else fixedRadius.merge(cell.y(), radiusSquared(cell, 1), Math::max);
            }
            assertEquals(glassCount[tier - 1], glass);
            assertEquals(rotorSize[tier - 1], moving.size() - before);
        }
        for (BallGeometry.Cell cell : moving) {
            // Include the next layers so a horizontal face cannot scrape a stationary disc.
            for (int y = cell.y() - 1; y <= cell.y() + 1; y++) {
                assertTrue(radiusSquared(cell, -1) > fixedRadius.getOrDefault(y, -1), cell::toString);
            }
        }
    }

    // Half-block units give the exact nearest edge or farthest corner of the swept voxel.
    private static int radiusSquared(BallGeometry.Cell cell, int edge) {
        int x = Math.max(0, 2 * Math.abs(cell.x() - BallGeometry.CENTER_X) + edge);
        int z = Math.max(0, 2 * Math.abs(cell.z() - BallGeometry.CENTER_Z) + edge);
        return x * x + z * z;
    }

    @Test
    void shortOrderKeepsTheAnimationButDoesNotInventWork() {
        BallClock clock = new BallClock();
        assertFalse(clock.tick(false));
        assertTrue(clock.tick(true));
        clock.settle(true);
        List<Integer> scans = new ArrayList<>();
        for (int tick = 1; tick <= 120; tick++) {
            if (clock.tick(true)) {
                scans.add(tick);
                clock.settle(false);
            }
            assertEquals(tick < 20, clock.processing());
            assertEquals(tick == 120 ? -1 : tick, clock.phase());
        }
        assertEquals(Arrays.asList(20, 40, 60, 80, 100, 120), scans);
    }

    @Test
    void continuousWorkWrapsAndResumesWithoutExtraScan() {
        BallClock clock = new BallClock();
        clock.restore(113, true);
        for (int tick = 114; tick <= 240; tick++) {
            boolean scan = clock.tick(false);
            assertEquals(tick % 20 == 0, scan);
            if (scan) clock.settle(tick < 160);
            assertEquals(tick < 160, clock.processing());
            assertEquals(tick == 240 ? -1 : tick % 120, clock.phase());
        }
    }
}
