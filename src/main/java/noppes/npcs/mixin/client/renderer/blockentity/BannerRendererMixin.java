package noppes.npcs.mixin.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.banner.BannerModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.blockentity.state.BannerRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.api.mixin.world.level.block.entity.ITileEntityBanner;
import noppes.npcs.client.model.custom.CustomCube;
import noppes.npcs.controllers.FactionController;
import noppes.npcs.controllers.data.Faction;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/** Banners of a faction (or with a flag texture) show the flag texture instead of their patterns. */
@Mixin(value = BannerRenderer.class, priority = 498)
public class BannerRendererMixin {

    @Final @Shadow private SpriteGetter sprites;

    @Shadow private BannerModel bannerModel(BannerBlock.AttachmentType type) { return null; }

    @Unique private static ModelPart npcs$faction_flag;
    /** The flag texture of each banner state being drawn this frame. */
    @Unique private static final Map<BannerRenderState, Identifier> npcs$flags = new WeakHashMap<>();

    @Inject(at = @At("TAIL"), method = "extractRenderState(Lnet/minecraft/world/level/block/entity/BannerBlockEntity;Lnet/minecraft/client/renderer/blockentity/state/BannerRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V")
    private void npcs$extract(BannerBlockEntity tile, BannerRenderState state, float partialTicks, Vec3 cameraPosition,
                              ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress, CallbackInfo ci) {
        Identifier resource = null;
        if (tile instanceof ITileEntityBanner mix) {
            resource = mix.npcs$getResourceFlag();
            if (resource == null) {
                Faction faction = FactionController.instance.getFaction(mix.npcs$getFactionId());
                if (faction != null) { resource = faction.flag; }
            }
        }
        if (resource != null) { npcs$flags.put(state, resource); }
        else { npcs$flags.remove(state); }
    }

    @Inject(at = @At("HEAD"), method = "submit(Lnet/minecraft/client/renderer/blockentity/state/BannerRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", cancellable = true)
    private void npcs$submit(BannerRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        Identifier resource = npcs$flags.get(state);
        if (resource == null) { return; }
        ci.cancel();
        if (npcs$faction_flag == null) { npcs$faction_flag = new ModelPart(Collections.singletonList(CustomCube.createBannerFlag()), new HashMap<>()); }
        poseStack.pushPose();
        poseStack.mulPose(state.transformation);
        // pole and bar as usual, then the faction flag in place of the patterned cloth
        collector.submitModel(bannerModel(state.attachmentType), Unit.INSTANCE, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, Sheets.BANNER_BASE, sprites, 0);
        npcs$faction_flag.xRot = (-0.0125F + 0.01F * Mth.cos(((float) Math.PI * 2F) * state.phase)) * (float) Math.PI;
        npcs$faction_flag.y = -32.0F;
        collector.submitModelPart(npcs$faction_flag, poseStack, RenderTypes.entityCutoutCull(resource), state.lightCoords, OverlayTexture.NO_OVERLAY, null);
        poseStack.popPose();
    }

}
