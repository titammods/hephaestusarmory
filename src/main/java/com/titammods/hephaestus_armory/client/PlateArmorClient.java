package com.titammods.hephaestus_armory.client;

import com.titammods.hephaestus_armory.HephaestusArmory;
import com.titammods.hephaestus_tools.client.renderer.ToolItemRenderer;
import com.titammods.hephaestus_armory.registry.ArmoryItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import java.util.List;

@EventBusSubscriber(modid = HephaestusArmory.MOD_ID, value = Dist.CLIENT)
public class PlateArmorClient {

    private PlateArmorClient() {}

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(PlateArmorModel.HELMET, PlateArmorModel::createHelmetLayer);
        event.registerLayerDefinition(PlateArmorModel.CHESTPLATE, PlateArmorModel::createChestplateLayer);
        event.registerLayerDefinition(PlateArmorModel.LEGGINGS, PlateArmorModel::createLeggingsLayer);
        event.registerLayerDefinition(PlateArmorModel.BOOTS, PlateArmorModel::createBootsLayer);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(PlateArmorRenderer.INSTANCE, ArmoryItems.PLATE_HELMET.get(), ArmoryItems.PLATE_CHESTPLATE.get(),
                ArmoryItems.PLATE_LEGGINGS.get(), ArmoryItems.PLATE_BOOTS.get());
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        PlateArmorRenderer.bake(event.getEntityModels());
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        layers(ArmoryItems.PLATE_HELMET.get(), "plate_helmet");
        layers(ArmoryItems.PLATE_CHESTPLATE.get(), "plate_chestplate");
        layers(ArmoryItems.PLATE_LEGGINGS.get(), "plate_leggings");
        layers(ArmoryItems.PLATE_BOOTS.get(), "plate_boots");
    }

    private static void layers(Item item, String name) {
        String ns = BuiltInRegistries.ITEM.getKey(item).getNamespace();
        ToolItemRenderer.registerLayers(item, List.of(
                ns + ":item/armor/" + name + "_plating",
                ns + ":item/armor/" + name + "_malha"));
    }
}
