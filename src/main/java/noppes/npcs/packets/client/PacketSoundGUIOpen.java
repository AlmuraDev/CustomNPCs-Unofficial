package noppes.npcs.packets.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.api.distmarker.Dist;
import noppes.npcs.CustomNpcs;
import noppes.npcs.client.gui.select.SubGuiSoundSelection;
import noppes.npcs.shared.common.PacketBasic;
import noppes.npcs.shared.common.util.LogWriter;

public class PacketSoundGUIOpen extends PacketBasic {

   protected static int channelId;

   public static void encode(PacketSoundGUIOpen ignoredMsg, FriendlyByteBuf ignoredBuf) { }

   public static PacketSoundGUIOpen decode(FriendlyByteBuf ignoredBuf) { return new PacketSoundGUIOpen(); }

   @Override
   public int getChannelId() { return channelId; }

   protected void handle() { new Client().run(); }

   /** Client-only handling, in its own class so a dedicated server never loads or verifies it (1.20 stripped it with @OnlyIn). */
   private final class Client {
       void run() {
          CustomNpcs.debugData.start("Packets");
          try { Minecraft.getInstance().gui.setScreen(new SubGuiSoundSelection(Minecraft.getInstance().gui.screen(), 0, null, "")); }
          catch (Exception e) { LogWriter.error(e); }
          CustomNpcs.debugData.end("Packets");
       }
   }

}
