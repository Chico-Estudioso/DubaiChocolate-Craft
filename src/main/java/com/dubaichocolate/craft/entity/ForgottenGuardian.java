package com.dubaichocolate.craft.entity;

import com.dubaichocolate.craft.entity.ai.TelegraphedMeleeGoal;
import com.dubaichocolate.craft.registry.ModForgotten;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * El Guardián Olvidado: jefe de la Fortaleza Olvidada. Fase 1: golpe avisado.
 * Fase 2 (al 50 % de vida): invoca hasta dos Autómatas Olvidados y acelera.
 */
public class ForgottenGuardian extends PhaseBoss {
    private static final int SUMMON_RADIUS = 32;
    private static final int MAX_SUMMONS = 2;
    private static final int SUMMON_COOLDOWN_TICKS = 160;
    private static final double BASE_HEALTH = 320.0;
    private static final double BASE_SPEED = 0.21;

    public ForgottenGuardian(EntityType<? extends ForgottenGuardian> entityType, Level level) {
        super(entityType, level, BASE_HEALTH, BASE_SPEED, MAX_SUMMONS, SUMMON_COOLDOWN_TICKS,
                BossEvent.BossBarColor.YELLOW, "entity.dubaichocolate_craft.forgotten_guardian");
        this.xpReward = 120;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.ATTACK_DAMAGE, 11.0)
                .add(Attributes.ATTACK_KNOCKBACK, 0.8)
                .add(Attributes.FOLLOW_RANGE, 28.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
                .add(Attributes.ARMOR, 8.0);
    }

    @Override
    protected void registerGoals() {
        this.registerBaseGoals();
        this.goalSelector.addGoal(2, new TelegraphedMeleeGoal(
                this, 1.0, 20, 30, 3.0,
                SoundEvents.SKELETON_AMBIENT, SoundEvents.PLAYER_ATTACK_STRONG));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    protected void onEnterPhaseTwo(ServerLevel level) {
        level.playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.0F, 1.2F);
        level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 1.4, this.getZ(),
                24, 0.6, 0.8, 0.6, 0.04);
    }

    @Override
    protected void summonMinions(ServerLevel level, int room) {
        for (int i = 0; i < room; i++) {
            BlockPos spot = this.findSummonPos(level);
            if (spot == null) {
                continue;
            }
            ForgottenAutomaton automaton = ModForgotten.FORGOTTEN_AUTOMATON.spawn(level, entity -> {
                entity.addTag(SUMMON_TAG);
                entity.addTag("dcc_dungeon_mob");
            }, spot, MobSpawnType.MOB_SUMMONED, false, false);
            if (automaton != null && this.getTarget() != null && this.getTarget().isAlive()) {
                automaton.setTarget(this.getTarget());
            }
        }
    }

    @Nullable
    private BlockPos findSummonPos(ServerLevel level) {
        for (int attempt = 0; attempt < 16; attempt++) {
            int dx = this.random.nextInt(9) - 4;
            int dz = this.random.nextInt(9) - 4;
            if (Math.abs(dx) < 2 && Math.abs(dz) < 2) {
                continue;
            }
            BlockPos candidate = this.blockPosition().offset(dx, 0, dz);
            BlockPos below = candidate.below();
            if (!level.getBlockState(below).isSolidRender(level, below)) {
                continue;
            }
            if (!level.getBlockState(candidate).isAir() || !level.getBlockState(candidate.above()).isAir()) {
                continue;
            }
            return candidate;
        }
        return null;
    }

    @Override
    protected List<? extends Mob> summons(ServerLevel level) {
        return level.getEntitiesOfClass(Mob.class, new AABB(this.blockPosition()).inflate(SUMMON_RADIUS),
                mob -> mob.isAlive() && mob.getTags().contains(SUMMON_TAG));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        this.playSound(SoundEvents.HUSK_STEP, 0.2F, 0.9F);
    }
}
