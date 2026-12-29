package com.dubaichocolate.craft.dungeon;

import java.util.List;
import java.util.Optional;

/**
 * Familias de dungeon disponibles en el mod. Cada familia relaciona su id
 * con la estructura registrada y con la plantilla que usa el comando de prueba.
 */
public final class DungeonFamilies {
    public record Family(String id, String structureId, String templateId) {
    }

    public static final String BASTION_ALBA = "bastion_alba";

    private static final List<Family> ALL = List.of(
            new Family(
                    BASTION_ALBA,
                    "dubaichocolate_craft:bastion_alba",
                    "dubaichocolate_craft:bastion_alba/start"));

    private DungeonFamilies() {
    }

    public static List<Family> all() {
        return ALL;
    }

    public static Optional<Family> find(String id) {
        if (id == null) {
            return Optional.empty();
        }
        for (Family family : ALL) {
            if (family.id().equals(id)) {
                return Optional.of(family);
            }
        }
        return Optional.empty();
    }
}
