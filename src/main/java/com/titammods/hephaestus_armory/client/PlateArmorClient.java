package com.titammods.hephaestus_armory.client;

import com.titammods.hephaestus_armory.HephaestusArmory;
import com.titammods.hephaestus_armory.registry.ArmoryItems;
import com.titammods.hephaestus_tools.client.PartColorHandler;
import com.titammods.hephaestus_tools.client.ToolColorHandler;
import com.titammods.hephaestus_tools.client.renderer.ToolItemRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

@EventBusSubscriber(modid = HephaestusArmory.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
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
        event.registerItem(PlateArmorRenderer.INSTANCE, items(ArmoryItems.ARMORS));
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(ToolColorHandler.INSTANCE, items(ArmoryItems.ARMORS));
        event.register(PartColorHandler.INSTANCE, items(ArmoryItems.PLATINGS));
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

    private static Item[] items(List<? extends DeferredItem<? extends Item>> list) {
        return list.stream().map(DeferredItem::get).toArray(Item[]::new);
    }

    private static void layers(Item item, String name) {
        String ns = BuiltInRegistries.ITEM.getKey(item).getNamespace();
        ToolItemRenderer.registerLayers(item, List.of(
                ns + ":item/armor/" + name + "_plating",
                ns + ":item/armor/" + name + "_malha"));
    }
}
