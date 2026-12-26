package com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

import com.Nxer.TwistSpaceTechnology.common.machine.TST_MiracleTop_Exp;
import com.cleanroommc.modularui.api.IPanelHandler;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.value.sync.BooleanSyncValue;
import com.cleanroommc.modularui.value.sync.DoubleSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widget.ParentWidget;
import com.cleanroommc.modularui.widget.Widget;
import com.cleanroommc.modularui.widgets.ButtonWidget;
import com.cleanroommc.modularui.widgets.TextWidget;
import com.cleanroommc.modularui.widgets.ToggleButton;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;

import gregtech.api.modularui2.GTGuiTextures;

/**
 * MUI2 GUI for {@link TST_MiracleTop_Exp} with a dedicated dynamic structure settings panel: the outer rings and the
 * force field around the shaft.
 */
public final class TST_Gui_MiracleTopExp extends TST_Gui<TST_MiracleTop_Exp> {

    private static final int RENDER_PANEL_WIDTH = 224;
    private static final int RENDER_CONTENT_WIDTH = RENDER_PANEL_WIDTH - 16;

    public TST_Gui_MiracleTopExp(TST_MiracleTop_Exp machine) {
        super(machine);
    }

    @Override
    protected Flow createButtonColumn(ModularPanel panel, PanelSyncManager manager) {
        return super.createButtonColumn(panel, manager).child(createRenderSettingsButton(manager));
    }

    private IWidget createRenderSettingsButton(PanelSyncManager manager) {
        // #tr tst.miracle_top_exp.render.settings
        // # Dynamic Structure Settings
        // #zh_CN 动态结构设置
        IPanelHandler settings = manager
            .syncedPanel("miracleTopRenderSettings", true, (sync, handler) -> createRenderSettingsPanel(sync));
        return new ButtonWidget<>().size(18, 18)
            .overlay(GTGuiTextures.OVERLAY_BUTTON_SHOW_WORK_AREA)
            .onMousePressed(mouseButton -> {
                if (mouseButton != 0) return false;
                if (settings.isPanelOpen()) settings.closePanel();
                else settings.openPanel();
                return true;
            })
            .tooltipBuilder(t -> t.addLine(IKey.lang("tst.miracle_top_exp.render.settings")));
    }

