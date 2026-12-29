package com.dubaichocolate.craft;

import com.dubaichocolate.craft.dungeon.DungeonFamilies;
import com.dubaichocolate.craft.expedition.ExpeditionDefinition;
import com.dubaichocolate.craft.expedition.ExpeditionValidator;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExpeditionFilesTest {
    private static final Path RESOURCES = Path.of("src/main/resources");

    @Test
    void allDefinitionsValidateAndReferencesExist() throws IOException {
        Path dungeonDir = RESOURCES.resolve("data/dubaichocolate_craft/dungeon");
        List<Path> files;
        try (Stream<Path> stream = Files.list(dungeonDir)) {
            files = stream.filter(path -> path.toString().endsWith(".json")).toList();
        }
        assertFalse(files.isEmpty(), "Debe haber al menos una definición de expedición");

        for (Path file : files) {
            String fileName = file.getFileName().toString();
            String id = fileName.substring(0, fileName.length() - ".json".length());
            JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();

            ExpeditionValidator.Result result = ExpeditionValidator.validate(id, json);
            assertTrue(result.isValid(), () -> id + ": " + result.errors());
            ExpeditionDefinition definition = result.definition().orElseThrow();

            var family = DungeonFamilies.find(id);
            assertTrue(family.isPresent(), () -> "Falta la familia en DungeonFamilies: " + id);
            assertTrue(Files.exists(RESOURCES.resolve("data/dubaichocolate_craft/worldgen/structure/"
                    + pathOf(definition.structure()) + ".json")), () -> "Falta la estructura de " + id);
            assertTrue(Files.exists(RESOURCES.resolve("data/dubaichocolate_craft/structure/"
                    + pathOf(family.get().templateId()) + ".nbt")), () -> "Falta la plantilla de " + id);
            assertTrue(Files.exists(lootTablePath(definition.chestLoot())), () -> "Falta el botín de cofres de " + id);
            assertTrue(Files.exists(lootTablePath(definition.bossLoot())), () -> "Falta el botín del jefe de " + id);
        }
    }

    @Test
    void everyFamilyHasADefinitionFile() {
        for (DungeonFamilies.Family family : DungeonFamilies.all()) {
            assertTrue(Files.exists(RESOURCES.resolve("data/dubaichocolate_craft/dungeon/" + family.id() + ".json")),
                    () -> "Falta la definición de la familia " + family.id());
        }
    }

    private static Path lootTablePath(String id) {
        return RESOURCES.resolve("data/dubaichocolate_craft/loot_table/" + pathOf(id) + ".json");
    }

    private static String pathOf(String id) {
        int colon = id.indexOf(':');
        return colon >= 0 ? id.substring(colon + 1) : id;
    }
}
