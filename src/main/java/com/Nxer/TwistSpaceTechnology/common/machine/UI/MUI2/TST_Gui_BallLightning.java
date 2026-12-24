package com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2;

import static com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology.RESOURCE_ROOT_ID;
import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Collections;

import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.Nxer.TwistSpaceTechnology.common.machine.TST_BallLightningReactor;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallInventory;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallMotion.Layer;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallPower;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallRouting;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallRouting.Rule;
import com.cleanroommc.modularui.api.IPanelHandler;
import com.cleanroommc.modularui.api.drawable.IDrawable;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.drawable.GuiDraw;
import com.cleanroommc.modularui.drawable.GuiTextures;
import com.cleanroommc.modularui.drawable.Rectangle;
import com.cleanroommc.modularui.drawable.UITexture;
import com.cleanroommc.modularui.drawable.text.TextRenderer;
import com.cleanroommc.modularui.screen.ClientScreenHandler;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.viewport.GuiContext;
import com.cleanroommc.modularui.screen.viewport.ModularGuiContext;
import com.cleanroommc.modularui.theme.TextFieldTheme;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.value.StringValue;
import com.cleanroommc.modularui.value.sync.BooleanSyncValue;
import com.cleanroommc.modularui.value.sync.DoubleSyncValue;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.LongSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.value.sync.StringSyncValue;
import com.cleanroommc.modularui.widget.ParentWidget;
import com.cleanroommc.modularui.widget.Widget;
import com.cleanroommc.modularui.widget.scroll.ScrollArea;
import com.cleanroommc.modularui.widget.scroll.VerticalScrollData;
import com.cleanroommc.modularui.widgets.ButtonWidget;
import com.cleanroommc.modularui.widgets.ListWidget;
import com.cleanroommc.modularui.widgets.TextWidget;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;
import com.gtnewhorizon.gtnhlib.util.numberformatting.options.FormatOptions;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.Dyes;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.VoltageIndex;
import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.modularui2.GTWidgetThemes;
import gregtech.api.util.GTUtility;

public final class TST_Gui_BallLightning extends TST_Gui<TST_BallLightningReactor> {

    private static final int TEXT = 0xFFDFE9F5;
    private static final int HEADER = 0xFFAAD7F2;
    private static final int ROUTING = 0xFF66DEFF;
    private static final int EXCITATION = 0xFFFFBF4C;
    private static final int RENDERING = 0xFFCAA3FF;
    private static final UITexture SETTINGS_BACKGROUND = UITexture
        .fullImage(RESOURCE_ROOT_ID, "icons/UITextures/ball_excitation");
    private static final UITexture RENDER_BACKGROUND = UITexture
        .fullImage(RESOURCE_ROOT_ID, "icons/UITextures/ball_render");
    // Only the row area stretches. The column headings and footer keep their native pixel size.
    private static final UITexture ROUTING_BACKGROUND = UITexture.builder()
        .location(RESOURCE_ROOT_ID, "icons/UITextures/ball_routing")
        .imageSize(300, 86)
        .adaptable(2, 39, 2, 27)
        .build();

    private static final int CONTENT_WIDTH = 184;
    private static final int EXTRA_TERMINAL_HEIGHT = 16;
    private static final int TERMINAL_PADDING = 4;
    private static final int METER_HEIGHT = 16;
    private static final int LINE_HEIGHT = 10;
    private static final int READOUT_MARGIN = 2;
    private static final int READOUTS_HEIGHT = 2 * METER_HEIGHT + LINE_HEIGHT + 2 * READOUT_MARGIN;
    private static final int BAR_WIDTH = 158;
    private static final int BAR_HEIGHT = 3;
    private static final int READOUT_WIDTH = BAR_WIDTH + 2;
    private static final FormatOptions POWER = new FormatOptions().setExponentialThreshold(1_000_000);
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
        manager.syncValue("ballVoltageTier", new IntSyncValue(multiblock::getBallVoltageTier));
        manager.syncValue("ballCharge", new StringSyncValue(multiblock::getBallChargeText));
        manager.syncValue("ballChargeRatio", new IntSyncValue(multiblock::getChargeRatio));
        manager.syncValue("ballChargeChange", new StringSyncValue(multiblock::getBallChargeChange));
        manager.syncValue("ballSlots", new LongSyncValue(multiblock::getRecipeField));
        manager.syncValue("ballDemand", new StringSyncValue(multiblock::getFieldDemandText));
        manager.syncValue("ballField", new LongSyncValue(multiblock::getFieldCapacity));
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
    protected ParentWidget<?> createTerminalParentWidget(ModularPanel panel, PanelSyncManager manager) {
        int width = getTerminalWidgetWidth();
        int height = getTerminalWidgetHeight();
        return new ParentWidget<>().size(width, height)
            .paddingTop(TERMINAL_PADDING)
            .paddingBottom(TERMINAL_PADDING)
            .paddingLeft(TERMINAL_PADDING)
            .paddingRight(0)
            .widgetTheme(GTWidgetThemes.BACKGROUND_TERMINAL)
            .child(createReadouts(manager))
            .child(
                createTerminalTextWidget(manager, panel).marginTop(READOUTS_HEIGHT)
                    .size(width - TERMINAL_PADDING, height - 2 * TERMINAL_PADDING - READOUTS_HEIGHT)
                    .collapseDisabledChild())
            .childIf(
                multiblock.supportsTerminalRightCornerColumn(),
                () -> createTerminalRightCornerColumn(panel, manager))
            .childIf(
                multiblock.supportsTerminalLeftCornerColumn(),
                () -> createTerminalLeftCornerColumn(panel, manager));
    }

