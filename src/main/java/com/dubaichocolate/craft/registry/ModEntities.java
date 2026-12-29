package com.dubaichocolate.craft.registry;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.AshCrossbowman;
import com.dubaichocolate.craft.entity.AshGuard;
import com.dubaichocolate.craft.entity.AshWarden;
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

    public static void register(IEventBus bus) {
        ENTITY_TYPES.register(bus);
        bus.addListener(ModEntities::onEntityAttributeCreation);
    }

    private static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(ASH_GUARD.get(), AshGuard.createAttributes().build());
        event.put(ASH_CROSSBOWMAN.get(), AshCrossbowman.createAttributes().build());
        event.put(ASH_WARDEN.get(), AshWarden.createAttributes().build());
    }

    private ModEntities() {
    }
}
