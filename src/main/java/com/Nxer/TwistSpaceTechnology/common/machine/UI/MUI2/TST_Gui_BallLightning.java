package com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.Nxer.TwistSpaceTechnology.common.machine.TST_BallLightningReactor;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallMotion.Layer;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallRouting;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallRouting.Rule;
import com.cleanroommc.modularui.api.IPanelHandler;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.value.DoubleValue;
import com.cleanroommc.modularui.value.sync.BooleanSyncValue;
import com.cleanroommc.modularui.value.sync.DoubleSyncValue;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.InteractionSyncHandler;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.value.sync.StringSyncValue;
import com.cleanroommc.modularui.widget.ParentWidget;
import com.cleanroommc.modularui.widget.Widget;
import com.cleanroommc.modularui.widgets.ButtonWidget;
import com.cleanroommc.modularui.widgets.ListWidget;
import com.cleanroommc.modularui.widgets.ProgressWidget;
import com.cleanroommc.modularui.widgets.TextWidget;
import com.cleanroommc.modularui.widgets.ToggleButton;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;
import com.gtnewhorizon.gtnhlib.util.numberformatting.options.FormatOptions;

import gregtech.api.enums.Dyes;
import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.util.GTUtility;

public final class TST_Gui_BallLightning extends TST_Gui<TST_BallLightningReactor> {

    private static final int CONTENT_WIDTH = 184;
    private static final FormatOptions EXACT_AMOUNT = new FormatOptions().disableExponentialFormatting();
    private static final String WIRED = "tst.ball.gui.wired";
    private static final String WIRELESS = "tst.ball.gui.wireless";
    private static final String SETTINGS = "tst.ball.gui.settings";

    public TST_Gui_BallLightning(TST_BallLightningReactor machine) {
        super(machine);
    }

    @Override
    protected void registerSyncValues(PanelSyncManager manager) {
        super.registerSyncValues(manager);
        manager.syncValue("ballWireless", new BooleanSyncValue(multiblock::isWireless));
        manager.syncValue("ballPower", new StringSyncValue(multiblock::getBallPowerText));
        manager.syncValue("ballCharge", new StringSyncValue(multiblock::getBallChargeText));
        manager.syncValue("ballChargeRatio", new IntSyncValue(multiblock::getChargeRatio));
        manager.syncValue("ballSlots", new StringSyncValue(multiblock::getBallSlotsText));
        manager.syncValue("ballBill", new StringSyncValue(multiblock::getBallBillText));
        manager.syncValue("ballRate", new StringSyncValue(multiblock::getBallRateText));
        manager.syncValue("ballOutputRate", new BooleanSyncValue(multiblock::showBallOutputRate));
        manager.syncValue("ballHiddenProducts", new IntSyncValue(multiblock::getHiddenProductCount));
    }

    @Override
    protected boolean showLongOutputs() {
        return true;
    }

    @Override
    protected boolean sortOutputsByAmount() {
        return false;
    }

    @Override
    protected ListWidget<IWidget, ?> createTerminalTextWidget(PanelSyncManager manager, ModularPanel parent) {
        ListWidget<IWidget, ?> terminal = super.createTerminalTextWidget(manager, parent);
        IntSyncValue hidden = manager.findSyncHandler("ballHiddenProducts", IntSyncValue.class);
        terminal.child(
            new TextWidget<>(IKey.lang("GT5U.waila.producing.andmore", () -> new Object[] { hidden.getIntValue() }))
                .fullWidth()
                .setEnabledIf(w -> hidden.getIntValue() > 0));
        return terminal;
    }

