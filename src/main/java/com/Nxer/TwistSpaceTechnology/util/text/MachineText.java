package com.Nxer.TwistSpaceTechnology.util.text;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.StringJoiner;
import java.util.regex.Pattern;

import com.Nxer.TwistSpaceTechnology.config.machine.MachineDefaults.Mode;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;

/** Expand the same relative keys as #tr without caching translated text. */
public final class MachineText {

    private static final Pattern NUMBERED_TOOLTIP = Pattern.compile("(info|structure)[.][0-9]+");

    private final String id;

    public MachineText(String id) {
        this.id = id;
    }

    public String registrationName() {
        return "Name" + id;
    }

    public static String key(String id, String suffix) {
        if (suffix.startsWith(".")) return "tst.machine." + id + suffix;
        if (NUMBERED_TOOLTIP.matcher(suffix)
            .matches()) return "tst.machine." + id + ".tooltip." + suffix;
        if (suffix.equals("name") || suffix.startsWith("tooltip.")
            || suffix.startsWith("mode.")
            || suffix.startsWith("tier.")
            || suffix.startsWith("message.")
            || suffix.startsWith("waila.")
            || suffix.startsWith("result.")
            || suffix.startsWith("gui.")
            || suffix.startsWith("info.")
            || suffix.startsWith("structure.")) {
            return "tst.machine." + id + "." + suffix;
        }
        return suffix;
    }

    public String key(String suffix) {
        return key(id, suffix);
    }

    public String tr(String suffix) {
        return TSTUtils.tr(key(suffix));
    }

    public String tr(String suffix, Object... values) {
        // Unformatted lines can contain literal percentages such as "10%".
        return values.length == 0 ? tr(suffix) : TSTUtils.tr(key(suffix), values);
    }

    public TSTMultiblockTooltipBuilder tooltip() {
        return new TSTMultiblockTooltipBuilder(this);
    }

    public static String percent(float multiplier) {
        return percent(new BigDecimal(Float.toString(multiplier)));
    }

    public static String percent(double multiplier) {
        return percent(BigDecimal.valueOf(multiplier));
    }

    public static String durationReduction(float speedMultiplier) {
        return percent(BigDecimal.ONE.subtract(new BigDecimal(Float.toString(1f / speedMultiplier))));
    }

    private static String percent(BigDecimal multiplier) {
        return multiplier.movePointRight(2)
            .stripTrailingZeros()
            .toPlainString() + "%";
    }

    public String tierName(String tier) {
        return tr("tier." + tier.toLowerCase(Locale.ROOT) + ".name");
    }

    public String tierName(int tier) {
        return tierName(Integer.toString(tier));
    }

    public String modeName(int mode) {
        return tr("mode." + mode);
    }

    /** Modes are supplied in the same order as mode.0, mode.1, etc. */
    public String speed(Mode... modes) {
        if (modes.length == 0) throw new IllegalArgumentException("At least one mode is required");
        for (Mode mode : modes) {
            if (mode.speedMultiplier != modes[0].speedMultiplier) {
                StringJoiner speeds = new StringJoiner(" / ");
                for (int i = 0; i < modes.length; i++) {
                    speeds.add(modes[i].speedPercent() + " (" + modeName(i) + ")");
                }
                return speeds.toString();
            }
        }
        return modes[0].speedPercent();
    }

    public String info(int line, Object... values) {
        return tr("info." + lineNumber(line), values);
    }

    public String structure(int line, Object... values) {
        return tr("structure." + lineNumber(line), values);
    }

    private static String lineNumber(int line) {
        if (line < 1) throw new IllegalArgumentException("Tooltip line numbers start at 1");
        return line < 10 ? "0" + line : Integer.toString(line);
    }
}
