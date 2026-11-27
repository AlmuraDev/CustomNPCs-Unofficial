package noppes.npcs.mixin.client.model.geom;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import noppes.npcs.client.ClientProxy;
import noppes.npcs.client.parts.ModelPartConfig;
import noppes.npcs.constants.EnumParts;
import noppes.npcs.mixin.client.renderer.entity.layers.IHumanoidArmorLayerMixin;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ModelPart.class, priority = 498)
public class ModelPartMixin {

   @Unique
   public ModelPartConfig cnpcs$config;

   @Inject(
           at = {@At("HEAD")},
           method = {"translateAndRotate"}
   )
   private void translateAndRotatePre(PoseStack mStack, CallbackInfo callbackInfo) {
      cnpcs$config = cnpcs$getConfig();
      if (cnpcs$config != null) {
         mStack.translate(cnpcs$config.transX, cnpcs$config.transY, cnpcs$config.transZ);
      }
   }

   @Inject(
           at = {@At("TAIL")},
           method = {"translateAndRotate"}
   )
   private void translateAndRotatePost(PoseStack mStack, CallbackInfo callbackInfo) {
      cnpcs$config = cnpcs$getConfig();
      if (cnpcs$config != null) {
         mStack.scale(cnpcs$config.scaleX, cnpcs$config.scaleY, cnpcs$config.scaleZ);
      }
   }

   @Unique
   private ModelPartConfig cnpcs$getConfig() {
      if (ClientProxy.data == null || ClientProxy.playerModel == null) {
         return null;
      }
      // 26.3 overlays (hat, jacket, sleeves, pants) are children of their base part and take its scale with it
      ArmorModelSet<?> armor = ClientProxy.armorLayer instanceof IHumanoidArmorLayerMixin layer ? layer.getModelSet() : null;
      ModelPart model = (ModelPart) (Object) this;
      if (cnpcs$is(model, ClientProxy.playerModel.body, armor, m -> m.body)) { return ClientProxy.data.getPartConfig(EnumParts.BODY); }
      if (cnpcs$is(model, ClientProxy.playerModel.head, armor, m -> m.head)) { return ClientProxy.data.getPartConfig(EnumParts.HEAD); }
      if (cnpcs$is(model, ClientProxy.playerModel.leftLeg, armor, m -> m.leftLeg)) { return ClientProxy.data.getPartConfig(EnumParts.LEG_LEFT); }
      if (cnpcs$is(model, ClientProxy.playerModel.rightLeg, armor, m -> m.rightLeg)) { return ClientProxy.data.getPartConfig(EnumParts.LEG_RIGHT); }
      if (cnpcs$is(model, ClientProxy.playerModel.leftArm, armor, m -> m.leftArm)) { return ClientProxy.data.getPartConfig(EnumParts.ARM_LEFT); }
      if (cnpcs$is(model, ClientProxy.playerModel.rightArm, armor, m -> m.rightArm)) { return ClientProxy.data.getPartConfig(EnumParts.ARM_RIGHT); }
      return null;
   }

   /** The part is the player model's part or that part of an armor slot's model. */
   @Unique
   private static boolean cnpcs$is(ModelPart model, ModelPart playerPart, ArmorModelSet<?> armor, java.util.function.Function<HumanoidModel<?>, ModelPart> part) {
      if (model == playerPart) { return true; }
      if (armor == null) { return false; }
      for (Object slotModel : new Object[] { armor.head(), armor.chest(), armor.legs(), armor.feet() }) {
         if (slotModel instanceof HumanoidModel<?> humanoid && part.apply(humanoid) == model) { return true; }
      }
      return false;
   }

}
