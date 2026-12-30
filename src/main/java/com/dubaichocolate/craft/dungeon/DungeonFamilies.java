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
    public static final String NIDO_HILANDERA = "nido_hilandera";
    public static final String PRESA_DORADA = "presa_dorada";
    public static final String FORTALEZA_ESCARCHA = "fortaleza_escarcha";
    public static final String CIUDAD_OBSIDIANA = "ciudad_obsidiana";
    public static final String FORTALEZA_OLVIDADA = "fortaleza_olvidada";

    private static final List<Family> ALL = List.of(
            new Family(
                    BASTION_ALBA,
                    "dubaichocolate_craft:bastion_alba",
                    "dubaichocolate_craft:bastion_alba/start"),
            new Family(
                    NIDO_HILANDERA,
                    "dubaichocolate_craft:nido_hilandera",
                    "dubaichocolate_craft:nido_hilandera/start"),
            new Family(
                    PRESA_DORADA,
                    "dubaichocolate_craft:presa_dorada",
                    "dubaichocolate_craft:presa_dorada/start"),
            new Family(
                    FORTALEZA_ESCARCHA,
                    "dubaichocolate_craft:fortaleza_escarcha",
                    "dubaichocolate_craft:fortaleza_escarcha/start"),
            new Family(
                    CIUDAD_OBSIDIANA,
                    "dubaichocolate_craft:ciudad_obsidiana",
                    "dubaichocolate_craft:ciudad_obsidiana/start"),
            new Family(
                    FORTALEZA_OLVIDADA,
                    "dubaichocolate_craft:fortaleza_olvidada",
                    "dubaichocolate_craft:fortaleza_olvidada/start"));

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
