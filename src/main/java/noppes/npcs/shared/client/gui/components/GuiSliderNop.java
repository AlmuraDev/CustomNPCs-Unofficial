package noppes.npcs.shared.client.gui.components;

import net.minecraft.resources.Identifier;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import noppes.npcs.CustomNpcs;
import noppes.npcs.api.constants.GuiComponentType;
import noppes.npcs.client.ClientProxy;
import noppes.npcs.mixin.client.IMouseHandlerMixin;
import noppes.npcs.shared.client.gui.listeners.IComponentGui;
import noppes.npcs.shared.client.gui.listeners.IGuiInterface;
import noppes.npcs.shared.client.gui.listeners.ISliderListener;
import noppes.npcs.shared.client.gui.util.EnumAlignText;
import noppes.npcs.util.Util;
import noppes.npcs.util.ValueUtil;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

public class GuiSliderNop extends AbstractWidget implements IComponentGui {

   public static final Identifier SLIDER_SPRITE = Identifier.withDefaultNamespace("widget/slider");
   public static final Identifier SLIDER_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("widget/slider_highlighted");
   public static final Identifier SLIDER_HANDLE_SPRITE = Identifier.withDefaultNamespace("widget/slider_handle");
   public static final Identifier SLIDER_HANDLE_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("widget/slider_handle_highlighted");

   protected final IGuiInterface listener;
   public int id;
   /** 0.0 ... 1.0 */
   protected float sliderValue;
   protected float startValue;

   // New from Unofficial (BetaZavr)
   protected List<Component> hoverText = new ArrayList<>();
   protected ClientProxy.FontContainer customFont = null;
   protected boolean showShadow = true;
   protected boolean enabled = true;
   public boolean isDrag = false;
   public boolean isVertical;

   public GuiSliderNop(IGuiInterface parent, int idIn, int x, int y, float sliderValueIn) {
      super(x, y, 150, 20, Component.empty());
      id = idIn;
      isVertical = height > width;
      sliderValue = ValueUtil.correctFloat(sliderValueIn, 0.0f, 1.0f);
      startValue = sliderValue;
      listener = parent;
      visible = true;
      if (listener instanceof ISliderListener gui) { gui.mouseDragged(this); }
      packedFGColor = CustomNpcs.MainColor.getRGB();
   }

   public GuiSliderNop setString(Object str) {
      setMessage(Component.translatable(str == null ? "" : str.toString()));
      return this;
   }

   @SuppressWarnings("unused")
   public float getStartValue() { return startValue; }

   public float getValue() { return sliderValue; }

   public void setValue(float value) {
      value = ValueUtil.correctFloat(value, 0.0f, 1.0f);
      if (value != sliderValue) { sliderValue = value; }
   }

   protected void setSliderValue(float value) {
      value = ValueUtil.correctFloat(value, 0.0f, 1.0f);
      if (value != sliderValue) {
         sliderValue = value;
         if (listener instanceof ISliderListener parent) { parent.mouseDragged(this); }
      }
   }

   @Override
   public void extractWidgetRenderState(@Nonnull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
      if (!visible) { return; }
      renderWidget(graphics, mouseX, mouseY, partialTicks);
      if (isHovered && !hoverText.isEmpty() && listener != null) { listener.setHoverText(hoverText); }
      if (!isHovered && isDrag && noppes.npcs.client.util.InputCompat.activeButton() != 0) { isDrag = false; }
   }

   @Override
   public int[] getCenter() { return new int[] { getX() + width / 2, getY() + height / 2}; }

   @Override
   public List<Component> getHoversText() { return hoverText; }

   @Override
   public int getId() { return id; }

   @Override
   public boolean isEnabled() { return active; }

   @Override
   public boolean isVisible() { return visible; }

   @Override
   public void moveTo(int addX, int addY) {
      setX(getX() + addX);
      setY(getY() + addY);
   }

