package com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.BOTRecipe;

import static gregtech.api.enums.TierEU.RECIPE_EV;
import static gregtech.api.enums.TierEU.RECIPE_IV;

import net.minecraft.item.ItemStack;

import com.Nxer.TwistSpaceTechnology.common.material.MaterialPool;
import com.Nxer.TwistSpaceTechnology.common.recipeMap.GTCMRecipe;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.Materials;
import gregtech.api.interfaces.IRecipeMap;
import vazkii.botania.common.item.ModItems;

public class RuneEngraverRecipePool {

    // Meta values of Botania's items, checked against Botania's lang file.

    // ModItems.rune
    private static final int RUNE_WATER = 0;
    private static final int RUNE_FIRE = 1;
    private static final int RUNE_EARTH = 2;
    private static final int RUNE_AIR = 3;
    private static final int RUNE_SPRING = 4;
    private static final int RUNE_SUMMER = 5;
    private static final int RUNE_AUTUMN = 6;
    private static final int RUNE_WINTER = 7;
    private static final int RUNE_MANA = 8;
    private static final int RUNE_LUST = 9;
    private static final int RUNE_GLUTTONY = 10;
    private static final int RUNE_GREED = 11;
    private static final int RUNE_SLOTH = 12;
    private static final int RUNE_WRATH = 13;
    private static final int RUNE_ENVY = 14;
    private static final int RUNE_PRIDE = 15;

    // ModItems.manaResource
    private static final int MANA_PEARL = 1;
    private static final int MANA_POWDER = 23;

    // ModItems.petal
    private static final int PETAL_ORANGE = 1;
    private static final int PETAL_YELLOW = 4;
    private static final int PETAL_PINK = 6;
    private static final int PETAL_GRAY = 7;
    private static final int PETAL_PURPLE = 10;
    private static final int PETAL_GREEN = 13;
    private static final int PETAL_RED = 14;

    public static void loadRecipes() {
        final IRecipeMap runeEngraver = GTCMRecipe.RuneEngraverRecipeMap;

        // region basic rune
        basicRune(runeEngraver, RUNE_WATER, Materials.InfusedWater);
        basicRune(runeEngraver, RUNE_FIRE, Materials.InfusedFire);
        basicRune(runeEngraver, RUNE_EARTH, Materials.InfusedEarth);
        basicRune(runeEngraver, RUNE_AIR, Materials.InfusedAir);
        // endregion

        // region advanced rune
        advancedRune(runeEngraver, RUNE_SPRING, RUNE_WATER, RUNE_FIRE, Materials.Olivine);
        advancedRune(runeEngraver, RUNE_SUMMER, RUNE_EARTH, RUNE_AIR, Materials.Jasper);
        advancedRune(runeEngraver, RUNE_AUTUMN, RUNE_FIRE, RUNE_AIR, Materials.Topaz);
        advancedRune(runeEngraver, RUNE_WINTER, RUNE_WATER, RUNE_EARTH, Materials.Amethyst);
        // endregion

        // region noble rune
        manaRune(runeEngraver);
        sinRune(runeEngraver, RUNE_LUST, PETAL_PINK, RUNE_AIR, RUNE_SUMMER);
        sinRune(runeEngraver, RUNE_GLUTTONY, PETAL_ORANGE, RUNE_FIRE, RUNE_WINTER);
        sinRune(runeEngraver, RUNE_GREED, PETAL_YELLOW, RUNE_WATER, RUNE_SPRING);
        sinRune(runeEngraver, RUNE_SLOTH, PETAL_GRAY, RUNE_AIR, RUNE_AUTUMN);
        sinRune(runeEngraver, RUNE_WRATH, PETAL_RED, RUNE_EARTH, RUNE_WINTER);
        sinRune(runeEngraver, RUNE_ENVY, PETAL_GREEN, RUNE_WATER, RUNE_WINTER);
        sinRune(runeEngraver, RUNE_PRIDE, PETAL_PURPLE, RUNE_FIRE, RUNE_SUMMER);
        // endregion

        // region legendary rune
        // endregion
    }

