package com.dubaichocolate.craft;

import com.dubaichocolate.craft.expedition.ExpeditionDefinition;
import com.dubaichocolate.craft.expedition.ExpeditionDefinitions;
import com.dubaichocolate.craft.expedition.ExpeditionValidator;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExpeditionValidatorTest {
    private static final String VALID_JSON = """
            {
              "id": "bastion_alba",
              "tier": 1,
              "display_name": "dungeon.dubaichocolate_craft.bastion_alba",
              "structure": "dubaichocolate_craft:bastion_alba",
              "seal": "dubaichocolate_craft:cacao_seal",
              "boss": "dubaichocolate_craft:ash_warden",
              "encounters": [
                {"mob": "dubaichocolate_craft:ash_guard", "role": "melee", "budget": 4, "waves": 3},
                {"mob": "dubaichocolate_craft:ash_crossbowman", "role": "ranged", "budget": 2, "waves": 3}
              ],
              "chest_loot": "dubaichocolate_craft:chests/bastion_t1",
              "boss_loot": "dubaichocolate_craft:chests/bastion_boss",
              "arena": {"half_width_x": 12, "half_width_z": 6},
              "party": {"base_size": 1, "max_size": 4, "enabled": true}
            }
            """;

    @AfterEach
    void clearDefinitions() {
        ExpeditionDefinitions.clear();
    }

    private static ExpeditionValidator.Result validate(String id, String json) {
        return ExpeditionValidator.validate(id, JsonParser.parseString(json).getAsJsonObject());
    }

    @Test
    void validDefinitionIsAccepted() {
        ExpeditionValidator.Result result = validate("bastion_alba", VALID_JSON);
        assertTrue(result.isValid(), () -> String.join("; ", result.errors()));
        ExpeditionDefinition definition = result.definition().orElseThrow();
        assertEquals("bastion_alba", definition.id());
        assertEquals(1, definition.tier());
        assertEquals("dubaichocolate_craft:ash_warden", definition.boss());
        assertEquals(2, definition.encounters().size());
        assertEquals(12, definition.arena().halfWidthX());
        assertEquals(6, definition.arena().halfWidthZ());
        assertEquals(1, definition.party().baseSize());
        assertEquals(4, definition.party().maxSize());
        assertTrue(definition.hasArena());
        assertFalse(definition.hasBlueprint());
    }

    @Test
    void realBastionDefinitionFileIsValid() throws IOException {
        String json = Files.readString(Path.of("src/main/resources/data/dubaichocolate_craft/dungeon/bastion_alba.json"));
        ExpeditionValidator.Result result = validate("bastion_alba", json);
        assertTrue(result.isValid(), () -> String.join("; ", result.errors()));
        assertEquals("bastion_alba", result.definition().orElseThrow().id());
    }

    @Test
    void idMustMatchFileName() {
        String json = VALID_JSON.replace("\"id\": \"bastion_alba\"", "\"id\": \"otra\"");
        ExpeditionValidator.Result result = validate("bastion_alba", json);
        assertFalse(result.isValid());
        assertTrue(result.errors().stream().anyMatch(error -> error.contains("nombre del archivo")));
    }

    @Test
    void tierMustBeWithinRange() {
        String json = VALID_JSON.replace("\"tier\": 1", "\"tier\": 9");
        assertFalse(validate("bastion_alba", json).isValid());
    }

    @Test
    void requiredFieldsAreReported() {
        ExpeditionValidator.Result result = validate("bastion_alba", "{}");
        assertFalse(result.isValid());
        assertTrue(result.errors().stream().anyMatch(error -> error.contains("'structure'")));
        assertTrue(result.errors().stream().anyMatch(error -> error.contains("'boss'")));
        assertTrue(result.errors().stream().anyMatch(error -> error.contains("'encounters'")));
        assertTrue(result.errors().stream().anyMatch(error -> error.contains("'chest_loot'")));
    }

    @Test
    void encountersMustBeNonEmptyAndPositive() {
        String empty = VALID_JSON.replaceAll("(?s)\"encounters\": \\[.*?\\],", "\"encounters\": [],");
        assertFalse(validate("bastion_alba", empty).isValid());

        String zeroBudget = VALID_JSON.replace("\"budget\": 4", "\"budget\": 0");
        ExpeditionValidator.Result result = validate("bastion_alba", zeroBudget);
        assertFalse(result.isValid());
        assertTrue(result.errors().stream().anyMatch(error -> error.contains("budget")));
    }

    @Test
    void arenaAndPartyBoundsAreChecked() {
        String badArena = VALID_JSON.replace("\"half_width_x\": 12", "\"half_width_x\": 0");
        assertFalse(validate("bastion_alba", badArena).isValid());

        String badParty = VALID_JSON.replace("\"max_size\": 4", "\"max_size\": 0");
        assertFalse(validate("bastion_alba", badParty).isValid());

        String badMax = VALID_JSON.replace("\"max_size\": 4", "\"max_size\": 1, \"base_size\": 2");
        assertFalse(validate("bastion_alba", badMax).isValid());
    }

    @Test
    void resourceIdsMustHaveNamespaceAndPath() {
        String json = VALID_JSON.replace("dubaichocolate_craft:bastion_alba", "sin_namespace");
        ExpeditionValidator.Result result = validate("bastion_alba", json);
        assertFalse(result.isValid());
        assertTrue(result.errors().stream().anyMatch(error -> error.contains("id válido de recurso")));
    }

    @Test
    void storeKeepsValidAndInvalidSeparate() {
        ExpeditionDefinition definition = validate("bastion_alba", VALID_JSON).definition().orElseThrow();
        ExpeditionDefinitions.replace(
                Map.of("bastion_alba", definition),
                Map.of("rota", List.of("error de prueba")));

        assertTrue(ExpeditionDefinitions.find("bastion_alba").isPresent());
        assertTrue(ExpeditionDefinitions.find("rota").isEmpty());
        assertEquals(1, ExpeditionDefinitions.all().size());
        assertEquals(List.of("error de prueba"), ExpeditionDefinitions.errors().get("rota"));
    }
}
