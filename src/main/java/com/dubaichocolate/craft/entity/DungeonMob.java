package com.dubaichocolate.craft.entity;

import com.dubaichocolate.craft.dungeon.BossResetRules;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * Base común de los mobs de dungeon: no atacan en creativo ni espectador,
 * no se despiden solos y no salen del radio de su instancia.
 */
public abstract class DungeonMob extends Monster {
    /** Radio alrededor del punto de aparición dentro del cual puede actuar. */
    public static final double INSTANCE_RADIUS = 32.0;

    private static final double RETURN_MARGIN = 8.0;
    private static final String HOME_TAG = "dcc_home";
    private static final double STUCK_SEARCH_RADIUS = 3.0;

    @Nullable
    private BlockPos homePos;
    private int stuckTicks;

    protected DungeonMob(EntityType<? extends DungeonMob> entityType, Level level) {
        super(entityType, level);
    }

    protected void registerBaseGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this, Player.class, 10, true, false, this::isValidTarget));
    }

    protected boolean isValidTarget(LivingEntity candidate) {
        return candidate.isAlive() && this.canAttack(candidate) && this.isWithinInstanceRadius(candidate.position());
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Nullable
    public BlockPos getHomePos() {
        return this.homePos;
    }

    public boolean isWithinInstanceRadius(Vec3 pos) {
        if (this.homePos == null) {
            return true;
        }
        double dx = pos.x - (this.homePos.getX() + 0.5);
        double dy = pos.y - this.homePos.getY();
        double dz = pos.z - (this.homePos.getZ() + 0.5);
        return dx * dx + dy * dy + dz * dz <= INSTANCE_RADIUS * INSTANCE_RADIUS;
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
            @Nullable SpawnGroupData spawnGroupData) {
        if (this.homePos == null) {
            this.homePos = this.blockPosition();
        }
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            return;
        }
        if (this.homePos == null) {
            this.homePos = this.blockPosition();
        }

        LivingEntity target = this.getTarget();
        if (target != null && !this.isValidTarget(target)) {
            this.setTarget(null);
            target = null;
        }

        double dx = this.getX() - (this.homePos.getX() + 0.5);
        double dz = this.getZ() - (this.homePos.getZ() + 0.5);
        double distSqr = dx * dx + dz * dz;
        double limit = INSTANCE_RADIUS;

        if (distSqr > (limit + RETURN_MARGIN) * (limit + RETURN_MARGIN)) {
            this.getNavigation().stop();
            this.teleportTo(this.homePos.getX() + 0.5, this.homePos.getY(), this.homePos.getZ() + 0.5);
        } else if (target == null && distSqr > limit * limit) {
            this.getNavigation().moveTo(this.homePos.getX() + 0.5, this.homePos.getY(), this.homePos.getZ() + 0.5, 1.0);
        }
    }

    /**
     * Recoloca al jefe junto a su objetivo si se queda sin camino: se llama
     * desde el tick de los jefes de fase. Si no hay hueco libre cerca del
     * objetivo, vuelve a su punto de inicio.
     */
    protected void tickStuck(ServerLevel level) {
        LivingEntity target = this.getTarget();
        boolean hasTarget = target != null && target.isAlive();
        double distanceSqr = hasTarget ? this.distanceToSqr(target) : 0.0;
        if (BossResetRules.needsReposition(hasTarget, this.getNavigation().isDone(), distanceSqr)) {
            this.stuckTicks++;
        } else {
            this.stuckTicks = 0;
        }
        if (this.stuckTicks > 0 && BossResetRules.isStuck(this.stuckTicks)) {
            this.stuckTicks = 0;
            this.repositionNear(target);
        }
    }

    private void repositionNear(@Nullable LivingEntity target) {
        this.getNavigation().stop();
        this.setDeltaMovement(0.0, 0.0, 0.0);
        if (target != null) {
            int radius = (int) STUCK_SEARCH_RADIUS;
            for (int attempt = 0; attempt < 16; attempt++) {
                int dx = this.random.nextInt(radius * 2 + 1) - radius;
                int dz = this.random.nextInt(radius * 2 + 1) - radius;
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
        if (this.homePos != null) {
            this.teleportTo(this.homePos.getX() + 0.5, this.homePos.getY(), this.homePos.getZ() + 0.5);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if (this.homePos != null) {
            compound.putLong(HOME_TAG, this.homePos.asLong());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains(HOME_TAG)) {
            this.homePos = BlockPos.of(compound.getLong(HOME_TAG));
        }
    }
}
