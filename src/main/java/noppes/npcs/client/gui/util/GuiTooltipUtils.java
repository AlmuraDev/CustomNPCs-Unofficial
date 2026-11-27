package noppes.npcs.client.gui.util;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector2f;

import java.util.List;
import java.util.Optional;

/**
 * 1.20 drew tooltips on the spot (pushed forward in z). 26.3 draws them after the screen, on top, with no GUI pose,
 * so the mouse position is moved by the caller's GUI pose first (callers that translated the GUI still line up).
 */
public class GuiTooltipUtils {

   private static int[] at(GuiGraphicsExtractor graphics, int x, int y) {
      Vector2f v = graphics.pose().transformPosition(x, y, new Vector2f());
      return new int[] { Math.round(v.x), Math.round(v.y) };
   }

   public static void renderTooltip(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int mouseX, int mouseY) {
      int[] p = at(graphics, mouseX, mouseY);
      graphics.setTooltipForNextFrame(font, stack, p[0], p[1]);
   }

   public static void renderTooltip(GuiGraphicsExtractor graphics, Font font, List<Component> textComponents, Optional<TooltipComponent> tooltipComponent, ItemStack stack, int mouseX, int mouseY) {
      int[] p = at(graphics, mouseX, mouseY);
      graphics.setTooltipForNextFrame(font, textComponents, tooltipComponent, stack, p[0], p[1]);
   }

   public static void renderTooltip(GuiGraphicsExtractor graphics, Font font, List<Component> textComponents, Optional<TooltipComponent> tooltipComponent, int mouseX, int mouseY) {
      int[] p = at(graphics, mouseX, mouseY);
      graphics.setTooltipForNextFrame(font, textComponents, tooltipComponent, p[0], p[1]);
   }

   public static void renderTooltip(GuiGraphicsExtractor graphics, Font font, Component textComponent, int mouseX, int mouseY) {
      int[] p = at(graphics, mouseX, mouseY);
      graphics.setTooltipForNextFrame(font, textComponent, p[0], p[1]);
   }

   public static void renderComponentTooltip(GuiGraphicsExtractor graphics, Font font, List<Component> textComponents, int mouseX, int mouseY) {
      int[] p = at(graphics, mouseX, mouseY);
      graphics.setComponentTooltipForNextFrame(font, textComponents, p[0], p[1]);
   }

   public static void renderComponentTooltip(GuiGraphicsExtractor graphics, Font font, List<? extends FormattedText> tooltips, int mouseX, int mouseY, ItemStack stack) {
      int[] p = at(graphics, mouseX, mouseY);
      graphics.setComponentTooltipForNextFrame(font, tooltips, p[0], p[1], stack);
   }

   public static void renderTooltip(GuiGraphicsExtractor graphics, Font font, List<? extends FormattedCharSequence> textComponents, int mouseX, int mouseY) {
      int[] p = at(graphics, mouseX, mouseY);
      graphics.setTooltipForNextFrame(font, textComponents, p[0], p[1]);
   }

   public static void renderTooltip(GuiGraphicsExtractor graphics, Font font, List<FormattedCharSequence> components, ClientTooltipPositioner positioner, int mouseX, int mouseY) {
      int[] p = at(graphics, mouseX, mouseY);
      graphics.setTooltipForNextFrame(font, components, positioner, p[0], p[1], true);
   }

}
