package com.titammods.hephaestus_armory.armor;

import com.titammods.hephaestus_armory.material.ArmorMaterials;
import com.titammods.hephaestus_armory.material.ArmorStats;
import com.titammods.hephaestus_tools.materials.Material;
import com.titammods.hephaestus_tools.materials.MaterialId;
import com.titammods.hephaestus_tools.materials.MaterialManager;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits.TraitInstance;
import com.titammods.hephaestus_tools.tools.helper.ToolTooltipBuilder;
import com.titammods.hephaestus_tools.tools.part.ToolPartItem;
import com.titammods.titamlib.tooltip.TooltipFormat;
import com.titammods.titamlib.tooltip.TooltipKey;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ArmorPartItem extends ToolPartItem {

    private final ArmorItem.Type armorType;

    public ArmorPartItem(Properties props, ArmorItem.Type armorType) {
        super(props, 0);
        this.armorType = armorType;
    }

    public ArmorItem.Type getArmorType() {
        return armorType;
    }

    public Optional<ArmorStats> getStats(MaterialId id) {
        if (id == null || id.isEmpty()) return Optional.empty();
        return ArmorMaterials.stats(id, armorType);
    }

    @Override
    public boolean accepts(MaterialId id) {
        return getStats(id).isPresent();
    }

    @Override
    public List<Component> materialStats(MaterialId id) {
        List<Component> out = new ArrayList<>();
        getStats(id).ifPresent(st -> {
            out.add(ToolTooltipBuilder.statLine("durability", ToolTooltipBuilder.num(st.durability()), ArmorStatDisplay.C_DURABILITY));
            out.add(ArmorStatDisplay.line("armor", st.armor(), ArmorStatDisplay.C_ARMOR));
            if (st.toughness() > 0f) out.add(ArmorStatDisplay.line("armor_toughness", st.toughness(), ArmorStatDisplay.C_TOUGHNESS));
            if (st.knockbackResistance() > 0f) {
                out.add(ArmorStatDisplay.line("knockback_resistance", st.knockbackResistance(), ArmorStatDisplay.C_KNOCKBACK));
            }
            out.add(ToolTooltipBuilder.statLine("enchantability", ToolTooltipBuilder.num(st.enchantability()), 0xFFFFFF));
        });
        return out;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        MaterialId mat = getMaterial(stack);
        if (mat.isEmpty()) {
            tooltip.add(Component.translatable("tooltip.hephaestus_tools.part.no_material")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        Material material = MaterialManager.getInstance().getMaterial(mat);
        int color = material != null ? material.color() & 0xFFFFFF : 0xFFFFFF;
        tooltip.add(Component.translatable("tooltip.hephaestus_tools.material",
                        Component.translatable(mat.translationKey())
                                .withStyle(s -> s.withColor(color)))
                .withStyle(ChatFormatting.GRAY));

        Optional<ArmorStats> found = getStats(mat);
        if (found.isEmpty()) {
            tooltip.add(Component.translatable("tooltip.hephaestus_armory.armor_part.no_stats")
                    .withStyle(ChatFormatting.RED));
            return;
        }
        ArmorStats stats = found.get();

        boolean shift = TooltipKey.SHIFT.isDown(flag);
        for (TraitInstance trait : ArmorBuildHandler.traits(List.of(stats))) {
            tooltip.add(ToolTooltipBuilder.traitName(trait).withStyle(ChatFormatting.DARK_AQUA));
            if (shift) {
                tooltip.add(TooltipFormat.description(Component.translatable(ToolTraits.descriptionKey(trait.id()))));
            }
        }

        if (shift) {
            tooltip.add(Component.empty());
            materialStats(mat).forEach(tooltip::add);
        } else {
            tooltip.add(Component.empty());
            tooltip.add(ToolTooltipBuilder.holdShift());
        }
    }
}
