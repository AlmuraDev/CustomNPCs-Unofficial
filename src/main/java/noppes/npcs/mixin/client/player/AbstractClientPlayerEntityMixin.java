package noppes.npcs.mixin.client.player;

import com.google.common.base.MoreObjects;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import noppes.npcs.client.controllers.ClientSkinController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractClientPlayer.class, priority = 498)
public abstract class AbstractClientPlayerEntityMixin extends Player {

   public AbstractClientPlayerEntityMixin(Level level, GameProfile gameProfile) {
      super(level, gameProfile);
   }

   @Inject(
      at = {@At("RETURN")},
      method = {"getSkin"},
      cancellable = true
   )
   public void getSkinLocation(CallbackInfoReturnable<net.minecraft.world.entity.player.PlayerSkin> cir) {
      Identifier custom = ClientSkinController.getSkinForPlayer(this.getDisplayName().getString());
      net.minecraft.world.entity.player.PlayerSkin skin = cir.getReturnValue();
      if (custom != null && skin != null) {
         cir.setReturnValue(net.minecraft.world.entity.player.PlayerSkin.insecure(noppes.npcs.client.SkinUtil.asset(custom), skin.cape(), skin.elytra(), skin.model()));
      }
   }

}
