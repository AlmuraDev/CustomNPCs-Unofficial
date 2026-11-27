package noppes.npcs.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import noppes.npcs.client.renderer.RenderCustomNpc;
import noppes.npcs.entity.EntityCustomNpc;

import javax.annotation.Nonnull;

public class LayerGlow<T extends EntityCustomNpc, M extends net.minecraft.client.model.HumanoidModel<net.minecraft.client.renderer.entity.state.AvatarRenderState>> extends NpcLayer<T, M> {

   public LayerGlow(RenderCustomNpc<T, M> npcRenderer) {
      super(npcRenderer);
   }

   public void render(@Nonnull PoseStack matrixStackIn, @Nonnull noppes.npcs.client.util.NopBufferSource typeBuffer, int packedLightIn, T npc, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
      if (!npc.display.getOverlayTexture().isEmpty()) {
         if (npc.textureGlowLocation == null) {
            npc.textureGlowLocation = Identifier.parse(npc.display.getOverlayTexture());
         }
         VertexConsumer iVertexBuilder;
         if (npc.display.isOverlayGlowing()) {
            iVertexBuilder = typeBuffer.getBuffer(RenderTypes.entityTranslucentEmissive(npc.textureGlowLocation));
         } else {
            iVertexBuilder = typeBuffer.getBuffer(RenderTypes.entityTranslucent(npc.textureGlowLocation));
         }
         getParentModel().renderToBuffer(matrixStackIn, iVertexBuilder, packedLightIn, getOverlayCoords(0.0F), -1);
      }
   }
}
