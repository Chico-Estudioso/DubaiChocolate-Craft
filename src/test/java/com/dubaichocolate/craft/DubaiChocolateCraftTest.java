package com.dubaichocolate.craft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dubaichocolate.craft.config.DccConfig;
import java.util.List;
import org.junit.jupiter.api.Test;

class DubaiChocolateCraftTest {
    @Test
    void modIdCumpleElPatronDeNeoForge() {
        assertEquals("dubaichocolate_craft", DubaiChocolateMod.MOD_ID);
        assertTrue(DubaiChocolateMod.MOD_ID.matches("[a-z][a-z0-9_]{1,63}"));
    }

    @Test
    void laConfiguracionBaseSeConstruyeConSusValoresPorDefecto() {
        assertNotNull(DccConfig.SPEC);

        assertEquals(true, DccConfig.WORLDGEN_ENABLED.getDefault());
        assertEquals(1.0, DccConfig.WORLDGEN_SEPARATION_MULTIPLIER.getDefault());
        assertEquals(true, DccConfig.COMBAT_PARTY_SCALING.getDefault());
        assertEquals(4, DccConfig.COMBAT_MAX_PARTY_SIZE.getDefault());
        assertEquals(1.0, DccConfig.COMBAT_MOB_DAMAGE_MULTIPLIER.getDefault());
        assertEquals(true, DccConfig.LOOT_GUARANTEED_SEAL.getDefault());
        assertEquals(true, DccConfig.LOOT_BOSS_LOOT_PER_PLAYER.getDefault());
        assertEquals(true, DccConfig.LOOT_DUPLICATE_PROTECTION.getDefault());
        assertEquals(false, DccConfig.CAMP_ALLOW_MULTIPLE.getDefault());
        assertEquals(1, DccConfig.CAMP_MAX_HOME_CAMPS.getDefault());
        assertEquals(false, DccConfig.DEBUG_LOG_PLACEMENT.getDefault());
        assertEquals(false, DccConfig.DEBUG_STRICT_VALIDATION.getDefault());
        assertEquals(false, DccConfig.DEBUG_VERBOSE_DIAGNOSTICS.getDefault());
    }

    @Test
    void lasCategoriasDeConfiguracionTienenLasRutasPrevistas() {
        assertEquals(List.of("worldgen", "enabled"), DccConfig.WORLDGEN_ENABLED.getPath());
        assertEquals(List.of("worldgen", "separationMultiplier"), DccConfig.WORLDGEN_SEPARATION_MULTIPLIER.getPath());
        assertEquals(List.of("combat", "partyScaling"), DccConfig.COMBAT_PARTY_SCALING.getPath());
        assertEquals(List.of("combat", "maxPartySize"), DccConfig.COMBAT_MAX_PARTY_SIZE.getPath());
        assertEquals(List.of("loot", "guaranteedSeal"), DccConfig.LOOT_GUARANTEED_SEAL.getPath());
        assertEquals(List.of("camp", "maxHomeCamps"), DccConfig.CAMP_MAX_HOME_CAMPS.getPath());
        assertEquals(List.of("debug", "logPlacement"), DccConfig.DEBUG_LOG_PLACEMENT.getPath());
    }
}
