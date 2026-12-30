package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.EmberLegionary;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class EmberLegionaryRenderer extends HumanoidMobRenderer<EmberLegionary, HumanoidModel<EmberLegionary>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/ember_legionary.png");

    public EmberLegionaryRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ClientSetup.EMBER_LEGIONARY_LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(EmberLegionary entity) {
        return TEXTURE;
    }
}
