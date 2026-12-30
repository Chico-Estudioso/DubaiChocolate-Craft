package com.dubaichocolate.craft;

import com.dubaichocolate.craft.dungeon.DungeonFamilies;
import com.dubaichocolate.craft.expedition.BossRewardCatalog;
import com.dubaichocolate.craft.expedition.BossRewardRules;
import com.dubaichocolate.craft.expedition.CampTrades;
import com.dubaichocolate.craft.expedition.RelicCatalog;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BossRewardTest {
    @Test
    void everyFamilyHasARewardWithMaterial() {
        Set<String> ids = new HashSet<>();
        for (DungeonFamilies.Family family : DungeonFamilies.all()) {
            var reward = BossRewardCatalog.find(family.id());
            assertTrue(reward.isPresent(), "Falta el botín de " + family.id());
            assertTrue(ids.add(reward.get().familyId()), "Familia repetida: " + family.id());
            assertTrue(reward.get().materialCount() > 0, "Material sin cantidad: " + family.id());
            assertTrue(reward.get().materialItem().contains(":"), "Id de material no válido: " + reward.get().materialItem());
            assertTrue(reward.get().relicChance() >= 0.0 && reward.get().relicChance() <= 1.0);
        }
        assertEquals(DungeonFamilies.all().size(), BossRewardCatalog.ALL.size());
        assertTrue(BossRewardCatalog.find(null).isEmpty());
        assertTrue(BossRewardCatalog.find("no_existe").isEmpty());
    }

    @Test
    void relicRewardsPointToRealRelics() {
        boolean anyRelic = false;
        for (BossRewardCatalog.BossReward reward : BossRewardCatalog.ALL) {
            if (!reward.hasRelic()) {
                continue;
            }
            anyRelic = true;
            var relic = RelicCatalog.find(reward.relicId());
            assertTrue(relic.isPresent(), "Reliquia inexistente: " + reward.relicId());
            assertEquals("dubaichocolate_craft:" + reward.relicId(), relic.get().resultItem());
        }
        assertTrue(anyRelic, "Ninguna familia entrega reliquia");
    }

    @Test
    void rollWithoutHitGivesOnlyMaterial() {
        BossRewardRules.Outcome outcome = BossRewardRules.resolve(false, true, 0.20, 0.50, 2, 2);
        assertFalse(outcome.relicGranted());
        assertFalse(outcome.duplicateConverted());
        assertEquals(2, outcome.materialCount());
    }

    @Test
    void rollAtChanceBoundaryDoesNotGiveRelic() {
        BossRewardRules.Outcome outcome = BossRewardRules.resolve(false, true, 0.20, 0.20, 2, 2);
        assertFalse(outcome.relicGranted());
        assertEquals(2, outcome.materialCount());
    }

    @Test
    void hitGivesRelicWhenNotUnlocked() {
        BossRewardRules.Outcome outcome = BossRewardRules.resolve(false, true, 0.20, 0.05, 2, 2);
        assertTrue(outcome.relicGranted());
        assertFalse(outcome.duplicateConverted());
        assertEquals(2, outcome.materialCount());
    }

    @Test
    void duplicateRelicConvertsToExtraMaterial() {
        BossRewardRules.Outcome outcome = BossRewardRules.resolve(true, true, 0.20, 0.05, 2, 2);
        assertFalse(outcome.relicGranted());
        assertTrue(outcome.duplicateConverted());
        assertEquals(4, outcome.materialCount());
    }

    @Test
    void familyWithoutRelicNeverRolls() {
        BossRewardRules.Outcome outcome = BossRewardRules.resolve(false, false, 0.0, 0.0, 1, 2);
        assertFalse(outcome.relicGranted());
        assertFalse(outcome.duplicateConverted());
        assertEquals(1, outcome.materialCount());
    }

    @Test
    void tradesHaveValidIdsAndPositiveCounts() {
        Set<String> ids = new HashSet<>();
        for (CampTrades.Trade trade : CampTrades.TRADES) {
            assertTrue(ids.add(trade.id()), "Compra repetida: " + trade.id());
            assertTrue(trade.costItem().contains(":"), "Coste no válido: " + trade.costItem());
            assertTrue(trade.resultItem().contains(":"), "Resultado no válido: " + trade.resultItem());
            assertTrue(trade.costCount() > 0 && trade.resultCount() > 0);
            assertFalse(trade.resultItem().equals("minecraft:arrows"), "Id de flechas incorrecto");
        }
        assertTrue(CampTrades.findTrade("supplies_blaze_powder").isPresent());
        assertTrue(CampTrades.findTrade("supplies_golden_apple").isPresent());
        assertTrue(CampTrades.findTrade("supplies_ender_pearl").isPresent());
    }
}
