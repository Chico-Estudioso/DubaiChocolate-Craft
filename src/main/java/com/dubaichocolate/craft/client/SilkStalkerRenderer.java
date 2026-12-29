package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.SilkStalker;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SilkStalkerRenderer extends HumanoidMobRenderer<SilkStalker, HumanoidModel<SilkStalker>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/silk_stalker.png");

    public SilkStalkerRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ClientSetup.SILK_STALKER_LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(SilkStalker entity) {
        return TEXTURE;
    }
}
