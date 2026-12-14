package com.titammods.hephaestus_armory.armor;

import com.titammods.hephaestus_tools.api.item.StatRow;
import com.titammods.hephaestus_tools.tools.helper.ToolTooltipBuilder;
import com.titammods.hephaestus_tools.tools.nbt.ToolPropertiesData;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;

public class ArmorStatDisplay {

    public static final int C_DURABILITY = 0x47CC47;
    public static final int C_ARMOR = 0x8FB8E8;
    public static final int C_TOUGHNESS = 0x6FD3C8;
    public static final int C_KNOCKBACK = 0xC8A86F;

    private ArmorStatDisplay() {}

    public static List<StatRow> rows(ToolPropertiesData p) {
        return List.of(
                new StatRow(tools("durability"), tools("stat_durability"), tools("help_durability"),
                        p.getDurability(), true, true, false, true),
                new StatRow(armory("armor"), armory("stat_armor"), armory("help_armor"),
                        p.getStat(ArmorBuildHandler.ARMOR, 0f), false, false, true, false),
                new StatRow(armory("armor_toughness"), armory("stat_toughness"), armory("help_toughness"),
                        p.getStat(ArmorBuildHandler.TOUGHNESS, 0f), false, false, true, false),
                new StatRow(armory("knockback_resistance"), armory("stat_knockback"), armory("help_knockback"),
                        p.getStat(ArmorBuildHandler.KNOCKBACK, 0f), false, false, true, false),
                new StatRow(armory("enchantability"), armory("stat_enchantability"), armory("help_enchantability"),
                        p.getEnchantability(), true, false, false, false));
    }

    public static List<Component> tooltip(ToolPropertiesData p, boolean detailed) {
        List<Component> out = new ArrayList<>();
        out.add(line("armor", p.getStat(ArmorBuildHandler.ARMOR, 0f), C_ARMOR));
        float toughness = p.getStat(ArmorBuildHandler.TOUGHNESS, 0f);
        if (toughness > 0f) out.add(line("armor_toughness", toughness, C_TOUGHNESS));
        float knockback = p.getStat(ArmorBuildHandler.KNOCKBACK, 0f);
        if (knockback > 0f) out.add(line("knockback_resistance", knockback, C_KNOCKBACK));
        if (detailed) {
            out.add(ToolTooltipBuilder.statLine("enchantability",
                    Component.literal(Integer.toString(p.getEnchantability())), 0xFFFFFF));
        }
        return out;
    }

    public static Component line(String stat, float value, int rgb) {
        return ToolTooltipBuilder.statLine(Component.translatable("tool_stat.hephaestus_armory." + stat),
                ToolTooltipBuilder.num(value), rgb);
    }

    private static MutableComponent tools(String key) {
        return Component.translatable("gui.hephaestus_tools.build." + key);
    }

    private static MutableComponent armory(String key) {
        return Component.translatable("gui.hephaestus_armory.stats." + key);
    }
}