    @Override
    protected void addMachineStatus(ListWidget<IWidget, ?> terminal, PanelSyncManager manager) {
        super.addMachineStatus(terminal, manager);
        // #tr tst.ball.gui.wired
        // # Wired
        // #zh_CN 有线

        // #tr tst.ball.gui.wireless
        // # Wireless
        // #zh_CN 无线

        // #tr tst.ball.gui.supply_line
        // # Power source: %s
        // #zh_CN 供电方式: %s

        // #tr tst.ball.gui.power
        // # Discharge: %s EU/t
        // #zh_CN 等效放电: %s EU/t

        // #tr tst.ball.gui.charge
        // # Stored: %s EU
        // #zh_CN 储电: %s EU

        // #tr tst.ball.gui.slots
        // # Chamber load: %s G
        // #zh_CN 球仓占用: %s G

        // #tr tst.ball.gui.bill
        // # Prepaid: %s EU
        // #zh_CN 预扣: %s EU

        // #tr tst.ball.gui.rate
        // # Work multiplier: %sx
        // #zh_CN 工作倍率: %sx
        BooleanSyncValue wireless = manager.findSyncHandler("ballWireless", BooleanSyncValue.class);
        terminal.child(
            new TextWidget<>(
                IKey.lang(
                    "tst.ball.gui.supply_line",
                    () -> new Object[] { StatCollector.translateToLocal(supplyKey(wireless)) })).fullWidth());
        terminal.child(statusLine(manager, "ballPower", "tst.ball.gui.power"));
        IntSyncValue ratio = manager.findSyncHandler("ballChargeRatio", IntSyncValue.class);
        StringSyncValue charge = manager.findSyncHandler("ballCharge", StringSyncValue.class);
        terminal.child(
            new ProgressWidget().texture(GTGuiTextures.PROGRESSBAR_STORED_EU, 147)
                .value(new DoubleValue.Dynamic(() -> ratio.getIntValue() / 10000.0, null))
                .height(5)
                .fullWidth()
                .tooltipDynamic(t -> {
                    t.add(StatCollector.translateToLocalFormatted("tst.ball.gui.charge", charge.getStringValue()));
                    t.markDirty();
                })
                .setEnabledIf(w -> !wireless.getBoolValue()));
        terminal.child(statusLine(manager, "ballSlots", "tst.ball.gui.slots"));
        terminal.child(statusLine(manager, "ballBill", "tst.ball.gui.bill"));
        terminal.child(statusLine(manager, "ballRate", "tst.ball.gui.rate"));
    }

    // GT's native rows read int stacks. Keep the same two-line layout for TST's long quantities.
    @Override
    protected IWidget createOutputText(String name, long amount, boolean fluid, PanelSyncManager manager) {
        BooleanSyncValue rate = manager.findSyncHandler("ballOutputRate", BooleanSyncValue.class);
        IntSyncValue duration = manager.findSyncHandler("maxProgressTime", IntSyncValue.class);
        String label = EnumChatFormatting.AQUA + name;
        String key = fluid ? "GT5U.gui.text.fluid_amount_display" : "GT5U.gui.text.item_amount_display";
        String quantity = StatCollector.translateToLocalFormatted(key, "", GTUtility.formatShortenedLong(amount));
        return Flow.column()
            .coverChildren(0)
            .crossAxisAlignment(Alignment.CrossAxis.START)
            .child(
                new TextWidget<>(label).height(8)
                    .scale(0.75f))
            .child(
                new TextWidget<>(
                    IKey.dynamic(
                        () -> rate.getBoolValue() && duration.getIntValue() > 0
                            ? quantity + GTUtility.appendRate(fluid, amount, true, duration.getIntValue())
                            : quantity)).height(6)
                                .scale(0.6f))
            .tooltipDynamic(t -> {
                String details = rate.getBoolValue() && duration.getIntValue() > 0
                    ? GTUtility.appendRate(fluid, amount, false, duration.getIntValue())
                    : StatCollector.translateToLocalFormatted(key, "", formatNumber(amount, EXACT_AMOUNT));
                t.addLine(label + "\n" + details);
                t.markDirty();
            });
    }

    private static TextWidget<?> statusLine(PanelSyncManager manager, String syncKey, String label) {
        StringSyncValue value = manager.findSyncHandler(syncKey, StringSyncValue.class);
        return new TextWidget<>(IKey.lang(label, () -> new Object[] { value.getStringValue() })).fullWidth();
    }

    @Override
    protected Flow createButtonColumn(ModularPanel panel, PanelSyncManager manager) {
        // #tr tst.ball.gui.settings
        // # Excitation settings
        // #zh_CN 激发设置
        IPanelHandler settings = manager.syncedPanel("ballSettings", true, (sync, handler) -> settingsPanel(sync));
        return super.createButtonColumn(panel, manager).child(
            new ButtonWidget<>().size(18, 18)
                .overlay(GTGuiTextures.OVERLAY_BUTTON_SHOW_WORK_AREA)
                .onMouseReleased(button -> {
                    if (button != 0) return false;
                    if (settings.isPanelOpen()) settings.closePanel();
                    else settings.openPanel();
                    return true;
                })
                .tooltipBuilder(t -> t.addLine(IKey.lang(SETTINGS))));
    }

