package com.titammods.hephaestus_armory.effect;

import com.mojang.serialization.MapCodec;
import com.titammods.hephaestus_tools.effect.ToolEffect;

// Worn armour with this effect keeps piglins neutral, like gold armour; ModifiableArmorItem answers NeoForge's check.
public record PiglinNeutralEffect() implements ToolEffect {

    public static final PiglinNeutralEffect INSTANCE = new PiglinNeutralEffect();
    public static final MapCodec<PiglinNeutralEffect> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public MapCodec<PiglinNeutralEffect> codec() {
        return CODEC;
    }
}
