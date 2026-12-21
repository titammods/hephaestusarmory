package com.titammods.hephaestus_armory.armor;

import com.titammods.hephaestus_armory.material.ArmorMaterials;
import com.titammods.hephaestus_tools.api.item.IModifiable;
import com.titammods.hephaestus_tools.api.item.StatRow;
import com.titammods.hephaestus_tools.tools.nbt.ToolPropertiesData;
import com.titammods.hephaestus_armory.effect.PiglinNeutralEffect;
import com.titammods.hephaestus_armory.effect.PowderSnowWalkerEffect;
import com.titammods.hephaestus_armory.effect.WearReductionEffect;
import com.titammods.hephaestus_tools.materials.Material;
import com.titammods.hephaestus_tools.materials.MaterialId;
import com.titammods.hephaestus_tools.materials.MaterialManager;
import com.titammods.hephaestus_tools.tools.nbt.ToolConstructionData;
import com.titammods.hephaestus_tools.effect.types.IndestructibleEffect;
import com.titammods.hephaestus_tools.effect.ActiveEffect;
import com.titammods.hephaestus_tools.effect.ToolEffect;
import com.titammods.hephaestus_tools.table.ToolXp;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits.TraitInstance;
import com.titammods.hephaestus_tools.tools.helper.ToolEnchantments;
import com.titammods.hephaestus_tools.tools.helper.ToolTooltipBuilder;
import com.titammods.titamlib.tooltip.KeyedTooltip;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;

public class ModifiableArmorItem extends Item implements IModifiable {

    private final ArmorType armorType;

    public ModifiableArmorItem(Properties props, ArmorType armorType) {
        super(props);
        this.armorType = armorType;
    }

    public ArmorType getArmorType() {
        return armorType;
    }

    @Override
    public List<StatRow> statRows(ItemStack stack, ToolPropertiesData properties) {
        return ArmorStatDisplay.rows(properties);
    }

    @Override
    public List<Component> tooltipStats(ItemStack stack, ToolPropertiesData properties, boolean detailed) {
        return ArmorStatDisplay.tooltip(properties, detailed);
    }

    @Override
    public boolean recalculate(ItemStack stack, ToolConstructionData construction, int hash) {
        ArmorBuildHandler.apply(stack, construction, armorType, hash);
        return true;
    }

    @Override
    public int fingerprint(List<MaterialId> materials) {
        return ArmorMaterials.fingerprint(materials);
    }

    @Override
    public List<TraitInstance> partTraits(MaterialId material, int index) {
        return ArmorBuildHandler.traits(ArmorBuildHandler.partStats(List.of(material), armorType));
    }

    @Override
    public int repairPerMaterial(ItemStack tool, LivingEntity repairer, int base) {
        return base;
    }

    @Override
    public boolean isRepairMaterial(ItemStack tool, ItemStack stack) {
        for (MaterialId id : ToolStack.getMaterials(tool)) {
            Material material = MaterialManager.getInstance().getMaterial(id);
            if (material != null && material.ingredient().test(stack)) return true;
        }
        return false;
    }

    @Override
    public boolean makesPiglinsNeutral(ItemStack stack, LivingEntity wearer) {
        return hasEffect(stack, effect -> effect instanceof PiglinNeutralEffect);
    }

    @Override
    public boolean canWalkOnPowderedSnow(ItemStack stack, LivingEntity wearer) {
        return hasEffect(stack, effect -> effect instanceof PowderSnowWalkerEffect);
    }

    private static boolean hasEffect(ItemStack stack, Predicate<ToolEffect> test) {
        if (!ArmorEffects.isActive(stack)) return false;
        for (ActiveEffect active : ArmorEffects.collect(stack)) {
            if (test.test(active.effect())) return true;
        }
        return false;
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return !ToolEnchantments.isBanned(enchantment) && super.supportsEnchantment(stack, enchantment);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        ToolStack.refreshIfStale(stack);
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        if (!ToolStack.isInitialized(stack)) return super.getMaxDamage(stack);
        return ToolStack.getDurability(stack);
    }

