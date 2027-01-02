package com.Nxer.TwistSpaceTechnology.config;

import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

import com.Nxer.TwistSpaceTechnology.common.machine.GTCM_ElvenWorkshop;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_IntensifyChemicalDistorter;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_AdvCircuitAssemblyLine;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_AdvancedMegaOilCracker;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_CoreDeviceOfHumanPowerGenerationFacility;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_DeployedNanoCore;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_HephaestusAtelier;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IncompactCyclotron;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_LargeCanner;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaDigester;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaMacerator;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaSolarPanelFactory;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_Scavenger;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_MassFabricatorGenesis;
import com.Nxer.TwistSpaceTechnology.config.ConfigFiles.Part;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineConfig;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTMultiblockTooltipBuilder;

import gregtech.api.util.MultiblockTooltipBuilder;

class MachineTooltipTest {

    private static final String DIVIDER = EnumChatFormatting.GRAY + StringUtils.repeat('-', 41);
    private static final String PERFECT = EnumChatFormatting.AQUA
        + StatCollector.translateToLocal("GT5U.MBTT.PerfectOC");
    private static final String CHISEL = StatCollector.translateToLocal("tst.shared.machine_tooltip.chisel_channel");

    private static TSTMultiblockTooltipBuilder body() {
        return new MachineText("Example").tooltip()
            .addInfo("body");
    }

    // GT's final LSHIFT prompt requires a running Forge proxy. Inspect the actual information lines just before it.
    @SuppressWarnings("unchecked")
    private static List<String> lines(TSTMultiblockTooltipBuilder tooltip) throws ReflectiveOperationException {
        var field = MultiblockTooltipBuilder.class.getDeclaredField("iLines");
        field.setAccessible(true);
        var info = (List<String>) field.get(tooltip);
        BiConsumer<EnumChatFormatting, Integer> divider = (color, length) -> info
            .add(color + StringUtils.repeat('-', length));
        var finish = TSTMultiblockTooltipBuilder.class.getDeclaredMethod("finishInformation", BiConsumer.class);
        finish.setAccessible(true);
        finish.invoke(tooltip, divider);
        return info;
    }

    @Test
    void animatedSubtitleOnlyReplacesItsOwnLineAndLeavesTheCacheIntact() throws ReflectiveOperationException {
        var frame = new AtomicReference<>("subtitle");
        var tooltip = body().addInfoAll("subtitle", "before")
            .addAnimatedSubtitle("subtitle", frame::get)
            .addInfo("detail");
        var cached = lines(tooltip).toArray(new String[0]);
        var information = MultiblockTooltipBuilder.class.getDeclaredField("iArray");
        information.setAccessible(true);
        information.set(tooltip, cached);

        assertSame(cached, tooltip.getInformation());
        frame.set("animation");
        assertArrayEquals(
            new String[] { "body", "subtitle", "before", "animation", "detail" },
            tooltip.getInformation());
        assertArrayEquals(new String[] { "body", "subtitle", "before", "subtitle", "detail" }, cached);
        frame.set("subtitle");
        assertSame(cached, tooltip.getInformation());
    }

    @Test
    void aSecondAnimatedSubtitleIsRejectedWithoutAddingALine() throws ReflectiveOperationException {
        var tooltip = body().addAnimatedSubtitle("first", () -> "animated");
        assertThrows(IllegalStateException.class, () -> tooltip.addAnimatedSubtitle("second", () -> "other"));
        assertEquals(asList("body", "first"), lines(tooltip));
    }

    @Test
    void oneDividerForAnyNumberOfNotes() throws ReflectiveOperationException {
        assertEquals(asList("body"), lines(body()));
        assertEquals(asList("body"), lines(body().addSeparator()));
        assertEquals(asList("body"), lines(body().addPerfectOCInfo(false)));
        assertEquals(
            asList("body"),
            lines(
                body().addSeparator()
                    .addPerfectOCInfo(false)));
        assertEquals(asList("body", DIVIDER, PERFECT), lines(body().addPerfectOCInfo()));
        assertEquals(asList("body", DIVIDER, CHISEL), lines(body().addChiselChannelInfo()));
        assertEquals(
            asList("body", DIVIDER, PERFECT, CHISEL),
            lines(
                body().addPerfectOCInfo(true)
                    .addChiselChannelInfo()
                    .addPerfectOCInfo()));
        assertEquals(
            asList("body", DIVIDER, CHISEL, PERFECT),
            lines(
                body().addSeparator()
                    .addChiselChannelInfo()
                    .addSeparator()
                    .addPerfectOCInfo()));
    }

    @Test
    void keepsTheManualStyleAndRendersNotesAfterAllDetails() throws ReflectiveOperationException {
        assertEquals(
            asList("body", EnumChatFormatting.GOLD + "---", PERFECT),
            lines(
                body().addSeparator(EnumChatFormatting.GOLD, 3)
                    .addPerfectOCInfo()));
        assertEquals(
            asList("body", "detail", DIVIDER, CHISEL),
            lines(
                body().addChiselChannelInfo()
                    .addInfo("detail")));
    }

