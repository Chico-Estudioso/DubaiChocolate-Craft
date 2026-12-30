package com.dubaichocolate.craft.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Gancho de Expedición: al usarlo lanza un gancho en la dirección de la mirada
 * y tira del jugador hacia el primer bloque sólido que encuentra. No atraviesa
 * bloques: el trazado se detiene en el primero. Tiene enfriamiento.
 */
public class ExpeditionHookItem extends Item {
    public static final double MAX_RANGE = 24.0;
    public static final int COOLDOWN_TICKS = 60;
    private static final double MIN_DISTANCE = 3.0;
    private static final double PULL_STRENGTH = 0.85;
    private static final double PULL_UP = 0.25;

    public ExpeditionHookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isPassenger() || player.isInWater()) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(MAX_RANGE));
        BlockHitResult hit = level.clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        Vec3 target = hit.getLocation();
        Vec3 toTarget = target.subtract(player.position().add(0.0, player.getBbHeight() * 0.5, 0.0));
        if (toTarget.length() < MIN_DISTANCE) {
            return InteractionResultHolder.pass(stack);
        }
        Vec3 pull = toTarget.normalize().scale(PULL_STRENGTH).add(0.0, PULL_UP, 0.0);
        player.setDeltaMovement(pull);
        player.hurtMarked = true;
        player.resetFallDistance();
        level.playSound(null, player.blockPosition(), SoundEvents.FISHING_BOBBER_THROW,
                SoundSource.PLAYERS, 1.0F, 1.2F);
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        return InteractionResultHolder.success(stack);
    }
}
