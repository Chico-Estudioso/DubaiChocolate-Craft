package com.dubaichocolate.craft.entity;

import com.dubaichocolate.craft.dungeon.BossRules;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Base común de los jefes T2 a T4. Lleva la barra de jefe, el cambio a la fase
 * 2 con invocaciones, el reinicio de la pelea tras diez segundos sin jugadores
 * cerca y la recolocación del jefe si se queda atascado sin camino.
 */
public abstract class PhaseBoss extends DungeonMob {
    public static final String SUMMON_TAG = "dcc_boss_summon";

    private static final String PHASE_TWO_TAG = "dcc_phase_two";
    private static final String NO_PLAYER_TAG = "dcc_no_player_ticks";
    private static final String SUMMON_COOLDOWN_TAG = "dcc_summon_cooldown";
    private static final int BOSS_BAR_SYNC_INTERVAL = 20;
    private static final double BOSS_BAR_RADIUS = 32.0;
    private static final int PHASE_TWO_SUMMON_DELAY = 20;
    private static final double PHASE_TWO_SPEED_MULTIPLIER = 1.25;

    private final double baseMaxHealth;
    private final double baseSpeed;
    private final int maxSummons;
    private final int summonCooldownTicks;
    private final BossEvent.BossBarColor barColor;
    private final String nameKey;

    private boolean phaseTwo;
    private int summonCooldown;
    private int bossBarTimer;
    private int noPlayerTicks;
    private int stuckTicks;

    @Nullable
    private ServerBossEvent bossEvent;

    protected PhaseBoss(EntityType<? extends DungeonMob> entityType, Level level, double baseMaxHealth,
            double baseSpeed, int maxSummons, int summonCooldownTicks, BossEvent.BossBarColor barColor,
            String nameKey) {
        super(entityType, level);
        this.baseMaxHealth = baseMaxHealth;
        this.baseSpeed = baseSpeed;
        this.maxSummons = maxSummons;
        this.summonCooldownTicks = summonCooldownTicks;
        this.barColor = barColor;
        this.nameKey = nameKey;
    }

    /** Invocados vivos del jefe (con la etiqueta {@link #SUMMON_TAG}). */
    protected abstract List<? extends Mob> summons(ServerLevel level);

    /** Invoca hasta {@code room} esbirros alrededor del jefe. */
    protected abstract void summonMinions(ServerLevel level, int room);

    /** Sonido y partículas propios al entrar en la fase 2. */
    protected void onEnterPhaseTwo(ServerLevel level) {
    }