    // 8 per batch, 2000 L Liquid Mana, EV, 10 s
    // 1 Stainless Steel plate + 4 Infused gems + 1 Mana Powder + 4 Livingrock plates
    private static void basicRune(IRecipeMap map, int output, Materials infusedElement) {
        addRecipe(
            map,
            rune(output, 8),
            2000,
            RECIPE_EV,
            20 * 10,
            Materials.StainlessSteel.getPlates(1),
            infusedElement.getGems(4),
            manaResource(MANA_POWDER, 1),
            Materials.Livingrock.getPlates(4));
    }

    // 4 per batch, 1500 L Liquid Mana, EV, 15 s
    // 1 Sterling Silver plate + 1 gem + 4 Livingrock plates; the two lower runes are not consumed
    private static void advancedRune(IRecipeMap map, int output, int catalystA, int catalystB, Materials gem) {
        addRecipe(
            map,
            rune(output, 4),
            1500,
            RECIPE_EV,
            20 * 15,
            Materials.SterlingSilver.getPlates(1),
            catalyst(catalystA),
            catalyst(catalystB),
            gem.getGems(1),
            Materials.Livingrock.getPlates(4));
    }

    // 6 per batch, 3000 L Liquid Mana, EV, 20 s
    // 4 Sterling Silver plates + 4 Manasteel plates + 4 Thaumium plates + 4 Mana Pearls + 4 Livingrock plates
    private static void manaRune(IRecipeMap map) {
        addRecipe(
            map,
            rune(RUNE_MANA, 6),
            3000,
            RECIPE_EV,
            20 * 20,
            Materials.SterlingSilver.getPlates(4),
            Materials.Manasteel.getPlates(4),
            Materials.Thaumium.getPlates(4),
            manaResource(MANA_PEARL, 4),
            Materials.Livingrock.getPlates(4));
    }

    // 3 per batch, 3000 L Liquid Mana, IV, 10 s
    // 1 petal + 2 Titanium plates + 4 Mana Diamonds + 4 Livingrock plates; the two lower runes are not consumed
    // The petal is what tells the sin recipes apart. It is consumed, so every batch has to be ordered by feeding
    // a petal, and it is handed back with the output so it costs nothing.
    private static void sinRune(IRecipeMap map, int output, int petalMeta, int catalystA, int catalystB) {
        addRecipe(
            map,
            new ItemStack[] { rune(output, 3), petal(petalMeta) },
            3000,
            RECIPE_IV,
            20 * 10,
            petal(petalMeta),
            Materials.Titanium.getPlates(2),
            catalyst(catalystA),
            catalyst(catalystB),
            Materials.ManaDiamond.getGems(4),
            Materials.Livingrock.getPlates(4));
    }

    private static void addRecipe(IRecipeMap map, ItemStack[] outputs, int liquidMana, long eut, int duration,
        ItemStack... inputs) {
        GTValues.RA.stdBuilder()
            .itemInputs(inputs)
            .fluidInputs(MaterialPool.LiquidMana.getFluidOrGas(liquidMana))
            .itemOutputs(outputs)
            .eut(eut)
            .duration(duration)
            .addTo(map);
    }

    private static void addRecipe(IRecipeMap map, ItemStack output, int liquidMana, long eut, int duration,
        ItemStack... inputs) {
        addRecipe(map, new ItemStack[] { output }, liquidMana, eut, duration, inputs);
    }

    private static ItemStack petal(int meta) {
        return new ItemStack(ModItems.petal, 1, meta);
    }

    private static ItemStack rune(int meta, int amount) {
        return new ItemStack(ModItems.rune, amount, meta);
    }

    /**
     * A lower rune the engraving is based on. Stack size 0 marks a recipe input as not consumed.
     */
    private static ItemStack catalyst(int runeMeta) {
        return rune(runeMeta, 0);
    }

    private static ItemStack manaResource(int meta, int amount) {
        return new ItemStack(ModItems.manaResource, amount, meta);
    }
}
