package noppes.npcs.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;

import javax.annotation.Nonnull;
import java.awt.*;

public class GuiAchievement implements Toast {

   protected final String title;
   protected final String subtitle;
   protected final int type;
   protected long firstDrawTime;
   protected boolean newDisplay;

   public GuiAchievement(Component titleIn, Component subtitleComponent, int typeIn) {
      super();
      title = titleIn.getString();
      subtitle = subtitleComponent == null ? null : subtitleComponent.getString();
      type = typeIn;
   }

   /** 1.20 cut toasts.png in rows by type; 26.3 has a sprite per row. */
   private static final net.minecraft.resources.Identifier[] SPRITES = {
           net.minecraft.resources.Identifier.withDefaultNamespace("toast/advancement"),
           net.minecraft.resources.Identifier.withDefaultNamespace("toast/recipe"),
           net.minecraft.resources.Identifier.withDefaultNamespace("toast/system"),
           net.minecraft.resources.Identifier.withDefaultNamespace("toast/tutorial")
   };

   protected Visibility visibility = Visibility.SHOW;

   @Override
   public @Nonnull Visibility getWantedVisibility() { return visibility; }

   @Override
   public void update(@Nonnull net.minecraft.client.gui.components.toasts.ToastManager manager, long fullyVisibleForMs) {
      visibility = fullyVisibleForMs < 5000L ? Visibility.SHOW : Visibility.HIDE;
   }

   @Override
   public void extractRenderState(@Nonnull GuiGraphicsExtractor graphics, @Nonnull net.minecraft.client.gui.Font font, long fullyVisibleForMs) {
      graphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, SPRITES[Math.max(0, Math.min(SPRITES.length - 1, type))], 0, 0, width(), height());
      int color1 = new Color(0xFFFFFF00).getRGB();
      int color2 = new Color(0xFFFFFFFF).getRGB();
      if (type == 1 || type == 3) {
         color1 = new Color(0xFF500050).getRGB();
         color2 = new Color(0xFF000000).getRGB();
      }
      graphics.text(font, title, 18, 7, color1, false);
      if (subtitle != null) { graphics.text(font, subtitle, 18, 18, color2, false); }
   }

}
