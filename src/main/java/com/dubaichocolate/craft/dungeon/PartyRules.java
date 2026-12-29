package com.dubaichocolate.craft.dungeon;

/**
 * Reglas puras de escalado por grupo (docs/02, sección 9). La vida del jefe sube
 * por cada jugador por encima del tamaño base; el daño sube poco.
 */
public final class PartyRules {
    public static final float HEALTH_PER_EXTRA_PLAYER = 0.5F;
    public static final float DAMAGE_PER_EXTRA_PLAYER = 0.1F;

    public static int effectiveParty(int players, int baseSize, int maxSize, boolean enabled) {
        if (!enabled) {
            return 1;
        }
        int capped = Math.min(Math.max(players, 1), Math.max(1, maxSize));
        return Math.max(1, capped);
    }

    public static float healthMultiplier(int partySize, int baseSize) {
        int extra = Math.max(0, Math.max(1, partySize) - Math.max(1, baseSize));
        return 1.0F + HEALTH_PER_EXTRA_PLAYER * extra;
    }

    public static float damageMultiplier(int partySize, int baseSize) {
        int extra = Math.max(0, Math.max(1, partySize) - Math.max(1, baseSize));
        return 1.0F + DAMAGE_PER_EXTRA_PLAYER * extra;
    }

    private PartyRules() {
    }
}
