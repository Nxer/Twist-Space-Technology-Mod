package com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.BottledChaosRecipes;

import static com.Nxer.TwistSpaceTechnology.common.recipeMap.recipeMapFrontends.TST_BottledChaosExpandedFrontend.usesExpandedLayout;
import static com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.BottledChaosRecipes.BottledChaosRecipeResources.Fruit;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

import com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology;
import com.Nxer.TwistSpaceTechnology.common.item.ItemBottledChaosCredential;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_BottledChaos;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.bottledChaos.BottledChaosRecipeMetadata;
import com.Nxer.TwistSpaceTechnology.common.recipeMap.GTCMRecipe;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.BottledChaosRecipes.BottledChaosRecipeResources.CredentialModel;
import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.BottledChaosRecipes.BottledChaosRecipeResources.CredentialRoutes;
import com.Nxer.TwistSpaceTechnology.util.rewrites.TST_ItemID;

import gregtech.api.enums.GTValues;
import gregtech.api.recipe.RecipeCategory;
import gregtech.api.util.GTUtility;

/** Display-only batches read from the same prepared routes used by machine execution. */
public final class BottledChaosFakeRecipes {

    public static void registerRecipes() {
        GTCMRecipe.BottledChaosRecipes.getBackend()
            .clearRecipes();
        var displays = BottledChaosRecipeProcessor.displayRecipes();
        int registered = 0;
        for (var display : displays) {
            try {
                var plan = display.plan();
                ItemStack[][] inputGroups = display.inputAlternatives();
                var recipeMap = GTCMRecipe.BottledChaosRecipes;
                var ui = recipeMap.getFrontend()
                    .getUIProperties();
                if (display.itemInputs()
                    .size() > ui.maxItemInputs
                    || display.fluidInputs()
                        .size() > ui.maxFluidInputs
                    || plan.itemOutputs()
                        .size() > ui.maxItemOutputs
                    || plan.fluidOutputs()
                        .size() > ui.maxFluidOutputs) {
                    throw new IllegalArgumentException("display batch exceeds NEI slot capacity");
                }
                ItemStack[] itemInputs = new ItemStack[display.itemInputs()
                    .size()];
                Object[] alternativeInputs = null;
                for (int i = 0; i < itemInputs.length; i++) {
                    var input = display.itemInputs()
                        .get(i);
                    itemInputs[i] = GTUtility.copyAmountUnsafe(displayAmount(input.stackSize()), input.itemStack());
                    if (Fruit.equalItemStack(input.itemStack())) {
                        if (alternativeInputs == null) alternativeInputs = new Object[itemInputs.length];
                        alternativeInputs[i] = new Object[] { "listAllfruit", itemInputs[i].stackSize };
                    }
                    if (inputGroups != null && input.stackSize() > 0) for (ItemStack[] candidates : inputGroups) {
                        if (!TST_ItemID.create(candidates[0])
                            .equalItemStack(input.itemStack())) continue;
                        if (input.stackSize() > Integer.MAX_VALUE) continue;
                        if (input.stackSize() % candidates[0].stackSize != 0)
                            throw new IllegalArgumentException("fractional display input alternative");
                        ItemStack[] scaled = new ItemStack[candidates.length];
                        for (int j = 0; j < candidates.length; j++) {
                            long amount = Math
                                .multiplyExact(input.stackSize() / candidates[0].stackSize, candidates[j].stackSize);
                            if (amount > Integer.MAX_VALUE) {
                                scaled = null;
                                break;
                            }
                            scaled[j] = GTUtility.copyAmountUnsafe((int) amount, candidates[j]);
                        }
                        if (scaled == null) continue;
                        if (alternativeInputs == null) alternativeInputs = new Object[itemInputs.length];
                        alternativeInputs[i] = scaled;
                        break;
                    }
                }
                if (alternativeInputs != null) for (int i = 0; i < itemInputs.length; i++) {
                    if (alternativeInputs[i] == null) alternativeInputs[i] = itemInputs[i];
                }
                FluidStack[] fluidInputs = new FluidStack[display.fluidInputs()
                    .size()];
                for (int i = 0; i < fluidInputs.length; i++) {
                    var input = display.fluidInputs()
                        .get(i);
                    fluidInputs[i] = GTUtility.copyAmount(displayAmount(input.amount()), input.fluidStack());
                }
                ItemStack[] itemOutputs = new ItemStack[plan.itemOutputs()
                    .size()];
                for (int i = 0; i < itemOutputs.length; i++) {
                    var output = plan.itemOutputs()
                        .get(i);
                    itemOutputs[i] = GTUtility.copyAmountUnsafe(displayAmount(output.stackSize()), output.itemStack());
                }
                FluidStack[] fluidOutputs = new FluidStack[plan.fluidOutputs()
                    .size()];
                for (int i = 0; i < fluidOutputs.length; i++) {
                    var output = plan.fluidOutputs()
                        .get(i);
                    fluidOutputs[i] = GTUtility.copyAmount(displayAmount(output.amount()), output.fluidStack());
                }
                if (!Double.isFinite(plan.durationTicks()) || plan.durationTicks() <= 0) {
                    throw new IllegalArgumentException("invalid display batch duration");
                }
                var route = CredentialRoutes.get(display.tagIndex());
                if (route == null) throw new IllegalStateException("missing credential route " + display.tagIndex());
                long routeMask = display.requiredTagMask();
                int requiredWeight = ItemBottledChaosCredential.getRequiredWeight(routeMask);
                ItemStack credential = null;
                for (int meta = 0; meta <= ItemBottledChaosCredential.MAX_META; meta++) {
                    credential = ItemBottledChaosCredential.createCredential(meta, routeMask, requiredWeight);
                    if (credential != null) break;
                }
                if (credential == null)
                    throw new IllegalStateException("no credential frame can hold route " + display.tagIndex());
                var recipeBuilder = GTValues.RA.stdBuilder();
                recipeBuilder.recipeCategory(categoryForRoute(display));
                if (alternativeInputs == null) recipeBuilder.itemInputsUnsafe(itemInputs);
                else recipeBuilder.itemInputs(alternativeInputs);
                registered += recipeBuilder.fluidInputs(fluidInputs)
                    .itemOutputs(itemOutputs)
                    .fluidOutputs(fluidOutputs)
                    .special(credential)
                    .metadata(BottledChaosRecipeMetadata.DISPLAY_BATCH, display)
                    .duration((int) Math.min(Integer.MAX_VALUE, Math.ceil(plan.durationTicks())))
                    .eut(display.baseEUt())
                    .fake()
                    .ignoreCollision()
                    .addTo(recipeMap)
                    .size();
            } catch (RuntimeException exception) {
                TwistSpaceTechnology.LOG.error(
                    "Could not register Bottled Chaos NEI sample for route " + display.tagIndex() + '.',
                    exception);
            }
        }
        TwistSpaceTechnology.LOG.info("Registered {} Bottled Chaos NEI route examples.", registered);
    }

