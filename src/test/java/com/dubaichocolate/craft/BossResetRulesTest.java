package com.dubaichocolate.craft;

import com.dubaichocolate.craft.dungeon.BossResetRules;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BossResetRulesTest {
    @Test
    void elJefeSeReiniciaTrasDiezSegundosSinJugadoresCerca() {
        assertFalse(BossResetRules.shouldReset(199));
        assertTrue(BossResetRules.shouldReset(200));
        assertTrue(BossResetRules.shouldReset(400));
    }

    @Test
    void elRadioDePeleaEsDeTreintaYDosBloques() {
        assertTrue(BossResetRules.playerInRange(0.0));
        assertTrue(BossResetRules.playerInRange(32.0 * 32.0));
        assertFalse(BossResetRules.playerInRange(32.0 * 32.0 + 1.0));
    }
}
