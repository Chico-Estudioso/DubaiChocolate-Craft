package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.AshGuard;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class AshGuardRenderer extends HumanoidMobRenderer<AshGuard, HumanoidModel<AshGuard>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/ash_guard.png");

    public AshGuardRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ClientSetup.ASH_GUARD_LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(AshGuard entity) {
        return TEXTURE;
    }
}