    @Override
    protected Flow createLeftPanelGapRow(ModularPanel panel, PanelSyncManager manager) {
        IPanelHandler render = manager.syncedPanel("ballRender", true, (sync, handler) -> renderPanel(sync));
        // #tr tst.ball.gui.routing
        // # Input scheduling
        // #zh_CN 调度设置
        IPanelHandler routing = manager.syncedPanel("ballRouting", true, (sync, handler) -> routingPanel(sync));
        return super.createLeftPanelGapRow(panel, manager).child(
            new ButtonWidget<>().size(18, 18)
                .overlay(GTGuiTextures.OVERLAY_BUTTON_SORTING_MODE)
                .onMouseReleased(button -> {
                    if (button != 0) return false;
                    if (routing.isPanelOpen()) routing.closePanel();
                    else routing.openPanel();
                    return true;
                })
                .tooltipBuilder(t -> t.addLine(IKey.lang("tst.ball.gui.routing"))))
            .child(
                new ButtonWidget<>().size(18, 18)
                    .overlay(GTGuiTextures.OVERLAY_BUTTON_BOUNDING_BOX)
                    .onMouseReleased(button -> {
                        if (button != 0) return false;
                        if (render.isPanelOpen()) render.closePanel();
                        else render.openPanel();
                        return true;
                    })
                    .tooltipBuilder(t -> t.addLine(IKey.lang("tst.ball.gui.layers"))));
    }

    private ModularPanel routingPanel(PanelSyncManager manager) {
        // #tr tst.ball.gui.group
        // # Input
        // #zh_CN 输入组

        // #tr tst.ball.gui.route
        // # Combined mode
        // #zh_CN 联合加工模式

        // #tr tst.ball.gui.priority
        // # Priority
        // #zh_CN 优先级

        // #tr tst.ball.gui.allow_boost
        // # Boost
        // #zh_CN 允许激发

        // #tr tst.ball.gui.unpainted
        // # Unpainted
        // #zh_CN 未染色

        // #tr tst.ball.gui.all_unlocked
        // # All unlocked
        // #zh_CN 全部已解锁模式

        // #tr tst.ball.gui.order
        // # Higher priorities run first. Mode choices apply only in combined processing.
        // #zh_CN 数值越高越优先。各组的模式选择仅在联合加工时生效。
        IntSyncValue tier = new IntSyncValue(multiblock::getStructureTier);
        manager.syncValue("tier", tier);
        ListWidget<IWidget, ?> rows = new ListWidget<>().pos(8, 37)
            .size(278, 120)
            .crossAxisAlignment(Alignment.CrossAxis.START);
        for (int color = -1; color < 16; color++) rows.child(groupRow(manager, color, tier));
        return new ModularPanel("ballRouting").size(294, 188)
            .center()
            .child(ButtonWidget.panelCloseButton())
            .child(new TextWidget<>(IKey.lang("tst.ball.gui.routing")).pos(10, 7))
            .child(new TextWidget<>(IKey.lang("tst.ball.gui.group")).pos(12, 24))
            .child(new TextWidget<>(IKey.lang("tst.ball.gui.route")).pos(82, 24))
            .child(new TextWidget<>(IKey.lang("tst.ball.gui.priority")).pos(182, 24))
            .child(new TextWidget<>(IKey.lang("tst.ball.gui.allow_boost")).pos(234, 24))
            .child(rows)
            .child(
                new TextWidget<>(IKey.lang("tst.ball.gui.order")).pos(10, 162)
                    .size(274, 22));
    }

