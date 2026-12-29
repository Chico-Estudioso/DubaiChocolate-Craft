package com.dubaichocolate.craft.entity.ai;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * Escupe una telaraña que ralentiza al objetivo a distancia. No hace daño
 * alto: su papel es controlar el movimiento.
 */
public class WebSpitGoal extends Goal {
    private final Mob mob;
    private final float range;
    private final int cooldownTicks;
    private int cooldown;

    public WebSpitGoal(Mob mob, float range, int cooldownTicks) {
        this.mob = mob;
        this.range = range;
        this.cooldownTicks = cooldownTicks;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive()
                && this.mob.distanceToSqr(target) <= (double) this.range * this.range
                && this.mob.hasLineOfSight(target);
    }

    @Override
    public void tick() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return;
        }
        LivingEntity target = this.mob.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this.mob);
        if (this.mob.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    target.getX(), target.getY() + 0.5, target.getZ(), 12, 0.4, 0.5, 0.4, 0.01);
            serverLevel.playSound(null, this.mob.blockPosition(), SoundEvents.SPIDER_AMBIENT,
                    SoundSource.HOSTILE, 0.8F, 1.4F);
        }
        this.cooldown = this.cooldownTicks;
    }
}
