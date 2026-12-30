package com.dubaichocolate.craft.expedition;

import com.dubaichocolate.craft.DubaiChocolateMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Respiro de los braseros: un jugador junto a un brasero de alma encendido
 * (hoguera de alma) recupera congelación. No cura ni quita efectos.
 */
@EventBusSubscriber(modid = DubaiChocolateMod.MOD_ID)
public final class FrostComfort {
    public static final int HORIZONTAL = 6;
    public static final int VERTICAL = 4;
    public static final int WARMTH_PER_SECOND = 80;

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || player.tickCount % 20 != 0) {
            return;
        }
        if (player.getTicksFrozen() <= 0) {
            return;
        }
        if (isNearLitSoulBrazier(player.level(), player.blockPosition())) {
            player.setTicksFrozen(Math.max(0, player.getTicksFrozen() - WARMTH_PER_SECOND));
        }
    }

    public static boolean isNearLitSoulBrazier(Level level, BlockPos center) {
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-HORIZONTAL, -VERTICAL, -HORIZONTAL),
                center.offset(HORIZONTAL, VERTICAL, HORIZONTAL))) {
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.SOUL_CAMPFIRE) && state.getValue(CampfireBlock.LIT)) {
                return true;
            }
        }
        return false;
    }

    private FrostComfort() {
    }
}
