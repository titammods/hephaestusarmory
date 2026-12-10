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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class ArmorPartItem extends ToolPartItem {

    private static final int C_DURABILITY = 0x47CC47;
    private static final int C_ARMOR = 0x8FB8E8;
    private static final int C_TOUGHNESS = 0x6FD3C8;
    private static final int C_KNOCKBACK = 0xC8A86F;

    private final ArmorType armorType;

    public ArmorPartItem(Properties props, ArmorType armorType) {
        super(props, 0);
        this.armorType = armorType;
    }

    public ArmorType getArmorType() {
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
            out.add(ToolTooltipBuilder.statLine("durability", ToolTooltipBuilder.num(st.durability()), C_DURABILITY));
            out.add(ToolTooltipBuilder.statLine("armor", ToolTooltipBuilder.num(st.armor()), C_ARMOR));
            if (st.toughness() > 0f) {
                out.add(ToolTooltipBuilder.statLine("armor_toughness", ToolTooltipBuilder.num(st.toughness()), C_TOUGHNESS));
            }
            if (st.knockbackResistance() > 0f) {
                out.add(ToolTooltipBuilder.statLine("knockback_resistance", ToolTooltipBuilder.num(st.knockbackResistance()), C_KNOCKBACK));
            }
            out.add(ToolTooltipBuilder.statLine("enchantability", ToolTooltipBuilder.num(st.enchantability()), 0xFFFFFF));
        });
        return out;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        MaterialId mat = getMaterial(stack);
        if (mat.isEmpty()) {
            tooltip.accept(Component.translatable("tooltip.hephaestus_tools.part.no_material")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        Material material = MaterialManager.getInstance().getMaterial(mat);
        int color = material != null ? material.color() & 0xFFFFFF : 0xFFFFFF;
        tooltip.accept(Component.translatable("tooltip.hephaestus_tools.material",
                        Component.translatable(mat.translationKey())
                                .withStyle(s -> s.withColor(color)))
                .withStyle(ChatFormatting.GRAY));

        Optional<ArmorStats> found = getStats(mat);
        if (found.isEmpty()) {
            tooltip.accept(Component.translatable("tooltip.hephaestus_armory.armor_part.no_stats")
                    .withStyle(ChatFormatting.RED));
            return;
        }
        ArmorStats stats = found.get();

        boolean shift = TooltipKey.SHIFT.isDown(flag);
        for (TraitInstance trait : ArmorBuildHandler.traits(List.of(stats))) {
            tooltip.accept(ToolTooltipBuilder.traitName(trait).withStyle(ChatFormatting.DARK_AQUA));
            if (shift) {
                tooltip.accept(TooltipFormat.description(Component.translatable(ToolTraits.descriptionKey(trait.id()))));
            }
        }

        if (shift) {
            tooltip.accept(Component.empty());
            materialStats(mat).forEach(tooltip);
        } else {
            tooltip.accept(Component.empty());
            tooltip.accept(ToolTooltipBuilder.holdShift());
        }
    }
}
