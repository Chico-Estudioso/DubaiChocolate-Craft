package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.entity.AshCrossbowman;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.item.CrossbowItem;

public class AshCrossbowmanModel extends HumanoidModel<AshCrossbowman> {
    public AshCrossbowmanModel(ModelPart root) {
        super(root);
    }

    @Override
    public void prepareMobModel(AshCrossbowman entity, float limbSwing, float limbSwingAmount, float partialTick) {
        this.rightArmPose = ArmPose.EMPTY;
        this.leftArmPose = ArmPose.EMPTY;
        if (entity.isChargingCrossbow()) {
            this.rightArmPose = ArmPose.CROSSBOW_CHARGE;
        } else if (entity.isHolding(stack -> stack.getItem() instanceof CrossbowItem)) {
            this.rightArmPose = ArmPose.CROSSBOW_HOLD;
        }
        super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
    }
}
