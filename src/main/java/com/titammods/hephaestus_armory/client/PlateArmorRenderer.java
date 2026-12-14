package com.titammods.hephaestus_armory.client;

import com.titammods.hephaestus_armory.registry.ArmoryItems;
import com.titammods.hephaestus_tools.client.ToolColorHandler;
import com.titammods.hephaestus_tools.client.renderer.ToolItemRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

public class PlateArmorRenderer implements IClientItemExtensions {

    public static final PlateArmorRenderer INSTANCE = new PlateArmorRenderer();

    private static @Nullable EntityModelSet models;
    private static final Map<ModelLayerLocation, SyncedArmorModel> CACHE = new IdentityHashMap<>();

    private @Nullable BlockEntityWithoutLevelRenderer itemRenderer;

    private PlateArmorRenderer() {}

    public static void bake(EntityModelSet modelSet) {
        models = modelSet;
        CACHE.clear();
    }

    private static @Nullable ModelLayerLocation layerFor(ItemStack stack) {
        if (stack.is(ArmoryItems.PLATE_HELMET.get())) return PlateArmorModel.HELMET;
        if (stack.is(ArmoryItems.PLATE_CHESTPLATE.get())) return PlateArmorModel.CHESTPLATE;
        if (stack.is(ArmoryItems.PLATE_LEGGINGS.get())) return PlateArmorModel.LEGGINGS;
        if (stack.is(ArmoryItems.PLATE_BOOTS.get())) return PlateArmorModel.BOOTS;
        return null;
    }

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        if (itemRenderer == null) itemRenderer = new ToolItemRenderer();
        return itemRenderer;
    }

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack,
                                                  EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
        ModelLayerLocation layer = layerFor(itemStack);
        EntityModelSet modelSet = models;
        if (layer == null || modelSet == null) return original;
        return CACHE.computeIfAbsent(layer, k -> new SyncedArmorModel(modelSet.bakeLayer(k)));
    }

    @Override
    public int getArmorLayerTintColor(ItemStack stack, LivingEntity entity, ArmorMaterial.Layer layer,
                                      int layerIdx, int fallbackColor) {
        return ToolColorHandler.INSTANCE.getAnimatedColor(stack, layerIdx) | 0xFF000000;
    }
}
