package com.Nxer.TwistSpaceTechnology.common.recipeMap.metadata;

import org.jetbrains.annotations.Nullable;

import com.Nxer.TwistSpaceTechnology.util.TSTUtils;

import gregtech.api.recipe.RecipeMetadataKey;
import gregtech.nei.RecipeDisplayInfo;

/**
 * Marks a recipe the first shape refuses: it takes the Completion Upgrade to run it. A recipe carries it when its first
 * output is one of the configured targets, see {@code CompletionUpgradeTargets}.
 */
public final class CompletionUpgradeRequiredKey extends RecipeMetadataKey<Boolean> {

    public static final CompletionUpgradeRequiredKey INSTANCE = new CompletionUpgradeRequiredKey();

    /** Also the key of the line the controller shows when it refuses a marked recipe. */
    public static final String RESULT_KEY = "tst.requires_completion_upgrade";

    private CompletionUpgradeRequiredKey() {
        super(Boolean.class, RESULT_KEY);
    }

    @Override
    public void drawInfo(RecipeDisplayInfo recipeInfo, @Nullable Object value) {
        // #tr tst.recipe.metadata.requires_completion_upgrade
        // # Requires Completion Upgrade
        // #zh_CN 需要完备化升级
        recipeInfo.drawText(TSTUtils.tr("tst.recipe.metadata.requires_completion_upgrade"));
    }
}
