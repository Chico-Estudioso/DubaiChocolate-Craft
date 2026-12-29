package com.dubaichocolate.craft.entity.ai;

import com.dubaichocolate.craft.dungeon.ArenaGeometry;
import com.dubaichocolate.craft.entity.AshWarden;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Combate del Alcaide de Ceniza. Fase 1: corte amplio y embestida. Fase 2:
 * además golpe al suelo en área e invocación de hasta dos guardias. Cada
 * ataque tiene aviso, efecto y recuperación (ventana de castigo).
 */
public class AshWardenAttackGoal extends Goal {
    private static final int APPROACH = 0;
    private static final int WINDUP = 1;
    private static final int DASH = 2;
    private static final int RECOVER = 3;

    public static final int SLASH_WINDUP = 20;
    public static final int SLASH_RECOVER = 30;
    public static final int SLASH_COOLDOWN = 30;
    public static final double SLASH_REACH = 4.0;
    public static final double SLASH_MIN_DOT = 0.5;
    public static final float SLASH_DAMAGE = 6.0F;

    public static final int CHARGE_WINDUP = 20;
    public static final int CHARGE_DASH_TICKS = 12;
    public static final int CHARGE_RECOVER = 40;
    public static final int CHARGE_COOLDOWN = 80;
    public static final double CHARGE_MIN_RANGE = 4.0;
    public static final double CHARGE_MAX_RANGE = 14.0;
    public static final double CHARGE_SPEED = 0.85;
    public static final float CHARGE_DAMAGE = 7.0F;

    public static final int SLAM_WINDUP = 30;
    public static final int SLAM_RECOVER = 60;
    public static final int SLAM_COOLDOWN = 120;
    public static final double SLAM_RADIUS = 5.0;
    public static final float SLAM_DAMAGE = 8.0F;

    public static final int SUMMON_WINDUP = 20;
    public static final int SUMMON_RECOVER = 30;
    public static final int SUMMON_COOLDOWN = 200;

    private static final double CLOSE_RANGE = 2.5;

    private enum Attack {
        SLASH, CHARGE, SLAM, SUMMON
    }

    private final AshWarden boss;
    private int state = APPROACH;
    private Attack currentAttack;
    private int timer;
    private int dashTicks;
    private Vec3 dashDirection = Vec3.ZERO;
    private final List<Integer> dashHit = new ArrayList<>();
    private int slashCooldown;
    private int chargeCooldown;
    private int slamCooldown;
    private int summonCooldown;

    public AshWardenAttackGoal(AshWarden boss) {
        this.boss = boss;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.boss.getTarget();
        return this.boss.isFighting() && target != null && target.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.state = APPROACH;
        this.currentAttack = null;
        this.timer = 0;
        this.dashTicks = 0;
        this.dashHit.clear();
    }

    @Override
    public void stop() {
        this.boss.setAggressive(false);
        this.boss.getNavigation().stop();
        this.state = APPROACH;
        this.currentAttack = null;
        this.timer = 0;
        this.dashTicks = 0;
        this.dashHit.clear();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.boss.getTarget();
        if (target == null) {
            return;
        }
        this.tickCooldowns();
        this.boss.getLookControl().setLookAt(target, 30.0F, 30.0F);

        switch (this.state) {
            case APPROACH -> this.tickApproach(target);
            case WINDUP -> this.tickWindup(target);
            case DASH -> this.tickDash();
            case RECOVER -> {
                this.timer--;
                if (this.timer <= 0) {
                    this.state = APPROACH;
                }
            }
            default -> this.state = APPROACH;
        }
    }

    private void tickCooldowns() {
        if (this.slashCooldown > 0) {
            this.slashCooldown--;
        }
        if (this.chargeCooldown > 0) {
            this.chargeCooldown--;
        }
        if (this.slamCooldown > 0) {
            this.slamCooldown--;
        }
        if (this.summonCooldown > 0) {
            this.summonCooldown--;
        }
    }

    private void tickApproach(LivingEntity target) {
        double distSqr = this.boss.distanceToSqr(target);
        if (this.tryStartAttack(distSqr)) {
            return;
        }
        if (distSqr > CLOSE_RANGE * CLOSE_RANGE && this.boss.getNavigation().isDone()) {
            this.boss.getNavigation().moveTo(target, 1.0);
        }
    }

