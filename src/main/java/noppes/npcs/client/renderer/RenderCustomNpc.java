package noppes.npcs.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import noppes.npcs.CustomItems;
import noppes.npcs.CustomNpcs;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.client.layer.LayerGlow;
import noppes.npcs.client.layer.LayerHeadwear;
import noppes.npcs.client.layer.LayerNpcCloak;
import noppes.npcs.client.layer.LayerNpcElytra;
import noppes.npcs.client.layer.LayerParts;
import noppes.npcs.client.layer.LayerPreRender;
import noppes.npcs.client.parts.ModelData;
import noppes.npcs.constants.BodyPart;
import noppes.npcs.entity.EntityCustomNpc;

import javax.annotation.Nonnull;

/**
 * Renderer of player-shaped NPCs. 1.20 swapped in another entity's model and layers when the NPC is shown as another
 * entity; 26.3 extracts that entity's own render state and submits it in the NPC's place, then the NPC's name.
 */
public class RenderCustomNpc<T extends EntityCustomNpc, M extends HumanoidModel<AvatarRenderState>>
		extends RenderNPCInterface<T, M> {

	/** While an NPC shown as another entity is submitted: the NPC's skin and that entity's render state. */
	public static net.minecraft.resources.Identifier displaySkin;
	public static net.minecraft.client.renderer.entity.state.EntityRenderState displaySkinState;
	public M npcModel;
	public HumanoidArmorLayer<AvatarRenderState, M, PlayerModel> armorLayer;
	/** The NPC's own layers (1.20 swapped them out while another entity's model was shown). */
	public final List<RenderLayer<AvatarRenderState, M>> npcLayers = new ArrayList<>();

	public RenderCustomNpc(Context manager, M model) {
		super(manager, model, 0.5F);
		npcModel = model;
		add(new CustomHeadLayer<>(this, manager.getModelSet(), manager.getPlayerSkinRenderCache()));
		add(new LayerHeadwear<>(this));
		add(new LayerNpcCloak<>(this));
		add(new LayerNpcElytra<>(manager, this));
		add(new LayerParts<>(this));
		add(new ItemInHandLayer<>(this));
		add(new LayerGlow<>(this));
		armorLayer = new HumanoidArmorLayer<>(this,
				ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, manager.getModelSet(), part -> new PlayerModel(part, false)),
				manager.getEquipmentRenderer());
		add(armorLayer);
	}

	private void add(RenderLayer<AvatarRenderState, M> layer) {
		addLayer(layer);
		npcLayers.add(layer);
	}

	/** 1.20 hideParts: the model data's hidden body parts (called from the model's animation, which runs per NPC). */
	public static void hideParts(HumanoidModel<?> model, EntityCustomNpc npc) {
		ModelData data = ModelData.get(npc);
		model.leftLeg.visible = !data.hiddenParts.contains(BodyPart.LEFT_LEG);
		model.rightLeg.visible = !data.hiddenParts.contains(BodyPart.RIGHT_LEG);
		model.leftArm.visible = !data.hiddenParts.contains(BodyPart.LEFT_ARM);
		model.rightArm.visible = !data.hiddenParts.contains(BodyPart.RIGHT_ARM);
		model.body.visible = !data.hiddenParts.contains(BodyPart.BODY);
		model.head.visible = !data.hiddenParts.contains(BodyPart.HEAD);
		model.hat.visible = !data.hiddenParts.contains(BodyPart.HEAD);
		if (model instanceof PlayerModel playerModel) {
			playerModel.jacket.visible = !data.hiddenParts.contains(BodyPart.BODY);
			playerModel.leftSleeve.visible = !data.hiddenParts.contains(BodyPart.LEFT_ARM);
			playerModel.rightSleeve.visible = !data.hiddenParts.contains(BodyPart.RIGHT_ARM);
			playerModel.leftPants.visible = !data.hiddenParts.contains(BodyPart.LEFT_LEG);
			playerModel.rightPants.visible = !data.hiddenParts.contains(BodyPart.RIGHT_LEG);
		}
	}

	@Override
	public void extractRenderState(@Nonnull T npc, @Nonnull AvatarRenderState renderState, float partialTicks) {
		NpcRenderState state = (NpcRenderState) renderState;
		super.extractRenderState(npc, renderState, partialTicks);
		HumanoidMobRenderer.extractHumanoidRenderState(npc, renderState, partialTicks, itemModelResolver);
		state.rightArmPose = getPose(npc, npc.getMainHandItem());
		state.leftArmPose = getPose(npc, npc.getOffhandItem());
		state.hidden = false;
		if (CustomNpcs.EnableInvisibleNpcs && CustomNpcs.InvisibilityAlgorithm > 0) {
			Player player = Minecraft.getInstance().player;
			if (player != null && !npc.display.isVisibleTo(player) && !player.isSpectator() &&
					player.getMainHandItem().getItem() != CustomItems.wand) { state.hidden = true; }
		}
		state.displayEntity = npc.modelData.getEntity(npc);
		if (state.displayEntity != null) {
			noppes.npcs.client.util.GuiPip.assignPreviewId(state.displayEntity);
			// the shown entity is never ticked: give it the NPC's facing, look and movement (1.20 copied these too)
			LivingEntity shown = state.displayEntity;
			shown.setYRot(npc.getYRot());
			shown.yRotO = npc.yRotO;
			shown.setXRot(npc.getXRot());
			shown.xRotO = npc.xRotO;
			shown.yBodyRot = npc.yBodyRot;
			shown.yBodyRotO = npc.yBodyRotO;
			shown.yHeadRot = npc.yHeadRot;
			shown.yHeadRotO = npc.yHeadRotO;
			shown.tickCount = npc.tickCount;
			shown.walkAnimation.setSpeed(npc.walkAnimation.speed());
			shown.setOnGround(npc.onGround());
			shown.hurtTime = npc.hurtTime;
			shown.deathTime = npc.deathTime;
		}
		state.displayState = state.displayEntity == null ? null : entityRenderDispatcher.extractEntity(state.displayEntity, partialTicks);
	}

	@Override
	public void submit(@Nonnull AvatarRenderState renderState, @Nonnull PoseStack poseStack, @Nonnull SubmitNodeCollector collector, @Nonnull CameraRenderState camera) {
		NpcRenderState state = (NpcRenderState) renderState;
		if (state.hidden || !(state.npc instanceof EntityCustomNpc npc)) { return; }
		if (state.displayState != null && state.displayEntity != null) {
			// shown as another entity: that entity's renderer draws it at the NPC's place and size
			LivingEntity entity = state.displayEntity;
			if (entity instanceof EntityCustomNpc other && other.modelData.getEntity(other) != null) { return; } // no endless nesting
			poseStack.pushPose();
			float size = npc.display.getSize() / 5.0F;
			poseStack.scale(size, size, size);
			// 1.20 drew the entity's model with the NPC's skin (LivingEntityRendererMixin swaps it in)
			displaySkin = state.texture;
			displaySkinState = state.displayState;
			try { entityRenderDispatcher.submit(state.displayState, camera, 0.0D, 0.0D, 0.0D, poseStack, collector); }
			finally {
				displaySkin = null;
				displaySkinState = null;
			}
			poseStack.popPose();
			submitNameDisplay(renderState, poseStack, collector, camera);
			return;
		}
		for (RenderLayer<AvatarRenderState, M> layer : npcLayers) {
			if (layer instanceof LayerPreRender pre) { pre.preRender(npc); }
		}
		super.submit(renderState, poseStack, collector, camera);
	}

	public ArmPose getPose(T npc, ItemStack item) {
		if (NoppesUtilServer.isItemStackNull(item)) {
			return ArmPose.EMPTY;
		} else {
			if (npc.getUseItemRemainingTicks() > 0) {
				ItemUseAnimation enumAction = item.getUseAnimation();
				if (enumAction == ItemUseAnimation.BLOCK) {
					return ArmPose.BLOCK;
				}
				if (enumAction == ItemUseAnimation.BOW) {
					return ArmPose.BOW_AND_ARROW;
				}
			}
			return ArmPose.ITEM;
		}
	}

}
