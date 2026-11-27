package noppes.npcs.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.AABB;

/** 1.20 world drawing helpers that 26.3 removed. */
public final class RenderUtil {

   private RenderUtil() { }

   /** 1.20 LevelRenderer.renderLineBox: the twelve edges of a box, for a lines render type. */
   public static void renderLineBox(PoseStack poseStack, VertexConsumer buffer, AABB box, float r, float g, float b, float a) {
      renderLineBox(poseStack, buffer, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, r, g, b, a);
   }

   public static void renderLineBox(PoseStack poseStack, VertexConsumer buffer, double minX, double minY, double minZ,
                                    double maxX, double maxY, double maxZ, float r, float g, float b, float a) {
      PoseStack.Pose pose = poseStack.last();
      float x0 = (float) minX, y0 = (float) minY, z0 = (float) minZ;
      float x1 = (float) maxX, y1 = (float) maxY, z1 = (float) maxZ;
      line(pose, buffer, x0, y0, z0, x1, y0, z0, r, g, b, a, 1, 0, 0);
      line(pose, buffer, x0, y0, z0, x0, y1, z0, r, g, b, a, 0, 1, 0);
      line(pose, buffer, x0, y0, z0, x0, y0, z1, r, g, b, a, 0, 0, 1);
      line(pose, buffer, x1, y0, z0, x1, y1, z0, r, g, b, a, 0, 1, 0);
      line(pose, buffer, x1, y1, z0, x0, y1, z0, r, g, b, a, -1, 0, 0);
      line(pose, buffer, x0, y1, z0, x0, y1, z1, r, g, b, a, 0, 0, 1);
      line(pose, buffer, x0, y1, z1, x0, y0, z1, r, g, b, a, 0, -1, 0);
      line(pose, buffer, x0, y0, z1, x1, y0, z1, r, g, b, a, 1, 0, 0);
      line(pose, buffer, x1, y0, z1, x1, y0, z0, r, g, b, a, 0, 0, -1);
      line(pose, buffer, x0, y1, z1, x1, y1, z1, r, g, b, a, 1, 0, 0);
      line(pose, buffer, x1, y0, z1, x1, y1, z1, r, g, b, a, 0, 1, 0);
      line(pose, buffer, x1, y1, z0, x1, y1, z1, r, g, b, a, 0, 0, 1);
   }

   private static void line(PoseStack.Pose pose, VertexConsumer buffer, float x0, float y0, float z0, float x1, float y1, float z1,
                            float r, float g, float b, float a, float nx, float ny, float nz) {
      buffer.addVertex(pose, x0, y0, z0).setColor(r, g, b, a).setNormal(pose, nx, ny, nz).setLineWidth(2.0F);
      buffer.addVertex(pose, x1, y1, z1).setColor(r, g, b, a).setNormal(pose, nx, ny, nz).setLineWidth(2.0F);
   }

}
