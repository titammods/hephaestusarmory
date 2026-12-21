package com.titammods.hephaestus_armory.effect;

import com.mojang.serialization.MapCodec;
import com.titammods.hephaestus_armory.HephaestusArmory;
import com.titammods.hephaestus_tools.effect.EffectRegistries;
import com.titammods.hephaestus_tools.effect.ToolEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ArmoryEffects {

    private static final DeferredRegister<MapCodec<? extends ToolEffect>> EFFECTS =
            DeferredRegister.create(EffectRegistries.EFFECTS.key(), HephaestusArmory.MOD_ID);

    public static final Supplier<MapCodec<DamageReductionEffect>> DAMAGE_REDUCTION = EFFECTS.register("damage_reduction", () -> DamageReductionEffect.CODEC);
    public static final Supplier<MapCodec<ReflectDamageEffect>> REFLECT_DAMAGE = EFFECTS.register("reflect_damage", () -> ReflectDamageEffect.CODEC);
    public static final Supplier<MapCodec<WornEffect>> WORN_EFFECT = EFFECTS.register("worn_effect", () -> WornEffect.CODEC);
    public static final Supplier<MapCodec<WearReductionEffect>> WEAR_REDUCTION = EFFECTS.register("wear_reduction", () -> WearReductionEffect.CODEC);
    public static final Supplier<MapCodec<PiglinNeutralEffect>> PIGLIN_NEUTRAL = EFFECTS.register("piglin_neutral", () -> PiglinNeutralEffect.CODEC);
    public static final Supplier<MapCodec<PowderSnowWalkerEffect>> POWDER_SNOW_WALKER = EFFECTS.register("powder_snow_walker", () -> PowderSnowWalkerEffect.CODEC);

    private ArmoryEffects() {}

    public static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }
}
