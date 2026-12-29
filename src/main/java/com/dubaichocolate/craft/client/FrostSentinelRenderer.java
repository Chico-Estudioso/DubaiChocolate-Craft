package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.FrostSentinel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class FrostSentinelRenderer extends HumanoidMobRenderer<FrostSentinel, HumanoidModel<FrostSentinel>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/frost_sentinel.png");

    public FrostSentinelRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ClientSetup.FROST_SENTINEL_LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(FrostSentinel entity) {
        return TEXTURE;
    }
}
