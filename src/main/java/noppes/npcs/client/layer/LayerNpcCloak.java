package noppes.npcs.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import noppes.npcs.entity.EntityNPCInterface;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class LayerNpcCloak<T extends EntityNPCInterface, M extends net.minecraft.client.model.HumanoidModel<net.minecraft.client.renderer.entity.state.AvatarRenderState>> extends LayerInterface<T, M> {

   public LayerNpcCloak(LivingEntityRenderer<T, net.minecraft.client.renderer.entity.state.AvatarRenderState, M> render) {
      super(render);
   }

   private static net.minecraft.client.model.geom.ModelPart cloak;

   /** 1.20 PlayerModel's cloak part (26.3 players have a separate cape model). */
   private static net.minecraft.client.model.geom.ModelPart cloak() {
      if (cloak == null) {
         net.minecraft.client.model.geom.builders.MeshDefinition mesh = new net.minecraft.client.model.geom.builders.MeshDefinition();
         mesh.getRoot().addOrReplaceChild("cloak", net.minecraft.client.model.geom.builders.CubeListBuilder.create().texOffs(0, 0)
                 .addBox(-5.0F, 0.0F, -1.0F, 10.0F, 16.0F, 1.0F, net.minecraft.client.model.geom.builders.CubeDeformation.NONE, 1.0F, 0.5F),
                 net.minecraft.client.model.geom.PartPose.ZERO);
         cloak = net.minecraft.client.model.geom.builders.LayerDefinition.create(mesh, 64, 64).bakeRoot().getChild("cloak");
      }
      return cloak;
   }

   public void render(PoseStack mStack, noppes.npcs.client.util.NopBufferSource typeBuffer, int lightMapUV, float limbSwing, float limbSwingAmount, float partialTicks, float age, float netHeadYaw, float headPitch) {
      if (npc.textureCloakLocation == null) {
         if (npc.display.getCapeTexture() == null || npc.display.getCapeTexture().isEmpty() || !(base instanceof PlayerModel)) { return; }
         npc.textureCloakLocation = Identifier.tryParse(npc.display.getCapeTexture());
      }
      ItemStack chestStack = npc.getItemBySlot(EquipmentSlot.CHEST);
      if (!chestStack.is(Items.ELYTRA)) {
         mStack.pushPose();
         mStack.translate(0.0D, 0.0D, 0.125D);
         double d0 = Mth.lerp(partialTicks, npc.prevChasingPosX, npc.chasingPosX) - Mth.lerp(partialTicks, npc.xo, npc.getX());
         double d1 = Mth.lerp(partialTicks, npc.prevChasingPosY, npc.chasingPosY) - Mth.lerp(partialTicks, npc.yo, npc.getY());
         double d2 = Mth.lerp(partialTicks, npc.prevChasingPosZ, npc.chasingPosZ) - Mth.lerp(partialTicks, npc.zo, npc.getZ());
         float f = npc.yBodyRotO + (npc.yBodyRot - npc.yBodyRotO);
         double d3 = Mth.sin(f * 0.017453292F);
         double d4 = -Mth.cos(f * 0.017453292F);
         float f1 = (float)d1 * 10.0F;
         f1 = Mth.clamp(f1, -6.0F, 32.0F);
         float f2 = (float)(d0 * d3 + d2 * d4) * 100.0F;
         f2 = Mth.clamp(f2, 0.0F, 150.0F);
         float f3 = (float)(d0 * d4 - d2 * d3) * 100.0F;
         f3 = Mth.clamp(f3, -20.0F, 20.0F);
         if (f2 < 0.0F) { f2 = 0.0F; }

         f1 += Mth.sin(npc.moveDist * 6.0F) * 32.0F * partialTicks; // 26.3 entities keep only the moved distance
         if (npc.isCrouching()) { f1 += 25.0F; }

         mStack.rotate(Axis.XP.rotationDegrees(6.0F + f2 / 2.0F + f1));
         mStack.rotate(Axis.ZP.rotationDegrees(f3 / 2.0F));
         mStack.rotate(Axis.YP.rotationDegrees(180.0F - f3 / 2.0F));
         cloak().render(mStack, typeBuffer.getBuffer(RenderTypes.entityTranslucent(npc.textureCloakLocation)), lightMapUV, OverlayTexture.NO_OVERLAY);
         mStack.popPose();
      }
   }

   public void rotate(PoseStack matrixStack, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
   }
}
