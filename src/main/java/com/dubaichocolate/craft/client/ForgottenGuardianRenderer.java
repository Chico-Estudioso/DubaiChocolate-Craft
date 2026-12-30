package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.ForgottenGuardian;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ForgottenGuardianRenderer extends HumanoidMobRenderer<ForgottenGuardian, HumanoidModel<ForgottenGuardian>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/forgotten_guardian.png");

    public ForgottenGuardianRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ForgottenClientSetup.FORGOTTEN_GUARDIAN_LAYER)), 0.8F);
    }

    @Override
    public ResourceLocation getTextureLocation(ForgottenGuardian entity) {
        return TEXTURE;
    }
}