    @Override
    protected ListWidget<IWidget, ?> createTerminalTextWidget(PanelSyncManager manager, ModularPanel parent) {
        ListWidget<IWidget, ?> terminal = super.createTerminalTextWidget(manager, parent);
        terminal.scrollDirection(new TerminalScroll(terminal.getScrollArea()));
        IntSyncValue hidden = manager.findSyncHandler("ballHiddenProducts", IntSyncValue.class);
        terminal.child(
            new TextWidget<>(IKey.lang("GT5U.waila.producing.andmore", () -> new Object[] { hidden.getIntValue() }))
                .fullWidth()
                .setEnabledIf(w -> hidden.getIntValue() > 0));
        return terminal;
    }

    static final class TerminalScroll extends VerticalScrollData {

        private final ScrollArea area;

        TerminalScroll(ScrollArea area) {
            this.area = area;
        }

        @Override
        public void setScrollSize(int scrollSize) {
            super.setScrollSize(scrollSize);
            // Output and routing rows can collapse without removing a child from the list.
            clamp(area);
        }
    }

    // Keep the first product visible below the running state and progress.
    @Override
    protected int getTerminalRowHeight() {
        return super.getTerminalRowHeight() + EXTRA_TERMINAL_HEIGHT;
    }

    @Override
    protected int getBasePanelHeight() {
        return super.getBasePanelHeight() + EXTRA_TERMINAL_HEIGHT;
    }

    private static Flow createReadouts(PanelSyncManager manager) {
        // #tr tst.ball.gui.wired
        // # Wired
        // #zh_CN 有线

        // #tr tst.ball.gui.wireless
        // # Wireless
        // #zh_CN 无线

        // #tr tst.ball.gui.supply_line
        // # %s Mode
        // #zh_CN %s模式

        // #tr tst.ball.gui.charge
        // # Local buffer: %s (%s EU/s)
        // #zh_CN 本机储电: %s (%s EU/s)

        // #tr tst.ball.gui.grid
        // # Recipes use grid power first, then stored EU.
        // #zh_CN 优先使用无线电网, 不足时消耗本机储电.

        BooleanSyncValue wireless = manager.findSyncHandler("ballWireless", BooleanSyncValue.class);
        IntSyncValue chargeRatio = manager.findSyncHandler("ballChargeRatio", IntSyncValue.class);
        StringSyncValue charge = manager.findSyncHandler("ballCharge", StringSyncValue.class);
        StringSyncValue change = manager.findSyncHandler("ballChargeChange", StringSyncValue.class);
        return Flow.column()
            .size(READOUT_WIDTH, READOUTS_HEIGHT)
            .crossAxisAlignment(Alignment.CrossAxis.START)
            .child(
                meter(
                    IKey.lang(
                        "tst.ball.gui.supply_line",
                        () -> new Object[] { StatCollector.translateToLocal(supplyKey(wireless)) }),
                    IKey.dynamic(() -> charge.getStringValue() + " EU"),
                    chargeRatio,
                    manager.findSyncHandler("maxProgressTime", IntSyncValue.class)).marginTop(READOUT_MARGIN)
                        .tooltipDynamic(t -> {
                            int value = chargeRatio.getIntValue();
                            String percent = value > 0 && value < 100 ? "<1%" : value / 100 + "%";
                            String delta = change.getStringValue();
                            EnumChatFormatting color = delta.startsWith("+") ? EnumChatFormatting.GREEN
                                : delta.startsWith("-") ? EnumChatFormatting.RED : EnumChatFormatting.GRAY;
                            t.addLine(
                                StatCollector.translateToLocalFormatted(
                                    "tst.ball.gui.charge",
                                    percent,
                                    color + delta + EnumChatFormatting.RESET));
                            if (wireless.getBoolValue()) t.addLine(IKey.lang("tst.ball.gui.grid"));
                        }))
            .child(chamberRow(manager))
            .child(dischargeRow(manager).marginBottom(READOUT_MARGIN));
    }

