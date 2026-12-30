package com.dubaichocolate.craft.expedition;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Catálogo del Campamento de Expedición: compras de suministros con materiales
 * de familia y desbloqueos de planos con sello y materiales.
 */
public final class CampTrades {
    public record Trade(String id, String costItem, int costCount, String resultItem, int resultCount) {
    }

    public record Blueprint(String id, String displayName, String requiredFamily, String materialItem, int materialCount) {
    }

    public static final List<Trade> TRADES = List.of(
            new Trade("supplies_bread", "dubaichocolate_craft:ash_plate", 1, "minecraft:bread", 4),
            new Trade("supplies_arrows", "dubaichocolate_craft:silk_reinforced", 1, "minecraft:arrow", 12),
            new Trade("supplies_torches", "dubaichocolate_craft:enchanted_sailcloth", 1, "minecraft:torch", 12),
            new Trade("supplies_golden_apple", "dubaichocolate_craft:frost_core", 1, "minecraft:golden_apple", 1),
            new Trade("supplies_blaze_powder", "dubaichocolate_craft:forged_obsidian", 1, "minecraft:blaze_powder", 4),
            new Trade("supplies_ender_pearl", "dubaichocolate_craft:forgotten_core", 1, "minecraft:ender_pearl", 1));

    public static final List<Blueprint> BLUEPRINTS = List.of(
            new Blueprint("expedition_hook", "blueprint.dubaichocolate_craft.expedition_hook",
                    "bastion_alba", "dubaichocolate_craft:enchanted_sailcloth", 2),
            new Blueprint("mist_boots", "blueprint.dubaichocolate_craft.mist_boots",
                    "nido_hilandera", "dubaichocolate_craft:silk_reinforced", 2),
            new Blueprint("heavy_armor", "blueprint.dubaichocolate_craft.heavy_armor",
                    "ciudad_obsidiana", "dubaichocolate_craft:forged_obsidian", 2),
            new Blueprint("elemental_blade", "blueprint.dubaichocolate_craft.elemental_blade",
                    "fortaleza_escarcha", "dubaichocolate_craft:frost_core", 2),
            new Blueprint("threshold_amulet", "blueprint.dubaichocolate_craft.threshold_amulet",
                    "fortaleza_olvidada", "dubaichocolate_craft:forgotten_core", 2));

    public static Optional<Trade> findTrade(String id) {
        return TRADES.stream().filter(trade -> trade.id().equals(id)).findFirst();
    }

    public static Optional<Blueprint> findBlueprint(String id) {
        return BLUEPRINTS.stream().filter(blueprint -> blueprint.id().equals(id)).findFirst();
    }

    /** Regla pura: cuántas unidades hay y cuántas hacen falta. */
    public static boolean enough(int have, int needed) {
        return have >= Math.max(0, needed);
    }

    public static int count(ServerPlayer player, String itemId) {
        Item item = resolveItem(itemId);
        if (item == null) {
            return 0;
        }
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    public static boolean take(ServerPlayer player, String itemId, int count) {
        Item item = resolveItem(itemId);
        if (item == null || count <= 0) {
            return false;
        }
        if (!enough(count(player, itemId), count)) {
            return false;
        }
        int remaining = count;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) {
                int take = Math.min(remaining, stack.getCount());
                stack.shrink(take);
                remaining -= take;
            }
        }
        return remaining == 0;
    }

    public static Item resolveItem(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location == null || !BuiltInRegistries.ITEM.containsKey(location)) {
            return null;
        }
        return BuiltInRegistries.ITEM.get(location);
    }

    private CampTrades() {
    }
}
