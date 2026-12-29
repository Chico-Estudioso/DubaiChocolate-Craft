package com.dubaichocolate.craft.expedition;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Carga las definiciones de {@code data/<namespace>/dungeon/<id>.json} al
 * arrancar el servidor y en cada {@code /reload}. Una definición inválida se
 * anota como error y no se carga; el servidor sigue funcionando.
 */
public class ExpeditionReloadListener extends SimpleJsonResourceReloadListener {
    public static final String DIRECTORY = "dungeon";

    private final RegistryAccess registryAccess;

    public ExpeditionReloadListener(RegistryAccess registryAccess) {
        super(new GsonBuilder().create(), DIRECTORY);
        this.registryAccess = registryAccess;
    }

    public static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(new ExpeditionReloadListener(event.getRegistryAccess()));
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<String, ExpeditionDefinition> valid = new LinkedHashMap<>();
        Map<String, List<String>> invalid = new LinkedHashMap<>();

        for (Map.Entry<ResourceLocation, JsonElement> entry : files.entrySet()) {
            String id = entry.getKey().getPath();
            List<String> problems = new ArrayList<>();

            if (!(entry.getValue() instanceof JsonObject json)) {
                problems.add("El archivo debe contener un objeto JSON");
                invalid.put(id, List.copyOf(problems));
                continue;
            }

            ExpeditionValidator.Result result = ExpeditionValidator.validate(id, json);
            problems.addAll(result.errors());
            if (result.definition().isPresent()) {
                checkReferences(result.definition().get(), resourceManager, problems);
                if (problems.isEmpty()) {
                    valid.put(id, result.definition().get());
                } else {
                    invalid.put(id, List.copyOf(problems));
                }
            } else {
                invalid.put(id, List.copyOf(problems));
            }
        }

        ExpeditionDefinitions.replace(valid, invalid);

        if (invalid.isEmpty()) {
            DubaiChocolateMod.LOGGER.info("Loaded {} expedition definition(s)", valid.size());
        }
        for (Map.Entry<String, List<String>> error : invalid.entrySet()) {
            DubaiChocolateMod.LOGGER.error("Invalid expedition definition '{}': {}", error.getKey(), String.join("; ", error.getValue()));
        }
    }

    private void checkReferences(ExpeditionDefinition definition, ResourceManager resourceManager, List<String> problems) {
        Optional<Registry<Structure>> structures = registryAccess.registry(Registries.STRUCTURE);
        if (structures.isEmpty() || !containsId(structures.get(), definition.structure())) {
            problems.add("La estructura '" + definition.structure() + "' no está registrada");
        }

        if (!containsEntity(definition.boss())) {
            problems.add("El jefe '" + definition.boss() + "' no es una entidad registrada");
        }

        ResourceLocation sealId = ResourceLocation.tryParse(definition.seal());
        if (sealId == null || !BuiltInRegistries.ITEM.containsKey(sealId)) {
            problems.add("El sello '" + definition.seal() + "' no es un objeto registrado");
        }
        for (ExpeditionDefinition.Encounter encounter : definition.encounters()) {
            if (!containsEntity(encounter.mob())) {
                problems.add("El mob '" + encounter.mob() + "' no es una entidad registrada");
            }
        }

        checkLootTable(definition.chestLoot(), resourceManager, problems);
        checkLootTable(definition.bossLoot(), resourceManager, problems);
    }

    private static boolean containsId(Registry<?> registry, String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location != null && registry.containsKey(location);
    }

    private static boolean containsEntity(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location != null && BuiltInRegistries.ENTITY_TYPE.containsKey(location);
    }

    private static void checkLootTable(String id, ResourceManager resourceManager, List<String> problems) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location == null) {
            problems.add("La tabla de botín '" + id + "' no es un id válido");
            return;
        }
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(
                location.getNamespace(), "loot_table/" + location.getPath() + ".json");
        Optional<Resource> resource = resourceManager.getResource(file);
        if (resource.isEmpty()) {
            problems.add("La tabla de botín '" + id + "' no existe");
        }
    }
}
