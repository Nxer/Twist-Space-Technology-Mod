package com.Nxer.TwistSpaceTechnology.recipe.craftRecipe.machine;

import static bartworks.common.loaders.ItemRegistry.voidminer;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.AdvancedHighPowerCoilBlock;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.AdvancedMegaOilCracker;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.AnnihilationConstrainer;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.AstralComputingArray;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.BallLightning;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.BiosphereIII;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.CircuitConverter;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.CrystallineInfinitier;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.DysonSphereFrameComponent;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.GiantVacuumDryingFurnace;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.GravitationalLens;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.HighPowerRadiationProofCasing;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.HolySeparator;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.IncompactCyclotron;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.IndustrialMagnetarSeparator;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.IntensifyChemicalDistorter;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.LargeIndustrialCokingFactory;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.MagneticDomainConstructor;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.MagneticDrivePressureFormer;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.MagneticMixer;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.MegaBrickedBlastFurnace;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.MegaMacerator;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.MegaNqReactor;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.MiracleDoor;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.MoleculeDeconstructor;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.OpticalSOC;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.OreProcessingFactory;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.ParticleTrapTimeSpaceShield;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.PerfectLapotronCrystal;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.PhysicalFormSwitcher;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.Scavenger;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.Silksong;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.SpaceScaler;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.SpaceWarper;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.StellarConstructionFrameMaterial;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.SuperWaterPurifier;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.TestItem0;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.ThermalEnergyDevourer;
import static com.Nxer.TwistSpaceTechnology.common.GTCMItemList.VacuumFilterExtractor;
import static com.Nxer.TwistSpaceTechnology.common.api.ModItemHandler.ModItem.getModItem;
import static com.Nxer.TwistSpaceTechnology.common.machine.MiscHelper.scanningLV;
import static com.Nxer.TwistSpaceTechnology.common.recipeMap.GTCMRecipe.MiracleTopRecipeMap;
import static com.Nxer.TwistSpaceTechnology.config.TstConfig.isCraftingEnabled;
import static com.Nxer.TwistSpaceTechnology.util.RecipeUtils.getCircuits;
import static com.Nxer.TwistSpaceTechnology.util.TSTUtils.setStackSize;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_EV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_IV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_LV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_LuV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_MAX;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UEV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UHV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UIV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UMV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_UXV;
import static com.Nxer.TwistSpaceTechnology.util.enums.TierEU.RECIPE_ZPM;
import static com.dreammaster.item.NHItemList.HighEnergyFlowCircuit;
import static goodgenerator.util.ItemRefer.Component_Assembly_Line;
import static goodgenerator.util.ItemRefer.HiC_T5;
import static gregtech.api.enums.ItemList.ArcFurnaceUEV;
import static gregtech.api.enums.ItemList.AssemblingMachineUHV;
import static gregtech.api.enums.ItemList.CompressorUHV;
import static gregtech.api.enums.ItemList.ElectromagneticSeparatorUHV;
import static gregtech.api.enums.ItemList.ExtractorUHV;
import static gregtech.api.enums.ItemList.FluidExtractorUV;
import static gregtech.api.enums.ItemList.FluidSolidifierUV;
import static gregtech.api.enums.ItemList.MixerUV;
import static gregtech.api.enums.ItemList.PolarizerUHV;
import static gregtech.api.enums.ItemList.SiftingMachineZPM;
import static gregtech.api.enums.ItemList.ZPM3;
import static gregtech.api.enums.ItemList.ZPM6;
import static gregtech.api.enums.Materials.RadoxPolymer;
import static gregtech.api.enums.Mods.AppliedEnergistics2;
import static gregtech.api.enums.Mods.Forestry;
import static gregtech.api.enums.Mods.GTPlusPlus;
import static gregtech.api.util.GTModHandler.addCraftingRecipe;
import static gregtech.api.util.GTRecipeBuilder.HOURS;
import static gregtech.api.util.GTRecipeBuilder.MINUTES;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;
import static gregtech.api.util.GTRecipeConstants.AssemblyLine;
import static gregtech.api.util.GTRecipeConstants.RESEARCH_ITEM;
import static gregtech.api.util.GTRecipeConstants.SCANNING;
import static gregtech.api.util.GTUtility.copyAmount;
import static gtPlusPlus.core.material.MaterialMisc.MUTATED_LIVING_SOLDER;
import static gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.COMET_Cyclotron;
import static gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.Controller_Vacuum_Furnace;
import static gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.GTPP_Casing_UHV;
import static gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.GT_Dehydrator_ZPM;
import static gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.Industrial_MassFab;
import static gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.Laser_Lens_Special;
import static gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.Mega_AlloyBlastSmelter;
import static tectech.thing.CustomItemList.Machine_Multi_Computer;
import static tectech.thing.CustomItemList.Machine_Multi_Transformer;
import static tectech.thing.CustomItemList.eM_Coil;
import static tectech.thing.CustomItemList.eM_Containment_Field;
import static tectech.thing.CustomItemList.eM_Hollow;
import static tectech.thing.CustomItemList.eM_Spacetime;
import static tectech.thing.CustomItemList.eM_Teleportation;
import static tectech.thing.CustomItemList.eM_Ultimate_Containment;
import static tectech.thing.CustomItemList.eM_Ultimate_Containment_Advanced;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.common.machine.GTCM_CrystallineInfinitier;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_HolySeparator;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_IntensifyChemicalDistorter;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MagneticDomainConstructor;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MagneticDrivePressureFormer;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MagneticMixer;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MegaBrickedBlastFurnace;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MiracleTop;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MoleculeDeconstructor;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_PhysicalFormSwitcher;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_Silksong;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_SpaceScaler;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.GTCM_LightningSpire;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.GT_TileEntity_MegaEggGenerator;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.TST_LargeSolarBoiler;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.TST_MegaNqReactor;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.TST_SteamBasicGenerator;
import com.Nxer.TwistSpaceTechnology.common.machine.GeneratorMultis.TST_UniversalGenerator;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_AdvCircuitAssemblyLine;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_AdvancedMegaOilCracker;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BallLightning;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BeeEngineer;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BigBroArray;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_BiosphereIII;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_CleanRoom;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_Computer;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_CoreDeviceOfHumanPowerGenerationFacility;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_DeployedNanoCore;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_EyeOfWood;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_GiantVacuumDryingFurnace;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_HephaestusAtelier;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_HyperThermalConvector;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IncompactCyclotron;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IndistinctTentacle;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IndustrialMagnetarSeparator;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_IntegratedAssemblyMatrix;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_LargeCanner;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_LargeIndustrialCokingFactory;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_ManufacturingCenter;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaDigester;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaMacerator;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaSolarPanelFactory;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MegaStoneBreaker;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MicroSpaceTimeFabricatorio;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_MiracleDoor;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_NetherInterface;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_Scavenger;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SpaceApiary;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_StarcoreMiner;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SuperWaterPurifier;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_SwelegfyrBlastFurnace;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_ThermalEnergyDevourer;
import com.Nxer.TwistSpaceTechnology.common.machine.TST_VacuumFilterExtractor;
import com.Nxer.TwistSpaceTechnology.common.material.MaterialPool;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_DimensionallyTranscendentMatterPlasmaForgePrototypeMK2;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_LargeNeutronOscillator;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.MM_MassFabricatorGenesis;
import com.Nxer.TwistSpaceTechnology.common.recipeMap.GTCMRecipe;
import com.Nxer.TwistSpaceTechnology.system.CircuitConverter.machines.TST_CircuitConverter;
import com.Nxer.TwistSpaceTechnology.system.Disassembler.TST_Disassembler;
import com.Nxer.TwistSpaceTechnology.system.OreProcess.machines.TST_OreProcessingFactory;
import com.Nxer.TwistSpaceTechnology.util.recipes.TST_RecipeBuilder;
import com.dreammaster.item.NHItemList;

import appeng.items.materials.MaterialType;
import bartworks.common.loaders.BioItemList;
import bartworks.common.loaders.ItemRegistry;
import bartworks.system.material.WerkstoffLoader;
import ggfab.GGItemList;
import goodgenerator.api.recipe.GoodGeneratorRecipeMaps;
import goodgenerator.items.GGMaterial;
import goodgenerator.loader.Loaders;
import goodgenerator.util.ItemRefer;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.interfaces.IItemContainer;
import gregtech.api.interfaces.IRecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTRecipeConstants;
import gregtech.api.util.GTUtility;
import gregtech.api.util.recipe.Scanning;
import gtPlusPlus.core.material.MaterialsAlloy;
import gtPlusPlus.core.material.MaterialsElements;
import gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList;
import gtnhintergalactic.item.ItemMiningDrones;
import gtnhintergalactic.recipe.IGRecipeMaps;
import gtnhlanth.common.register.LanthItemList;
import gtnhlanth.common.register.WerkstoffMaterialPool;
import ic2.core.Ic2Items;
import tectech.recipe.TTRecipeAdder;
import tectech.thing.casing.TTCasingsContainer;

public class SingleMachineRecipes {

    public static void loadRecipes() {
        Fluid solderIndAlloy = FluidRegistry.getFluid("molten.indalloy140");
        Fluid solderPlasma = FluidRegistry.getFluid("molten.mutatedlivingsolder");
        IItemContainer eM_Power = tectech.thing.CustomItemList.eM_Power;
        final IRecipeMap assemblyLine = GTRecipeConstants.AssemblyLine;
        final IRecipeMap assembler = RecipeMaps.assemblerRecipes;
        ItemStack ExtraUtilitiesNodeUpgrade2 = Mods.ExtraUtilities.isModLoaded()
            ? getModItem(Mods.ExtraUtilities.ID, "nodeUpgrade", 64, 2)
            : new ItemStack(Items.iron_pickaxe);

        // spotless:off
        // Micro Space-Time Fabricatorio
        if (isCraftingEnabled(TST_MicroSpaceTimeFabricatorio.class)) {
            final ItemStack eternalSingularity = getModItem("eternalsingularity", "eternal_singularity", 16);
            if (!TestItem0.equal(eternalSingularity)) {
                GTValues.RA.stdBuilder()
                    .metadata(
                        RESEARCH_ITEM,
                        GTOreDictUnificator.get(OrePrefixes.itemCasing, Materials.TranscendentMetal, 1))
                    .metadata(SCANNING, scanningLV(24 * HOURS))
                    .itemInputs(
                        GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.TranscendentMetal, 16),
                        GTCMItemList.SpaceWarper.get(16),
                        GTCMItemList.GravitationalLens.get(16),
                        GTOreDictUnificator.get(OrePrefixes.circuit, Materials.UMV, 16),

                        GTCMItemList.EnergyFluctuationSelfHarmonizer.get(16),
                        GTCMItemList.PacketInformationTranslationArray.get(16),
                        eternalSingularity,
                        ItemList.EnergisedTesseract.get(16),

                        ItemList.Field_Generator_UIV.get(16),
                        ItemList.Emitter_UIV.get(16),
                        ItemList.Sensor_UIV.get(16),
                        NHItemList.HighEnergyFlowCircuit.get(16),

                        GTOreDictUnificator.get(OrePrefixes.itemCasing, Materials.TranscendentMetal, 64),
                        GTOreDictUnificator.get(OrePrefixes.wireGt16, Materials.SuperconductorUIV, 48))
                    .fluidInputs(
                        MUTATED_LIVING_SOLDER.getFluidStack(144 * 128),
                        Materials.Hydrogen.getPlasma(1000 * 64),
                        Materials.UUMatter.getFluid(1000 * 64),
                        Materials.Quantium.getMolten(144 * 128))
                    .itemOutputs(GTCMItemList.MicroSpaceTimeFabricatorio.get(1))
                    .eut(RECIPE_UMV)
                    .duration(20 * 900)
                    .addTo(assemblyLine);
            }
        }

