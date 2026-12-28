package com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import com.Nxer.TwistSpaceTechnology.common.machine.TST_MiracleTop_Exp;
import com.cleanroommc.modularui.api.IPanelHandler;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.value.StringValue;
import com.cleanroommc.modularui.value.sync.BooleanSyncValue;
import com.cleanroommc.modularui.value.sync.DoubleSyncValue;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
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
 * MUI2 GUI for {@link TST_MiracleTop_Exp} with a dedicated dynamic structure settings panel for each of its shapes: the
 * outer rings and the force field around the shaft, or the sails, their twists and the force field sphere.
 * <p>
 * A {@link Flow} is as wide and as tall as its parent when nothing is said of its size, and it centres its children
 * across its axis. Every flow here is told how tall it is to be, and those whose children are to stand level say so.
 */
public final class TST_Gui_MiracleTopExp extends TST_Gui<TST_MiracleTop_Exp> {

    private static final int RENDER_PANEL_WIDTH = 224;
    private static final int RENDER_CONTENT_WIDTH = RENDER_PANEL_WIDTH - 16;
    private static final int ROW_HEIGHT = 24;

    // The metrics of the sail settings panel: three columns, each setting in a cell with its name over its field.
    /**
     * A column: wide enough for the longest name above the field, and the whole panel narrow enough for a screen at
     * the largest GUI scale.
     */
    private static final int SAIL_COLUMN_WIDTH = 144, SAIL_COLUMN_GAP = 11;
    private static final int SAIL_CONTENT_WIDTH = 3 * SAIL_COLUMN_WIDTH + 2 * SAIL_COLUMN_GAP;
    private static final int SAIL_PANEL_WIDTH = SAIL_CONTENT_WIDTH + 16;
    private static final int LABEL_HEIGHT = 10, FIELD_HEIGHT = 18, CELL_HEIGHT = LABEL_HEIGHT + FIELD_HEIGHT;
    private static final int CELL_PADDING = 4;
    /**
     * The tallest column is the one of the twists, six cells; over it the master switch, and over that the title. It
     * comes out shorter than the panel of the rings, so it fits wherever that does.
     */
    private static final int SAIL_PANEL_HEIGHT = 24 + ROW_HEIGHT
        + CELL_PADDING
        + 6 * CELL_HEIGHT
        + 5 * CELL_PADDING
        + 8;

    public TST_Gui_MiracleTopExp(TST_MiracleTop_Exp machine) {
        super(machine);
    }

    @Override
    protected Flow createButtonColumn(ModularPanel panel, PanelSyncManager manager) {
        // Whether the controller carries its second shape. The client has to be told by the server: the machine it
        // holds is a copy of its own, on which the chip was never used. Registered here, in the main panel, whose
        // values reach the client as the GUI opens, long before the player gets round to clicking anything.
        BooleanSyncValue secondForm = new BooleanSyncValue(multiblock::isSecondFormUnlocked);
        manager.syncValue("miracleTopSecondForm", secondForm);
        // A settings panel for each shape. Which one opens is settled in the button, on the client: a panel is built
        // there only once it opens, and by then a value of its own would still be on its way.
        IPanelHandler rings = manager
            .syncedPanel("miracleTopRenderSettings", true, (sync, handler) -> createRenderSettingsPanel(sync));
        IPanelHandler sails = manager
            .syncedPanel("miracleTopSailSettings", true, (sync, handler) -> createSailSettingsPanel(sync));
        return super.createButtonColumn(panel, manager).child(createSettingsButton(rings, sails, secondForm));
    }

