package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.DeckCrossbowman;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class DeckCrossbowmanRenderer extends HumanoidMobRenderer<DeckCrossbowman, HumanoidModel<DeckCrossbowman>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/deck_crossbowman.png");

    public DeckCrossbowmanRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ClientSetup.DECK_CROSSBOWMAN_LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(DeckCrossbowman entity) {
        return TEXTURE;
    }
}
