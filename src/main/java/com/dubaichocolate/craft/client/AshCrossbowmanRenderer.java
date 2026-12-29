package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.AshCrossbowman;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class AshCrossbowmanRenderer extends HumanoidMobRenderer<AshCrossbowman, AshCrossbowmanModel> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/ash_crossbowman.png");

    public AshCrossbowmanRenderer(EntityRendererProvider.Context context) {
        super(context, new AshCrossbowmanModel(context.bakeLayer(ClientSetup.ASH_CROSSBOWMAN_LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(AshCrossbowman entity) {
        return TEXTURE;
    }
}