    private static ParentWidget<?> chamberRow(PanelSyncManager manager) {
        // #tr tst.ball.gui.slots
        // # Chamber
        // #zh_CN 球仓占用

        // #tr tst.ball.gui.load
        // # Recipes: %s G
        // #zh_CN 配方占用: %s G

        // #tr tst.ball.gui.boost_load
        // # Excitation: %s G
        // #zh_CN 激发占用: %s G

        // #tr tst.ball.gui.excess
        // # Excess excitation: %s G
        // #zh_CN 超额激发: %s G
        LongSyncValue slots = manager.findSyncHandler("ballSlots", LongSyncValue.class);
        LongSyncValue field = manager.findSyncHandler("ballField", LongSyncValue.class);
        StringSyncValue demand = manager.findSyncHandler("ballDemand", StringSyncValue.class);
        ChamberMeter chamber = new ChamberMeter();
        Runnable update = () -> chamber.update(slots.getLongValue(), field.getLongValue(), demand.getStringValue());
        update.run();
        slots.setChangeListener(update);
        field.setChangeListener(update);
        demand.setChangeListener(update);
        return meterRow(IKey.lang("tst.ball.gui.slots"), IKey.dynamic(() -> chamber.text), chamber.bar)
            .tooltipDynamic(t -> {
                t.addLine(StatCollector.translateToLocalFormatted("tst.ball.gui.load", chamber.recipes));
                if (chamber.boost != null) t.addLine(
                    EnumChatFormatting.GOLD
                        + StatCollector.translateToLocalFormatted("tst.ball.gui.boost_load", chamber.boost));
                if (chamber.excess != null) t.addLine(
                    EnumChatFormatting.RED
                        + StatCollector.translateToLocalFormatted("tst.ball.gui.excess", chamber.excess));
            })
            .tooltipAutoUpdate(true);
    }

    private static final class ChamberMeter {

        private String text;
        private String recipes;
        private String boost;
        private String excess;
        private int blue;
        private int filled;
        private final BarEdge recipeEdge = new BarEdge();
        private final BarEdge totalEdge = new BarEdge();

        private final IDrawable bar = (context, x, y, width, height, theme) -> {
            double now = ClientScreenHandler.getTicks() + (double) context.getPartialTicks();
            float split = recipeEdge.position(blue, now);
            float end = totalEdge.position(filled, now);
            if (split > 0) GuiDraw.drawRect(x, y, split, height, 0xFF00D9F5);
            if (end > split) GuiDraw.drawRect(x + split, y, end - split, height, 0xFFFFB535);
            if (excess != null) {
                float right = x + width + outerBorder(guiScale(context));
                GuiDraw.drawRect(right - 2, y - 1, 2, height + 2, 0xFFD6081A);
            }
        };

        private void update(long slots, long capacity, String demand) {
            BigInteger base = BigInteger.valueOf(slots);
            BigInteger limit = BigInteger.valueOf(capacity);
            BigInteger total = new BigInteger(demand).max(base);
            BigInteger inChamber = total.min(limit);
            recipes = amount(base, true);
            boost = inChamber.compareTo(base) > 0 ? amount(inChamber.subtract(base), true) : null;
            excess = total.compareTo(limit) > 0 ? amount(total.subtract(limit), true) : null;
            // Both segments use the physical capacity, even while the theoretical demand exceeds it.
            blue = pixels(Math.min(slots, capacity), capacity);
            filled = pixels(inChamber.longValueExact(), capacity);
            String used = amount(total, false);
            if (excess != null) {
                if (used.equals(Long.toString(capacity / BallPower.G))) used = ">" + used;
                used = EnumChatFormatting.RED + used + EnumChatFormatting.RESET;
            }
            text = used + " / " + capacity / BallPower.G + " G";
        }

        private static int pixels(long used, long capacity) {
            return capacity == 0 ? 0 : (int) (used * BAR_WIDTH / capacity);
        }