    @Override
    public int getDamage(ItemStack stack) {
        if (!ToolStack.isInitialized(stack)) return super.getDamage(stack);
        return Math.min(ToolStack.getCurrentDamage(stack), getMaxDamage(stack));
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
        if (!ToolStack.isInitialized(stack)) {
            super.setDamage(stack, damage);
            return;
        }
        ToolStack.getProperties(stack);
        ArmorBuildHandler.setDamage(stack, armorType, damage);
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity, Consumer<Item> onBroken) {
        if (!ToolStack.isInitialized(stack) || amount <= 0) return amount;
        if (ToolStack.isBroken(stack)) return 0;
        if (entity != null && entity.hasInfiniteMaterials()) return 0;
        float skip = 0f;
        for (ActiveEffect active : ArmorEffects.collect(stack)) {
            if (active.effect() instanceof IndestructibleEffect) return 0;
            if (active.effect() instanceof WearReductionEffect wear) skip += wear.chance().get(active.level());
        }
        if (skip > 0f && (entity != null ? entity.getRandom().nextFloat() : Math.random()) < skip) return 0;
        int remaining = getMaxDamage(stack) - getDamage(stack);
        if (amount < remaining) return amount;
        setDamage(stack, getMaxDamage(stack));
        if (entity != null) entity.onEquippedItemBroken(this, armorType.getSlot());
        return 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        if (!ToolStack.isInitialized(stack)) {
            tooltip.accept(Component.translatable("tooltip.hephaestus_tools.no_material")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        for (TraitInstance trait : ArmorBuildHandler.traits(
                ArmorBuildHandler.partStats(ToolStack.getMaterials(stack), armorType))) {
            tooltip.accept(ToolTooltipBuilder.traitName(trait).withStyle(ChatFormatting.DARK_AQUA));
        }

        int lvl = ToolXp.getLevel(stack);
        Component rank = Component.translatable(ToolXp.rankKey(lvl));
        if (lvl >= ToolXp.MAX_LEVEL) {
            tooltip.accept(Component.empty().append(rank)
                    .append(Component.literal(" (Lv." + lvl + ") - MAX"))
                    .withStyle(ChatFormatting.AQUA));
        } else {
            int into = ToolXp.xpIntoLevel(stack);
            int need = ToolXp.xpForLevel(stack);
            tooltip.accept(Component.empty().append(rank)
                    .append(Component.literal(" (Lv." + lvl + ")"))
                    .withStyle(ChatFormatting.AQUA));
            tooltip.accept(Component.literal("XP: " + into + " / " + need)
                    .withStyle(ChatFormatting.DARK_AQUA));
        }

        Map<Identifier, Integer> bonus = enchantmentBonus(stack, context.registries());
        KeyedTooltip.select(flag,
                () -> KeyedTooltip.join(ToolTooltipBuilder.stats(stack, true, bonus), ToolTooltipBuilder.modifiers(stack, true, bonus)),
                () -> ToolTooltipBuilder.components(stack, this),
                () -> ToolTooltipBuilder.defaultInfo(stack, bonus)).forEach(tooltip);
    }

    private static Map<Identifier, Integer> enchantmentBonus(ItemStack stack, HolderLookup.@Nullable Provider registries) {
        Map<Identifier, Integer> bonus = new HashMap<>();
        if (registries == null) return bonus;
        HolderLookup.RegistryLookup<Enchantment> lookup = registries.lookupOrThrow(Registries.ENCHANTMENT);
        ItemEnchantments levels = stack.getAllEnchantments(lookup);
        ArmorEnchantments.UPGRADES.forEach((enchantment, upgrade) -> lookup.get(enchantment).ifPresent(holder -> {
            int extra = levels.getLevel(holder) - ArmorEnchantments.granted(stack, enchantment);
            if (extra != 0) bonus.put(upgrade, extra);
        }));
        return bonus;
    }
}
