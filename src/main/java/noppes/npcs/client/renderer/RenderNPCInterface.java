package noppes.npcs.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.CustomNpcs;
import noppes.npcs.client.ChatMessages;
import noppes.npcs.controllers.AuctionController;
import noppes.npcs.controllers.data.AuctionHouse;
import noppes.npcs.entity.EntityCustomNpc;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.server.SPacketNpcRarityTitleGet;
import noppes.npcs.roles.RoleAuctioneer;
import noppes.npcs.shared.client.util.ImageDownloadAlt;
import noppes.npcs.shared.client.util.ResourceDownloader;
import noppes.npcs.shared.common.util.LogWriter;
import noppes.npcs.util.Util;

import javax.annotation.Nonnull;

/**
 * Base NPC renderer. 26.3 renders from {@link NpcRenderState}, which carries the NPC, so the 1.20 logic here still
 * reads the NPC: rotations, scale, offset, name/title/rarity label and chat bubbles, skin and tint.
 */
public class RenderNPCInterface<T extends EntityNPCInterface, M extends EntityModel<AvatarRenderState>> extends LivingEntityRenderer<T, AvatarRenderState, M> {

	public static EntityNPCInterface currentNpc;
	/** Player-name skins, looked up once per profile name. */
	private static final Map<String, Supplier<PlayerSkin>> SKINS = new HashMap<>();
	/** URL skins already being downloaded. */
	private static final Set<Identifier> URL_SKINS = new HashSet<>();

	public RenderNPCInterface(Context manager, M model, float shadowRadius) {
		super(manager, model, shadowRadius);
	}

	@Override
	public @Nonnull AvatarRenderState createRenderState() { return new NpcRenderState(); }

	@Override
	public void extractRenderState(@Nonnull T npc, @Nonnull AvatarRenderState renderState, float partialTicks) {
		NpcRenderState state = (NpcRenderState) renderState;
		if (npc.ais.getStandingType() == 3 && !npc.isWalking() && !npc.isInteracting()) {
			npc.yBodyRotO = npc.yBodyRot = (float) npc.ais.orientation;
		}
		super.extractRenderState(npc, state, partialTicks);
		state.npc = npc;
		state.texture = getTextureLocation(npc);
		state.tint = npc.hurtTime <= 0 && npc.deathTime <= 0 ? 0xFF000000 | (npc.display.getTint() & 0xFFFFFF) : -1;
		// 1.20 getBob: NPCs without a living animation stand still
		if (npc.isKilled() || !npc.display.getHasLivingAnimation()) { state.ageInTicks = 0.0F; }
	}

	@Override
	protected float getShadowRadius(@Nonnull AvatarRenderState renderState) {
		NpcRenderState state = (NpcRenderState) renderState;
		EntityNPCInterface npc = state.npc;
		if (npc == null) { return super.getShadowRadius(state); }
		return npc.isKilled() ? 0.0F : npc.getBbWidth() * 0.8F * npc.display.getShadowSize();
	}

	@Override
	public void submit(@Nonnull AvatarRenderState renderState, @Nonnull PoseStack poseStack, @Nonnull SubmitNodeCollector collector, @Nonnull CameraRenderState camera) {
		NpcRenderState state = (NpcRenderState) renderState;
		EntityNPCInterface npc = state.npc;
		if (npc == null) { return; }
		if (npc.isKilled() && npc.stats.hideKilledBody && npc.deathTime > 20) { return; }
		try {
			currentNpc = npc;
			if (model instanceof noppes.npcs.client.model.LegacyModel<?> legacy) { submitLegacy(state, poseStack, collector, camera, legacy); }
			else { super.submit(state, poseStack, collector, camera); }
		}
		catch (Throwable t) { LogWriter.except(t); }
		finally { currentNpc = null; }
	}

