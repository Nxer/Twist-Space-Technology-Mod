package com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_ArtificialStar.FuelEnergy;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_DSPReceiver.PhotonBatch;

class DspEnergyTest {

    private static final BigInteger BLOCK = BigInteger.valueOf(Integer.MAX_VALUE);

    @Test
    void ordinaryFuelKeepsTheOriginalRoundingAndNbtType() {
        var energy = FuelEnergy.EMPTY.add(3, 17)
            .add(1024, 23)
            .add(32768, 42);
        long units = 3 * 17 + 1024 * 23 + 32768 * 42;
        for (int tier = 1; tier <= 10; tier++) {
            double multiplier = Math.pow(tier * tier, 0.25d) * Math.pow(1.588186d, tier - 2);
            for (int reward = 0; reward <= 50; reward++) {
                long old = (long) (units * multiplier * ((reward + 100d) / 100d));
                assertEquals(
                    BigInteger.valueOf(old)
                        .multiply(BLOCK),
                    energy.generate(multiplier, reward));
            }
        }
        var tag = new NBTTagCompound();
        energy.write(tag);
        assertEquals(units, tag.getLong("currentOutputEU"));
        assertEquals(energy, FuelEnergy.read(tag));
    }

    @Test
    void largeFuelStacksAndMultipliersNeverWrap() {
        var energy = FuelEnergy.EMPTY;
        for (int i = 0; i < 3; i++) energy = energy.add(Integer.MAX_VALUE, Integer.MAX_VALUE);
        assertEquals(
            BLOCK.pow(3)
                .multiply(BigInteger.valueOf(9)),
            energy.generate(2d, 50));
        var tag = new NBTTagCompound();
        energy.write(tag);
        assertEquals(energy, FuelEnergy.read(tag));
    }

    @Test
    void chargesBothEnergyCountersTogetherAndCarriesTheRemainder() {
        BigInteger stored = BLOCK.multiply(BigInteger.valueOf(3))
            .add(BigInteger.valueOf(17));
        var normal = PhotonBatch.convert(stored, Integer.MAX_VALUE);
        assertEquals(3, normal.count());
        assertEquals(17, normal.energyRemainder());
        assertEquals(0, normal.energyBlocks());
        long expensive = 2L * Integer.MAX_VALUE + 10;
        var batch = PhotonBatch.convert(stored, expensive);
        assertEquals(1, batch.count());
        assertEquals(1, batch.energyBlocks());
        assertEquals(7, batch.energyRemainder());
        var tooLittle = PhotonBatch.convert(stored, Long.MAX_VALUE);
        assertEquals(0, tooLittle.count());
        assertEquals(3, tooLittle.energyBlocks());
        assertEquals(17, tooLittle.energyRemainder());
        var cheap = PhotonBatch.convert(stored, 7);
        assertEquals(stored.longValue() / 7, cheap.count());
        assertEquals(stored.longValue() % 7, cheap.energyRemainder());
    }

    @Test
    void boundedBatchesKeepExcessEnergyForTheNextCycle() {
        BigInteger stored = BigInteger.valueOf(Long.MAX_VALUE)
            .multiply(BigInteger.valueOf(128));
        var batch = PhotonBatch.convert(stored, 1);
        assertTrue(batch.count() > 0);
        assertTrue(batch.energyBlocks() > 0);
        BigInteger carried = BLOCK.multiply(BigInteger.valueOf(batch.energyBlocks()))
            .add(BigInteger.valueOf(batch.energyRemainder()));
        assertEquals(stored, carried.add(BigInteger.valueOf(batch.count())));
        var normal = PhotonBatch.convert(stored, Integer.MAX_VALUE);
        assertEquals(
            stored.divide(BLOCK)
                .longValueExact(),
            normal.count());
        assertEquals(0, normal.energyBlocks());
    }
}
