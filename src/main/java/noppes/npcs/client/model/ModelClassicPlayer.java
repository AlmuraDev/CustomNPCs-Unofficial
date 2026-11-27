package noppes.npcs.client.model;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import noppes.npcs.client.renderer.NpcRenderState;
import noppes.npcs.entity.EntityNpcClassicPlayer;
import org.jetbrains.annotations.NotNull;

/** Classic player arm swing. 26.3 sleeves are children of the arms, so they follow without copying. */
public class ModelClassicPlayer<T extends EntityNpcClassicPlayer> extends PlayerModel {

   public ModelClassicPlayer(ModelPart model, float ignoredScale) {
      super(model, false);
   }

   @Override
   public void setupAnim(@NotNull AvatarRenderState state) {
      super.setupAnim(state);
      float par1 = state.walkAnimationPos;
      float limbSwingAmount = state.walkAnimationSpeed;
      float j = 2.0F;
      if (state instanceof NpcRenderState npcState && npcState.npc != null && npcState.npc.isSprinting()) {
         j = 1.0F;
      }
      rightArm.xRot += Mth.cos(par1 * 0.6662F + 3.1415927F) * j * limbSwingAmount;
      leftArm.xRot += Mth.cos(par1 * 0.6662F) * j * limbSwingAmount;
      leftArm.zRot += (Mth.cos(par1 * 0.2812F) - 1.0F) * limbSwingAmount;
      rightArm.zRot += (Mth.cos(par1 * 0.2312F) + 1.0F) * limbSwingAmount;
   }

}