    private boolean tryStartAttack(double distSqr) {
        if (!this.boss.getSensing().hasLineOfSight(this.boss.getTarget())) {
            return false;
        }
        if (this.boss.getPhase() >= 2 && this.summonCooldown <= 0 && this.boss.hasSummonRoom()) {
            this.begin(Attack.SUMMON, SUMMON_WINDUP);
            return true;
        }
        if (this.boss.getPhase() >= 2 && this.slamCooldown <= 0 && distSqr <= SLAM_RADIUS * SLAM_RADIUS) {
            this.begin(Attack.SLAM, SLAM_WINDUP);
            return true;
        }
        if (this.chargeCooldown <= 0
                && distSqr >= CHARGE_MIN_RANGE * CHARGE_MIN_RANGE
                && distSqr <= CHARGE_MAX_RANGE * CHARGE_MAX_RANGE) {
            this.begin(Attack.CHARGE, CHARGE_WINDUP);
            return true;
        }
        if (this.slashCooldown <= 0 && distSqr <= SLASH_REACH * SLASH_REACH) {
            this.begin(Attack.SLASH, SLASH_WINDUP);
            return true;
        }
        return false;
    }

    private void begin(Attack attack, int windupTicks) {
        this.currentAttack = attack;
        this.state = WINDUP;
        this.timer = windupTicks;
        this.boss.getNavigation().stop();
        this.boss.setAggressive(true);
        this.windupSignal();
    }

