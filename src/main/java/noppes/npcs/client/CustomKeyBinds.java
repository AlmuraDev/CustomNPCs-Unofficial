package noppes.npcs.client;

import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import noppes.npcs.CustomNpcs;
import noppes.npcs.api.handler.data.IKeySetting;
import noppes.npcs.controllers.KeyController;
import noppes.npcs.controllers.data.KeyConfig;

@EventBusSubscriber(
   modid = CustomNpcs.MODID,
   value = {Dist.CLIENT}
)
public class CustomKeyBinds {

   /** "Custom NPCs" in Controls (key.category.customnpcs.main). */
   public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(net.minecraft.resources.Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "main"));

   @SubscribeEvent
   @SuppressWarnings("all")
   public static void registerKeys(RegisterKeyMappingsEvent event) {
      CustomNpcs.debugData.start("Mod");
      // 26.3: the mod's own category in Controls, and lang keys as names (1.20 put raw names under Gameplay)
      event.registerCategory(CATEGORY);
      ClientProxy.QuestLog = new KeyMapping("key.quest.log", com.mojang.blaze3d.platform.InputConstants.KEY_L, CATEGORY);
      if (CustomNpcs.SceneButtonsEnabled) {
         ClientProxy.Scene1 = new KeyMapping("key.scene.s.e.0", com.mojang.blaze3d.platform.InputConstants.KEY_NUMPAD1, CATEGORY);
         ClientProxy.Scene2 = new KeyMapping("key.scene.s.e.1", com.mojang.blaze3d.platform.InputConstants.KEY_NUMPAD2, CATEGORY);
         ClientProxy.Scene3 = new KeyMapping("key.scene.s.e.2", com.mojang.blaze3d.platform.InputConstants.KEY_NUMPAD3, CATEGORY);
         ClientProxy.SceneReset = new KeyMapping("key.scene.reset", com.mojang.blaze3d.platform.InputConstants.KEY_NUMPAD0, CATEGORY);
         event.register(ClientProxy.Scene1);
         event.register(ClientProxy.Scene2);
         event.register(ClientProxy.Scene3);
         event.register(ClientProxy.SceneReset);
      }
      event.register(ClientProxy.QuestLog);
      for (IKeySetting ks : KeyController.getInstance().getKeySettings()) {
         event.register((KeyMapping) ((KeyConfig) ks).getMCKeyBinding());
      }
      CustomNpcs.debugData.end("Mod");
   }
}
