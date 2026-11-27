package noppes.npcs.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import noppes.npcs.client.model.ModelNpcSlime;
import noppes.npcs.entity.EntityNpcSlime;
import org.jetbrains.annotations.NotNull;

public class LayerSlimeNpc<T extends EntityNpcSlime, M extends net.minecraft.client.model.EntityModel<net.minecraft.client.renderer.entity.state.AvatarRenderState>> extends NpcLayer<T, M> {

   public final LivingEntityRenderer<T, net.minecraft.client.renderer.entity.state.AvatarRenderState, M> renderer;
   public final ModelNpcSlime<T> slimeModel = new ModelNpcSlime<>(0);

   public LayerSlimeNpc(LivingEntityRenderer<T, net.minecraft.client.renderer.entity.state.AvatarRenderState, M> renderer) {
      super(renderer);
      this.renderer = renderer;
   }

   public void render(@NotNull PoseStack matrixStackIn, @NotNull noppes.npcs.client.util.NopBufferSource bufferIn, int packedLightIn, T living, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
      if (!living.isInvisible()) {
         this.slimeModel.prepareMobModel(living, limbSwing, limbSwingAmount, partialTicks);
         this.slimeModel.setupAnim(living, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
         VertexConsumer iVertexBuilder = bufferIn.getBuffer(RenderTypes.entityTranslucent(this.getTextureLocation(living)));
         this.slimeModel.renderToBuffer(matrixStackIn, iVertexBuilder, packedLightIn, getOverlayCoords(0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
      }

   }
}
