package com.dubaichocolate.craft.expedition;

import java.util.List;
import java.util.Optional;

/**
 * Catálogo de reliquias fabricables en el campamento. Cada reliquia exige su
 * plano desbloqueado y consume los materiales indicados.
 */
public final class RelicCatalog {
    public record Cost(String itemId, int count) {
    }

    public record Relic(String id, String blueprintId, String resultItem, List<Cost> costs) {
    }

    public static final List<Relic> ALL = List.of(
            new Relic(
                    "expedition_hook",
                    "expedition_hook",
                    "dubaichocolate_craft:expedition_hook",
                    List.of(
                            new Cost("dubaichocolate_craft:enchanted_sailcloth", 4),
                            new Cost("dubaichocolate_craft:silk_reinforced", 2))),
            new Relic(
                    "mist_boots",
                    "mist_boots",
                    "dubaichocolate_craft:mist_boots",
                    List.of(
                            new Cost("dubaichocolate_craft:silk_reinforced", 4),
                            new Cost("dubaichocolate_craft:enchanted_sailcloth", 2))),
            new Relic(
                    "heavy_armor",
                    "heavy_armor",
                    "dubaichocolate_craft:heavy_armor",
                    List.of(
                            new Cost("dubaichocolate_craft:forged_obsidian", 4),
                            new Cost("dubaichocolate_craft:silk_reinforced", 2))),
            new Relic(
                    "elemental_blade",
                    "elemental_blade",
                    "dubaichocolate_craft:elemental_blade",
                    List.of(
                            new Cost("dubaichocolate_craft:frost_core", 2),
                            new Cost("dubaichocolate_craft:forged_obsidian", 2))),
            new Relic(
                    "threshold_amulet",
                    "threshold_amulet",
                    "dubaichocolate_craft:threshold_amulet",
                    List.of(
                            new Cost("dubaichocolate_craft:forgotten_core", 2),
                            new Cost("dubaichocolate_craft:enchanted_sailcloth", 2))));

    public static Optional<Relic> find(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return ALL.stream().filter(relic -> relic.id().equals(id)).findFirst();
    }

    private RelicCatalog() {
    }
}
