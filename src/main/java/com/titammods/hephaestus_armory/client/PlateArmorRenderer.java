package com.titammods.hephaestus_armory.client;

import com.titammods.hephaestus_tools.client.ToolColorHandler;
import com.titammods.hephaestus_armory.armor.PlateArmor;
import com.titammods.hephaestus_armory.registry.ArmoryItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jspecify.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

public class PlateArmorRenderer implements IClientItemExtensions {

    public static final PlateArmorRenderer INSTANCE = new PlateArmorRenderer();

    private static @Nullable EntityModelSet models;
    private static final Map<ModelLayerLocation, Map<Model, SyncedArmorModel>> CACHE = new IdentityHashMap<>();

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

    // A material appearance replaces the plate asset; that asset brings its own textures for the vanilla armour model.
    private static boolean wearsPlate(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable == null || equippable.assetId().map(PlateArmor.ASSET::equals).orElse(true);
    }

    @Override
    public Model getHumanoidArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model original) {
        ModelLayerLocation layer = layerFor(itemStack);
        EntityModelSet modelSet = models;
        if (layer == null || modelSet == null || !wearsPlate(itemStack)) return original;
        HumanoidModel<?> source = original instanceof HumanoidModel<?> humanoid ? humanoid : null;
        return CACHE.computeIfAbsent(layer, k -> new IdentityHashMap<>())
                .computeIfAbsent(original, k -> new SyncedArmorModel(modelSet.bakeLayer(layer), source));
    }

    @Override
    public int getArmorLayerTintColor(ItemStack stack, EquipmentClientInfo.Layer layer, int layerIdx, int fallbackColor) {
        if (!wearsPlate(stack)) return IClientItemExtensions.super.getArmorLayerTintColor(stack, layer, layerIdx, fallbackColor);
        return ToolColorHandler.INSTANCE.getAnimatedColor(stack, layerIdx) | 0xFF000000;
    }
}
