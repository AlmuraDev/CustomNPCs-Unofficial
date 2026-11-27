package noppes.npcs.shared.client.gui.components;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import noppes.npcs.CustomNpcs;
import noppes.npcs.api.constants.GuiComponentType;
import noppes.npcs.client.ClientProxy;
import noppes.npcs.client.gui.player.GuiLog;
import noppes.npcs.client.gui.util.GuiTooltipUtils;
import noppes.npcs.mixin.client.IMouseHandlerMixin;
import noppes.npcs.shared.client.gui.listeners.IComponentGui;
import noppes.npcs.shared.client.gui.listeners.IGuiInterface;
import noppes.npcs.shared.client.gui.util.EnumAlignText;
import noppes.npcs.util.ValueUtil;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;

public class GuiButtonNop extends Button implements IComponentGui {

   /** 1.20 Forge's packed label color; -1 uses the state colors. */
   public int packedFGColor = -1;

   protected static final OnPress clicked = (button) -> {
      GuiButtonNop b = (GuiButtonNop) button;
      b.listener.buttonEvent(b);
   };

   protected OnRender render = null;

   public final IGuiInterface listener;
   protected Component[] display;
   protected int displayValue = 0;
   public int id;

   // Normal
   protected Component message;
   protected int textColor;
   public boolean showShadow = true;

   // New from Unofficial (BetaZavr)
   protected List<Component> hoverText = new ArrayList<>();
   protected ClientProxy.FontContainer customFont = null;
   protected static final double step = 60;

   public ItemStack[] renderStacks = null;
   protected ItemStack renderStack = ItemStack.EMPTY;
   protected int renderStackId = -1;
   protected int ticks = 0;
   protected int wait = 0;

   public Identifier texture = null;
   public int txrX = 0;
   public int txrY = 0;
   public int txrW = 200;
   public int txrH = 20;
   public int offsetHoverX = 0;
   public int offsetHoverY = 0;

   public int layerColor;
   public int bookTextureType = 0;
   public EnumAlignText alignText = EnumAlignText.CENTER;
   public boolean dropShadow = true;
   public boolean hasDefBack;
   public boolean isSimple = false;
   public boolean isAnim = false;
   public boolean isScissor = true;

   public boolean hasSound = true;

   public static void renderString(@Nonnull GuiGraphicsExtractor graphics, @Nonnull Component message,
                                   int left, int top, int right, int bottom, int color, boolean showShadow,
                                   EnumAlignText alignText, boolean isMoved, ClientProxy.FontContainer customFont) {
      Font font = Minecraft.getInstance().font;
      int textWidth = customFont != null ? customFont.width(message) : font.width(message);
      int yPos = (top + bottom - 9) / 2 + 1;
      if (customFont != null) {
         textWidth++;
         yPos--;
      }
      int width = right - left;
      if (textWidth > width || isMoved) { // moved
         noppes.npcs.client.util.GuiDraw.scissor(graphics, left, top, right, bottom);
         int leftIn = left;
         if (textWidth > width) {
            int centerX = textWidth - width;
            double d0 = (double) Util.getMillis() / 1000.0;
            double d1 = Math.max((double) centerX * 0.5, 3.0);
            double d2 = Math.sin(Math.PI / 2.0d * Math.cos(Math.PI * 2.0d * d0 / d1)) / 2.0 + 0.5;
            double d3 = Mth.lerp(d2, 0.0, centerX);
            leftIn -= (int) d3;
         }
         if (customFont != null) { customFont.draw(graphics, message, leftIn, yPos, color); }
         else { graphics.text(font, message, leftIn, yPos, noppes.npcs.client.util.GuiDraw.argb(color), showShadow); }
         graphics.disableScissor();
      } // moved
      else {
         int xPos = switch (alignText) {
             case LEFT -> left;
             case RIGHT -> right - textWidth;
             default -> (int) ((float) (left + right - textWidth) / 2.0f); // CENTER
         };
         // draw
         if (customFont != null) { customFont.draw(graphics, message, xPos, yPos, color); }
         else { graphics.text(font, message, xPos, yPos, noppes.npcs.client.util.GuiDraw.argb(color), showShadow); }
      } // in round

   }

   public GuiButtonNop(IGuiInterface gui, int buttonId, Object label, int x, int y, OnPress onPress) {
      super(x, y, 200, 20, label == null ? Component.empty() :
              label instanceof Component component ? component :
                      Component.translatable(label.toString()), onPress != null ? onPress : clicked, Button.DEFAULT_NARRATION);
      id = buttonId;
      listener = gui;
      setDisplayText(label);
   }

