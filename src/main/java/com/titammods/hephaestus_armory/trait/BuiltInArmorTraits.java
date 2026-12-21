package com.titammods.hephaestus_armory.trait;

import com.titammods.hephaestus_armory.HephaestusArmory;
import com.titammods.hephaestus_armory.effect.DamageReductionEffect;
import com.titammods.hephaestus_armory.effect.PiglinNeutralEffect;
import com.titammods.hephaestus_armory.effect.PowderSnowWalkerEffect;
import com.titammods.hephaestus_armory.effect.ReflectDamageEffect;
import com.titammods.hephaestus_armory.effect.WearReductionEffect;
import com.titammods.hephaestus_armory.effect.WornEffect;
import com.titammods.hephaestus_tools.effect.LevelValue;
import com.titammods.hephaestus_tools.effect.ToolEffect;
import com.titammods.hephaestus_tools.materials.trait.TraitDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffects;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BuiltInArmorTraits {

    private BuiltInArmorTraits() {}

    public static Map<Identifier, TraitDefinition> definitions() {
        Map<Identifier, TraitDefinition> out = new LinkedHashMap<>();
        add(out, "bulwark", 2, new DamageReductionEffect(levels(0.03f, 0.05f)));
        add(out, "fireproof", 2, new DamageReductionEffect(levels(0.10f, 0.18f), DamageTypeTags.IS_FIRE));
        add(out, "blast_guard", 2, new DamageReductionEffect(levels(0.10f, 0.18f), DamageTypeTags.IS_EXPLOSION));
        add(out, "deflecting", 2, new DamageReductionEffect(levels(0.10f, 0.18f), DamageTypeTags.IS_PROJECTILE));
        add(out, "spiked", 2, new ReflectDamageEffect(levels(0.10f, 0.18f), levels(1.0f, 2.0f)));
        add(out, "aquatic", 1, new WornEffect(MobEffects.WATER_BREATHING, 0));
        add(out, "cushioned", 2, new DamageReductionEffect(levels(0.15f, 0.25f), DamageTypeTags.IS_FALL));
        add(out, "enduring", 2, new WearReductionEffect(levels(0.15f, 0.25f)));
        add(out, "charged", 2, new ReflectDamageEffect(levels(0.10f, 0.18f), levels(1.5f, 2.5f)));
        add(out, "hallowed", 2, DamageReductionEffect.fromAttackers(levels(0.10f, 0.18f), EntityTypeTags.UNDEAD));
        add(out, "gilded", 1, PiglinNeutralEffect.INSTANCE);
        add(out, "snow_walker", 1, PowderSnowWalkerEffect.INSTANCE);
        return out;
    }

    private static LevelValue levels(float... values) {
        List<Float> list = new ArrayList<>();
        for (float value : values) list.add(value);
        return new LevelValue(list);
    }

    private static void add(Map<Identifier, TraitDefinition> out, String path, int maxLevel, ToolEffect... effects) {
        out.put(Identifier.fromNamespaceAndPath(HephaestusArmory.MOD_ID, path), new TraitDefinition(maxLevel, List.of(effects)));
    }
}
