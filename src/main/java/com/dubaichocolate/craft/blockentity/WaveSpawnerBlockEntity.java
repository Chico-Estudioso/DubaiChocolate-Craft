package com.dubaichocolate.craft.blockentity;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.config.DccConfig;
import com.dubaichocolate.craft.dungeon.WaveRules;
import com.dubaichocolate.craft.expedition.DungeonInstance;
import com.dubaichocolate.craft.expedition.DungeonStates;
import com.dubaichocolate.craft.registry.ModBlockEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import com.dubaichocolate.craft.blockentity.ExpeditionCoreBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Spawner de oleadas del Bastión. Genera enemigos por oleadas cortas con un
 * presupuesto de activos según el número de jugadores elegibles.
 */
public class WaveSpawnerBlockEntity extends BlockEntity {
    public static final int STATE_IDLE = 0;
    public static final int STATE_WAITING = 1;
    public static final int STATE_ACTIVE = 2;
    public static final int STATE_DONE = 3;

    public static final int NEARBY_RADIUS = 24;
    public static final int ACTIVE_SEARCH_RADIUS = 48;
    public static final int WARNING_TICKS = 20;
    public static final int WAVE_DELAY_TICKS = 40;
    public static final int MAX_WAVE_WAIT_TICKS = 120;
    public static final int DEFAULT_REMAINING = 6;

    private static final String DUNGEON_MOB_TAG = "dcc_dungeon_mob";
    private static final String WAVE_TAG_PREFIX = "dcc_wave_";

    private String encounter = "bastion_alba/patio";
    private String mob = "dubaichocolate_craft:ash_guard";
    private int remaining = DEFAULT_REMAINING;
    private int wave = 0;
    private int state = STATE_IDLE;
    private int timer = 0;
    private int waitTicks = 0;

