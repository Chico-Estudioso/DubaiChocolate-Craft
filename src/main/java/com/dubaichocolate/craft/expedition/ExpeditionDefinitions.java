package com.dubaichocolate.craft.expedition;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Definiciones de expedición cargadas en el servidor. Se sustituyen completas
 * en cada recarga.
 */
public final class ExpeditionDefinitions {
    private static volatile Map<String, ExpeditionDefinition> definitions = Map.of();
    private static volatile Map<String, List<String>> errors = Map.of();

    private ExpeditionDefinitions() {
    }

    public static void replace(Map<String, ExpeditionDefinition> valid, Map<String, List<String>> invalid) {
        definitions = Map.copyOf(valid);
        errors = Map.copyOf(invalid);
    }

    public static Optional<ExpeditionDefinition> find(String id) {
        return Optional.ofNullable(definitions.get(id));
    }

    public static Map<String, ExpeditionDefinition> all() {
        return definitions;
    }

    public static Map<String, List<String>> errors() {
        return errors;
    }

    public static void clear() {
        definitions = Map.of();
        errors = Map.of();
    }
}
