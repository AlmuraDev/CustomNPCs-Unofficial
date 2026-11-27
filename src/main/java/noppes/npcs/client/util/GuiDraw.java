package noppes.npcs.client.util;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.jspecify.annotations.Nullable;

/**
 * 1.20 GUI drawing on 26.3's extracted GUI.
 * <p>
 * 1.20 tinted blits with {@code RenderSystem.setShaderColor} and drew loose quads into vertex buffers; 26.3 GUIs only
 * record render states, each with its own color. This keeps the tint as state ({@link #setColor}) that the blits and
 * quads here apply, takes 1.20's {@code GuiGraphics.blit} argument lists, and draws quads with float corners and per
 * corner colors as GUI render states.
 */
public final class GuiDraw {

   /** 1.20 shader color as ARGB; white is no tint. */
   private static int color = -1;
   /** The texture 1.20 code bound with {@code RenderSystem.setShaderTexture(0, ...)}. */
   private static @Nullable Identifier boundTexture;

   private GuiDraw() { }

   // state

   public static void setColor(float r, float g, float b, float a) { color = ARGB.colorFromFloat(a, r, g, b); }

   public static void resetColor() { color = -1; }

   public static int color() { return color; }

   /**
    * 1.20 GuiGraphics.enableScissor: a rectangle in screen coordinates. 26.3 moves the rectangle by the current pose,
    * which clipped the wrong area wherever the mod draws under a translate or scale, so this sets it without the pose.
    */
   public static void scissor(net.minecraft.client.gui.GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1) {
      graphics.pose().pushMatrix();
      graphics.pose().identity();
      try { graphics.enableScissor(x0, y0, x1, y1); }
      finally { graphics.pose().popMatrix(); }
   }

   public static void bindTexture(@Nullable Identifier texture) { boundTexture = texture; }

   public static @Nullable Identifier boundTexture() { return boundTexture; }

   /** 1.20 text colors left alpha 0 for opaque; 26.3 draws alpha 0 text invisibly. */
   public static int argb(int color) { return (color & 0xFF000000) == 0 ? color | 0xFF000000 : color; }

   /** Multiplies an ARGB color by the current tint. */
   public static int tint(int argb) { return color == -1 ? argb : ARGB.multiply(argb, color); }

   /** 1.20 drawString returned the x after the text (+1 for its shadow); 26.3 text() returns nothing. */
   public static int text(GuiGraphicsExtractor g, net.minecraft.client.gui.Font font, net.minecraft.util.FormattedCharSequence text, int x, int y, int color, boolean shadow) {
      g.text(font, text, x, y, argb(color), shadow);
      return x + font.width(text) + (shadow ? 1 : 0);
   }

   public static int text(GuiGraphicsExtractor g, net.minecraft.client.gui.Font font, net.minecraft.util.FormattedCharSequence text, int x, int y, int color) {
      return text(g, font, text, x, y, color, true);
   }

   // 1.20 GuiGraphics.blit argument lists

