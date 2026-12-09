package com.titammods.hephaestus_armory.datagen;

import com.google.gson.JsonObject;
import com.titammods.hephaestus_armory.HephaestusArmory;
import com.titammods.titamlib.datagen.DataJson;
import com.titammods.titamlib.datagen.JsonProvider;
import net.minecraft.data.PackOutput;

import java.util.List;

public class ArmoryRecipeProvider extends JsonProvider {

    private static final String TOOLS = "hephaestus_tools";

    private static final List<String> PLATINGS = List.of(
            "helmet_plating", "chestplate_plating", "leggings_plating", "boots_plating");

    public ArmoryRecipeProvider(PackOutput output) {
        super(output, HephaestusArmory.MOD_ID, "Hephaestus Armory - Recipes");
    }

    @Override
    protected void gather() {
        for (String plating : PLATINGS) {
            JsonObject components = new JsonObject();
            components.addProperty(TOOLS + ":part_material", TOOLS + ":wood");
            data("recipe", "wood_" + plating,
                    DataJson.stonecutting(TOOLS + ":pattern", DataJson.item(ref(plating), 1, components)));
        }
    }
}
