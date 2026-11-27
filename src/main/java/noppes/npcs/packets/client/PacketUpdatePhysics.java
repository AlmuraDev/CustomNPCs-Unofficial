package noppes.npcs.packets.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import noppes.npcs.CustomNpcs;
import noppes.npcs.controllers.PhysicsHelper;
import noppes.npcs.shared.common.PacketBasic;
import noppes.npcs.shared.common.util.LogWriter;

public class PacketUpdatePhysics extends PacketBasic {

   protected static int channelId;

   private final EntitySpawnData pkt;
   private final int id;

   public PacketUpdatePhysics(Entity entity) {
      id = entity.getId();
      pkt = EntitySpawnData.of(entity);
   }

   public PacketUpdatePhysics(int idIn, EntitySpawnData pktIn) {
      id = idIn;
      pkt = pktIn;
   }

   public static void encode(PacketUpdatePhysics msg, FriendlyByteBuf buf) {
      buf.writeInt(msg.id);
      msg.pkt.write(buf);
   }

   public static PacketUpdatePhysics decode(FriendlyByteBuf buf) {
      return new PacketUpdatePhysics(buf.readInt(), EntitySpawnData.read(buf));
   }

   @Override
   public int getChannelId() { return channelId; }

   protected void handle() { new Client().run(); }

   /** Client-only handling, in its own class so a dedicated server never loads or verifies it (1.20 stripped it with @OnlyIn). */
   private final class Client {
       void run() {
          CustomNpcs.debugData.start("Packets");
          ClientLevel w = Minecraft.getInstance().level;
          if (w != null) {
             Entity entity = w.getEntity(id);
             if (entity == null) {
                Entity spawned = pkt.create(w);
                if (spawned != null) { w.addEntity(spawned); }
             }
             if (PhysicsHelper.Enabled) { PhysicsHelper.resetEntityPhysics(w, id); }
          }
          CustomNpcs.debugData.end("Packets");
       }
   }

}
