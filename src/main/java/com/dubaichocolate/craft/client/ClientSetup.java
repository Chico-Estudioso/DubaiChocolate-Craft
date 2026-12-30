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
    public static final ModelLayerLocation SILK_STALKER_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "silk_stalker"), "main");
    public static final ModelLayerLocation SILK_WEAVER_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "silk_weaver"), "main");
    public static final ModelLayerLocation LOOM_MOTHER_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "loom_mother"), "main");
    public static final ModelLayerLocation CORSAIR_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "corsair"), "main");
    public static final ModelLayerLocation DECK_CROSSBOWMAN_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "deck_crossbowman"), "main");
    public static final ModelLayerLocation TIDE_CAPTAIN_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "tide_captain"), "main");
    public static final ModelLayerLocation CAMP_MERCHANT_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "camp_merchant"), "main");
    public static final ModelLayerLocation FROST_SENTINEL_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "frost_sentinel"), "main");
    public static final ModelLayerLocation MIST_HUNTER_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "mist_hunter"), "main");
    public static final ModelLayerLocation GLACIAL_CUSTODIAN_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "glacial_custodian"), "main");
    public static final ModelLayerLocation EMBER_LEGIONARY_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "ember_legionary"), "main");
    public static final ModelLayerLocation CINDER_WARLOCK_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "cinder_warlock"), "main");
    public static final ModelLayerLocation OBSIDIAN_CONSUL_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "obsidian_consul"), "main");

    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ASH_GUARD_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(ASH_CROSSBOWMAN_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(ASH_WARDEN_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(SILK_STALKER_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(SILK_WEAVER_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(LOOM_MOTHER_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(CORSAIR_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(DECK_CROSSBOWMAN_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(TIDE_CAPTAIN_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(CAMP_MERCHANT_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(FROST_SENTINEL_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(MIST_HUNTER_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(GLACIAL_CUSTODIAN_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(EMBER_LEGIONARY_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(CINDER_WARLOCK_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(OBSIDIAN_CONSUL_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ASH_GUARD.get(), AshGuardRenderer::new);
        event.registerEntityRenderer(ModEntities.ASH_CROSSBOWMAN.get(), AshCrossbowmanRenderer::new);
        event.registerEntityRenderer(ModEntities.ASH_WARDEN.get(), AshWardenRenderer::new);
        event.registerEntityRenderer(ModEntities.SILK_STALKER.get(), SilkStalkerRenderer::new);
        event.registerEntityRenderer(ModEntities.SILK_WEAVER.get(), SilkWeaverRenderer::new);
        event.registerEntityRenderer(ModEntities.LOOM_MOTHER.get(), LoomMotherRenderer::new);
        event.registerEntityRenderer(ModEntities.CORSAIR.get(), CorsairRenderer::new);
        event.registerEntityRenderer(ModEntities.DECK_CROSSBOWMAN.get(), DeckCrossbowmanRenderer::new);
        event.registerEntityRenderer(ModEntities.TIDE_CAPTAIN.get(), TideCaptainRenderer::new);
        event.registerEntityRenderer(ModEntities.CAMP_MERCHANT.get(), CampMerchantRenderer::new);
        event.registerEntityRenderer(ModEntities.FROST_SENTINEL.get(), FrostSentinelRenderer::new);
        event.registerEntityRenderer(ModEntities.MIST_HUNTER.get(), MistHunterRenderer::new);
        event.registerEntityRenderer(ModEntities.GLACIAL_CUSTODIAN.get(), GlacialCustodianRenderer::new);
        event.registerEntityRenderer(ModEntities.EMBER_LEGIONARY.get(), EmberLegionaryRenderer::new);
        event.registerEntityRenderer(ModEntities.CINDER_WARLOCK.get(), CinderWarlockRenderer::new);
        event.registerEntityRenderer(ModEntities.OBSIDIAN_CONSUL.get(), ObsidianConsulRenderer::new);
    }

    private ClientSetup() {
    }
}