	/**
	 * 26.3 LivingEntityRenderer.submit for a {@link noppes.npcs.client.model.LegacyModel}: the same transforms, then the
	 * model's 1.20 animation and drawing into a recording buffer, then the layers and the name.
	 */
	@SuppressWarnings({"unchecked", "rawtypes"})
	protected void submitLegacy(NpcRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, noppes.npcs.client.model.LegacyModel legacy) {
		EntityNPCInterface npc = state.npc;
		poseStack.pushPose();
		if (state.hasPose(net.minecraft.world.entity.Pose.SLEEPING) && state.bedOrientation != null) {
			float headOffset = state.eyeHeight - 0.1F;
			poseStack.translate(-state.bedOrientation.getStepX() * headOffset, 0.0F, -state.bedOrientation.getStepZ() * headOffset);
		}
		float scale = state.scale;
		poseStack.scale(scale, scale, scale);
		setupRotations(state, poseStack, state.bodyRot, scale);
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		scale(state, poseStack);
		poseStack.translate(0.0F, -1.501F, 0.0F);
		legacy.attackTime = state.swingAnimation;
		legacy.riding = state.isPassenger;
		legacy.young = state.isBaby;
		legacy.prepareMobModel(npc, state.walkAnimationPos, state.walkAnimationSpeed, state.partialTick);
		legacy.setupAnim(npc, state.walkAnimationPos, state.walkAnimationSpeed, state.ageInTicks, state.yRot, state.xRot);
		boolean isBodyVisible = isBodyVisible(state);
		boolean forceTransparent = !isBodyVisible && !state.isInvisibleToPlayer;
		net.minecraft.client.renderer.rendertype.RenderType renderType = getRenderType(state, isBodyVisible, forceTransparent, state.appearsGlowing());
		noppes.npcs.client.util.NopBufferSource buffers = new noppes.npcs.client.util.NopBufferSource();
		noppes.npcs.client.util.NopBufferSource previous = noppes.npcs.client.util.NopBufferSource.current;
		noppes.npcs.client.util.NopBufferSource.current = buffers;
		if (renderType != null) {
			int overlay = getOverlayCoords(state, getWhiteOverlayProgress(state));
			int color = net.minecraft.util.ARGB.multiply(forceTransparent ? 654311423 : -1, getModelTint(state));
			legacy.renderToBuffer(poseStack, buffers.getBuffer(renderType), state.lightCoords, overlay,
					net.minecraft.util.ARGB.redFloat(color), net.minecraft.util.ARGB.greenFloat(color), net.minecraft.util.ARGB.blueFloat(color), net.minecraft.util.ARGB.alphaFloat(color));
		}
		if (shouldRenderLayers(state)) {
			for (net.minecraft.client.renderer.entity.layers.RenderLayer<AvatarRenderState, M> layer : layers) {
				layer.submit(poseStack, collector, state.lightCoords, state, state.yRot, state.xRot);
			}
		}
		poseStack.popPose();
		noppes.npcs.client.util.NopBufferSource.current = previous;
		buffers.submit(collector);
		submitNameDisplay(state, poseStack, collector, camera);
	}

	@Override
	protected int getModelTint(@Nonnull AvatarRenderState renderState) {
		NpcRenderState state = (NpcRenderState) renderState; return state.tint; }

	@Override
	protected void submitNameDisplay(@Nonnull AvatarRenderState renderState, @Nonnull PoseStack poseStack, @Nonnull SubmitNodeCollector collector, @Nonnull CameraRenderState camera) {
		NpcRenderState state = (NpcRenderState) renderState;
		EntityNPCInterface npc = state.npc;
		if (npc == null || state.distanceToCameraSq > 512.0d || (!npc.display.showName() && npc.messages == null)) { return; }
		poseStack.pushPose();
		Vec3 renderOffset = getRenderOffset(state);
		poseStack.translate(-renderOffset.x(), -renderOffset.y(), -renderOffset.z());

		String title = npc.display.getTitle();
		if (title.isEmpty() && npc.role instanceof RoleAuctioneer) {
			AuctionHouse auction = AuctionController.getInstance().getAuction(((RoleAuctioneer) npc.role).getAuctionId());
			if (auction != null) { title = Util.instance.getOldFormattedText(Component.translatable(auction.getName())); }
		}
		Minecraft mc = Minecraft.getInstance();
		if (npc.messages instanceof ChatMessages messages) {
			float height = npc.baseSize.height() / 5.0F * npc.display.getSize();
			float offset = npc.getBbHeight() * (1.2F + (npc.display.showName() ? (title.isEmpty() ? 0.15f : 0.25f) : 0.0f));
			poseStack.translate(0.0F, offset, 0.0F);
			messages.submitMessages(poseStack, collector, camera, 0.666667F * height,
					mc.getCameraEntity() != null && npc.isInRange(mc.getCameraEntity(), 4.0D), state.lightCoords, false);
			poseStack.translate(0.0F, -offset, 0.0F);
		}
		if (npc.display.showName()) {
			renderLivingLabel(npc, poseStack, collector, camera, state.lightCoords, title);
		}
		poseStack.popPose();
	}