    private ModularPanel createRenderSettingsPanel(PanelSyncManager manager) {
        // #tr tst.miracle_top_exp.render.master
        // # Dynamic structure animation
        // #zh_CN 动态结构动画

        // #tr tst.miracle_top_exp.render.direction
        // # Rotation direction
        // #zh_CN 旋转方向模式

        // #tr tst.miracle_top_exp.render.direction.alternate
        // # Alternating
        // #zh_CN 偶数环逆向

        // #tr tst.miracle_top_exp.render.direction.sync
        // # Synchronized
        // #zh_CN 全部同向

        // #tr tst.miracle_top_exp.render.odd_speed
        // # Odd ring speed (deg/t)
        // #zh_CN 奇数环转速 (度/tick)

        // #tr tst.miracle_top_exp.render.even_speed
        // # Even ring speed (deg/t)
        // #zh_CN 偶数环转速 (度/tick)

        // #tr tst.miracle_top_exp.render.barrier_speed
        // # Force field speed (deg/t)
        // #zh_CN 力场转速 (度/tick)

        // The labels are drawn through IKey.lang, which always runs the text through String.format, so a percent
        // sign has to be escaped as %% or the label reads "Format error: ..." in game.
        // #tr tst.miracle_top_exp.render.barrier_opacity
        // # Force field opacity (%%)
        // #zh_CN 力场透明度 (%%)

        // #tr tst.miracle_top_exp.render.barrier_scale
        // # Force field pattern size (%%)
        // #zh_CN 力场网格大小 (%%)

        // #tr tst.miracle_top_exp.render.barrier_membrane
        // # Force field membrane (%%)
        // #zh_CN 力场薄膜浓度 (%%)

        ParentWidget<?> masterRow = createToggleRow(
            manager,
            "miracleTopAnimEnabled",
            "tst.miracle_top_exp.render.master",
            multiblock::isAnimationEnabled,
            multiblock::setAnimationEnabled).height(24)
                .background(GTGuiTextures.BACKGROUND_GRAY_BORDER);

        BooleanSyncValue alternateSync = new BooleanSyncValue(
            multiblock::isAlternateDirection,
            multiblock::setAlternateDirection).allowC2S();
        manager.syncValue("miracleTopAlternateDir", alternateSync);

        ToggleButton directionButton = new ToggleButton().size(80, 18)
            .value(alternateSync)
            .overlay(false, IKey.lang("tst.miracle_top_exp.render.direction.sync"))
            .overlay(true, IKey.lang("tst.miracle_top_exp.render.direction.alternate"));
        ParentWidget<?> directionRow = createControlRow("tst.miracle_top_exp.render.direction", directionButton)
            .height(24)
            .background(GTGuiTextures.BACKGROUND_GRAY_BORDER);

        ParentWidget<?> oddSpeedRow = createNumberRow(
            manager,
            "miracleTopOddSpeed",
            "tst.miracle_top_exp.render.odd_speed",
            multiblock::getOddRingSpeed,
            multiblock::setOddRingSpeed,
            TST_MiracleTop_Exp.MIN_RING_SPEED,
            TST_MiracleTop_Exp.MAX_RING_SPEED);

        ParentWidget<?> evenSpeedRow = createNumberRow(
            manager,
            "miracleTopEvenSpeed",
            "tst.miracle_top_exp.render.even_speed",
            multiblock::getEvenRingSpeed,
            multiblock::setEvenRingSpeed,
            TST_MiracleTop_Exp.MIN_RING_SPEED,
            TST_MiracleTop_Exp.MAX_RING_SPEED);

        // Opacity and pattern size are fractions inside the machine; the player gets to type them in percent.
        ParentWidget<?> barrierSpeedRow = createNumberRow(
            manager,
            "miracleTopBarrierSpeed",
            "tst.miracle_top_exp.render.barrier_speed",
            multiblock::getBarrierSpeed,
            multiblock::setBarrierSpeed,
            TST_MiracleTop_Exp.MIN_RING_SPEED,
            TST_MiracleTop_Exp.MAX_RING_SPEED);

        ParentWidget<?> barrierOpacityRow = createNumberRow(
            manager,
            "miracleTopBarrierOpacity",
            "tst.miracle_top_exp.render.barrier_opacity",
            () -> multiblock.getBarrierOpacity() * 100,
            value -> multiblock.setBarrierOpacity(value / 100),
            TST_MiracleTop_Exp.MIN_BARRIER_OPACITY * 100,
            TST_MiracleTop_Exp.MAX_BARRIER_OPACITY * 100);

        ParentWidget<?> barrierScaleRow = createNumberRow(
            manager,
            "miracleTopBarrierScale",
            "tst.miracle_top_exp.render.barrier_scale",
            () -> multiblock.getBarrierScale() * 100,
            value -> multiblock.setBarrierScale(value / 100),
            TST_MiracleTop_Exp.MIN_BARRIER_SCALE * 100,
            TST_MiracleTop_Exp.MAX_BARRIER_SCALE * 100);

        ParentWidget<?> barrierMembraneRow = createNumberRow(
            manager,
            "miracleTopBarrierMembrane",
            "tst.miracle_top_exp.render.barrier_membrane",
            () -> multiblock.getBarrierMembrane() * 100,
            value -> multiblock.setBarrierMembrane(value / 100),
            TST_MiracleTop_Exp.MIN_BARRIER_MEMBRANE * 100,
            TST_MiracleTop_Exp.MAX_BARRIER_MEMBRANE * 100);

        return new ModularPanel("miracleTopRenderSettings").size(RENDER_PANEL_WIDTH, 262)
            .center()
            .child(new TextWidget<>(IKey.lang("tst.miracle_top_exp.render.settings")).pos(12, 8))
            .child(ButtonWidget.panelCloseButton())
            .child(
                Flow.column()
                    .width(RENDER_CONTENT_WIDTH)
                    .coverChildrenHeight()
                    .pos(8, 24)
                    .childPadding(4)
                    .child(masterRow)
                    .child(directionRow)
                    .child(oddSpeedRow)
                    .child(evenSpeedRow)
                    // A gap, so that the rings and the force field read as two groups.
                    .child(
                        new ParentWidget<>().width(RENDER_CONTENT_WIDTH)
                            .height(8))
                    .child(barrierSpeedRow)
                    .child(barrierOpacityRow)
                    .child(barrierScaleRow)
                    .child(barrierMembraneRow));
    }

    private ParentWidget<?> createToggleRow(PanelSyncManager manager, String id, String labelKey,
        BooleanSupplier getter, Consumer<Boolean> setter) {
        BooleanSyncValue sync = new BooleanSyncValue(getter, setter::accept).allowC2S();
        manager.syncValue(id, sync);
        ToggleButton button = new ToggleButton().size(18, 18)
            .value(sync)
            .overlay(false, GTGuiTextures.OVERLAY_BUTTON_POWER_SWITCH_OFF)
            .overlay(true, GTGuiTextures.OVERLAY_BUTTON_POWER_SWITCH_ON);
        return createControlRow(labelKey, button);
    }

    /** A label with a number field on its right, kept between {@code min} and {@code max}. */
    private ParentWidget<?> createNumberRow(PanelSyncManager manager, String id, String labelKey, DoubleSupplier getter,
        DoubleConsumer setter, double min, double max) {
        DoubleSyncValue sync = new DoubleSyncValue(getter, setter).allowC2S();
        manager.syncValue(id, sync);
        TextFieldWidget field = new TextFieldWidget().size(64, 18)
            .value(sync)
            .setNumbersDouble(val -> Math.max(min, Math.min(max, val)));
        return createControlRow(labelKey, field).height(24)
            .background(GTGuiTextures.BACKGROUND_GRAY_BORDER);
    }

    private ParentWidget<?> createControlRow(String labelKey, Widget<?> control) {
        return new ParentWidget<>().size(RENDER_CONTENT_WIDTH, 20)
            .child(
                new TextWidget<>(IKey.lang(labelKey)).left(8)
                    .verticalCenter())
            .child(
                control.right(6)
                    .verticalCenter());
    }
}
