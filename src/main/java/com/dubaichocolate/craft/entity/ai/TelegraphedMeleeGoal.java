package com.dubaichocolate.craft.entity.ai;

import java.util.EnumSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * Ataque cuerpo a cuerpo con aviso: se detiene, avisa con sonido y humo
 * durante unos ticks y solo golpea si el objetivo sigue a su alcance.
 */
public class TelegraphedMeleeGoal extends Goal {
    private static final int APPROACH = 0;
    private static final int WINDUP = 1;
    private static final int RECOVER = 2;

    private final PathfinderMob mob;
    private final double speedModifier;
    private final int windupTicks;
    private final int recoverTicks;
    private final double reach;
    private final SoundEvent windupSound;
    private final SoundEvent hitSound;

    private int state = APPROACH;
    private int timer;

    public TelegraphedMeleeGoal(PathfinderMob mob, double speedModifier, int windupTicks, int recoverTicks,
            double reach, SoundEvent windupSound, SoundEvent hitSound) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.windupTicks = windupTicks;
        this.recoverTicks = recoverTicks;
        this.reach = reach;
        this.windupSound = windupSound;
        this.hitSound = hitSound;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.state = APPROACH;
        this.timer = 0;
    }

    @Override
    public void stop() {
        this.mob.setAggressive(false);
        this.mob.getNavigation().stop();
        this.state = APPROACH;
        this.timer = 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);

        switch (this.state) {
            case APPROACH -> {
                if (this.mob.distanceToSqr(target) <= this.reach * this.reach
                        && this.mob.getSensing().hasLineOfSight(target)) {
                    this.beginWindup();
                } else if (this.mob.getNavigation().isDone()) {
                    this.mob.getNavigation().moveTo(target, this.speedModifier);
                }
            }
            case WINDUP -> {
                this.timer--;
                if (this.timer <= 0) {
                    this.strike(target);
                    this.state = RECOVER;
                    this.timer = this.recoverTicks;
                    this.mob.setAggressive(false);
                }
            }
            case RECOVER -> {
                this.timer--;
                if (this.timer <= 0) {
                    this.state = APPROACH;
                }
            }
            default -> this.state = APPROACH;
        }
    }

    private void beginWindup() {
        this.state = WINDUP;
        this.timer = this.windupTicks;
        this.mob.getNavigation().stop();
        this.mob.setAggressive(true);
        this.mob.playSound(this.windupSound, 1.0F, 0.9F);
        if (this.mob.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SMOKE,
                    this.mob.getX(), this.mob.getY() + 1.4, this.mob.getZ(),
                    8, 0.3, 0.4, 0.3, 0.01);
        }
    }

    private void strike(LivingEntity target) {
        double strikeReach = this.reach + 0.5;
        if (target.isAlive() && this.mob.distanceToSqr(target) <= strikeReach * strikeReach
                && this.mob.getSensing().hasLineOfSight(target)) {
            this.mob.swing(InteractionHand.MAIN_HAND);
            this.mob.doHurtTarget(target);
            this.mob.playSound(this.hitSound, 1.0F, 0.8F);
        }
    }
}
