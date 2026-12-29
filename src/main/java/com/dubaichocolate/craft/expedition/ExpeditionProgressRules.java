package com.dubaichocolate.craft.expedition;

/**
 * Reglas puras del progreso de expedición: sellos, victorias y Ruta del Cacao.
 */
public final class ExpeditionProgressRules {
    /**
     * Anota una victoria sobre el jefe de una familia. Devuelve {@code true} si
     * es la primera victoria del jugador en esa familia (le corresponde sello).
     */
    public static boolean recordVictory(ExpeditionProgress progress, String familyId) {
        boolean first = progress.addSeal(familyId);
        progress.addCompletion(familyId);
        return first;
    }

    /**
     * Cuántos sellos de un nivel tiene el jugador sobre el total de familias
     * conocidas de ese nivel.
     */
    public static int sealsAtTier(ExpeditionProgress progress, java.util.Map<String, Integer> tierByFamily, int tier) {
        int count = 0;
        for (java.util.Map.Entry<String, Integer> entry : tierByFamily.entrySet()) {
            if (entry.getValue() == tier && progress.hasSeal(entry.getKey())) {
                count++;
            }
        }
        return count;
    }

    private ExpeditionProgressRules() {
    }
}
