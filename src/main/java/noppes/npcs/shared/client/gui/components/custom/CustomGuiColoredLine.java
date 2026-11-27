package noppes.npcs.shared.client.gui.components.custom;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.network.chat.Component;
import noppes.npcs.api.gui.ICustomGuiComponent;
import noppes.npcs.api.wrapper.gui.CustomGuiColoredLineWrapper;
import noppes.npcs.client.gui.custom.GuiCustom;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.listeners.custom.IComponentCustomGui;

import javax.annotation.Nonnull;

public class CustomGuiColoredLine extends GuiLabel implements IComponentCustomGui {

   public CustomGuiColoredLineWrapper component;

   public CustomGuiColoredLine(GuiCustom parent, CustomGuiColoredLineWrapper componentIn) {
      super(parent, componentIn.getId(), Component.empty(), componentIn.getPosX(), componentIn.getPosY());
      component = componentIn;
      init();
   }

   @Override
   public void init() {
      id = component.getId();
      setX(component.getPosX());
      setY(component.getPosY());
      setWidth(component.getXEnd() - component.getPosX());
      setHeight(component.getYEnd() - component.getPosY());
      enabled = true;
      visible = component.getVisible();
      hoverText.clear();
   }

   public void render(@Nonnull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
      if (!enabled || !visible) { return; }
      int color = component.getColor();
      int r = color >> 24 & 255;
      int g = color >> 16 & 255;
      int b = color >> 8 & 255;
      int a = color & 255;
      double dx = component.getXEnd() - getX();
      double dy = component.getYEnd() - getY();
      double length = Math.sqrt(dx * dx + dy * dy);
      double nx = -dy / length * component.getThickness() / 2.0D;
      double ny = dx / length * component.getThickness() / 2.0D;
      VertexConsumer builder = noppes.npcs.client.util.GuiDraw.guiQuads(graphics);
      builder.addVertex((float) (component.getXEnd() + nx), (float) (component.getYEnd() + ny), 0.0F).setColor(r, g, b, a);
      builder.addVertex((float) (component.getXEnd() - nx), (float) (component.getYEnd() - ny), 0.0F).setColor(r, g, b, a);
      builder.addVertex((float) (getX() - nx), (float) (getY() - ny), 0.0F).setColor(r, g, b, a);
      builder.addVertex((float) (getX() + nx), (float) (getY() + ny), 0.0F).setColor(r, g, b, a);
   }

   @Override
   public boolean mouseDragged(double mouseX, double mouseY, int mouseButton, double dx, double dy) {
      return true;
   }

   @Override
   public ICustomGuiComponent component() { return component; }

}
