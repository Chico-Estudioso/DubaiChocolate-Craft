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
 * Escupe una telaraña que ralentiza al objetivo a distancia. Tiene aviso
 * previo con sonido y partículas, y un tiempo de recarga. No hace daño alto:
 * su papel es controlar el movimiento.
 */
public class WebSpitGoal extends Goal {
    private static final int WINDUP_TICKS = 10;

    private final Mob mob;
    private final float range;
    private final int cooldownTicks;
    private int cooldown;
    private int windup;

    public WebSpitGoal(Mob mob, float range, int cooldownTicks) {
        this.mob = mob;
        this.range = range;
        this.cooldownTicks = cooldownTicks;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        return this.windup > 0 || (target != null && target.isAlive()
                && this.cooldown <= 0
                && this.mob.distanceToSqr(target) <= (double) this.range * this.range
                && this.mob.hasLineOfSight(target));
    }

    @Override
    public boolean canContinueToUse() {
        return this.windup > 0 || this.canUse();
    }

    @Override
    public void stop() {
        this.windup = 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.cooldown > 0) {
            this.cooldown--;
        }
        LivingEntity target = this.mob.getTarget();
        if (this.windup > 0) {
            this.windup--;
            if (this.mob.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CLOUD,
                        this.mob.getX(), this.mob.getY(1.2), this.mob.getZ(),
                        6, 0.3, 0.3, 0.3, 0.01);
            }
            if (this.windup == 0) {
                this.spit(target);
            }
            return;
        }
        if (this.cooldown > 0 || target == null || !target.isAlive()) {
            return;
        }
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (this.mob.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, this.mob.blockPosition(), SoundEvents.SPIDER_AMBIENT,
                    SoundSource.HOSTILE, 0.8F, 1.4F);
        }
        this.windup = WINDUP_TICKS;
    }

    private void spit(LivingEntity target) {
        this.cooldown = this.cooldownTicks;
        if (target == null || !target.isAlive()) {
            return;
        }
        double reach = this.range * 1.2;
        if (this.mob.distanceToSqr(target) > reach * reach) {
            return;
        }
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this.mob);
        if (this.mob.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    target.getX(), target.getY() + 0.5, target.getZ(), 12, 0.4, 0.5, 0.4, 0.01);
        }
    }
}
