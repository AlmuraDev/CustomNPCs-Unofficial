package noppes.npcs.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * 1.20 GUIs used a 3D {@link PoseStack} as the GUI pose: text and textures drew flat, models in it drew in 3D.
 * 26.3 GUIs have a 2D pose. This is a 3D pose stack for a GUI that keeps the GUI's 2D pose equal to its projection
 * onto the screen (what 1.20's orthographic GUI showed), so 2D drawing follows every move, and {@link GuiPip} scenes
 * get the full 3D pose.
 */
public final class GuiPose extends PoseStack {

   private static final Map<GuiGraphicsExtractor, GuiPose> POSES = new WeakHashMap<>();

   private final GuiGraphicsExtractor graphics;
   /** The 2D pose last written, to notice 2D moves made around this stack. */
   private final Matrix3x2f synced = new Matrix3x2f();

   private GuiPose(GuiGraphicsExtractor graphics) {
      this.graphics = graphics;
      pull();
   }

   /** The 3D pose of this GUI frame. */
   public static GuiPose of(GuiGraphicsExtractor graphics) { return POSES.computeIfAbsent(graphics, GuiPose::new); }

   /** The 3D pose if this GUI frame has one and the 2D pose hasn't moved away from it. */
   public static Matrix4f current3d(GuiGraphicsExtractor graphics) {
      GuiPose pose = POSES.get(graphics);
      if (pose == null) { return null; }
      pose.pull();
      return new Matrix4f(pose.last().pose());
   }

   /** Takes over 2D moves made directly on the GUI pose since the last sync. */
   private void pull() {
      Matrix3x2f m = graphics.pose();
      if (m.equals(synced, 1.0E-6F)) { return; }
      Matrix4f p = last().pose();
      p.m00(m.m00); p.m01(m.m01);
      p.m10(m.m10); p.m11(m.m11);
      p.m30(m.m20); p.m31(m.m21);
      synced.set(m);
   }

   private void push2d() {
      Matrix4fc p = last().pose();
      graphics.pose().set(p.m00(), p.m01(), p.m10(), p.m11(), p.m30(), p.m31());
      synced.set(graphics.pose());
   }

   @Override
   public void pushPose() {
      pull();
      super.pushPose();
      graphics.pose().pushMatrix();
   }

   @Override
   public void popPose() {
      super.popPose();
      graphics.pose().popMatrix();
      synced.set(graphics.pose());
   }

   @Override
   public void translate(double xo, double yo, double zo) { translate((float) xo, (float) yo, (float) zo); }

   @Override
   public void translate(float xo, float yo, float zo) { pull(); super.translate(xo, yo, zo); push2d(); }

   @Override
   public void translate(Vec3 offset) { translate((float) offset.x, (float) offset.y, (float) offset.z); }

   @Override
   public void scale(float xScale, float yScale, float zScale) { pull(); super.scale(xScale, yScale, zScale); push2d(); }

   @Override
   public void rotate(Quaternionfc by) { pull(); super.rotate(by); push2d(); }

   @Override
   public void rotate(Axis axis, float angle) { pull(); super.rotate(axis, angle); push2d(); }

   @Override
   public void rotateDegrees(Axis axis, float angle) { pull(); super.rotateDegrees(axis, angle); push2d(); }

   @Override
   public void rotateAround(Quaternionfc rotation, float pivotX, float pivotY, float pivotZ) { pull(); super.rotateAround(rotation, pivotX, pivotY, pivotZ); push2d(); }

   @Override
   public void mulPose(Matrix4fc matrix) { pull(); super.mulPose(matrix); push2d(); }

   @Override
   public void mulPose(Transformation matrix) { pull(); super.mulPose(matrix); push2d(); }

   @Override
   public void setIdentity() { super.setIdentity(); push2d(); }

}
