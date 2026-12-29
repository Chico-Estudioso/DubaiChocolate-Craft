package com.dubaichocolate.craft.expedition;

import com.dubaichocolate.craft.entity.DungeonMob;
import com.dubaichocolate.craft.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;

/**
 * Zona segura del Campamento de Expedición: impide la aparición natural de
 * mobs hostiles cerca de una Mesa de Planos. No afecta a los mobs de dungeon,
 * a los huevos de aparición, a los comandos ni a las invocaciones.
 */
public final class CampSafety {
    public static final int RADIUS = 24;

    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        Mob mob = event.getEntity();
        if (!(mob instanceof Monster) || mob instanceof DungeonMob) {
            return;
        }
        MobSpawnType type = event.getSpawnType();
        if (type == MobSpawnType.COMMAND || type == MobSpawnType.SPAWN_EGG || type == MobSpawnType.STRUCTURE
                || type == MobSpawnType.MOB_SUMMONED || type == MobSpawnType.TRIGGERED
                || type == MobSpawnType.CONVERSION || type == MobSpawnType.BREEDING) {
            return;
        }
        if (mob.level() instanceof ServerLevel level && isNearCampTable(level, mob.blockPosition())) {
            event.setSpawnCancelled(true);
        }
    }

    public static boolean isNearCampTable(ServerLevel level, BlockPos center) {
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-RADIUS, -16, -RADIUS), center.offset(RADIUS, 16, RADIUS))) {
            if (level.getBlockState(pos).is(ModBlocks.CAMP_TABLE.get())) {
                return true;
            }
        }
        return false;
    }

    private CampSafety() {
    }
}
