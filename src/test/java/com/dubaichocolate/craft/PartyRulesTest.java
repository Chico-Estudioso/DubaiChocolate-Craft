package com.dubaichocolate.craft;

import com.dubaichocolate.craft.dungeon.PartyRules;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PartyRulesTest {
    @Test
    void effectivePartyRespectsLimitsAndSwitch() {
        assertEquals(1, PartyRules.effectiveParty(3, 1, 4, false));
        assertEquals(3, PartyRules.effectiveParty(3, 1, 4, true));
        assertEquals(4, PartyRules.effectiveParty(9, 1, 4, true));
        assertEquals(1, PartyRules.effectiveParty(0, 1, 4, true));
    }

    @Test
    void healthScalesOnlyAboveBaseSize() {
        assertEquals(1.0F, PartyRules.healthMultiplier(1, 1), 0.001F);
        assertEquals(1.5F, PartyRules.healthMultiplier(2, 1), 0.001F);
        assertEquals(2.5F, PartyRules.healthMultiplier(4, 1), 0.001F);
        assertEquals(1.0F, PartyRules.healthMultiplier(2, 2), 0.001F);
    }

    @Test
    void damageScalesGently() {
        assertEquals(1.0F, PartyRules.damageMultiplier(1, 1), 0.001F);
        assertEquals(1.1F, PartyRules.damageMultiplier(2, 1), 0.001F);
    }
}
