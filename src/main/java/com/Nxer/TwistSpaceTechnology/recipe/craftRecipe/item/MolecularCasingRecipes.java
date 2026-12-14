package com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item;

import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.AnnihilationConstrainer;
import static gregtech.api.enums.TierEU.RECIPE_UEV;
import static gregtech.api.enums.TierEU.RECIPE_UHV;
import static gregtech.api.enums.TierEU.RECIPE_UIV;
import static gregtech.api.enums.TierEU.RECIPE_UMV;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;
import static gtPlusPlus.core.material.MaterialsElements.STANDALONE.ASTRAL_TITANIUM;
import static gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.Laser_Lens_Special;
import static tectech.thing.CustomItemList.eM_Containment;
import static tectech.thing.CustomItemList.eM_Containment_Advanced;
import static tectech.thing.CustomItemList.eM_Ultimate_Containment;
import static tectech.thing.CustomItemList.eM_Ultimate_Containment_Advanced;

import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.Nxer.TwistSpaceTechnology.common.material.MaterialsTST;

import bartworks.system.material.WerkstoffLoader;
import goodgenerator.items.GGMaterial;
import goodgenerator.util.ItemRefer;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gtPlusPlus.core.material.MaterialsAlloy;
import gtPlusPlus.core.material.MaterialsElements;
import gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList;
import gtnhlanth.common.register.WerkstoffMaterialPool;

public final class MolecularCasingRecipes {

    public static void loadRecipes() {
        // Bulk alternative to the UV molecular casing recipe
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Casing_MAX.get(2),
                MaterialsAlloy.PIKYONIUM.getFrameBox(4),
                MaterialsElements.STANDALONE.ADVANCED_NITINOL.getPlateSuperdense(2),

                Materials.Netherite.getPlates(2),
                ItemList.Field_Generator_LuV.get(1),
                ItemList.Reactor_Coolant_He_3.get(2),

                GTOreDictUnificator.get(OrePrefixes.foil, Materials.EnrichedHolmium, 4),
                GTOreDictUnificator.get(OrePrefixes.ring, Materials.Tritanium, 4),
                ItemList.StableMesonContainmentUnit.get(2))
            .fluidInputs(new FluidStack(FluidRegistry.getFluid("molten.mutatedlivingsolder"), 288))
            .itemOutputs(eM_Containment.get(8))
            .eut(RECIPE_UHV)
            .duration(50)
            .addTo(RecipeMaps.assemblerRecipes);

        // Advanced molecular casing
        GTValues.RA.stdBuilder()
            .itemInputs(
                eM_Containment.get(4),
                GGMaterial.preciousMetalAlloy.get(OrePrefixes.frameGt, 8),
                WerkstoffLoader.HDCS.get(OrePrefixes.plateSuperdense, 4),

                ItemRefer.Advanced_Radiation_Protection_Plate.get(4),
                ItemList.Field_Generator_UEV.get(2),
                ItemList.Reactor_Coolant_He_6.get(4),

                GTOreDictUnificator.get(OrePrefixes.foil, MaterialsTST.NeutroniumAlloy, 8),
                ASTRAL_TITANIUM.getRing(8),
                ItemList.StableBosonContainmentUnit.get(4))
            .fluidInputs(MaterialsAlloy.ABYSSAL.getFluidStack(144 * 32))
            .itemOutputs(eM_Containment_Advanced.get(8))
            .eut(RECIPE_UEV)
            .duration(5 * SECONDS)
            .addTo(RecipeMaps.assemblerRecipes);

        // Ultimate molecular casing
        GTValues.RA.stdBuilder()
            .itemInputs(
                eM_Containment_Advanced.get(8),
                GGMaterial.enrichedNaquadahAlloy.get(OrePrefixes.frameGt, 16),
                MaterialsAlloy.ABYSSAL.getPlateSuperdense(8),

                ItemList.MetaMaterial_Shielding1.get(1),
                ItemList.Field_Generator_UIV.get(4),
                Laser_Lens_Special.get(8),

                WerkstoffMaterialPool.MuMetal.get(OrePrefixes.foil, 16),
                GTOreDictUnificator.get(OrePrefixes.ring, Materials.SpaceTime, 16),
                GregtechItemList.Battery_Gem_3.get(4))
            .fluidInputs(Materials.PhononMedium.getFluid(250))
            .itemOutputs(eM_Ultimate_Containment.get(8))
            .eut(RECIPE_UIV)
            .duration(10 * SECONDS)
            .addTo(RecipeMaps.assemblerRecipes);

        // Advanced ultimate molecular casing
        GTValues.RA.stdBuilder()
            .itemInputs(
                eM_Ultimate_Containment.get(16),
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Creon, 32),
                GGMaterial.metastableOganesson.get(OrePrefixes.plateSuperdense, 12),

                GregtechItemList.InfinityInfusedShieldingCore.get(2),
                ItemList.Field_Generator_UMV.get(8),
                GregtechItemList.Battery_Gem_4.get(8),

                GTOreDictUnificator.get(OrePrefixes.foil, MaterialsTST.Dubnium, 32),
                GTOreDictUnificator.get(OrePrefixes.ring, Materials.Hexanite, 16),
                AnnihilationConstrainer.get(2))
            .fluidInputs(Materials.InactiveCosmicSolder.getFluid(4_000))
            .itemOutputs(eM_Ultimate_Containment_Advanced.get(8))
            .eut(RECIPE_UMV)
            .duration(20 * SECONDS)
            .addTo(RecipeMaps.assemblerRecipes);
    }
}
