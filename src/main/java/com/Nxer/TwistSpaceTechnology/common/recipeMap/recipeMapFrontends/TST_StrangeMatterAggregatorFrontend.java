package com.Nxer.TwistSpaceTechnology.common.recipeMap.recipeMapFrontends;

import static com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded.DSPRecipePool.AGGREGATOR_POWER;
import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;

import java.math.BigInteger;

import net.minecraft.util.StatCollector;

import org.jetbrains.annotations.NotNull;

import com.gtnewhorizons.modularui.api.math.Pos2d;

import gregtech.api.recipe.BasicUIPropertiesBuilder;
import gregtech.api.recipe.NEIRecipePropertiesBuilder;
import gregtech.api.util.GTUtility;
import gregtech.nei.RecipeDisplayInfo;

public class TST_StrangeMatterAggregatorFrontend extends TST_RecipeMapFrontend {

    public TST_StrangeMatterAggregatorFrontend(BasicUIPropertiesBuilder uiPropertiesBuilder,
        NEIRecipePropertiesBuilder neiPropertiesBuilder) {
        super(uiPropertiesBuilder, neiPropertiesBuilder);
    }

    @Override
    protected void drawEnergyInfo(RecipeDisplayInfo recipeInfo) {
        long averageUsage = recipeInfo.recipe.getMetadataOrDefault(AGGREGATOR_POWER, 256L * recipeInfo.recipe.mEUt);
        BigInteger total = BigInteger.valueOf(averageUsage)
            .multiply(BigInteger.valueOf(recipeInfo.recipe.mDuration));
        drawFittedText(
            recipeInfo,
            StatCollector.translateToLocalFormatted("GT5U.nei.display.total", formatNumber(total)));
        drawFittedText(
            recipeInfo,
            StatCollector.translateToLocalFormatted(
                "GT5U.nei.display.usage",
                formatNumber(averageUsage),
                GTUtility.getTierNameWithParentheses(averageUsage)));
    }

    @Override
    public @NotNull Pos2d getSpecialItemPosition() {
        return new Pos2d(79, 44);
    }
}