	protected void renderLivingLabel(EntityNPCInterface npc, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState camera, int light, String title) {
		float scale = npc.baseSize.height() / 5.0F * npc.display.getSize();
		float height = npc.getBbHeight() - 0.06F * scale;
		matrixStack.pushPose();
		Font font = getFont();
		float f2 = 0.01666667F * scale;
		matrixStack.translate(0.0F, height, 0.0F);
		matrixStack.rotate(camera.orientation);
		int color = npc.getFaction().color;
		float f1 = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
		if (npc.isInvisible()) {
			color = (42 << 24) | (color & 0x00FFFFFF);
			f1 /= 2.25f;
		}
		else { color = 0xFF000000 | color; }
		matrixStack.translate(0.0F, scale / 6.5F * 2.0F, 0.0F);
		int backgroundAlpha = (int) (f1 * 255.0F) << 24;
		matrixStack.scale(-f2, -f2, f2);
		float y = 0.0F;
		Minecraft mc = Minecraft.getInstance();
		boolean nearby = mc.getCameraEntity() != null && npc.isInRange(mc.getCameraEntity(), 8.0D);
		boolean showLR = CustomNpcs.ShowLR;
		if (showLR) { Packets.sendServerDelayed(new SPacketNpcRarityTitleGet(npc.getId()), npc, 5000); }
		String rarityTitle = npc.stats.getRarityTitle();
		if ((!title.isEmpty() || (showLR && !rarityTitle.isEmpty())) && nearby) {
			Component component;
			float f3 = 0.6F;
			matrixStack.translate(0.0F, 4.0F, 0.0F);
			matrixStack.scale(f3, f3, f3);
			if (!title.isEmpty()) {
				component = Component.literal("<").append(Component.translatable(title)).append(">");
				collector.submitText(matrixStack, (float)(-font.width(component) / 2), 0.0F, component.getVisualOrderText(), false, DisplayMode.NORMAL, light, color, backgroundAlpha, 0);
			}
			if (showLR && !rarityTitle.isEmpty()) {
				component = Component.translatable(rarityTitle);
				collector.submitText(matrixStack, (float)(-font.width(component) / 2), -27.0F, component.getVisualOrderText(), false, DisplayMode.NORMAL, light, color, backgroundAlpha, 0);
			}
			matrixStack.scale(1.0F / f3, 1.0F / f3, 1.0F / f3);
			y = -9.65F;
		}
		Component name = npc.getName();
		collector.submitText(matrixStack, (float)(-font.width(name) / 2), y, name.getVisualOrderText(), false, DisplayMode.NORMAL, light, color, backgroundAlpha, 0);
		if (nearby) {
			collector.submitText(matrixStack, (float)(-font.width(name) / 2), y, name.getVisualOrderText(), false, DisplayMode.NORMAL, light, color, 0, 0);
		}
		matrixStack.popPose();
	}

	@Override
	protected void setupRotations(@Nonnull AvatarRenderState renderState, @Nonnull PoseStack matrixScale, float bodyRot, float entityScale) {
		NpcRenderState state = (NpcRenderState) renderState;
		EntityNPCInterface npc = state.npc;
		if (npc != null && npc.isAlive()) {
			if (npc.isSleeping()) {
				matrixScale.rotate(Axis.YP.rotationDegrees((float)npc.ais.orientation));
				matrixScale.rotate(Axis.ZP.rotationDegrees(getFlipDegrees()));
				matrixScale.rotate(Axis.YP.rotationDegrees(270.0F));
				return;
			}
			else if (npc.currentAnimation == 7) {
				matrixScale.rotate(Axis.YP.rotationDegrees(270.0F - bodyRot));
				float scale = npc.display.getSize() / 5.0F;
				matrixScale.translate(-scale + ((EntityCustomNpc)npc).modelData.getLegsY() * scale, 0.14F, 0.0F);
				matrixScale.rotate(Axis.ZP.rotationDegrees(270.0F));
				matrixScale.rotate(Axis.YP.rotationDegrees(270.0F));
				return;
			}
		}
		super.setupRotations(state, matrixScale, bodyRot, entityScale);
	}

