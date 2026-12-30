package com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.item;

import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.AnnihilationConstrainer;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.ParticleTrapTimeSpaceShield;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.SpaceWarper;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.StellarConstructionFrameMaterial;
import static com.Nxer.TwistSpaceTechnology.common.machine.MiscHelper.scanningLV;
import static com.dreammaster.item.NHItemList.HighEnergyFlowCircuit;
import static gregtech.api.enums.TierEU.RECIPE_UEV;
import static gregtech.api.enums.TierEU.RECIPE_UHV;
import static gregtech.api.enums.TierEU.RECIPE_UIV;
import static gregtech.api.enums.TierEU.RECIPE_UMV;
import static gregtech.api.util.GTRecipeBuilder.HOURS;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;
import static gregtech.api.util.GTRecipeConstants.AssemblyLine;
import static gregtech.api.util.GTRecipeConstants.RESEARCH_ITEM;
import static gregtech.api.util.GTRecipeConstants.SCANNING;
import static gtPlusPlus.core.material.MaterialsElements.STANDALONE.ASTRAL_TITANIUM;
import static gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.Laser_Lens_Special;
import static tectech.thing.CustomItemList.eM_Coil;
import static tectech.thing.CustomItemList.eM_Containment;
import static tectech.thing.CustomItemList.eM_Containment_Advanced;
import static tectech.thing.CustomItemList.eM_Containment_Field;
import static tectech.thing.CustomItemList.eM_Hollow;
import static tectech.thing.CustomItemList.eM_Spacetime;
import static tectech.thing.CustomItemList.eM_Teleportation;
import static tectech.thing.CustomItemList.eM_Ultimate_Containment;
import static tectech.thing.CustomItemList.eM_Ultimate_Containment_Advanced;
import static tectech.thing.CustomItemList.eM_Ultimate_Containment_Field;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.Nxer.TwistSpaceTechnology.common.material.MaterialsTST;
import com.Nxer.TwistSpaceTechnology.util.enums.TierEU;

import bartworks.system.material.WerkstoffLoader;
import goodgenerator.items.GGMaterial;
import goodgenerator.util.ItemRefer;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.interfaces.IItemContainer;
import gregtech.api.interfaces.IRecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTUtility;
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

        // spotless:off
        Fluid solderPlasma = FluidRegistry.getFluid("molten.mutatedlivingsolder");
        Fluid celestialTungsten = FluidRegistry.getFluid("molten.celestialtungsten");
        IItemContainer eM_Power = tectech.thing.CustomItemList.eM_Power;
        final IRecipeMap assembler = RecipeMaps.assemblerRecipes;

        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, eM_Coil.get(1))
            .metadata(SCANNING, scanningLV(2 * HOURS))
            .itemInputs(
                eM_Hollow.get(4),
                SpaceWarper.get(8),
                eM_Coil.get(8),
                HighEnergyFlowCircuit.get(4),

                ItemList.Field_Generator_UEV.get(24),
                ItemList.Casing_Assembler.get(24),
                ItemList.Casing_Gearbox_TungstenSteel.get(24),
                new Object[]{OrePrefixes.circuit.get(Materials.UIV), 24},

                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.CosmicNeutronium, 64),
                Laser_Lens_Special.get(2),
                Laser_Lens_Special.get(2),
                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.CosmicNeutronium, 64),

                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.CosmicNeutronium, 64),
                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Neutronium, 64),
                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Neutronium, 64),
                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.CosmicNeutronium, 64)
            )
            .fluidInputs(
                new FluidStack(solderPlasma, 1024 * 144),
                Materials.UUMatter.getFluid(1000 * 64),
                Materials.Osmiridium.getMolten(144 * 256),
                Materials.SuperconductorUEVBase.getMolten(32 * 144)
            )
            .itemOutputs(
                eM_Spacetime.get(1)
            )

            .eut(TierEU.RECIPE_UHV)
            .duration(20 * 512)
            .addTo(AssemblyLine);

        GTValues.RA.stdBuilder()
            .itemInputs(
                GTUtility.getIntegratedCircuit(10),

                eM_Hollow.get(4),
                ItemList.Field_Generator_UHV.get(8),
                ItemList.Field_Generator_UV.get(16),

                ItemList.Field_Generator_ZPM.get(64),
                ItemRefer.Advanced_Radiation_Protection_Plate.get(16),
                eM_Power.get(4),

                new Object[]{OrePrefixes.circuit.get(Materials.UHV), 6},
                GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUHV, 2)
            )
            .fluidInputs(new FluidStack(solderPlasma, 144 * 32))
            .itemOutputs(eM_Containment_Field.get(4))

            .eut(TierEU.RECIPE_UHV)
            .duration(20 * 60)
            .addTo(assembler);

        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, eM_Containment_Field.get(1))
            .metadata(SCANNING, scanningLV(2 * HOURS))
            .itemInputs(
                eM_Containment_Field.get(2),
                ItemList.Field_Generator_UIV.get(2),
                ItemList.Field_Generator_UEV.get(8),
                SpaceWarper.get(3),

                ItemList.Tesseract.get(16),
                ItemList.EnergisedTesseract.get(16),
                GTOreDictUnificator.get(OrePrefixes.stickLong, Materials.TranscendentMetal, 32),
                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.TranscendentMetal, 32),

                GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUIV, 16)
            )
            .fluidInputs(
                new FluidStack(solderPlasma, 144 * 256),
                new FluidStack(celestialTungsten, 144 * 256),
                Materials.Infinity.getMolten(144 * 32)
            )
            .itemOutputs(eM_Ultimate_Containment_Field.get(2))
            .eut(TierEU.RECIPE_UIV)
            .duration(20 * 180)
            .addTo(AssemblyLine);

        // eM_Teleportation blockCasingsTT 10
        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, ItemList.Machine_Multi_PlasmaForge.get(1))
            .metadata(SCANNING, scanningLV(24 * HOURS))
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.SpaceTime, 16),
                eM_Ultimate_Containment.get(4),
                ItemList.Casing_Dim_Bridge.get(4),
                ItemList.Casing_Dim_Injector.get(4),

                StellarConstructionFrameMaterial.get(4),
                ItemList.Field_Generator_UMV.get(3),
                ItemList.Emitter_UMV.get(6),
                new Object[]{OrePrefixes.circuit.get(Materials.UMV), 1},

                SpaceWarper.get(24),
                ParticleTrapTimeSpaceShield.get(32),
                GTOreDictUnificator.get(OrePrefixes.ring, Materials.TranscendentMetal, 16),
                GTOreDictUnificator.get(OrePrefixes.stickLong, Materials.TranscendentMetal, 16),

                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.TranscendentMetal, 8)
            )
            .fluidInputs(
                new FluidStack(solderPlasma, 144 * 128),
                MaterialsAlloy.PIKYONIUM.getFluidStack(144 * 64),
                Materials.UUMatter.getFluid(1000 * 64),
                Materials.ExcitedDTEC.getFluid(1000 * 16)
            )
            .itemOutputs(eM_Teleportation.get(1))
            .eut(TierEU.RECIPE_UMV)
            .duration(20 * 120)
            .addTo(AssemblyLine);
        // spotless:on
    }
}