   /** blit(texture, x, y, u, v, width, height) on a 256x256 texture. */
   public static void blit(GuiGraphicsExtractor g, Identifier texture, int x, int y, int u, int v, int width, int height) {
      g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, (float) u, (float) v, width, height, 256, 256, color);
   }

   /** blit(texture, x, y, u, v, width, height, textureWidth, textureHeight). */
   public static void blit(GuiGraphicsExtractor g, Identifier texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
      g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight, color);
   }

   /** blit(texture, x, y, blitOffset, u, v, width, height, textureWidth, textureHeight); the z offset has no meaning in 26.3. */
   public static void blit(GuiGraphicsExtractor g, Identifier texture, int x, int y, int blitOffset, float u, float v, int width, int height, int textureWidth, int textureHeight) {
      g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight, color);
   }

   /** blit(texture, x, y, width, height, u, v, uWidth, vHeight, textureWidth, textureHeight): a region scaled to width x height. */
   public static void blit(GuiGraphicsExtractor g, Identifier texture, int x, int y, int width, int height, float u, float v, int uWidth, int vHeight, int textureWidth, int textureHeight) {
      g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, uWidth, vHeight, textureWidth, textureHeight, color);
   }

   /** blit(texture, x0, x1, y0, y1, blitOffset, uWidth, vHeight, u, v, textureWidth, textureHeight). */
   public static void blit(GuiGraphicsExtractor g, Identifier texture, int x0, int x1, int y0, int y1, int blitOffset, int uWidth, int vHeight, float u, float v, int textureWidth, int textureHeight) {
      g.blit(RenderPipelines.GUI_TEXTURED, texture, x0, y0, u, v, x1 - x0, y1 - y0, uWidth, vHeight, textureWidth, textureHeight, color);
   }

   /** blit(x, y, blitOffset, width, height, sprite). */
   public static void blit(GuiGraphicsExtractor g, int x, int y, int blitOffset, int width, int height, TextureAtlasSprite sprite) {
      g.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height, color);
   }

   /** blit(x, y, blitOffset, width, height, sprite, r, g, b, a). */
   public static void blit(GuiGraphicsExtractor g, int x, int y, int blitOffset, int width, int height, TextureAtlasSprite sprite, float r, float gr, float b, float a) {
      g.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height, tint(ARGB.colorFromFloat(a, r, gr, b)));
   }

   /** 1.20.2+ blitSprite(sprite, x, y, width, height) with a GUI sprite id. */
   public static void blitSprite(GuiGraphicsExtractor g, Identifier sprite, int x, int y, int width, int height) {
      g.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height, color);
   }

   /** A region of the bound texture (1.20 code that bound a texture and drew with an implicit one). */
   public static void blitBound(GuiGraphicsExtractor g, int x, int y, int u, int v, int width, int height) {
      if (boundTexture != null) { blit(g, boundTexture, x, y, u, v, width, height); }
   }

   // quads

   /** A textured quad with float corners and uv (0..1), tinted by the current color. */
   public static void texturedQuad(GuiGraphicsExtractor g, Identifier texture, float x0, float y0, float x1, float y1,
                                   float u0, float v0, float u1, float v1) {
      AbstractTexture tex = Minecraft.getInstance().getTextureManager().getTexture(texture);
      TextureSetup setup = TextureSetup.singleTexture(tex.getTextureView(), tex.getSampler());
      int c = color;
      submit(g, RenderPipelines.GUI_TEXTURED, setup, new float[] { x0, y0, x0, y1, x1, y1, x1, y0 },
              new float[] { u0, v0, u0, v1, u1, v1, u1, v0 }, new int[] { c, c, c, c });
   }

   /** A filled quad with float corners and a color per corner (top-left, bottom-left, bottom-right, top-right). */
   public static void colorQuad(GuiGraphicsExtractor g, float x0, float y0, float x1, float y1, int topLeft, int bottomLeft, int bottomRight, int topRight) {
      submit(g, RenderPipelines.GUI, TextureSetup.noTexture(), new float[] { x0, y0, x0, y1, x1, y1, x1, y0 }, null,
              new int[] { tint(topLeft), tint(bottomLeft), tint(bottomRight), tint(topRight) });
   }

   /** A left-to-right gradient (1.20 code drew these by hand; 26.3 fillGradient only runs top to bottom). */
   public static void fillGradientHorizontal(GuiGraphicsExtractor g, float x0, float y0, float x1, float y1, int colorLeft, int colorRight) {
      colorQuad(g, x0, y0, x1, y1, colorLeft, colorLeft, colorRight, colorRight);
   }

   /** Any four corners, in the order 1.20 quads gave them; uv may be null for an untextured quad. */
   public static void quad(GuiGraphicsExtractor g, @Nullable Identifier texture, float[] xy, float @Nullable [] uv, int[] colors) {
      if (texture == null || uv == null) {
         int[] c = new int[4];
         for (int i = 0; i < 4; i++) { c[i] = tint(colors[i]); }
         submit(g, RenderPipelines.GUI, TextureSetup.noTexture(), xy, null, c);
         return;
      }
      AbstractTexture tex = Minecraft.getInstance().getTextureManager().getTexture(texture);
      int[] c = new int[4];
      for (int i = 0; i < 4; i++) { c[i] = tint(colors[i]); }
      submit(g, RenderPipelines.GUI_TEXTURED, TextureSetup.singleTexture(tex.getTextureView(), tex.getSampler()), xy, uv, c);
   }

   private static void submit(GuiGraphicsExtractor g, RenderPipeline pipeline, TextureSetup setup, float[] xy, float @Nullable [] uv, int[] colors) {
      Matrix3x2f pose = new Matrix3x2f(g.pose());
      float minX = Math.min(Math.min(xy[0], xy[2]), Math.min(xy[4], xy[6]));
      float maxX = Math.max(Math.max(xy[0], xy[2]), Math.max(xy[4], xy[6]));
      float minY = Math.min(Math.min(xy[1], xy[3]), Math.min(xy[5], xy[7]));
      float maxY = Math.max(Math.max(xy[1], xy[3]), Math.max(xy[5], xy[7]));
      ScreenRectangle scissor = g.peekScissorStack();
      ScreenRectangle bounds = new ScreenRectangle(Mth.floor(minX), Mth.floor(minY), Math.max(1, Mth.ceil(maxX) - Mth.floor(minX)),
              Math.max(1, Mth.ceil(maxY) - Mth.floor(minY))).transformMaxBounds(pose);
      if (scissor != null) { bounds = scissor.intersection(bounds); }
      g.submitGuiElementRenderState(new Quad(pipeline, setup, pose, xy.clone(), uv == null ? null : uv.clone(), colors.clone(), scissor, bounds));
   }

   /**
    * 1.20 {@code noppes.npcs.client.util.GuiDraw.guiQuads(graphics)}: a consumer whose every four vertices (x, y and
    * color; z and the matrix argument are ignored, the GUI pose applies) become a GUI quad.
    */
   public static VertexConsumer guiQuads(GuiGraphicsExtractor g) { return new Collector(g, false); }

   /** 1.20 GUI lines: every two vertices become a one pixel wide quad between them. */
   public static VertexConsumer guiLines(GuiGraphicsExtractor g) { return new Collector(g, true); }

   private static final class Collector implements VertexConsumer {

      private final GuiGraphicsExtractor g;
      private final boolean lines;
      private final float[] xy = new float[8];
      private final int[] colors = new int[4];
      private int count;

      private Collector(GuiGraphicsExtractor g, boolean lines) { this.g = g; this.lines = lines; }

      @Override
      public VertexConsumer addVertex(float x, float y, float z) {
         int n = lines ? 2 : 4;
         if (count == n) { flush(); }
         xy[count * 2] = x;
         xy[count * 2 + 1] = y;
         colors[count] = -1;
         count++;
         return this;
      }

      private void flush() {
         if (lines && count == 2) {
            float dx = xy[2] - xy[0], dy = xy[3] - xy[1];
            float len = (float) Math.sqrt(dx * dx + dy * dy);
            if (len > 0.0F) {
               float nx = -dy / len * 0.5F, ny = dx / len * 0.5F;
               colorQuad4(new float[] { xy[0] + nx, xy[1] + ny, xy[0] - nx, xy[1] - ny, xy[2] - nx, xy[3] - ny, xy[2] + nx, xy[3] + ny },
                       new int[] { colors[0], colors[0], colors[1], colors[1] });
            }
         }
         else if (!lines && count == 4) {
            colorQuad4(xy.clone(), colors.clone());
         }
         count = 0;
      }

      private void colorQuad4(float[] corners, int[] cols) {
         for (int i = 0; i < 4; i++) { cols[i] = tint(cols[i]); }
         submit(g, RenderPipelines.GUI, TextureSetup.noTexture(), corners, null, cols);
      }

      @Override
      public VertexConsumer setColor(int r, int gr, int b, int a) {
         if (count > 0) {
            colors[count - 1] = ARGB.color(a, r, gr, b);
            if (count == (lines ? 2 : 4)) { flush(); }
         }
         return this;
      }

      @Override
      public VertexConsumer setColor(int color) {
         return setColor(ARGB.red(color), ARGB.green(color), ARGB.blue(color), ARGB.alpha(color));
      }

      @Override
      public VertexConsumer setUv(float u, float v) { return this; }

      @Override
      public VertexConsumer setUv1(int u, int v) { return this; }

      @Override
      public VertexConsumer setUv2(int u, int v) { return this; }

      @Override
      public VertexConsumer setUv3(float u, float v) { return this; }

      @Override
      public VertexConsumer setNormal(float x, float y, float z) { return this; }

      @Override
      public VertexConsumer setLineWidth(float width) { return this; }

   }

   private record Quad(RenderPipeline pipeline, TextureSetup textureSetup, Matrix3x2fc pose, float[] xy, float @Nullable [] uv, int[] colors,
                       @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds) implements GuiElementRenderState {

      @Override
      public void buildVertices(VertexConsumer consumer) {
         for (int i = 0; i < 4; i++) {
            VertexConsumer v = consumer.addVertexWith2DPose(pose, xy[i * 2], xy[i * 2 + 1]);
            if (uv != null) { v.setUv(uv[i * 2], uv[i * 2 + 1]); }
            v.setColor(colors[i]);
         }
      }

   }

}
