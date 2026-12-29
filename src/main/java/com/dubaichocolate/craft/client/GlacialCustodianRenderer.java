package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.GlacialCustodian;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class GlacialCustodianRenderer extends HumanoidMobRenderer<GlacialCustodian, HumanoidModel<GlacialCustodian>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/glacial_custodian.png");

    public GlacialCustodianRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ClientSetup.GLACIAL_CUSTODIAN_LAYER)), 0.8F);
    }

    @Override
    public ResourceLocation getTextureLocation(GlacialCustodian entity) {
        return TEXTURE;
    }
}
