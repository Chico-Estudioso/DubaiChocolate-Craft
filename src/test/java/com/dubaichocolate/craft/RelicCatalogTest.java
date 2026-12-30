package com.dubaichocolate.craft;

import com.dubaichocolate.craft.expedition.CampTrades;
import com.dubaichocolate.craft.expedition.RelicCatalog;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RelicCatalogTest {
    @Test
    void findsRelics() {
        assertTrue(RelicCatalog.find("expedition_hook").isPresent());
        assertTrue(RelicCatalog.find("mist_boots").isPresent());
        assertTrue(RelicCatalog.find("no_existe").isEmpty());
        assertTrue(RelicCatalog.find(null).isEmpty());
    }

    @Test
    void everyRelicHasABlueprintAndPositiveCosts() {
        Set<String> ids = new HashSet<>();
        for (RelicCatalog.Relic relic : RelicCatalog.ALL) {
            assertTrue(ids.add(relic.id()), "Id repetido: " + relic.id());
            assertTrue(CampTrades.findBlueprint(relic.blueprintId()).isPresent(),
                    "Falta el plano de " + relic.id());
            assertFalse(relic.costs().isEmpty(), "Sin coste: " + relic.id());
            for (RelicCatalog.Cost cost : relic.costs()) {
                assertTrue(cost.count() > 0);
                assertTrue(cost.itemId().contains(":"), "Id de objeto no válido: " + cost.itemId());
            }
            assertEquals("dubaichocolate_craft:" + relic.id(), relic.resultItem());
        }
    }
}