        // Hyper-Thermal Convector
        if (isCraftingEnabled(TST_HyperThermalConvector.class)) {
            final ItemStack craftingUnit = getModItem(AppliedEnergistics2.ID, "tile.BlockCraftingUnit", 64, 2);
            final ItemStack cpu = getModItem(Mods.OpenComputers, "item", 64, 43, "Central Processing Unit T3");
            if (!TestItem0.equal(craftingUnit) && !TestItem0.equal(cpu)) {
                TTRecipeAdder.addResearchableAssemblylineRecipe(
                    ItemRefer.Extreme_Heat_Exchanger.get(1),
                    128_000,
                    64,
                    800_000,
                    4,
                    new Object[] {
                        ItemRefer.Extreme_Heat_Exchanger.get(64),
                        ItemRefer.Extreme_Heat_Exchanger.get(64),
                        ItemRefer.Extreme_Heat_Exchanger.get(64),
                        ItemRefer.Extreme_Heat_Exchanger.get(64),

                        GregtechItemList.XL_HeatExchanger.get(64),
                        GregtechItemList.XL_HeatExchanger.get(64),
                        GregtechItemList.XL_HeatExchanger.get(64),
                        GregtechItemList.XL_HeatExchanger.get(64),

                        craftingUnit,
                        cpu,
                        new Object[] { OrePrefixes.circuit.get(Materials.ZPM), 64 },
                        ItemList.Electric_Pump_UV.get(64),

                        ItemList.Reactor_Coolant_Sp_6.get(1),
                        ItemList.Reactor_Coolant_Sp_6.get(1),
                        ItemList.Reactor_Coolant_Sp_6.get(1),
                        ItemList.Reactor_Coolant_Sp_6.get(1)
                    },
                    new FluidStack[] {
                        MaterialsAlloy.INDALLOY_140.getFluidStack(144 * 32),
                        MaterialsAlloy.HASTELLOY_C276.getFluidStack(144 * 256),
                        Materials.CosmicNeutronium.getMolten(144 * 8),
                        Materials.SuperCoolant.getFluid(1000 * 128)
                    },
                    GTCMItemList.HyperThermalConvector.get(1),
                    20 * 80,
                    (int) RECIPE_UV
                );
            }
        }

        // TST Cleanroom
        if (isCraftingEnabled(TST_CleanRoom.class)) {
            GTModHandler.addCraftingRecipe(
                GTCMItemList.superCleanRoom.get(1),
                new Object[] {
                    "COL", "XMP", "COL",
                    'M', ItemList.Machine_Multi_Cleanroom,
                    'C', OrePrefixes.cableGt01.get(Materials.Tin),
                    'X', OrePrefixes.circuit.get(Materials.LV),
                    'O', ItemList.LV_Coil,
                    'L', OrePrefixes.cell.get(Materials.Lubricant),
                    'P', ItemList.Electric_Pump_LV
                });
        }

        // Intensify Chemical Distorter
        if (isCraftingEnabled(GT_TileEntity_IntensifyChemicalDistorter.class)) {
            GTValues.RA.stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(10),
                    ItemList.MegaChemicalReactor.get(1),
                    Materials.Carbon.getNanite(16),
                    ItemList.Emitter_UV.get(16),
                    new Object[]{OrePrefixes.circuit.get(Materials.SuperconductorUHV), 16})
                .fluidInputs(Materials.SolderingAlloy.getMolten(144 * 16))

                .itemOutputs(IntensifyChemicalDistorter.get(1))

