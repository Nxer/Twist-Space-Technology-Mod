package com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.MiracleTopRecipe;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Which generated recipes take the Completion Upgrade, as told apart by their first output: a recipe does when that
 * output is one of the configured targets. The reading of the config entries is kept apart from GregTech, so that it
 * can be held to what it should do without the game.
 */
public final class CompletionUpgradeTargets {

    private CompletionUpgradeTargets() {}

    /** An item as a config entry names it: the mod it comes from, its registered name, its meta. */
    public static final class ItemRef {

        private final String mod;
        private final String name;
        private final int meta;

        public ItemRef(String mod, String name, int meta) {
            this.mod = mod;
            this.name = name;
            this.meta = meta;
        }

        public String mod() {
            return mod;
        }

        public String name() {
            return name;
        }

        public int meta() {
            return meta;
        }

        /** As its config entry writes it; a meta of 0 is left out like the config may leave it out. */
        public String entry() {
            return mod + ":" + name + (meta == 0 ? "" : ":" + meta);
        }

        /** Whether both name the same item, whatever their metas. */
        public boolean sameItem(ItemRef other) {
            return other != null && mod.equals(other.mod) && name.equals(other.name);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof ItemRef that)) return false;
            return meta == that.meta && mod.equals(that.mod) && name.equals(that.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(mod, name, meta);
        }

        @Override
        public String toString() {
            return "ItemRef[mod=" + mod + ", name=" + name + ", meta=" + meta + "]";
        }
    }

    /**
     * One config entry, as {@code modid:registeredName} or {@code modid:registeredName:meta}; a meta left out is 0.
     * Null when the entry is not written that way, names a meta that does not fit an int, or has a second colon
     * anywhere but before the meta.
     */
    public static ItemRef parse(String entry) {
        if (entry == null) return null;
        String text = entry.trim();
        int colon = text.indexOf(':');
        if (colon <= 0 || colon == text.length() - 1) return null;
        String mod = text.substring(0, colon);
        String rest = text.substring(colon + 1);

        int meta = 0;
        int last = rest.lastIndexOf(':');
        if (last >= 0) {
            String metaText = rest.substring(last + 1);
            if (metaText.isEmpty() || !isAsciiDigits(metaText)) return null;
            try {
                meta = Integer.parseInt(metaText);
            } catch (NumberFormatException notAnInt) {
                return null;
            }
            rest = rest.substring(0, last);
            if (rest.isEmpty() || rest.indexOf(':') >= 0) return null;
        }
        return new ItemRef(mod, rest, meta);
    }

    /**
     * The index of the first target a recipe with this first output takes, or -1 when it takes none. A recipe
     * without a first output takes none.
     */
    public static int indexOfTarget(ItemRef[] targets, ItemRef firstOutput) {
        if (firstOutput == null) return -1;
        for (int i = 0; i < targets.length; i++) {
            if (targets[i] != null && targets[i].equals(firstOutput)) return i;
        }
        return -1;
    }

    /** Whether a recipe whose first output is this takes the Completion Upgrade. A recipe without one does not. */
    public static boolean isRequired(ItemRef[] targets, ItemRef firstOutput) {
        return indexOfTarget(targets, firstOutput) >= 0;
    }

    /**
     * What the generated recipes say about a target that none of them has as its first output: no recipe outputs it,
     * they output it with another meta, or they output it after another item. Each inner list is one recipe's outputs
     * in order; null stands for an output that has no name.
     */
    public static List<String> whyUnmatched(ItemRef target, List<List<ItemRef>> outputsOfRecipes) {
        boolean seen = false;
        Set<Integer> otherMetas = new LinkedHashSet<>();
        List<String> firstOutputsOfTheOthers = new ArrayList<>();
        for (List<ItemRef> outputs : outputsOfRecipes) {
            for (int position = 0; position < outputs.size(); position++) {
                ItemRef output = outputs.get(position);
                if (output == null || !output.sameItem(target)) continue;
                seen = true;
                if (output.meta() != target.meta()) {
                    otherMetas.add(output.meta());
                } else if (position > 0) {
                    ItemRef first = outputs.get(0);
                    String entry = first == null ? "(no item)" : first.entry();
                    if (!firstOutputsOfTheOthers.contains(entry)) firstOutputsOfTheOthers.add(entry);
                }
            }
        }

        List<String> notes = new ArrayList<>();
        if (!seen) notes.add("No generated recipe outputs it.");
        if (!otherMetas.isEmpty()) {
            notes.add(
                "Generated recipes output it with another meta, " + otherMetas
                    + ": the meta of this entry may be wrong.");
        }
        if (!firstOutputsOfTheOthers.isEmpty()) {
            notes.add(
                "Other generated recipes output it after another item, their first outputs: "
                    + firstOutputsOfTheOthers);
        }
        return notes;
    }

    private static boolean isAsciiDigits(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }
}
