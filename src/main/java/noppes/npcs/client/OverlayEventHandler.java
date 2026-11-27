package noppes.npcs.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Post;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import noppes.npcs.CustomNpcs;
import noppes.npcs.client.controllers.OverlayController;
import noppes.npcs.client.overlay.Overlay;

@EventBusSubscriber(
   value = {Dist.CLIENT},
   modid = CustomNpcs.MODID
)
public class OverlayEventHandler {

   @SubscribeEvent
   public static void onRenderOverlay(Post event) {
      CustomNpcs.debugData.start("Mod");
      if (VanillaGuiLayers.CAMERA_OVERLAYS.equals(event.getName())) { // 1.20 drew after the frostbite overlay, now one of the camera overlays
         // 26.3: GUI pipelines set this state: RenderSystem.enableBlend();
         // 26.3: GUI pipelines set this state: RenderSystem.blendFuncSeparate(770, 771, 1, 0);
         noppes.npcs.client.util.GuiDraw.setColor(1.0F, 1.0F, 1.0F, 1.0F);
         for (Overlay overlay : OverlayController.getInstance().getOverlays()) { overlay.render(event.getGuiGraphics()); }
         // 26.3: GUI pipelines set this state: RenderSystem.disableBlend();
      }
      CustomNpcs.debugData.end("Mod");
   }

}
