package com.dubaichocolate.craft.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class DccConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue WORLDGEN_ENABLED;
    public static final ModConfigSpec.DoubleValue WORLDGEN_SEPARATION_MULTIPLIER;

    public static final ModConfigSpec.BooleanValue COMBAT_PARTY_SCALING;
    public static final ModConfigSpec.IntValue COMBAT_MAX_PARTY_SIZE;
    public static final ModConfigSpec.DoubleValue COMBAT_MOB_DAMAGE_MULTIPLIER;

    public static final ModConfigSpec.BooleanValue LOOT_GUARANTEED_SEAL;
    public static final ModConfigSpec.BooleanValue LOOT_BOSS_LOOT_PER_PLAYER;
    public static final ModConfigSpec.BooleanValue LOOT_DUPLICATE_PROTECTION;

    public static final ModConfigSpec.BooleanValue CAMP_ALLOW_MULTIPLE;
    public static final ModConfigSpec.IntValue CAMP_MAX_HOME_CAMPS;

    public static final ModConfigSpec.BooleanValue DEBUG_LOG_PLACEMENT;
    public static final ModConfigSpec.BooleanValue DEBUG_STRICT_VALIDATION;
    public static final ModConfigSpec.BooleanValue DEBUG_VERBOSE_DIAGNOSTICS;

    public static final ModConfigSpec SPEC;

    static {
        BUILDER.comment("Configuración general de DubaiChocolate-Craft.");

        BUILDER.push("worldgen");
        WORLDGEN_ENABLED = BUILDER
                .comment("Activa la generación natural de dungeons. Se aplica cuando exista el tipo de colocación propio.")
                .define("enabled", true);
        WORLDGEN_SEPARATION_MULTIPLIER = BUILDER
                .comment("Multiplicador de separación entre dungeons de la misma familia. 1.0 es el valor por defecto.")
                .defineInRange("separationMultiplier", 1.0, 0.5, 5.0);
        BUILDER.pop();

        BUILDER.push("combat");
        COMBAT_PARTY_SCALING = BUILDER
                .comment("Ajusta la dificultad de la dungeon según el número de jugadores.")
                .define("partyScaling", true);
        COMBAT_MAX_PARTY_SIZE = BUILDER
                .comment("Número máximo de jugadores que se tienen en cuenta para el escalado.")
                .defineInRange("maxPartySize", 4, 1, 8);
        COMBAT_MOB_DAMAGE_MULTIPLIER = BUILDER
                .comment("Multiplicador del daño de los mobs de dungeon.")
                .defineInRange("mobDamageMultiplier", 1.0, 0.0, 5.0);
        BUILDER.pop();

        BUILDER.push("loot");
        LOOT_GUARANTEED_SEAL = BUILDER
                .comment("Entrega un Sello de Cacao garantizado la primera vez que cada jugador vence al jefe.")
                .define("guaranteedSeal", true);
        LOOT_BOSS_LOOT_PER_PLAYER = BUILDER
                .comment("Da botín de jefe a cada jugador participante.")
                .define("bossLootPerPlayer", true);
        LOOT_DUPLICATE_PROTECTION = BUILDER
                .comment("Convierte en materiales una tirada de reliquia ya desbloqueada.")
                .define("duplicateProtection", true);
        BUILDER.pop();

        BUILDER.push("camp");
        CAMP_ALLOW_MULTIPLE = BUILDER
                .comment("Permite que un jugador tenga más de un campamento hogar.")
                .define("allowMultipleCamps", false);
        CAMP_MAX_HOME_CAMPS = BUILDER
                .comment("Número máximo de campamentos hogar por jugador.")
                .defineInRange("maxHomeCamps", 1, 1, 8);
        BUILDER.pop();

        BUILDER.push("debug");
        DEBUG_LOG_PLACEMENT = BUILDER
                .comment("Registra en el registro del servidor la colocación de estructuras.")
                .define("logPlacement", false);
        DEBUG_STRICT_VALIDATION = BUILDER
                .comment("Marca como inválidas las definiciones con campos dudosos.")
                .define("strictValidation", false);
        DEBUG_VERBOSE_DIAGNOSTICS = BUILDER
                .comment("Muestra más detalle en los comandos de diagnóstico.")
                .define("verboseDiagnostics", false);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    private DccConfig() {
    }
}