    public static void registerCredentialRecipes() {
        GTCMRecipe.BottledChaosCredentialRecipes.getBackend()
            .clearRecipes();
        int registered = 0;
        // The NEI merge and split examples use titanium and tungsten because each fits in a capacity-1 frame.
        long titanium = 1L << CredentialModel.indexForTag("titanium");
        long tungsten = 1L << CredentialModel.indexForTag("tungsten");
        try {
            ItemStack frame = ItemBottledChaosCredential.createEmptyFrame(1);
            ItemStack first = ItemBottledChaosCredential.createDisplayCredential(0, titanium);
            ItemStack second = ItemBottledChaosCredential.createDisplayCredential(0, tungsten);
            ItemStack result = ItemBottledChaosCredential.createDisplayCredential(1, titanium | tungsten);
            if (frame == null || first == null || second == null || result == null)
                throw new IllegalStateException("missing credential succession sample");
            registered += GTValues.RA.stdBuilder()
                .itemInputsUnsafe(frame, first, second)
                .itemOutputs(result)
                .duration(1)
                .eut(0)
                .fake()
                .ignoreCollision()
                .addTo(GTCMRecipe.BottledChaosCredentialRecipes)
                .size();
        } catch (RuntimeException exception) {
            TwistSpaceTechnology.LOG.error("Could not register Bottled Chaos credential succession sample.", exception);
        }

        try {
            ItemStack frame = ItemBottledChaosCredential.createEmptyFrame(0);
            ItemStack source = ItemBottledChaosCredential.createDisplayCredential(1, titanium | tungsten);
            ItemStack remainder = ItemBottledChaosCredential.createDisplayCredential(1, tungsten);
            ItemStack transferred = ItemBottledChaosCredential.createDisplayCredential(0, titanium);
            if (frame == null || source == null || remainder == null || transferred == null)
                throw new IllegalStateException("missing credential splitting sample");
            registered += GTValues.RA.stdBuilder()
                .itemInputsUnsafe(frame, source)
                .itemOutputs(remainder, transferred)
                .duration(1)
                .eut(0)
                .fake()
                .ignoreCollision()
                .addTo(GTCMRecipe.BottledChaosCredentialRecipes)
                .size();
        } catch (RuntimeException exception) {
            TwistSpaceTechnology.LOG.error("Could not register Bottled Chaos credential splitting sample.", exception);
        }

        for (var injection : BottledChaosCredentialRecipes.recipes()) {
            int index = injection.tagIndex();
            int weight = ItemBottledChaosCredential.getRequiredWeight(1L << index);
            int meta = 0;
            while (meta <= ItemBottledChaosCredential.MAX_META && (1L << (2 * meta)) < weight) meta++;
            var ingredients = injection.ingredients();
            ItemStack[] materials = ingredients.mInputs;
            Object[] inputs = new Object[materials.length + 1];
            inputs[0] = ItemBottledChaosCredential.createEmptyFrame(meta);
            for (int slot = 0; slot < materials.length; slot++) {
                int oreId = ingredients.mOreDictIds[slot];
                inputs[slot + 1] = oreId >= 0
                    ? new Object[] { OreDictionary.getOreName(oreId), materials[slot].stackSize }
                    : materials[slot].copy();
            }
            var display = GTValues.RA.stdBuilder()
                .itemInputs(inputs)
                .itemOutputs(ItemBottledChaosCredential.createCredential(meta, 1L << index, weight))
                .nbtSensitive()
                .duration(1)
                .eut(0)
                .fake()
                .buildWithAlt()
                .orElseThrow(() -> new IllegalStateException("Invalid credential injection display for " + index));
            GTCMRecipe.BottledChaosCredentialRecipes.add(display);
            registered++;
        }

        if (MM_BottledChaos.settings().easySkip) for (int index : CredentialModel.displayOrder()) {
            try {
                var route = CredentialRoutes.get(index);
                if (route == null) throw new IllegalStateException("missing credential route " + index);
                int requiredWeight = ItemBottledChaosCredential.getRequiredWeight(route.mask());
                int meta = 0;
                while (meta <= ItemBottledChaosCredential.MAX_META && (1L << (2 * meta)) < requiredWeight) meta++;
                ItemStack frame = ItemBottledChaosCredential.createEmptyFrame(meta);
                ItemStack marker = route.rootStartStack();
                ItemStack result = ItemBottledChaosCredential.createCredential(meta, route.mask(), requiredWeight);
                if (frame == null || marker == null || result == null)
                    throw new IllegalStateException("missing credential injection sample for route " + index);
                registered += GTValues.RA.stdBuilder()
                    .itemInputsUnsafe(frame, marker)
                    .itemOutputs(result)
                    .duration(1)
                    .eut(0)
                    .fake()
                    .ignoreCollision()
                    .addTo(GTCMRecipe.BottledChaosCredentialRecipes)
                    .size();
            } catch (RuntimeException exception) {
                TwistSpaceTechnology.LOG.error(
                    "Could not register Bottled Chaos credential injection sample for route " + index + '.',
                    exception);
            }
        }
        TwistSpaceTechnology.LOG.info("Registered {} Bottled Chaos credential NEI examples.", registered);
    }

    /** Dedicated family tabs use the stable registered tags, including families with a single recipe. */
    private static RecipeCategory categoryForRoute(BottledChaosRecipeProcessor.DisplayRecipe display) {
        int tagIndex = display.tagIndex();
        BottledChaosRecipePage page = CredentialModel.displayPage(tagIndex);
        if (!page.keepExpanded() && usesExpandedLayout(
            display.itemInputs()
                .size(),
            display.plan()
                .itemOutputs()
                .size(),
            display.fluidInputs()
                .size(),
            display.plan()
                .fluidOutputs()
                .size()))
            return BottledChaosRecipePage.DEFAULT.category();
        if ("honeycomb".equals(CredentialModel.tag(tagIndex)))
            tagIndex = CredentialModel.ownerTagIndex(display.requiredTagMask());
        return CredentialModel.displayPage(tagIndex)
            .category();
    }

    private static int displayAmount(long amount) {
        // The frontend reads exact long quantities from DISPLAY_BATCH for oversized stacks.
        return amount > Integer.MAX_VALUE ? 1 : Math.toIntExact(amount);
    }
}
