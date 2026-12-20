package com.titammods.hephaestus_armory.material;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.titammods.hephaestus_tools.materials.MaterialId;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.Optional;

public record ArmorMaterial(
        MaterialId material,
        Optional<ArmorStats> helmet,
        Optional<ArmorStats> chestplate,
        Optional<ArmorStats> leggings,
        Optional<ArmorStats> boots,
        Optional<ResourceKey<EquipmentAsset>> appearance
) {
    public static final Codec<ArmorMaterial> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            MaterialId.CODEC.fieldOf("material").forGetter(ArmorMaterial::material),
            ArmorStats.CODEC.optionalFieldOf("helmet").forGetter(ArmorMaterial::helmet),
            ArmorStats.CODEC.optionalFieldOf("chestplate").forGetter(ArmorMaterial::chestplate),
            ArmorStats.CODEC.optionalFieldOf("leggings").forGetter(ArmorMaterial::leggings),
            ArmorStats.CODEC.optionalFieldOf("boots").forGetter(ArmorMaterial::boots),
            ResourceKey.codec(EquipmentAssets.ROOT_ID).optionalFieldOf("appearance").forGetter(ArmorMaterial::appearance)
    ).apply(instance, ArmorMaterial::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, Optional<ArmorStats>> SLOT_STREAM_CODEC =
            ByteBufCodecs.optional(ArmorStats.STREAM_CODEC);
    private static final StreamCodec<RegistryFriendlyByteBuf, Optional<ResourceKey<EquipmentAsset>>> APPEARANCE_STREAM_CODEC =
            ByteBufCodecs.optional(ResourceKey.streamCodec(EquipmentAssets.ROOT_ID));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArmorMaterial> STREAM_CODEC = StreamCodec.of(
            (buf, value) -> {
                MaterialId.STREAM_CODEC.encode(buf, value.material);
                SLOT_STREAM_CODEC.encode(buf, value.helmet);
                SLOT_STREAM_CODEC.encode(buf, value.chestplate);
                SLOT_STREAM_CODEC.encode(buf, value.leggings);
                SLOT_STREAM_CODEC.encode(buf, value.boots);
                APPEARANCE_STREAM_CODEC.encode(buf, value.appearance);
            },
            buf -> new ArmorMaterial(
                    MaterialId.STREAM_CODEC.decode(buf),
                    SLOT_STREAM_CODEC.decode(buf),
                    SLOT_STREAM_CODEC.decode(buf),
                    SLOT_STREAM_CODEC.decode(buf),
                    SLOT_STREAM_CODEC.decode(buf),
                    APPEARANCE_STREAM_CODEC.decode(buf)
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
