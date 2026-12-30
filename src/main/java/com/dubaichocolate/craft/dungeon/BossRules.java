package com.dubaichocolate.craft.dungeon;

/**
 * Reglas puras comunes de los jefes de expedición: fase 2, reinicio cuando no
 * quedan jugadores cerca y recolocación cuando el jefe se atasca.
 */
public final class BossRules {
    /** Porcentaje de vida a partir del cual empieza la fase 2. */
    public static final float PHASE_TWO_HEALTH_FRACTION = 0.5F;
    /** Ticks sin jugadores cerca antes de reiniciar la pelea. */
    public static final int RESET_TICKS = 200;
    /** Ticks con el objetivo fuera de alcance y sin camino antes de recolocar al jefe. */
    public static final int STUCK_TICKS = 100;
    /** Distancia a partir de la cual el jefe debe acercarse al objetivo. */
    public static final double REACHABLE_DISTANCE = 6.0;

    public static int phaseFor(float health, float maxHealth) {
        if (maxHealth <= 0.0F) {
            return 1;
        }
        return health <= maxHealth * PHASE_TWO_HEALTH_FRACTION ? 2 : 1;
    }

    public static boolean shouldReset(int noPlayerTicks) {
        return noPlayerTicks >= RESET_TICKS;
    }

    public static boolean outOfLeash(double distanceSqr, double radius) {
        return distanceSqr > radius * radius;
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

    private BossRules() {
    }
}
