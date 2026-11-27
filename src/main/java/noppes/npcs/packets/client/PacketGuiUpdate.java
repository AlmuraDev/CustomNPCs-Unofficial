package noppes.npcs.packets.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.api.distmarker.Dist;
import noppes.npcs.CustomNpcs;
import noppes.npcs.shared.client.gui.listeners.IGuiInterface;
import noppes.npcs.shared.common.PacketBasic;

public class PacketGuiUpdate extends PacketBasic {

   protected static int channelId;

   public static void encode(PacketGuiUpdate ignoredMsg, FriendlyByteBuf ignoredBuf) { }

   public static PacketGuiUpdate decode(FriendlyByteBuf ignoredBuf) { return new PacketGuiUpdate(); }

   @Override
   public int getChannelId() { return channelId; }

   protected void handle() {
      CustomNpcs.debugData.start("Packets");
      Minecraft mc = Minecraft.getInstance();
      if (mc.gui.screen() instanceof IGuiInterface) { mc.gui.screen().init(mc.gui.screen().width, mc.gui.screen().height); }
      CustomNpcs.debugData.end("Packets");
   }

}
