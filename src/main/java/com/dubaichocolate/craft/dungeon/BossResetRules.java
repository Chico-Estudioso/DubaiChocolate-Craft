package com.dubaichocolate.craft.dungeon;

/**
 * Reglas comunes de los jefes de familia: radio de pelea y tiempo sin
 * jugadores cerca antes de reiniciar la pelea (vida completa, fase 1,
 * invocados retirados y vuelta al punto de inicio).
 */
public final class BossResetRules {
    /** Radio alrededor del jefe dentro del cual cuenta un jugador. */
    public static final double ARENA_RADIUS = 32.0;
    /** Ticks sin jugadores cerca antes de reiniciar la pelea. */
    public static final int RESET_TICKS = 200;

    public static boolean playerInRange(double distanceSqr) {
        return distanceSqr <= ARENA_RADIUS * ARENA_RADIUS;
    }

    public static boolean shouldReset(int noPlayerTicks) {
        return noPlayerTicks >= RESET_TICKS;
    }

    private BossResetRules() {
    }
}