    /** Velocidad de la fase 2 respecto a la base. */
    protected double phaseTwoSpeedMultiplier() {
        return PHASE_TWO_SPEED_MULTIPLIER;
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
        BlockPos home = this.getHomePos();
        ServerBossEvent event = this.bossBar();
        event.setProgress(Mth.clamp(this.getHealth() / this.getMaxHealth(), 0.0F, 1.0F));

        if (this.hasPlayersNear(level)) {
            this.noPlayerTicks = 0;
        } else {
            this.noPlayerTicks++;
            if (BossRules.shouldReset(this.noPlayerTicks)) {
                this.resetFight(level, home);
                return;
            }
        }

        this.tickStuck(home);

        if (!this.phaseTwo && BossRules.phaseFor(this.getHealth(), this.getMaxHealth()) == 2) {
            this.enterPhaseTwo(level);
        }

        if (this.phaseTwo && this.getTarget() != null && this.getTarget().isAlive()) {
            if (this.summonCooldown > 0) {
                this.summonCooldown--;
            } else {
                int room = Math.max(0, this.maxSummons - this.summons(level).size());
                if (room > 0) {
                    this.summonMinions(level, room);
                }
                this.summonCooldown = this.summonCooldownTicks;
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

    private boolean hasPlayersNear(ServerLevel level) {
        double radiusSqr = BOSS_BAR_RADIUS * BOSS_BAR_RADIUS;
        for (ServerPlayer player : level.players()) {
            if (player.isAlive() && !player.isCreative() && !player.isSpectator()
                    && player.distanceToSqr(this) <= radiusSqr) {
                return true;
            }
        }
        return false;
    }

    private void tickStuck(@Nullable BlockPos home) {
        LivingEntity target = this.getTarget();
        boolean hasTarget = target != null && target.isAlive();
        double distanceSqr = hasTarget ? this.distanceToSqr(target) : 0.0;
        if (BossRules.needsReposition(hasTarget, this.getNavigation().isDone(), distanceSqr)) {
            this.stuckTicks++;
        } else {
            this.stuckTicks = 0;
        }
        if (this.stuckTicks > 0 && BossRules.isStuck(this.stuckTicks)) {
            this.stuckTicks = 0;
            this.repositionNear(target, home);
        }
    }

    private void repositionNear(@Nullable LivingEntity target, @Nullable BlockPos home) {
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);
        if (target != null) {
            for (int attempt = 0; attempt < 16; attempt++) {
                int dx = this.random.nextInt(7) - 3;
                int dz = this.random.nextInt(7) - 3;
                if (Math.abs(dx) < 1 && Math.abs(dz) < 1) {
                    continue;
                }
                BlockPos candidate = BlockPos.containing(target.getX() + dx, target.getY(), target.getZ() + dz);
                if (!this.isWithinInstanceRadius(Vec3.atCenterOf(candidate))) {
                    continue;
                }
                BlockPos below = candidate.below();
                if (!this.level().getBlockState(below).isSolidRender(this.level(), below)) {
                    continue;
                }
                if (!this.level().getBlockState(candidate).isAir()
                        || !this.level().getBlockState(candidate.above()).isAir()) {
                    continue;
                }
                this.teleportTo(candidate.getX() + 0.5, candidate.getY(), candidate.getZ() + 0.5);
                return;
            }
        }
        if (home != null) {
            this.teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
        }
    }

    private void enterPhaseTwo(ServerLevel level) {
        this.phaseTwo = true;
        this.summonCooldown = PHASE_TWO_SUMMON_DELAY;
        this.applySpeed(this.phaseTwoSpeedMultiplier());
        this.onEnterPhaseTwo(level);
    }

    private void applySpeed(double multiplier) {
        var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.setBaseValue(this.baseSpeed * multiplier);
        }
    }

    protected void clearSummons(ServerLevel level) {
        for (Mob mob : this.summons(level)) {
            mob.discard();
        }
    }

    /**
     * Reinicia la pelea: vuelve a fase 1, quita esbirros, restaura vida y
     * velocidad, limpia la barra y devuelve al jefe a su punto de aparición.
     */
    public void resetFight(ServerLevel level, @Nullable BlockPos home) {
        this.phaseTwo = false;
        this.summonCooldown = 0;
        this.noPlayerTicks = 0;
        this.stuckTicks = 0;
        this.bossBarTimer = 0;
        this.clearSummons(level);
        this.setTarget(null);
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);

        var health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(this.baseMaxHealth);
        }
        this.setHealth((float) this.baseMaxHealth);
        this.applySpeed(1.0);

        if (home != null) {
            this.teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
        }
        if (this.bossEvent != null) {
            this.bossEvent.removeAllPlayers();
        }
        level.playSound(null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 0.7F, 1.0F);
    }

    protected ServerBossEvent bossBar() {
        if (this.bossEvent == null) {
            this.bossEvent = new ServerBossEvent(
                    Component.translatable(this.nameKey), this.barColor, BossEvent.BossBarOverlay.PROGRESS);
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
        compound.putBoolean(PHASE_TWO_TAG, this.phaseTwo);
        compound.putInt(NO_PLAYER_TAG, this.noPlayerTicks);
        compound.putInt(SUMMON_COOLDOWN_TAG, this.summonCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.phaseTwo = compound.getBoolean(PHASE_TWO_TAG);
        this.noPlayerTicks = compound.contains(NO_PLAYER_TAG) ? compound.getInt(NO_PLAYER_TAG) : 0;
        this.summonCooldown = compound.contains(SUMMON_COOLDOWN_TAG) ? compound.getInt(SUMMON_COOLDOWN_TAG) : 0;
        if (this.phaseTwo) {
            this.applySpeed(this.phaseTwoSpeedMultiplier());
        }
    }
}
