package noppes.npcs.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

/**
 * 1.20 GUIs drew models, entities and blocks straight into the GUI's buffers with its pose. 26.3 GUIs are flat; 3D
 * goes through a picture-in-picture pass. A {@link Scene} here is 1.20-style drawing code: it gets a {@link PoseStack}
 * in GUI coordinates (origin top left, y down, the GUI's own transform at the time applied) and a
 * {@link NopBufferSource} to draw into, and is drawn into a texture over the whole GUI, clipped to the scissor.
 */
public final class GuiPip {

   private GuiPip() { }

   /** 1.20 GUI 3D drawing code. */
   public interface Scene {
      void draw(PoseStack poseStack, NopBufferSource buffers);
   }

   /** Queues a scene with the GUI's current pose and scissor; it draws over what the GUI has drawn so far. */
   public static void draw(GuiGraphicsExtractor graphics, Scene scene) { draw(graphics, scene, true); }

   public static void draw(GuiGraphicsExtractor graphics, Scene scene, boolean entityLighting) {
      // the GUI's 3D pose when it has one (GuiPose), else its 2D pose
      Matrix4f pose = GuiPose.current3d(graphics);
      if (pose == null) {
         Matrix3x2f m = new Matrix3x2f(graphics.pose());
         pose = new Matrix4f(
                 m.m00, m.m01, 0.0F, 0.0F,
                 m.m10, m.m11, 0.0F, 0.0F,
                 0.0F, 0.0F, 1.0F, 0.0F,
                 m.m20, m.m21, 0.0F, 1.0F);
      }
      int w = graphics.guiWidth();
      int h = graphics.guiHeight();
      ScreenRectangle scissor = graphics.peekScissorStack();
      graphics.submitPictureInPictureRenderState(new State(scene, pose, entityLighting, 0, 0, w, h, 1.0F, scissor,
              PictureInPictureRenderState.getBounds(0, 0, w, h, scissor)));
   }

   /**
    * Draws what 1.20 code recorded into {@code buffers} with the GUI's own pose already applied (GUI coordinates):
    * 1.20 GUI previews drew straight into the frame's buffers and flushed them with endBatch().
    */
   public static void drawRecorded(GuiGraphicsExtractor graphics, NopBufferSource buffers) {
      if (buffers.isEmpty()) { return; }
      NopBufferSource recorded = buffers.copy();
      int w = graphics.guiWidth();
      int h = graphics.guiHeight();
      ScreenRectangle scissor = graphics.peekScissorStack();
      graphics.submitPictureInPictureRenderState(new State((pose, target) -> recorded.replayInto(pose, target), new Matrix4f(), true,
              0, 0, w, h, 1.0F, scissor, PictureInPictureRenderState.getBounds(0, 0, w, h, scissor)));
      buffers.replayInto(new PoseStack(), new NopBufferSource()); // clears it, as 1.20's endBatch did
   }

   private static final java.util.Map<GuiGraphicsExtractor, NopBufferSource> GUI_BUFFERS = new java.util.WeakHashMap<>();

   /**
    * 1.20 {@code graphics.bufferSource()}: drawing into it uses GUI coordinates ({@link GuiPose#of}) and shows at the
    * next {@link #flush}.
    */
   public static NopBufferSource buffers(GuiGraphicsExtractor graphics) { return GUI_BUFFERS.computeIfAbsent(graphics, g -> new NopBufferSource()); }

   /** 1.20 {@code graphics.flush()}: draws what was recorded into {@link #buffers}. */
   public static void flush(GuiGraphicsExtractor graphics) {
      NopBufferSource buffers = GUI_BUFFERS.get(graphics);
      if (buffers != null) { drawRecorded(graphics, buffers); }
   }

   /** The collector of the scene being drawn (for entities and models that submit themselves). */
   public static @Nullable SubmitNodeCollector currentCollector;

