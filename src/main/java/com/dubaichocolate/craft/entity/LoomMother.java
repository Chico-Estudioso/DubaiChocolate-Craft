package com.dubaichocolate.craft.entity;

import com.dubaichocolate.craft.entity.ai.TelegraphedMeleeGoal;
import com.dubaichocolate.craft.entity.ai.WebSpitGoal;
import com.dubaichocolate.craft.registry.ModEntities;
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
 * La Hilandera: jefe del Nido de la Hilandera. Fase 1: mordisco avisado y
 * telarañas que ralentizan. Fase 2 (al 50 % de vida): invoca hasta dos
 * Acechadores de Seda y sigue escupiendo telarañas.
 */
public class LoomMother extends PhaseBoss {
    private static final int SUMMON_RADIUS = 32;
    private static final int MAX_SUMMONS = 2;
    private static final int SUMMON_COOLDOWN_TICKS = 160;
    private static final double BASE_HEALTH = 160.0;
    private static final double BASE_SPEED = 0.25;

    public LoomMother(EntityType<? extends LoomMother> entityType, Level level) {
        super(entityType, level, BASE_HEALTH, BASE_SPEED, MAX_SUMMONS, SUMMON_COOLDOWN_TICKS,
                BossEvent.BossBarColor.PURPLE, "entity.dubaichocolate_craft.loom_mother");
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.FOLLOW_RANGE, 28.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
    }

    @Override
    protected void registerGoals() {
        this.registerBaseGoals();
        this.goalSelector.addGoal(2, new TelegraphedMeleeGoal(
                this, 1.0, 20, 30, 3.0,
                SoundEvents.SPIDER_AMBIENT, SoundEvents.PLAYER_ATTACK_STRONG));
        this.goalSelector.addGoal(3, new WebSpitGoal(this, 14.0F, 80));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    protected double phaseTwoSpeedMultiplier() {
        return 1.0;
    }

    @Override
    protected void onEnterPhaseTwo(ServerLevel level) {
        level.playSound(null, this.blockPosition(), SoundEvents.SPIDER_DEATH, SoundSource.HOSTILE, 1.2F, 0.6F);
        level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 1.5, this.getZ(),
                24, 0.6, 0.8, 0.6, 0.04);
    }

    @Override
    protected void summonMinions(ServerLevel level, int room) {
        for (int i = 0; i < room; i++) {
            BlockPos spot = this.findSummonPos(level);
            if (spot == null) {
                continue;
            }
            SilkStalker stalker = ModEntities.SILK_STALKER.get().spawn(level, entity -> {
                entity.addTag(SUMMON_TAG);
                entity.addTag("dcc_dungeon_mob");
            }, spot, MobSpawnType.MOB_SUMMONED, false, false);
            if (stalker != null && this.getTarget() != null && this.getTarget().isAlive()) {
                stalker.setTarget(this.getTarget());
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
        return SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.SPIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SPIDER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        this.playSound(SoundEvents.SPIDER_STEP, 0.2F, 0.8F);
    }
}
