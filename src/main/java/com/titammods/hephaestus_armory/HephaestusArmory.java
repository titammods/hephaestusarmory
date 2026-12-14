package com.titammods.hephaestus_armory;

import com.titammods.hephaestus_armory.armor.ArmorIntegration;
import com.titammods.hephaestus_armory.armor.PlateArmor;
import com.titammods.hephaestus_armory.datagen.ArmoryDataGenerators;
import com.titammods.hephaestus_armory.effect.ArmoryEffects;
import com.titammods.hephaestus_armory.material.ArmorMaterials;
import com.titammods.hephaestus_armory.registry.ArmoryItems;
import com.titammods.hephaestus_tools.api.HephaestusToolsApi;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(HephaestusArmory.MOD_ID)
public class HephaestusArmory {

    public static final String MOD_ID = "hephaestus_armory";

    public HephaestusArmory(IEventBus modBus) {
        PlateArmor.register(modBus);
        ArmoryItems.ITEMS.register(modBus);
        ArmoryEffects.register(modBus);
        ArmorMaterials.register(modBus);
        ArmoryDataGenerators.register(modBus);
        HephaestusToolsApi.register(new ArmorIntegration());
    }
}
