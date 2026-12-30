package com.dubaichocolate.craft.expedition;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.blockentity.ExpeditionCoreBlockEntity;
import com.dubaichocolate.craft.config.DccConfig;
import com.dubaichocolate.craft.registry.ModAttachments;
import com.dubaichocolate.craft.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * Entrega el Sello de Cacao la primera vez que un jugador vence al jefe de una
 * familia. Se busca la definición de expedición cuyo jefe coincide con la
 * entidad muerta, así que sirve para cualquier familia futura.
 */
public final class ExpeditionRewards {
    private static final double PARTICIPANT_RADIUS = 48.0;

    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (!(dead.level() instanceof ServerLevel level)) {
            return;
        }

        String entityId = typeId(dead);
        Optional<ExpeditionDefinition> definition = findDefinitionForBoss(entityId);
        if (definition.isEmpty()) {
            return;
        }
        ExpeditionDefinition def = definition.get();

        List<ServerPlayer> participants = participants(level, dead, event.getSource().getEntity());
        if (participants.isEmpty()) {
            return;
        }

        Item sealItem = resolveSealItem(def.seal());
        for (ServerPlayer player : participants) {
            ExpeditionProgress progress = player.getData(ModAttachments.EXPEDITION_PROGRESS.get());
            boolean first = ExpeditionProgressRules.recordVictory(progress, def.id());
            if (first) {
                if (sealItem != null) {
                    ItemStack stack = new ItemStack(sealItem);
                    if (!player.getInventory().add(stack)) {
                        player.drop(stack, false);
                    }
                }
                if (DccConfig.LOOT_GUARANTEED_SEAL.get()) {
                    player.sendSystemMessage(Component.translatable(
                            "message.dubaichocolate_craft.expedition.seal_granted",
                            Component.translatable(def.displayName())));
                }
            }
            grantBossLoot(level, def, player, progress);
            player.sendSystemMessage(Component.translatable(
                    "message.dubaichocolate_craft.expedition.completed",
                    Component.translatable(def.displayName())));
        }

        markInstanceBossDefeated(level, dead);
    }

    /**
     * Entrega a cada participante el material de familia garantizado y, si la
     * familia tiene reliquia, una tirada con su probabilidad. Si la reliquia ya
     * estaba desbloqueada, la tirada se convierte en materiales extra.
     */
    private static void grantBossLoot(ServerLevel level, ExpeditionDefinition def, ServerPlayer player, ExpeditionProgress progress) {
        Optional<BossRewardCatalog.BossReward> rewardOpt = BossRewardCatalog.find(def.id());
        if (rewardOpt.isEmpty()) {
            return;
        }
        BossRewardCatalog.BossReward reward = rewardOpt.get();
        Optional<RelicCatalog.Relic> relic = reward.hasRelic()
                ? RelicCatalog.find(reward.relicId()) : Optional.empty();
        boolean hasRelic = relic.isPresent();
        BossRewardRules.Outcome outcome = BossRewardRules.resolve(
                hasRelic && progress.relics().contains(reward.relicId()),
                hasRelic,
                reward.relicChance(),
                level.random.nextDouble(),
                reward.materialCount(),
                BossRewardCatalog.DUPLICATE_MATERIAL_MULTIPLIER);

        Item material = resolveItem(reward.materialItem());
        if (material != null && outcome.materialCount() > 0) {
            give(player, new ItemStack(material, outcome.materialCount()));
            player.sendSystemMessage(Component.translatable(
                    "message.dubaichocolate_craft.expedition.boss_material",
                    outcome.materialCount(), material.getDescription()));
        }
        if (outcome.duplicateConverted() && material != null) {
            player.sendSystemMessage(Component.translatable(
                    "message.dubaichocolate_craft.expedition.boss_relic_duplicate",
                    outcome.materialCount(), material.getDescription()));
        }
        if (outcome.relicGranted() && relic.isPresent()) {
            Item relicItem = resolveItem(relic.get().resultItem());
            if (relicItem != null) {
                give(player, new ItemStack(relicItem));
                progress.addRelic(relic.get().id());
                player.sendSystemMessage(Component.translatable(
                        "message.dubaichocolate_craft.expedition.boss_relic",
                        relicItem.getDescription()));
            }
        }
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    private static void markInstanceBossDefeated(ServerLevel level, LivingEntity dead) {
        ExpeditionCoreBlockEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (ExpeditionCoreBlockEntity core : ExpeditionCoreBlockEntity.findNear(level, dead.blockPosition(), 3)) {
            double distance = core.getBlockPos().distSqr(dead.blockPosition());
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
        instance.setBossDefeated(true);
        states.setDirty();
    }

    private static List<ServerPlayer> participants(ServerLevel level, LivingEntity dead, @javax.annotation.Nullable net.minecraft.world.entity.Entity killer) {
        List<ServerPlayer> result = new ArrayList<>();
        if (killer instanceof ServerPlayer player && player.isAlive()) {
            result.add(player);
        }
        double radiusSqr = PARTICIPANT_RADIUS * PARTICIPANT_RADIUS;
        for (ServerPlayer player : level.players()) {
            if (result.contains(player) || !player.isAlive() || player.isCreative() || player.isSpectator()) {
                continue;
            }
            if (player.distanceToSqr(dead) <= radiusSqr) {
                result.add(player);
            }
        }
        return result;
    }

    public static Optional<ExpeditionDefinition> findDefinitionForBoss(String entityId) {
        for (ExpeditionDefinition definition : ExpeditionDefinitions.all().values()) {
            ResourceLocation boss = ResourceLocation.tryParse(definition.boss());
            if (boss != null && boss.toString().equals(entityId)) {
                return Optional.of(definition);
            }
        }
        return Optional.empty();
    }

    private static String typeId(LivingEntity entity) {
        ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return id == null ? "" : id.toString();
    }

    @javax.annotation.Nullable
    private static Item resolveSealItem(String sealId) {
        return resolveItem(sealId);
    }

    @javax.annotation.Nullable
    private static Item resolveItem(String itemId) {
        ResourceLocation id = ResourceLocation.tryParse(itemId);
        if (id == null || !net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(id)) {
            DubaiChocolateMod.LOGGER.warn("La definición de expedición apunta a un objeto que no existe: '{}'", itemId);
            return null;
        }
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id);
    }

    private ExpeditionRewards() {
    }
}
