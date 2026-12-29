package com.dubaichocolate.craft.dungeon;

/**
 * Reglas puras del Alcaide de Ceniza (docs/02, jefes T1).
 */
public final class WardenRules {
    /** Porcentaje de vida a partir del cual empieza la fase 2. */
    public static final float PHASE_TWO_HEALTH_FRACTION = 0.5F;
    /** Ticks sin jugadores en la arena antes de reiniciar la pelea. */
    public static final int RESET_TICKS = 200;
    /** Máximo de guardias invocados vivos a la vez. */
    public static final int MAX_SUMMONS = 2;

    public static int phaseFor(float health, float maxHealth) {
        if (maxHealth <= 0.0F) {
            return 1;
        }
        return health <= maxHealth * PHASE_TWO_HEALTH_FRACTION ? 2 : 1;
    }

    public static boolean shouldReset(int noPlayerTicks) {
        return noPlayerTicks >= RESET_TICKS;
    }

    public static boolean canSummon(int aliveSummons) {
        return aliveSummons < MAX_SUMMONS;
    }

    private WardenRules() {
    }
}
