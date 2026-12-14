package com.titammods.hephaestus_armory.datagen;

import com.titammods.hephaestus_armory.HephaestusArmory;
import com.titammods.hephaestus_armory.trait.BuiltInArmorTraits;
import com.titammods.hephaestus_tools.datagen.PartCastingMeltingProvider;
import com.titammods.hephaestus_tools.materials.trait.TraitDefinition;
import com.titammods.titamlib.datagen.CodecProvider;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.List;

public class ArmoryDataGenerators {

    private static final List<PartCastingMeltingProvider.Part> PLATINGS = List.of(
            new PartCastingMeltingProvider.Part("helmet_plating", 225),
            new PartCastingMeltingProvider.Part("chestplate_plating", 360),
            new PartCastingMeltingProvider.Part("leggings_plating", 315),
            new PartCastingMeltingProvider.Part("boots_plating", 180));

    private ArmoryDataGenerators() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(ArmoryDataGenerators::onGatherData);
    }

    private static void onGatherData(GatherDataEvent event) {
        DataGenerator gen = event.getGenerator();
        PackOutput output = gen.getPackOutput();
        boolean server = event.includeServer();
        gen.addProvider(server, new ArmoryRecipeProvider(output));
        gen.addProvider(server, new CodecProvider<>(output, "Hephaestus Armory - Traits",
                "hephaestus_tools/traits", TraitDefinition.CODEC, BuiltInArmorTraits::definitions));
        gen.addProvider(server, new PartCastingMeltingProvider(output, HephaestusArmory.MOD_ID,
                "Hephaestus Armory - Plating Casting & Melting", PLATINGS));
    }
}
