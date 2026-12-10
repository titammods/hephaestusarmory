package com.titammods.hephaestus_armory.datagen;

import com.titammods.hephaestus_armory.HephaestusArmory;
import com.titammods.hephaestus_armory.trait.BuiltInArmorTraits;
import com.titammods.hephaestus_tools.datagen.PartCastingMeltingProvider;
import com.titammods.hephaestus_tools.materials.trait.TraitDefinition;
import com.titammods.titamlib.datagen.CodecProvider;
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
        modBus.addListener(ArmoryDataGenerators::onClientData);
        modBus.addListener(ArmoryDataGenerators::onServerData);
    }

    private static void onClientData(GatherDataEvent.Client event) {
        event.createProvider(ArmoryItemModelProvider::new);
    }

    private static void onServerData(GatherDataEvent.Server event) {
        event.createProvider(ArmoryRecipeProvider::new);
        event.createProvider(output -> new CodecProvider<>(output, "Hephaestus Armory - Traits",
                "hephaestus_tools/traits", TraitDefinition.CODEC, BuiltInArmorTraits::definitions));
        event.createProvider(output -> new PartCastingMeltingProvider(output, HephaestusArmory.MOD_ID,
                "Hephaestus Armory - Plating Casting & Melting", PLATINGS));
    }
}
