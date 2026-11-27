package noppes.npcs.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 1.20's {@code noppes.npcs.client.util.NopBufferSource} for code that still draws vertices itself.
 * <p>
 * 1.20 renderers asked a buffer source for a {@link VertexConsumer} per render type and wrote finished vertices into
 * it. 26.3 renderers submit work to a {@link SubmitNodeCollector} that draws later. This records what the old code
 * writes, already moved by the pose it drew with, and {@link #submit} hands each render type's vertices to the
 * collector as custom geometry drawn with no further transform.
 */
public final class NopBufferSource {

   private static final PoseStack IDENTITY = new PoseStack();

   /** The buffer source of the pass being drawn, for 1.20 code that drew without being handed one. */
   public static NopBufferSource current;

   private final Map<RenderType, Recorder> buffers = new LinkedHashMap<>();

   public VertexConsumer getBuffer(RenderType type) { return buffers.computeIfAbsent(type, t -> new Recorder()); }

   /** 1.20 flushed a batch here; recorded vertices are drawn when submitted. */
   public void endBatch() { }

   public void endBatch(RenderType type) { }

   public boolean isEmpty() {
      for (Recorder r : buffers.values()) { if (!r.vertices.isEmpty()) { return false; } }
      return true;
   }

   /** Submits everything recorded and clears it. */
   public void submit(SubmitNodeCollector collector) {
      for (Map.Entry<RenderType, Recorder> e : buffers.entrySet()) {
         Recorder recorder = e.getValue();
         if (recorder.vertices.isEmpty()) { continue; }
         List<float[]> vertices = new ArrayList<>(recorder.vertices);
         collector.submitCustomGeometry(IDENTITY, e.getKey(), (pose, consumer) -> replay(vertices, consumer));
      }
      buffers.clear();
   }

   /** 1.20 {@code normal(Matrix3f, x, y, z)}: the normal moved by the matrix (26.3 takes a pose instead). */
   public static float normalX(org.joml.Matrix3fc m, float x, float y, float z) { return m.m00() * x + m.m10() * y + m.m20() * z; }

   public static float normalY(org.joml.Matrix3fc m, float x, float y, float z) { return m.m01() * x + m.m11() * y + m.m21() * z; }

   public static float normalZ(org.joml.Matrix3fc m, float x, float y, float z) { return m.m02() * x + m.m12() * y + m.m22() * z; }

   /** Writes everything recorded into another buffer source, moved by {@code pose}, and clears it. */
   public void replayInto(PoseStack pose, NopBufferSource target) {
      PoseStack.Pose last = pose.last();
      for (Map.Entry<RenderType, Recorder> e : buffers.entrySet()) {
         VertexConsumer consumer = target.getBuffer(e.getKey());
         for (float[] v : e.getValue().vertices) {
            consumer.addVertex(last, v[0], v[1], v[2]);
            consumer.setColor((int) v[3], (int) v[4], (int) v[5], (int) v[6]);
            consumer.setUv(v[7], v[8]);
            consumer.setUv1((int) v[9], (int) v[10]);
            consumer.setUv2((int) v[11], (int) v[12]);
            consumer.setNormal(last, v[13], v[14], v[15]);
            consumer.setLineWidth(v[16]);
         }
      }
      buffers.clear();
   }

   /** A copy of what is recorded so far (for drawing it later). */
   public NopBufferSource copy() {
      NopBufferSource c = new NopBufferSource();
      for (Map.Entry<RenderType, Recorder> e : buffers.entrySet()) {
         Recorder r = new Recorder();
         for (float[] v : e.getValue().vertices) { r.vertices.add(v.clone()); }
         c.buffers.put(e.getKey(), r);
      }
      return c;
   }

   private static void replay(List<float[]> vertices, VertexConsumer consumer) {
      for (float[] v : vertices) {
         consumer.addVertex(v[0], v[1], v[2]);
         consumer.setColor((int) v[3], (int) v[4], (int) v[5], (int) v[6]);
         consumer.setUv(v[7], v[8]);
         consumer.setUv1((int) v[9], (int) v[10]);
         consumer.setUv2((int) v[11], (int) v[12]);
         consumer.setNormal(v[13], v[14], v[15]);
         // 26.3 builders reject a vertex missing an element of their format, so every one is written (lines need a width)
         consumer.setLineWidth(v[16] != 0.0F ? v[16] : 1.0F);
      }
   }

   /** Records vertices: position, color, uv, overlay, light, normal, line width. */
   private static final class Recorder implements VertexConsumer {

      private final List<float[]> vertices = new ArrayList<>();
      private float[] current;

      @Override
      public VertexConsumer addVertex(float x, float y, float z) {
         current = new float[] { x, y, z, 255, 255, 255, 255, 0, 0, 0, 10, 240, 240, 0, 1, 0, 0 };
         vertices.add(current);
         return this;
      }

      @Override
      public VertexConsumer setColor(int r, int g, int b, int a) {
         if (current != null) { current[3] = r; current[4] = g; current[5] = b; current[6] = a; }
         return this;
      }

      @Override
      public VertexConsumer setColor(int color) {
         return setColor(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, color >>> 24);
      }

      @Override
      public VertexConsumer setUv(float u, float v) {
         if (current != null) { current[7] = u; current[8] = v; }
         return this;
      }

      @Override
      public VertexConsumer setUv1(int u, int v) {
         if (current != null) { current[9] = u; current[10] = v; }
         return this;
      }

      @Override
      public VertexConsumer setUv2(int u, int v) {
         if (current != null) { current[11] = u; current[12] = v; }
         return this;
      }

      @Override
      public VertexConsumer setUv3(float u, float v) { return this; }

      @Override
      public VertexConsumer setNormal(float x, float y, float z) {
         if (current != null) { current[13] = x; current[14] = y; current[15] = z; }
         return this;
      }

      @Override
      public VertexConsumer setLineWidth(float width) {
         if (current != null) { current[16] = width; }
         return this;
      }

   }

}
