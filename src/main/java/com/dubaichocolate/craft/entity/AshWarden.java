package com.dubaichocolate.craft.entity;

import com.dubaichocolate.craft.dungeon.ArenaGeometry;
import com.dubaichocolate.craft.dungeon.PartyRules;
import com.dubaichocolate.craft.dungeon.WardenRules;
import com.dubaichocolate.craft.expedition.ExpeditionDefinition;
import com.dubaichocolate.craft.expedition.ExpeditionRewards;
import com.dubaichocolate.craft.config.DccConfig;
import com.dubaichocolate.craft.entity.ai.AshWardenAttackGoal;
import com.dubaichocolate.craft.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Alcaide de Ceniza: jefe del Bastión del Alba. Tiene dos fases, ataques
 * avisados, cierra la puerta de la arena al empezar la pelea y la abre al
 * morir o al reiniciarse sin jugadores dentro.
 */
public class AshWarden extends DungeonMob {
    public static final String SUMMON_TAG = "dcc_boss_summon";

    private static final String FIGHTING_TAG = "dcc_fighting";
    private static final String PHASE_TAG = "dcc_phase";
    private static final String NO_PLAYER_TAG = "dcc_no_player_ticks";
    private static final String BARRIERS_TAG = "dcc_arena_barriers";

    private static final int BARRIER_CHECK_INTERVAL = 10;
    private static final int BOSS_BAR_SYNC_INTERVAL = 20;
    private static final int SUMMON_SEARCH_RADIUS = 48;
    private static final double BASE_MAX_HEALTH = 120.0;

    private boolean fighting;
    private int phase = 1;
    private int noPlayerTicks;
    private int barrierTimer;
    private int bossBarTimer;
    private final List<BlockPos> barrierPositions = new ArrayList<>();

    @Nullable
    private ServerBossEvent bossEvent;

    public AshWarden(EntityType<? extends AshWarden> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 40;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    @Override
    protected void registerGoals() {
        this.registerBaseGoals();
        this.goalSelector.addGoal(2, new AshWardenAttackGoal(this));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    protected boolean isValidTarget(LivingEntity candidate) {
        BlockPos home = this.getHomePos();
        if (!this.fighting || home == null || !(candidate instanceof Player)) {
            return false;
        }
        if (!super.isValidTarget(candidate)) {
            return false;
        }
        return ArenaGeometry.isInside(Mth.floor(candidate.getX()), Mth.floor(candidate.getZ()),
                home.getX(), home.getZ());
    }

    public boolean isFighting() {
        return this.fighting;
    }

    public int getPhase() {
        return this.phase;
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
        if (home == null) {
            return;
        }

        List<ServerPlayer> inside = this.eligiblePlayersInside(level, home);
        if (!this.fighting) {
            if (!inside.isEmpty()) {
                this.startFight(level, inside);
            } else if (this.distanceToHomeSqr(home) > 16.0) {
                this.teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
            }
            return;
        }

        if (!ArenaGeometry.isInside(Mth.floor(this.getX()), Mth.floor(this.getZ()), home.getX(), home.getZ())) {
            this.getNavigation().stop();
            this.teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
        }

        if (inside.isEmpty()) {
            this.noPlayerTicks++;
            if (WardenRules.shouldReset(this.noPlayerTicks)) {
                this.resetFight(level, home);
                return;
            }
        } else {
            this.noPlayerTicks = 0;
        }

        if (this.phase == 1 && WardenRules.phaseFor(this.getHealth(), this.getMaxHealth()) == 2) {
            this.enterPhaseTwo(level);
        }

        this.bossBar().setProgress(Mth.clamp(this.getHealth() / this.getMaxHealth(), 0.0F, 1.0F));

        if (++this.barrierTimer >= BARRIER_CHECK_INTERVAL) {
            this.barrierTimer = 0;
            this.ensureArenaClosed(level, home);
        }
        if (++this.bossBarTimer >= BOSS_BAR_SYNC_INTERVAL) {
            this.bossBarTimer = 0;
            this.syncBossBar(level, inside);
        }
    }

    private double distanceToHomeSqr(BlockPos home) {
        double dx = this.getX() - (home.getX() + 0.5);
        double dz = this.getZ() - (home.getZ() + 0.5);
        return dx * dx + dz * dz;
    }

    private List<ServerPlayer> eligiblePlayersInside(ServerLevel level, BlockPos home) {
        AABB box = new AABB(
                home.getX() - ArenaGeometry.HALF_X, home.getY() - 1, home.getZ() - ArenaGeometry.HALF_Z,
                home.getX() + ArenaGeometry.HALF_X + 1, home.getY() + 6, home.getZ() + ArenaGeometry.HALF_Z + 1);
        return level.getEntitiesOfClass(ServerPlayer.class, box, player ->
                player.isAlive() && !player.isCreative() && !player.isSpectator()
                        && ArenaGeometry.isInside(Mth.floor(player.getX()), Mth.floor(player.getZ()),
                                home.getX(), home.getZ()));
    }

    private void startFight(ServerLevel level, List<ServerPlayer> inside) {
        BlockPos home = this.getHomePos();
        this.fighting = true;
        this.phase = 1;
        this.noPlayerTicks = 0;
        this.barrierTimer = 0;
        this.bossBarTimer = 0;
        this.ensureArenaClosed(level, home);
        this.applyPartyScaling(inside.size());
        this.bossBar().setProgress(1.0F);

        ServerPlayer nearest = null;
        double best = Double.MAX_VALUE;
        for (ServerPlayer player : inside) {
            this.bossBar().addPlayer(player);
            double distance = this.distanceToSqr(player);
            if (distance < best) {
                best = distance;
                nearest = player;
            }
        }
        this.setTarget(nearest);
        level.playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.0F, 0.7F);
    }

    private void applyPartyScaling(int players) {
        float multiplier = 1.0F;
        if (DccConfig.COMBAT_PARTY_SCALING.get()) {
            String selfId = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).toString();
            ExpeditionDefinition definition = ExpeditionRewards.findDefinitionForBoss(selfId).orElse(null);
            int baseSize = definition == null ? 1 : definition.party().baseSize();
            int maxSize = definition == null ? 4 : definition.party().maxSize();
            boolean enabled = definition == null || definition.party().enabled();
            int party = PartyRules.effectiveParty(players, baseSize, maxSize, enabled);
            multiplier = PartyRules.healthMultiplier(party, baseSize);
        }
        double scaled = BASE_MAX_HEALTH * multiplier;
        var attribute = this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        if (attribute != null) {
            attribute.setBaseValue(scaled);
        }
        this.setHealth((float) scaled);
    }

