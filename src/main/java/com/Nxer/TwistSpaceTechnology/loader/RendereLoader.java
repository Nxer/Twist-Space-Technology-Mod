package com.Nxer.TwistSpaceTechnology.loader;

import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.BlockEyeOfWoodRender;
import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.BlockPowerChair;

import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;

import com.Nxer.TwistSpaceTechnology.client.render.BallLightningRenderer;
import com.Nxer.TwistSpaceTechnology.client.render.ItemRenderers.EcoSphereItemRenderer;
import com.Nxer.TwistSpaceTechnology.client.render.ItemRenderers.EyeOfWoodRender;
import com.Nxer.TwistSpaceTechnology.client.render.ItemRenderers.PowerChairRenderer;
import com.Nxer.TwistSpaceTechnology.client.render.ItemRenderers.YamatoRenderer;
import com.Nxer.TwistSpaceTechnology.client.render.MeteorMinerRenderer;
import com.Nxer.TwistSpaceTechnology.client.render.StarContainmentRenderer;
import com.Nxer.TwistSpaceTechnology.client.render.TileEntityRenderer;
import com.Nxer.TwistSpaceTechnology.common.init.TstItems;

import fox.spiteful.avaritia.render.FancyHaloRenderer;

public class RendereLoader {

    public static IModelCustom PowerChairModel = null;
    public static IModelCustom YamatoModel = null;

    public static void init() {
        PowerChairModel = AdvancedModelLoader.loadModel(new ResourceLocation("gtnhcommunitymod:model/PowerChair.obj"));
        YamatoModel = AdvancedModelLoader.loadModel(new ResourceLocation("gtnhcommunitymod:model/Yamato.obj"));
        RendereLoader.registerItemRenderers();
        RendereLoader.registerTileEntityRenderers();
    }

    public static void registerItemRenderers() {
        MinecraftForgeClient.registerItemRenderer(TstItems.LifeEssenceSingularity, new FancyHaloRenderer());
        MinecraftForgeClient.registerItemRenderer(TstItems.DistilledWaterSingularity, new FancyHaloRenderer());
        MinecraftForgeClient.registerItemRenderer(TstItems.AirSingularity, new FancyHaloRenderer());
        MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(BlockEyeOfWoodRender), new EyeOfWoodRender());
        MinecraftForgeClient.registerItemRenderer(
            com.Nxer.TwistSpaceTechnology.common.block.BlockPowerChair.ItemBlockPowerChair
                .getItemFromBlock(BlockPowerChair),
            new PowerChairRenderer(PowerChairModel, new ResourceLocation("gtnhcommunitymod", "model/PowerChair.png")));
        MinecraftForgeClient.registerItemRenderer(
            TstItems.Yamato,
            new YamatoRenderer(YamatoModel, new ResourceLocation("gtnhcommunitymod", "model/Yamato.png")));
        MinecraftForgeClient.registerItemRenderer(TstItems.EcoSphereExecutionProtocol, new EcoSphereItemRenderer());
        MinecraftForgeClient.registerItemRenderer(TstItems.EcoSphereUpgrade, new EcoSphereItemRenderer());
    }

    public static void registerTileEntityRenderers() {
        new TileEntityRenderer(PowerChairModel, new ResourceLocation("gtnhcommunitymod", "model/PowerChair.png"));
        new MeteorMinerRenderer();
        new StarContainmentRenderer();
        new BallLightningRenderer();
    }
}
