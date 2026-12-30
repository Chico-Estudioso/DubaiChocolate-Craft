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
    /** Ticks con el objetivo fuera de alcance y sin camino antes de recolocar al jefe. */
    public static final int STUCK_TICKS = 100;
    /** Distancia a partir de la cual el jefe debe acercarse al objetivo. */
    public static final double REACHABLE_DISTANCE = 6.0;

    public static boolean playerInRange(double distanceSqr) {
        return distanceSqr <= ARENA_RADIUS * ARENA_RADIUS;
    }

    public static boolean shouldReset(int noPlayerTicks) {
        return noPlayerTicks >= RESET_TICKS;
    }

    public static boolean isStuck(int stuckTicks) {
        return stuckTicks >= STUCK_TICKS;
    }

    /**
     * El jefe se considera atascado cuando tiene objetivo, ha dejado de
     * moverse (la navegación terminó) y el objetivo sigue lejos.
     */
    public static boolean needsReposition(boolean hasTarget, boolean navigationDone, double distanceSqr) {
        return hasTarget && navigationDone && distanceSqr > REACHABLE_DISTANCE * REACHABLE_DISTANCE;
    }

    private BossResetRules() {
    }
}
