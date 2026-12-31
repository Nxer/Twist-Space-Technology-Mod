package com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.MiracleTopRecipe;

import static com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.MiracleTopRecipe.CompletionUpgradeTargets.indexOfTarget;
import static com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.MiracleTopRecipe.CompletionUpgradeTargets.isRequired;
import static com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.MiracleTopRecipe.CompletionUpgradeTargets.parse;
import static com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.MiracleTopRecipe.CompletionUpgradeTargets.whyUnmatched;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.MiracleTopRecipe.CompletionUpgradeTargets.ItemRef;

/**
 * How the targets of the Completion Upgrade are read from the config and matched against a recipe's first output, as
 * {@link CompletionUpgradeTargets} does it. The entries here are written as the config comment tells a player to
 * write them, and what comes out of them is written down by hand.
 */
class CompletionUpgradeTargetsTest {

    private static final ItemRef PLANCK = new ItemRef("dreamcraft", "PlanckCircuit", 0);
    // The Raw Manifold Bud: ID 279 of gt.metaitem.03, whose metas count from 32000.
    private static final ItemRef BUD = new ItemRef("gregtech", "gt.metaitem.03", 32279);
    private static final ItemRef[] TARGETS = { PLANCK, BUD };

    // The outputs of one generated recipe, in order; a null is an output that has no name.
    private static List<ItemRef> outputs(ItemRef... items) {
        return Arrays.asList(items);
    }

    // region Reading an entry

    @Test
    void anEntryNamesAModAnItemAndAMetaLeftOutAsZero() {
        assertEquals(new ItemRef("dreamcraft", "PlanckCircuit", 0), parse("dreamcraft:PlanckCircuit"));
        assertEquals(new ItemRef("gregtech", "gt.metaitem.03", 32279), parse("gregtech:gt.metaitem.03:32279"));
        assertEquals(new ItemRef("mod", "item", 0), parse("mod:item:0"));
        assertEquals(new ItemRef("mod", "item", Integer.MAX_VALUE), parse("mod:item:2147483647"));
    }

    @Test
    void spaceRoundAnEntryIsNotPartOfIt() {
        assertEquals(new ItemRef("gregtech", "gt.metaitem.03", 32279), parse("  gregtech:gt.metaitem.03:32279  "));
    }

    @Test
    void anEntryWrittenAnyOtherWayIsNoTarget() {
        assertNull(parse(null));
        assertNull(parse(""));
        assertNull(parse("   "));
        assertNull(parse("nomod"));
        assertNull(parse(":name"));
        assertNull(parse("mod:"));
        assertNull(parse("mod:item:"));
        assertNull(parse("mod::5"));
        assertNull(parse("mod:item:x"));
        assertNull(parse("mod:item:-1"));
        assertNull(parse("mod:item:+1"));
        assertNull(parse("mod:item:2147483648"));
        assertNull(parse("mod:a:b:5"));
    }

    // endregion

    // region Matching a first output

    @Test
    void aFirstOutputThatIsATargetTakesTheUpgrade() {
        assertTrue(isRequired(TARGETS, PLANCK));
        assertTrue(isRequired(TARGETS, BUD));
        assertTrue(isRequired(new ItemRef[] { BUD }, new ItemRef("gregtech", "gt.metaitem.03", 32279)));
    }

    @Test
    void anyOtherFirstOutputDoesNot() {
        assertFalse(isRequired(TARGETS, new ItemRef("dreamcraft", "PikoCircuit", 0)));
        assertFalse(isRequired(TARGETS, new ItemRef("gregtech", "gt.metaitem.03", 32280)));
        assertFalse(isRequired(TARGETS, new ItemRef("othermod", "PlanckCircuit", 0)));
    }

    @Test
    void noFirstOutputOrNoTargetsMeansNoUpgrade() {
        assertFalse(isRequired(TARGETS, null));
        assertFalse(isRequired(new ItemRef[0], PLANCK));
        assertFalse(isRequired(new ItemRef[] { null, BUD }, PLANCK));
        assertTrue(isRequired(new ItemRef[] { null, BUD }, BUD));
    }

    @Test
    void theTargetTakenIsReportedByItsIndex() {
        assertEquals(0, indexOfTarget(TARGETS, PLANCK));
        assertEquals(1, indexOfTarget(TARGETS, BUD));
        assertEquals(1, indexOfTarget(new ItemRef[] { null, BUD }, BUD));
    }

