package com.Nxer.TwistSpaceTechnology.common.api;

import static gregtech.api.util.GTUtility.copyAmount;

import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;

import gregtech.api.enums.Mods;
import gregtech.api.util.GTModHandler;

public final class ModItemHandler {

    public static final class ModItem {

        /** Preserve the requested stack size and display name when an optional ingredient is missing. */
        public static ItemStack getModItem(Mods mod, String itemName, int amount, int meta, String fallbackName) {
            ItemStack stack = mod.isModLoaded() ? GTModHandler.getModItem(mod.ID, itemName, amount, meta) : null;
            return stack != null ? stack : createFallbackItem(mod.ID, fallbackName, amount);
        }

        public static ItemStack createFallbackItem(String modID, String name, int count) {
            ItemStack stack = GTCMItemList.TestItem0.get(count);
            String stackName = EnumChatFormatting.WHITE + modID + " : " + name;
            stack.setStackDisplayName(EnumChatFormatting.RESET + stackName);
            return stack;
        }

        public static ItemStack getModItem(String modID, String itemName, int amount, int meta, ItemStack replace) {
            ItemStack r = GTModHandler.getModItem(modID, itemName, amount, meta);
            if (r == null) {
                if (replace != null) {
                    r = replace;
                } else {
                    r = createFallbackItem(modID, itemName + ":" + meta, 1);
                }
            }
            return r;
        }

        public static ItemStack getModItem(String modID, ItemStack item, String itemName, int amount) {
            return item != null ? copyAmount(amount, item) : createFallbackItem(modID, itemName, amount);
        }

        public static ItemStack getModItem(String modID, String itemName, int amount, int meta) {
            ItemStack r = GTModHandler.getModItem(modID, itemName, amount, meta);
            if (r == null) {
                r = createFallbackItem(modID, itemName + " : " + meta + " | ", 1);
            }
            return r;
        }

        public static ItemStack getModItem(String modID, String itemName, int amount) {
            return getModItem(modID, itemName, amount, 0);
        }

        public static ItemStack getModItem(String modID, String itemName, int amount, ItemStack replace) {
            return getModItem(modID, itemName, amount, 0, replace);
        }

        public static ItemStack getModItem(String modID, String itemName) {
            return getModItem(modID, itemName, 1);
        }

    }
}
