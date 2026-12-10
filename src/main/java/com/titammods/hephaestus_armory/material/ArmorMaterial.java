package com.titammods.hephaestus_armory.material;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.titammods.hephaestus_tools.materials.MaterialId;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.Optional;

public record ArmorMaterial(
        MaterialId material,
        Optional<ArmorStats> helmet,
        Optional<ArmorStats> chestplate,
        Optional<ArmorStats> leggings,
        Optional<ArmorStats> boots
) {
    public static final Codec<ArmorMaterial> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            MaterialId.CODEC.fieldOf("material").forGetter(ArmorMaterial::material),
            ArmorStats.CODEC.optionalFieldOf("helmet").forGetter(ArmorMaterial::helmet),
            ArmorStats.CODEC.optionalFieldOf("chestplate").forGetter(ArmorMaterial::chestplate),
            ArmorStats.CODEC.optionalFieldOf("leggings").forGetter(ArmorMaterial::leggings),
            ArmorStats.CODEC.optionalFieldOf("boots").forGetter(ArmorMaterial::boots)
    ).apply(instance, ArmorMaterial::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, Optional<ArmorStats>> SLOT_STREAM_CODEC =
            ByteBufCodecs.optional(ArmorStats.STREAM_CODEC);

    public static final StreamCodec<RegistryFriendlyByteBuf, ArmorMaterial> STREAM_CODEC = StreamCodec.of(
            (buf, value) -> {
                MaterialId.STREAM_CODEC.encode(buf, value.material);
                SLOT_STREAM_CODEC.encode(buf, value.helmet);
                SLOT_STREAM_CODEC.encode(buf, value.chestplate);
                SLOT_STREAM_CODEC.encode(buf, value.leggings);
                SLOT_STREAM_CODEC.encode(buf, value.boots);
            },
            buf -> new ArmorMaterial(
                    MaterialId.STREAM_CODEC.decode(buf),
                    SLOT_STREAM_CODEC.decode(buf),
                    SLOT_STREAM_CODEC.decode(buf),
                    SLOT_STREAM_CODEC.decode(buf),
                    SLOT_STREAM_CODEC.decode(buf)
            ));

    public Optional<ArmorStats> stats(ArmorType type) {
        return switch (type) {
            case HELMET -> helmet;
            case CHESTPLATE -> chestplate;
            case LEGGINGS -> leggings;
            case BOOTS -> boots;
            default -> Optional.empty();
        };
    }
}
