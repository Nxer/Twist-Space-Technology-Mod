package com.Nxer.TwistSpaceTechnology.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.math.BigInteger;
import java.nio.file.Path;

import net.minecraftforge.common.config.ForgeTestFile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.Nxer.TwistSpaceTechnology.config.ConfigFiles.Part;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_ArtificialStar;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_DSPLauncher;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_DSPReceiver;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.machines.TST_StrangeMatterAggregator;

class DysonSphereConfigTest {

    @Test
    void sharedSettingsAndControllersKeepTheirOriginalDefaults() {
        ConfigFiles files = new ConfigFiles();
        var settings = TstConfig.read(files, "1.0");
        assertFalse(settings.systems.spaceStation.enabled);
        var dsp = settings.systems.dysonSphere;
        assertEquals(524288L, dsp.solarSailPowerPoint);
        assertEquals(BigInteger.valueOf(524288), dsp.solarSailPowerPointBig);
        assertEquals(2048, dsp.solarSailCapacity(0));
        assertEquals(2048 + 3 * 256, dsp.solarSailCapacity(3));
        assertEquals(Long.MAX_VALUE, dsp.solarSailCapacity(Long.MAX_VALUE));

        var launcher = settings.machines.get(TST_DSPLauncher.Settings.class);
        assertEquals(2400, launcher.solarSailTicks);
        assertEquals(1966080, launcher.solarSailEUt);
        assertEquals(18000, launcher.nodeTicks);
        assertEquals(125829120, launcher.nodeEUt);
        assertEquals(900, launcher.overloadSecondsPerWarper);
        assertEquals(30, launcher.overloadSpeedMultiplier);
        assertEquals(1000, launcher.overloadExponentFactor);

        var receiver = settings.machines.get(TST_DSPReceiver.Settings.class);
        assertEquals(1024L * Integer.MAX_VALUE, receiver.maxPowerPointPerReceiver);
        assertEquals(Integer.MAX_VALUE, receiver.euPerCriticalPhoton);
        assertEquals(600, receiver.lensSeconds);
        assertEquals(4d, receiver.lensMultiplier);

        var star = settings.machines.get(TST_ArtificialStar.Settings.class);
        assertTrue(star.renderByDefault);
        assertEquals(128, star.cycleTicks);
        assertEquals(3, star.antimatterEnergy);
        assertEquals(1024, star.antimatterFuelRodEnergy);
        assertEquals(32768, star.strangeFuelRodEnergy);
    }

    @Test
    void aggregatorRingAndMaintenanceTiersStayIndependent() {
        var cfg = TstConfig.read(new ConfigFiles(), "1.0").machines.get(TST_StrangeMatterAggregator.Settings.class);
        assertEquals(515396073472L, cfg.baseEUt);
        assertEquals(256, cfg.baseInput);
        int[] times = { 2400, 800, 200 };
        int[] points = { 24, 144, 384 };
        double[] rates = { 1, 0.99, 0.9 };
        int[] fluid = { 576, 96, 16 };
        int[] plasma = { 256000, 12800, 256 };
        int[] rods = { 256, 1024, 16384 };
        for (int i = 0; i < 3; i++) {
            var ring = cfg.ring(i + 1);
            assertEquals(times[i], ring.oscillatorTicks);
            assertEquals(points[i], ring.maxConsecutivePoints);
            assertEquals(rates[i], ring.auxiliaryRate);
            var maintenance = cfg.maintenance(i + 1);
            assertEquals(fluid[i], maintenance.fluidAmount);
            assertEquals(plasma[i], maintenance.basePlasma());
            assertEquals(rods[i], maintenance.rodsPerConstrainer);
            assertEquals(144, maintenance.byproductAmount);
        }
    }