                .eut(RECIPE_UHV)
                .duration(20 * 120)
                .addTo(assembler);
        }

        // Miracle Top
        if (isCraftingEnabled(GT_TileEntity_MiracleTop.class)) {
            GTValues.RA.stdBuilder()
                .metadata(
                    RESEARCH_ITEM,
                    isCraftingEnabled(TST_AdvCircuitAssemblyLine.class) ? GTCMItemList.AdvCircuitAssemblyLine.get(1)
                        : getModItem("gregtech", "gt.blockmachines", 1, 12735))
                .metadata(SCANNING, scanningLV(2 * HOURS))
                .itemInputs(
                    isCraftingEnabled(TST_AdvCircuitAssemblyLine.class) ? GTCMItemList.AdvCircuitAssemblyLine.get(64)
                        : getModItem("gregtech", "gt.blockmachines", 64, 12735),
                    Component_Assembly_Line.get(64),
                    SpaceWarper.get(64),
                    Materials.TranscendentMetal.getNanite(48),

                    eM_Coil.get(64),
                    getCircuits(Materials.UMV, 32),
                    new Object[] { OrePrefixes.circuit.get(Materials.UIV), 64 },
                    new Object[] { OrePrefixes.circuit.get(Materials.UIV), 64 },

                    OpticalSOC.get(64),
                    OpticalSOC.get(64),
                    OpticalSOC.get(64),
                    OpticalSOC.get(64),

                    eM_Spacetime.get(16),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.TranscendentMetal, 64),
                    ItemList.Field_Generator_UIV.get(32),
                    GTOreDictUnificator.get(OrePrefixes.wireGt16, Materials.Infinity, 64))
                .fluidInputs(
                    new FluidStack(solderPlasma, 1024 * 144),
                    Materials.SpaceTime.getMolten(16 * 144),
                    Materials.SuperconductorUIVBase.getMolten(64 * 144),
                    Materials.SuperconductorUEVBase.getMolten(512 * 144))
                .itemOutputs(GTCMItemList.MiracleTop.get(1))
                .eut(RECIPE_UMV)
                .duration(20 * 3600)
                .addTo(AssemblyLine);
        }

        // MagneticDrivePressureFormer
        if (isCraftingEnabled(GT_TileEntity_MagneticDrivePressureFormer.class)) {
            GTValues.RA.stdBuilder()
                .metadata(RESEARCH_ITEM, ItemList.IndustrialExtruder.get(1))
                .metadata(SCANNING, scanningLV(8 * HOURS))
                .itemInputs(
                    ItemList.IndustrialBendingMachine.get(64),
                    ItemList.IndustrialExtruder.get(64),
                    ItemList.IndustrialFormingPress.get(64),
                    new Object[]{OrePrefixes.circuit.get(Materials.SuperconductorUHV), 64},

                    ItemList.UV_Coil.get(64),
                    GTOreDictUnificator.get(OrePrefixes.block, Materials.Neutronium, 64),
                    GTOreDictUnificator.get(OrePrefixes.block, Materials.Neutronium, 64),
                    ItemList.UV_Coil.get(64),

                    ItemList.Field_Generator_UV.get(2),
                    ItemList.Robot_Arm_UV.get(16),
                    ItemList.Conveyor_Module_UV.get(16),
                    HighEnergyFlowCircuit.get(32),

                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Neutronium, 32),
                    GTOreDictUnificator.get(OrePrefixes.wireGt02, Materials.SuperconductorUV, 64)
                )
                .fluidInputs(
                    new FluidStack(solderIndAlloy, 144 * 256),
                    Materials.Naquadria.getMolten(144 * 256),
                    Materials.Lubricant.getFluid(1000 * 256),
                    Materials.Samarium.getMolten(144 * 256)
                )
                .itemOutputs(MagneticDrivePressureFormer.get(1))

                .eut(RECIPE_UHV)
                .duration(20 * 256)
                .addTo(AssemblyLine);
        }

        // PhysicalFormSwitcher
        if (isCraftingEnabled(GT_TileEntity_PhysicalFormSwitcher.class)) {
            GTValues.RA.stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(10),
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Naquadria, 16),
                    FluidExtractorUV.get(64),

                    FluidSolidifierUV.get(64),
                    ItemList.Field_Generator_UV.get(16),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.NaquadahAlloy, 16),

                    new Object[]{OrePrefixes.circuit.get(Materials.SuperconductorUHV), 16},
                    GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUV, 8)
                )
                .fluidInputs(Materials.Iridium.getMolten(144 * 64))
                .itemOutputs(PhysicalFormSwitcher.get(1))

                .eut(RECIPE_UV)
                .duration(20 * 180)
                .addTo(assembler);
        }

        // MagneticMixer
        if (isCraftingEnabled(GT_TileEntity_MagneticMixer.class)) {
            GTValues.RA.stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(10),
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Neutronium, 16),
                    MixerUV.get(64),
                    ItemList.Field_Generator_UV.get(16),
                    new Object[]{OrePrefixes.circuit.get(Materials.SuperconductorUHV), 16},
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.NaquadahAlloy, 16),
                    GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUV, 8)
                )
                .fluidInputs(Materials.Iridium.getMolten(144 * 64))
                .itemOutputs(MagneticMixer.get(1))

                .eut(RECIPE_UV)
                .duration(20 * 384)
                .addTo(assembler);
        }

        // MagneticDomainConstructor
        if (isCraftingEnabled(GT_TileEntity_MagneticDomainConstructor.class)) {
            GTValues.RA.stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(10),
                    isCraftingEnabled(TST_IndustrialMagnetarSeparator.class) ?
                        IndustrialMagnetarSeparator.get(64):
                        GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.CosmicNeutronium, 16),
                    ElectromagneticSeparatorUHV.get(16),

                    PolarizerUHV.get(16),
                    ItemList.Field_Generator_UV.get(3),
                    ItemList.Robot_Arm_UHV.get(8),

                    new Object[]{OrePrefixes.circuit.get(Materials.UEV), 16},
                    GTOreDictUnificator.get(OrePrefixes.plate, Materials.BlackPlutonium, 64),
                    GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUHV, 16)
                )
                .fluidInputs(new FluidStack(solderPlasma, 144 * 64))
                .itemOutputs(MagneticDomainConstructor.get(1))

                .eut(RECIPE_UHV)
                .duration(20 * 320)
                .addTo(assembler);
        }

        // Silksong
        if (isCraftingEnabled(GT_TileEntity_Silksong.class)) {
            GTValues.RA.stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(10),
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Neutronium, 8),
                    ItemList.WiremillUV.get(16),

                    HighEnergyFlowCircuit.get(8),
                    ItemList.Robot_Arm_ZPM.get(16),
                    ItemList.Conveyor_Module_ZPM.get(16),

                    new Object[]{OrePrefixes.circuit.get(Materials.ZPM), 8},
                    GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorZPM, 16),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Neutronium, 16)
                )
                .fluidInputs(Materials.Iridium.getMolten(144 * 32))
                .itemOutputs(Silksong.get(1))

                .eut(RECIPE_ZPM)
                .duration(20 * 600)
                .addTo(assembler);
        }

        // GiantVacuumDryingFurnace
        if (isCraftingEnabled(TST_GiantVacuumDryingFurnace.class)) {
            GTValues.RA.stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(10),
                    Controller_Vacuum_Furnace.get(16),
                    GT_Dehydrator_ZPM.get(16),
                    ItemList.Robot_Arm_ZPM.get(16),
                    ItemList.Conveyor_Module_ZPM.get(16),
                    new Object[]{OrePrefixes.circuit.get(Materials.ZPM), 32},
                    GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorZPM, 16),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Neutronium, 16)
                )
                .fluidInputs(Materials.Iridium.getMolten(144 * 32))
                .itemOutputs(GiantVacuumDryingFurnace.get(1))

                .eut(RECIPE_ZPM)
                .duration(20 * 600)
                .addTo(assembler);
        }

        // HolySeparator
        if (isCraftingEnabled(GT_TileEntity_HolySeparator.class)) {
            GTValues.RA.stdBuilder()
                .metadata(RESEARCH_ITEM, ItemList.CuttingMachineUHV.get(1))
                .metadata(SCANNING, scanningLV(2 * HOURS))
                .itemInputs(
                    ItemList.Casing_MAX.get(16),
                    ItemList.CuttingMachineUHV.get(32),
                    ItemList.LatheUHV.get(32),
                    eM_Power.get(16),

                    ItemList.Field_Generator_UHV.get(16),
                    ItemList.Emitter_UHV.get(64),
                    ItemList.Emitter_UHV.get(64),
                    ItemList.Electric_Pump_UHV.get(8),

                    new Object[]{OrePrefixes.circuit.get(Materials.UEV), 16},
                    new Object[]{OrePrefixes.circuit.get(Materials.UHV), 16},
                    GTUtility.copyAmountUnsafe(64, Ic2Items.iridiumPlate),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Neutronium, 16),

                    GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUHV, 16)
                )
                .fluidInputs(
                    new FluidStack(solderPlasma, 144 * 128),
                    Materials.Naquadria.getMolten(144 * 64),
                    Materials.SuperCoolant.getFluid(1000 * 128)
                )
                .itemOutputs(HolySeparator.get(1))

                .eut(RECIPE_UHV)
                .duration(20 * 1200)
                .addTo(AssemblyLine);
        }

        // SpaceScaler
        if (isCraftingEnabled(GT_TileEntity_SpaceScaler.class)) {
            GTValues.RA.stdBuilder()
                .metadata(RESEARCH_ITEM, CompressorUHV.get(1))
                .metadata(SCANNING, scanningLV(2 * HOURS))
                .itemInputs(
                    ItemList.Casing_MAX.get(16),
                    CompressorUHV.get(64),
                    ExtractorUHV.get(64),
                    GTOreDictUnificator.get(OrePrefixes.block, Materials.CosmicNeutronium, 64),

                    ItemList.Field_Generator_UEV.get(32),
                    ItemList.Field_Generator_UHV.get(64),
                    ItemList.Field_Generator_UHV.get(64),
                    getModItem("eternalsingularity", "eternal_singularity", 16),

                    new Object[]{OrePrefixes.circuit.get(Materials.UIV), 32},
                    new Object[]{OrePrefixes.circuit.get(Materials.UEV), 64},
                    HighEnergyFlowCircuit.get(32),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Osmiridium, 64),

                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.CosmicNeutronium, 64),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Neutronium, 64),
                    GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUHV, 64)
                )
                .fluidInputs(
                    new FluidStack(solderPlasma, 144 * 256),
                    Materials.UUMatter.getFluid(1000 * 256),
                    Materials.SuperCoolant.getFluid(1000 * 256),
                    Materials.NaquadahAlloy.getMolten(144 * 256)
                )
                .itemOutputs(SpaceScaler.get(1))

                .eut(RECIPE_UEV)
                .duration(20 * 1800)
                .addTo(AssemblyLine);
        }

        // Molecule Deconstructor
        if (isCraftingEnabled(GT_TileEntity_MoleculeDeconstructor.class)) {
            GTValues.RA.stdBuilder()
                .metadata(RESEARCH_ITEM, ItemList.ElectrolyzerUV.get(1))
                .metadata(SCANNING, scanningLV(2 * HOURS))
                .itemInputs(
                    ItemList.Casing_MAX.get(16),
                    ItemList.ElectrolyzerUV.get(64),
                    ItemList.CentrifugeUV.get(64),
                    Materials.Carbon.getNanite(16),
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.CosmicNeutronium, 64),
                    ItemList.Emitter_UV.get(16),
                    ItemList.Field_Generator_UV.get(8),
                    ItemList.Electric_Pump_UV.get(32),
                    new Object[]{OrePrefixes.circuit.get(Materials.UHV), 16},
                    new Object[]{OrePrefixes.circuit.get(Materials.SuperconductorUHV), 64},
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Osmiridium, 64),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Osmiridium, 64),
                    HighEnergyFlowCircuit.get(64),
                    GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUV, 64)
                )
                .fluidInputs(
                    new FluidStack(solderPlasma, 144 * 256),
                    Materials.Osmiridium.getMolten(144 * 256),
                    Materials.UUMatter.getFluid(1000 * 64),
                    Materials.SuperCoolant.getFluid(1000 * 128)
                )
                .itemOutputs(MoleculeDeconstructor.get(1))

                .eut(RECIPE_UHV)
                .duration(20 * 600)
                .addTo(AssemblyLine);
        }

        // CrystallineInfinitier
        if (isCraftingEnabled(GTCM_CrystallineInfinitier.class)) {
            GTValues.RA.stdBuilder()
                .metadata(RESEARCH_ITEM, ItemList.AutoclaveUHV.get(1))
                .metadata(SCANNING, scanningLV(8 * HOURS))
                .itemInputs(
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.NaquadahAlloy, 16),
                    eM_Containment_Field.get(4),
                    ItemList.AutoclaveUHV.get(64),
                    ItemList.Electric_Pump_UEV.get(16),

                    new Object[]{OrePrefixes.circuit.get(Materials.UEV), 64},
                    new Object[]{OrePrefixes.circuit.get(Materials.UEV), 64},
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Neutronium, 64),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Neutronium, 64),

                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.NaquadahAlloy, 64),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.NaquadahAlloy, 64),
                    GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUHV, 64)
                )
                .fluidInputs(
                    new FluidStack(solderPlasma, 144 * 256),
                    Materials.NaquadahAlloy.getMolten(144 * 256),
                    Materials.UUMatter.getFluid(1000 * 128)
                )
                .itemOutputs(CrystallineInfinitier.get(1))

                .eut(RECIPE_UEV)
                .duration(20 * 1800)
                .addTo(AssemblyLine);
        }

        // Miracle Door
        if (isCraftingEnabled(TST_MiracleDoor.class)) {
            GTValues.RA.stdBuilder()
                .metadata(RESEARCH_ITEM, eM_Teleportation.get(1))
                .metadata(SCANNING, scanningLV(24 * HOURS))
                .itemInputs(
                    Mega_AlloyBlastSmelter.get(64),
                    Mega_AlloyBlastSmelter.get(64),
                    Mega_AlloyBlastSmelter.get(64),
                    Mega_AlloyBlastSmelter.get(64),

                    StellarConstructionFrameMaterial.get(64),
                    ItemList.Emitter_UMV.get(64),
                    ItemList.Field_Generator_UMV.get(64),
                    eM_Teleportation.get(64),

                    HighEnergyFlowCircuit.get(64),
                    getCircuits(Materials.UXV, 64),
                    getCircuits(Materials.UXV, 64),
                    HighEnergyFlowCircuit.get(64),

                    SpaceWarper.get(64),
                    GravitationalLens.get(64),
                    ParticleTrapTimeSpaceShield.get(64),
                    ItemList.EnergisedTesseract.get(64)
                )
                .fluidInputs(
                    new FluidStack(solderPlasma, 144 * 65536),
                    MaterialsAlloy.PIKYONIUM.getFluidStack(144 * 65536),
                    Materials.UUMatter.getFluid(1000 * 65536),
                    Materials.ExcitedDTEC.getFluid(1000 * 16384)
                )
                .itemOutputs(MiracleDoor.get(1))
                .eut(RECIPE_UXV)
                .duration(20 * 3600)
                .addTo(AssemblyLine);
        }

        // Circuit Converter
        if (isCraftingEnabled(TST_CircuitConverter.class)) {
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Iridium, 1),
                    ItemList.Casing_Processor.get(3),
                    ItemList.Machine_IV_Boxinator.get(1),

                    GTOreDictUnificator.get(OrePrefixes.circuit.get(Materials.IV), 1),
                    GTOreDictUnificator.get(OrePrefixes.circuit.get(Materials.EV), 2),
                    GTOreDictUnificator.get(OrePrefixes.circuit.get(Materials.HV), 4),

                    GTOreDictUnificator.get(OrePrefixes.gearGtSmall, Materials.Titanium, 4),
                    GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorIV, 8))
                .fluidInputs(Materials.SolderingAlloy.getMolten(144 * 32))
                .itemOutputs(CircuitConverter.get(1))

                .eut(RECIPE_IV)
                .duration(20 * 30)
                .addTo(assembler);
        }

        // Large Industrial Coking Factory
        if (isCraftingEnabled(TST_LargeIndustrialCokingFactory.class)) {
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(10),
                    ItemList.IndustrialCokeOven.get(64),
                    ItemList.PyrolyzeOven.get(64),

                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.BlackSteel, 16),
                    new Object[]{OrePrefixes.circuit.get(Materials.SuperconductorUHV), 16},
                    HighEnergyFlowCircuit.get(16),

                    ItemList.Electric_Pump_UV.get(6),
                    GTOreDictUnificator.get(OrePrefixes.rotor, Materials.BlackSteel, 64),
                    GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorUV, 8)
                )
                .fluidInputs(Materials.SolderingAlloy.getMolten(144 * 96))
                .itemOutputs(LargeIndustrialCokingFactory.get(1))

                .eut(RECIPE_UHV)
                .duration(20 * 128)
                .addTo(assembler);
        }

        // Mega Bricked Blast Furnace
        if (isCraftingEnabled(GT_TileEntity_MegaBrickedBlastFurnace.class)) {
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    ItemList.Casing_Firebricks.get(64),
                    ItemList.Machine_Bricked_BlastFurnace.get(64),
                    ItemList.Casing_Firebricks.get(64),

                    ItemList.Machine_Bricked_BlastFurnace.get(64),
                    GTOreDictUnificator.get(OrePrefixes.gearGtSmall, Materials.Steel, 16),
                    ItemList.Machine_Bricked_BlastFurnace.get(64)
                )

                .itemOutputs(MegaBrickedBlastFurnace.get(1))

                .eut(RECIPE_LV)
                .duration(20 * 114)
                .addTo(assembler);
        }

        // Scavenger
        if (isCraftingEnabled(TST_Scavenger.class)) {
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(10),
                    ItemList.LargeSifter.get(64),
                    SiftingMachineZPM.get(16),

                    new Object[]{OrePrefixes.circuit.get(Materials.ZPM), 16},
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Osmiridium, 9),
                    GTUtility.copyAmountUnsafe(36, Ic2Items.iridiumPlate),

                    GTOreDictUnificator.get(OrePrefixes.wireGt02, Materials.SuperconductorZPM, 8)
                )
                .fluidInputs(Materials.SolderingAlloy.getMolten(144 * 32))
                .itemOutputs(Scavenger.get(1))

                .eut(RECIPE_ZPM)
                .duration(20 * 60)
                .addTo(assembler);
        }

        // BiosphereIII
        if (isCraftingEnabled(TST_BiosphereIII.class)) {
            ItemStack bioVat = ItemRegistry.vat.copy();

            GTValues.RA
                .stdBuilder()
                .metadata(RESEARCH_ITEM, bioVat.copy())
                .metadata(SCANNING, scanningLV(16 * HOURS))
                .itemInputs(
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Osmiridium, 64),
                    GTUtility.copyAmountUnsafe(64, bioVat),
                    new ItemStack(BioItemList.vanillaBioLabParts, 64),
                    GTOreDictUnificator.get(OrePrefixes.pipeHuge, Materials.Infinity, 3),

                    ItemList.Electric_Pump_UHV.get(16),
                    GTOreDictUnificator.get(OrePrefixes.rotor, Materials.CosmicNeutronium, 16),
                    GTOreDictUnificator.get(OrePrefixes.rotor, Materials.Neutronium, 16),
                    GTOreDictUnificator.get(OrePrefixes.pipeTiny, Materials.Polybenzimidazole, 64),

                    new Object[]{OrePrefixes.circuit.get(Materials.UEV), 8},
                    ItemList.Circuit_Silicon_Wafer7.get(64),
                    ItemList.Circuit_Parts_Chip_Bioware.get(64),
                    HighEnergyFlowCircuit.get(16),

                    GTUtility.copyAmountUnsafe(64, Ic2Items.iridiumPlate),
                    GTOreDictUnificator.get(OrePrefixes.wireGt02, Materials.SuperconductorUHV, 16)
                )
                .fluidInputs(
                    new FluidStack(solderPlasma, 144 * 64),
                    Materials.Naquadria.getMolten(144 * 64),
                    Materials.CosmicNeutronium.getMolten(144 * 64),
                    GGMaterial.metastableOganesson.getMolten(144 * 32)
                )
                .itemOutputs(BiosphereIII.get(1))
                .eut(RECIPE_UEV)
                .duration(20 * 900)
                .addTo(AssemblyLine);
        }

        // Advanced Oil Cracker
        if (isCraftingEnabled(TST_AdvancedMegaOilCracker.class)) {
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(10),
                    ItemList.MegaOilCracker.get(1),
                    new Object[]{OrePrefixes.circuit.get(Materials.IV), 4},
                    new Object[]{OrePrefixes.circuit.get(Materials.EV), 16},
                    ItemList.Electric_Pump_IV.get(4)
                )
                .fluidInputs(Materials.SolderingAlloy.getMolten(144 * 16))
                .itemOutputs(AdvancedMegaOilCracker.get(1))
                .eut(RECIPE_EV)
                .duration(20 * 3600)
                .addTo(assembler);
        }

        // Indistinct Tentacle
        if (isCraftingEnabled(TST_IndistinctTentacle.class)) {
            TST_RecipeBuilder
                .builder()
                .itemInputs(
                    GGItemList.AdvAssLine.get(64),
                    Component_Assembly_Line.get(64),
                    ItemList.AssemblingMachineUMV.get(64),
                    ItemRefer.Precise_Assembler.get(64),

                    GTUtility.copyAmountUnsafe(128, StellarConstructionFrameMaterial.get(64)),
                    GTUtility.copyAmountUnsafe(128, AnnihilationConstrainer.get(64)),
                    GTUtility.copyAmountUnsafe(128, DysonSphereFrameComponent.get(64)),
                    GTUtility.copyAmountUnsafe(128, SpaceWarper.get(64)),

                    GTUtility.copyAmountUnsafe(128, GravitationalLens.get(64)),
                    GTUtility.copyAmountUnsafe(128, GTOreDictUnificator.get(OrePrefixes.circuit, Materials.UXV, 1)),
                    GTUtility.copyAmountUnsafe(128, eM_Ultimate_Containment_Advanced.get(64))
                )
                .fluidInputs(
                    Materials.SpaceTime.getMolten(144 * 524288),
                    Materials.Space.getMolten(144 * 524288),
                    Materials.Time.getMolten(144 * 524288),
                    Materials.Eternity.getMolten(144 * 524288),

                    Materials.WhiteDwarfMatter.getMolten(144 * 524288),
                    Materials.BlackDwarfMatter.getMolten(144 * 524288),
                    Materials.Universium.getMolten(144 * 524288),
                    Materials.RawStarMatter.getFluid(1000 * 524288),

                    GGMaterial.metastableOganesson.getMolten(144 * 524288),
                    GGMaterial.shirabon.getMolten(144 * 524288),
                    Materials.UUMatter.getFluid(1000 * 2097152),
                    new FluidStack(solderPlasma, 144 * 2097152)
                )
                .itemOutputs(GTCMItemList.IndistinctTentacle.get(1))
                .eut(TierEU.RECIPE_MAX)
                .duration(20 * 14400)
                .addTo(MiracleTopRecipeMap);
        }

        // MEG
        if (isCraftingEnabled(GT_TileEntity_MegaEggGenerator.class)) {
            GTValues.RA.stdBuilder()
                .itemInputs(
                    ItemList.MagicEnergyAbsorber_LV.get(4),
                    ItemList.MagicEnergyAbsorber_MV.get(4),
                    ItemList.MagicEnergyAbsorber_HV.get(4),
                    ItemList.MagicEnergyAbsorber_EV.get(4),
                    ItemList.MagicEnergyConverter_LV.get(4),
                    ItemList.MagicEnergyConverter_MV.get(4),
                    ItemList.MagicEnergyConverter_HV.get(4),
                    Materials.Thaumium.getPlates(16),
                    GTCMItemList.VoidPollen.get(4)
                )
                .fluidInputs(MaterialPool.LiquidMana.getFluidOrGas(16 * 1000))
                .itemOutputs(GTCMItemList.MegaEggGenerator.get(1))
                .eut(TierEU.RECIPE_LuV)
                .duration(120 * 20)
                .addTo(assembler);
        }

        // ThermalEnergyDevourer
        if (isCraftingEnabled(TST_ThermalEnergyDevourer.class)) {
            GTValues.RA
                .stdBuilder()
                .metadata(RESEARCH_ITEM, ItemList.EndothermicFridge.get(1))
                .metadata(SCANNING, scanningLV(8 * HOURS))
                .itemInputs(
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.NaquadahAlloy, 64),
                    ItemList.EndothermicFridge.get(64),
                    ItemList.Field_Generator_UHV.get(16),
                    ItemList.Electric_Pump_UHV.get(64),

                    GTOreDictUnificator.get(OrePrefixes.rotor, Materials.Neutronium, 16),
                    GTOreDictUnificator.get(OrePrefixes.rotor, Materials.CosmicNeutronium, 16),
                    MaterialType.Singularity.stack(16),
                    new Object[]{OrePrefixes.circuit.get(Materials.UHV), 16},

                    ItemRefer.Advanced_Radiation_Protection_Plate.get(64),
                    GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUHV, 16)
                )
                .fluidInputs(
                    new FluidStack(solderIndAlloy, 144 * 64),
                    Materials.NaquadahAlloy.getMolten(144 * 64),
                    Materials.UUMatter.getFluid(1000 * 64))
                .itemOutputs(ThermalEnergyDevourer.get(1))
                .eut(RECIPE_UEV)
                .duration(20 * 900)
                .addTo(AssemblyLine);
        }

        // VacuumFilterExtractor
        if (isCraftingEnabled(TST_VacuumFilterExtractor.class)) {
            GTValues.RA
                .stdBuilder()
                .metadata(RESEARCH_ITEM, ItemList.DistilleryUV.get(1))
                .metadata(SCANNING, scanningLV(8 * HOURS))
                .itemInputs(
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.BlackPlutonium, 64),
                    ItemList.MegaDistillationTower.get(64),
                    Materials.Carbon.getNanite(64),
                    ItemList.Field_Generator_UHV.get(8),

                    ItemList.Electric_Pump_UHV.get(64),
                    ItemList.Electric_Pump_UHV.get(64),
                    ItemList.Electric_Pump_UHV.get(64),
                    ItemList.Electric_Pump_UHV.get(64),

                    Laser_Lens_Special.get(1),
                    new Object[]{OrePrefixes.circuit.get(Materials.UHV), 16},
                    HighEnergyFlowCircuit.get(64),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.BlackPlutonium, 64),

                    GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUHV, 16)
                )
                .fluidInputs(
                    new FluidStack(solderPlasma, 144 * 128),
                    Materials.Neutronium.getMolten(144 * 64),
                    Materials.BlackPlutonium.getMolten(144 * 64))
                .itemOutputs(VacuumFilterExtractor.get(1))
                .eut(RECIPE_UEV)
                .duration(20 * 900)
                .addTo(AssemblyLine);
        }

        // Mega Macerator
        if (isCraftingEnabled(TST_MegaMacerator.class)) {
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(10),
                    ItemList.MacerationStack.get(64),
                    ItemList.MaceratorZPM.get(16),

                    new Object[]{OrePrefixes.circuit.get(Materials.ZPM), 16},
                    GregtechItemList.Maceration_Upgrade_Chip.get(64),
                    WerkstoffLoader.AdemicSteel.get(OrePrefixes.gearGt, 16),

                    ItemList.Electric_Motor_UV.get(16),
                    GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorZPM, 8),
                    GGMaterial.adamantiumAlloy.get(OrePrefixes.plateDense, 16)
                )
                .fluidInputs(new FluidStack(solderIndAlloy, 144 * 64))
                .itemOutputs(MegaMacerator.get(1))

                .eut(RECIPE_ZPM)
                .duration(20 * 300)
                .addTo(assembler);
        }

        // Hephaestus' Atelier
        if (isCraftingEnabled(TST_HephaestusAtelier.class)) {
            GTValues.RA
                .stdBuilder()
                .metadata(RESEARCH_ITEM, ItemList.Machine_Multi_Furnace.get(1))
                .metadata(SCANNING, scanningLV(8 * HOURS))
                .itemInputs(
                    ItemList.Machine_Multi_Furnace.get(64),
                    ItemList.Casing_HeatProof.get(64),
                    ItemList.Casing_FrostProof.get(64),
                    new ItemStack[]{
                        ItemList.Casing_Coil_AwakenedDraconium.get(64),
                        ItemList.Casing_Coil_Infinity.get(16),
                        ItemList.Casing_Coil_Hypogen.get(4),
                        ItemList.Casing_Coil_Eternal.get(1),
                    },

                    eM_Hollow.get(64),
                    ItemList.Field_Generator_UHV.get(16),
                    ItemList.Electric_Pump_UHV.get(64),
                    ItemList.Conveyor_Module_UHV.get(64),

                    new Object[]{OrePrefixes.circuit.get(Materials.UHV), 32},
                    HighEnergyFlowCircuit.get(64),
                    HighEnergyFlowCircuit.get(64),
                    HighEnergyFlowCircuit.get(64),

                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Osmiridium, 64),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Invar, 64),
                    GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUHV, 16)
                )
                .fluidInputs(
                    new FluidStack(solderPlasma, 144 * 128),
                    Materials.CosmicNeutronium.getMolten(144 * 64),
                    Materials.UUMatter.getFluid(1000 * 64),
                    Materials.SuperCoolant.getFluid(1000 * 64)
                )
                .itemOutputs(GTCMItemList.HephaestusAtelier.get(1))
                .eut(RECIPE_UEV)
                .duration(20 * 600)
                .addTo(assemblyLine);
        }

        // Deployed Nano Core
        if (isCraftingEnabled(TST_DeployedNanoCore.class) && isCraftingEnabled(GT_TileEntity_SpaceScaler.class)) {
            TST_RecipeBuilder
                .builder()
                .itemInputs(
                    GTUtility.copyAmountUnsafe(512, ItemList.NanoForge.get(1)),
                    Materials.Universium.getNanite(64),
                    GTUtility.copyAmountUnsafe(128, Materials.Eternity.getNanite(1)),
                    GTUtility.copyAmountUnsafe(1024, Materials.TranscendentMetal.getNanite(1)),

                    SpaceScaler.get(64),
                    GravitationalLens.get(1024),
                    AnnihilationConstrainer.get(1024),
                    DysonSphereFrameComponent.get(1024),

                    PerfectLapotronCrystal.get(2048),
                    GTUtility.copyAmountUnsafe(1024, ItemList.Field_Generator_UMV.get(1)),
                    GTUtility.copyAmountUnsafe(2048, ItemList.Emitter_UMV.get(1)),
                    GTUtility.copyAmountUnsafe(4096, GTOreDictUnificator.get(OrePrefixes.circuit, Materials.UXV, 1)),

                    StellarConstructionFrameMaterial.get(2048),
                    GTUtility.copyAmountUnsafe(4096, GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Eternity, 1))
                )
                .fluidInputs(
                    Materials.MHDCSM.getMolten(144 * 256),
                    Materials.UUMatter.getFluid(2000000),
                    Materials.ExcitedDTSC.getFluid(1000000),
                    GGMaterial.shirabon.getMolten(144 * 8192),

                    Materials.Neutronium.getMolten(144 * 524288),
                    Materials.CosmicNeutronium.getMolten(144 * 524288),
                    Materials.NaquadahAlloy.getMolten(144 * 524288)
                )
                .itemOutputs(GTCMItemList.DeployedNanoCore.get(1))
                .eut(2000000000)
                .duration(20 * 775500)
                .addTo(MiracleTopRecipeMap);
        }

        // CoreDeviceOfHumanPowerGenerationFacility
        if (isCraftingEnabled(TST_CoreDeviceOfHumanPowerGenerationFacility.class)) {
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(10),
                    ItemList.FluidHeaterUV.get(64),
                    ItemList.Electric_Pump_UV.get(64),

                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Iridium, 64),
                    new Object[]{OrePrefixes.circuit.get(Materials.SuperconductorUHV), 32},
                    HighEnergyFlowCircuit.get(32),

                    GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUV, 64)
                )
                .fluidInputs(new FluidStack(solderPlasma, 144 * 64))
                .itemOutputs(GTCMItemList.CoreDeviceOfHumanPowerGenerationFacility.get(1))
                .eut(RECIPE_UV)
                .duration(20 * 900)
                .addTo(assembler);
        }

        // StarcoreMiner
        if (isCraftingEnabled(TST_StarcoreMiner.class)) {
            GTValues.RA
                .stdBuilder()
                .metadata(RESEARCH_ITEM, GTOreDictUnificator.get(OrePrefixes.toolHeadDrill, Materials.Infinity, 1))
                .metadata(SCANNING, scanningLV(8 * HOURS))
                .itemInputs(
                    new ItemStack(GregTechAPI.sBlockCasingsSE, 64),
                    GTUtility.copyAmountUnsafe(64, voidminer[2]),
                    ItemMiningDrones.DroneTiers.UEV.get(18),
                    SpaceWarper.get(18),

                    ItemList.EnergisedTesseract.get(64),
                    ItemList.Electric_Motor_UEV.get(64),
                    ItemList.Field_Generator_UEV.get(48),
                    ItemList.Sensor_UEV.get(64),

                    new Object[]{OrePrefixes.circuit.get(Materials.UIV), 64},
                    HighEnergyFlowCircuit.get(64),
                    eM_Power.get(64),
                    GTOreDictUnificator.get(OrePrefixes.wireGt16, Materials.SuperconductorUEV, 64)
                )
                .fluidInputs(
                    new FluidStack(solderPlasma, 144 * 1024),
                    Materials.Quantium.getMolten(144 * 1024),
                    Materials.UUMatter.getFluid(1000 * 2048),
                    GGMaterial.metastableOganesson.getMolten(144 * 512)
                )
                .itemOutputs(GTCMItemList.StarcoreMiner.get(1))
                .eut(RECIPE_UIV)
                .duration(20 * 7200)
                .addTo(assemblyLine);

        }

        // TST Disassembler
        if (isCraftingEnabled(TST_Disassembler.class)) {
            GTValues.RA
                .stdBuilder()
                .metadata(RESEARCH_ITEM, ItemList.Machine_LV_Assembler.get(1))
                .metadata(SCANNING, scanningLV(8 * HOURS))
                .itemInputs(
                    AssemblingMachineUHV.get(64),
                    ItemList.Field_Generator_UHV.get(16),
                    ItemList.Electric_Pump_UHV.get(64),
                    ItemList.Conveyor_Module_UHV.get(64),

                    ItemList.Robot_Arm_UHV.get(64),
                    ItemList.Robot_Arm_UHV.get(64),
                    ItemList.Robot_Arm_UHV.get(64),
                    ItemList.Robot_Arm_UHV.get(64),

                    eM_Power.get(64),
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.CosmicNeutronium, 16),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Osmiridium, 16)
                )
                .fluidInputs(
                    new FluidStack(solderPlasma, 144 * 64 * 16),
                    Materials.UUMatter.getFluid(1000 * 128),
                    Materials.SuperCoolant.getFluid(1000 * 128 * 6)
                )
                .itemOutputs(GTCMItemList.Disassembler.get(1))
                .eut(RECIPE_UEV)
                .duration(20 * 3600)
                .addTo(assemblyLine);
        }

        // Large Canner
        if (isCraftingEnabled(TST_LargeCanner.class)) {
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(10),
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.NaquadahAlloy, 16),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.TungstenSteel, 16),

                    ItemList.CanningMachineZPM.get(32),
                    new Object[]{OrePrefixes.circuit.get(Materials.SuperconductorUHV), 16},
                    ItemList.Electric_Pump_ZPM.get(16),

                    ItemList.Conveyor_Module_ZPM.get(8),
                    GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorZPM, 16)
                )
                .fluidInputs(Materials.SolderingAlloy.getMolten(144 * 64))
                .itemOutputs(GTCMItemList.LargeCanner.get(1))
                .eut(RECIPE_UV)
                .duration(20 * 300)
                .addTo(assembler);
        }

        // Lightning Spire
        if (isCraftingEnabled(GTCM_LightningSpire.class)){
            GTValues.RA.stdBuilder()
                .itemInputs(
                    GregtechItemList.GTPP_Casing_IV.get(1),
                    GregtechItemList.Energy_Core_EV.get(4),
                    ItemList.Emitter_IV.get(2),
                    ItemList.Sensor_IV.get(2),
                    ItemList.Field_Generator_HV.get(4),
                    MaterialsAlloy.NITINOL_60.getGear(4),
                    MaterialsElements.getInstance().GERMANIUM.getBolt(16),
                    MaterialsAlloy.NICHROME.getFineWire(16),
                    MaterialsAlloy.NICHROME.getCable16(1)
                )
                .fluidInputs(
                    Materials.RubberSilicone.getMolten(2304)
                )
                .itemOutputs(GTCMItemList.LightningSpire.get(1))
                .eut(RECIPE_IV)
                .duration(20 * 120)
                .addTo(assembler);
        }

        if (isCraftingEnabled(TST_MegaStoneBreaker.class)) {
            GTValues.RA
                .stdBuilder()
                .metadata(RESEARCH_ITEM, ItemList.Boldarnator.get(1))
                .metadata(SCANNING, scanningLV(8 * HOURS))
                .itemInputs(
                    ItemList.Hull_UEV.get(4),
                    ItemList.RockBreakerZPM.get(16),
                    ItemList.Boldarnator.get(64),
                    GTOreDictUnificator.get(OrePrefixes.pipeLarge, Materials.ZPM, 64),

                    GTOreDictUnificator.get(OrePrefixes.plateSuperdense, Materials.CosmicNeutronium, 1),
                    GTOreDictUnificator.get(OrePrefixes.plateSuperdense, Materials.Bedrockium, 1),
                    GTOreDictUnificator.get(OrePrefixes.plateSuperdense, Materials.NaquadahAlloy, 1),
                    GTOreDictUnificator.get(OrePrefixes.plateSuperdense, Materials.SuperconductorZPMBase, 1),

                    ExtraUtilitiesNodeUpgrade2,
                    ExtraUtilitiesNodeUpgrade2,
                    ExtraUtilitiesNodeUpgrade2,
                    ExtraUtilitiesNodeUpgrade2,

                    getModItem(Mods.ExtraUtilities.ID, "block_bedrockium", 64, 0),
                    getModItem(Mods.ExtraUtilities.ID, "block_bedrockium", 64, 0),
                    getModItem(Mods.ExtraUtilities.ID, "block_bedrockium", 64, 0),
                    getModItem(Mods.ExtraUtilities.ID, "block_bedrockium", 64, 0)
                )
                .fluidInputs(
                    GGMaterial.adamantiumAlloy.getMolten(9216),
                    Materials.Lava.getFluid(2_000_000_000),
                    Materials.Water.getFluid(2_000_000_000)
                )
                .itemOutputs(GTCMItemList.MegaStoneBreaker.get(1))
                .eut(RECIPE_UV)
                .duration(20 * 120)
                .addTo(assemblyLine);
        }

        if (isCraftingEnabled(MM_DimensionallyTranscendentMatterPlasmaForgePrototypeMK2.class) && isCraftingEnabled(TST_MiracleDoor.class)) {
            GTValues.RA
                .stdBuilder()
                .metadata(RESEARCH_ITEM, MiracleDoor.get(1))
                .metadata(SCANNING, scanningLV(24 * HOURS))
                .itemInputs(
                    eM_Teleportation.get(64),
                    ItemList.Machine_Multi_PlasmaForge.get(64),
                    ItemRefer.Compact_Fusion_Coil_T4.get(64),
                    GTOreDictUnificator.get(OrePrefixes.wireGt16, Materials.SuperconductorUMV, 64),

                    AnnihilationConstrainer.get(64),
                    SpaceWarper.get(64),
                    SpaceWarper.get(64),
                    AnnihilationConstrainer.get(64),

                    ItemList.Emitter_UMV.get(64),
                    ItemList.Field_Generator_UMV.get(64),
                    ItemList.Field_Generator_UMV.get(64),
                    ItemList.Emitter_UMV.get(64),

                    AdvancedHighPowerCoilBlock.get(64),
                    ZPM6.get(64),
                    GravitationalLens.get(64),
                    AdvancedHighPowerCoilBlock.get(64)
                )
                .fluidInputs(
                    Materials.DTR.getFluid(2_000_000_000),
                    Materials.Eternity.getMolten(144 * 524288),
                    GGMaterial.shirabon.getMolten(144 * 524288),
                    Materials.SpaceTime.getMolten(144 * 2097152)
                )
                .itemOutputs(GTCMItemList.DimensionallyTranscendentMatterPlasmaForgePrototypeMK2.get(1))
                .eut(RECIPE_UXV)
                .duration(20 * 3600 * 24)
                .addTo(assemblyLine);
        }

        if (isCraftingEnabled(MM_LargeNeutronOscillator.class)) {
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    GTUtility.copyAmountUnsafe(64, Loaders.NA),
                    HiC_T5.get(64),
                    ItemRefer.Compact_Fusion_Coil_T3.get(8),
                    new Object[]{OrePrefixes.circuit.get(Materials.UIV), 8}
                )
                .fluidInputs(
                    MaterialsAlloy.BLACK_TITANIUM.getFluidStack(144 * 514),
                    GGMaterial.metastableOganesson.getMolten(144 * 514),
                    GGMaterial.dalisenite.getMolten(144 * 514)
                )
                .itemOutputs(GTCMItemList.LargeNeutronOscillator.get(1))
                .specialValue(3)
                .eut(RECIPE_UEV)
                .duration(20 * 600)
                .addTo(GoodGeneratorRecipeMaps.preciseAssemblerRecipes);
        }

        if (TST_IndistinctTentacle.isPrototypeCraftingEnabled() && isCraftingEnabled(TST_IndistinctTentacle.class)) {
            TST_RecipeBuilder
                .builder()
                .itemInputs(
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.MHDCSM, 64),
                    GTCMItemList.PerfectExecutionCore.get(1),
                    GTCMItemList.IndistinctTentacle.get(16),
                    AdvancedHighPowerCoilBlock.get(64),

                    GTUtility.copyAmountUnsafe(16384, ItemList.EnergisedTesseract.get(1)),
                    StellarConstructionFrameMaterial.get(512),
                    DysonSphereFrameComponent.get(512),
                    AnnihilationConstrainer.get(512),
                    GTUtility.copyAmountUnsafe(1024, GTOreDictUnificator.get(OrePrefixes.circuit, Materials.UXV, 1)),
                    GTUtility.copyAmountUnsafe(1024, eM_Ultimate_Containment_Advanced.get(1))
                )
                .fluidInputs(
                    Materials.UUMatter.getFluid(2_000_000_000),
                    Materials.Eternity.getMolten(144 * 524288),
                    Materials.Universium.getMolten(144 * 524288),
                    Materials.SpaceTime.getMolten(144 * 524288)
                )
                .itemOutputs(GTCMItemList.IndistinctTentaclePrototypeMK2.get(1))
                .eut(RECIPE_MAX)
                .duration(20 * 3600 * 24)
                .addTo(GTCMRecipe.AssemblyLineWithoutResearchRecipeMap);
        }

        if (isCraftingEnabled(MM_MassFabricatorGenesis.class)) {
            GTValues.RA
                .stdBuilder()
                .metadata(RESEARCH_ITEM, ItemList.MassFabricatorUMV.get(1))
                .metadata(SCANNING, scanningLV(24 * HOURS))
                .itemInputs(
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.SpaceTime, 64),
                    Industrial_MassFab.get(64),
                    ZPM3.get(64),
                    getCircuits(Materials.UXV, 64),

                    ItemList.Field_Generator_UMV.get(64),
                    ItemList.Field_Generator_UMV.get(64),
                    ItemList.Emitter_UMV.get(64),
                    ItemList.Emitter_UMV.get(64),

                    Laser_Lens_Special.get(64),
                    Laser_Lens_Special.get(64),
                    Laser_Lens_Special.get(64),
                    Laser_Lens_Special.get(64),

                    HighEnergyFlowCircuit.get(64),
                    Machine_Multi_Transformer.get(64),
                    GTOreDictUnificator.get(OrePrefixes.wireGt16, Materials.SuperconductorUMV, 64),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.SpaceTime, 64)
                )
                .fluidInputs(
                    Materials.Space.getMolten(144 * 256),
                    Materials.Time.getMolten(144 * 256),
                    MaterialsElements.STANDALONE.HYPOGEN.getFluidStack(144 * 1024),
                    Materials.CosmicNeutronium.getMolten(144 * 2048)
                )
                .itemOutputs(GTCMItemList.MassFabricatorGenesis.get(1))
                .eut(RECIPE_UMV)
                .duration(20 * 3600)
                .addTo(assemblyLine);
        }

        // SteamBasicGenerator

        if (isCraftingEnabled(TST_SteamBasicGenerator.class)) {
            addCraftingRecipe(
                GTCMItemList.SteamBasicGenerator.get(1),
                new Object[]{"ABA", "CDC", "FGF",
                    'A', MaterialsAlloy.TUMBAGA.getRotor(1),
                    'B', OrePrefixes.cableGt04.get(Materials.Lead),
                    'C', ItemList.Generator_Steam_Turbine_LV.get(1),
                    'D', ItemList.Hull_LV.get(1),
                    'F', OrePrefixes.plateQuintuple.get(Materials.Steel),
                    'G', ItemList.Hatch_Input_LV.get(1)
                });
        }

        // UniversalGenerator

        if (isCraftingEnabled(TST_UniversalGenerator.class)) {
            addCraftingRecipe(
                GTCMItemList.UniversalGenerator.get(1),
                new Object[]{"ABA", "BDB", "FGF",
                    'A', ItemList.Robot_Arm_LV.get(1),
                    'B', OrePrefixes.rotor.get(Materials.Steel),
                    'D', ItemList.Hull_LV.get(1),
                    'F', ItemList.Electric_Piston_LV.get(1),
                    'G', OrePrefixes.cableGt04.get(Materials.Tin)
                });
        }

        // LargeSolarBoiler

        if (isCraftingEnabled(TST_LargeSolarBoiler.class)) {
            addCraftingRecipe(
                GTCMItemList.LargeSolarBoiler.get(1),
                new Object[]{"AAA", "BCB", "DED",
                    'A', ItemList.ReinforcedGlass.get(1),
                    'B', OrePrefixes.plateQuintuple.get(Materials.Silver),
                    'C', ItemList.Machine_Bronze_Boiler_Solar,
                    'D', OrePrefixes.pipeLarge.get(Materials.Bronze),
                    'E', OrePrefixes.gearGt.get(Materials.Bronze),
                });
        }

        // Nether Interface
        if (isCraftingEnabled(TST_NetherInterface.class)) {
            // Controller
            ItemStack teleporter = getModItem(
                gregtech.api.enums.Mods.EnderIO.ID, "blockTransceiver", 4,
                getModItem(ic2.core.IC2.MODID, "blockMachine2", 4, new ItemStack(Blocks.obsidian, 64)));
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(10),
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Obsidian, 16),
                    teleporter,

                    ItemList.Field_Generator_LuV.get(4),
                    new Object[]{OrePrefixes.circuit.get(Materials.ZPM), 16},
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Netherite, 16)
                )
                .fluidInputs(Materials.HellishMetal.getMolten(144 * 64))
                .itemOutputs(GTCMItemList.NetherInterface.get(1))
                .eut(TierEU.RECIPE_LuV)
                .duration(20 * 360)
                .addTo(assembler);
        }

        // SuperWaterPurifier
        if (isCraftingEnabled(TST_SuperWaterPurifier.class)) {
            final int waterGradeCount = 100_000_000;
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    ItemList.Machine_Multi_PurificationUnitClarifier.get(1),
                    ItemList.Machine_Multi_PurificationUnitOzonation.get(1),
                    ItemList.Machine_Multi_PurificationUnitFlocculator.get(1),
                    ItemList.Machine_Multi_PurificationUnitPhAdjustment.get(1),
                    ItemList.Machine_Multi_PurificationUnitPlasmaHeater.get(1),
                    ItemList.Machine_Multi_PurificationUnitUVTreatment.get(1),
                    ItemList.Machine_Multi_PurificationUnitDegasifier.get(1),
                    ItemList.Machine_Multi_PurificationUnitParticleExtractor.get(1),
                    setStackSize(GTOreDictUnificator.get(OrePrefixes.circuit, Materials.UXV, 1),1_000),
                    setStackSize(GTOreDictUnificator.get(OrePrefixes.circuit, Materials.UMV, 1), 1_000))
                .fluidInputs(
                    Materials.Grade1PurifiedWater.getFluid(waterGradeCount),
                    Materials.Grade2PurifiedWater.getFluid(waterGradeCount),
                    Materials.Grade3PurifiedWater.getFluid(waterGradeCount),
                    Materials.Grade4PurifiedWater.getFluid(waterGradeCount),
                    Materials.Grade5PurifiedWater.getFluid(waterGradeCount),
                    Materials.Grade6PurifiedWater.getFluid(waterGradeCount),
                    Materials.Grade7PurifiedWater.getFluid(waterGradeCount),
                    Materials.Grade8PurifiedWater.getFluid(waterGradeCount),
                    Materials.StableBaryonicMatter.getFluid(waterGradeCount / 10))
                .itemOutputs(SuperWaterPurifier.get(1))
                .eut(TierEU.RECIPE_UXV)
                .duration(20 * 36_000)
                .addTo(MiracleTopRecipeMap);
        }

        // Integrated Assembly Matrix
        if (isCraftingEnabled(TST_IntegratedAssemblyMatrix.class)) {
            TTRecipeAdder.addResearchableAssemblylineRecipe(
                GTCMItemList.ResearchOnAAL.get(1),
                64_000,
                32,
                800_000,
                4,
                new Object[]{
                    GGItemList.AdvAssLine.get(16),
                    ItemList.Electric_Pump_UHV.get(64),
                    ItemList.Robot_Arm_UHV.get(64),
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Infinity, 64),

                    HighEnergyFlowCircuit.get(64),
                    ItemList.Field_Generator_UHV.get(64),
                    ItemList.Field_Generator_UHV.get(64),
                    HighEnergyFlowCircuit.get(64),

                    ItemList.Conveyor_Module_UHV.get(64),
                    eM_Hollow.get(64),
                    eM_Hollow.get(64),
                    ItemList.Conveyor_Module_UHV.get(64),

                    GTOreDictUnificator.get(OrePrefixes.plate, RadoxPolymer, 64),
                    ItemList.Circuit_Chip_Biocell.get(64),
                    ItemList.Circuit_Chip_Biocell.get(64),
                    GTOreDictUnificator.get(OrePrefixes.plate, RadoxPolymer, 64)
                },
                new FluidStack[]{
                    MUTATED_LIVING_SOLDER.getFluidStack(144 * 128),
                    GGMaterial.preciousMetalAlloy.getMolten(144 * 128),
                    Materials.SuperCoolant.getFluid(1000 * 512),
                    Materials.UUMatter.getFluid(1000 * 512)
                },
                GTCMItemList.IntegratedAssemblyMatrix.get(1),
                20 * 1800,
                (int) RECIPE_UEV
            );
        }

        // Mega Solar Panel Factory
        if (isCraftingEnabled(TST_MegaSolarPanelFactory.class)) {
            TTRecipeAdder.addResearchableAssemblylineRecipe(
                ItemList.SolarFactory.get(1),
                6_400_000,
                32000,
                1_600_000,
                4,
                new Object[]{
                    ItemList.SolarFactory.get(64),
                    ItemList.SolarFactory.get(64),
                    DysonSphereFrameComponent.get(32),
                    Materials.Gold.getNanite(64),

                    eM_Ultimate_Containment.get(32),
                    eM_Spacetime.get(4),
                    ItemList.Field_Generator_UMV.get(64),
                    NHItemList.CircuitUMV.get(32)
                },
                new FluidStack[]{
                    MUTATED_LIVING_SOLDER.getFluidStack(144 * 12800),
                    MaterialPool.ConcentratedUUMatter.getFluidOrGas(144),
                },
                GTCMItemList.MegaSolarPanelFactory.get(1),
                20 * 1800,
                (int) RECIPE_UMV
            );
        }

        // Mega Digester
        if (isCraftingEnabled(TST_MegaDigester.class)) {
            GTValues.RA.stdBuilder()
                .metadata(RESEARCH_ITEM, GTUtility.copyAmount(1, LanthItemList.DIGESTER))
                .metadata(SCANNING, new Scanning(25_600 * SECONDS, RECIPE_IV))
                .itemInputs(
                    GTUtility.copyAmount(64, LanthItemList.DIGESTER),
                    tectech.thing.CustomItemList.Machine_BuckConverter_LuV.get(32),
                    ItemList.Super_Tank_IV.get(32),
                    ItemList.Field_Generator_LuV.get(64),
                    ItemList.Emitter_LuV.get(64),
                    ItemList.Sensor_LuV.get(64),
                    ItemList.Electric_Pump_LuV.get(64),
                    ItemList.FluidRegulator_LuV.get(64),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Endium, 64),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Osmium, 64),
                    ItemList.TaHfCNanofibers.get(64),
                    new Object[] { OrePrefixes.circuit.get(Materials.ZPM), 64 })
                .fluidInputs(
                    MaterialsAlloy.INDALLOY_140.getFluidStack(128_000),
                    Materials.Osmiridium.getMolten(96_000),
                    Materials.VanadiumGallium.getMolten(96_000))
                .itemOutputs(GTCMItemList.MegaDigester.get(1))
                .eut(RECIPE_LuV)
                .duration(600 * SECONDS)
                .addTo(AssemblyLine);
        }

        // MegaNqReactor
        if (isCraftingEnabled(TST_MegaNqReactor.class)) {
            GTValues.RA
                .stdBuilder()
                .metadata(RESEARCH_ITEM, ItemList.LargeNaquadahReactor.get(1))
                .metadata(SCANNING, scanningLV(24 * HOURS))
                .itemInputs(
                    ItemList.LargeNaquadahReactor.get(64),
                    ItemList.LargeNaquadahReactor.get(64),
                    ItemList.LargeNaquadahReactor.get(64),
                    ItemList.LargeNaquadahReactor.get(64),

                    new Object[] { OrePrefixes.circuit.get(Materials.UIV), 16 },
                    new Object[] { OrePrefixes.circuit.get(Materials.UIV), 16 },
                    new Object[] { OrePrefixes.circuit.get(Materials.UIV), 16 },
                    new Object[] { OrePrefixes.circuit.get(Materials.UIV), 16 },

                    Laser_Lens_Special.get(16),
                    GTOreDictUnificator.get(OrePrefixes.plateSuperdense, Materials.Duranium, 1),
                    GTOreDictUnificator.get(OrePrefixes.plateSuperdense, Materials.Duranium, 1),
                    Laser_Lens_Special.get(16),

                    new ItemStack(GregTechAPI.sBlockCasings8, 64, 3),
                    new ItemStack(GregTechAPI.sBlockCasings8, 64, 3),
                    new ItemStack(GregTechAPI.sBlockCasings8, 64, 3),
                    new ItemStack(GregTechAPI.sBlockCasings8, 64, 3))
                .fluidInputs(
                    Materials.StableBaryonicMatter.getFluid(256_000),
                    MUTATED_LIVING_SOLDER.getFluidStack(32_000),
                    new FluidStack(MaterialsElements.STANDALONE.HYPOGEN.getFluid(), 1_000))
                .itemOutputs(MegaNqReactor.get(1))
                .eut(RECIPE_UIV)
                .duration(20 * 400)
                .addTo(AssemblyLine);
        }

        // Precise High Energy Photonic Quantum Master
        if (isCraftingEnabled(GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster.class)) {
            GTValues.RA.stdBuilder()
                .itemInputs(
                    eM_Power.get(4),
                    getModItem("gregtech", "gt.blockmachines", 8, 10932),
                    WerkstoffMaterialPool.CeriumDopedLutetiumAluminiumGarnet.get(OrePrefixes.lens, 64),
                    getModItem(GTPlusPlus.ID, "MU-metaitem.01", 1, 32105),
                    ItemList.Emitter_UV.get(5),
                    ItemList.Field_Generator_UV.get(1),
                    new Object[]{OrePrefixes.circuit.get(Materials.SuperconductorUHV), 4},
                    GTUtility.copyAmountUnsafe(64, Ic2Items.iridiumPlate),
                    GTUtility.getIntegratedCircuit(10))
                .fluidInputs(Materials.SolderingAlloy.getMolten(144 * 128))
                .itemOutputs(GTCMItemList.PreciseHighEnergyPhotonicQuantumMaster.get(1))

                .eut(RECIPE_UHV)
                .duration(20 * 120)
                .addTo(assembler);
        }

        // Big Bro Array
        if (isCraftingEnabled(TST_BigBroArray.class)) {
            GTValues.RA.stdBuilder()
                .itemInputs(
                    GTCMItemList.ResearchOnAncientPA.get(16),
                    ItemList.Robot_Arm_IV.get(32),
                    ItemList.Emitter_IV.get(32),
                    ItemList.Field_Generator_IV.get(32),

                    GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorIV, 64),
                    GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorIV, 64),
                    GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorIV, 64),
                    GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorIV, 64))
                .fluidInputs(MaterialsAlloy.NITINOL_60.getFluidStack(24576))
                .itemOutputs(GTCMItemList.BigBroArray.get(1))
                .eut(TierEU.RECIPE_IV)
                .duration(20 * 1200)
                .addTo(assembler);
        }

        // Manufacturing Center
        if (isCraftingEnabled(TST_ManufacturingCenter.class)) {
            GTModHandler.addCraftingRecipe(GTCMItemList.ManufacturingCenter.get(1), new Object[]{
                "AhA",
                "BHB",
                "CdC",
                'A', MaterialsAlloy.STABALLOY.getPlate(1),
                'B', Materials.StainlessSteel.getPlates(1),
                'C', MaterialsAlloy.ZIRCONIUM_CARBIDE.getPlate(1),
                'H', ItemList.Hull_IV,
            });
        }

        // Astral Computing Array
        if (isCraftingEnabled(TST_Computer.class)) {
            GTValues.RA
                .stdBuilder()
                .metadata(RESEARCH_ITEM, Machine_Multi_Computer.get(1))
                .metadata(SCANNING, scanningLV(114514 * 20))
                .itemInputs(
                    Machine_Multi_Computer.get(64),
                    Machine_Multi_Computer.get(64),
                    Machine_Multi_Computer.get(64),
                    Machine_Multi_Computer.get(64),
                    HiC_T5.get(64),
                    HiC_T5.get(64),
                    NHItemList.CircuitUIV.get(64),
                    NHItemList.CircuitUIV.get(64),
                    ItemList.Sensor_UEV.get(64),
                    ItemList.Field_Generator_UEV.get(64),
                    Materials.Silver.getNanite(64),
                    ItemList.Gravistar.get(64),
                    new ItemStack(TTCasingsContainer.sBlockCasingsTT, 64, 1),
                    new ItemStack(TTCasingsContainer.sBlockCasingsTT, 64, 1),
                    new ItemStack(TTCasingsContainer.sBlockCasingsTT, 64, 2),
                    new ItemStack(TTCasingsContainer.sBlockCasingsTT, 64, 2)
                )
                .fluidInputs(Materials.Tin.getPlasma(14400), Materials.SuperCoolant.getFluid(4000000), Materials.Infinity.getMolten(114514))
                .itemOutputs(AstralComputingArray.get(1))
                .eut(RECIPE_UEV * 3)
                .duration(20 * 1000)
                .addTo(AssemblyLine);
        }

        // Ball Lightning
        if (isCraftingEnabled(TST_BallLightning.class)) {
            GTValues.RA
                .stdBuilder()
                .metadata(RESEARCH_ITEM, ItemList.IndustrialArcFurnace.get(1))
                .metadata(SCANNING, scanningLV(8 * HOURS))
                .itemInputs(
                    HighPowerRadiationProofCasing.get(64),
                    ItemList.IndustrialArcFurnace.get(64),
                    ArcFurnaceUEV.get(16),
                    ArcFurnaceUEV.get(16),

                    GTPP_Casing_UHV.get(64),
                    new ItemStack(ItemRegistry.bw_realglas, 16, 7),
                    ItemRefer.Field_Restriction_Coil_T2.get(32),
                    ItemList.Field_Generator_UEV.get(16),

                    ItemList.Robot_Arm_UEV.get(32),
                    new Object[]{OrePrefixes.circuit.get(Materials.UEV), 64},
                    new Object[]{OrePrefixes.circuit.get(Materials.UEV), 64},
                    GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.SuperconductorUEV, 16),

                    HighEnergyFlowCircuit.get(64),
                    HighEnergyFlowCircuit.get(64),
                    HighEnergyFlowCircuit.get(64),
                    HighEnergyFlowCircuit.get(64)
                )
                .fluidInputs(
                    WerkstoffLoader.Oganesson.getFluidOrGas(2000 * 1000),
                    MaterialsElements.STANDALONE.CELESTIAL_TUNGSTEN.getFluidStack(144 * 64 * 64),
                    RadoxPolymer.getMolten(144 * 64 * 16),
                    Materials.ExcitedDTEC.getFluid(1000 * 16)
                )
                .itemOutputs(BallLightning.get(1))
                .eut(RECIPE_UEV)
                .duration(20 * 1800)
                .addTo(assemblyLine);
        }

        // Incompact Cyclotron
        if (isCraftingEnabled(TST_IncompactCyclotron.class)) {
            GTValues.RA
                .stdBuilder()
                .metadata(RESEARCH_ITEM, COMET_Cyclotron.get(1))
                .metadata(SCANNING, scanningLV(2 * HOURS))
                .itemInputs(
                    ItemList.Hull_UEV.get(64),
                    ItemList.BeamCrafter.get(64),
                    ItemList.Casing_Coil_Infinity.get(8),
                    Laser_Lens_Special.get(4),

                    ItemList.Field_Generator_UHV.get(16),
                    ItemRefer.HiC_T5.get(32),
                    new Object[]{OrePrefixes.circuit.get(Materials.UEV), 16},
                    GGMaterial.enrichedNaquadahAlloy.get(OrePrefixes.plateDense,16),

                    GTOreDictUnificator.get(OrePrefixes.gearGt,Materials.NaquadahAlloy,16),
                    GTOreDictUnificator.get(OrePrefixes.screw,Materials.NaquadahAlloy,64)

                )
                .fluidInputs(
                    Materials.NaquadahAlloy.getMolten(144 * 256),
                    FluidRegistry.getFluidStack("cryotheum", 1_000_000),
                    MaterialsElements.STANDALONE.HYPOGEN.getFluidStack(144 * 2)
                )
                .itemOutputs(IncompactCyclotron.get(1))
                .eut(RECIPE_UEV)
                .duration(20 * 900)
                .addTo(assemblyLine);
        }

        // Swelegfyr Blast Furnace
        if (isCraftingEnabled(TST_SwelegfyrBlastFurnace.class)) {
            GTValues.RA
                .stdBuilder()
                .metadata(RESEARCH_ITEM, GregtechItemList.Machine_Adv_BlastFurnace.get(1))
                .metadata(SCANNING, scanningLV(30 * MINUTES))
                .itemInputs(
                    GregtechItemList.Machine_Adv_BlastFurnace.get(64),
                    GregtechItemList.Machine_Adv_BlastFurnace.get(64),
                    GregtechItemList.Machine_Adv_BlastFurnace.get(64),
                    GregtechItemList.Machine_Adv_BlastFurnace.get(64),

                    ItemList.Electric_Pump_UV.get(8),
                    ItemList.Conveyor_Module_UV.get(16),
                    new Object[] { OrePrefixes.circuit.get(Materials.UHV), 32},
                    new Object[] { OrePrefixes.circuit.get(Materials.UV), 64},

                    HighEnergyFlowCircuit.get(64),
                    ItemList.Circuit_Chip_QPIC.get(32),
                    GTOreDictUnificator.get(OrePrefixes.wireGt08,Materials.SuperconductorUV,16),
                    GTOreDictUnificator.get(OrePrefixes.plateSuperdense,Materials.Neutronium,4)
                )
                .fluidInputs(
                    MaterialsAlloy.INDALLOY_140.getFluidStack(144 * 16),
                    MaterialsAlloy.BLACK_TITANIUM.getFluidStack(144 * 64),
                    WerkstoffLoader.Oganesson.getFluidOrGas(1000 * 8)
                )
                .itemOutputs(GTCMItemList.SwelegfyrBlastFurnace.get(1))
                .eut(RECIPE_UHV)
                .duration(20 * 120)
                .addTo(assemblyLine);
        }

        // Eye of Wood
        if (isCraftingEnabled(TST_EyeOfWood.class)) {
            addCraftingRecipe(
                GTCMItemList.EyeOfWood.get(1),
                new Object[]{"ABA", "BCB", "ABA",
                    'A', new ItemStack(Blocks.brick_block),
                    'B', "plankWood",
                    'C', GTCMItemList.PrimitiveMansSpaceTimeDistortionDevice.get(1)
                });
        }

        // Advanced Circuit Assembly Line
        if (isCraftingEnabled(TST_AdvCircuitAssemblyLine.class)) {
            GTValues.RA
                .stdBuilder()
                .metadata(RESEARCH_ITEM, ItemRegistry.cal)
                .metadata(SCANNING, scanningLV(HOURS))
                .itemInputs(
                    copyAmount(16,ItemRegistry.cal),
                    new Object[] {OrePrefixes.circuit.get(Materials.ZPM), 16},
                    new Object[] {OrePrefixes.circuit.get(Materials.LuV), 32},
                    new Object[] {OrePrefixes.circuit.get(Materials.IV), 64},

                    ItemList.Automation_ChestBuffer_ZPM.get(1)
                )
                .fluidInputs(
                    MaterialsAlloy.INDALLOY_140.getFluidStack(144 * 18),
                    Materials.Lubricant.getFluid(1000 * 8),
                    GGMaterial.adamantiumAlloy.getMolten(144 * 64)
                )
                .itemOutputs(GTCMItemList.AdvCircuitAssemblyLine.get(1))
                .eut(RECIPE_ZPM)
                .duration(20 * 900)
                .addTo(assemblyLine);
        }

        // Ore Processing Factory
        if (isCraftingEnabled(TST_OreProcessingFactory.class)) {
            GTValues.RA
                .stdBuilder()
                .metadata(RESEARCH_ITEM, ItemList.IntegratedOreFactory.get(1))
                .metadata(SCANNING, scanningLV(16 * HOURS))
                .itemInputs(
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.CosmicNeutronium, 64),
                    ItemList.IntegratedOreFactory.get(64),
                    new Object[]{OrePrefixes.circuit.get(Materials.UIV), 64},
                    GTOreDictUnificator.get(OrePrefixes.rotor, Materials.Neutronium, 64),

                    ItemList.Electric_Motor_UEV.get(64),
                    ItemList.Electric_Pump_UEV.get(16),
                    ItemList.Conveyor_Module_UEV.get(16),
                    ItemList.Robot_Arm_UEV.get(16),

                    Materials.Neutronium.getNanite(16),
                    GTOreDictUnificator.get(OrePrefixes.pipeHuge, Materials.Infinity, 16),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Neutronium, 64),
                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Iridium, 64),

                    GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.StainlessSteel, 64),
                    eM_Power.get(64),
                    GTOreDictUnificator.get(OrePrefixes.wireGt16, Materials.SuperconductorUEV, 64)
                )
                .fluidInputs(
                    new FluidStack(solderPlasma, 144 * 512),
                    Materials.TungstenSteel.getMolten(144 * 1024),
                    Materials.Neutronium.getMolten(144 * 1024),
                    Materials.Osmiridium.getMolten(144 * 1024)
                )
                .itemOutputs(OreProcessingFactory.get(1))
                .eut(RECIPE_UEV)
                .duration(20 * 1800)
                .addTo(AssemblyLine);
        }

        // Bee Engineer
        if (isCraftingEnabled(TST_BeeEngineer.class)) {
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    GTUtility.getIntegratedCircuit(10),
                    GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Bronze, 64),
                    getModItem(Forestry.ID, "alveary", 64, 0),

                    ItemList.Field_Generator_LuV.get(4),
                    ItemList.Electric_Pump_LuV.get(16),
                    ItemList.Conveyor_Module_LuV.get(16),

                    GTOreDictUnificator.get(OrePrefixes.wireFine, Materials.Plutonium241, 64),
                    new Object[]{OrePrefixes.circuit.get(Materials.SuperconductorUHV), 16}
                )
                .fluidInputs(Materials.Honey.getFluid(1000 * 256))
                .itemOutputs(GTCMItemList.BeeEngineer.get(1))
                .eut(RECIPE_ZPM)
                .duration(20 * 300)
                .addTo(assembler);
        }

        // Space Apiary Module
        if (isCraftingEnabled(TST_SpaceApiary.class)) {
            final IRecipeMap SpaceAssembler = IGRecipeMaps.spaceAssemblerRecipes;

            // t1
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    ItemList.Machine_IndustrialApiary.get(64),
                    ItemList.Machine_IndustrialApiary.get(64),
                    ItemList.Machine_IndustrialApiary.get(64),
                    ItemList.Machine_IndustrialApiary.get(64),

                    ItemList.IndustrialApiary_Upgrade_Acceleration_8_Upgraded.get(64),
                    ItemList.IndustrialApiary_Upgrade_Acceleration_8_Upgraded.get(64),
                    ItemList.IndustrialApiary_Upgrade_Acceleration_8_Upgraded.get(64),
                    ItemList.IndustrialApiary_Upgrade_Acceleration_8_Upgraded.get(64),

                    ItemList.Field_Generator_UHV.get(16),
                    ItemList.Conveyor_Module_UHV.get(16),
                    ItemList.Robot_Arm_UHV.get(16),
                    ItemList.Electric_Pump_UHV.get(16),

                    new Object[]{OrePrefixes.circuit.get(Materials.UEV), 64}
                )
                .fluidInputs(
                    Materials.UUMatter.getFluid(1000 * 128),
                    Materials.Honey.getFluid(1000 * 256)
                )
                .itemOutputs(GTCMItemList.SpaceApiaryT1.get(1))
                .specialValue(1)
                .eut(RECIPE_UHV)
                .duration(20 * 300)
                .addTo(SpaceAssembler);

            // t2
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    ItemList.Machine_IndustrialApiary.get(64),
                    ItemList.Machine_IndustrialApiary.get(64),
                    ItemList.Machine_IndustrialApiary.get(64),
                    ItemList.Machine_IndustrialApiary.get(64),

                    ItemList.IndustrialApiary_Upgrade_Acceleration_8_Upgraded.get(64),
                    ItemList.IndustrialApiary_Upgrade_Acceleration_8_Upgraded.get(64),
                    ItemList.IndustrialApiary_Upgrade_Acceleration_8_Upgraded.get(64),
                    ItemList.IndustrialApiary_Upgrade_Acceleration_8_Upgraded.get(64),

                    ItemList.Field_Generator_UEV.get(16),
                    ItemList.Conveyor_Module_UEV.get(16),
                    ItemList.Robot_Arm_UEV.get(16),
                    ItemList.Electric_Pump_UEV.get(16),

                    new Object[]{OrePrefixes.circuit.get(Materials.UIV), 64}
                )
                .fluidInputs(
                    Materials.UUMatter.getFluid(1000 * 256),
                    Materials.Honey.getFluid(1000 * 512)
                )
                .itemOutputs(GTCMItemList.SpaceApiaryT2.get(1))
                .specialValue(1)
                .eut(RECIPE_UEV)
                .duration(20 * 600)
                .addTo(SpaceAssembler);

            // t3
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    ItemList.Machine_IndustrialApiary.get(64),
                    ItemList.Machine_IndustrialApiary.get(64),
                    ItemList.Machine_IndustrialApiary.get(64),
                    ItemList.Machine_IndustrialApiary.get(64),

                    ItemList.IndustrialApiary_Upgrade_Acceleration_8_Upgraded.get(64),
                    ItemList.IndustrialApiary_Upgrade_Acceleration_8_Upgraded.get(64),
                    ItemList.IndustrialApiary_Upgrade_Acceleration_8_Upgraded.get(64),
                    ItemList.IndustrialApiary_Upgrade_Acceleration_8_Upgraded.get(64),

                    ItemList.Field_Generator_UIV.get(16),
                    ItemList.Conveyor_Module_UIV.get(16),
                    ItemList.Robot_Arm_UIV.get(16),
                    ItemList.Electric_Pump_UIV.get(16),

                    GTOreDictUnificator.get(OrePrefixes.circuit, Materials.UMV, 64)
                )
                .fluidInputs(
                    Materials.UUMatter.getFluid(1000 * 512),
                    Materials.Honey.getFluid(1000 * 1024)
                )
                .itemOutputs(GTCMItemList.SpaceApiaryT3.get(1))
                .specialValue(2)
                .eut(RECIPE_UIV)
                .duration(20 * 1200)
                .addTo(SpaceAssembler);

            // t4
            GTValues.RA
                .stdBuilder()
                .itemInputs(
                    ItemList.Machine_IndustrialApiary.get(64),
                    ItemList.Machine_IndustrialApiary.get(64),
                    ItemList.Machine_IndustrialApiary.get(64),
                    ItemList.Machine_IndustrialApiary.get(64),

                    ItemList.IndustrialApiary_Upgrade_Acceleration_8_Upgraded.get(64),
                    ItemList.IndustrialApiary_Upgrade_Acceleration_8_Upgraded.get(64),
                    ItemList.IndustrialApiary_Upgrade_Acceleration_8_Upgraded.get(64),
                    ItemList.IndustrialApiary_Upgrade_Acceleration_8_Upgraded.get(64),

                    ItemList.Field_Generator_UMV.get(16),
                    ItemList.Conveyor_Module_UMV.get(16),
                    ItemList.Robot_Arm_UMV.get(16),
                    ItemList.Electric_Pump_UMV.get(16),

                    GTOreDictUnificator.get(OrePrefixes.circuit, Materials.UXV, 64)
                )
                .fluidInputs(
                    Materials.UUMatter.getFluid(1000 * 1024),
                    Materials.Honey.getFluid(1000 * 2048)
                )
                .itemOutputs(GTCMItemList.SpaceApiaryT4.get(1))
                .specialValue(3)
                .eut(RECIPE_UMV)
                .duration(20 * 2400)
                .addTo(SpaceAssembler);

        }
        // spotless:on
    }
}
