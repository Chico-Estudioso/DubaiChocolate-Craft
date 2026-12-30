package com.dubaichocolate.craft.expedition;

import java.util.List;
import java.util.Optional;

/**
 * Botín de jefe por familia: material de familia garantizado para cada
 * participante y reliquia opcional con su probabilidad. Las familias sin
 * reliquia asignada solo entregan materiales.
 */
public final class BossRewardCatalog {
    /** Multiplicador del material cuando la tirada de reliquia sale repetida. */
    public static final int DUPLICATE_MATERIAL_MULTIPLIER = 2;

    public record BossReward(String familyId, String materialItem, int materialCount, String relicId, double relicChance) {
        public boolean hasRelic() {
            return relicId != null && !relicId.isEmpty() && relicChance > 0.0;
        }
    }

    public static final List<BossReward> ALL = List.of(
            new BossReward("bastion_alba", "dubaichocolate_craft:ash_plate", 2,
                    "expedition_hook", 0.20),
            new BossReward("nido_hilandera", "dubaichocolate_craft:silk_reinforced", 2,
                    "mist_boots", 0.20),
            new BossReward("presa_dorada", "dubaichocolate_craft:enchanted_sailcloth", 2, "", 0.0),
            new BossReward("fortaleza_escarcha", "dubaichocolate_craft:frost_core", 1,
                    "elemental_blade", 0.20),
            new BossReward("ciudad_obsidiana", "dubaichocolate_craft:forged_obsidian", 2,
                    "heavy_armor", 0.20),
            new BossReward("fortaleza_olvidada", "dubaichocolate_craft:forgotten_core", 1,
                    "threshold_amulet", 0.20));

    public static Optional<BossReward> find(String familyId) {
        if (familyId == null) {
            return Optional.empty();
        }
        return ALL.stream().filter(reward -> reward.familyId().equals(familyId)).findFirst();
    }

    private BossRewardCatalog() {
    }
}
