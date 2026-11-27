package noppes.npcs.client.util;

import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Writes triangles into a quad buffer: 1.20 code drew triangle meshes with its own vertex buffers; 26.3 entity
 * render types take quads, so every third vertex is written twice (a quad with two equal corners).
 */
public final class TriangleQuads implements VertexConsumer {

   private final VertexConsumer target;
   private final float[] last = new float[16];
   private int count;
   private boolean pending;

   public TriangleQuads(VertexConsumer target) { this.target = target; }

   private void finishPrevious() {
      if (pending && count % 3 == 0) {
         // duplicate the third corner
         target.addVertex(last[0], last[1], last[2]);
         target.setColor((int) last[3], (int) last[4], (int) last[5], (int) last[6]);
         target.setUv(last[7], last[8]);
         target.setUv1((int) last[9], (int) last[10]);
         target.setUv2((int) last[11], (int) last[12]);
         target.setNormal(last[13], last[14], last[15]);
      }
      pending = false;
   }

   @Override
   public VertexConsumer addVertex(float x, float y, float z) {
      finishPrevious();
      count++;
      last[0] = x; last[1] = y; last[2] = z;
      last[3] = last[4] = last[5] = last[6] = 255;
      last[7] = last[8] = 0; last[9] = 0; last[10] = 10; last[11] = last[12] = 240; last[13] = 0; last[14] = 1; last[15] = 0;
      target.addVertex(x, y, z);
      pending = true;
      return this;
   }

   @Override
   public VertexConsumer setColor(int r, int g, int b, int a) { last[3] = r; last[4] = g; last[5] = b; last[6] = a; target.setColor(r, g, b, a); return this; }

   @Override
   public VertexConsumer setColor(int color) { return setColor(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, color >>> 24); }

   @Override
   public VertexConsumer setUv(float u, float v) { last[7] = u; last[8] = v; target.setUv(u, v); return this; }

   @Override
   public VertexConsumer setUv1(int u, int v) { last[9] = u; last[10] = v; target.setUv1(u, v); return this; }

   @Override
   public VertexConsumer setUv2(int u, int v) { last[11] = u; last[12] = v; target.setUv2(u, v); return this; }

   @Override
   public VertexConsumer setUv3(float u, float v) { target.setUv3(u, v); return this; }

   @Override
   public VertexConsumer setNormal(float x, float y, float z) { last[13] = x; last[14] = y; last[15] = z; target.setNormal(x, y, z); return this; }

   @Override
   public VertexConsumer setLineWidth(float width) { target.setLineWidth(width); return this; }

   /** Writes the last pending duplicate (call after the last triangle). */
   public void end() { finishPrevious(); }

}