    @Test
    void aFirstOutputThatTakesNoTargetIsReportedAsSuch() {
        assertEquals(-1, indexOfTarget(TARGETS, null));
        assertEquals(-1, indexOfTarget(new ItemRef[0], PLANCK));
        assertEquals(-1, indexOfTarget(TARGETS, new ItemRef("gregtech", "gt.metaitem.03", 32280)));
        assertEquals(-1, indexOfTarget(new ItemRef[] { null, null }, BUD));
    }

    @Test
    void ofTwoEqualTargetsTheFirstOneIsReported() {
        assertEquals(0, indexOfTarget(new ItemRef[] { BUD, BUD }, BUD));
    }

    // endregion

    // region Telling why a target took no recipe

    private static final ItemRef PIKO = new ItemRef("dreamcraft", "PikoCircuit", 0);
    // The bud under the number it has inside its meta item, in place of the one the game shows.
    private static final ItemRef BUD_UNDER_A_WRONG_META = new ItemRef("gregtech", "gt.metaitem.03", 279);
    private static final ItemRef BUD_UNDER_ANOTHER_META = new ItemRef("gregtech", "gt.metaitem.03", 32280);

    @Test
    void anItemThatNoRecipeOutputsIsSaidToBeOutputByNone() {
        assertEquals(
            Arrays.asList("No generated recipe outputs it."),
            whyUnmatched(BUD, Arrays.asList(outputs(PIKO), outputs(), outputs((ItemRef) null))));
    }

    @Test
    void theMetasTheRecipesDoOutputItWithAreNamed() {
        // What the first test in the real game came to: the entry said 279, the recipes output the bud as 32279.
        assertEquals(
            Arrays
                .asList("Generated recipes output it with another meta, [32279]: the meta of this entry may be wrong."),
            whyUnmatched(BUD_UNDER_A_WRONG_META, Arrays.asList(outputs(BUD, PIKO), outputs(BUD), outputs(PIKO))));
        // Each meta once, in the order met.
        assertEquals(
            Arrays.asList(
                "Generated recipes output it with another meta, [32279, 32280]: the meta of this entry may be wrong."),
            whyUnmatched(
                BUD_UNDER_A_WRONG_META,
                Arrays.asList(outputs(BUD), outputs(BUD_UNDER_ANOTHER_META), outputs(BUD))));
    }

    @Test
    void recipesThatOutputItAfterAnotherItemNameThatItem() {
        // Two such recipes with the same first output name it once.
        assertEquals(
            Arrays.asList(
                "Other generated recipes output it after another item, their first outputs: [dreamcraft:PlanckCircuit]"),
            whyUnmatched(BUD, Arrays.asList(outputs(PLANCK, BUD), outputs(PLANCK, BUD), outputs(PIKO))));
        // A first output that has no name is said so.
        assertEquals(
            Arrays.asList(
                "Other generated recipes output it after another item, their first outputs: [dreamcraft:PikoCircuit, (no item)]"),
            whyUnmatched(BUD, Arrays.asList(outputs(PIKO, BUD), outputs((ItemRef) null, BUD))));
    }

    @Test
    void aRecipeThatStartsWithItSaysNothing() {
        assertEquals(Arrays.asList(), whyUnmatched(BUD, Arrays.asList(outputs(BUD, PIKO), outputs())));
    }

    @Test
    void bothAreSaidWhenBothAreTheCase() {
        assertEquals(
            Arrays.asList(
                "Generated recipes output it with another meta, [32280]: the meta of this entry may be wrong.",
                "Other generated recipes output it after another item, their first outputs: [dreamcraft:PlanckCircuit]"),
            whyUnmatched(BUD, Arrays.asList(outputs(PLANCK, BUD), outputs(BUD_UNDER_ANOTHER_META))));
    }

    @Test
    void anEntryIsWrittenAsTheConfigTakesIt() {
        assertEquals("dreamcraft:PlanckCircuit", PLANCK.entry());
        assertEquals("gregtech:gt.metaitem.03:32279", BUD.entry());
    }

    @Test
    void theSameItemIsToldByItsModAndNameWhateverTheMeta() {
        assertTrue(BUD.sameItem(BUD_UNDER_A_WRONG_META));
        assertFalse(BUD.sameItem(new ItemRef("othermod", "gt.metaitem.03", 32279)));
        assertFalse(BUD.sameItem(new ItemRef("gregtech", "gt.metaitem.04", 32279)));
        assertFalse(BUD.sameItem(null));
    }

    // endregion
}
