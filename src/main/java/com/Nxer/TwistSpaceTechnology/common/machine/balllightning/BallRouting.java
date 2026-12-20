package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import java.util.Arrays;

import net.minecraft.nbt.NBTTagCompound;

import com.github.bsideup.jabel.Desugar;

/** GT uses -1 for unpainted inputs and 0..15 for dyes. Keep the legacy machine mode IDs intact. */
public final class BallRouting {

    public static final int JOINT = 4;
    private static final Rule DEFAULT = new Rule(0, 0, true);
    private final Rule[] groups = new Rule[17];

    @Desugar
    public record Rule(int mode, int priority, boolean allowBoost) {}

    public BallRouting() {
        Arrays.fill(groups, DEFAULT);
    }

    public Rule get(int color) {
        return groups[color + 1];
    }

    public void set(int color, Rule rule) {
        if (color < -1 || color > 15 || !unlocked(rule.mode(), 3)) return;
        groups[color + 1] = color == -1 ? new Rule(0, rule.priority(), rule.allowBoost()) : rule;
    }

    public static boolean unlocked(int mode, int tier) {
        return mode == 0 || mode == 2 && tier >= 2 || mode == 3 && tier >= 3;
    }

    public static int nextMode(int current, int tier, boolean reverse) {
        if (tier < 2 || !unlocked(current, tier)) return 0;
        if (reverse) return current == 0 ? tier : current == 3 ? 2 : 0;
        return current == 0 ? 2 : current < tier ? 3 : 0;
    }

    boolean matches(int color, int selected, int tier, int mode) {
        if (!unlocked(mode, tier)) return false;
        if (selected != JOINT) return mode == selected;
        return color == -1 || get(color).mode() == mode;
    }

    public NBTTagCompound save() {
        NBTTagCompound data = new NBTTagCompound();
        for (int i = 0; i < groups.length; i++) {
            Rule rule = groups[i];
            if (!DEFAULT.equals(rule)) {
                data.setIntArray(
                    Integer.toString(i),
                    new int[] { rule.mode(), rule.priority(), rule.allowBoost() ? 1 : 0 });
            }
        }
        return data;
    }

    public void load(NBTTagCompound data) {
        Arrays.fill(groups, DEFAULT);
        for (int i = 0; i < groups.length; i++) {
            int[] values = data.getIntArray(Integer.toString(i));
            if (values.length == 3) set(i - 1, new Rule(values[0], values[1], values[2] != 0));
        }
    }
}
