package com.titammods.hephaestus_armory.registry;

import com.titammods.hephaestus_armory.HephaestusArmory;
import com.titammods.hephaestus_armory.armor.ArmorPartItem;
import com.titammods.hephaestus_armory.armor.ModifiableArmorItem;
import com.titammods.hephaestus_armory.armor.PlateArmor;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class ArmoryItems {

    private ArmoryItems() {}

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(HephaestusArmory.MOD_ID);

    private static DeferredItem<ArmorPartItem> plating(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new ArmorPartItem(new Item.Properties(), type));
    }

    private static DeferredItem<ModifiableArmorItem> armor(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new ModifiableArmorItem(PlateArmor.MATERIAL, type,
                new Item.Properties().durability(type.getDurability(PlateArmor.DURABILITY_MULTIPLIER))));
    }

    private static DeferredItem<Item> simple(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    public static final DeferredItem<ArmorPartItem> HELMET_PLATING     = plating("helmet_plating", ArmorItem.Type.HELMET);
    public static final DeferredItem<ArmorPartItem> CHESTPLATE_PLATING = plating("chestplate_plating", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<ArmorPartItem> LEGGINGS_PLATING   = plating("leggings_plating", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<ArmorPartItem> BOOTS_PLATING      = plating("boots_plating", ArmorItem.Type.BOOTS);

    public static final DeferredItem<ModifiableArmorItem> PLATE_HELMET     = armor("plate_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<ModifiableArmorItem> PLATE_CHESTPLATE = armor("plate_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<ModifiableArmorItem> PLATE_LEGGINGS   = armor("plate_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<ModifiableArmorItem> PLATE_BOOTS      = armor("plate_boots", ArmorItem.Type.BOOTS);

    public static final DeferredItem<Item> HELMET_PLATING_CAST     = simple("helmet_plating_cast");
    public static final DeferredItem<Item> CHESTPLATE_PLATING_CAST = simple("chestplate_plating_cast");
    public static final DeferredItem<Item> LEGGINGS_PLATING_CAST   = simple("leggings_plating_cast");
    public static final DeferredItem<Item> BOOTS_PLATING_CAST      = simple("boots_plating_cast");

    public static final List<DeferredItem<ArmorPartItem>> PLATINGS = List.of(
            HELMET_PLATING, CHESTPLATE_PLATING, LEGGINGS_PLATING, BOOTS_PLATING);

    public static final List<DeferredItem<ModifiableArmorItem>> ARMORS = List.of(
            PLATE_HELMET, PLATE_CHESTPLATE, PLATE_LEGGINGS, PLATE_BOOTS);

    public static final List<DeferredItem<Item>> CASTS = List.of(
            HELMET_PLATING_CAST, CHESTPLATE_PLATING_CAST, LEGGINGS_PLATING_CAST, BOOTS_PLATING_CAST);
}
