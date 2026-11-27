package noppes.npcs.packets.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import noppes.npcs.CustomNpcs;
import noppes.npcs.shared.common.PacketBasic;
import noppes.npcs.shared.common.util.LogWriter;

public class PacketNpcVisibleTrue extends PacketBasic {

   protected static int channelId;
   private final EntitySpawnData pkt;
   private final int id;

   public PacketNpcVisibleTrue(Entity entity) {
      id = entity.getId();
      pkt = EntitySpawnData.of(entity);
   }

   public PacketNpcVisibleTrue(int idIn, EntitySpawnData pktIn) {
      id = idIn;
      pkt = pktIn;
   }

   public static void encode(PacketNpcVisibleTrue msg, FriendlyByteBuf buf) {
      buf.writeInt(msg.id);
      msg.pkt.write(buf);
   }

   public static PacketNpcVisibleTrue decode(FriendlyByteBuf buf) { return new PacketNpcVisibleTrue(buf.readInt(), EntitySpawnData.read(buf)); }

   @Override
   public int getChannelId() { return channelId; }

   protected void handle() { new Client().run(); }

   /** Client-only handling, in its own class so a dedicated server never loads or verifies it (1.20 stripped it with @OnlyIn). */
   private final class Client {
       void run() {
          CustomNpcs.debugData.start("Packets");
          ClientLevel level = Minecraft.getInstance().level;
          if (level != null) {
             Entity entity = level.getEntity(id);
             if (entity == null) {
                Entity spawned = pkt.create(level);
                if (spawned != null) { level.addEntity(spawned); }
             }
          }
          CustomNpcs.debugData.end("Packets");
       }
   }


}