        private static String amount(BigInteger units, boolean exact) {
            BigDecimal value = new BigDecimal(units, 9);
            if (value.precision() - value.scale() > 7) return value.round(new MathContext(4))
                .stripTrailingZeros()
                .toString()
                .replace("E+", "e");
            if (!exact) value = value.setScale(3, RoundingMode.DOWN);
            return units.signum() > 0 && value.signum() == 0 ? "<0.001"
                : value.stripTrailingZeros()
                    .toPlainString();
        }
    }

    private static ParentWidget<?> readout(IKey label, IKey value, int color) {
        return new ParentWidget<>().size(READOUT_WIDTH, LINE_HEIGHT)
            .child(
                new TextWidget<>(label).color(0xFFDFE6EF)
                    .height(LINE_HEIGHT))
            .child(
                new ReadoutValue(label, value).color(color)
                    .right(0)
                    .height(LINE_HEIGHT));
    }

    // Players can disable scientific notation. Fit even full EU amounts beside the localized label.
    private static final class ReadoutValue extends TextWidget<ReadoutValue> {

        private final IKey label;

        private ReadoutValue(IKey label, IKey value) {
            super(value);
            this.label = label;
        }

        @Override
        public int getDefaultWidth() {
            var font = TextRenderer.getFontRenderer();
            int available = Math.max(1, READOUT_WIDTH - font.getStringWidth(label.getFormatted()) - 4);
            int width = font.getStringWidth(getTextForDefaultSize());
            scale(width > available ? (float) available / width : 1);
            return super.getDefaultWidth();
        }
    }

    @SideOnly(Side.CLIENT)
    private static int guiScale(GuiContext context) {
        int guiWidth = Math.max(
            1,
            context.getScreenArea()
                .w());
        return Math.max(1, Math.round((float) Minecraft.getMinecraft().displayWidth / guiWidth));
    }

    private static float outerBorder(int scale) {
        return ((scale + 1) / 2) / (float) scale;
    }

    private static void drawMeterLayer(int x, int y, float border, int color) {
        GuiDraw.drawRect(x - border, y - border, BAR_WIDTH + 2 * border, BAR_HEIGHT + 2 * border, color);
    }

    private static ParentWidget<?> meterRow(IKey label, IKey value, IDrawable bar) {
        IDrawable framed = (context, x, y, width, height, theme) -> {
            int left = x + 1;
            int top = y + 11;
            int scale = guiScale(context);
            float outer = outerBorder(scale);
            float solid = Math.max(1, scale / 2) / (float) scale;
            // At odd scales, a half-opacity outer pixel keeps the half-unit frame symmetric.
            if (outer > solid) drawMeterLayer(left, top, outer, 0x80FFFFFF);
            drawMeterLayer(left, top, solid, 0xFFFFFFFF);
            drawMeterLayer(left, top, 0, 0xFF244153);
            bar.draw(context, left, top, BAR_WIDTH, BAR_HEIGHT, theme);
        };
        return readout(label, value, 0xFF81DFFF).height(METER_HEIGHT)
            .background(framed)
            .disableHoverBackground();
    }

    private static ParentWidget<?> meter(IKey label, IKey value, IntSyncValue ratio, IntSyncValue duration) {
        BarEdge charge = new BarEdge();
        ChargeSweep sweep = new ChargeSweep();
        IDrawable bar = (context, x, y, width, height, theme) -> {
            double now = ClientScreenHandler.getTicks() + (double) context.getPartialTicks();
            float end = charge.position(ratio.getIntValue() * width / 10_000, now);
            if (end > 0) {
                GTGuiTextures.PROGRESSBAR_STORED_EU.drawSubArea(x, y, end, height, 0, 0.5f, end / width, 1, theme);
            }
            sweep.draw(x, y, end, now, duration.getIntValue() > 0);
        };
        return meterRow(label, value, bar).tooltipAutoUpdate(true);
    }

    private static final class BarEdge {

        private float from;
        private int target = -1;
        private double changedAt;

        private float position(int next, double now) {
            float current = target < 0 ? next : from + (target - from) * (float) Math.min(1, (now - changedAt) / 10);
            if (target != next) {
                from = current;
                target = next;
                changedAt = now;
            }
            return current;
        }
    }

    private static final class ChargeSweep {

        private double startedAt = -1;
        private float span;
        private float cutoff;