    private ParentWidget<?> groupRow(PanelSyncManager manager, int color, IntSyncValue tier) {
        BallRouting routing = multiblock.getRouting();
        IntSyncValue priority = new IntSyncValue(
            () -> routing.get(color)
                .priority(),
            value -> {
                Rule rule = routing.get(color);
                multiblock.configureGroup(color, new Rule(rule.mode(), value, rule.allowBoost()));
            }).allowC2S();
        BooleanSyncValue boost = new BooleanSyncValue(
            () -> routing.get(color)
                .allowBoost(),
            value -> {
                Rule rule = routing.get(color);
                multiblock.configureGroup(color, new Rule(rule.mode(), rule.priority(), value));
            }).allowC2S();
        manager.syncValue("priority" + color, priority);
        manager.syncValue("boost" + color, boost);
        ParentWidget<?> row = new ParentWidget<>().size(268, 20)
            .child(
                new TextWidget<>(
                    color < 0 ? IKey.lang("tst.ball.gui.unpainted")
                        : IKey.dynamic(
                            () -> Dyes.get(color)
                                .getLocalizedDyeName())).pos(4, 6))
            .child(
                new TextFieldWidget().value(priority)
                    .numbersInt(Integer.MIN_VALUE, Integer.MAX_VALUE)
                    .setTextAlignment(Alignment.Center)
                    .size(55, 14)
                    .pos(169, 3))
            .child(toggle(boost).pos(239, 2));
        if (color < 0) return row.child(new TextWidget<>(IKey.lang("tst.ball.gui.all_unlocked")).pos(74, 6));
        IntSyncValue mode = new IntSyncValue(
            () -> routing.get(color)
                .mode(),
            value -> {
                Rule rule = routing.get(color);
                multiblock.configureGroup(color, new Rule(value, rule.priority(), rule.allowBoost()));
            }).allowC2S();
        manager.syncValue("route" + color, mode);
        return row.child(
            new ButtonWidget<>().size(108, 16)
                .pos(58, 2)
                .onMousePressed(button -> {
                    if (button != 0 && button != 1) return false;
                    mode.setIntValue(BallRouting.nextMode(mode.getIntValue(), tier.getIntValue(), button == 1));
                    return true;
                })
                .overlay(
                    IKey.dynamic(
                        () -> StatCollector.translateToLocal("tst.machine.BallLightning.mode." + mode.getIntValue())))
                .setEnabledIf(w -> tier.getIntValue() >= 2 || mode.getIntValue() != 0));
    }

    private ModularPanel renderPanel(PanelSyncManager manager) {
        // #tr tst.ball.gui.layers
        // # Render settings
        // #zh_CN 渲染设置

        // #tr tst.ball.gui.master
        // # All rendering
        // #zh_CN 渲染总开关

        // #tr tst.ball.gui.membrane
        // # Chamber shell
        // #zh_CN 约束球膜

        // #tr tst.ball.gui.core
        // # Lightning core
        // #zh_CN 闪电核心

        // #tr tst.ball.gui.arcs
        // # Electric arcs
        // #zh_CN 球仓电弧

        // #tr tst.ball.gui.poles
        // # Polar glow
        // #zh_CN 两极辉光

        // #tr tst.ball.gui.inner
        // # Inner ring
        // #zh_CN 显示内环

        // #tr tst.ball.gui.outer
        // # Outer ring
        // #zh_CN 显示外环

        // #tr tst.ball.gui.inner_spin
        // # Inner rotation
        // #zh_CN 内环旋转

        // #tr tst.ball.gui.outer_spin
        // # Outer rotation
        // #zh_CN 外环旋转

        // #tr tst.ball.gui.inner_glow
        // # Inner glow
        // #zh_CN 内环辉光

        // #tr tst.ball.gui.outer_glow
        // # Outer glow
        // #zh_CN 外环辉光
        BooleanSyncValue master = new BooleanSyncValue(multiblock::isRendering, multiblock::setRendering).allowC2S();
        manager.syncValue("master", master);
        return new ModularPanel("ballRender").size(248, 156)
            .center()
            .child(new TextWidget<>(IKey.lang("tst.ball.gui.layers")).pos(12, 8))
            .child(ButtonWidget.panelCloseButton())
            .child(
                row("tst.ball.gui.master", toggle(master)).size(232, 22)
                    .pos(8, 24)
                    .background(GTGuiTextures.BACKGROUND_GRAY_BORDER))
            .child(
                Flow.column()
                    .pos(8, 48)
                    .size(114, 100)
                    .child(layer(manager, Layer.INNER_RING, "tst.ball.gui.inner"))
                    .child(layer(manager, Layer.INNER_SPIN, "tst.ball.gui.inner_spin"))
                    .child(layer(manager, Layer.INNER_GLOW, "tst.ball.gui.inner_glow"))
                    .child(layer(manager, Layer.MEMBRANE, "tst.ball.gui.membrane"))
                    .child(layer(manager, Layer.CORE, "tst.ball.gui.core")))
            .child(
                Flow.column()
                    .pos(126, 48)
                    .size(114, 100)
                    .child(layer(manager, Layer.OUTER_RING, "tst.ball.gui.outer"))
                    .child(layer(manager, Layer.OUTER_SPIN, "tst.ball.gui.outer_spin"))
                    .child(layer(manager, Layer.OUTER_GLOW, "tst.ball.gui.outer_glow"))
                    .child(layer(manager, Layer.POLES, "tst.ball.gui.poles"))
                    .child(layer(manager, Layer.ARCS, "tst.ball.gui.arcs")));
    }