   /**
    * 1.20 {@code EntityRenderDispatcher.render(entity, ..., guiPose, guiBuffers, light)} in a GUI: the entity's render
    * state is taken now (so temporary rotations set around this call apply) and drawn with the GUI's 3D pose.
    */
   public static void drawEntity(GuiGraphicsExtractor graphics, net.minecraft.world.entity.Entity entity, float partialTick) {
      net.minecraft.client.renderer.entity.EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
      assignPreviewId(entity);
      net.minecraft.client.renderer.entity.state.EntityRenderState entityState = dispatcher.extractEntity(entity, partialTick);
      entityState.lightCoords = net.minecraft.util.LightCoordsUtil.FULL_BRIGHT;
      entityState.shadowPieces.clear();
      draw(graphics, (pose, buffers) -> {
         if (currentCollector != null) {
            dispatcher.submit(entityState, new net.minecraft.client.renderer.state.level.CameraRenderState(), 0.0D, 0.0D, 0.0D, pose, currentCollector);
         }
      });
   }

   /** Queues a scene whose pose stack starts at the GUI origin, ignoring the GUI's own pose (1.20 code that drew
    *  with a new PoseStack in screen coordinates). */
   public static void drawAbsolute(GuiGraphicsExtractor graphics, Scene scene) {
      int w = graphics.guiWidth();
      int h = graphics.guiHeight();
      ScreenRectangle scissor = graphics.peekScissorStack();
      graphics.submitPictureInPictureRenderState(new State(scene, new Matrix4f(), true, 0, 0, w, h, 1.0F, scissor,
              PictureInPictureRenderState.getBounds(0, 0, w, h, scissor)));
   }

   private static int nextPreviewId = -1_000_000;

   /**
    * GUI preview entities (copies of NPCs, models in editors) are never added to a level, so they keep ID 0, and 26.3's
    * Entity.getId() throws for ID 0 ("before ID assignment"). Give them a negative client-only ID that no level entity uses.
    */
   public static void assignPreviewId(net.minecraft.world.entity.Entity entity) {
      try { entity.getId(); }
      catch (IllegalStateException e) { entity.setId(nextPreviewId--); }
   }

   /**
    * 1.20 {@code EntityRenderDispatcher.render(entity, x, y, z, yaw, partialTick, pose, guiBuffers, light)} with a pose
    * in screen coordinates. The render state is taken now, so rotations set around this call apply.
    */
   public static void drawEntityAbsolute(GuiGraphicsExtractor graphics, net.minecraft.world.entity.Entity entity, PoseStack.Pose pose,
                                         double x, double y, double z, float partialTick) {
      net.minecraft.client.renderer.entity.EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
      assignPreviewId(entity);
      net.minecraft.client.renderer.entity.state.EntityRenderState entityState = dispatcher.extractEntity(entity, partialTick);
      entityState.lightCoords = net.minecraft.util.LightCoordsUtil.FULL_BRIGHT;
      entityState.shadowPieces.clear();
      Matrix4f matrix = new Matrix4f(pose.pose());
      drawAbsolute(graphics, (poseStack, buffers) -> {
         if (currentCollector == null) { return; }
         poseStack.pushPose();
         poseStack.mulPose(matrix);
         dispatcher.submit(entityState, new net.minecraft.client.renderer.state.level.CameraRenderState(), x, y, z, poseStack, currentCollector);
         poseStack.popPose();
      });
   }

   public record State(Scene scene, Matrix4f pose3d, boolean entityLighting, int x0, int y0, int x1, int y1, float scale,
                       @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds) implements PictureInPictureRenderState { }

   /** Registered for {@link State} (RegisterPictureInPictureRenderersEvent). */
   public static final class Renderer extends PictureInPictureRenderer<State> {

      @Override
      public Class<State> getRenderStateClass() { return State.class; }

      @Override
      protected void renderToTexture(State state, PoseStack poseStack, SubmitNodeCollector collector) {
         if (state.entityLighting()) { Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI); }
         else { Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_FLAT); }
         // the base pose puts the origin at the top centre, in GUI units with y down; move it to the top left
         poseStack.translate(-(state.x1() - state.x0()) / 2.0F, 0.0F, 0.0F);
         poseStack.mulPose(state.pose3d());
         NopBufferSource buffers = new NopBufferSource();
         NopBufferSource previous = NopBufferSource.current;
         NopBufferSource.current = buffers;
         SubmitNodeCollector previousCollector = currentCollector;
         currentCollector = collector;
         try { state.scene().draw(poseStack, buffers); }
         finally { NopBufferSource.current = previous; currentCollector = previousCollector; }
         buffers.submit(collector);
      }

      @Override
      protected float getTranslateY(int height, int guiScale) { return 0.0F; }

      @Override
      protected String getTextureLabel() { return "customnpcs gui scene"; }

   }

}
