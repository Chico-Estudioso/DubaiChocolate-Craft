package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.ObsidianConsul;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ObsidianConsulRenderer extends HumanoidMobRenderer<ObsidianConsul, HumanoidModel<ObsidianConsul>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/obsidian_consul.png");

    public ObsidianConsulRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ClientSetup.OBSIDIAN_CONSUL_LAYER)), 0.8F);
    }

    @Override
    public ResourceLocation getTextureLocation(ObsidianConsul entity) {
        return TEXTURE;
    }
}
