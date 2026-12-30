package com.dubaichocolate.craft.expedition;

/**
 * Reglas puras del botín de jefe: décide si toca reliquia y, si el jugador ya
 * la tenía desbloqueada, convierte esa tirada en materiales extra.
 */
public final class BossRewardRules {
    /**
     * @param relicGranted       true si se entrega la reliquia
     * @param duplicateConverted true si la reliquia era repetida y se convirtió en materiales
     * @param materialCount      unidades totales de material de familia a entregar
     */
    public record Outcome(boolean relicGranted, boolean duplicateConverted, int materialCount) {
    }

    public static Outcome resolve(
            boolean alreadyUnlocked,
            boolean hasRelic,
            double chance,
            double roll,
            int materialCount,
            int duplicateMultiplier) {
        int base = Math.max(0, materialCount);
        boolean rolled = hasRelic && chance > 0.0 && roll >= 0.0 && roll < chance;
        if (!rolled) {
            return new Outcome(false, false, base);
        }
        if (alreadyUnlocked) {
            return new Outcome(false, true, base * Math.max(1, duplicateMultiplier));
        }
        return new Outcome(true, false, base);
    }

    private BossRewardRules() {
    }
}
