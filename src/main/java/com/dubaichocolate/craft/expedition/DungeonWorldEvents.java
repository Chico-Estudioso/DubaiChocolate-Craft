package com.dubaichocolate.craft.expedition;

import com.dubaichocolate.craft.blockentity.ExpeditionCoreBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.ChestBlock;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Eventos de mundo que actualizan el estado compartido de una instancia: por
 * ahora, anota los cofres abiertos cerca de un Núcleo de Expedición.
 */
public final class DungeonWorldEvents {
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!(event.getLevel().getBlockState(event.getPos()).getBlock() instanceof ChestBlock)) {
            return;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        ExpeditionCoreBlockEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (ExpeditionCoreBlockEntity core : ExpeditionCoreBlockEntity.findNear(level, event.getPos(), 3)) {
            double distance = core.getBlockPos().distSqr(event.getPos());
            if (distance < best) {
                best = distance;
                nearest = core;
            }
        }
        if (nearest == null) {
            return;
        }
        DungeonStates states = DungeonStates.get(level);
        DungeonInstance instance = states.getOrCreate(nearest.getBlockPos().asLong(), nearest.getFamily());
        if (instance.markChestOpened(event.getPos().asLong())) {
            states.setDirty();
        }
    }

    private DungeonWorldEvents() {
    }
}