        private void draw(int x, int y, float filled, double now, boolean working) {
            if (!working) {
                startedAt = -1;
                return;
            }
            if (startedAt < 0 || now - startedAt >= BallPower.CYCLE) {
                startedAt = startedAt < 0 ? now : now - (now - startedAt) % BallPower.CYCLE;
                span = 0;
                cutoff = BAR_WIDTH;
            }
            // A falling charge clips the moving light. Refilling must not bring it back this cycle.
            span = Math.max(span, filled);
            float head = (float) ((now - startedAt) / BallPower.CYCLE * span);
            if (head > filled) cutoff = Math.min(cutoff, filled);
            float right = Math.min(head, cutoff);
            float length = Math.min(30, span * 0.24f);
            float left = Math.max(0, head - length);
            if (right <= left) return;
            int alpha = Math.round(255 * (1 - (head - right) / length));
            GuiDraw.drawHorizontalGradientRect(
                x + left,
                y,
                right - left,
                BAR_HEIGHT,
                0x00FFFFFF,
                (alpha << 24) | 0xFFFFFF);
        }
    }

    private static ParentWidget<?> dischargeRow(PanelSyncManager manager) {
        // #tr tst.ball.gui.power
        // # Discharge (%sx)
        // #zh_CN 放电 (%sx)

        // #tr tst.ball.gui.equivalent
        // # Equivalent to %s A at %s
        // #zh_CN 折合 %s A %s

        // #tr tst.ball.gui.bill
        // # Prepaid: %s EU
        // #zh_CN 本轮预扣: %s EU

        // #tr tst.ball.gui.average
        // # Average consumption: %s EU/t
        // #zh_CN 平均耗电: %s EU/t
        StringSyncValue rate = manager.findSyncHandler("ballRate", StringSyncValue.class);
        StringSyncValue power = manager.findSyncHandler("ballPower", StringSyncValue.class);
        IntSyncValue tier = manager.findSyncHandler("ballVoltageTier", IntSyncValue.class);
        StringSyncValue bill = manager.findSyncHandler("ballBill", StringSyncValue.class);
        StringValue display = new StringValue("");
        Runnable updatePower = () -> display
            .setStringValue(formatNumber(new BigInteger(power.getStringValue()), POWER) + " EU/t");
        updatePower.run();
        power.setChangeListener(updatePower);

        // A prepaid job can still be running in a later round with no new charge.
        StringValue total = new StringValue("");
        StringValue average = new StringValue("");
        StringValue equivalent = new StringValue("");
        Runnable updateBill = () -> {
            BigInteger paid = new BigInteger(bill.getStringValue());
            BigDecimal perTick = new BigDecimal(paid).divide(BigDecimal.valueOf(BallPower.ROUND));
            total.setStringValue(formatNumber(paid, POWER));
            average.setStringValue(formatNumber(perTick, POWER));
            int index = tier.getIntValue();
            if (paid.signum() == 0 || index < 0 || index > VoltageIndex.MAX) {
                equivalent.setStringValue("");
                return;
            }
            BigInteger amps = perTick.divide(BigDecimal.valueOf(GTValues.V[index]), 0, RoundingMode.CEILING)
                .toBigIntegerExact();
            equivalent.setStringValue(
                StatCollector.translateToLocalFormatted(
                    "tst.ball.gui.equivalent",
                    formatNumber(amps, EXACT_AMOUNT),
                    GTUtility.getColoredTierNameFromTier((byte) index)));
        };
        updateBill.run();
        bill.setChangeListener(updateBill);
        tier.setChangeListener(updateBill);
        return readout(
            IKey.lang("tst.ball.gui.power", () -> new Object[] { rate.getStringValue() }),
            IKey.dynamic(display::getStringValue),
            0xFFFFC46A).tooltipDynamic(t -> {
                t.addLine(StatCollector.translateToLocalFormatted("tst.ball.gui.bill", total.getStringValue()));
                t.addLine(StatCollector.translateToLocalFormatted("tst.ball.gui.average", average.getStringValue()));
                if (!equivalent.getStringValue()
                    .isEmpty()) t.addLine(equivalent.getStringValue());
            })
                .tooltipAutoUpdate(true);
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

    private static ModularPanel settingsWindow(String name, String title, int color, int width, int height,
        UITexture background) {
        return new ModularPanel(name).size(width, height)
            .center()
            .backgroundOverlay(
                new Rectangle().color(0xFF101827)
                    .hollow(1))
            .child(
                background.asWidget()
                    .full()
                    .margin(5))
            .child(
                new TextWidget<>(IKey.lang(title)).color(color)
                    .pos(31, 11))
            .child(
                ButtonWidget.panelCloseButton()
                    .size(12, 12)
                    .top(9)
                    .right(8)
                    .padding(1)
                    .background(IDrawable.EMPTY)
                    .hoverBackground(IDrawable.EMPTY)
                    .hoverOverlay(GuiTextures.CROSS));
    }

    private ModularPanel routingPanel(PanelSyncManager manager) {
        // #tr tst.ball.gui.group
        // # Input
        // #zh_CN 输入组

        // #tr tst.ball.gui.route
        // # Processing mode
        // #zh_CN 加工模式

        // #tr tst.ball.gui.priority
        // # Priority
        // #zh_CN 优先级

        // #tr tst.ball.gui.allow_boost
        // # Boost
        // #zh_CN 允许激发

        // #tr tst.ball.gui.boost_chip_required
        // # Requires an upgrade chip
        // #zh_CN 需要安装升级芯片

        // #tr tst.ball.gui.unpainted
        // # Unpainted
        // #zh_CN 未染色

        // #tr tst.ball.gui.none
        // # None
        // #zh_CN 无

        // #tr tst.ball.gui.all_unlocked
        // # All unlocked
        // #zh_CN 全部已解锁模式

        // #tr tst.ball.gui.order
        // # None pauses new orders. Higher priorities run first.
        // #zh_CN 点击切换加工模式。选「无」暂停接单。数值越大越优先。
        IntSyncValue tier = new IntSyncValue(multiblock::getStructureTier);
        manager.syncValue("tier", tier);
        BooleanSyncValue chip = new BooleanSyncValue(multiblock::hasChip);
        manager.syncValue("chip", chip);
        IntSyncValue groups = new IntSyncValue(() -> BallInventory.inputGroupMask(multiblock));
        manager.syncValue("inputGroups", groups);
        ListWidget<IWidget, ?> rows = new ListWidget<>().pos(8, 44)
            .width(294)
            .crossAxisAlignment(Alignment.CrossAxis.START);
        rows.scrollDirection(new TerminalScroll(rows.getScrollArea()));
        // Keep handler IDs and saved rules tied to dye IDs even when a hatch is repainted or removed.
        for (int color = -1; color < 16; color++) rows.child(groupRow(manager, color, tier, chip));
        ModularPanel panel = settingsWindow("ballRouting", "tst.ball.gui.routing", ROUTING, 310, 96, ROUTING_BACKGROUND)
            .child(
                new TextWidget<>(IKey.lang("tst.ball.gui.group")).color(HEADER)
                    .pos(13, 30))
            .child(
                new TextWidget<>(IKey.lang("tst.ball.gui.route")).color(HEADER)
                    .pos(82, 30)
                    .width(126)
                    .textAlign(Alignment.Center))
            .child(
                new TextWidget<>(IKey.lang("tst.ball.gui.priority")).color(HEADER)
                    .pos(212, 30)
                    .width(44)
                    .textAlign(Alignment.Center))
            .child(
                new TextWidget<>(IKey.lang("tst.ball.gui.allow_boost")).color(HEADER)
                    .pos(258, 30)
                    .width(46)
                    .textAlign(Alignment.Center))
            .child(rows)
            .child(
                new TextWidget<>(IKey.lang("tst.ball.gui.order")).color(0xFF9CACBF)
                    .left(25)
                    .bottom(5)
                    .size(276, 22));
        Runnable updateGroups = () -> {
            int mask = groups.getIntValue();
            int height = 20 * Math.min(6, Integer.bitCount(mask));
            rows.height(height);
            panel.height(height + 76);
            int bit = 1;
            for (IWidget row : rows.getChildren()) {
                row.setEnabled((mask & bit) != 0);
                bit <<= 1;
            }
        };
        groups.setChangeListener(updateGroups);
        updateGroups.run();
        return panel;
    }

    private static ParentWidget<?> swatch(int color) {
        int fill = color < 0 ? 0xFFC8D0E3
            : 0xFF000000 | Dyes.get(color)
                .toInt();
        return new ParentWidget<>().size(12, 12)
            .background(new Rectangle().color(0xFF0C1421))
            .child(
                new Rectangle().color(fill)
                    .asWidget()
                    .pos(1, 1)
                    .size(10, 10))
            .child(
                new Rectangle().color(0x62FFFFFF)
                    .asWidget()
                    .pos(1, 1)
                    .size(10, 1))
            .child(
                new Rectangle().color(0x38FFFFFF)
                    .asWidget()
                    .pos(1, 2)
                    .size(1, 9))
            .child(
                new Rectangle().color(0x46000000)
                    .asWidget()
                    .pos(2, 10)
                    .size(9, 1))
            .child(
                new Rectangle().color(0x31000000)
                    .asWidget()
                    .pos(10, 2)
                    .size(1, 8))
            .childIf(
                color < 0,
                () -> new Rectangle().color(0xFF45495A)
                    .asWidget()
                    .pos(3, 5)
                    .size(6, 2));
    }

    private ParentWidget<?> groupRow(PanelSyncManager manager, int color, IntSyncValue tier, BooleanSyncValue chip) {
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
        ParentWidget<?> row = new ParentWidget<>().size(284, 20)
            .child(
                new Rectangle().color(0xFF0C1624)
                    .asWidget()
                    .bottom(0)
                    .size(284, 1))
            .child(swatch(color).pos(4, 4))
            .child(
                new TextWidget<>(
                    color < 0 ? IKey.lang("tst.ball.gui.unpainted")
                        : IKey.dynamic(
                            () -> Dyes.get(color)
                                .getLocalizedDyeName())).color(TEXT)
                                    .pos(21, 6))
            .child(
                new TextFieldWidget().value(priority)
                    .numbersInt(Integer.MIN_VALUE, Integer.MAX_VALUE)
                    .setTextAlignment(Alignment.Center)
                    .size(44, 14)
                    .pos(204, 3))
            .child(
                TSTCheckBox.create(ROUTING, boost, chip, IKey.lang("tst.ball.gui.boost_chip_required"))
                    .pos(266, 2));
        IntSyncValue mode = new IntSyncValue(
            () -> routing.get(color)
                .mode(),
            value -> {
                Rule rule = routing.get(color);
                multiblock.configureGroup(color, new Rule(value, rule.priority(), rule.allowBoost()));
            }).allowC2S();
        manager.syncValue("route" + color, mode);
        return row.child(
            new ButtonWidget<>().size(126, 16)
                .pos(74, 2)
                .onMousePressed(button -> {
                    if (button != 0 && button != 1) return false;
                    mode.setIntValue(BallRouting.nextMode(color, mode.getIntValue(), tier.getIntValue(), button == 1));
                    return true;
                })
                .overlay(IKey.dynamic(() -> routeName(color, mode.getIntValue(), tier.getIntValue()))));
    }

    private static String routeName(int color, int mode, int tier) {
        String key = switch (mode) {
            case BallRouting.ARC -> "tst.machine.BallLightning.mode.0";
            case BallRouting.FUSION -> "tst.machine.BallLightning.mode.2";
            case BallRouting.PLASMA -> "tst.machine.BallLightning.mode.3";
            case BallRouting.ALL -> "tst.ball.gui.all_unlocked";
            default -> "tst.ball.gui.none";
        };
        String name = StatCollector.translateToLocal(key);
        return BallRouting.selectable(color, mode, tier) ? name : EnumChatFormatting.RED + name;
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
        return settingsWindow("ballRender", "tst.ball.gui.layers", RENDERING, 248, 160, RENDER_BACKGROUND)
            .child(
                row(
                    "tst.ball.gui.master",
                    TSTCheckBox.create(RENDERING)
                        .value(master)).size(232, 22)
                            .pos(8, 26))
            .child(
                Flow.column()
                    .pos(8, 50)
                    .size(114, 100)
                    .child(layer(manager, Layer.INNER_RING, "tst.ball.gui.inner"))
                    .child(layer(manager, Layer.INNER_SPIN, "tst.ball.gui.inner_spin"))
                    .child(layer(manager, Layer.INNER_GLOW, "tst.ball.gui.inner_glow"))
                    .child(layer(manager, Layer.MEMBRANE, "tst.ball.gui.membrane"))
                    .child(layer(manager, Layer.CORE, "tst.ball.gui.core")))
            .child(
                Flow.column()
                    .pos(126, 50)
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
        return row(
            key,
            TSTCheckBox.create(RENDERING)
                .value(value)).width(114);
    }

    private ModularPanel settingsPanel(PanelSyncManager manager) {
        // #tr tst.ball.gui.chip_required
        // # Install a Ball Lightning Upgrade Chip to use excitation settings.
        // #zh_CN 安装球状闪电升级芯片后可配置强制激发.
        BooleanSyncValue wireless = new BooleanSyncValue(multiblock::isWireless);
        BooleanSyncValue chip = new BooleanSyncValue(multiblock::hasChip);
        manager.syncValue("wireless", wireless);
        manager.syncValue("chip", chip);

        ParentWidget<?> modeSettings = new ParentWidget<>().size(CONTENT_WIDTH, 60)
            .child(settingsForMode(manager, false).setEnabledIf(w -> chip.getBoolValue() && !wireless.getBoolValue()))
            .child(settingsForMode(manager, true).setEnabledIf(w -> chip.getBoolValue() && wireless.getBoolValue()))
            .child(
                new TextWidget<>(IKey.lang("tst.ball.gui.chip_required")).color(TEXT)
                    .size(CONTENT_WIDTH - 12, 36)
                    .pos(6, 12)
                    .setEnabledIf(w -> !chip.getBoolValue()));
        return settingsWindow("ballSettings", SETTINGS, EXCITATION, CONTENT_WIDTH + 16, 98, SETTINGS_BACKGROUND)
            .child(modeSettings.pos(8, 28));
    }

    private Flow settingsForMode(PanelSyncManager manager, boolean wireless) {
        // #tr tst.ball.gui.excite
        // # Forced excitation
        // #zh_CN 强制激发

        // #tr tst.ball.gui.field_limit
        // # Chamber limit (%)
        // #zh_CN 球仓占用上限 (%)

        // #tr tst.ball.gui.rate_input
        // # Multiplier
        // #zh_CN 工作倍率

        // #tr tst.ball.gui.rate_hint
        // # Minimum 0.125x. Enter 0 for no limit.
        // #zh_CN 最低 0.125 倍, 输入 0 表示不限.
        String prefix = wireless ? "wireless" : "wired";
        // Separate handler keys keep an in-flight edit bound to the selected supply mode.
        BooleanSyncValue excited = new BooleanSyncValue(
            () -> isMode(wireless) && multiblock.isExcited(),
            value -> { if (isMode(wireless)) multiblock.setExcited(value); }).allowC2S();
        IntSyncValue field = new IntSyncValue(
            () -> isMode(wireless) ? multiblock.getFieldPercent() : 100,
            value -> { if (isMode(wireless)) multiblock.setFieldPercent(value); }).allowC2S();
        DoubleSyncValue rate = new DoubleSyncValue(
            () -> isMode(wireless) ? multiblock.getRate() / (double) BallPower.NORMAL : 1,
            value -> {
                if (!isMode(wireless) || !Double.isFinite(value) || value < 0) return;
                long scaled = Math.max(BallPower.MIN_RATE, Math.round(value * BallPower.NORMAL));
                multiblock.setRate(value == 0 ? 0 : (int) Math.min(Integer.MAX_VALUE, scaled));
            }).allowC2S();
        manager.syncValue(prefix + "Excited", excited);
        manager.syncValue(prefix + "Field", field);
        manager.syncValue(prefix + "Rate", rate);

        return Flow.column()
            .size(CONTENT_WIDTH, 60)
            .child(
                row(
                    "tst.ball.gui.excite",
                    new ParentWidget<>().size(64, 16)
                        .child(
                            TSTCheckBox.create(EXCITATION)
                                .value(excited)
                                .center())))
            .child(
                row(
                    "tst.ball.gui.field_limit",
                    new TextFieldWidget().value(field)
                        .numbersInt(1, 200)
                        .setTextAlignment(Alignment.Center)
                        .size(64, 14)))
            .child(
                row(
                    "tst.ball.gui.rate_input",
                    new RateField(rate).setTextAlignment(Alignment.Center)
                        .size(64, 14)
                        .tooltipBuilder(t -> t.addLine(IKey.lang("tst.ball.gui.rate_hint")))));
    }

    static final class RateField extends TextFieldWidget {

        private final DoubleSyncValue rate;

        RateField(DoubleSyncValue rate) {
            this.rate = rate;
            value(rate);
            numbersDouble((text, parsed) -> validate(text, parsed, rate.getDoubleValue()));
        }

        static double validate(String text, double parsed, double previous) {
            // MUI2 also returns zero for empty or malformed expressions. Only an explicit 0 removes the cap.
            if ("0".equals(text.trim())) return 0;
            if (!Double.isFinite(parsed) || parsed <= 0) return previous;
            return Math.max(
                BallPower.MIN_RATE / (double) BallPower.NORMAL,
                Math.min(Integer.MAX_VALUE / (double) BallPower.NORMAL, parsed));
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void onFocus(ModularGuiContext context) {
            super.onFocus(context);
            if (rate.getDoubleValue() == 0) handler.markAll();
        }

        @Override
        @SideOnly(Side.CLIENT)
        protected void drawText(ModularGuiContext context, TextFieldTheme theme) {
            if (isFocused() || rate.getDoubleValue() != 0) {
                super.drawText(context, theme);
                return;
            }
            renderer.setColor(EXCITATION);
            renderer.draw(Collections.singletonList("∞"));
            getScrollArea().getScrollX()
                .setScrollSize(0);
        }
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
                new TextWidget<>(IKey.dynamic(() -> StatCollector.translateToLocal(key))).color(TEXT)
                    .left(6)
                    .verticalCenter())
            .child(
                control.right(6)
                    .verticalCenter());
    }
}
