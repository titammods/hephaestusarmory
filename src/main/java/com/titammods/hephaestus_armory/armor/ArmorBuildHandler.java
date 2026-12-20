package com.titammods.hephaestus_armory.armor;

import com.titammods.hephaestus_armory.material.ArmorMaterials;
import com.titammods.hephaestus_armory.material.ArmorStats;
import com.titammods.hephaestus_tools.materials.MaterialId;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits.TraitInstance;
import com.titammods.hephaestus_tools.materials.trait.TraitEntry;
import com.titammods.hephaestus_tools.materials.trait.TraitManager;
import com.titammods.hephaestus_tools.registry.ModComponents;
import com.titammods.hephaestus_tools.tools.nbt.ToolConstructionData;
import com.titammods.hephaestus_tools.tools.nbt.ToolConstructionData.ModifierEntry;
import com.titammods.hephaestus_tools.tools.nbt.ToolPropertiesData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.Equippable;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ArmorBuildHandler {

    public static final String ARMOR = "armor";
    public static final String TOUGHNESS = "armor_toughness";
    public static final String KNOCKBACK = "knockback_resistance";

    private ArmorBuildHandler() {}

    public static List<ArmorStats> partStats(List<MaterialId> materials, ArmorType type) {
        List<ArmorStats> out = new ArrayList<>();
        for (MaterialId id : materials) ArmorMaterials.stats(id, type).ifPresent(out::add);
        return out;
    }

    public static List<TraitInstance> traits(List<ArmorStats> parts) {
        Map<Identifier, Integer> levels = new LinkedHashMap<>();
        for (ArmorStats stats : parts) {
            for (TraitEntry trait : stats.traitEntries()) levels.merge(trait.id(), trait.level(), Integer::sum);
        }
        List<TraitInstance> out = new ArrayList<>();
        levels.forEach((id, level) -> TraitManager.getInstance().get(id).ifPresent(definition ->
                out.add(new TraitInstance(id, definition, Math.min(level, definition.maxLevel())))));
        return out;
    }

    public static ToolPropertiesData calculate(List<MaterialId> materials, ArmorType type) {
        return calculate(materials, type, List.of());
    }

    public static ToolPropertiesData calculate(List<MaterialId> materials, ArmorType type, List<ModifierEntry> modifiers) {
        List<ArmorStats> parts = partStats(materials, type);
        int count = Math.max(1, parts.size());
        float durability = 0, armor = 0, toughness = 0, knockback = 0, enchantability = 0;
        for (ArmorStats stats : parts) {
            durability += stats.durability();
            armor += stats.armor();
            toughness += stats.toughness();
            knockback += stats.knockbackResistance();
            enchantability += stats.enchantability();
        }
        List<String> traitIds = new ArrayList<>();
        for (TraitInstance trait : traits(parts)) traitIds.add(trait.id().toString());
        return ToolPropertiesData.builder()
                .durability(Math.max(1, Math.round(durability / count * ArmorModifiers.durabilityMultiplier(modifiers))))
                .enchantability(Math.max(1, Math.round(enchantability / count)))
                .stat(ARMOR, Math.max(0f, armor / count + ArmorModifiers.bonusArmor(modifiers)))
                .stat(TOUGHNESS, Math.max(0f, toughness / count + ArmorModifiers.bonusToughness(modifiers)))
                .stat(KNOCKBACK, Math.max(0f, knockback / count + ArmorModifiers.bonusKnockback(modifiers)))
                .traits(traitIds)
                .build();
    }

    public static void apply(ItemStack stack, ToolConstructionData construction, ArmorType type, int hash) {
        ToolPropertiesData properties = calculate(construction.materials(), type, construction.modifiers()).withMaterialsHash(hash);
        stack.set(ModComponents.TOOL_PROPERTIES.get(), properties);

        int durability = properties.getDurability();
        int damage = Math.max(0, Math.min(construction.damage(), durability));
        boolean broken = damage >= durability;
        stack.set(ModComponents.TOOL_CONSTRUCTION.get(), construction.withDamage(damage).withBroken(broken));
        stack.set(DataComponents.MAX_DAMAGE, durability);
        stack.set(DataComponents.DAMAGE, damage);
        stack.set(DataComponents.ENCHANTABLE, new Enchantable(Math.max(1, properties.getEnchantability())));
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, attributes(properties, type, broken, construction.modifiers()));
        Equippable equippable = equippable(stack, construction.materials());
        if (equippable != null) stack.set(DataComponents.EQUIPPABLE, equippable);
    }

    // The main plating's material may give the piece its own look; otherwise it keeps the item's plate asset.
    private static @Nullable Equippable equippable(ItemStack stack, List<MaterialId> materials) {
        Equippable base = stack.getItem().components().get(DataComponents.EQUIPPABLE);
        if (base == null || materials.isEmpty()) return base;
        Optional<ResourceKey<EquipmentAsset>> appearance = ArmorMaterials.appearance(materials.get(0));
        if (appearance.isEmpty()) return base;
        return new Equippable(base.slot(), base.equipSound(), appearance, base.cameraOverlay(), base.allowedEntities(),
                base.dispensable(), base.swappable(), base.damageOnHurt(), base.equipOnInteract(), base.canBeSheared(),
                base.shearingSound());
    }

    public static void setDamage(ItemStack stack, ArmorType type, int damage) {
        ToolConstructionData old = stack.get(ModComponents.TOOL_CONSTRUCTION.get());
        ToolPropertiesData properties = stack.get(ModComponents.TOOL_PROPERTIES.get());
        if (old == null || properties == null) return;
        int durability = properties.getDurability();
        int clamped = Math.max(0, Math.min(damage, durability));
        boolean broken = clamped >= durability;
        stack.set(ModComponents.TOOL_CONSTRUCTION.get(), old.withDamage(clamped).withBroken(broken));
        stack.set(DataComponents.DAMAGE, clamped);
        if (broken != old.broken()) stack.set(DataComponents.ATTRIBUTE_MODIFIERS, attributes(properties, type, broken, old.modifiers()));
    }

    public static ItemAttributeModifiers attributes(ToolPropertiesData properties, ArmorType type, boolean broken,
                                                    List<ModifierEntry> modifiers) {
        Identifier id = Identifier.withDefaultNamespace("armor." + type.getName());
        EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(type.getSlot());
        float scale = broken ? 0f : 1f;
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR,
                        new AttributeModifier(id, scale * properties.getStat(ARMOR, 0f),
                                AttributeModifier.Operation.ADD_VALUE), group)
                .add(Attributes.ARMOR_TOUGHNESS,
                        new AttributeModifier(id, scale * properties.getStat(TOUGHNESS, 0f),
                                AttributeModifier.Operation.ADD_VALUE), group);
        float knockback = scale * properties.getStat(KNOCKBACK, 0f);
        if (knockback > 0f) {
            builder.add(Attributes.KNOCKBACK_RESISTANCE,
                    new AttributeModifier(id, knockback, AttributeModifier.Operation.ADD_VALUE), group);
        }
        if (!broken) ArmorModifiers.addAttributes(builder, modifiers, type, group);
        return builder.build();
    }
}
