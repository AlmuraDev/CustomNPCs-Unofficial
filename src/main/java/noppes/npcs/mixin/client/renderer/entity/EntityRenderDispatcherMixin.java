package noppes.npcs.mixin.client.renderer.entity;

import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.EntityType;
import noppes.npcs.client.renderer.NpcRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

/**
 * 26.3 hands every {@code AvatarRenderState} to the vanilla player renderer, whatever its entity type. Player-shaped
 * NPCs use an AvatarRenderState subclass ({@link NpcRenderState}), so without this they were drawn as plain players:
 * no entity models, parts, layers or names. Send NPC states to the renderer registered for their entity type.
 */
@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {

   @Shadow private Map<EntityType<?>, EntityRenderer<?, ?>> renderers;

   @Inject(method = "getRenderer(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;)Lnet/minecraft/client/renderer/entity/EntityRenderer;",
           at = @At("HEAD"), cancellable = true)
   private void cnpcNpcRenderer(EntityRenderState state, CallbackInfoReturnable<EntityRenderer<?, ?>> cir) {
      if (state instanceof NpcRenderState) {
         EntityRenderer<?, ?> renderer = renderers.get(state.entityType);
         if (renderer != null) { cir.setReturnValue(renderer); }
      }
   }

}
