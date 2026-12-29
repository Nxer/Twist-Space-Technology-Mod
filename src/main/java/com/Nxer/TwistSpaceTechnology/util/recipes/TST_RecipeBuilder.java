package com.Nxer.TwistSpaceTechnology.util.recipes;

import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import gregtech.api.enums.GTValues;
import gregtech.api.recipe.RecipeCategory;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMetadataKey;
import gregtech.api.recipe.metadata.IRecipeMetadataStorage;
import gregtech.api.recipe.metadata.RecipeMetadataStorage;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTRecipeBuilder;

public class TST_RecipeBuilder {

    public static TST_RecipeBuilder builder() {
        return new TST_RecipeBuilder();
    }

    private ItemStack[] inputItems = new ItemStack[0];
    private ItemStack[] outputItems = new ItemStack[0];
    private FluidStack[] inputFluids = new FluidStack[0];
    private FluidStack[] outputFluids = new FluidStack[0];
    private int[] outputChance;
    private int eut = 0;
    private int duration = 0;
    private int specialValue = 0;
    @Nullable
    private RecipeCategory recipeCategory;
    @Nullable
    protected IRecipeMetadataStorage metadataStorage;

    public TST_RecipeBuilder() {}

    public TST_RecipeBuilder itemInputs(ItemStack... inputItems) {
        if (inputItems != null && inputItems.length > 0) {
            this.inputItems = inputItems;
        }
        return this;
    }

    public TST_RecipeBuilder itemOutputs(ItemStack... outputItems) {
        if (outputItems != null && outputItems.length > 0) {
            this.outputItems = outputItems;
        }
        return this;
    }

    public TST_RecipeBuilder fluidInputs(FluidStack... inputFluids) {
        if (inputFluids != null && inputFluids.length > 0) {
            this.inputFluids = inputFluids;
        }
        return this;
    }

    public TST_RecipeBuilder fluidOutputs(FluidStack... outputFluids) {
        if (outputFluids != null && outputFluids.length > 0) {
            this.outputFluids = outputFluids;
        }
        return this;
    }

    public TST_RecipeBuilder outputChances(int... outputChance) {
        this.outputChance = outputChance;
        return this;
    }

    public TST_RecipeBuilder eut(int eut) {
        this.eut = eut;
        return this;
    }

    public TST_RecipeBuilder eut(long eut) {
        this.eut = (int) eut;
        return this;
    }

    public TST_RecipeBuilder duration(int duration) {
        this.duration = duration;
        return this;
    }

    public TST_RecipeBuilder specialValue(int specialValue) {
        this.specialValue = specialValue;
        return this;
    }

    public TST_RecipeBuilder recipeCategory(@Nullable RecipeCategory recipeCategory) {
        this.recipeCategory = recipeCategory;
        return this;
    }

    /** Puts a piece of metadata on the recipe. A recipe with any is handed to GregTech's own builder, see addTo. */
    public <T> TST_RecipeBuilder metadata(RecipeMetadataKey<T> key, T value) {
        if (metadataStorage == null) {
            metadataStorage = new RecipeMetadataStorage();
        }
        metadataStorage.store(key, value);
        return this;
    }

    public TST_RecipeBuilder addTo(RecipeMap<?> recipeMap) {
        if (metadataStorage != null) {
            addThroughGregTech(recipeMap);
            return this;
        }
        GTRecipe tempRecipe = new GTRecipe(
            false,
            inputItems,
            outputItems,
            null,
            null,
            outputChance,
            null,
            null,
            inputFluids,
            outputFluids,
            duration,
            eut,
            specialValue);

        tempRecipe.mInputs = inputItems.clone();
        tempRecipe.mOutputs = outputItems.clone();
        tempRecipe.setRecipeCategory(recipeCategory);

        recipeMap.add(tempRecipe);
        return this;
    }

    /**
     * GregTech keeps the one constructor of a recipe that takes metadata to its own builder, so a recipe that carries
     * any is built by it. The item inputs are handed over as they stand: that builder's plain itemInputs cuts stacks of
     * more than 64 down to 64, and its itemInputsUnsafe keeps the size but swaps an input for its ore dictionary
     * target. Its outputs and fluids are taken as they are either way.
     */
    private void addThroughGregTech(RecipeMap<?> recipeMap) {
        GTRecipeBuilder builder = GTValues.RA.stdBuilder()
            .itemInputsUnified(inputItems)
            .itemOutputs(outputItems)
            .fluidInputs(inputFluids)
            .fluidOutputs(outputFluids)
            .eut(eut)
            .duration(duration);
        if (outputChance != null) builder.outputChances(outputChance);
        if (specialValue != 0) builder.specialValue(specialValue);
        if (recipeCategory != null) builder.recipeCategory(recipeCategory);
        for (Map.Entry<RecipeMetadataKey<?>, Object> entry : metadataStorage.getEntries()) {
            copyMetadata(builder, entry);
        }
        builder.addTo(recipeMap);
    }

    @SuppressWarnings("unchecked")
    private static <T> void copyMetadata(GTRecipeBuilder builder, Map.Entry<RecipeMetadataKey<?>, Object> entry) {
        builder.metadata((RecipeMetadataKey<T>) entry.getKey(), (T) entry.getValue());
    }
}
