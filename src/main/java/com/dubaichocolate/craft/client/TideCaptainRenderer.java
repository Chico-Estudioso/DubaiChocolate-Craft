package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.TideCaptain;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class TideCaptainRenderer extends HumanoidMobRenderer<TideCaptain, HumanoidModel<TideCaptain>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/tide_captain.png");

    public TideCaptainRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ClientSetup.TIDE_CAPTAIN_LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(TideCaptain entity) {
        return TEXTURE;
    }
}
