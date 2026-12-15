package com.Nxer.TwistSpaceTechnology.recipe.machineRecipe.expanded;

import static fox.spiteful.avaritia.items.LudicrousItems.bigPearl;
import static gregtech.api.enums.TierEU.RECIPE_LV;
import static gregtech.api.enums.TierEU.RECIPE_LuV;
import static thaumcraft.common.config.ConfigBlocks.blockCosmeticSolid;
import static thaumcraft.common.config.ConfigItems.itemEldritchObject;
import static thaumcraft.common.config.ConfigItems.itemEssence;
import static thaumcraft.common.config.ConfigItems.itemJarNode;
import static thaumcraft.common.config.ConfigItems.itemShard;
import static thaumcraft.common.config.ConfigItems.itemWandCasting;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.Nxer.TwistSpaceTechnology.common.api.ModBlocksHandler;
import com.Nxer.TwistSpaceTechnology.common.recipeMap.GTCMRecipe;
import com.Nxer.TwistSpaceTechnology.common.recipeMap.metadata.IndustrialMagicMatrixRecipeIndexKey;
import com.Nxer.TwistSpaceTechnology.system.Thaumcraft.TCRecipeTools;
import com.Nxer.TwistSpaceTechnology.util.TSTArrayUtils;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.rewrites.TST_ItemID;

import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.interfaces.IRecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTUtility;
import thaumcraft.api.aspects.AspectList;

public class IndustrialMagicMatrixRecipePool {

    protected Collection<TST_ItemID> itemsUnconsumed = new HashSet<>();
    protected Map<TST_ItemID, Integer> recipeSeparationMap = new HashMap<>();

    protected void prepare() {
        itemsUnconsumed.add(TST_ItemID.create(new ItemStack(bigPearl)));

        recipeSeparationMap.put(TST_ItemID.create(blockCosmeticSolid), 11);
    }

    /**
     * Turn input item list to correct items for IMM recipe.
     *
     * @param origin Itemstacks from TC Infusion Matrix recipe.
     * @return Items for IMM recipes.
     */
    protected ItemStack[] checkInputSpecial(ItemStack... origin) {
        for (int i = 0; i < origin.length; i++) {

            // check something should be set a unconsumed tag
            if (itemsUnconsumed.contains(TST_ItemID.create(origin[i]))) {
                origin[i].stackSize = 0;
            }

            // check gt materials
            ItemStack g = GTOreDictUnificator.get(origin[i]);
            if (g != null) {
                origin[i] = g;
            }

        }
        return origin;
    }

    protected Set<Item> skips;

    protected boolean shouldSkip(Item item) {
        if (null == skips) {
            skips = new HashSet<>();
            skips.add(itemJarNode);
            skips.add(itemWandCasting);

            if (Mods.ThaumicBases.isModLoaded()) {
                Item revolver = GameRegistry.findItem(Mods.ThaumicBases.ID, "revolver");
                if (null != revolver) {
                    skips.add(revolver);
                }
            }
            if (Mods.Gadomancy.isModLoaded()) {
                Item itemEtherealFamiliar = GameRegistry.findItem(Mods.Gadomancy.ID, "ItemEtherealFamiliar");
                if (null != itemEtherealFamiliar) {
                    skips.add(itemEtherealFamiliar);
                }
            }
            if (Mods.TinkerConstruct.isModLoaded()) {
                String[] tools = new String[] { "pickaxe", "shovel", "hatchet", "broadsword", "longsword", "rapier",
                    "dagger", "cutlass", "frypan", "battlesign", "chisel", "mattock", "scythe", "lumberaxe", "cleaver",
                    "hammer", "battleaxe", "excavator", "Shuriken", "ThrowingKnife", "Javelin", "ShortBow", "LongBow",
                    "Crossbow", "ArrowAmmo", "BoltAmmo" };

                for (String tool : tools) {
                    Item t = GameRegistry.findItem(Mods.TinkerConstruct.ID, tool);
                    if (null != t) {
                        skips.add(t);
                    }
                }
            }
        }

        return skips.contains(item);
    }

    public void loadRecipes() {
        TCRecipeTools.getInfusionCraftingRecipe();
        prepare();

        final IRecipeMap IIM = GTCMRecipe.IndustrialMagicMatrixRecipeMap;
        ArrayList<TCRecipeTools.InfusionCraftingRecipe> icr = TCRecipeTools.ICR;
        for (int i = 0; i < icr.size(); i++) {
            TCRecipeTools.InfusionCraftingRecipe Recipe = icr.get(i);
            if (shouldSkip(
                Recipe.getOutput()
                    .getItem()))
                continue;

            ItemStack Essence = new ItemStack(itemEssence);
            Essence.setItemDamage(1);
            // #tr tst.recipe.IndustrialMagicMatrixRecipeMap.input_aspects
            // # Recipe required Essentia
            // #zh_CN 配方所需源质
            Essence.setStackDisplayName(TSTUtils.tr("tst.recipe.IndustrialMagicMatrixRecipeMap.input_aspects"));
            setAspects(Essence, Recipe.getInputAspects());

            GTValues.RA.stdBuilder()
                .ignoreCollision()
                .clearInvalid()
                .special(Essence)
                .metadata(IndustrialMagicMatrixRecipeIndexKey.INSTANCE, i)
                .itemInputs(lateCheck(TST_ItemID.create(Recipe.getOutput()), checkInputSpecial(Recipe.getInputItem())))
                .itemOutputs(getOutputs(Recipe))
                .fluidInputs()
                .fluidOutputs()
                .duration(200 + Recipe.getInputItem().length * 20 + Math.min(Recipe.getAspectAmount(), 600))
                .eut(RECIPE_LuV)
                .addTo(IIM);
        }

        GTValues.RA.stdBuilder()
            .clearInvalid()
            .itemInputs(new ItemStack(blockCosmeticSolid, 8, 6), new ItemStack(itemShard, 1, 6))
            .itemOutputs(new ItemStack(ModBlocksHandler.BlockCrystalDeep.getLeft(), 8))
            .fluidInputs(Materials.Thaumium.getMolten(144))
            .duration(20)
            .eut(RECIPE_LV)
            .addTo(RecipeMaps.assemblerRecipes);
    }

    private static ItemStack[] getOutputs(TCRecipeTools.InfusionCraftingRecipe recipe) {
        ItemStack output = recipe.getOutput();
        if (output.getItem() == bigPearl) return new ItemStack[] { output };

        // Only pearls on the outer pedestals are returned. The central item is consumed.
        ItemStack pearls = new ItemStack(itemEldritchObject, 0, 3);
        for (ItemStack component : recipe.getComponents()) {
            if (component != null && pearls.isItemEqual(component)) pearls.stackSize += component.stackSize;
        }
        return pearls.stackSize == 0 ? new ItemStack[] { output } : new ItemStack[] { output, pearls };
    }

    public ItemStack[] lateCheck(TST_ItemID output, ItemStack... inputs) {
        if (recipeSeparationMap.containsKey(output)) {
            int tag = recipeSeparationMap.get(output);

            return TSTArrayUtils.concatToLast(ItemStack.class, inputs, GTUtility.getIntegratedCircuit(tag));

        }

        return inputs;
    }

    public void setAspects(ItemStack itemstack, AspectList aspects) {
        if (!itemstack.hasTagCompound()) {
            itemstack.setTagCompound(new NBTTagCompound());
        }

        aspects.writeToNBT(itemstack.getTagCompound());
    }

}
