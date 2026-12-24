package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import java.util.Arrays;

import net.minecraft.nbt.NBTTagCompound;

import com.github.bsideup.jabel.Desugar;

/** Group zero in storage is unpainted (GT color -1). Recipe modes 1..3 follow the structure tiers. */
public final class BallRouting {

    public static final int NONE = 0;
    public static final int ARC = 1;
    public static final int FUSION = 2;
    public static final int PLASMA = 3;
    public static final int ALL = 4;
    private static final Rule DEFAULT = new Rule(NONE, 0, true);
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
        if (color < -1 || color > 15 || !selectable(color, rule.mode(), 3)) return;
        groups[color + 1] = rule;
    }

    public static boolean selectable(int color, int mode, int tier) {
        if (mode == NONE) return true;
        if (mode == ALL) return color == -1 && tier > 0;
        return mode >= ARC && mode <= PLASMA && mode <= tier;
    }

    public static int nextMode(int color, int current, int tier, boolean reverse) {
        if (!selectable(color, current, tier)) return NONE;
        do {
            current = Math.floorMod(current + (reverse ? -1 : 1), ALL + 1);
        } while (!selectable(color, current, tier));
        return current;
    }

    boolean active(int color, int tier) {
        int mode = get(color).mode();
        return mode != NONE && selectable(color, mode, tier);
    }

    boolean hasActiveGroup(int tier) {
        for (int color = -1; color <= 15; color++) {
            if (active(color, tier)) return true;
        }
        return false;
    }

    boolean matches(int color, int tier, int recipeMode) {
        int mode = get(color).mode();
        return recipeMode >= ARC && recipeMode <= PLASMA && recipeMode <= tier && (mode == ALL || mode == recipeMode);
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
