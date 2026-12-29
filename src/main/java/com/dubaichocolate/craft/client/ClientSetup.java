package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.registry.ModEntities;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@SuppressWarnings("removal")
@EventBusSubscriber(modid = DubaiChocolateMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    public static final ModelLayerLocation ASH_GUARD_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "ash_guard"), "main");
    public static final ModelLayerLocation ASH_CROSSBOWMAN_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "ash_crossbowman"), "main");
    public static final ModelLayerLocation ASH_WARDEN_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "ash_warden"), "main");

    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ASH_GUARD_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(ASH_CROSSBOWMAN_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(ASH_WARDEN_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ASH_GUARD.get(), AshGuardRenderer::new);
        event.registerEntityRenderer(ModEntities.ASH_CROSSBOWMAN.get(), AshCrossbowmanRenderer::new);
        event.registerEntityRenderer(ModEntities.ASH_WARDEN.get(), AshWardenRenderer::new);
    }

    private ClientSetup() {
    }
}
