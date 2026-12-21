package com.titammods.hephaestus_armory.effect;

import com.mojang.serialization.MapCodec;
import com.titammods.hephaestus_tools.effect.ToolEffect;

// Boots with this effect walk on powder snow, like leather boots; ModifiableArmorItem answers NeoForge's check.
public record PowderSnowWalkerEffect() implements ToolEffect {

    public static final PowderSnowWalkerEffect INSTANCE = new PowderSnowWalkerEffect();
    public static final MapCodec<PowderSnowWalkerEffect> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public MapCodec<PowderSnowWalkerEffect> codec() {
        return CODEC;
    }
}
