package noppes.npcs.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import noppes.npcs.client.renderer.NpcRenderState;
import noppes.npcs.client.util.NopBufferSource;
import noppes.npcs.entity.EntityNPCInterface;
import org.jspecify.annotations.Nullable;

/**
 * An NPC layer with 1.20's {@code render(poseStack, buffers, light, npc, limbSwing, ...)}: 26.3 submits layers with a
 * render state, so this takes the NPC from the {@link NpcRenderState}, records what the 1.20 code draws and submits it.
 */
public abstract class NpcLayer<T extends EntityNPCInterface, M extends EntityModel<AvatarRenderState>> extends RenderLayer<AvatarRenderState, M> {

   /** The state being drawn (1.20 code read the texture, overlay and partial tick from the renderer). */
   protected @Nullable NpcRenderState currentState;

   protected NpcLayer(RenderLayerParent<AvatarRenderState, M> parent) { super(parent); }

   @Override
   @SuppressWarnings("unchecked")
   public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState renderState, float yRot, float xRot) {
      if (!(renderState instanceof NpcRenderState state) || state.npc == null) { return; }
      NopBufferSource buffers = new NopBufferSource();
      currentState = state;
      NopBufferSource previous = NopBufferSource.current;
      SubmitNodeCollector previousCollector = noppes.npcs.client.util.GuiPip.currentCollector;
      NopBufferSource.current = buffers;
      noppes.npcs.client.util.GuiPip.currentCollector = collector;
      try {
         render(poseStack, buffers, light, (T) state.npc, state.walkAnimationPos, state.walkAnimationSpeed, state.partialTick, state.ageInTicks, yRot, xRot);
      }
      finally {
         currentState = null;
         NopBufferSource.current = previous;
         noppes.npcs.client.util.GuiPip.currentCollector = previousCollector;
      }
      buffers.submit(collector);
   }

   public abstract void render(PoseStack poseStack, NopBufferSource buffers, int light, T npc, float limbSwing, float limbSwingAmount,
                               float partialTicks, float ageInTicks, float netHeadYaw, float headPitch);

   /** 1.20 RenderLayer.getTextureLocation(entity): the NPC's skin. */
   protected Identifier getTextureLocation(T npc) {
      return currentState != null && currentState.texture != null ? currentState.texture : DefaultPlayerSkin.getDefaultTexture();
   }

   /** 1.20 LivingEntityRenderer.getOverlayCoords(entity, whiteOverlay). */
   protected int getOverlayCoords(float whiteOverlayProgress) {
      return currentState == null ? net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY : LivingEntityRenderer.getOverlayCoords(currentState, whiteOverlayProgress);
   }

}
