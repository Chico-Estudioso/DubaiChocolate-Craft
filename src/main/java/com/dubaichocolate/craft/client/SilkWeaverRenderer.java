package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.SilkWeaver;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SilkWeaverRenderer extends HumanoidMobRenderer<SilkWeaver, HumanoidModel<SilkWeaver>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/silk_weaver.png");

    public SilkWeaverRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ClientSetup.SILK_WEAVER_LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(SilkWeaver entity) {
        return TEXTURE;
    }
}
