package noppes.npcs.client.gui.player;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import noppes.npcs.client.CustomNpcResourceListener;
import noppes.npcs.client.gui.util.GuiContainerNPCInterface;
import noppes.npcs.containers.ContainerCarpentryBench;

import javax.annotation.Nonnull;

// net.minecraft.client.gui.screens.inventory.CraftingScreen without the recipe book: 26.3 recipe books are
// server-driven and only cover vanilla crafting menus
public class GuiNpcCarpentryBench extends GuiContainerNPCInterface<ContainerCarpentryBench> {

   public GuiNpcCarpentryBench(ContainerCarpentryBench container, Inventory inv, Component titleIn) {
      super(null, container, inv, titleIn);
      setBackground("carpentry.png");
      imageHeight = 180;
      titleLabelX = 7;
   }

   @Override
   public void init() {
      super.init();
      leftPos = guiLeft;
      topPos = guiTop;
   }

   @Override
   protected void renderLabels(@Nonnull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
      graphics.text(font, Component.translatable("block.customnpcs.npccarpentybench").append(":"),
              titleLabelX, titleLabelY - 2, CustomNpcResourceListener.DefaultTextColor, false);
      graphics.text(font, Component.translatable("container.inventory").append(":"),
              titleLabelX, titleLabelY + 82, CustomNpcResourceListener.DefaultTextColor, false);
   }

}
