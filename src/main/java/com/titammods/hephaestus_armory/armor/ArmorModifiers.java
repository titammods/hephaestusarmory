package com.titammods.hephaestus_armory.armor;

import com.titammods.hephaestus_armory.HephaestusArmory;
import com.titammods.hephaestus_tools.effect.ActiveEffect;
import com.titammods.hephaestus_tools.effect.ToolEffect;
import com.titammods.hephaestus_armory.effect.WornEffect;
import com.titammods.hephaestus_tools.table.ToolRole;
import com.titammods.hephaestus_tools.table.ToolUpgrade;
import com.titammods.hephaestus_tools.table.upgrade.UpgradeDefinition;
import com.titammods.hephaestus_tools.tools.nbt.ToolConstructionData.ModifierEntry;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ArmorModifiers {

    private static final String TOOLS_ID = "hephaestus_tools";

    public static final Identifier PROTECTION = id("protection");
    public static final Identifier FIRE_RESISTANCE = id("fire_resistance");
    public static final Identifier BLAST_PROTECTION = id("blast_protection");
    public static final Identifier PROJECTILE_PROTECTION = id("projectile_protection");
    public static final Identifier THORNS = id("thorns");
    public static final Identifier FORTIFIED = id("fortified");
    public static final Identifier PLATED = id("plated");
    public static final Identifier TOUGHENED = id("toughened");
    public static final Identifier PADDED = id("padded");
    public static final Identifier RESPIRATION = id("respiration");
    public static final Identifier AQUA_AFFINITY = id("aqua_affinity");
    public static final Identifier NIGHT_VISION = id("night_vision");
    public static final Identifier VITALITY = id("vitality");
    public static final Identifier SWIFT_SNEAK = id("swift_sneak");
    public static final Identifier SWIFTNESS = id("swiftness");
    public static final Identifier FEATHER_FALLING = id("feather_falling");
    public static final Identifier DEPTH_STRIDER = id("depth_strider");
    public static final Identifier LEAPING = id("leaping");
    public static final Identifier STEP_ASSIST = id("step_assist");

    public static final List<Identifier> ALL = List.of(
            PROTECTION, FIRE_RESISTANCE, BLAST_PROTECTION, PROJECTILE_PROTECTION, THORNS,
            FORTIFIED, PLATED, TOUGHENED, PADDED,
            RESPIRATION, AQUA_AFFINITY, NIGHT_VISION, VITALITY, SWIFT_SNEAK, SWIFTNESS,
            FEATHER_FALLING, DEPTH_STRIDER, LEAPING, STEP_ASSIST);

    public static final List<Identifier> PROTECTIONS = List.of(
            PROTECTION, FIRE_RESISTANCE, BLAST_PROTECTION, PROJECTILE_PROTECTION);

    private ArmorModifiers() {}

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(HephaestusArmory.MOD_ID, path);
    }

    public static Map<Identifier, UpgradeDefinition> definitions() {
        Map<Identifier, UpgradeDefinition> out = new LinkedHashMap<>();
        out.put(PROTECTION, UpgradeDefinition.scaling(EnumSet.of(ToolRole.ARMOR), 4, Items.IRON_BLOCK, 2).withIncompatible(otherProtections(PROTECTION)));
        out.put(FIRE_RESISTANCE, UpgradeDefinition.scaling(EnumSet.of(ToolRole.ARMOR), 4, Items.MAGMA_CREAM, 4).withIncompatible(otherProtections(FIRE_RESISTANCE)));
        out.put(BLAST_PROTECTION, UpgradeDefinition.scaling(EnumSet.of(ToolRole.ARMOR), 4, Items.OBSIDIAN, 4).withIncompatible(otherProtections(BLAST_PROTECTION)));
        out.put(PROJECTILE_PROTECTION, UpgradeDefinition.scaling(EnumSet.of(ToolRole.ARMOR), 4, Items.ARMADILLO_SCUTE, 2).withIncompatible(otherProtections(PROJECTILE_PROTECTION)));
        out.put(THORNS, UpgradeDefinition.scaling(EnumSet.of(ToolRole.ARMOR), 3, Items.CACTUS, 8));
        out.put(FORTIFIED, UpgradeDefinition.scaling(EnumSet.of(ToolRole.ARMOR), 5, Items.CRYING_OBSIDIAN, 4));
        out.put(PLATED, UpgradeDefinition.scaling(EnumSet.of(ToolRole.ARMOR), 3, Items.IRON_INGOT, 8));
        out.put(TOUGHENED, UpgradeDefinition.scaling(EnumSet.of(ToolRole.ARMOR), 3, Items.DIAMOND, 2));
        out.put(PADDED, UpgradeDefinition.scaling(EnumSet.of(ToolRole.ARMOR), 2, Items.WHITE_WOOL, 8));
        out.put(RESPIRATION, UpgradeDefinition.scaling(EnumSet.of(ToolRole.HELMET), 3, Items.PRISMARINE_CRYSTALS, 4));
        out.put(AQUA_AFFINITY, UpgradeDefinition.scaling(EnumSet.of(ToolRole.HELMET), 1, Items.HEART_OF_THE_SEA, 1));
        out.put(NIGHT_VISION, UpgradeDefinition.scaling(EnumSet.of(ToolRole.HELMET), 1, Items.GOLDEN_CARROT, 16));
        out.put(VITALITY, UpgradeDefinition.scaling(EnumSet.of(ToolRole.CHESTPLATE), 2, Items.GOLDEN_APPLE, 2));
        out.put(SWIFT_SNEAK, UpgradeDefinition.scaling(EnumSet.of(ToolRole.LEGGINGS), 3, Items.ECHO_SHARD, 2));
        out.put(SWIFTNESS, UpgradeDefinition.scaling(EnumSet.of(ToolRole.LEGGINGS), 3, Items.SUGAR, 16));
        out.put(FEATHER_FALLING, UpgradeDefinition.scaling(EnumSet.of(ToolRole.BOOTS), 4, Items.FEATHER, 8));
        out.put(DEPTH_STRIDER, UpgradeDefinition.scaling(EnumSet.of(ToolRole.BOOTS), 3, Items.NAUTILUS_SHELL, 1));
        out.put(LEAPING, UpgradeDefinition.scaling(EnumSet.of(ToolRole.BOOTS), 2, Items.RABBIT_FOOT, 2));
        out.put(STEP_ASSIST, UpgradeDefinition.scaling(EnumSet.of(ToolRole.BOOTS), 1, Items.SCAFFOLDING, 16));
        return out;
    }

    private static List<Identifier> otherProtections(Identifier protection) {
        return PROTECTIONS.stream().filter(id -> !id.equals(protection)).toList();
    }

    public static void addUpgrades(List<ToolUpgrade> registry) {
        definitions().forEach((id, definition) -> registry.add(new ToolUpgrade(id, "upgrade." + id.getNamespace() + "." + id.getPath(), definition,
                Identifier.fromNamespaceAndPath(TOOLS_ID, "textures/gui/forge_table/modifier_icon/modifier_" + id.getPath() + ".png"))));
    }

    public static Set<ToolRole> rolesFor(ArmorType type) {
        return switch (type) {
            case HELMET -> EnumSet.of(ToolRole.ARMOR, ToolRole.HELMET);
            case CHESTPLATE -> EnumSet.of(ToolRole.ARMOR, ToolRole.CHESTPLATE);
            case LEGGINGS -> EnumSet.of(ToolRole.ARMOR, ToolRole.LEGGINGS);
            case BOOTS -> EnumSet.of(ToolRole.ARMOR, ToolRole.BOOTS);
            default -> EnumSet.of(ToolRole.ARMOR);
        };
    }

    public static int level(List<ModifierEntry> modifiers, Identifier id) {
        for (ModifierEntry entry : modifiers) if (entry.id().equals(id)) return Math.max(0, entry.level());
        return 0;
    }

    public static float durabilityMultiplier(List<ModifierEntry> modifiers) {
        return 1f + 0.15f * level(modifiers, FORTIFIED);
    }

    public static float bonusArmor(List<ModifierEntry> modifiers) {
        return level(modifiers, PLATED);
    }

    public static float bonusToughness(List<ModifierEntry> modifiers) {
        return level(modifiers, TOUGHENED);
    }

    public static float bonusKnockback(List<ModifierEntry> modifiers) {
        return 0.05f * level(modifiers, PADDED);
    }

    public static void addAttributes(ItemAttributeModifiers.Builder builder, List<ModifierEntry> modifiers,
                                     ArmorType type, EquipmentSlotGroup group) {
        add(builder, modifiers, VITALITY, Attributes.MAX_HEALTH, 2f, AttributeModifier.Operation.ADD_VALUE, type, group);
        add(builder, modifiers, SWIFTNESS, Attributes.MOVEMENT_SPEED, 0.05f, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, type, group);
        add(builder, modifiers, LEAPING, Attributes.JUMP_STRENGTH, 0.08f, AttributeModifier.Operation.ADD_VALUE, type, group);
        add(builder, modifiers, STEP_ASSIST, Attributes.STEP_HEIGHT, 0.5f, AttributeModifier.Operation.ADD_VALUE, type, group);
    }

    private static void add(ItemAttributeModifiers.Builder builder, List<ModifierEntry> modifiers, Identifier modifier,
                            Holder<Attribute> attribute, float perLevel, AttributeModifier.Operation operation,
                            ArmorType type, EquipmentSlotGroup group) {
        int level = level(modifiers, modifier);
        if (level <= 0) return;
        Identifier id = id("armor_modifier." + modifier.getPath() + "." + type.getName());
        builder.add(attribute, new AttributeModifier(id, perLevel * level, operation), group);
    }

    public static List<ActiveEffect> effects(List<ModifierEntry> modifiers) {
        List<ActiveEffect> out = new ArrayList<>();
        effect(out, modifiers, NIGHT_VISION, new WornEffect(MobEffects.NIGHT_VISION, 0));
        return out;
    }

    private static void effect(List<ActiveEffect> out, List<ModifierEntry> modifiers, Identifier id,
                               ToolEffect effect) {
        int level = level(modifiers, id);
        if (level > 0) out.add(new ActiveEffect(effect, level));
    }
}