    private void windupSignal() {
        ServerLevel level = (ServerLevel) this.boss.level();
        switch (this.currentAttack) {
            case SLASH -> this.boss.playSound(SoundEvents.HUSK_AMBIENT, 1.0F, 0.7F);
            case CHARGE -> {
                this.boss.playSound(SoundEvents.RAVAGER_ROAR, 0.9F, 1.2F);
                this.showChargeLine();
            }
            case SLAM -> {
                this.boss.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.2F, 0.6F);
                this.showSlamRing();
            }
            case SUMMON -> {
                this.boss.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 0.9F, 0.7F);
                level.sendParticles(ParticleTypes.SMOKE,
                        this.boss.getX(), this.boss.getY() + 1.5, this.boss.getZ(),
                        16, 0.8, 0.6, 0.8, 0.01);
            }
            default -> {
            }
        }
    }

    private void tickWindup(LivingEntity target) {
        this.timer--;
        if (this.timer > 0) {
            if (this.currentAttack == Attack.CHARGE && this.timer % 5 == 0) {
                this.showChargeLine();
            } else if (this.currentAttack == Attack.SLAM && this.timer % 10 == 0) {
                this.showSlamRing();
            }
            return;
        }
        this.execute(target);
    }

    private void execute(LivingEntity target) {
        switch (this.currentAttack) {
            case SLASH -> {
                this.doSlash();
                this.slashCooldown = SLASH_COOLDOWN;
                this.endAttack(SLASH_RECOVER);
            }
            case CHARGE -> this.startDash(target);
            case SLAM -> {
                this.doSlam();
                this.slamCooldown = SLAM_COOLDOWN;
                this.endAttack(SLAM_RECOVER);
            }
            case SUMMON -> {
                this.doSummon(target);
                this.summonCooldown = SUMMON_COOLDOWN;
                this.endAttack(SUMMON_RECOVER);
            }
            default -> this.endAttack(10);
        }
    }

    private void endAttack(int recoverTicks) {
        this.state = RECOVER;
        this.timer = recoverTicks;
        this.currentAttack = null;
        this.boss.getNavigation().stop();
        this.boss.setAggressive(false);
    }

    private void doSlash() {
        ServerLevel level = (ServerLevel) this.boss.level();
        this.boss.swing(InteractionHand.MAIN_HAND);
        Vec3 look = this.boss.getLookAngle();
        double fx = look.x;
        double fz = look.z;
        double length = Math.sqrt(fx * fx + fz * fz);
        if (length < 1.0E-4) {
            fx = 0.0;
            fz = 1.0;
            length = 1.0;
        }
        fx /= length;
        fz /= length;

        boolean hitAny = false;
        for (Player player : level.getEntitiesOfClass(Player.class,
                this.boss.getBoundingBox().inflate(SLASH_REACH),
                player -> this.boss.canAttack(player) && player.isAlive())) {
            Vec3 delta = player.position().subtract(this.boss.position());
            double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
            double dot = horizontal < 0.5 ? 1.0 : (delta.x * fx + delta.z * fz) / horizontal;
            if (dot < SLASH_MIN_DOT || !this.boss.getSensing().hasLineOfSight(player)) {
                continue;
            }
            player.hurt(this.boss.damageSources().mobAttack(this.boss), SLASH_DAMAGE);
            player.knockback(0.4, -delta.x, -delta.z);
            hitAny = true;
        }
        if (hitAny) {
            this.boss.playSound(SoundEvents.PLAYER_ATTACK_STRONG, 1.0F, 0.7F);
        } else {
            this.boss.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.7F);
        }
    }

    private void startDash(LivingEntity target) {
        Vec3 delta = target.position().subtract(this.boss.position());
        Vec3 direction = new Vec3(delta.x, 0.0, delta.z);
        if (direction.lengthSqr() < 1.0E-4) {
            Vec3 look = this.boss.getLookAngle();
            direction = new Vec3(look.x, 0.0, look.z);
        }
        if (direction.lengthSqr() < 1.0E-4) {
            direction = new Vec3(0.0, 0.0, 1.0);
        }
        this.dashDirection = direction.normalize();
        this.dashTicks = CHARGE_DASH_TICKS;
        this.dashHit.clear();
        this.state = DASH;
        this.boss.playSound(SoundEvents.RAVAGER_ROAR, 0.9F, 1.3F);
    }

    private void tickDash() {
        ServerLevel level = (ServerLevel) this.boss.level();
        this.boss.setDeltaMovement(this.dashDirection.x * CHARGE_SPEED,
                this.boss.getDeltaMovement().y, this.dashDirection.z * CHARGE_SPEED);
        this.boss.hasImpulse = true;

        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class,
                this.boss.getBoundingBox().inflate(0.6),
                entity -> entity instanceof Player player && this.boss.canAttack(player) && player.isAlive()
                        && !this.dashHit.contains(entity.getId()))) {
            this.dashHit.add(victim.getId());
            victim.hurt(this.boss.damageSources().mobAttack(this.boss), CHARGE_DAMAGE);
            victim.knockback(0.8, -this.dashDirection.x, -this.dashDirection.z);
        }

        this.dashTicks--;
        BlockPos home = this.boss.getHomePos();
        boolean outside = home != null && !ArenaGeometry.isInside(
                Mth.floor(this.boss.getX()), Mth.floor(this.boss.getZ()), home.getX(), home.getZ());
        if (this.boss.horizontalCollision || this.dashTicks <= 0 || outside) {
            this.chargeCooldown = CHARGE_COOLDOWN;
            this.boss.setDeltaMovement(this.boss.getDeltaMovement().multiply(0.2, 1.0, 0.2));
            this.endAttack(CHARGE_RECOVER);
        }
    }

    private void doSlam() {
        ServerLevel level = (ServerLevel) this.boss.level();
        this.boss.swing(InteractionHand.MAIN_HAND);
        level.sendParticles(ParticleTypes.EXPLOSION,
                this.boss.getX(), this.boss.getY() + 0.3, this.boss.getZ(), 4, 0.4, 0.1, 0.4, 0.0);
        level.sendParticles(ParticleTypes.LARGE_SMOKE,
                this.boss.getX(), this.boss.getY() + 0.4, this.boss.getZ(),
                24, SLAM_RADIUS * 0.5, 0.15, SLAM_RADIUS * 0.5, 0.02);
        this.boss.playSound(SoundEvents.RAVAGER_ATTACK, 1.2F, 0.5F);

        for (Player player : level.getEntitiesOfClass(Player.class,
                this.boss.getBoundingBox().inflate(SLAM_RADIUS),
                player -> this.boss.canAttack(player) && player.isAlive())) {
            if (player.distanceToSqr(this.boss) > SLAM_RADIUS * SLAM_RADIUS
                    || !this.boss.getSensing().hasLineOfSight(player)) {
                continue;
            }
            Vec3 delta = player.position().subtract(this.boss.position());
            player.hurt(this.boss.damageSources().mobAttack(this.boss), SLAM_DAMAGE);
            player.knockback(0.7, -delta.x, -delta.z);
        }
    }

    private void doSummon(LivingEntity target) {
        ServerLevel level = (ServerLevel) this.boss.level();
        if (this.boss.summonGuards(level, target)) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE,
                    this.boss.getX(), this.boss.getY() + 1.0, this.boss.getZ(),
                    20, 2.0, 0.6, 2.0, 0.02);
            this.boss.playSound(SoundEvents.HUSK_AMBIENT, 1.0F, 0.6F);
        }
    }

    private void showChargeLine() {
        ServerLevel level = (ServerLevel) this.boss.level();
        LivingEntity target = this.boss.getTarget();
        Vec3 direction;
        if (target != null) {
            Vec3 delta = target.position().subtract(this.boss.position());
            direction = new Vec3(delta.x, 0.0, delta.z);
        } else {
            Vec3 look = this.boss.getLookAngle();
            direction = new Vec3(look.x, 0.0, look.z);
        }
        if (direction.lengthSqr() < 1.0E-4) {
            return;
        }
        direction = direction.normalize();
        for (double distance = 1.2; distance <= CHARGE_MAX_RANGE; distance += 1.2) {
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    this.boss.getX() + direction.x * distance,
                    this.boss.getY() + 0.1,
                    this.boss.getZ() + direction.z * distance,
                    1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    private void showSlamRing() {
        ServerLevel level = (ServerLevel) this.boss.level();
        for (int i = 0; i < 16; i++) {
            double angle = Math.PI * 2.0 * i / 16.0;
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    this.boss.getX() + Math.cos(angle) * SLAM_RADIUS,
                    this.boss.getY() + 0.1,
                    this.boss.getZ() + Math.sin(angle) * SLAM_RADIUS,
                    1, 0.0, 0.0, 0.0, 0.0);
        }
    }
}