    private IWidget createSettingsButton(IPanelHandler rings, IPanelHandler sails, BooleanSyncValue secondForm) {
        // #tr tst.miracle_top_exp.render.settings
        // # Dynamic Structure Settings
        // #zh_CN 动态结构设置
        return new ButtonWidget<>().size(18, 18)
            .overlay(GTGuiTextures.OVERLAY_BUTTON_SHOW_WORK_AREA)
            .onMousePressed(mouseButton -> {
                if (mouseButton != 0) return false;
                if (rings.isPanelOpen()) {
                    rings.closePanel();
                } else if (sails.isPanelOpen()) {
                    sails.closePanel();
                } else {
                    (secondForm.getBoolValue() ? sails : rings).openPanel();
                }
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
            multiblock::setAnimationEnabled).height(ROW_HEIGHT)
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
            .height(ROW_HEIGHT)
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
                column(RENDER_CONTENT_WIDTH).pos(8, 24)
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

    /**
     * The settings of the second shape in three columns, one for the force field sphere, one for the turn of the whole
     * and one for the twists of the cube, under the one master switch both shapes share. Each setting is a cell, its
     * name over its field. In a row each, as the rings have them, fifteen settings come out half again as tall as a
     * screen is, and the longest English name does not fit a column a third of the panel wide.
     */
    private ModularPanel createSailSettingsPanel(PanelSyncManager manager) {
        // The master switch has the same label as in the ring settings, where its key is defined.

        // #tr tst.miracle_top_exp.render.sphere
        // # Force field sphere
        // #zh_CN 力场球

        // #tr tst.miracle_top_exp.render.sphere_speed
        // # Sphere speed (deg/t)
        // #zh_CN 力场球转速 (度/tick)

        // The labels are drawn through IKey.lang, which always runs the text through String.format, so a percent
        // sign has to be escaped as %% or the label reads "Format error: ..." in game.
        // #tr tst.miracle_top_exp.render.sphere_opacity
        // # Sphere opacity (%%)
        // #zh_CN 力场球透明度 (%%)

        // #tr tst.miracle_top_exp.render.sphere_scale
        // # Sphere pattern size (%%)
        // #zh_CN 力场球网格大小 (%%)

        // #tr tst.miracle_top_exp.render.sphere_membrane
        // # Sphere membrane (%%)
        // #zh_CN 力场球薄膜浓度 (%%)

        // #tr tst.miracle_top_exp.render.sphere_radius
        // # Sphere radius (blocks)
        // #zh_CN 力场球半径 (格)

        // #tr tst.miracle_top_exp.render.turning
        // # Whole turn
        // #zh_CN 整体旋转

        // #tr tst.miracle_top_exp.render.turning_speed
        // # Turn speed (deg/t)
        // #zh_CN 整体转速 (度/tick)

        // #tr tst.miracle_top_exp.render.axis_tilt
        // # Axis tilt (deg)
        // #zh_CN 轴倾角 (度)

        // #tr tst.miracle_top_exp.render.axis_azimuth
        // # Axis azimuth (deg)
        // #zh_CN 轴方位角 (度)

        // #tr tst.miracle_top_exp.render.twists
        // # Cube twists
        // #zh_CN 魔方扭动

        // #tr tst.miracle_top_exp.render.twisting
        // # Twisting
        // #zh_CN 魔方扭动

        // #tr tst.miracle_top_exp.render.twisting_speed
        // # Twist speed (deg/t)
        // #zh_CN 扭动速度 (度/tick)

        // #tr tst.miracle_top_exp.render.twist_interval
        // # Twist interval
        // #zh_CN 间隔模式

        // #tr tst.miracle_top_exp.render.twist_interval.fixed
        // # Fixed
        // #zh_CN 固定值

        // #tr tst.miracle_top_exp.render.twist_interval.random
        // # Random range
        // #zh_CN 随机区间

        // #tr tst.miracle_top_exp.render.twist_wait
        // # Fixed interval (t)
        // #zh_CN 固定间隔 (tick)

        // #tr tst.miracle_top_exp.render.twist_least_wait
        // # Shortest interval (t)
        // #zh_CN 最小间隔 (tick)

        // #tr tst.miracle_top_exp.render.twist_longest_wait
        // # Longest interval (t)
        // #zh_CN 最大间隔 (tick)

        ParentWidget<?> masterRow = createToggleRow(
            manager,
            "miracleTopAnimEnabled",
            "tst.miracle_top_exp.render.master",
            multiblock::isAnimationEnabled,
            multiblock::setAnimationEnabled).height(ROW_HEIGHT)
                .background(GTGuiTextures.BACKGROUND_GRAY_BORDER)
                .width(SAIL_CONTENT_WIDTH);

        // The force field sphere. Opacity, pattern size and film are fractions inside the machine; the player types
        // them in percent, as with the force field of the first shape.
        ParentWidget<?> sphereSpeed = numberCell(
            manager,
            "miracleTopSphereSpeed",
            "tst.miracle_top_exp.render.sphere_speed",
            multiblock::getSphereFieldSpeed,
            multiblock::setSphereFieldSpeed,
            TST_MiracleTop_Exp.MIN_RING_SPEED,
            TST_MiracleTop_Exp.MAX_RING_SPEED);
        ParentWidget<?> sphereOpacity = numberCell(
            manager,
            "miracleTopSphereOpacity",
            "tst.miracle_top_exp.render.sphere_opacity",
            () -> multiblock.getSphereFieldOpacity() * 100,
            value -> multiblock.setSphereFieldOpacity(value / 100),
            TST_MiracleTop_Exp.MIN_SPHERE_FIELD_OPACITY * 100,
            TST_MiracleTop_Exp.MAX_SPHERE_FIELD_OPACITY * 100);
        ParentWidget<?> sphereScale = numberCell(
            manager,
            "miracleTopSphereScale",
            "tst.miracle_top_exp.render.sphere_scale",
            () -> multiblock.getSphereFieldScale() * 100,
            value -> multiblock.setSphereFieldScale(value / 100),
            TST_MiracleTop_Exp.MIN_SPHERE_FIELD_SCALE * 100,
            TST_MiracleTop_Exp.MAX_SPHERE_FIELD_SCALE * 100);
        ParentWidget<?> sphereMembrane = numberCell(
            manager,
            "miracleTopSphereMembrane",
            "tst.miracle_top_exp.render.sphere_membrane",
            () -> multiblock.getSphereFieldMembrane() * 100,
            value -> multiblock.setSphereFieldMembrane(value / 100),
            TST_MiracleTop_Exp.MIN_SPHERE_FIELD_MEMBRANE * 100,
            TST_MiracleTop_Exp.MAX_SPHERE_FIELD_MEMBRANE * 100);
        ParentWidget<?> sphereRadius = numberCell(
            manager,
            "miracleTopSphereRadius",
            "tst.miracle_top_exp.render.sphere_radius",
            multiblock::getSphereRadius,
            multiblock::setSphereRadius,
            TST_MiracleTop_Exp.MIN_SPHERE_RADIUS,
            TST_MiracleTop_Exp.MAX_SPHERE_RADIUS);

        // The turn of the whole about one axis.
        ParentWidget<?> turning = toggleCell(
            manager,
            "miracleTopSailsTurning",
            "tst.miracle_top_exp.render.turning",
            multiblock::isSailsTurning,
            multiblock::setSailsTurning);
        ParentWidget<?> turningSpeed = numberCell(
            manager,
            "miracleTopSailsTurningSpeed",
            "tst.miracle_top_exp.render.turning_speed",
            multiblock::getSailsTurningSpeed,
            multiblock::setSailsTurningSpeed,
            TST_MiracleTop_Exp.MIN_SAILS_TURNING_SPEED,
            TST_MiracleTop_Exp.MAX_SAILS_TURNING_SPEED);
        ParentWidget<?> tilt = numberCell(
            manager,
            "miracleTopSailsTurningTilt",
            "tst.miracle_top_exp.render.axis_tilt",
            multiblock::getSailsTurningTilt,
            multiblock::setSailsTurningTilt,
            TST_MiracleTop_Exp.MIN_AXIS_TILT,
            TST_MiracleTop_Exp.MAX_AXIS_TILT);
        ParentWidget<?> azimuth = numberCell(
            manager,
            "miracleTopSailsTurningAzimuth",
            "tst.miracle_top_exp.render.axis_azimuth",
            multiblock::getSailsTurningAzimuth,
            multiblock::setSailsTurningAzimuth,
            TST_MiracleTop_Exp.MIN_AXIS_AZIMUTH,
            TST_MiracleTop_Exp.MAX_AXIS_AZIMUTH);

        // The twists of the cube. The three waits are laid out side by side whichever mode is set; the button only
        // says which of them the twists go by.
        ParentWidget<?> twisting = toggleCell(
            manager,
            "miracleTopSailsTwisting",
            "tst.miracle_top_exp.render.twisting",
            multiblock::isSailsTwisting,
            multiblock::setSailsTwisting);
        ParentWidget<?> twistingSpeed = numberCell(
            manager,
            "miracleTopSailsTwistingSpeed",
            "tst.miracle_top_exp.render.twisting_speed",
            multiblock::getSailsTwistingSpeed,
            multiblock::setSailsTwistingSpeed,
            TST_MiracleTop_Exp.MIN_TWIST_SPEED,
            TST_MiracleTop_Exp.MAX_TWIST_SPEED);

        BooleanSyncValue randomWait = new BooleanSyncValue(
            multiblock::isTwistRandomWait,
            multiblock::setTwistRandomWait).allowC2S();
        manager.syncValue("miracleTopTwistRandomWait", randomWait);
        ToggleButton intervalButton = new ToggleButton().size(SAIL_COLUMN_WIDTH, FIELD_HEIGHT)
            .value(randomWait)
            .overlay(false, IKey.lang("tst.miracle_top_exp.render.twist_interval.fixed"))
            .overlay(true, IKey.lang("tst.miracle_top_exp.render.twist_interval.random"));
        ParentWidget<?> interval = cell("tst.miracle_top_exp.render.twist_interval", intervalButton);

        ParentWidget<?> wait = tickCell(
            manager,
            "miracleTopTwistWait",
            "tst.miracle_top_exp.render.twist_wait",
            multiblock::getTwistWait,
            multiblock::setTwistWait,
            TST_MiracleTop_Exp.MIN_TWIST_WAIT,
            TST_MiracleTop_Exp.MAX_TWIST_WAIT);
        ParentWidget<?> leastWait = tickCell(
            manager,
            "miracleTopTwistLeastWait",
            "tst.miracle_top_exp.render.twist_least_wait",
            multiblock::getTwistLeastWait,
            multiblock::setTwistLeastWait,
            TST_MiracleTop_Exp.MIN_TWIST_WAIT,
            TST_MiracleTop_Exp.MAX_TWIST_WAIT);
        ParentWidget<?> longestWait = tickCell(
            manager,
            "miracleTopTwistLongestWait",
            "tst.miracle_top_exp.render.twist_longest_wait",
            multiblock::getTwistLongestWait,
            multiblock::setTwistLongestWait,
            TST_MiracleTop_Exp.MIN_TWIST_WAIT,
            TST_MiracleTop_Exp.MAX_TWIST_WAIT);

        return new ModularPanel("miracleTopSailSettings").size(SAIL_PANEL_WIDTH, SAIL_PANEL_HEIGHT)
            .center()
            .child(new TextWidget<>(IKey.lang("tst.miracle_top_exp.render.settings")).pos(12, 8))
            .child(ButtonWidget.panelCloseButton())
            .child(
                column(SAIL_CONTENT_WIDTH).pos(8, 24)
                    .child(masterRow)
                    .child(
                        Flow.row()
                            .width(SAIL_CONTENT_WIDTH)
                            .coverChildrenHeight()
                            .childPadding(SAIL_COLUMN_GAP)
                            // Level with each other, right under the master switch. Centred, as a flow keeps its
                            // children by default, the two shorter columns would hang in mid-air.
                            .crossAxisAlignment(Alignment.CrossAxis.START)
                            .child(
                                column(SAIL_COLUMN_WIDTH).child(sphereSpeed)
                                    .child(sphereOpacity)
                                    .child(sphereScale)
                                    .child(sphereMembrane)
                                    .child(sphereRadius))
                            .child(
                                column(SAIL_COLUMN_WIDTH).child(turning)
                                    .child(turningSpeed)
                                    .child(tilt)
                                    .child(azimuth))
                            .child(
                                column(SAIL_COLUMN_WIDTH).child(twisting)
                                    .child(twistingSpeed)
                                    .child(interval)
                                    .child(wait)
                                    .child(leastWait)
                                    .child(longestWait))));
    }

    /** A column no taller than what it holds: told nothing, a flow is as tall as its parent. */
    private static Flow column(int width) {
        return Flow.column()
            .width(width)
            .coverChildrenHeight()
            .childPadding(CELL_PADDING);
    }

    /** A setting of a column of the sail settings: its name over its field. */
    private static ParentWidget<?> cell(String labelKey, Widget<?> control) {
        return new ParentWidget<>().size(SAIL_COLUMN_WIDTH, CELL_HEIGHT)
            .child(
                new TextWidget<>(IKey.lang(labelKey)).pos(0, 0)
                    .height(LABEL_HEIGHT))
            .child(control.pos(0, LABEL_HEIGHT));
    }

    private ParentWidget<?> numberCell(PanelSyncManager manager, String id, String labelKey, DoubleSupplier getter,
        DoubleConsumer setter, double min, double max) {
        return cell(labelKey, numberField(manager, id, getter, setter, min, max));
    }

    private ParentWidget<?> tickCell(PanelSyncManager manager, String id, String labelKey, IntSupplier getter,
        IntConsumer setter, int min, int max) {
        IntSyncValue sync = new IntSyncValue(getter, setter).allowC2S();
        manager.syncValue(id, sync);
        TextFieldWidget field = new TextFieldWidget().size(SAIL_COLUMN_WIDTH, FIELD_HEIGHT)
            .value(sync)
            .setNumbers(val -> Math.max(min, Math.min(max, val)));
        return cell(labelKey, field);
    }

    private ParentWidget<?> toggleCell(PanelSyncManager manager, String id, String labelKey, BooleanSupplier getter,
        Consumer<Boolean> setter) {
        return cell(labelKey, powerSwitch(manager, id, getter, setter));
    }

    private ParentWidget<?> createToggleRow(PanelSyncManager manager, String id, String labelKey,
        BooleanSupplier getter, Consumer<Boolean> setter) {
        return createControlRow(labelKey, powerSwitch(manager, id, getter, setter));
    }

    /**
     * The switch of every setting that is on or off: the power icon, in a button of the icon's own size, as in the
     * panels of other machines. The icon is drawn over whatever the button's size is, so a button as wide as a field
     * would show it stretched eight times over.
     */
    private ToggleButton powerSwitch(PanelSyncManager manager, String id, BooleanSupplier getter,
        Consumer<Boolean> setter) {
        BooleanSyncValue sync = new BooleanSyncValue(getter, setter::accept).allowC2S();
        manager.syncValue(id, sync);
        return new ToggleButton().size(18, 18)
            .value(sync)
            .overlay(false, GTGuiTextures.OVERLAY_BUTTON_POWER_SWITCH_OFF)
            .overlay(true, GTGuiTextures.OVERLAY_BUTTON_POWER_SWITCH_ON);
    }

    /**
     * A row of the ring settings: a label with a number field on its right, kept between {@code min} and {@code max}.
     */
    private ParentWidget<?> createNumberRow(PanelSyncManager manager, String id, String labelKey, DoubleSupplier getter,
        DoubleConsumer setter, double min, double max) {
        return createControlRow(labelKey, numberField(manager, id, getter, setter, min, max).size(64, FIELD_HEIGHT))
            .height(ROW_HEIGHT)
            .background(GTGuiTextures.BACKGROUND_GRAY_BORDER);
    }

    /**
     * A field for a number of the machine, kept between {@code min} and {@code max}. It shows the number with no more
     * digits than it takes, the way the field writes one that was typed: {@code 60} rather than {@code 60.0}, and
     * {@code 20} rather than the {@code 20.0000002980232} that a share of a percent kept as a float comes to as a
     * double. Handed the sync value itself, the field would show that double as it is.
     */
    private TextFieldWidget numberField(PanelSyncManager manager, String id, DoubleSupplier getter,
        DoubleConsumer setter, double min, double max) {
        DoubleSyncValue sync = new DoubleSyncValue(getter, setter).allowC2S();
        manager.syncValue(id, sync);
        return new TextFieldWidget().size(SAIL_COLUMN_WIDTH, FIELD_HEIGHT)
            // Shown the number as the sync value keeps it; what is typed goes to the sync value all the same.
            .value(new StringValue.Dynamic(() -> shown(sync.getDoubleValue()), sync::setStringValue))
            .setNumbersDouble(val -> Math.max(min, Math.min(max, val)));
    }

    /** The number as a float keeps it, whole numbers without a fraction. */
    private static String shown(double value) {
        float kept = (float) value;
        return kept == Math.rint(kept) ? Integer.toString((int) kept) : Float.toString(kept);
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