   public GuiButtonNop(IGuiInterface gui, int buttonId, int x, int y, OnPress onPress, int variant, Object ... variants) {
      super(x, y, 200, 20, Component.empty(), onPress, Button.DEFAULT_NARRATION);
      packedFGColor = CustomNpcs.MainColor.getRGB();
      id = buttonId;
      listener = gui;
      displayValue = variant;
      setVariants(variants);
   }

   public GuiButtonNop(IGuiInterface gui, int buttonId, Object label, int x, int y, OnPress onPress, OnRender onRender) {
      this(gui, buttonId, label, x, y, onPress);
      render = onRender;
   }

   public GuiButtonNop(IGuiInterface gui, int buttonId, int x, int y, int variant, Object ... variants) {
      this(gui, buttonId, x, y, clicked, variant, variants);
   }

   protected boolean clicked(double mouseX, double mouseY) {
      return visible && active && mouseX >= getX() && mouseY >= getY() && mouseX < getX() + width && mouseY < getY() + height;
   }

   @Override
   public GuiButtonNop setSizes(int widthIn, int heightIn) {
      width = widthIn;
      height = heightIn;
      return this;
   }

   @Override
   public @Nonnull Component getMessage() {
      if (message == null) { return super.getMessage(); }
      return message;
   }

   /** 1.20 render(): the widget's hover text, after its contents (26.3 widgets draw through a final extractRenderState). */
   protected void renderHoverText(@Nonnull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
      if (visible && isHovered && !hoverText.isEmpty()) {
         if (listener != null) { listener.setHoverText(hoverText); }
         else { GuiTooltipUtils.renderTooltip(graphics, Minecraft.getInstance().font, hoverText, Optional.empty(), mouseX, mouseY); }
      }
   }

   public void onClick(double mouseX, double mouseY) {
      if (active && (listener == null || !listener.hasSubGui())) {
         super.onPress(noppes.npcs.client.util.InputCompat.mouse(mouseX, mouseY, 0));
      }
   }

   @Override
   public void onClick(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) { onClick(event.x(), event.y()); }

   /** 1.20 isValidClickButton(int): the left button. */
   protected boolean isValidClickButton(int mouseButton) { return mouseButton == 0; }

   /** 1.20 onPress() from the keyboard. */
   public void onPress() { onPress(noppes.npcs.client.util.InputCompat.key(InputConstants.KEY_RETURN, 0, noppes.npcs.client.util.InputCompat.modifiers())); }

   @Override
   protected void extractContents(@Nonnull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
      renderWidget(graphics, mouseX, mouseY, partialTicks);
      renderHoverText(graphics, mouseX, mouseY);
   }

