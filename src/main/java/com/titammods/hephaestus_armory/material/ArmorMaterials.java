package com.titammods.hephaestus_armory.material;

import com.titammods.hephaestus_armory.HephaestusArmory;
import com.titammods.hephaestus_tools.materials.MaterialId;
import com.titammods.hephaestus_tools.materials.MaterialManager;
import com.titammods.titamlib.data.SyncedJsonManager;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.neoforged.bus.api.IEventBus;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

public class ArmorMaterials {

    private static final SyncedJsonManager<MaterialId, ArmorMaterial> DATA = SyncedJsonManager
            .builder(Identifier.fromNamespaceAndPath(HephaestusArmory.MOD_ID, "armor_materials"),
                    "hephaestus_armory/armor_materials", ArmorMaterial.CODEC, MaterialId.STREAM_CODEC, ArmorMaterial.STREAM_CODEC)
            .collect((target, file, material) -> target.put(material.material(), material))
            .build();

    private ArmorMaterials() {}

    public static void register(IEventBus modBus) {
        DATA.register(modBus);
    }

    public static Optional<ArmorStats> stats(MaterialId id, ArmorType type) {
        if (id == null || MaterialManager.getInstance().getMaterial(id) == null) return Optional.empty();
        ArmorMaterial material = DATA.get(id);
        return material == null ? Optional.empty() : material.stats(type);
    }

    public static Optional<ResourceKey<EquipmentAsset>> appearance(MaterialId id) {
        if (id == null || MaterialManager.getInstance().getMaterial(id) == null) return Optional.empty();
        ArmorMaterial material = DATA.get(id);
        return material == null ? Optional.empty() : material.appearance();
    }

    public static Map<MaterialId, ArmorMaterial> all() {
        return DATA.all();
    }

    public static int fingerprint(List<MaterialId> materials) {
        int hash = 1;
        for (MaterialId id : materials) {
            OptionalInt part = id == null ? OptionalInt.empty() : DATA.fingerprint(id);
            hash = 31 * hash + part.orElse(0);
        }
        return hash;
    }
}
