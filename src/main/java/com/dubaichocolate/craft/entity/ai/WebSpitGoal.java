package com.dubaichocolate.craft.entity.ai;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/**
 * Escupe una telaraña que ralentiza al objetivo a distancia. Antes de lanzarla
 * avisa con sonido y nubes en el punto marcado; si el objetivo se mueve del
 * círculo, falla. No hace daño alto: su papel es controlar el movimiento.
 */
public class WebSpitGoal extends Goal {
    private static final int WINDUP_TICKS = 15;

    private final Mob mob;
    private final float range;
    private final int cooldownTicks;
    private int cooldown;
    private int windup;
    private Vec3 mark;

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
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void stop() {
        this.windup = 0;
        this.mark = null;
    }

    @Override
    public void tick() {
        if (this.cooldown > 0) {
            this.cooldown--;
        }
        LivingEntity target = this.mob.getTarget();
        if (target == null || !target.isAlive()) {
            this.windup = 0;
            this.mark = null;
            return;
        }
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);

        if (this.windup > 0) {
            this.windup--;
            if (this.mob.level() instanceof ServerLevel serverLevel) {
                this.warningParticles(serverLevel);
            }
            if (this.windup == 0) {
                this.fire(target);
            }
            return;
        }
        if (this.cooldown > 0) {
            return;
        }
        if (this.mob.distanceToSqr(target) > (double) this.range * this.range
                || !this.mob.getSensing().hasLineOfSight(target)) {
            return;
        }
        this.beginWindup(target);
    }

    private void beginWindup(LivingEntity target) {
        this.mark = target.position();
        this.windup = WINDUP_TICKS;
        if (this.mob.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, this.mob.blockPosition(), SoundEvents.SPIDER_AMBIENT,
                    SoundSource.HOSTILE, 0.7F, 1.6F);
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    this.mob.getX(), this.mob.getY() + 1.0, this.mob.getZ(),
                    8, 0.3, 0.4, 0.3, 0.01);
        }
    }

    private void warningParticles(ServerLevel level) {
        if (this.mark == null) {
            return;
        }
        level.sendParticles(ParticleTypes.SMOKE,
                this.mark.x, this.mark.y + 0.2, this.mark.z, 4, 0.4, 0.1, 0.4, 0.0);
    }

    private void fire(LivingEntity target) {
        Vec3 center = this.mark;
        this.mark = null;
        this.cooldown = this.cooldownTicks;
        if (center == null || !target.isAlive()) {
            return;
        }
        double dx = target.getX() - center.x;
        double dz = target.getZ() - center.z;
        double radius = 2.5;
        if (dx * dx + dz * dz > radius * radius
                || target.distanceToSqr(this.mob) > (double) (this.range + 2.0F) * (this.range + 2.0F)
                || !this.mob.getSensing().hasLineOfSight(target)) {
            return;
        }
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this.mob);
        if (this.mob.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    target.getX(), target.getY() + 0.5, target.getZ(), 12, 0.4, 0.5, 0.4, 0.01);
            serverLevel.playSound(null, this.mob.blockPosition(), SoundEvents.SPIDER_AMBIENT,
                    SoundSource.HOSTILE, 0.8F, 1.4F);
        }
    }
}
