package noppes.npcs.client.renderer;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.entity.EntityNPCInterface;
import org.jspecify.annotations.Nullable;

/**
 * Render state of a Custom NPC. 1.20's NPC renderers, models, layers and animations read the NPC itself while drawing;
 * 26.3 draws from render states, so this one carries the NPC (and the frame's partial tick) for that code. It is a
 * player-like state so the vanilla player model, armor, held item and head layers work on it.
 */
public class NpcRenderState extends AvatarRenderState {

   public @Nullable EntityNPCInterface npc;
   /** The NPC's skin. */
   public @Nullable Identifier texture;
   /** An NPC shown as another entity (model data "entity"): that entity, and its own render state. */
   public @Nullable LivingEntity displayEntity;
   public @Nullable EntityRenderState displayState;
   /** 1.20 renderColor: the NPC's tint, white when hurt or dying. */
   public int tint = -1;
   /** Not shown to this player (invisible NPCs). */
   public boolean hidden;

   /** 1.20 model setupAnim arguments, for the animation code. */
   public float limbSwing() { return walkAnimationPos; }

   public float limbSwingAmount() { return walkAnimationSpeed; }

   public float netHeadYaw() { return yRot; }

   public float headPitch() { return xRot; }

}
