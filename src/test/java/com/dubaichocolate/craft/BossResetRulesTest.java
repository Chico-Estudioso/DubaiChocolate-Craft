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

    @Test
    void elJefeAtascadoSeDetectaTrasCincoSegundosSinCamino() {
        assertFalse(BossResetRules.isStuck(0));
        assertFalse(BossResetRules.isStuck(BossResetRules.STUCK_TICKS - 1));
        assertTrue(BossResetRules.isStuck(BossResetRules.STUCK_TICKS));
    }

    @Test
    void elJefeEstaAtascadoSiTieneObjetivoLejosYSinCamino() {
        double far = BossResetRules.REACHABLE_DISTANCE + 1.0;
        double near = BossResetRules.REACHABLE_DISTANCE - 1.0;
        assertTrue(BossResetRules.needsReposition(true, true, far * far));
        assertFalse(BossResetRules.needsReposition(true, false, far * far));
        assertFalse(BossResetRules.needsReposition(false, true, far * far));
        assertFalse(BossResetRules.needsReposition(true, true, near * near));
    }
}