    @Test
    void officialHelpersCanBeFollowedByRelativeKeysAndNotes() throws ReflectiveOperationException {
        var text = new MachineText("Example");
        var tooltip = text.tooltip()
            .addStaticParallelInfo(16)
            .addStaticSpeedInfo(0.5f)
            .addStaticEuEffInfo(0.8f)
            .addSupportMultiAmp()
            .addInfo(1)
            .addPerfectOCInfo()
            .beginStructureBlock(3, 3, 3, false)
            .addEnergyHatchGlassTier()
            .addStructureInfo(1);
        var info = lines(tooltip);
        assertEquals(7, info.size());
        assertEquals(asList(text.info(1), DIVIDER, PERFECT), info.subList(4, 7));
    }

    private static MachineConfig machines(boolean enabled) {
        var files = new ConfigFiles();
        var cfg = files.get(Part.MACHINES);
        for (String id : asList(
            "incompactcyclotron",
            "megamacerator",
            "megadigester",
            "scavenger",
            "advancedmegaoilcracker",
            "intensifychemicaldistorter",
            "hephaestusatelier",
            "deployednanocore",
            "coredeviceofhumanpowergenerationfacility",
            "largecanner",
            "advcircuitassemblyline",
            "megasolarpanelfactory")) {
            cfg.get(id, "perfectOverclock", enabled);
        }
        files.get(Part.THAUMCRAFT)
            .get("elvenworkshop", "perfectOverclock", enabled);
        files.get(Part.MODULAR)
            .get("massfabricatorgenesis", "perfectOverclock", enabled);
        return TstConfig.read(files, "1.0").machines;
    }

    @Test
    void defaultPerfectOverclockAndItsTooltipCanBeDisabledTogether() throws ReflectiveOperationException {
        var defaults = TstConfig.read(new ConfigFiles(), "1.0").machines;
        var disabled = machines(false);
        for (var type : asList(
            GT_TileEntity_IntensifyChemicalDistorter.Settings.class,
            GTCM_ElvenWorkshop.Settings.class,
            TST_HephaestusAtelier.Settings.class,
            TST_DeployedNanoCore.Settings.class,
            TST_CoreDeviceOfHumanPowerGenerationFacility.Settings.class,
            TST_LargeCanner.Settings.class,
            MM_MassFabricatorGenesis.Settings.class,
            TST_AdvCircuitAssemblyLine.Settings.class,
            TST_MegaSolarPanelFactory.Settings.class,
            TST_MegaDigester.Settings.class)) {
            var controller = type.getEnclosingClass();
            String name = controller.getSimpleName();
            assertTrue(
                defaults.processing(controller)
                    .perfectOverclockOr(false),
                name);
            assertFalse(
                disabled.processing(controller)
                    .perfectOverclockOr(true),
                name);
            assertEquals(
                asList(DIVIDER, PERFECT),
                lines(
                    defaults.get(type)
                        .tooltip()),
                name);
            assertEquals(
                asList(),
                lines(
                    disabled.get(type)
                        .tooltip()),
                name);
        }
    }

    @Test
    void wholeMachineOverclockingFollowsTheConfiguration() throws ReflectiveOperationException {
        for (boolean enabled : new boolean[] { false, true }) {
            var machines = machines(enabled);
            for (var cfg : asList(
                machines.get(TST_IncompactCyclotron.Settings.class),
                machines.get(TST_MegaMacerator.Settings.class),
                machines.get(TST_MegaDigester.Settings.class),
                machines.get(TST_Scavenger.Settings.class))) {
                assertEquals(
                    enabled ? asList("body", DIVIDER, PERFECT) : asList("body"),
                    lines(
                        cfg.tooltip()
                            .addInfo("body")),
                    cfg.nameKey);
                assertEquals(asList(), lines(cfg.text.tooltip()));
                assertEquals(
                    enabled ? asList(DIVIDER, PERFECT) : asList(),
                    lines(
                        cfg.tooltip()
                            .addSeparator()));
                assertEquals(
                    asList(),
                    lines(
                        cfg.tooltip()
                            .addPerfectOCInfo(false)));
                assertEquals(
                    asList(DIVIDER, PERFECT),
                    lines(
                        cfg.tooltip()
                            .addPerfectOCInfo()));
                assertEquals(
                    enabled ? asList(DIVIDER, CHISEL, PERFECT) : asList(DIVIDER, CHISEL),
                    lines(
                        cfg.tooltip()
                            .addChiselChannelInfo()));
            }
        }
    }

    @Test
    void oilCrackerRequiresAnExplicitChoiceBetweenHypogenAndUnconditionalOverclocking()
        throws ReflectiveOperationException {
        for (boolean enabled : new boolean[] { false, true }) {
            var cfg = machines(enabled).get(TST_AdvancedMegaOilCracker.Settings.class);
            assertEquals(asList(), lines(cfg.tooltip()));
            var tt = cfg.tooltip();
            if (cfg.perfectOverclock) tt.addPerfectOCInfo();
            else tt.addInfo(6);
            assertEquals(enabled ? asList(DIVIDER, PERFECT) : asList(cfg.text.tr("info.06")), lines(tt));
        }
    }
}
