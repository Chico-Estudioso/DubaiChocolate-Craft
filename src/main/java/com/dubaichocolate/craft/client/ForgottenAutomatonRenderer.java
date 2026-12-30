package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.entity.ForgottenAutomaton;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ForgottenAutomatonRenderer extends HumanoidMobRenderer<ForgottenAutomaton, HumanoidModel<ForgottenAutomaton>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DubaiChocolateMod.MOD_ID, "textures/entity/forgotten_automaton.png");

    public ForgottenAutomatonRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ForgottenClientSetup.FORGOTTEN_AUTOMATON_LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(ForgottenAutomaton entity) {
        return TEXTURE;
    }
}
