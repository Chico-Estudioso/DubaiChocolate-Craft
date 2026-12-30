package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.registry.ModForgotten;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Registro de cliente propio de la Fortaleza Olvidada. */
@EventBusSubscriber(modid = DubaiChocolateMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ForgottenClientSetup {
    public static final ModelLayerLocation FORGOTTEN_AUTOMATON_LAYER = layer("forgotten_automaton");
    public static final ModelLayerLocation FORGOTTEN_SENTRY_LAYER = layer("forgotten_sentry");
    public static final ModelLayerLocation FORGOTTEN_GUARDIAN_LAYER = layer("forgotten_guardian");

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, name), "main");
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FORGOTTEN_AUTOMATON_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(FORGOTTEN_SENTRY_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(FORGOTTEN_GUARDIAN_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModForgotten.FORGOTTEN_AUTOMATON, ForgottenAutomatonRenderer::new);
        event.registerEntityRenderer(ModForgotten.FORGOTTEN_SENTRY, ForgottenSentryRenderer::new);
        event.registerEntityRenderer(ModForgotten.FORGOTTEN_GUARDIAN, ForgottenGuardianRenderer::new);
    }

    private ForgottenClientSetup() {
    }
}
