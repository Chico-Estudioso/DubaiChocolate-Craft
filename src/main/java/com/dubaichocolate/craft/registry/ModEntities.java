package com.dubaichocolate.craft.registry;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.AshCrossbowman;
import com.dubaichocolate.craft.entity.AshGuard;
import com.dubaichocolate.craft.entity.AshWarden;
import com.dubaichocolate.craft.entity.CampMerchant;
import com.dubaichocolate.craft.entity.CinderWarlock;
import com.dubaichocolate.craft.entity.Corsair;
import com.dubaichocolate.craft.entity.DeckCrossbowman;
import com.dubaichocolate.craft.entity.EmberLegionary;
import com.dubaichocolate.craft.entity.FrostSentinel;
import com.dubaichocolate.craft.entity.GlacialCustodian;
import com.dubaichocolate.craft.entity.MistHunter;
import com.dubaichocolate.craft.entity.LoomMother;
import com.dubaichocolate.craft.entity.ObsidianConsul;
import com.dubaichocolate.craft.entity.TideCaptain;
import com.dubaichocolate.craft.entity.SilkStalker;
import com.dubaichocolate.craft.entity.SilkWeaver;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, DubaiChocolateMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<AshGuard>> ASH_GUARD = ENTITY_TYPES.register(
            "ash_guard", () -> EntityType.Builder.<AshGuard>of(AshGuard::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build(DubaiChocolateMod.MOD_ID + ":ash_guard"));

    public static final DeferredHolder<EntityType<?>, EntityType<AshCrossbowman>> ASH_CROSSBOWMAN = ENTITY_TYPES.register(
            "ash_crossbowman", () -> EntityType.Builder.<AshCrossbowman>of(AshCrossbowman::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build(DubaiChocolateMod.MOD_ID + ":ash_crossbowman"));

    public static final DeferredHolder<EntityType<?>, EntityType<AshWarden>> ASH_WARDEN = ENTITY_TYPES.register(
            "ash_warden", () -> EntityType.Builder.<AshWarden>of(AshWarden::new, MobCategory.MONSTER)
                    .sized(0.9F, 2.5F)
                    .clientTrackingRange(10)
                    .build(DubaiChocolateMod.MOD_ID + ":ash_warden"));

    public static final DeferredHolder<EntityType<?>, EntityType<SilkStalker>> SILK_STALKER = ENTITY_TYPES.register(
            "silk_stalker", () -> EntityType.Builder.<SilkStalker>of(SilkStalker::new, MobCategory.MONSTER)
                    .sized(0.7F, 1.9F)
                    .clientTrackingRange(8)
                    .build(DubaiChocolateMod.MOD_ID + ":silk_stalker"));

    public static final DeferredHolder<EntityType<?>, EntityType<SilkWeaver>> SILK_WEAVER = ENTITY_TYPES.register(
            "silk_weaver", () -> EntityType.Builder.<SilkWeaver>of(SilkWeaver::new, MobCategory.MONSTER)
                    .sized(0.7F, 1.9F)
                    .clientTrackingRange(8)
                    .build(DubaiChocolateMod.MOD_ID + ":silk_weaver"));

    public static final DeferredHolder<EntityType<?>, EntityType<LoomMother>> LOOM_MOTHER = ENTITY_TYPES.register(
            "loom_mother", () -> EntityType.Builder.<LoomMother>of(LoomMother::new, MobCategory.MONSTER)
                    .sized(1.0F, 2.4F)
                    .clientTrackingRange(10)
                    .build(DubaiChocolateMod.MOD_ID + ":loom_mother"));

    public static final DeferredHolder<EntityType<?>, EntityType<Corsair>> CORSAIR = ENTITY_TYPES.register(
            "corsair", () -> EntityType.Builder.<Corsair>of(Corsair::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build(DubaiChocolateMod.MOD_ID + ":corsair"));

    public static final DeferredHolder<EntityType<?>, EntityType<DeckCrossbowman>> DECK_CROSSBOWMAN = ENTITY_TYPES.register(
            "deck_crossbowman", () -> EntityType.Builder.<DeckCrossbowman>of(DeckCrossbowman::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build(DubaiChocolateMod.MOD_ID + ":deck_crossbowman"));

    public static final DeferredHolder<EntityType<?>, EntityType<TideCaptain>> TIDE_CAPTAIN = ENTITY_TYPES.register(
            "tide_captain", () -> EntityType.Builder.<TideCaptain>of(TideCaptain::new, MobCategory.MONSTER)
                    .sized(0.9F, 2.4F)
                    .clientTrackingRange(10)
                    .build(DubaiChocolateMod.MOD_ID + ":tide_captain"));

    public static final DeferredHolder<EntityType<?>, EntityType<CampMerchant>> CAMP_MERCHANT = ENTITY_TYPES.register(
            "camp_merchant", () -> EntityType.Builder.<CampMerchant>of(CampMerchant::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build(DubaiChocolateMod.MOD_ID + ":camp_merchant"));

    public static final DeferredHolder<EntityType<?>, EntityType<FrostSentinel>> FROST_SENTINEL = ENTITY_TYPES.register(
            "frost_sentinel", () -> EntityType.Builder.<FrostSentinel>of(FrostSentinel::new, MobCategory.MONSTER)
                    .sized(0.7F, 2.0F).clientTrackingRange(8).build(DubaiChocolateMod.MOD_ID + ":frost_sentinel"));
    public static final DeferredHolder<EntityType<?>, EntityType<MistHunter>> MIST_HUNTER = ENTITY_TYPES.register(
            "mist_hunter", () -> EntityType.Builder.<MistHunter>of(MistHunter::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).build(DubaiChocolateMod.MOD_ID + ":mist_hunter"));
    public static final DeferredHolder<EntityType<?>, EntityType<GlacialCustodian>> GLACIAL_CUSTODIAN = ENTITY_TYPES.register(
            "glacial_custodian", () -> EntityType.Builder.<GlacialCustodian>of(GlacialCustodian::new, MobCategory.MONSTER)
                    .sized(1.0F, 2.6F).clientTrackingRange(10).build(DubaiChocolateMod.MOD_ID + ":glacial_custodian"));

    public static final DeferredHolder<EntityType<?>, EntityType<EmberLegionary>> EMBER_LEGIONARY = ENTITY_TYPES.register(
            "ember_legionary", () -> EntityType.Builder.<EmberLegionary>of(EmberLegionary::new, MobCategory.MONSTER)
                    .sized(0.7F, 2.0F).clientTrackingRange(8).build(DubaiChocolateMod.MOD_ID + ":ember_legionary"));
    public static final DeferredHolder<EntityType<?>, EntityType<CinderWarlock>> CINDER_WARLOCK = ENTITY_TYPES.register(
            "cinder_warlock", () -> EntityType.Builder.<CinderWarlock>of(CinderWarlock::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).build(DubaiChocolateMod.MOD_ID + ":cinder_warlock"));
    public static final DeferredHolder<EntityType<?>, EntityType<ObsidianConsul>> OBSIDIAN_CONSUL = ENTITY_TYPES.register(
            "obsidian_consul", () -> EntityType.Builder.<ObsidianConsul>of(ObsidianConsul::new, MobCategory.MONSTER)
                    .sized(1.0F, 2.5F).clientTrackingRange(10).build(DubaiChocolateMod.MOD_ID + ":obsidian_consul"));

    public static void register(IEventBus bus) {
        ENTITY_TYPES.register(bus);
        bus.addListener(ModEntities::onEntityAttributeCreation);
    }

    private static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(ASH_GUARD.get(), AshGuard.createAttributes().build());
        event.put(ASH_CROSSBOWMAN.get(), AshCrossbowman.createAttributes().build());
        event.put(ASH_WARDEN.get(), AshWarden.createAttributes().build());
        event.put(SILK_STALKER.get(), SilkStalker.createAttributes().build());
        event.put(SILK_WEAVER.get(), SilkWeaver.createAttributes().build());
        event.put(LOOM_MOTHER.get(), LoomMother.createAttributes().build());
        event.put(CORSAIR.get(), Corsair.createAttributes().build());
        event.put(DECK_CROSSBOWMAN.get(), DeckCrossbowman.createAttributes().build());
        event.put(TIDE_CAPTAIN.get(), TideCaptain.createAttributes().build());
        event.put(CAMP_MERCHANT.get(), CampMerchant.createAttributes().build());
        event.put(FROST_SENTINEL.get(), FrostSentinel.createAttributes().build());
        event.put(MIST_HUNTER.get(), MistHunter.createAttributes().build());
        event.put(GLACIAL_CUSTODIAN.get(), GlacialCustodian.createAttributes().build());
        event.put(EMBER_LEGIONARY.get(), EmberLegionary.createAttributes().build());
        event.put(CINDER_WARLOCK.get(), CinderWarlock.createAttributes().build());
        event.put(OBSIDIAN_CONSUL.get(), ObsidianConsul.createAttributes().build());
    }

    private ModEntities() {
    }
}
