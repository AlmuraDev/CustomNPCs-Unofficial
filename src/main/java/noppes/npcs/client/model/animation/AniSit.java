package noppes.npcs.client.model.animation;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class AniSit implements AnimationBase {

    public void animatePre(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, Entity entity, HumanoidModel<?> model, int animationStart) {
        if (AnimationHandler.state != null) { AnimationHandler.state.isPassenger = true; }
    }

    public void animatePost(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, Entity entity, HumanoidModel<?> model, int animationStart) {
        // 26.3 render states are per frame: nothing to undo
    }

}
