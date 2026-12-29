package com.dubaichocolate.craft.blockentity;

import com.dubaichocolate.craft.expedition.DungeonInstance;
import com.dubaichocolate.craft.expedition.DungeonStates;
import com.dubaichocolate.craft.expedition.ExpeditionDefinition;
import com.dubaichocolate.craft.expedition.ExpeditionDefinitions;
import com.dubaichocolate.craft.expedition.ExpeditionProgress;
import com.dubaichocolate.craft.registry.ModAttachments;
import com.dubaichocolate.craft.registry.ModBlockEntities;
import com.dubaichocolate.craft.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Núcleo de Expedición: identifica una dungeon por su posición y su familia,
 * registra el descubrimiento del jugador al acercarse y muestra su estado.
 */
public class ExpeditionCoreBlockEntity extends BlockEntity {
    public static final int DISCOVER_RADIUS = 16;
    private static final int CHECK_INTERVAL = 20;

    private String family = "";
    private int timer;

    public ExpeditionCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EXPEDITION_CORE.get(), pos, state);
    }

    public String getFamily() {
        return family;
    }

    public void setFamily(String family) {
        this.family = family == null ? "" : family;
        setChanged();
    }

    public void serverTick(ServerLevel level) {
        if (++timer < CHECK_INTERVAL) {
            return;
        }
        timer = 0;
        if (family.isBlank()) {
            return;
        }
        double radiusSqr = DISCOVER_RADIUS * DISCOVER_RADIUS;
        for (ServerPlayer player : level.players()) {
            if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
                continue;
            }
            if (player.distanceToSqr(getBlockPos().getCenter()) > radiusSqr) {
                continue;
            }
            ExpeditionProgress progress = player.getData(ModAttachments.EXPEDITION_PROGRESS.get());
            if (progress.discover(family)) {
                player.sendSystemMessage(Component.translatable(
                        "message.dubaichocolate_craft.expedition.discovered", familyName()));
            }
        }
    }

    public Component familyName() {
        Optional<ExpeditionDefinition> definition = ExpeditionDefinitions.find(family);
        return definition.<Component>map(def -> Component.translatable(def.displayName()))
                .orElseGet(() -> Component.literal(family));
    }

    /** Envía al jugador el estado de la instancia y anota el descubrimiento. */
    public void sendStatus(ServerPlayer player) {
        if (family.isBlank()) {
            player.sendSystemMessage(Component.translatable(
                    "commands.dubaichocolate_craft.dungeon.info.no_family"));
            return;
        }
        ExpeditionProgress progress = player.getData(ModAttachments.EXPEDITION_PROGRESS.get());
        progress.discover(family);

        Optional<ExpeditionDefinition> definition = ExpeditionDefinitions.find(family);
        player.sendSystemMessage(Component.translatable(
                "commands.dubaichocolate_craft.dungeon.info.header", familyName(), family));
        if (definition.isPresent()) {
            ExpeditionDefinition def = definition.get();
            player.sendSystemMessage(Component.translatable(
                    "commands.dubaichocolate_craft.dungeon.info.tier", def.tier()));
            player.sendSystemMessage(Component.translatable(
                    "commands.dubaichocolate_craft.dungeon.info.boss",
                    Component.translatable("entity.dubaichocolate_craft." + entityPath(def.boss()))));
        }
        if (level instanceof ServerLevel serverLevel) {
            DungeonInstance instance = DungeonStates.get(serverLevel)
                    .getOrCreate(getBlockPos().asLong(), family);
            player.sendSystemMessage(Component.translatable(
                    "commands.dubaichocolate_craft.dungeon.info.state",
                    instance.bossDefeated(), instance.openedChests().size(), instance.wavesExhausted()));
            if (!instance.bossDefeated() && !hasSealKey(player)) {
                giveSealKey(player);
                player.sendSystemMessage(Component.translatable(
                        "message.dubaichocolate_craft.expedition.seal_key_recovered"));
            }
        }
    }

    private static boolean hasSealKey(ServerPlayer player) {
        var key = ModItems.SEAL_KEY.get();
        return player.getInventory().contains(stack -> stack.is(key));
    }

    private static void giveSealKey(ServerPlayer player) {
        var stack = new net.minecraft.world.item.ItemStack(ModItems.SEAL_KEY.get());
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    private static String entityPath(String id) {
        int colon = id.indexOf(':');
        return colon >= 0 ? id.substring(colon + 1) : id;
    }

    /** Núcleos dentro de un radio de chunks alrededor de un punto. */
    public static List<ExpeditionCoreBlockEntity> findNear(ServerLevel level, BlockPos center, int chunkRadius) {
        List<ExpeditionCoreBlockEntity> result = new ArrayList<>();
        ChunkPos origin = new ChunkPos(center);
        for (int dx = -chunkRadius; dx <= chunkRadius; dx++) {
            for (int dz = -chunkRadius; dz <= chunkRadius; dz++) {
                var chunk = level.getChunkSource().getChunkNow(origin.x + dx, origin.z + dz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (blockEntity instanceof ExpeditionCoreBlockEntity core) {
                        result.add(core);
                    }
                }
            }
        }
        return result;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("family", family);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("family")) {
            family = tag.getString("family");
        }
    }
}
