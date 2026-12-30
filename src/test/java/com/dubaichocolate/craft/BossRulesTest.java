package com.dubaichocolate.craft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dubaichocolate.craft.dungeon.BossRules;
import org.junit.jupiter.api.Test;

class BossRulesTest {
    @Test
    void laFaseDosEmpiezaEnLaMitadDeVida() {
        assertEquals(1, BossRules.phaseFor(320.0F, 320.0F));
        assertEquals(1, BossRules.phaseFor(160.5F, 320.0F));
        assertEquals(2, BossRules.phaseFor(160.0F, 320.0F));
        assertEquals(2, BossRules.phaseFor(1.0F, 320.0F));
        assertEquals(1, BossRules.phaseFor(10.0F, 0.0F));
    }

    @Test
    void laPeleaSeReiniciaTrasDiezSegundosSinJugadoresCerca() {
        assertFalse(BossRules.shouldReset(0));
        assertFalse(BossRules.shouldReset(BossRules.RESET_TICKS - 1));
        assertTrue(BossRules.shouldReset(BossRules.RESET_TICKS));
        assertTrue(BossRules.shouldReset(BossRules.RESET_TICKS + 100));
    }

    @Test
    void elJefeAtascadoSeDetectaTrasCincoSegundosSinCamino() {
        assertFalse(BossRules.isStuck(0));
        assertFalse(BossRules.isStuck(BossRules.STUCK_TICKS - 1));
        assertTrue(BossRules.isStuck(BossRules.STUCK_TICKS));
    }

    @Test
    void elJefeEstaAtascadoSiTieneObjetivoLejosYSinCamino() {
        double far = BossRules.REACHABLE_DISTANCE + 1.0;
        double near = BossRules.REACHABLE_DISTANCE - 1.0;
        assertTrue(BossRules.needsReposition(true, true, far * far));
        assertFalse(BossRules.needsReposition(true, false, far * far));
        assertFalse(BossRules.needsReposition(false, true, far * far));
        assertFalse(BossRules.needsReposition(true, true, near * near));
    }

    @Test
    void laCorreaDelJefeUsaElRadioAlCuadrado() {
        assertFalse(BossRules.outOfLeash(32.0 * 32.0, 32.0));
        assertTrue(BossRules.outOfLeash((32.0 + 0.5) * (32.0 + 0.5), 32.0));
    }
}