    @Test
    void customValuesRoundTripWithCraftingDisabled(@TempDir Path dir) throws Exception {
        File original = dir.resolve("TwistSpaceTechnology.cfg")
            .toFile();
        ConfigFiles files = new ConfigFiles();
        files.get(Part.SYSTEMS)
            .get("spacestation", "activateMegaSpaceStation", true);
        var cfg = files.get(Part.DSP);
        cfg.get("dsp", "enabled", false);
        cfg.get("dsp", "solarSailPowerPoint", Long.toString(Long.MAX_VALUE));
        cfg.get("dsp", "solarSailCanHoldDefault", "101");
        cfg.get("dsp", "solarSailCanHoldPerNode", "0");
        cfg.get("dsplauncher", "solarSailSeconds", 0.05);
        cfg.get("dsplauncher", "nodeSeconds", Integer.MAX_VALUE / 20d);
        cfg.get("dspreceiver", "EUPerCriticalPhoton", "9007199254740993");
        cfg.get("dspreceiver", "lensMultiplier", 1.125);
        cfg.get("artificialstar", "cycleSeconds", 1.234);
        cfg.get("artificialstar", "renderByDefault", false);
        cfg.get("artificialstar", "antimatterEnergy", 17);
        cfg.get("strangematteraggregator", "baseEUt", "9007199254740995");
        cfg.get("strangematteraggregator", "baseInput", 300);
        cfg.get("strangematteraggregator", "tier2OscillatorTicks", 67);
        cfg.get("strangematteraggregator", "tier1MaxConsecutivePoints", 0);
        cfg.get("strangematteraggregator", "tier3AuxiliaryRate", 0.8125);
        cfg.get("strangematteraggregator", "universiumPlasmaMultiplier", 51);
        cfg.get("strangematteraggregator", "starMatterByproductAmount", 120);
        TstConfig.read(files, "1.0");
        files.save(original);

        ConfigFiles next = ConfigFiles.open(original, ForgeTestFile::new);
        var loaded = TstConfig.read(next, "1.0");
        assertTrue(loaded.systems.spaceStation.enabled);
        assertFalse(loaded.machines.isCraftingEnabled(TST_StrangeMatterAggregator.class));
        assertEquals(101, loaded.systems.dysonSphere.solarSailCapacity(Long.MAX_VALUE));
        assertEquals(BigInteger.valueOf(Long.MAX_VALUE), loaded.systems.dysonSphere.solarSailPowerPointBig);
        var launcher = loaded.machines.get(TST_DSPLauncher.Settings.class);
        assertEquals(1, launcher.solarSailTicks);
        assertEquals(Integer.MAX_VALUE, launcher.nodeTicks);
        var receiver = loaded.machines.get(TST_DSPReceiver.Settings.class);
        assertEquals(9007199254740993L, receiver.euPerCriticalPhoton);
        assertEquals(1.125d, receiver.lensMultiplier);
        var star = loaded.machines.get(TST_ArtificialStar.Settings.class);
        assertEquals(24, star.cycleTicks);
        assertFalse(star.renderByDefault);
        assertEquals(17, star.antimatterEnergy);
        var aggregator = loaded.machines.get(TST_StrangeMatterAggregator.Settings.class);
        assertEquals(9007199254740995L, aggregator.baseEUt);
        assertEquals(67, aggregator.ring(2).oscillatorTicks);
        assertEquals(0, aggregator.ring(1).maxConsecutivePoints);
        assertEquals(0.8125, aggregator.ring(3).auxiliaryRate);
        assertEquals(
            300 * 51,
            aggregator.maintenance(2)
                .basePlasma());
        assertEquals(120, aggregator.maintenance(3).byproductAmount);
        assertEquals(144, aggregator.maintenance(1).byproductAmount);
        var sphere = next.get(Part.DSP);
        assertEquals(
            4,
            sphere.getCategory("dsp")
                .size());
        assertEquals(
            8,
            sphere.getCategory("dsplauncher")
                .size());
        assertEquals(
            5,
            sphere.getCategory("dspreceiver")
                .size());
        assertEquals(
            6,
            sphere.getCategory("artificialstar")
                .size());
        assertEquals(
            25,
            sphere.getCategory("strangematteraggregator")
                .size());
    }

    @Test
    void reportsInvalidNumbersBeforePublishingAnySettings() {
        ConfigFiles files = new ConfigFiles();
        var dsp = files.get(Part.DSP);
        dsp.get("dsp", "solarSailPowerPoint", "0");
        dsp.get("dsp", "solarSailCanHoldDefault", "9223372036854775808");
        dsp.get("dsplauncher", "solarSailSeconds", 0.049);
        dsp.get("dsplauncher", "nodeSeconds", (Integer.MAX_VALUE + 1L) / 20d);
        dsp.get("artificialstar", "cycleSeconds", "NaN");
        dsp.get("artificialstar", "antimatterEnergy", 0);
        dsp.get("dspreceiver", "EUPerCriticalPhoton", "0");
        dsp.get("dspreceiver", "lensMultiplier", "Infinity");
        dsp.get("strangematteraggregator", "tier3OscillatorTicks", Integer.MAX_VALUE / 3 + 1);
        dsp.get("strangematteraggregator", "tier1AuxiliaryRate", 0d);
        dsp.get("strangematteraggregator", "starMatterPlasmaMultiplier", Integer.MAX_VALUE);
        files.get(Part.SYSTEMS)
            .get("spacestation", "activateMegaSpaceStation", "typo");
        String message = assertThrows(IllegalArgumentException.class, () -> TstConfig.read(files, "1.0")).getMessage();
        for (String key : new String[] { "dsp.solarSailPowerPoint", "dsp.solarSailCanHoldDefault",
            "dsplauncher.solarSailSeconds", "dsplauncher.nodeSeconds", "artificialstar.cycleSeconds",
            "artificialstar.antimatterEnergy", "dspreceiver.EUPerCriticalPhoton", "dspreceiver.lensMultiplier",
            "strangematteraggregator.tier3OscillatorTicks", "strangematteraggregator.tier1AuxiliaryRate",
            "strangematteraggregator.starMatterPlasmaMultiplier" }) {
            assertTrue(message.contains("DysonSphere.cfg / " + key), message);
        }
        assertTrue(message.contains("Systems.cfg / spacestation.activateMegaSpaceStation"), message);
    }
}
