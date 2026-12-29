package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.AshWarden;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class AshWardenRenderer extends HumanoidMobRenderer<AshWarden, HumanoidModel<AshWarden>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/ash_warden.png");
    private static final float SCALE = 1.35F;

    public AshWardenRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ClientSetup.ASH_WARDEN_LAYER)), 0.9F);
    }

    @Override
    protected void scale(AshWarden entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public ResourceLocation getTextureLocation(AshWarden entity) {
        return TEXTURE;
    }
}
