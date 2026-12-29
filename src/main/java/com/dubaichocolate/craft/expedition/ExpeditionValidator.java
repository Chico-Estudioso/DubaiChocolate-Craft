package com.dubaichocolate.craft.expedition;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Valida la forma de una definición de expedición sin depender del servidor.
 * Las referencias a registros se comprueban aparte, al cargar en el servidor.
 */
public final class ExpeditionValidator {
    public record Result(Optional<ExpeditionDefinition> definition, List<String> errors) {
        public boolean isValid() {
            return definition.isPresent() && errors.isEmpty();
        }
    }

    private static final Pattern RESOURCE_ID = Pattern.compile("^[a-z0-9_.-]+:[a-z0-9_./-]+$");
    private static final int MAX_ARENA_HALF_WIDTH = 64;

    private ExpeditionValidator() {
    }

    public static Result validate(String expectedId, JsonObject json) {
        List<String> errors = new ArrayList<>();

        String id = requireString(json, "id", errors);
        if (id != null && !id.equals(expectedId)) {
            errors.add("El campo 'id' (" + id + ") debe coincidir con el nombre del archivo (" + expectedId + ")");
        }

        Integer tier = requireInt(json, "tier", errors);
        if (tier != null && (tier < 0 || tier > 4)) {
            errors.add("El campo 'tier' debe estar entre 0 y 4");
        }

        String displayName = requireString(json, "display_name", errors);
        String structure = requireResourceId(json, "structure", true, errors);
        String boss = requireResourceId(json, "boss", true, errors);
        String seal = requireResourceId(json, "seal", boss != null, errors);
        String chestLoot = requireResourceId(json, "chest_loot", true, errors);
        String bossLoot = requireResourceId(json, "boss_loot", true, errors);
        String blueprint = requireResourceId(json, "blueprint", false, errors);

        List<ExpeditionDefinition.Encounter> encounters = parseEncounters(json, errors);
        ExpeditionDefinition.Arena arena = parseArena(json, errors);
        ExpeditionDefinition.Party party = parseParty(json, errors);

        if (!errors.isEmpty()) {
            return new Result(Optional.empty(), List.copyOf(errors));
        }

        return new Result(Optional.of(new ExpeditionDefinition(
                id, tier, displayName, structure, seal, boss,
                List.copyOf(encounters), chestLoot, bossLoot, blueprint, arena, party)), List.of());
    }

    private static List<ExpeditionDefinition.Encounter> parseEncounters(JsonObject json, List<String> errors) {
        List<ExpeditionDefinition.Encounter> result = new ArrayList<>();
        JsonElement element = json.get("encounters");
        if (element == null || element.isJsonNull()) {
            errors.add("Falta el campo obligatorio 'encounters'");
            return result;
        }
        if (!element.isJsonArray()) {
            errors.add("El campo 'encounters' debe ser una lista");
            return result;
        }
        JsonArray array = element.getAsJsonArray();
        if (array.isEmpty()) {
            errors.add("El campo 'encounters' debe tener al menos un perfil");
            return result;
        }
        for (int i = 0; i < array.size(); i++) {
            JsonElement entry = array.get(i);
            String prefix = "encounters[" + i + "]";
            if (!entry.isJsonObject()) {
                errors.add(prefix + " debe ser un objeto");
                continue;
            }
            JsonObject encounterJson = entry.getAsJsonObject();
            String mob = requireResourceId(encounterJson, "mob", true, errors, prefix);
            String role = requireString(encounterJson, "role", errors, prefix);
            Integer budget = requireInt(encounterJson, "budget", errors, prefix);
            if (budget != null && budget < 1) {
                errors.add(prefix + ".budget debe ser mayor que 0");
            }
            Integer waves = requireInt(encounterJson, "waves", errors, prefix);
            if (waves != null && waves < 1) {
                errors.add(prefix + ".waves debe ser mayor que 0");
            }
            if (mob != null && role != null && budget != null && waves != null && budget >= 1 && waves >= 1) {
                result.add(new ExpeditionDefinition.Encounter(mob, role, budget, waves));
            }
        }
        return result;
    }

