package com.dubaichocolate.craft;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.dubaichocolate.craft.dungeon.WaveRules;
import org.junit.jupiter.api.Test;

class WaveRulesTest {
    @Test
    void elLimiteBaseEsDeCuatroActivos() {
        assertEquals(4, WaveRules.activeLimit(1, true, 4));
        assertEquals(4, WaveRules.activeLimit(0, true, 4));
    }

    @Test
    void elLimiteSubeDosPorJugadorHastaElTope() {
        assertEquals(6, WaveRules.activeLimit(2, true, 4));
        assertEquals(8, WaveRules.activeLimit(3, true, 4));
        assertEquals(9, WaveRules.activeLimit(4, true, 4));
        assertEquals(9, WaveRules.activeLimit(8, true, 4));
    }

    @Test
    void sinEscaladoPorGrupoSeUsaElLimiteBase() {
        assertEquals(4, WaveRules.activeLimit(4, false, 4));
    }

    @Test
    void elTamanoMaximoDeGrupoLimitaElEscalado() {
        assertEquals(6, WaveRules.activeLimit(4, true, 2));
    }

    @Test
    void laOleadaNoSuperaElCupoRestanteNiElPresupuesto() {
        assertEquals(2, WaveRules.nextWaveSize(6, 4, 0));
        assertEquals(1, WaveRules.nextWaveSize(1, 4, 0));
        assertEquals(1, WaveRules.nextWaveSize(6, 4, 3));
        assertEquals(0, WaveRules.nextWaveSize(6, 4, 4));
        assertEquals(0, WaveRules.nextWaveSize(0, 4, 0));
        assertEquals(2, WaveRules.nextWaveSize(6, 6, 4));
    }
}
