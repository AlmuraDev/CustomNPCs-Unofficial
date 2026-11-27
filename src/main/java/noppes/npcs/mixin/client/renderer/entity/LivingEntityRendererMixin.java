package noppes.npcs.mixin.client.renderer.entity;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import noppes.npcs.client.renderer.RenderCustomNpc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * An NPC shown as another entity is drawn by that entity's renderer. 1.20 drew it with the NPC's skin (choosing a
 * model sets the skin to the entity's texture, which the user can then change), so while such an NPC is submitted the
 * NPC's skin replaces the renderer's own texture.
 */
@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {

   @SuppressWarnings({"rawtypes", "unchecked"})
   @Redirect(method = "getRenderType", at = @At(value = "INVOKE",
           target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getTextureLocation(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)Lnet/minecraft/resources/Identifier;"))
   private Identifier cnpcNpcSkin(LivingEntityRenderer renderer, LivingEntityRenderState state) {
      Identifier skin = RenderCustomNpc.displaySkin;
      return skin != null && state == RenderCustomNpc.displaySkinState ? skin : renderer.getTextureLocation(state);
   }

}
