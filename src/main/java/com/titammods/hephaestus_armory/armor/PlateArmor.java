package com.titammods.hephaestus_armory.armor;

import com.titammods.hephaestus_armory.HephaestusArmory;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class PlateArmor {

    public static final int DURABILITY_MULTIPLIER = 15;

    public static final TagKey<Item> REPAIR =
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(HephaestusArmory.MOD_ID, "plate_repair"));

    public static final ArmorMaterial.Layer PLATING =
            new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(HephaestusArmory.MOD_ID, "plate_plating"));
    public static final ArmorMaterial.Layer MALHA =
            new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(HephaestusArmory.MOD_ID, "plate_malha"));

    private static final DeferredRegister<ArmorMaterial> MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, HephaestusArmory.MOD_ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MATERIAL = MATERIALS.register("plate", () -> new ArmorMaterial(
            defense(2, 6, 5, 2),
            9,
            SoundEvents.ARMOR_EQUIP_IRON,
            () -> Ingredient.of(REPAIR),
            List.of(PLATING, MALHA),
            0F,
            0F));

    private PlateArmor() {}

    public static void register(IEventBus modBus) {
        MATERIALS.register(modBus);
    }

    public static ResourceLocation texture(ArmorMaterial.Layer layer, boolean inner) {
        String name = layer == MALHA ? "plate_malha" : "plate_plating";
        String folder = inner ? "humanoid_leggings" : "humanoid";
        return ResourceLocation.fromNamespaceAndPath(HephaestusArmory.MOD_ID, "textures/entity/equipment/" + folder + "/" + name + ".png");
    }

    private static Map<ArmorItem.Type, Integer> defense(int helmet, int chestplate, int leggings, int boots) {
        Map<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
        map.put(ArmorItem.Type.HELMET, helmet);
        map.put(ArmorItem.Type.CHESTPLATE, chestplate);
        map.put(ArmorItem.Type.LEGGINGS, leggings);
        map.put(ArmorItem.Type.BOOTS, boots);
        return map;
    }
}
