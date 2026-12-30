package com.dubaichocolate.craft.entity;

import com.dubaichocolate.craft.dungeon.BossResetRules;
import com.dubaichocolate.craft.entity.ai.TelegraphedMeleeGoal;
import com.dubaichocolate.craft.registry.ModEntities;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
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
 * El Cónsul de Obsidiana: jefe de la Ciudad de Obsidiana. Fase 1: puñetazo
 * ígneo avisado. Fase 2 (al 50 % de vida): se enciende, acelera e invoca
 * hasta dos Legionarios Ígneos.
 */
public class ObsidianConsul extends DungeonMob {
    public static final String SUMMON_TAG = "dcc_boss_summon";

    private static final int SUMMON_RADIUS = 32;
    private static final int MAX_SUMMONS = 2;
    private static final int SUMMON_COOLDOWN_TICKS = 160;
    private static final int BOSS_BAR_SYNC_INTERVAL = 20;
    private static final double BOSS_BAR_RADIUS = 32.0;
    private static final double BASE_SPEED = 0.22;

    private boolean phaseTwo;
    private int summonCooldown;
    private int bossBarTimer;
    private int noPlayerTicks;

    @Nullable
    private ServerBossEvent bossEvent;

    public ObsidianConsul(EntityType<? extends ObsidianConsul> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 90;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 280.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.ATTACK_KNOCKBACK, 0.6)
                .add(Attributes.FOLLOW_RANGE, 28.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    @Override
    protected void registerGoals() {
        this.registerBaseGoals();
        this.goalSelector.addGoal(2, new TelegraphedMeleeGoal(
                this, 1.0, 22, 34, 3.2,
                SoundEvents.BLAZE_SHOOT, SoundEvents.PLAYER_ATTACK_STRONG));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    public boolean isPhaseTwo() {
        return this.phaseTwo;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level() instanceof ServerLevel serverLevel) {
            this.serverTick(serverLevel);
        }
    }

    private void serverTick(ServerLevel level) {
        ServerBossEvent event = this.bossBar();
        event.setProgress(Mth.clamp(this.getHealth() / this.getMaxHealth(), 0.0F, 1.0F));

        if (!this.hasPlayerInRange(level)) {
            this.noPlayerTicks++;
            if (BossResetRules.shouldReset(this.noPlayerTicks)) {
                this.resetFight(level);
                return;
            }
        } else {
            this.noPlayerTicks = 0;
        }

        this.tickStuck(level);

        if (!this.phaseTwo && this.getHealth() <= this.getMaxHealth() * 0.5F) {
            this.enterPhaseTwo(level);
        }

        if (this.phaseTwo) {
            if (this.summonCooldown > 0) {
                this.summonCooldown--;
            } else {
                this.summonLegionaries(level);
                this.summonCooldown = SUMMON_COOLDOWN_TICKS;
            }
        }

        if (++this.bossBarTimer >= BOSS_BAR_SYNC_INTERVAL) {
            this.bossBarTimer = 0;
            double radiusSqr = BOSS_BAR_RADIUS * BOSS_BAR_RADIUS;
            for (ServerPlayer player : level.players()) {
                boolean near = player.isAlive() && !player.isCreative() && !player.isSpectator()
                        && player.distanceToSqr(this) <= radiusSqr;
                if (near) {
                    event.addPlayer(player);
                } else {
                    event.removePlayer(player);
                }
            }
        }
    }

    private boolean hasPlayerInRange(ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            if (player.isAlive() && !player.isCreative() && !player.isSpectator()
                    && BossResetRules.playerInRange(player.distanceToSqr(this))) {
                return true;
            }
        }
        return false;
    }

    private void resetFight(ServerLevel level) {
        this.noPlayerTicks = 0;
        this.summonCooldown = 0;
        this.phaseTwo = false;
        this.setTarget(null);
        this.getNavigation().stop();
        this.clearSummons(level);
        if (this.bossEvent != null) {
            this.bossEvent.removeAllPlayers();
        }
        var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.setBaseValue(BASE_SPEED);
        }
        this.setHealth(this.getMaxHealth());
        this.setDeltaMovement(0.0, 0.0, 0.0);
        BlockPos home = this.getHomePos();
        if (home != null) {
            this.teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
        }
        level.playSound(null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 0.7F, 1.0F);
    }

    private void enterPhaseTwo(ServerLevel level) {
        this.phaseTwo = true;
        this.summonCooldown = 20;
        var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.setBaseValue(BASE_SPEED * 1.25);
        }
        level.playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.0F, 0.9F);
        level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.4, this.getZ(),
                28, 0.7, 0.9, 0.7, 0.05);
    }

    private void summonLegionaries(ServerLevel level) {
        int room = MAX_SUMMONS - this.summons(level).size();
        if (room <= 0) {
            return;
        }
        for (int i = 0; i < room; i++) {
            BlockPos spot = this.findSummonPos(level);
            if (spot == null) {
                continue;
            }
            EmberLegionary legionary = ModEntities.EMBER_LEGIONARY.get().spawn(level, entity -> {
                entity.addTag(SUMMON_TAG);
                entity.addTag("dcc_dungeon_mob");
            }, spot, MobSpawnType.MOB_SUMMONED, false, false);
            if (legionary != null && this.getTarget() != null && this.getTarget().isAlive()) {
                legionary.setTarget(this.getTarget());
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

    private List<Mob> summons(ServerLevel level) {
        return level.getEntitiesOfClass(Mob.class, new AABB(this.blockPosition()).inflate(SUMMON_RADIUS),
                mob -> mob.isAlive() && mob.getTags().contains(SUMMON_TAG));
    }

    private void clearSummons(ServerLevel level) {
        for (Mob mob : this.summons(level)) {
            mob.discard();
        }
    }

    private ServerBossEvent bossBar() {
        if (this.bossEvent == null) {
            this.bossEvent = new ServerBossEvent(
                    Component.translatable("entity.dubaichocolate_craft.obsidian_consul"),
                    BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
        }
        return this.bossEvent;
    }

    @Override
    public void die(DamageSource damageSource) {
        if (this.level() instanceof ServerLevel serverLevel) {
            this.clearSummons(serverLevel);
            if (this.bossEvent != null) {
                this.bossEvent.removeAllPlayers();
            }
        }
        super.die(damageSource);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.level() instanceof ServerLevel && reason.shouldDestroy() && this.bossEvent != null) {
            this.bossEvent.removeAllPlayers();
        }
        super.remove(reason);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("dcc_phase_two", this.phaseTwo);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.phaseTwo = compound.getBoolean("dcc_phase_two");
        if (this.phaseTwo) {
            var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) {
                speed.setBaseValue(BASE_SPEED * 1.25);
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.WITHER_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_SKELETON_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        this.playSound(SoundEvents.WITHER_SKELETON_STEP, 0.2F, 0.8F);
    }
}
