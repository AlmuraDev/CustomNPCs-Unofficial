package noppes.npcs.client.gui.player.tabs;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.CustomNpcs;

import javax.annotation.Nonnull;

public abstract class AbstractTab extends AbstractButton {

   protected static final Identifier texture = Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "textures/gui/tabs.png");
   protected final ItemStack renderStack;
   protected final int id;

   protected Screen screen;
   protected int guiLeft = 0;
   protected int guiTop = 0;

   // New from Unofficial (GoodBird)
   protected @Nonnull Minecraft minecraft;

   public AbstractTab(int idIn, int posX, int posY, @Nonnull ItemStack renderStackIn, @Nonnull Component hoverText) {
      super(posX, posY, 28, 32, hoverText);
      renderStack = renderStackIn;
      id = idIn;

      minecraft = Minecraft.getInstance();
   }

   public AbstractTab init(Screen screenIn) {
      int guiLeft = screenIn.width / 2;
      int guiTop = screenIn.height / 2;
      if (screenIn instanceof InventoryScreen) {
         guiLeft -= 88;
         guiTop -= 82;
      }
      setX(guiLeft + id * 28);
      setY(guiTop - 29);
      screen = screenIn;
      return this;
   }

   @Override
   protected void extractContents(@Nonnull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
      isHovered = mouseX >= getX() && mouseY >= getY() && mouseX < getX() + width && mouseY < getY() + height;
      active = false;
      if (visible) {
         int x = getX();
         if (screen instanceof InventoryScreen inv) {
            if (inv.recipeBookComponent.isVisible()) { x += 77; }
            active = id == 0;
         }
         else { active = id != 0; }
         noppes.npcs.client.util.GuiDraw.setColor(1.0f, 1.0f, 1.0f, 1.0f);
         int yTexPos = isFocused() ? 32 : 2;
         int ySize = isFocused() ? 32 : 29;
         int xOffset = active ? 0 : 28;
         noppes.npcs.client.util.GuiDraw.bindTexture( texture);
         noppes.npcs.client.util.GuiDraw.blit(graphics, texture, x, getY(), xOffset, yTexPos, 28, ySize);
         noppes.npcs.client.util.GuiPose.of(graphics).pushPose();
         noppes.npcs.client.util.GuiPose.of(graphics).translate(0.0F, 0.0F, 30.0F);
         graphics.item(renderStack, x + 6, getY() + 8);
         graphics.itemDecorations(minecraft.font, renderStack, x + 6, getY() + 8, null);
         noppes.npcs.client.util.GuiPose.of(graphics).popPose();
         Component message = getMessage();
         if (isHovered && !message.getString().isEmpty()) {
            // 26.3 layers GUI elements by drawing order, not z: a deferred tooltip draws after everything, above the other tabs
            graphics.setTooltipForNextFrame(minecraft.font, message, mouseX, mouseY);
         }
      }
   }

   @Override
   public boolean isFocused() { return active || super.isFocused() || isHovered; }

   @Override
   public void onClick(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) { onTabClicked(); }

   @Override
   public void onPress(net.minecraft.client.input.InputWithModifiers input) { }


   public abstract void onTabClicked();

}
