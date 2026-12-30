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

    public static final DeferredItem<Item> SILK_REINFORCED = ITEMS.register(
            "silk_reinforced", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> FROST_CORE = ITEMS.register(
            "frost_core", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> FORGED_OBSIDIAN = ITEMS.register(
            "forged_obsidian", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> ENCHANTED_SAILCLOTH = ITEMS.register(
            "enchanted_sailcloth", () -> new Item(new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> ASH_GUARD_SPAWN_EGG = ITEMS.register(
            "ash_guard_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ASH_GUARD, 0x4B4640, 0xE07A2E, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> ASH_CROSSBOWMAN_SPAWN_EGG = ITEMS.register(
            "ash_crossbowman_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ASH_CROSSBOWMAN, 0x3D3A38, 0xF2A552, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> ASH_WARDEN_SPAWN_EGG = ITEMS.register(
            "ash_warden_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ASH_WARDEN, 0x2E2A28, 0xFF8A3D, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> SILK_STALKER_SPAWN_EGG = ITEMS.register(
            "silk_stalker_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SILK_STALKER, 0x2B2530, 0xC9C2D6, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> SILK_WEAVER_SPAWN_EGG = ITEMS.register(
            "silk_weaver_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SILK_WEAVER, 0x352C3D, 0xE6DFF0, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> LOOM_MOTHER_SPAWN_EGG = ITEMS.register(
            "loom_mother_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.LOOM_MOTHER, 0x1F1824, 0xB07BD6, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> CORSAIR_SPAWN_EGG = ITEMS.register(
            "corsair_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.CORSAIR, 0x7A2A24, 0xE3C36A, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> DECK_CROSSBOWMAN_SPAWN_EGG = ITEMS.register(
            "deck_crossbowman_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.DECK_CROSSBOWMAN, 0x24435E, 0xE8E1C8, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> TIDE_CAPTAIN_SPAWN_EGG = ITEMS.register(
            "tide_captain_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.TIDE_CAPTAIN, 0x1B1B2B, 0xC7A34A, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> CAMP_MERCHANT_SPAWN_EGG = ITEMS.register(
            "camp_merchant_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.CAMP_MERCHANT, 0x6E4525, 0xE9DCC0, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> FROST_SENTINEL_SPAWN_EGG = ITEMS.register(
            "frost_sentinel_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.FROST_SENTINEL, 0x6FA8C9, 0xE8F4FA, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> MIST_HUNTER_SPAWN_EGG = ITEMS.register(
            "mist_hunter_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.MIST_HUNTER, 0x55829E, 0xD5E6F2, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> GLACIAL_CUSTODIAN_SPAWN_EGG = ITEMS.register(
            "glacial_custodian_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.GLACIAL_CUSTODIAN, 0x2E587A, 0xBFE6FF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> EMBER_LEGIONARY_SPAWN_EGG = ITEMS.register(
            "ember_legionary_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.EMBER_LEGIONARY, 0x3A3238, 0xFF7A2A, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> CINDER_WARLOCK_SPAWN_EGG = ITEMS.register(
            "cinder_warlock_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.CINDER_WARLOCK, 0x2C1F3E, 0xFFAE3D, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> OBSIDIAN_CONSUL_SPAWN_EGG = ITEMS.register(
            "obsidian_consul_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.OBSIDIAN_CONSUL, 0x221C2C, 0xFF6A1F, new Item.Properties()));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        NeoForge.EVENT_BUS.addListener(ModItems::onBuildCreativeTab);
    }

    private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ASH_PLATE);
            event.accept(CACAO_SEAL);
            event.accept(SILK_REINFORCED);
            event.accept(ENCHANTED_SAILCLOTH);
            event.accept(FROST_CORE);
            event.accept(FORGED_OBSIDIAN);
            event.accept(ModForgotten.FORGOTTEN_CORE);
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(EXPEDITION_BOOK);
            event.accept(SEAL_KEY);
        } else if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ASH_GUARD_SPAWN_EGG);
            event.accept(ASH_CROSSBOWMAN_SPAWN_EGG);
            event.accept(ASH_WARDEN_SPAWN_EGG);
            event.accept(SILK_STALKER_SPAWN_EGG);
            event.accept(SILK_WEAVER_SPAWN_EGG);
            event.accept(LOOM_MOTHER_SPAWN_EGG);
            event.accept(CORSAIR_SPAWN_EGG);
            event.accept(DECK_CROSSBOWMAN_SPAWN_EGG);
            event.accept(TIDE_CAPTAIN_SPAWN_EGG);
            event.accept(CAMP_MERCHANT_SPAWN_EGG);
            event.accept(FROST_SENTINEL_SPAWN_EGG);
            event.accept(MIST_HUNTER_SPAWN_EGG);
            event.accept(GLACIAL_CUSTODIAN_SPAWN_EGG);
            event.accept(EMBER_LEGIONARY_SPAWN_EGG);
            event.accept(CINDER_WARLOCK_SPAWN_EGG);
            event.accept(OBSIDIAN_CONSUL_SPAWN_EGG);
            event.accept(ModForgotten.AUTOMATON_SPAWN_EGG);
            event.accept(ModForgotten.SENTRY_SPAWN_EGG);
            event.accept(ModForgotten.GUARDIAN_SPAWN_EGG);
        }
    }

    private ModItems() {
    }
}
