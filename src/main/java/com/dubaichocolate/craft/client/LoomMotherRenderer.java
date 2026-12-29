package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.LoomMother;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class LoomMotherRenderer extends HumanoidMobRenderer<LoomMother, HumanoidModel<LoomMother>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/loom_mother.png");

    public LoomMotherRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ClientSetup.LOOM_MOTHER_LAYER)), 0.7F);
    }

    @Override
    public ResourceLocation getTextureLocation(LoomMother entity) {
        return TEXTURE;
    }
}
