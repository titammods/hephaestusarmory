package com.titammods.hephaestus_armory.event;

import com.titammods.hephaestus_armory.HephaestusArmory;
import com.titammods.hephaestus_armory.armor.ModifiableArmorItem;
import com.titammods.hephaestus_tools.tools.helper.ToolEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;

import java.util.List;

// Plate armour follows Tools' enchantment limits, the same way Tools' own tools do.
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
    }
}
