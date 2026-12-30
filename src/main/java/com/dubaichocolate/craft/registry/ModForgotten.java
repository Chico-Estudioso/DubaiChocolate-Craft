package com.dubaichocolate.craft.registry;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.ForgottenAutomaton;
import com.dubaichocolate.craft.entity.ForgottenGuardian;
import com.dubaichocolate.craft.entity.ForgottenSentry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Registro propio de la familia Fortaleza Olvidada. Se separa de ModEntities
 * y ModItems para que dos agentes puedan añadir familias a la vez sin chocar.
 * La pestaña de creativo se añade desde ModItems y las traducciones en los lang.
 */
@EventBusSubscriber(modid = DubaiChocolateMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class ModForgotten {
    public static final EntityType<ForgottenAutomaton> FORGOTTEN_AUTOMATON = EntityType.Builder
            .<ForgottenAutomaton>of(ForgottenAutomaton::new, MobCategory.MONSTER)
            .sized(0.8F, 2.1F).clientTrackingRange(8).build(id("forgotten_automaton").toString());
    public static final EntityType<ForgottenSentry> FORGOTTEN_SENTRY = EntityType.Builder
            .<ForgottenSentry>of(ForgottenSentry::new, MobCategory.MONSTER)
            .sized(0.7F, 2.0F).clientTrackingRange(8).build(id("forgotten_sentry").toString());
    public static final EntityType<ForgottenGuardian> FORGOTTEN_GUARDIAN = EntityType.Builder
            .<ForgottenGuardian>of(ForgottenGuardian::new, MobCategory.MONSTER)
            .sized(1.1F, 2.8F).clientTrackingRange(10).build(id("forgotten_guardian").toString());

    public static final Item FORGOTTEN_CORE = new Item(new Item.Properties());
    public static final SpawnEggItem AUTOMATON_SPAWN_EGG =
            new SpawnEggItem(FORGOTTEN_AUTOMATON, 0x4E5B54, 0xC48A4A, new Item.Properties());
    public static final SpawnEggItem SENTRY_SPAWN_EGG =
            new SpawnEggItem(FORGOTTEN_SENTRY, 0x3E4A45, 0x9FB3A8, new Item.Properties());
    public static final SpawnEggItem GUARDIAN_SPAWN_EGG =
            new SpawnEggItem(FORGOTTEN_GUARDIAN, 0x2F3A35, 0xE0B25C, new Item.Properties());

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, path);
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        event.register(Registries.ENTITY_TYPE, helper -> {
            helper.register(id("forgotten_automaton"), FORGOTTEN_AUTOMATON);
            helper.register(id("forgotten_sentry"), FORGOTTEN_SENTRY);
            helper.register(id("forgotten_guardian"), FORGOTTEN_GUARDIAN);
        });
        event.register(Registries.ITEM, helper -> {
            helper.register(id("forgotten_core"), FORGOTTEN_CORE);
            helper.register(id("forgotten_automaton_spawn_egg"), AUTOMATON_SPAWN_EGG);
            helper.register(id("forgotten_sentry_spawn_egg"), SENTRY_SPAWN_EGG);
            helper.register(id("forgotten_guardian_spawn_egg"), GUARDIAN_SPAWN_EGG);
        });
    }

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(FORGOTTEN_AUTOMATON, ForgottenAutomaton.createAttributes().build());
        event.put(FORGOTTEN_SENTRY, ForgottenSentry.createAttributes().build());
        event.put(FORGOTTEN_GUARDIAN, ForgottenGuardian.createAttributes().build());
    }

    private ModForgotten() {
    }
}
