package com.dubaichocolate.craft;

import com.dubaichocolate.craft.expedition.ExpeditionProgress;
import com.dubaichocolate.craft.expedition.ExpeditionProgressRules;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExpeditionProgressTest {
    @Test
    void firstVictoryGrantsSealAndLaterOnesDoNot() {
        ExpeditionProgress progress = new ExpeditionProgress();

        assertTrue(ExpeditionProgressRules.recordVictory(progress, "bastion_alba"));
        assertFalse(ExpeditionProgressRules.recordVictory(progress, "bastion_alba"));

        assertTrue(progress.hasSeal("bastion_alba"));
        assertEquals(2, progress.completionsOf("bastion_alba"));
    }

    @Test
    void sealsAreCountedPerTier() {
        ExpeditionProgress progress = new ExpeditionProgress();
        ExpeditionProgressRules.recordVictory(progress, "bastion_alba");
        Map<String, Integer> tiers = Map.of("bastion_alba", 1, "nido_hilandera", 2);

        assertEquals(1, ExpeditionProgressRules.sealsAtTier(progress, tiers, 1));
        assertEquals(0, ExpeditionProgressRules.sealsAtTier(progress, tiers, 2));
    }

    @Test
    void discoverAndCollectionsDoNotDuplicate() {
        ExpeditionProgress progress = new ExpeditionProgress();

        assertTrue(progress.discover("bastion_alba"));
        assertFalse(progress.discover("bastion_alba"));
        assertTrue(progress.addBlueprint("expedition_hook"));
        assertFalse(progress.addBlueprint("expedition_hook"));
        assertTrue(progress.addRelic("expedition_hook"));
        assertEquals(1, progress.discovered().size());
        assertEquals(1, progress.blueprints().size());
        assertEquals(1, progress.relics().size());
    }
}
