package noppes.npcs.shared.common;

import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public abstract class PacketBasic {

   public Player player;
   public IPayloadContext ctx;

   /** Client-bound packets: NeoForge runs payload handlers on the main thread. */
   public static void handle(PacketBasic msg, IPayloadContext ctx) {
      msg.ctx = ctx;
      msg.player = ctx.player();
      msg.handle();
   }

   public abstract int getChannelId();

   protected abstract void handle();

}
