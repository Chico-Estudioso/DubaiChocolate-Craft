package com.dubaichocolate.craft.expedition;

import java.util.List;

/**
 * Definición de una familia de dungeon cargada desde
 * {@code data/<namespace>/dungeon/<id>.json}. Es un modelo de datos puro.
 */
public record ExpeditionDefinition(
        String id,
        int tier,
        String displayName,
        String structure,
        String seal,
        String boss,
        List<Encounter> encounters,
        String chestLoot,
        String bossLoot,
        String blueprint,
        Arena arena,
        Party party) {

    public record Encounter(String mob, String role, int budget, int waves) {
    }

    public record Arena(int halfWidthX, int halfWidthZ) {
    }

    public record Party(int baseSize, int maxSize, boolean enabled) {
    }

    public boolean hasBlueprint() {
        return blueprint != null && !blueprint.isBlank();
    }

    public boolean hasArena() {
        return arena != null;
    }
}
