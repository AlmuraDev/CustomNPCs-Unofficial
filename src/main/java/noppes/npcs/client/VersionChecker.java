package noppes.npcs.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent.Action;
import noppes.npcs.CustomNpcs;

public class VersionChecker extends Thread {

   public VersionChecker() {
      super("CustomNpcs VersionChecker");
      setDaemon(true);
   }


   public void run() {
      MutableComponent messageVersion = Component.translatable("cnpcs.version");
      MutableComponent linkVersion = Component.translatable("click.here");
      linkVersion.setStyle(linkVersion.getStyle().withClickEvent(new ClickEvent.OpenUrl(java.net.URI.create("http://www.kodevelopment.nl/minecraft/" + CustomNpcs.MODID + "/"))));

      MutableComponent messageScripters = Component.translatable("cnpcs.scripters");
      MutableComponent linkScripters = Component.translatable(((char) 167) + "9" + ((char) 167) + "nDiscord");
      linkScripters.setStyle(linkScripters.getStyle().withClickEvent(new ClickEvent.OpenUrl(java.net.URI.create("https://discord.gg/rgczwNV"))));

      // waits for a player without spinning, and as a daemon thread never keeps the game from exiting
      while (true) {
         try { Thread.sleep(1000L); }
         catch (InterruptedException e) { return; }
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null) {
            mc.execute(() -> {
               if (mc.player == null) { return; }
               mc.player.sendSystemMessage(messageVersion.append(linkVersion));
               mc.player.sendSystemMessage(messageScripters.append(linkScripters));
            });
            return;
         }
      }
   }

}