      protected void renderWidget(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
      // 26.3: GUI pipelines set this state: RenderSystem.setShader(GameRenderer::getPositionTexShader);
      // background (26.3 slider sprite; 1.20 cut it from widgets.png)
      graphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, isHoveredOrFocused() ? SLIDER_HIGHLIGHTED_SPRITE : SLIDER_SPRITE,
              getX(), getY(), width, height, net.minecraft.util.ARGB.white(alpha));
      // scroll
      renderBg(graphics);
      GuiButtonNop.renderString(graphics, getMessage(), getX(), getY(), getX() + getWidth(), getY() + getHeight(),
              getFGColor() | Mth.ceil(alpha * 255.0F) << 24, showShadow, EnumAlignText.CENTER, false, customFont);
   }

   @Override
   public void onClick(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) { onClick(event.x(), event.y()); }

   @Override
   public void onRelease(net.minecraft.client.input.MouseButtonEvent event) { onRelease(event.x(), event.y()); }

   @Override
   protected void onDrag(net.minecraft.client.input.MouseButtonEvent event, double dx, double dy) { onDrag(event.x(), event.y(), dx, dy); }

   /** 1.20 isValidClickButton(int): the left button. */
   protected boolean isValidClickButton(int mouseButton) { return mouseButton == 0; }

   /** 1.20 Forge text color. */
   public int packedFGColor = -1;

   public int getFGColor() {
      if (packedFGColor != -1) { return packedFGColor; }
      return active ? CustomNpcs.ButtonColor.getRGB() : CustomNpcs.NotEnableColor.getRGB();
   }

   public void setFGColor(int color) { packedFGColor = color; }

   public void onClick(double x, double y) {
      if (visible && active) {
         setSliderValue((float)(x - (double)(getX() + 4)) / (float)(width - 8));
      }
   }

   public boolean mouseDragged(double mouseX, double mouseY, int mouseButton, double dx, double dy) {
      if (isValidClickButton(mouseButton) && (isHovered || isDrag)) {
         isDrag = true;
         onDrag(mouseX, mouseY, dx, dy);
         return true;
      }
      return false;
   }

   @Override
   public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dragX, double dragY) { noppes.npcs.client.util.InputCompat.modifiers(event.modifiers()); return mouseDragged(event.x(), event.y(), noppes.npcs.client.util.InputCompat.legacyButton(event.button()), dragX, dragY); }

   protected void onDrag(double mouseX, double mouseY, double dx, double dy) {
      setSliderValue((float) (mouseX - (double)(getX() + 4)) / (float)(width - 8));
   }

   @Override
   protected void updateWidgetNarration(@Nonnull NarrationElementOutput narrationElementOutput) {}

   public void onRelease(double x, double y) {
      if (sliderValue != startValue) {
         super.playDownSound(Minecraft.getInstance().getSoundManager());
         if (listener instanceof ISliderListener parent) { parent.mouseReleased(this); }
         startValue = sliderValue;
      }
   }

   public void renderBg(GuiGraphicsExtractor graphics) {
      if (visible) {
         int x = getX() + (int)((double)sliderValue * (double)(getWidth() - 8));
         graphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, isHovered || isFocused() ? SLIDER_HANDLE_HIGHLIGHTED_SPRITE : SLIDER_HANDLE_SPRITE,
                 x, getY(), 8, getHeight());
      }
   }

   @Override
   public GuiSliderNop setCustomFont(ClientProxy.FontContainer font) {
      customFont = font;
      return this;
   }

   @Override
   public GuiSliderNop setIsVisible(boolean show) {
      visible = show;
      return this;
   }

   @Override
   public GuiSliderNop setIsFocused(boolean isFocused) {
      setFocused(isFocused);
      return this;
   }

   public GuiSliderNop setShowShadow(boolean show) {
      showShadow = show;
      return this;
   }

   // New from Unofficial (BetaZavr)
   @Override
   public GuiSliderNop setHoverTexts(Object... components) {
      hoverText.clear();
      if (components == null) { return this; }
      Util.instance.putHovers(hoverText, components);
      return this;
   }

   @Override
   public GuiSliderNop setIsEnabled(boolean isEnabled) {
      enabled = isEnabled;
      return this;
   }

   @Override
   public GuiSliderNop setSizes(int widthIn, int heightIn) {
      width = widthIn;
      height = heightIn;
      return this;
   }

   @Override
   public GuiComponentType getElementType() { return GuiComponentType.SLIDER; }

   public boolean mouseReleased(double mouseX, double mouseY, int mouseButton) {
      if (isValidClickButton(mouseButton)) {
         onRelease(mouseX, mouseY);
         return sliderValue != startValue;
      }
      return false;
   }

   @Override
   public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) { noppes.npcs.client.util.InputCompat.modifiers(event.modifiers()); return mouseReleased(event.x(), event.y(), noppes.npcs.client.util.InputCompat.legacyButton(event.button())); }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrolled) {
      if (visible && enabled && isHovered && scrolled != 0.0d) {
         float step = (float) width / 100.0f;
         setSliderValue(sliderValue + (scrolled > 0.0d ? step : -step));
         return true;
      }
      return false;
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) { return mouseScrolled(mouseX, mouseY, scrollY); }

}
