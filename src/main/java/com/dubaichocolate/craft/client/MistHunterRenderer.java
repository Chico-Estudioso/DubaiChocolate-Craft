package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.MistHunter;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MistHunterRenderer extends HumanoidMobRenderer<MistHunter, HumanoidModel<MistHunter>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/mist_hunter.png");

    public MistHunterRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ClientSetup.MIST_HUNTER_LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(MistHunter entity) {
        return TEXTURE;
    }
}
