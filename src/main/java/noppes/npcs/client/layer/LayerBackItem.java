package noppes.npcs.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.api.wrapper.ItemStackWrapper;
import noppes.npcs.entity.EntityNPCInterface;

public class LayerBackItem<T extends EntityNPCInterface, M extends net.minecraft.client.model.HumanoidModel<net.minecraft.client.renderer.entity.state.AvatarRenderState>> extends LayerInterface<T, M> {

   public LayerBackItem(LivingEntityRenderer<T, net.minecraft.client.renderer.entity.state.AvatarRenderState, M> render) {
      super(render);
   }

   public void render(PoseStack mStack, noppes.npcs.client.util.NopBufferSource typeBuffer, int M, float limbSwing, float limbSwingAmount, float partialTicks, float age, float netHeadYaw, float headPitch) {
      Minecraft minecraft = Minecraft.getInstance();
      ItemStack itemstack = ItemStackWrapper.MCItem(this.npc.inventory.getRightHand());
      if (!NoppesUtilServer.isItemStackNull(itemstack) && !this.npc.isAttacking()) {
         Item item = itemstack.getItem();
         if (!(item instanceof BlockItem)) {
            mStack.pushPose();
            this.base.body.translateAndRotate(mStack);
            mStack.translate(0.0F, 0.36F, 0.14F);
            mStack.rotate(Axis.XP.rotationDegrees(180.0F));
            if (itemstack.is(net.minecraft.tags.ItemTags.SWORDS)) {
               mStack.rotate(Axis.XN.rotationDegrees(180.0F));
            }

            // 1.20 scaled by the model's third person transform; 26.3 item models keep theirs internal (0.85 is the handheld one)
            mStack.scale(0.85F, 0.85F, 0.85F);
            noppes.npcs.client.util.WorldDraw.item(itemstack, ItemDisplayContext.NONE, M, getOverlayCoords(0.0F), mStack, this.npc.level(), 0);
            mStack.popPose();
         }
      }
   }

   public void rotate(PoseStack matrixStack, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
   }

}
