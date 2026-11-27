package noppes.npcs.mixin.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.items.custom.CustomFishingRod;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/** Custom fishing rods: their own hook texture and line color. */
@Mixin(value = FishingHookRenderer.class, priority = 498)
public class FishingHookRendererMixin {

    @Final @Shadow private static RenderType RENDER_TYPE;

    @Unique private static final Map<Identifier, RenderType> NPCS$CUSTOM_RENDER_TYPES = new HashMap<>();
    /** The custom rod of each hook state being drawn this frame. */
    @Unique private static final Map<FishingHookRenderState, CustomFishingRod> NPCS$RODS = new WeakHashMap<>();

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/projectile/FishingHook;Lnet/minecraft/client/renderer/entity/state/FishingHookRenderState;F)V",
            at = @At("TAIL"))
    private void npcs$extract(FishingHook hook, FishingHookRenderState state, float partialTicks, CallbackInfo ci) {
        CustomFishingRod item = npcs$getCustomFishingRodData(hook);
        if (item != null && (item.getFishingLineColor() != 0 || item.getFishingHookTexture() != null)) { NPCS$RODS.put(state, item); }
        else { NPCS$RODS.remove(state); }
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/FishingHookRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void npcs$submit(FishingHookRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        CustomFishingRod item = NPCS$RODS.get(state);
        if (item == null) { return; }
        ci.cancel();
        // the float, with the rod's texture
        RenderType renderType = RENDER_TYPE;
        Identifier customTexture = item.getFishingHookTexture();
        if (customTexture != null) { renderType = NPCS$CUSTOM_RENDER_TYPES.computeIfAbsent(customTexture, RenderTypes::entityTranslucent); }
        int light = state.lightCoords;
        poseStack.pushPose();
        poseStack.pushPose();
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.rotate(camera.orientation);
        collector.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
            npcs$vertex(buffer, pose, light, 0.0F, 0, 0, 1);
            npcs$vertex(buffer, pose, light, 1.0F, 0, 1, 1);
            npcs$vertex(buffer, pose, light, 1.0F, 1, 1, 0);
            npcs$vertex(buffer, pose, light, 0.0F, 1, 0, 0);
        });
        poseStack.popPose();
        // the line, in the rod's color
        float xa = (float) state.lineOriginOffset.x;
        float ya = (float) state.lineOriginOffset.y;
        float za = (float) state.lineOriginOffset.z;
        float width = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth;
        int color = ARGB.opaque(item.getFishingLineColor());
        collector.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, buffer) -> {
            for (int i = 0; i < 16; i++) {
                float a0 = i / 16.0F;
                float a1 = (i + 1) / 16.0F;
                npcs$stringVertex(xa, ya, za, buffer, pose, a0, a1, width, color);
                npcs$stringVertex(xa, ya, za, buffer, pose, a1, a0, width, color);
            }
        });
        poseStack.popPose();
    }

    @Unique
    private static void npcs$vertex(VertexConsumer builder, PoseStack.Pose pose, int lightCoords, float x, int y, int u, int v) {
        builder.addVertex(pose, x - 0.5F, y - 0.5F, 0.0F).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(lightCoords).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Unique
    private static void npcs$stringVertex(float xa, float ya, float za, VertexConsumer buffer, PoseStack.Pose pose, float aa, float nexta, float width, int color) {
        float x = xa * aa;
        float y = ya * (aa * aa + aa) * 0.5F + 0.25F;
        float z = za * aa;
        float nx = xa * nexta - x;
        float ny = ya * (nexta * nexta + nexta) * 0.5F + 0.25F - y;
        float nz = za * nexta - z;
        float length = Mth.sqrt(nx * nx + ny * ny + nz * nz);
        nx /= length;
        ny /= length;
        nz /= length;
        buffer.addVertex(pose, x, y, z).setColor(color).setNormal(pose, nx, ny, nz).setLineWidth(width);
    }

    @Unique
    private @Nullable CustomFishingRod npcs$getCustomFishingRodData(FishingHook hook) {
        Player player = hook.getPlayerOwner();
        if (player != null) {
            ItemStack stack;
            if (player.getMainHandItem().getItem() instanceof FishingRodItem) { stack = player.getMainHandItem(); }
            else { stack = player.getOffhandItem(); }
            if (stack.getItem() instanceof CustomFishingRod item) { return item; }
        }
        return null;
    }

}
