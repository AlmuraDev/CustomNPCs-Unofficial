package noppes.npcs.shared.client.gui.components;



import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import noppes.npcs.shared.client.gui.GuiBasic;
import noppes.npcs.shared.client.gui.listeners.IGuiInterface;

import javax.annotation.Nonnull;

public class GuiMenuTopIconButton extends GuiMenuTopButton {

   private static final Identifier resource = Identifier.parse("textures/gui/container/creative_inventory/tabs.png");
   protected final ItemStack item;

   public GuiMenuTopIconButton(IGuiInterface gui, int id, Object label, int x, int y, @Nonnull ItemStack itemIn) {
      super(gui, id, label, x, y);
      item = itemIn.isEmpty() ? new ItemStack(Blocks.DIRT) : itemIn;
      setSize(28, 28);
   }

   @Override
   public void renderWidget(@Nonnull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
      if (visible) {
         drawButton(graphics, mouseX, mouseY, partialTicks);
         if (isHovered) {
            if (listener != null && !hoverText.isEmpty()) { listener.setHoverText(hoverText); }
            // 26.3 layers GUI elements by drawing order, not z: a deferred tooltip draws after everything, above the other tabs
            else { graphics.setTooltipForNextFrame(Minecraft.getInstance().font, getMessage(), mouseX, mouseY); }
         }
      }
   }

   
   protected void drawButton(@Nonnull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
      if (visible) {
         isHovered = mouseX >= getX() && mouseY >= getY() && mouseX < getX() + getWidth() && mouseY < getY() + height;
         // 26.3: GUI pipelines set this state: RenderSystem.setShader(GameRenderer::getPositionTexShader);
         noppes.npcs.client.util.GuiDraw.setColor(1.0F, 1.0F, 1.0F, alpha);
         noppes.npcs.client.util.GuiDraw.bindTexture( resource);
         noppes.npcs.client.util.GuiPose.of(graphics).pushPose();
         // 26.3 split 1.20's creative tabs sheet into GUI sprites (26 wide; 1.20 drew 28 of the sheet)
         graphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace(active
                 ? "container/creative_inventory/tab_top_selected_1" : "container/creative_inventory/tab_top_unselected_1"),
                 26, 32, 0, 0, getX() + 1, getY() + (active ? 2 : 0), 26, 28);
         GuiBasic.renderStackInGUI(graphics, item, getX() + 6, getY() + 10, 100.0f, 1.0f, null);
         noppes.npcs.client.util.GuiDraw.setColor(1.0F, 1.0F, 1.0F, 1.0F);
         noppes.npcs.client.util.GuiPose.of(graphics).popPose();
      }
   }


}