    private ParentWidget<?> layer(PanelSyncManager manager, Layer layer, String key) {
        BooleanSyncValue value = new BooleanSyncValue(
            () -> multiblock.isLayerEnabled(layer),
            enabled -> multiblock.setLayerEnabled(layer, enabled)).allowC2S();
        manager.syncValue(layer.name(), value);
        return row(key, toggle(value)).width(114);
    }

    private ModularPanel settingsPanel(PanelSyncManager manager) {
        // #tr tst.ball.gui.supply
        // # Power source
        // #zh_CN 供电方式

        // #tr tst.ball.gui.supply_unlock
        // # Wireless requires a UXV stabilisation field or energy sustainment matrix.
        // #zh_CN 无线供电需要 UXV 稳定力场或能量维持矩阵.

        // #tr tst.ball.gui.render
        // # Show animation
        // #zh_CN 显示动画

        // #tr tst.ball.gui.chip_required
        // # Install a Ball Lightning Upgrade Chip to use excitation settings.
        // #zh_CN 安装球状闪电升级芯片后可配置强制激发.
        BooleanSyncValue wireless = new BooleanSyncValue(multiblock::isWireless);
        BooleanSyncValue eligible = new BooleanSyncValue(multiblock::canUseWireless);
        BooleanSyncValue chip = new BooleanSyncValue(multiblock::hasChip);
        BooleanSyncValue render = new BooleanSyncValue(multiblock::isRendering, multiblock::setRendering).allowC2S();
        InteractionSyncHandler switchSupply = new InteractionSyncHandler().setOnMouseReleased(
            mouse -> {
                if (mouse.mouseButton == 0 && !mouse.isClient()) multiblock.setWireless(!multiblock.isWireless());
            });
        manager.syncValue("wireless", wireless);
        manager.syncValue("eligible", eligible);
        manager.syncValue("chip", chip);
        manager.syncValue("render", render);
        manager.syncValue("switchSupply", switchSupply);

        ParentWidget<?> modeSettings = new ParentWidget<>().size(CONTENT_WIDTH, 80)
            .child(settingsForMode(manager, false).setEnabledIf(w -> chip.getBoolValue() && !wireless.getBoolValue()))
            .child(settingsForMode(manager, true).setEnabledIf(w -> chip.getBoolValue() && wireless.getBoolValue()))
            .child(
                new TextWidget<>(IKey.lang("tst.ball.gui.chip_required")).size(CONTENT_WIDTH - 12, 24)
                    .pos(6, 6)
                    .setEnabledIf(w -> !chip.getBoolValue()));
        ButtonWidget<?> supplyButton = new ButtonWidget<>().size(68, 16)
            .overlay(IKey.lang(() -> supplyKey(wireless)))
            .syncHandler(switchSupply)
            .onMousePressed(button -> button == 0)
            .onMouseReleased(button -> {
                if (button != 0) return true;
                return !eligible.getBoolValue() && !wireless.getBoolValue() || switchSupply.onMouseReleased(button);
            })
            .tooltipBuilder(t -> { if (!eligible.getBoolValue()) t.addLine(IKey.lang("tst.ball.gui.supply_unlock")); });
        return new ModularPanel("ballSettings").size(CONTENT_WIDTH + 16, 154)
            .center()
            .child(new TextWidget<>(IKey.lang(SETTINGS)).pos(12, 8))
            .child(ButtonWidget.panelCloseButton())
            .child(
                Flow.column()
                    .width(CONTENT_WIDTH)
                    .coverChildrenHeight()
                    .pos(8, 24)
                    .child(row("tst.ball.gui.supply", supplyButton))
                    .child(row("tst.ball.gui.render", toggle(render)))
                    .child(modeSettings));
    }

