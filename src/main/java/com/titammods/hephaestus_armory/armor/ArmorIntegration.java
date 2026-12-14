package com.titammods.hephaestus_armory.armor;

import com.titammods.hephaestus_armory.HephaestusArmory;
import com.titammods.hephaestus_armory.material.ArmorMaterials;
import com.titammods.hephaestus_tools.api.ToolsExtension;
import com.titammods.hephaestus_tools.materials.Material;
import com.titammods.hephaestus_armory.registry.ArmoryItems;
import com.titammods.hephaestus_tools.table.ToolRole;
import com.titammods.hephaestus_tools.table.ToolUpgrade;
import com.titammods.hephaestus_tools.tables.layout.ToolLayout;
import com.titammods.hephaestus_tools.tables.layout.ToolLayouts;
import com.titammods.hephaestus_tools.tools.helper.ToolBuildHandler;
import com.titammods.hephaestus_tools.tools.modifier.ModifierEffect;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class ArmorIntegration implements ToolsExtension {

    private static final String NS = HephaestusArmory.MOD_ID;

    private static List<ModifiableArmorItem> armors() {
        return List.of(ArmoryItems.PLATE_HELMET.get(), ArmoryItems.PLATE_CHESTPLATE.get(),
                ArmoryItems.PLATE_LEGGINGS.get(), ArmoryItems.PLATE_BOOTS.get());
    }

    private static List<ArmorPartItem> parts() {
        return List.of(ArmoryItems.HELMET_PLATING.get(), ArmoryItems.CHESTPLATE_PLATING.get(),
                ArmoryItems.LEGGINGS_PLATING.get(), ArmoryItems.BOOTS_PLATING.get());
    }

    @Override
    public void layouts(Consumer<ToolLayout> out) {
        List<ModifiableArmorItem> armors = armors();
        List<ArmorPartItem> parts = parts();
        String[] ids = {"plate_helmet", "plate_chestplate", "plate_leggings", "plate_boots"};
        for (int i = 0; i < ids.length; i++) {
            Item part = parts.get(i);
            out.accept(ToolLayouts.layout(NS, ids[i], armors.get(i), ToolLayouts.HIDDEN,
                    List.of(ToolLayouts.in(25, 29, part), ToolLayouts.in(45, 49, part))));
        }
    }

    @Override
    public void upgrades(List<ToolUpgrade> registry) {
        ArmorModifiers.addUpgrades(registry);
    }

    @Override
    public void roles(BiConsumer<Item, Set<ToolRole>> out) {
        for (ModifiableArmorItem armor : armors()) out.accept(armor, ArmorModifiers.rolesFor(armor.getArmorType()));
    }

    @Override
    public void incompatibleUpgrades(BiConsumer<String, Set<String>> out) {
        out.accept("protection", Set.of("fire_resistance", "blast_protection", "projectile_protection"));
        out.accept("fire_resistance", Set.of("protection", "blast_protection", "projectile_protection"));
        out.accept("blast_protection", Set.of("protection", "fire_resistance", "projectile_protection"));
        out.accept("projectile_protection", Set.of("protection", "fire_resistance", "blast_protection"));
    }

    @Override
    public void masteryPaths(BiConsumer<String, List<String>> out) {
        out.accept("plate_helmet", List.of("clarity", "vigilance", "iron_will"));
        out.accept("plate_chestplate", List.of("bastion", "retaliation", "second_wind"));
        out.accept("plate_leggings", List.of("stride", "anchor", "evasion"));
        out.accept("plate_boots", List.of("featherstep", "stomp", "wavewalker"));
    }

    @Override
    public void modifierEffects(BiConsumer<ResourceLocation, ModifierEffect> out) {
        for (ResourceLocation modifier : ArmorModifiers.ALL) out.accept(modifier, (stats, level) -> {});
    }

    @Override
    public void creativeTabItems(Collection<Material> materials, Consumer<ItemStack> out) {
        for (ArmorPartItem part : parts()) {
            if (materials.isEmpty()) {
                out.accept(new ItemStack(part));
                continue;
            }
            for (Material material : materials) {
                if (ArmorMaterials.stats(material.id(), part.getArmorType()).isPresent()) out.accept(part.withMaterial(material.id()));
            }
        }
        for (ModifiableArmorItem armor : armors()) {
            if (materials.isEmpty()) {
                out.accept(new ItemStack(armor));
                continue;
            }
            for (Material material : materials) {
                if (ArmorMaterials.stats(material.id(), armor.getArmorType()).isPresent()) {
                    out.accept(ToolBuildHandler.buildSingleMaterial(armor, material.id()));
                }
            }
        }
        for (var cast : ArmoryItems.CASTS) out.accept(new ItemStack(cast.get()));
    }

    @Override
    public void partItems(Consumer<Item> out) {
        for (ArmorPartItem part : parts()) out.accept(part);
    }
}
