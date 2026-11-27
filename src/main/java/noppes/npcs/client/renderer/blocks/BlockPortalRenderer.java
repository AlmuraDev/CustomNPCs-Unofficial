package noppes.npcs.client.renderer.blocks;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import noppes.npcs.CustomNpcs;
import noppes.npcs.blocks.custom.CustomBlockPortal;
import noppes.npcs.blocks.custom.tiles.CustomTileEntityPortal;
import org.joml.Matrix4f;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public class BlockPortalRenderer<T extends CustomTileEntityPortal> extends BlockRendererInterface<T> {

    protected static final Map<String, RenderType> cash = new HashMap<>();

    public BlockPortalRenderer(BlockEntityRendererProvider.Context dispatcher) {
        super(dispatcher);
    }

    @Override
    public void render(@Nullable T te, float partialTicks, @Nonnull PoseStack pose, @Nonnull noppes.npcs.client.util.NopBufferSource buffer, int packedLight, int packedOverlay) {
        if (te != null && te.getBlockState().getBlock() instanceof CustomBlockPortal portal) {
            RenderType renderType = getRenderType(portal.getCustomName(), te.getSkyTexture(), te.getPortalTexture());
            VertexConsumer consumer = buffer.getBuffer(renderType);
            Matrix4f matrix = pose.last().pose();
            renderFaces(te, matrix, consumer, Direction.SOUTH, packedLight, packedOverlay);
            renderFaces(te, matrix, consumer, Direction.NORTH, packedLight, packedOverlay);
            renderFaces(te, matrix, consumer, Direction.EAST, packedLight, packedOverlay);
            renderFaces(te, matrix, consumer, Direction.WEST, packedLight, packedOverlay);
            renderFaces(te, matrix, consumer, Direction.DOWN, packedLight, packedOverlay);
            renderFaces(te, matrix, consumer, Direction.UP, packedLight, packedOverlay);
        }
    }

    protected void renderFaces(T te, Matrix4f matrix, VertexConsumer consumer, Direction face, int light, int overlay) {
        if (te.shouldRenderFace(face)) {
            float r = 1.0F, g = 1.0F, b = 1.0F, a = te.getAlpha();
            switch (face) {
                case SOUTH -> {
                    vertex(consumer, matrix, 0.0f, 0.0f, 0.75F, r, g, b, a, 0, 0, light, overlay);
                    vertex(consumer, matrix, 1.0F, 0.0f, 0.75F, r, g, b, a, 1, 0, light, overlay);
                    vertex(consumer, matrix, 1.0F, 1.0F, 0.75F, r, g, b, a, 1, 1, light, overlay);
                    vertex(consumer, matrix, 0.0f, 1.0F, 0.75F, r, g, b, a, 0, 1, light, overlay);
                }
                case NORTH -> {
                    vertex(consumer, matrix, 0.0f, 1.0F, 0.375F, r, g, b, a, 0, 1, light, overlay);
                    vertex(consumer, matrix, 1.0F, 1.0F, 0.375F, r, g, b, a, 1, 1, light, overlay);
                    vertex(consumer, matrix, 1.0F, 0.0f, 0.375F, r, g, b, a, 1, 0, light, overlay);
                    vertex(consumer, matrix, 0.0f, 0.0f, 0.375F, r, g, b, a, 0, 0, light, overlay);
                }
                case EAST -> {
                    vertex(consumer, matrix, 0.75F, 1.0F, 0.0f, r, g, b, a, 0, 0, light, overlay);
                    vertex(consumer, matrix, 0.75F, 1.0F, 1.0F, r, g, b, a, 1, 0, light, overlay);
                    vertex(consumer, matrix, 0.75F, 0.0f, 1.0F, r, g, b, a, 1, 1, light, overlay);
                    vertex(consumer, matrix, 0.75F, 0.0f, 0.0f, r, g, b, a, 0, 1, light, overlay);
                }
                case WEST -> {
                    vertex(consumer, matrix, 0.375F, 0.0f, 0.0f, r, g, b, a, 0, 1, light, overlay);
                    vertex(consumer, matrix, 0.375F, 0.0f, 1.0F, r, g, b, a, 1, 1, light, overlay);
                    vertex(consumer, matrix, 0.375F, 1.0F, 1.0F, r, g, b, a, 1, 0, light, overlay);
                    vertex(consumer, matrix, 0.375F, 1.0F, 0.0f, r, g, b, a, 0, 0, light, overlay);
                }
                case UP -> {
                    vertex(consumer, matrix, 0.0f, 0.75F, 1.0F, r, g, b, a, 0, 1, light, overlay);
                    vertex(consumer, matrix, 1.0F, 0.75F, 1.0F, r, g, b, a, 1, 1, light, overlay);
                    vertex(consumer, matrix, 1.0F, 0.75F, 0.0f, r, g, b, a, 1, 0, light, overlay);
                    vertex(consumer, matrix, 0.0f, 0.75F, 0.0f, r, g, b, a, 0, 0, light, overlay);
                }
                case DOWN -> {
                    vertex(consumer, matrix, 0.0f, 0.375F, 0.0f, r, g, b, a, 0, 0, light, overlay);
                    vertex(consumer, matrix, 1.0F, 0.375F, 0.0f, r, g, b, a, 1, 0, light, overlay);
                    vertex(consumer, matrix, 1.0F, 0.375F, 1.0F, r, g, b, a, 1, 1, light, overlay);
                    vertex(consumer, matrix, 0.0f, 0.375F, 1.0F, r, g, b, a, 0, 1, light, overlay);
                }
            }
        }
    }

    public static void vertex(VertexConsumer consumer, Matrix4f matrix, float x, float y, float z,
                        float r, float g, float b, float a, int u, int v,
                              int light, int overlay) {
        consumer.addVertex(matrix, x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setUv2(light, overlay)
                ;
    }

    public static RenderType getRenderType(String name, Identifier sky, Identifier portal) {
        String key = name + "_" + sky + "_" + portal;
        return cash.computeIfAbsent(key, k -> CustomPortalRenderType.create(name, sky, portal));
    }

    /** The end portal pipeline with the portal's own sky and portal textures (scripts' own shaders are gone in 26.3). */
    private static final class CustomPortalRenderType {

        static RenderType create(String name, Identifier sky, Identifier texture) {
            return RenderType.create(CustomNpcs.MODID + "_portal_" + name + "_" + sky.getPath() + "_" + texture.getPath(),
                    net.minecraft.client.renderer.rendertype.RenderSetup.builder(RenderPipelines.END_PORTAL)
                            .withTexture("Sampler0", sky)
                            .withTexture("Sampler1", texture)
                            .createRenderSetup());
        }
    }

}