    public WaveSpawnerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WAVE_SPAWNER.get(), pos, state);
    }

    public void serverTick(ServerLevel level) {
        if (state == STATE_DONE) {
            return;
        }

        BlockPos pos = getBlockPos();
        List<Player> players = level.getEntitiesOfClass(Player.class,
                new AABB(pos).inflate(NEARBY_RADIUS), this::isEligible);
        int eligible = players.size();
        if (eligible <= 0) {
            if (state != STATE_IDLE) {
                state = STATE_IDLE;
                timer = 0;
                waitTicks = 0;
                setChanged();
            }
            return;
        }

        if (remaining <= 0) {
            state = STATE_DONE;
            timer = 0;
            waitTicks = 0;
            markInstanceWavesExhausted(level, pos);
            setChanged();
            return;
        }

        String waveTag = WAVE_TAG_PREFIX + pos.asLong();
        boolean changed = false;

        switch (state) {
            case STATE_IDLE -> {
                enterWaiting(level, pos);
                return;
            }
            case STATE_WAITING -> {
                if (timer > 0) {
                    timer--;
                }
                if (timer <= 0) {
                    changed = spawnWave(level, pos, waveTag, eligible);
                    if (changed) {
                        setChanged();
                    }
                }
                return;
            }
            case STATE_ACTIVE -> {
                if (timer > 0) {
                    timer--;
                }
                waitTicks++;
                if (timer > 0) {
                    return;
                }
                int limit = WaveRules.activeLimit(eligible, DccConfig.COMBAT_PARTY_SCALING.get(),
                        DccConfig.COMBAT_MAX_PARTY_SIZE.get());
                int active = countActive(level, pos, waveTag);
                if (active < limit && (active <= WaveRules.WAVE_SIZE - 1 || waitTicks >= MAX_WAVE_WAIT_TICKS)) {
                    enterWaiting(level, pos);
                }
                return;
            }
            default -> {
                return;
            }
        }
    }

    private boolean spawnWave(ServerLevel level, BlockPos pos, String waveTag, int eligible) {
        EntityType<?> type = resolveMobType(pos);
        if (type == null) {
            return false;
        }

        int limit = WaveRules.activeLimit(eligible, DccConfig.COMBAT_PARTY_SCALING.get(),
                DccConfig.COMBAT_MAX_PARTY_SIZE.get());
        int active = countActive(level, pos, waveTag);
        int toSpawn = WaveRules.nextWaveSize(remaining, limit, active);

        int spawned = 0;
        for (int i = 0; i < toSpawn; i++) {
            BlockPos spot = findSpawnPos(level, pos);
            if (spot == null) {
                continue;
            }
            if (spawnOne(type, level, spot, waveTag)) {
                spawned++;
            }
        }

        if (spawned > 0) {
            remaining -= spawned;
            wave++;
            waitTicks = 0;
            if (remaining <= 0) {
                state = STATE_DONE;
                timer = 0;
                markInstanceWavesExhausted(level, pos);
            } else {
                state = STATE_ACTIVE;
                timer = WAVE_DELAY_TICKS;
            }
            setChanged();
            return true;
        }

        // Sin espacio o sin presupuesto: reintentar en unos ticks sin gastar el cupo.
        state = STATE_ACTIVE;
        timer = WARNING_TICKS / 2;
        waitTicks = 0;
        setChanged();
        return true;
    }

    private void markInstanceWavesExhausted(ServerLevel level, BlockPos pos) {
        ExpeditionCoreBlockEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (ExpeditionCoreBlockEntity core : ExpeditionCoreBlockEntity.findNear(level, pos, 1)) {
            double distance = core.getBlockPos().distSqr(pos);
            if (distance < best) {
                best = distance;
                nearest = core;
            }
        }
        if (nearest == null) {
            return;
        }
        DungeonStates states = DungeonStates.get(level);
        DungeonInstance instance = states.getOrCreate(nearest.getBlockPos().asLong(), nearest.getFamily());
        if (!instance.wavesExhausted()) {
            instance.setWavesExhausted(true);
            states.setDirty();
        }
    }

    private void enterWaiting(ServerLevel level, BlockPos pos) {
        state = STATE_WAITING;
        timer = WARNING_TICKS;
        waitTicks = 0;
        level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 0.8F, 0.6F);
        level.sendParticles(ParticleTypes.SMOKE,
                pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5,
                10, 0.35, 0.25, 0.35, 0.01);
        setChanged();
    }

    private EntityType<?> resolveMobType(BlockPos pos) {
        ResourceLocation id = ResourceLocation.tryParse(mob);
        if (id == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
            DubaiChocolateMod.LOGGER.warn("Spawner de oleadas en {} tiene un mob desconocido: '{}'", pos, mob);
            remaining = 0;
            state = STATE_DONE;
            timer = 0;
            setChanged();
            return null;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(id);
        if (!Mob.class.isAssignableFrom(type.getBaseClass())) {
            DubaiChocolateMod.LOGGER.warn("Spawner de oleadas en {} apunta a un tipo que no es un mob: '{}'", pos, mob);
            remaining = 0;
            state = STATE_DONE;
            timer = 0;
            setChanged();
            return null;
        }
        return type;
    }

    private <T extends Entity> boolean spawnOne(EntityType<T> type, ServerLevel level, BlockPos spot, String waveTag) {
        T entity = type.spawn(level, e -> {
            e.addTag(DUNGEON_MOB_TAG);
            e.addTag(waveTag);
        }, spot, MobSpawnType.TRIGGERED, false, false);
        return entity != null;
    }

    private int countActive(ServerLevel level, BlockPos pos, String waveTag) {
        return level.getEntitiesOfClass(Mob.class,
                new AABB(pos).inflate(ACTIVE_SEARCH_RADIUS),
                m -> m.isAlive() && m.getTags().contains(waveTag)).size();
    }

    private BlockPos findSpawnPos(ServerLevel level, BlockPos origin) {
        for (int attempt = 0; attempt < 32; attempt++) {
            int dx = level.random.nextInt(11) - 5;
            int dz = level.random.nextInt(11) - 5;
            if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                continue;
            }
            int dy = level.random.nextInt(5) - 2;
            BlockPos candidate = origin.offset(dx, dy, dz);
            if (!isFarFromPlayers(level, candidate)) {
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

    private static boolean isFarFromPlayers(ServerLevel level, BlockPos candidate) {
        for (Player player : level.players()) {
            if (player.blockPosition().distSqr(candidate) < 16.0) {
                return false;
            }
        }
        return true;
    }

    private boolean isEligible(Player player) {
        return player.isAlive() && !player.isSpectator() && !player.isCreative();
    }

    public String getEncounter() {
        return encounter;
    }

    public String getMob() {
        return mob;
    }

    public int getRemaining() {
        return remaining;
    }

    public int getWave() {
        return wave;
    }

    public int getState() {
        return state;
    }

    /** Vuelve al estado inicial para repetir la dungeon tras un reinicio. */
    public void resetWaveState() {
        remaining = DEFAULT_REMAINING;
        wave = 0;
        state = STATE_IDLE;
        timer = 0;
        waitTicks = 0;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("encounter", encounter);
        tag.putString("mob", mob);
        tag.putInt("remaining", remaining);
        tag.putInt("wave", wave);
        tag.putInt("state", state);
        tag.putInt("timer", timer);
        tag.putInt("waitTicks", waitTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("encounter")) {
            encounter = tag.getString("encounter");
        }
        if (tag.contains("mob")) {
            mob = tag.getString("mob");
        }
        if (tag.contains("remaining")) {
            remaining = tag.getInt("remaining");
        }
        if (tag.contains("wave")) {
            wave = tag.getInt("wave");
        }
        if (tag.contains("state")) {
            state = tag.getInt("state");
        }
        if (tag.contains("timer")) {
            timer = tag.getInt("timer");
        }
        if (tag.contains("waitTicks")) {
            waitTicks = tag.getInt("waitTicks");
        }
    }
}
