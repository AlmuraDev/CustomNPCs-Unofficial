package noppes.npcs.mixin.client.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import noppes.npcs.client.renderer.NpcRenderState;
import noppes.npcs.client.ClientProxy;
import noppes.npcs.client.model.animation.AnimationHandler;
import noppes.npcs.client.renderer.RenderCustomNpc;
import noppes.npcs.entity.EntityCustomNpc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = HumanoidModel.class, priority = 498)
public class BipedBodyMixin {

   /** 26.3 models animate from a render state; NPC states carry the NPC, so the 1.20 animation code still gets it. */
   @Inject(
      at = {@At("HEAD")},
      method = {"setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V"}
   )
   private void setupAnimPre(HumanoidRenderState state, CallbackInfo callbackInfo) {
      HumanoidModel<?> bipedModel = (HumanoidModel<?>) (Object) this;
      if (state instanceof NpcRenderState npcState && npcState.npc instanceof EntityCustomNpc playerEntity && bipedModel instanceof PlayerModel playerModel) {
         ClientProxy.data = playerEntity.modelData;
         ClientProxy.playerModel = playerModel;
         if (Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(playerEntity) instanceof RenderCustomNpc<?, ?> renderer) {
            ClientProxy.armorLayer = renderer.armorLayer;
         }
         if (playerEntity.currentAnimation == 4) { state.isCrouching = true; } // sneaking animation
         AnimationHandler.crouching = state.isCrouching;
         AnimationHandler.state = state;
         AnimationHandler.animateBipedPre(ClientProxy.data, bipedModel, playerEntity, state.walkAnimationPos, state.walkAnimationSpeed, state.ageInTicks, state.yRot, state.xRot);
      }
   }

   @Inject(
      at = {@At("TAIL")},
      method = {"setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V"}
   )
   private void setupAnimPost(HumanoidRenderState state, CallbackInfo callbackInfo) {
      HumanoidModel<?> bipedModel = (HumanoidModel<?>) (Object) this;
      if (state instanceof NpcRenderState npcState && npcState.npc instanceof EntityCustomNpc npc) {
         float ageInTicks = state.ageInTicks;
         // the model is shared by all NPCs and drawn later, so its per-NPC parts are set here, while it is posed
         RenderCustomNpc.hideParts(bipedModel, npc);
         AnimationHandler.animateBipedPost(npc.modelData, bipedModel, npc, state.walkAnimationPos, state.walkAnimationSpeed, ageInTicks, state.yRot, state.xRot);
         if (npc.advanced.animationType == 1) {
            if (npc.puppet.isActive()) {
               float pi = (float) Math.PI;
               float partialTicks = state.partialTick;
               if (!npc.puppet.head.disabled) {
                  bipedModel.hat.xRot = bipedModel.head.xRot = npc.puppet.getRotationX(npc.puppet.head, npc.puppet.head2, partialTicks) * pi;
                  bipedModel.hat.yRot = bipedModel.head.yRot = npc.puppet.getRotationY(npc.puppet.head, npc.puppet.head2, partialTicks) * pi;
                  bipedModel.hat.zRot = bipedModel.head.zRot = npc.puppet.getRotationZ(npc.puppet.head, npc.puppet.head2, partialTicks) * pi;
               }
               if (!npc.puppet.body.disabled) {
                  bipedModel.body.xRot = npc.puppet.getRotationX(npc.puppet.body, npc.puppet.body2, partialTicks) * pi;
                  bipedModel.body.yRot = npc.puppet.getRotationY(npc.puppet.body, npc.puppet.body2, partialTicks) * pi;
                  bipedModel.body.zRot = npc.puppet.getRotationZ(npc.puppet.body, npc.puppet.body2, partialTicks) * pi;
               }
               if (!npc.puppet.larm.disabled) {
                  bipedModel.leftArm.xRot = npc.puppet.getRotationX(npc.puppet.larm, npc.puppet.larm2, partialTicks) * pi;
                  bipedModel.leftArm.yRot = npc.puppet.getRotationY(npc.puppet.larm, npc.puppet.larm2, partialTicks) * pi;
                  bipedModel.leftArm.zRot = npc.puppet.getRotationZ(npc.puppet.larm, npc.puppet.larm2, partialTicks) * pi;
                  if (npc.display.getHasLivingAnimation()) {
                     bipedModel.leftArm.zRot -= Mth.cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
                     bipedModel.leftArm.xRot -= Mth.sin(ageInTicks * 0.067F) * 0.05F;
                  }
               }
               if (!npc.puppet.rarm.disabled) {
                  bipedModel.rightArm.xRot = npc.puppet.getRotationX(npc.puppet.rarm, npc.puppet.rarm2, partialTicks) * pi;
                  bipedModel.rightArm.yRot = npc.puppet.getRotationY(npc.puppet.rarm, npc.puppet.rarm2, partialTicks) * pi;
                  bipedModel.rightArm.zRot = npc.puppet.getRotationZ(npc.puppet.rarm, npc.puppet.rarm2, partialTicks) * pi;
                  if (npc.display.getHasLivingAnimation()) {
                     bipedModel.rightArm.zRot += Mth.cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
                     bipedModel.rightArm.xRot += Mth.sin(ageInTicks * 0.067F) * 0.05F;
                  }
               }
               if (!npc.puppet.rleg.disabled) {
                  bipedModel.rightLeg.xRot = npc.puppet.getRotationX(npc.puppet.rleg, npc.puppet.rleg2, partialTicks) * pi;
                  bipedModel.rightLeg.yRot = npc.puppet.getRotationY(npc.puppet.rleg, npc.puppet.rleg2, partialTicks) * pi;
                  bipedModel.rightLeg.zRot = npc.puppet.getRotationZ(npc.puppet.rleg, npc.puppet.rleg2, partialTicks) * pi;
               }
               if (!npc.puppet.lleg.disabled) {
                  bipedModel.leftLeg.xRot = npc.puppet.getRotationX(npc.puppet.lleg, npc.puppet.lleg2, partialTicks) * pi;
                  bipedModel.leftLeg.yRot = npc.puppet.getRotationY(npc.puppet.lleg, npc.puppet.lleg2, partialTicks) * pi;
                  bipedModel.leftLeg.zRot = npc.puppet.getRotationZ(npc.puppet.lleg, npc.puppet.lleg2, partialTicks) * pi;
               }
            }
         }
         AnimationHandler.resetOverlays(bipedModel);
      }
   }

}
