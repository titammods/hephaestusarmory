package com.titammods.hephaestus_armory.datagen;

import com.titammods.hephaestus_armory.HephaestusArmory;
import com.titammods.titamlib.datagen.DataJson;
import com.titammods.titamlib.datagen.JsonProvider;
import net.minecraft.data.PackOutput;

import java.util.List;
import java.util.Map;

public class ArmoryItemModelProvider extends JsonProvider {

    private static final String TOOLS = "hephaestus_tools";
    private static final String PART_TINT = TOOLS + ":part_material";
    private static final String MODIFIER_RENDERER = TOOLS + ":tool_modifiers";
    private static final String GENERATED = "minecraft:item/generated";
    private static final String MODELS = "models/item";
    private static final String ITEMS = "items";

    private static final List<String> PLATINGS = List.of(
            "helmet_plating", "chestplate_plating", "leggings_plating", "boots_plating");

    private static final List<String> ARMORS = List.of(
            "plate_helmet", "plate_chestplate", "plate_leggings", "plate_boots");

    public ArmoryItemModelProvider(PackOutput output) {
        super(output, HephaestusArmory.MOD_ID, "Hephaestus Armory - Item Models");
    }

    @Override
    protected void gather() {
        for (String plating : PLATINGS) {
            assets(ITEMS, plating, DataJson.clientModel(ref("item/" + plating), List.of(DataJson.tint(PART_TINT, 0))));
            assets(ITEMS, plating + "_cast", DataJson.clientModel(ref("item/" + plating + "_cast")));
        }
        for (String armor : ARMORS) {
            assets(MODELS, "tool/" + armor + "_overlay",
                    DataJson.model(GENERATED, Map.of("particle", ref("item/armor/" + armor + "_plating"))));
            assets(ITEMS, armor, DataJson.clientSpecial(ref("item/tool/" + armor + "_overlay"), MODIFIER_RENDERER));
        }
    }
}
