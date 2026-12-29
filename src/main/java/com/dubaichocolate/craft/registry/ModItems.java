package com.dubaichocolate.craft.registry;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.item.ExpeditionBookItem;
import com.dubaichocolate.craft.item.SealKeyItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DubaiChocolateMod.MOD_ID);

    public static final DeferredItem<Item> ASH_PLATE = ITEMS.register(
            "ash_plate", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> CACAO_SEAL = ITEMS.register(
            "cacao_seal", () -> new Item(new Item.Properties()));

    public static final DeferredItem<ExpeditionBookItem> EXPEDITION_BOOK = ITEMS.register(
            "expedition_book", () -> new ExpeditionBookItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<SealKeyItem> SEAL_KEY = ITEMS.register(
            "seal_key", () -> new SealKeyItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<DeferredSpawnEggItem> ASH_GUARD_SPAWN_EGG = ITEMS.register(
            "ash_guard_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ASH_GUARD, 0x4B4640, 0xE07A2E, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> ASH_CROSSBOWMAN_SPAWN_EGG = ITEMS.register(
            "ash_crossbowman_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ASH_CROSSBOWMAN, 0x3D3A38, 0xF2A552, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> ASH_WARDEN_SPAWN_EGG = ITEMS.register(
            "ash_warden_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ASH_WARDEN, 0x2E2A28, 0xFF8A3D, new Item.Properties()));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        NeoForge.EVENT_BUS.addListener(ModItems::onBuildCreativeTab);
    }

    private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ASH_PLATE);
            event.accept(CACAO_SEAL);
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(EXPEDITION_BOOK);
            event.accept(SEAL_KEY);
        } else if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ASH_GUARD_SPAWN_EGG);
            event.accept(ASH_CROSSBOWMAN_SPAWN_EGG);
            event.accept(ASH_WARDEN_SPAWN_EGG);
        }
    }

    private ModItems() {
    }
}
