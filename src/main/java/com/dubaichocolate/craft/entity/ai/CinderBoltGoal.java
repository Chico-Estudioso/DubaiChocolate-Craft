package com.dubaichocolate.craft.entity.ai;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/**
 * Ataque a distancia con aviso en el suelo: marca un punto, avisa con sonido
 * y llamas durante unos ticks y luego golpea a quien siga dentro del círculo.
 */
public class CinderBoltGoal extends Goal {
    private final Mob mob;
    private final float range;
    private final int windupTicks;
    private final double radius;
    private final float damage;
    private final int cooldownTicks;

    private int cooldown;
    private int timer;
    private Vec3 mark;

    public CinderBoltGoal(Mob mob, float range, int windupTicks, double radius, float damage, int cooldownTicks) {
        this.mob = mob;
        this.range = range;
        this.windupTicks = windupTicks;
        this.radius = radius;
        this.damage = damage;
        this.cooldownTicks = cooldownTicks;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive()
                && this.cooldown <= 0
                && this.mob.distanceToSqr(target) <= (double) this.range * this.range
                && this.mob.getSensing().hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public void start() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }
        this.mark = target.position();
        this.timer = this.windupTicks;
        if (this.mob.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, this.mob.blockPosition(), SoundEvents.BLAZE_SHOOT,
                    SoundSource.HOSTILE, 0.9F, 0.8F);
        }
    }

    @Override
    public void stop() {
        this.mark = null;
        this.timer = 0;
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
        if (target != null) {
            this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
        if (this.mark == null || this.timer <= 0) {
            return;
        }
        if (this.mob.level() instanceof ServerLevel serverLevel) {
            this.warningParticles(serverLevel);
        }
        this.timer--;
        if (this.timer <= 0) {
            this.impact();
            this.mark = null;
            this.cooldown = this.cooldownTicks;
        }
    }

    private void warningParticles(ServerLevel level) {
        Vec3 center = this.mark;
        level.sendParticles(ParticleTypes.SMALL_FLAME,
                center.x, center.y + 0.15, center.z, 10, this.radius * 0.6, 0.1, this.radius * 0.6, 0.01);
        level.sendParticles(ParticleTypes.SMOKE,
                center.x, center.y + 0.05, center.z, 4, this.radius * 0.5, 0.05, this.radius * 0.5, 0.0);
    }

    private void impact() {
        if (!(this.mob.level() instanceof ServerLevel level)) {
            return;
        }
        Vec3 center = this.mark;
        double radiusSqr = this.radius * this.radius;
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class,
                this.mob.getBoundingBox().inflate(this.range), entity -> entity.isAlive() && this.mob.canAttack(entity))) {
            double dx = victim.getX() - center.x;
            double dz = victim.getZ() - center.z;
            if (dx * dx + dz * dz > radiusSqr || Math.abs(victim.getY() - center.y) > 2.5) {
                continue;
            }
            victim.hurt(level.damageSources().inFire(), this.damage);
            victim.igniteForSeconds(3.0F);
        }
        level.sendParticles(ParticleTypes.EXPLOSION,
                center.x, center.y + 0.4, center.z, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.FLAME,
                center.x, center.y + 0.3, center.z, 16, this.radius * 0.4, 0.2, this.radius * 0.4, 0.02);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.BLAZE_BURN,
                SoundSource.HOSTILE, 1.0F, 0.7F);
    }
}
