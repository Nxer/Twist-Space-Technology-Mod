package com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.common.block.meta.multiuse.BlockMultiUseCore;

import gregtech.api.enums.ItemList;
import gregtech.api.interfaces.IItemContainer;

public final class MultiUseCoreRecipes {

    public static void loadRecipes() {
        // spotless:off
        BlockMultiUseCore.setupMultiUseCoreRecipe(GTCMItemList.MultiUseCore_IV.get(1), new IItemContainer[] {
            ItemList.Machine_IV_Compressor,
            ItemList.Machine_IV_Lathe,
            ItemList.Machine_IV_Polarizer,
            ItemList.Machine_IV_Fermenter,
            ItemList.Machine_IV_FluidExtractor,
            ItemList.Machine_IV_Extractor,
            ItemList.Machine_IV_LaserEngraver,
            ItemList.Machine_IV_Autoclave,
            ItemList.Machine_IV_FluidSolidifier,
        });

        BlockMultiUseCore.setupMultiUseCoreRecipe(GTCMItemList.MultiUseCore_LuV.get(1), new IItemContainer[] {
            ItemList.CompressorLuV,
            ItemList.LatheLuV,
            ItemList.PolarizerLuV,
            ItemList.FermenterLuV,
            ItemList.FluidExtractorLuV,
            ItemList.ExtractorLuV,
            ItemList.PrecisionLaserEngraverLuV,
            ItemList.AutoclaveLuV,
            ItemList.FluidSolidifierLuV,
        });

        BlockMultiUseCore.setupMultiUseCoreRecipe(GTCMItemList.MultiUseCore_ZPM.get(1), new IItemContainer[] {
            ItemList.CompressorZPM,
            ItemList.LatheZPM,
            ItemList.PolarizerZPM,
            ItemList.FermenterZPM,
            ItemList.FluidExtractorZPM,
            ItemList.ExtractorZPM,
            ItemList.PrecisionLaserEngraverZPM,
            ItemList.AutoclaveZPM,
            ItemList.FluidSolidifierZPM,
        });

        BlockMultiUseCore.setupMultiUseCoreRecipe(GTCMItemList.MultiUseCore_UV.get(1), new IItemContainer[] {
            ItemList.CompressorUV,
            ItemList.LatheUV,
            ItemList.PolarizerUV,
            ItemList.FermenterUV,
            ItemList.FluidExtractorUV,
            ItemList.ExtractorUV,
            ItemList.PrecisionLaserEngraverUV,
            ItemList.AutoclaveUV,
            ItemList.FluidSolidifierUV,
        });
        // spotless:on
    }
}
