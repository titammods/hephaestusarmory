package com.titammods.hephaestus_armory.event;

import com.titammods.hephaestus_armory.HephaestusArmory;
import com.titammods.hephaestus_armory.armor.ArmorEnchantments;
import com.titammods.hephaestus_armory.armor.ModifiableArmorItem;
import com.titammods.hephaestus_tools.tools.helper.ToolEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;

import java.util.List;

@EventBusSubscriber(modid = HephaestusArmory.MOD_ID)
public class ArmorEnchantmentEvents {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEnchantments(GetEnchantmentLevelEvent event) {
        if (!(event.getStack().typeHolder().value() instanceof ModifiableArmorItem)) return;
        ItemEnchantments.Mutable enchantments = event.getEnchantments();
        for (Holder<Enchantment> enchantment : List.copyOf(enchantments.keySet())) {
            if (!event.isTargetting(enchantment)) continue;
            int level = enchantments.getLevel(enchantment);
            int limited = ToolEnchantments.limit(enchantment, level);
            if (limited < level) enchantments.set(enchantment, limited);
        }
        if (event.getStack() instanceof ItemStack stack) {
            for (ResourceKey<Enchantment> upgraded : ArmorEnchantments.UPGRADES.keySet()) {
                if (!event.isTargetting(upgraded)) continue;
                int granted = ArmorEnchantments.granted(stack, upgraded);
                event.getHolder(upgraded).ifPresent(holder -> enchantments.set(holder, granted));
            }
        }
    }
}
