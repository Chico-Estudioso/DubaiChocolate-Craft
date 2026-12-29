package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.CampMerchant;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CampMerchantRenderer extends HumanoidMobRenderer<CampMerchant, HumanoidModel<CampMerchant>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/camp_merchant.png");

    public CampMerchantRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ClientSetup.CAMP_MERCHANT_LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(CampMerchant entity) {
        return TEXTURE;
    }
}