    private void resetHealthScale() {
        var attribute = this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        if (attribute != null) {
            attribute.setBaseValue(BASE_MAX_HEALTH);
        }
        this.setHealth((float) BASE_MAX_HEALTH);
    }

    private void syncBossBar(ServerLevel level, List<ServerPlayer> inside) {
        ServerBossEvent event = this.bossBar();
        for (ServerPlayer player : level.players()) {
            if (inside.contains(player)) {
                event.addPlayer(player);
            } else {
                event.removePlayer(player);
            }
        }
    }

    private void enterPhaseTwo(ServerLevel level) {
        this.phase = 2;
        level.playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.2F, 0.5F);
        level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.5, this.getZ(),
                24, 0.6, 0.8, 0.6, 0.04);
    }

    private void resetFight(ServerLevel level, BlockPos home) {
        this.fighting = false;
        this.phase = 1;
        this.noPlayerTicks = 0;
        this.barrierTimer = 0;
        this.bossBarTimer = 0;
        this.setTarget(null);
        this.getNavigation().stop();
        this.clearSummons(level, home);
        this.openArena(level);
        if (this.bossEvent != null) {
            this.bossEvent.removeAllPlayers();
        }
        this.resetHealthScale();
        this.setDeltaMovement(0.0, 0.0, 0.0);
        this.teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
        level.playSound(null, home, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 0.7F, 1.0F);
    }

    private void ensureArenaClosed(ServerLevel level, BlockPos home) {
        BiPredicate<ArenaGeometry.Column, Integer> isAir = (column, y) ->
                level.getBlockState(new BlockPos(column.x(), y, column.z())).isAir();
        Predicate<ArenaGeometry.Column> hasFloor = column -> {
            BlockPos below = new BlockPos(column.x(), home.getY() - 1, column.z());
            return level.getBlockState(below).isSolidRender(level, below);
        };
        List<BlockPos> openings = ArenaGeometry.findDoorwayBlocks(
                home.getX(), home.getY(), home.getZ(), isAir, hasFloor);
        for (BlockPos pos : openings) {
            if (isOccupied(level, pos)) {
                continue;
            }
            level.setBlock(pos, Blocks.BARRIER.defaultBlockState(), Block.UPDATE_ALL);
            if (!this.barrierPositions.contains(pos)) {
                this.barrierPositions.add(pos);
            }
        }
    }

    private static boolean isOccupied(ServerLevel level, BlockPos pos) {
        AABB cell = new AABB(pos);
        return !level.getEntitiesOfClass(LivingEntity.class, cell,
                entity -> !entity.isSpectator()).isEmpty();
    }

    private void openArena(ServerLevel level) {
        for (BlockPos pos : this.barrierPositions) {
            if (level.getBlockState(pos).is(Blocks.BARRIER)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        this.barrierPositions.clear();
    }

    public boolean hasSummonRoom() {
        BlockPos home = this.getHomePos();
        if (home == null || !(this.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        return WardenRules.canSummon(this.summons(serverLevel, home).size());
    }

    public boolean summonGuards(ServerLevel level, @Nullable LivingEntity target) {
        BlockPos home = this.getHomePos();
        if (home == null) {
            return false;
        }
        int room = WardenRules.MAX_SUMMONS - this.summons(level, home).size();
        if (room <= 0) {
            return false;
        }
        boolean spawnedAny = false;
        for (int i = 0; i < room; i++) {
            BlockPos spot = this.findSummonPos(level, home);
            if (spot == null) {
                continue;
            }
            AshGuard guard = ModEntities.ASH_GUARD.get().spawn(level, entity -> {
                entity.addTag(SUMMON_TAG);
                entity.addTag("dcc_dungeon_mob");
            }, spot, MobSpawnType.MOB_SUMMONED, false, false);
            if (guard != null) {
                if (target != null && target.isAlive()) {
                    guard.setTarget(target);
                }
                spawnedAny = true;
            }
        }
        return spawnedAny;
    }

    @Nullable
    private BlockPos findSummonPos(ServerLevel level, BlockPos home) {
        for (int attempt = 0; attempt < 16; attempt++) {
            int dx = this.random.nextInt(9) - 4;
            int dz = this.random.nextInt(9) - 4;
            if (Math.abs(dx) < 2 && Math.abs(dz) < 2) {
                continue;
            }
            BlockPos candidate = new BlockPos(
                    this.blockPosition().getX() + dx, home.getY(), this.blockPosition().getZ() + dz);
            if (!ArenaGeometry.isInside(candidate.getX(), candidate.getZ(), home.getX(), home.getZ())) {
                continue;
            }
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

    private List<Mob> summons(ServerLevel level, BlockPos home) {
        return level.getEntitiesOfClass(Mob.class, new AABB(home).inflate(SUMMON_SEARCH_RADIUS),
                mob -> mob.isAlive() && mob.getTags().contains(SUMMON_TAG));
    }

    private void clearSummons(ServerLevel level, BlockPos home) {
        for (Mob mob : this.summons(level, home)) {
            mob.discard();
        }
    }

    private ServerBossEvent bossBar() {
        if (this.bossEvent == null) {
            this.bossEvent = new ServerBossEvent(
                    Component.translatable("entity.dubaichocolate_craft.ash_warden"),
                    BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
        }
        return this.bossEvent;
    }

    @Override
    public void die(DamageSource damageSource) {
        if (this.level() instanceof ServerLevel serverLevel) {
            BlockPos home = this.getHomePos();
            if (home != null) {
                this.clearSummons(serverLevel, home);
            }
            this.openArena(serverLevel);
            if (this.bossEvent != null) {
                this.bossEvent.removeAllPlayers();
            }
            this.fighting = false;
        }
        super.die(damageSource);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.level() instanceof ServerLevel serverLevel && reason.shouldDestroy()) {
            this.openArena(serverLevel);
            if (this.bossEvent != null) {
                this.bossEvent.removeAllPlayers();
            }
        }
        super.remove(reason);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean(FIGHTING_TAG, this.fighting);
        compound.putInt(PHASE_TAG, this.phase);
        compound.putInt(NO_PLAYER_TAG, this.noPlayerTicks);
        long[] barriers = new long[this.barrierPositions.size()];
        for (int i = 0; i < barriers.length; i++) {
            barriers[i] = this.barrierPositions.get(i).asLong();
        }
        compound.putLongArray(BARRIERS_TAG, barriers);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.fighting = compound.getBoolean(FIGHTING_TAG);
        int savedPhase = compound.contains(PHASE_TAG) ? compound.getInt(PHASE_TAG) : 1;
        this.phase = Math.max(1, Math.min(2, savedPhase));
        this.noPlayerTicks = compound.getInt(NO_PLAYER_TAG);
        this.barrierPositions.clear();
        for (long packed : compound.getLongArray(BARRIERS_TAG)) {
            this.barrierPositions.add(BlockPos.of(packed));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.HUSK_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        this.playSound(SoundEvents.HUSK_STEP, 0.2F, 0.9F);
    }
}