    private Flow settingsForMode(PanelSyncManager manager, boolean wireless) {
        // #tr tst.ball.gui.excite
        // # Forced excitation
        // #zh_CN 强制激发

        // #tr tst.ball.gui.field_limit
        // # Chamber limit (%)
        // #zh_CN 球仓占用上限 (%)

        // #tr tst.ball.gui.rate_input
        // # Work multiplier
        // #zh_CN 工作倍率

        // #tr tst.ball.gui.unlimited
        // # Unlimited multiplier
        // #zh_CN 不限倍率
        String prefix = wireless ? "wireless" : "wired";
        // Separate handler keys keep an in-flight edit bound to the selected supply mode.
        BooleanSyncValue excited = new BooleanSyncValue(
            () -> isMode(wireless) && multiblock.isExcited(),
            value -> { if (isMode(wireless)) multiblock.setExcited(value); }).allowC2S();
        IntSyncValue field = new IntSyncValue(
            () -> isMode(wireless) ? multiblock.getFieldPercent() : 100,
            value -> { if (isMode(wireless)) multiblock.setFieldPercent(value); }).allowC2S();
        DoubleSyncValue rate = new DoubleSyncValue(
            () -> isMode(wireless) && multiblock.getRate() != 0 ? multiblock.getRate() / 1000.0 : 1,
            value -> {
                if (isMode(wireless) && Double.isFinite(value)) {
                    long milliRate = Math.round(Math.max(.125, value) * 1000);
                    multiblock.setRate((int) Math.min(Integer.MAX_VALUE, milliRate));
                }
            }).allowC2S();
        BooleanSyncValue unlimited = new BooleanSyncValue(
            () -> isMode(wireless) && multiblock.getRate() == 0,
            value -> { if (isMode(wireless)) multiblock.setRate(value ? 0 : 1000); }).allowC2S();
        manager.syncValue(prefix + "Excited", excited);
        manager.syncValue(prefix + "Field", field);
        manager.syncValue(prefix + "Rate", rate);
        manager.syncValue(prefix + "Unlimited", unlimited);

        return Flow.column()
            .size(CONTENT_WIDTH, 80)
            .child(row("tst.ball.gui.excite", toggle(excited)))
            .child(
                row(
                    "tst.ball.gui.field_limit",
                    new TextFieldWidget().value(field)
                        .numbersInt(1, 200)
                        .setTextAlignment(Alignment.Center)
                        .size(40, 14)))
            .child(
                row(
                    "tst.ball.gui.rate_input",
                    new TextFieldWidget().value(rate)
                        .numbersDouble(.125, Integer.MAX_VALUE / 1000.0)
                        .setTextAlignment(Alignment.Center)
                        .size(68, 14)
                        .setEnabledIf(w -> !unlimited.getBoolValue())))
            .child(row("tst.ball.gui.unlimited", toggle(unlimited)));
    }

    private boolean isMode(boolean wireless) {
        return multiblock.isWireless() == wireless;
    }

    private static String supplyKey(BooleanSyncValue wireless) {
        return wireless.getBoolValue() ? WIRELESS : WIRED;
    }

    private static ParentWidget<?> row(String key, Widget<?> control) {
        return new ParentWidget<>().size(CONTENT_WIDTH, 20)
            .child(
                new TextWidget<>(IKey.lang(key)).left(6)
                    .verticalCenter())
            .child(
                control.right(6)
                    .verticalCenter());
    }

    private static ToggleButton toggle(BooleanSyncValue value) {
        return new ToggleButton().size(16, 16)
            .value(value)
            .overlay(false, GTGuiTextures.OVERLAY_BUTTON_POWER_SWITCH_OFF)
            .overlay(true, GTGuiTextures.OVERLAY_BUTTON_POWER_SWITCH_ON);
    }
}
