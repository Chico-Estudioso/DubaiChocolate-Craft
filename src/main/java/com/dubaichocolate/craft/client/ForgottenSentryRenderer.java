package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.ForgottenSentry;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ForgottenSentryRenderer extends HumanoidMobRenderer<ForgottenSentry, HumanoidModel<ForgottenSentry>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/forgotten_sentry.png");

    public ForgottenSentryRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ForgottenClientSetup.FORGOTTEN_SENTRY_LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(ForgottenSentry entity) {
        return TEXTURE;
    }
}