    private static ExpeditionDefinition.Arena parseArena(JsonObject json, List<String> errors) {
        JsonElement element = json.get("arena");
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonObject()) {
            errors.add("El campo 'arena' debe ser un objeto");
            return null;
        }
        JsonObject arenaJson = element.getAsJsonObject();
        Integer halfWidthX = requireInt(arenaJson, "half_width_x", errors, "arena");
        Integer halfWidthZ = requireInt(arenaJson, "half_width_z", errors, "arena");
        if (halfWidthX != null && (halfWidthX < 1 || halfWidthX > MAX_ARENA_HALF_WIDTH)) {
            errors.add("arena.half_width_x debe estar entre 1 y " + MAX_ARENA_HALF_WIDTH);
        }
        if (halfWidthZ != null && (halfWidthZ < 1 || halfWidthZ > MAX_ARENA_HALF_WIDTH)) {
            errors.add("arena.half_width_z debe estar entre 1 y " + MAX_ARENA_HALF_WIDTH);
        }
        if (halfWidthX == null || halfWidthZ == null) {
            return null;
        }
        return new ExpeditionDefinition.Arena(halfWidthX, halfWidthZ);
    }

    private static ExpeditionDefinition.Party parseParty(JsonObject json, List<String> errors) {
        JsonElement element = json.get("party");
        if (element == null || element.isJsonNull()) {
            return new ExpeditionDefinition.Party(1, 4, true);
        }
        if (!element.isJsonObject()) {
            errors.add("El campo 'party' debe ser un objeto");
            return null;
        }
        JsonObject partyJson = element.getAsJsonObject();
        Integer baseSize = requireInt(partyJson, "base_size", errors, "party");
        Integer maxSize = requireInt(partyJson, "max_size", errors, "party");
        Boolean enabled = optionalBoolean(partyJson, "enabled", errors, "party");
        if (baseSize != null && baseSize < 1) {
            errors.add("party.base_size debe ser mayor que 0");
        }
        if (maxSize != null && maxSize < 1) {
            errors.add("party.max_size debe ser mayor que 0");
        }
        if (baseSize != null && maxSize != null && maxSize < baseSize) {
            errors.add("party.max_size no puede ser menor que party.base_size");
        }
        if (baseSize == null || maxSize == null) {
            return null;
        }
        return new ExpeditionDefinition.Party(baseSize, maxSize, enabled == null || enabled);
    }

    private static String requireResourceId(JsonObject json, String key, boolean required, List<String> errors) {
        return requireResourceId(json, key, required, errors, null);
    }

    private static String requireResourceId(JsonObject json, String key, boolean required,
                                            List<String> errors, String prefix) {
        String field = prefix == null ? key : prefix + "." + key;
        String value = required
                ? requireString(json, key, errors, prefix)
                : optionalString(json, key, errors, prefix);
        if (value != null && !RESOURCE_ID.matcher(value).matches()) {
            errors.add("El campo '" + field + "' no es un id válido de recurso");
            return null;
        }
        return value;
    }

    private static String requireString(JsonObject json, String key, List<String> errors) {
        return requireString(json, key, errors, null);
    }

    private static String requireString(JsonObject json, String key, List<String> errors, String prefix) {
        String field = prefix == null ? key : prefix + "." + key;
        JsonElement element = json.get(key);
        if (element == null || element.isJsonNull()) {
            errors.add("Falta el campo obligatorio '" + field + "'");
            return null;
        }
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            errors.add("El campo '" + field + "' debe ser texto");
            return null;
        }
        String value = element.getAsString();
        if (value.isBlank()) {
            errors.add("El campo '" + field + "' no puede estar vacío");
            return null;
        }
        return value;
    }

    private static String optionalString(JsonObject json, String key, List<String> errors, String prefix) {
        String field = prefix == null ? key : prefix + "." + key;
        JsonElement element = json.get(key);
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            errors.add("El campo '" + field + "' debe ser texto");
            return null;
        }
        String value = element.getAsString();
        return value.isBlank() ? null : value;
    }

    private static Integer requireInt(JsonObject json, String key, List<String> errors) {
        return requireInt(json, key, errors, null);
    }

    private static Integer requireInt(JsonObject json, String key, List<String> errors, String prefix) {
        String field = prefix == null ? key : prefix + "." + key;
        JsonElement element = json.get(key);
        if (element == null || element.isJsonNull()) {
            errors.add("Falta el campo obligatorio '" + field + "'");
            return null;
        }
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            errors.add("El campo '" + field + "' debe ser un número entero");
            return null;
        }
        double value = element.getAsDouble();
        if (value != Math.floor(value) || value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
            errors.add("El campo '" + field + "' debe ser un número entero");
            return null;
        }
        return (int) value;
    }

    private static Boolean optionalBoolean(JsonObject json, String key, List<String> errors, String prefix) {
        String field = prefix == null ? key : prefix + "." + key;
        JsonElement element = json.get(key);
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isBoolean()) {
            errors.add("El campo '" + field + "' debe ser verdadero o falso");
            return null;
        }
        return element.getAsBoolean();
    }
}
