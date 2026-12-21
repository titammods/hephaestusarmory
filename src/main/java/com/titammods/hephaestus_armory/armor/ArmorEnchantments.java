package com.titammods.hephaestus_armory.armor;

import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.Map;

public final class ArmorEnchantments {

    public static final Map<ResourceKey<Enchantment>, Identifier> UPGRADES = Map.of(
            Enchantments.PROTECTION, ArmorModifiers.PROTECTION,
            Enchantments.FIRE_PROTECTION, ArmorModifiers.FIRE_RESISTANCE,
            Enchantments.BLAST_PROTECTION, ArmorModifiers.BLAST_PROTECTION,
            Enchantments.PROJECTILE_PROTECTION, ArmorModifiers.PROJECTILE_PROTECTION,
            Enchantments.FEATHER_FALLING, ArmorModifiers.FEATHER_FALLING,
            Enchantments.THORNS, ArmorModifiers.THORNS,
            Enchantments.RESPIRATION, ArmorModifiers.RESPIRATION,
            Enchantments.AQUA_AFFINITY, ArmorModifiers.AQUA_AFFINITY,
            Enchantments.SWIFT_SNEAK, ArmorModifiers.SWIFT_SNEAK,
            Enchantments.DEPTH_STRIDER, ArmorModifiers.DEPTH_STRIDER);

    private ArmorEnchantments() {}

    public static int granted(ItemStack stack, ResourceKey<Enchantment> enchantment) {
        Identifier upgrade = UPGRADES.get(enchantment);
        if (upgrade == null || !ArmorEffects.isActive(stack)) return 0;
        return ArmorModifiers.level(ToolStack.getModifiers(stack), upgrade);
    }
}
