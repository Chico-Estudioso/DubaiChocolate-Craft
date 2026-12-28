package com.dubaichocolate.craft.dungeon;

/**
 * Reglas puras del presupuesto de oleadas (docs/02, T1).
 */
public final class WaveRules {
    public static final int BASE_ACTIVE = 4;
    public static final int ACTIVE_PER_EXTRA_PLAYER = 2;
    public static final int MAX_ACTIVE = 9;
    public static final int WAVE_SIZE = 2;

    public static int activeLimit(int players, boolean partyScaling, int maxPartySize) {
        int party = Math.max(1, Math.min(players, Math.max(1, maxPartySize)));
        if (!partyScaling) {
            party = 1;
        }
        return Math.min(MAX_ACTIVE, BASE_ACTIVE + ACTIVE_PER_EXTRA_PLAYER * (party - 1));
    }

    public static int nextWaveSize(int remaining, int activeLimit, int active) {
        int room = Math.max(0, activeLimit - active);
        return Math.max(0, Math.min(WAVE_SIZE, Math.min(remaining, room)));
    }

    private WaveRules() {
    }
}
