package com.dubaichocolate.craft;

import com.dubaichocolate.craft.expedition.CampTrades;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CampTradesTest {
    @Test
    void findsTradesAndBlueprints() {
        assertTrue(CampTrades.findTrade("supplies_bread").isPresent());
        assertTrue(CampTrades.findBlueprint("expedition_hook").isPresent());
        assertTrue(CampTrades.findTrade("no_existe").isEmpty());
        assertTrue(CampTrades.findBlueprint("no_existe").isEmpty());
    }

    @Test
    void enoughComparesCounts() {
        assertTrue(CampTrades.enough(2, 2));
        assertFalse(CampTrades.enough(1, 2));
        assertTrue(CampTrades.enough(5, 0));
    }

    @Test
    void tradesAndBlueprintsHavePositiveAmounts() {
        for (CampTrades.Trade trade : CampTrades.TRADES) {
            assertTrue(trade.costCount() > 0);
            assertTrue(trade.resultCount() > 0);
            assertEquals(trade.id(), trade.id().toLowerCase());
        }
        for (CampTrades.Blueprint blueprint : CampTrades.BLUEPRINTS) {
            assertTrue(blueprint.materialCount() > 0);
            assertFalse(blueprint.requiredFamily().isBlank());
        }
    }
}
