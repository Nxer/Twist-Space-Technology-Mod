package com.Nxer.TwistSpaceTechnology.system.Thaumcraft;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology;
import com.google.common.collect.ImmutableMap;

import gregtech.api.recipe.RecipeMetadataKey;
import gregtech.api.recipe.metadata.SimpleRecipeMetadataKey;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTUtility;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.crafting.CrucibleRecipe;
import thaumcraft.api.crafting.InfusionRecipe;
import thaumcraft.common.config.ConfigItems;

public class TCRecipeTools {

    public static final RecipeMetadataKey<CrucibleCraftingRecipe> CRUCIBLE_RECIPE = SimpleRecipeMetadataKey
        .create(CrucibleCraftingRecipe.class, "tst_crucible_recipe");

    public static ArrayList<InfusionCraftingRecipe> ICR = new ArrayList<>();// InfusionCraftingRecipeList

    public static HashMap<String, ArrayList<CrucibleCraftingRecipe>> CCR = new HashMap<>();// CrucibleCraftingRecipeMap

    public static final ItemStack voidSeed = new ItemStack(ConfigItems.itemResource, 1, 17);

    @SuppressWarnings("ConstantConditions")
    public static String toStringWithoutStackSize(ItemStack itemStack) {
        return Item.itemRegistry.getNameForObject(itemStack.getItem()) + "@" + itemStack.getItemDamage();
    }

    public TCRecipeTools() {}

    public static void getInfusionCraftingRecipe() {
        for (Object r : ThaumcraftApi.getCraftingRecipes()) {
            if (!(r instanceof InfusionRecipe recipe)) {
                continue;
            }

            if (!(recipe.getRecipeOutput() instanceof ItemStack output) || output.getItem() == null) continue;
            ItemStack input = recipe.getRecipeInput();
            if (input == null) continue;
            AspectList aspects = recipe.getAspects();
            if (aspects == null) continue;
            ICR.add(new InfusionCraftingRecipe(input, output, recipe.getComponents(), aspects, recipe.getResearch()));
        }
    }

    public static void getCrucibleCraftingRecipe() {
        CCR.clear();
        for (var o : ThaumcraftApi.getCraftingRecipes()) {
            if (!(o instanceof CrucibleRecipe o1)) continue;
            if (GTUtility.isStackValid(o1.getRecipeOutput())) {
                ItemStack input;
                Object cat = o1.catalyst;
                if (cat instanceof ArrayList<?>catalyst1) {
                    if (o1.getRecipeOutput()
                        .isItemEqual(voidSeed)) {// fix void seed problem
                        for (var eachItemStack : catalyst1) {
                            if (eachItemStack instanceof ItemStack) {
                                CrucibleCraftingRecipe p = new CrucibleCraftingRecipe(
                                    eachItemStack,
                                    voidSeed,
                                    o1.aspects,
                                    o1.key);
                                String inputKey = toStringWithoutStackSize((ItemStack) eachItemStack);
                                CCR.computeIfAbsent(inputKey, K -> new ArrayList<>())
                                    .add(0, p);
                            } else {
                                TwistSpaceTechnology.LOG.info("error to change Object to ItemStack in IAT");
                            }
                        }
                        continue;
                    } else {
                        input = GTOreDictUnificator.get(false, (ItemStack) catalyst1.get(0), true);
                    }
                } else if (cat instanceof ItemStack itemStack) {
                    input = GTUtility.copyAmountUnsafe(1, itemStack);
                } else continue;
                String inputKey;
                if (input != null && input.getItem() != null) {
                    inputKey = toStringWithoutStackSize(input);
                } else {
                    TwistSpaceTechnology.LOG.info("input is null when getting CrucibleCraftingRecipe");
                    continue;
                }
                CrucibleCraftingRecipe p = new CrucibleCraftingRecipe(
                    input,
                    o1.getRecipeOutput()
                        .copy(),
                    o1.aspects,
                    o1.key);
                CCR.computeIfAbsent(inputKey, K -> new ArrayList<>())
                    .add(p);
            }
        }
    }

    public static class InfusionCraftingRecipe {

        private final ItemStack InputItem;
        private final ItemStack OutputItem;
        private final Map<Aspect, Integer> aspectCosts;
        private final String Research;
        private final ItemStack[] Components;

        public InfusionCraftingRecipe(ItemStack InputItem, Object OutputItem, ItemStack[] Components,
            AspectList inputAspects, String research) {
            this.InputItem = InputItem;
            this.OutputItem = (ItemStack) OutputItem;
            this.Research = research;
            this.Components = Components;

            // Thaumcraft shares its mutable aspect list. Snapshot positive costs once when importing the recipe.
            ImmutableMap.Builder<Aspect, Integer> costs = ImmutableMap.builder();
            for (Aspect aspect : inputAspects.getAspects()) {
                if (aspect == null) continue;
                int amount = inputAspects.getAmount(aspect);
                if (amount > 0) costs.put(aspect, amount);
            }
            this.aspectCosts = costs.build();
        }

        public ItemStack[] getComponents() {
            return Components;
        }

        public ItemStack[] getInputItem() {
            ItemStack[] Input = new ItemStack[Components.length + 1];
            Input[0] = InputItem;
            int index = 1;
            for (ItemStack itemStack : Components) {
                Input[index] = itemStack;
                index++;
            }
            return Input;
        }

        public ItemStack getOutput() {
            return OutputItem;
        }

        public Map<Aspect, Integer> getAspectCosts() {
            return aspectCosts;
        }

        public AspectList getInputAspects() {
            AspectList aspects = new AspectList();
            aspectCosts.forEach(aspects::add);
            return aspects;
        }

        public String getResearch() {
            return Research;
        }

        public int getAspectAmount(Aspect aspect) {
            return aspectCosts.getOrDefault(aspect, 0);
        }

        public int getAspectAmount() {
            int total = 0;
            for (int amount : aspectCosts.values()) {
                total += amount;
            }
            return total;
        }

    }

    @SuppressWarnings("unused")
    public static class CrucibleCraftingRecipe {

        private final Object InputItem;
        private final ItemStack OutputItem;
        private final AspectList InputAspects;
        private final String Research;

        public CrucibleCraftingRecipe(Object inputItem, ItemStack outputItem, AspectList inputAspects,
            String research) {
            InputItem = inputItem;
            OutputItem = outputItem;
            InputAspects = inputAspects;
            Research = research;
        }

        public Object getInputItem() {
            return InputItem;
        }

        public ItemStack getOutputItem() {
            return OutputItem;
        }

        public AspectList getInputAspects() {
            return InputAspects;
        }

        public String getResearch() {
            return Research;
        }

        public int getAspectAmount(Aspect aspect) {
            return this.InputAspects.getAmount(aspect);
        }

        public int getAspectAmount() {
            int i = 0;
            for (Aspect aspect : this.InputAspects.getAspects()) {
                i += this.InputAspects.getAmount(aspect);
            }
            return i;
        }
    }
}
