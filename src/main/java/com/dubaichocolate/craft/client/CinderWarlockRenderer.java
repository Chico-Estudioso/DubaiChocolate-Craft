package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.CinderWarlock;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CinderWarlockRenderer extends HumanoidMobRenderer<CinderWarlock, HumanoidModel<CinderWarlock>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/cinder_warlock.png");

    public CinderWarlockRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ClientSetup.CINDER_WARLOCK_LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(CinderWarlock entity) {
        return TEXTURE;
    }
}