	@Override
	protected void scale(@Nonnull AvatarRenderState renderState, @Nonnull PoseStack matrixScale) {
		NpcRenderState state = (NpcRenderState) renderState;
		EntityNPCInterface npc = state.npc;
		if (npc == null) { return; }
		float size = npc.display.getSize();
		matrixScale.scale(npc.scaleX / 5.0F * size, npc.scaleY / 5.0F * size, npc.scaleZ / 5.0F * size);
	}

	@Override
	public @Nonnull Vec3 getRenderOffset(@Nonnull AvatarRenderState renderState) {
		NpcRenderState state = (NpcRenderState) renderState;
		EntityNPCInterface npc = state.npc;
		if (npc == null) { return super.getRenderOffset(state); }
		float xOffset = 0.0F;
		float yOffset = npc.currentAnimation == 0 ? npc.ais.bodyOffsetY / 10.0F - 0.5F : 0.0F;
		float zOffset = 0.0F;
		if (npc.isAlive()) {
			if (npc.isSleeping()) {
				float orientationRad = (float) Math.toRadians(npc.ais.orientation);
				xOffset = (float)(Math.cos(orientationRad) * 0.5F);
				zOffset = (float)(-Math.sin(orientationRad) * 0.5F);
				yOffset += 0.0575F;
			}
			else if (npc.currentAnimation != 1 && !npc.isPassenger()) {
				if (npc.isCrouching()) {
					yOffset = (float)((double) yOffset - 0.125D);
				}
			}
			else if (npc instanceof EntityCustomNpc cNpc) {
				yOffset -= 0.3F - cNpc.modelData.getLegsY() * 0.8F;
			}
		}
		return new Vec3(xOffset * (npc.display.getSize() / 5.0F),
				yOffset * (npc.display.getSize() / 5.0F),
				zOffset * (npc.display.getSize() / 5.0F));
	}

	@Override
	public @Nonnull Identifier getTextureLocation(@Nonnull AvatarRenderState renderState) {
		NpcRenderState state = (NpcRenderState) renderState;
		return state.texture != null ? state.texture : DefaultPlayerSkin.getDefaultTexture();
	}

	public @Nonnull Identifier getTextureLocation(T npc) {
		if (npc.display.skinType == 1 && npc.display.playerProfile != null) {
			// 26.3 skins resolve asynchronously; the default skin shows until this profile's arrives
			Supplier<PlayerSkin> skin = SKINS.computeIfAbsent(npc.display.playerProfile.name(),
					n -> Minecraft.getInstance().getSkinManager().createLookup(npc.display.playerProfile, false));
			return skin.get().body().texturePath();
		}
		if (npc.textureLocation == null) {
			if (npc.display.skinType == 0) {
				npc.textureLocation = Identifier.tryParse(npc.display.getSkinTexture());
			}
			else if (npc.display.skinType == 2 && !npc.display.getSkinUrl().isEmpty()) {
				try {
					boolean fixSkin = npc instanceof EntityCustomNpc && ((EntityCustomNpc)npc).modelData.getEntity(npc) == null;
					File file = ResourceDownloader.getUrlFile(npc.display.getSkinUrl(), fixSkin);
					npc.textureLocation = ResourceDownloader.getUrlResourceLocation(npc.display.getSkinUrl(), fixSkin);
					loadSkin(file, npc.textureLocation, npc.display.getSkinUrl(), fixSkin);
				}
				catch (Exception e) { LogWriter.error(e); }
			}
		}
		return npc.textureLocation == null ? DefaultPlayerSkin.getDefaultTexture() : npc.textureLocation;
	}

	private void loadSkin(File file, Identifier resource, String url, boolean fix64) {
		if (URL_SKINS.add(resource)) {
			ResourceDownloader.load(new ImageDownloadAlt(file, url, resource, DefaultPlayerSkin.getDefaultTexture(), fix64, () -> {}));
		}
	}

}