   /** 1.20 renderWidget, the mod's own drawing; subclasses override it. */
   public void renderWidget(@Nonnull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
      if (offsetHoverX != 0 || offsetHoverY != 0) {
         mouseX -= offsetHoverX;
         mouseY -= offsetHoverY;
      }
      isHovered = visible && mouseX >= getX() && mouseY >= getY() && mouseX < getX() + width && mouseY < getY() + height;
      if (!visible) { return; }
      Minecraft mc = Minecraft.getInstance();
      noppes.npcs.client.util.GuiDraw.setColor(1.0F, 1.0F, 1.0F, alpha);
      // 26.3: GUI pipelines set this state: RenderSystem.enableBlend();

      com.mojang.blaze3d.vertex.PoseStack matrixStack = noppes.npcs.client.util.GuiPose.of(graphics);
      if (render != null) { render.onRender(this, graphics, mouseX, mouseY, partialTicks); }
      else {
         int x = getX();
         int y = getY();
         int state = getState();
         if (hasDefBack) {
            graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xFF202020);
            graphics.fill(x, y, x + width, y + height, 0xFFA0A0A0);
         }
         if (layerColor != 0) {
            noppes.npcs.client.util.GuiDraw.setColor((float) ARGB.red(layerColor) / 255.0f,
                    (float) ARGB.green(layerColor) / 255.0f,
                    (float) ARGB.blue(layerColor) / 255.0f,
                    (float) ARGB.alpha(layerColor) / 255.0f);
         }
         if (sprite != null) {
            Identifier id = state == 2 ? sprite.withSuffix("_highlighted") : state == 0 ? sprite.withSuffix("_disabled") : sprite;
            graphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, id, x, y, width, height, noppes.npcs.client.util.GuiDraw.color());
         }
         else if (texture == null) {
            try {
               // 1.20 sliced widgets.png rows 0..2 (disabled, normal, hovered); 26.3 has button sprites
               graphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, SPRITES.get(state != 0, state == 2), x, y, width, height, noppes.npcs.client.util.GuiDraw.color());
            }
            catch (Exception ignored) { }
         }
         else {
            matrixStack.pushPose();
            if (bookTextureType != 0) {
               noppes.npcs.client.util.GuiDraw.blit(graphics, texture, x, y, 3 + state * 23, 194 + (bookTextureType - 1) * 13, width, height);
            }
            else if (isSimple) {
               int w0 = width / 2;
               int w1 = width - w0;
               noppes.npcs.client.util.GuiDraw.blit(graphics, texture, x, y, txrX, txrY + state * height, w0, height);
               noppes.npcs.client.util.GuiDraw.blit(graphics, texture, x + w0, y, txrX + txrW - w0, txrY + state * height, w1, height);
            }
            else {
               boolean isPrefabricated = txrW == 0;
               int tw = isPrefabricated ? 200 : txrW;
               int th = txrH == 0 ? 20 : txrH;
               float scaleH = height / (float) th;
               float scaleW = isPrefabricated ? scaleH : width / (float) tw;
               matrixStack.translate(x, y, 0.0f);
               matrixStack.scale(scaleW, scaleH, 1.0f);
               if (isPrefabricated) {
                  tw = (int) (((float) width / 2.0f) / scaleH);
                  noppes.npcs.client.util.GuiDraw.blit(graphics, texture, 0, 0, txrX, txrY + state * th, tw, th);
                  noppes.npcs.client.util.GuiDraw.blit(graphics, texture, tw, 0, txrX + 200 - tw, txrY + state * th, tw, th);
               } else {
                  noppes.npcs.client.util.GuiDraw.blit(graphics, texture, 0, 0, txrX, txrY + state * th, tw, th);
               }
            }
            matrixStack.popPose();
         }
      }
      noppes.npcs.client.util.GuiDraw.setColor(1.0F, 1.0F, 1.0F, 1.0F);

      matrixStack.pushPose();
      @Nonnull Component label = getMessage();
      boolean isMoved = active &&
              (label.getString().equals("<") || label.getString().equals("<<") || label.getString().equals("<<<") ||
              label.getString().equals(">") || label.getString().equals(">>") || label.getString().equals(">>>"));
      if (isMoved) {
         int w = mc.font.width(label);
         float wm = width - 4 + 2 * w;
         float ox = (float) (System.currentTimeMillis() % 2000L) / 2000.0f * wm;
         if (label.getString().contains("<")) { matrixStack.translate(width + w - 2 - ox, 0.0f, 0.0f); }
         else { matrixStack.translate(- w + 2 + ox, 0.0f, 0.0f); }
      }
      if (!active) { noppes.npcs.client.util.GuiDraw.setColor(1.0F, 1.0F, 1.0F, 0.5F); }
      int color = getFGColor() | Mth.ceil(alpha * 255.0F) << 24;
      if (isScissor) {
         renderString(graphics, label, getX() + 2, getY(), getX() + getWidth() - 2, getY() + getHeight(),
                 color, showShadow, alignText, isMoved, customFont);
      } else {
         if (customFont != null) { customFont.draw(graphics, label, getX() + 2, getY(), color); }
         else { graphics.text(mc.font, label, getX() + 2 - mc.font.width(label) / 2, getY(), noppes.npcs.client.util.GuiDraw.argb(color), showShadow); }
      }
      noppes.npcs.client.util.GuiDraw.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      matrixStack.popPose();

      if (renderStacks != null && renderStacks.length != 0 && (listener == null || !listener.hasSubGui())) {
         renderStack = renderStacks[0];
         renderStackId = 0;
         if (renderStacks.length > 1) {
            if (wait > 0) { wait --; }
            else {
               renderStackId = (int) Math.floor(((double) ticks % (step * (double) renderStacks.length - 1.0d)) / step);
               renderStack = renderStacks[renderStackId];
            }
         }
         if (renderStack != null && !renderStack.isEmpty()) {
            matrixStack.pushPose();
            matrixStack.translate((float) getX() + (float) getWidth() / 2.0f - 8.0f, (float) getY() + (float) getHeight() / 2.0f - 8.0f, 30.0F);
            graphics.fakeItem(renderStack, 0, 0);
            graphics.itemDecorations(mc.font, renderStack, 0, 0, null);
            matrixStack.popPose();
         }
         if (wait == 0) {
            ticks++;
            if (ticks > step * renderStacks.length) { ticks = 0; }
         }
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double mouseScrolled) {
      if (display != null && display.length != 0 && isHovered) {
         if (listener != null && listener.hasSubGui()) { return false; }
         setDisplay((displayValue + (mouseScrolled > 0 ? -1 : 1)) % display.length);
         if (listener != null) { listener.buttonEvent(this); }
         return true;
      }
      return false;
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) { return mouseScrolled(mouseX, mouseY, scrollY); }

   public int getValue() { return displayValue; }

   public void setDisplayText(Object label) {
      message = label == null ? Component.empty() :
              label instanceof Component component ? component :
                      Component.translatable("" + label);
      setMessage(message);
   }

   public GuiButtonNop setDisplay(int value) {
      if (display == null || display.length == 0) { return this; }
      if (value < 0) { value *= -1; }
      displayValue = value % display.length;
      setDisplayText(display[displayValue]);
      return this;
   }

   public GuiButtonNop setDefBack(boolean bo) {
      hasDefBack = bo;
      return this;
   }

   public ItemStack getRenderStack() { return renderStack; }

   public int getRenderStackId() { return renderStackId; }

   public GuiButtonNop setVariants(Object ... variants) {
      Set<Component> lines = new LinkedHashSet<>();
      for (Object o : variants) {
         if (o == null) { lines.add(Component.empty()); }
         else if (o instanceof Component component) { lines.add(component); }
         else if (o instanceof List<?> list) {
            for (Object line : list) {
               if (line == null) { lines.add(Component.empty()); }
               else if (line instanceof Component component) { lines.add(component); }
               else { lines.add(Component.translatable("" + line)); }
            }
         }
         else { lines.add(Component.translatable("" + o)); }
      }
      display = lines.toArray(new Component[0]);
      displayValue = variants.length == 0 ? 0 : displayValue % variants.length;
      if (displayValue >= 0 && displayValue < display.length) {
         setDisplayText(display[displayValue]);
      }
      return this;
   }

   // New from Unofficial (BetaZavr)
   /**
    * @param bookTextureTypeIn 0 - not; 1 - right; 2 - left
    */
   public GuiButtonNop setIsBookTexture(int bookTextureTypeIn) {
      bookTextureType = ValueUtil.correctInt(bookTextureTypeIn, 0, 2);
      if (bookTextureType != 0) {
         texture = GuiLog.BOOK_TEXTURE;
         width = 18;
         height = 10;
      } else {
         texture = null;
         width = 50;
         height = 20;
      }
      return this;
   }

   @SuppressWarnings("unused")
   public GuiButtonNop setAlignCenter() {
      alignText = EnumAlignText.CENTER;
      return this;
   }

   public GuiButtonNop setAlignLeft() {
      alignText = EnumAlignText.LEFT;
      return this;
   }

   @SuppressWarnings("unused")
   public GuiButtonNop setAlignRight() {
      alignText = EnumAlignText.RIGHT;
      return this;
   }

   public interface OnRender {
      void onRender(GuiButtonNop button, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks);
   }

   public int getFGColor() {
      if (packedFGColor != -1) { return packedFGColor; }
      else if (!active) { return CustomNpcs.NotEnableColor.getRGB(); }
      else if (isHovered) { return CustomNpcs.HoverColor.getRGB(); }
      return CustomNpcs.ButtonColor.getRGB();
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

   public Component[] getVariants() { return display; }

   @Override
   public GuiButtonNop setHoverTexts(@Nullable Object... components) {
      hoverText.clear();
      if (components == null) { return this; }
      noppes.npcs.util.Util.instance.putHovers(hoverText, components);
      return this;
   }

   @Override
   public GuiButtonNop setIsEnabled(boolean isEnabled) {
      active = isEnabled;
      return this;
   }

   @Override
   public GuiButtonNop setIsVisible(boolean isVisible) {
      visible = isVisible;
      return this;
   }

   @Override
   public GuiButtonNop setIsFocused(boolean isFocused) {
      setFocused(isFocused);
      return this;
   }

   @Override
   public GuiButtonNop setCustomFont(ClientProxy.FontContainer font) {
      customFont = font;
      return this;
   }

   @Override
   public GuiComponentType getElementType() { return GuiComponentType.BUTTON; }

   @Override
   public void playDownSound(@Nonnull SoundManager soundManager) {
      if (hasSound) {
         soundManager.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
      if (active && visible) {
         if (clicked(mouseX, mouseY)) {
            if (isValidClickButton(mouseButton)) {
               if (display != null) { setDisplay((displayValue + 1) % display.length); }
               if (this instanceof GuiCheckBoxNop checkBox) { checkBox.selected = !checkBox.selected; }
            }
            if (listener != null && !listener.hasSubGui() && listener.mouseButtonEvent(this, mouseButton) ) {
               playDownSound(Minecraft.getInstance().getSoundManager());
               return true;
            }
            if (isValidClickButton(mouseButton)) {
               playDownSound(Minecraft.getInstance().getSoundManager());
               onClick(mouseX, mouseY);
            }
            return true;
         }
      }
      return false;
   }

   @Override
   public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) { noppes.npcs.client.util.InputCompat.modifiers(event.modifiers()); return mouseClicked(event.x(), event.y(), noppes.npcs.client.util.InputCompat.legacyButton(event.button())); }

   public boolean mouseDragged(double mouseX, double mouseY, int mouseButton, double dx, double dy) {
      super.mouseDragged(noppes.npcs.client.util.InputCompat.mouse(mouseX, mouseY, mouseButton), dx, dy);
      return false;
   }

   @Override
   public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dragX, double dragY) { noppes.npcs.client.util.InputCompat.modifiers(event.modifiers()); return mouseDragged(event.x(), event.y(), noppes.npcs.client.util.InputCompat.legacyButton(event.button()), dragX, dragY); }

   public boolean mouseReleased(double mouseX, double mouseY, int mouseButton) {
      super.mouseReleased(noppes.npcs.client.util.InputCompat.mouse(mouseX, mouseY, mouseButton));
      return false;
   }

   @Override
   public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) { noppes.npcs.client.util.InputCompat.modifiers(event.modifiers()); return mouseReleased(event.x(), event.y(), noppes.npcs.client.util.InputCompat.legacyButton(event.button())); }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (active && visible) {
         if (keyCode == InputConstants.KEY_RETURN || keyCode == InputConstants.KEY_NUMPADENTER) {
            playDownSound(Minecraft.getInstance().getSoundManager());
            onPress();
            return true;
         }
      }
      return false;
   }

   @Override
   public boolean keyPressed(net.minecraft.client.input.KeyEvent event) { noppes.npcs.client.util.InputCompat.modifiers(event.modifiers()); return keyPressed(event.key(), event.keycode(), event.modifiers()); }

   public int getState() {
      boolean lbm = noppes.npcs.client.util.InputCompat.activeButton() == 0;
      if (texture == null) {
         int i = 1;
         if (!active) { i = 0; }
         else if (isHoveredOrFocused() && (listener == null || !listener.hasSubGui())) { i = lbm ? 0 : 2; }
         return 46 + i * 20;
      }
      else if (bookTextureType != 0) { return isHovered ? 1 : 0; }
      if (isAnim) {
         if (!active) { return 1; }
         return isHoveredOrFocused() && (listener == null || !listener.hasSubGui()) ? lbm ? 3 : 2 : 0;
      }
      if (isSimple) {
         int i = 0;
         if (!active) { i = 2; }
         else if (isHoveredOrFocused() && (listener == null || !listener.hasSubGui())) { i = lbm ? 2 : 1; }
         return i;
      }
      if (isHoveredOrFocused() && (listener == null || !listener.hasSubGui())) {
         return (active ? 1 : 4) + (lbm ? 1 : 0);
      }
      return active ? 0 : 3;
   }

   public GuiButtonNop setColor(int color) {
      packedFGColor = color;
      return this;
   }

   public GuiButtonNop setStacks(ItemStack... stacks) {
      if (renderStacks != null && stacks != null) { wait = 160; }
      renderStacks = stacks;
      renderStackId = renderStacks != null ? 0 : -1;
      ticks = 0;
      return this;
   }

   public ItemStack[] getStacks() { return renderStacks; }

   public GuiButtonNop setCurrentStackPos(int pos) {
      if (renderStacks != null && pos >= 0 && pos < renderStacks.length) {
         renderStackId = pos;
         wait = 160;
         ticks = 0;
      }
      return this;
   }

   public GuiButtonNop setShowShadow(boolean shadow) {
      showShadow = shadow;
      return this;
   }

   /** A 26.3 GUI sprite with "_highlighted" and "_disabled" variants (e.g. widget/locked_button). */
   public Identifier sprite;

   public GuiButtonNop setSprite(Identifier spriteIn) {
      sprite = spriteIn;
      return this;
   }

   public GuiButtonNop setTexture(Identifier resource) {
      texture = resource;
      return this;
   }

   public GuiButtonNop setUV(int u, int v, int width, int height) {
      txrX = u;
      txrY = v;
      txrW = width;
      txrH = height;
      return this;
   }

   public GuiButtonNop setIsAnim(boolean bo) {
      isAnim = bo;
      isSimple = !bo;
      return this;
   }

   public void offsetHover(int x, int y) {
      offsetHoverX = x;
      offsetHoverY = y;
   }

}
