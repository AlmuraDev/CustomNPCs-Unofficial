package noppes.npcs.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.neoforged.api.distmarker.Dist;
import noppes.npcs.entity.EntityProjectile;
import org.joml.Matrix3f;
import org.joml.Matrix4f;


public class RenderProjectile<T extends EntityProjectile> extends EntityRenderer<T, RenderProjectile.State> {

	/** 26.3 render state: the projectile itself (extracted and submitted on the render thread). */
	public static class State extends net.minecraft.client.renderer.entity.state.EntityRenderState {
		public EntityProjectile projectile;
		public float partialTicks;
	}

	private org.joml.Quaternionfc cameraRotation = new org.joml.Quaternionf();

	@Override
	public State createRenderState() { return new State(); }

	@Override
	public void extractRenderState(T entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.projectile = entity;
		state.partialTicks = partialTicks;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void submit(State state, PoseStack poseStack, net.minecraft.client.renderer.SubmitNodeCollector collector, net.minecraft.client.renderer.state.level.CameraRenderState camera) {
		super.submit(state, poseStack, collector, camera);
		if (state.projectile == null) { return; }
		cameraRotation = camera.orientation;
		noppes.npcs.client.util.NopBufferSource buffers = new noppes.npcs.client.util.NopBufferSource();
		net.minecraft.client.renderer.SubmitNodeCollector previous = noppes.npcs.client.util.GuiPip.currentCollector;
		noppes.npcs.client.util.GuiPip.currentCollector = collector;
		try { render((T) state.projectile, 0.0F, state.partialTicks, poseStack, buffers, state.lightCoords); }
		finally { noppes.npcs.client.util.GuiPip.currentCollector = previous; }
		buffers.submit(collector);
	}
	

	public boolean renderWithColor = true;
	private static final Identifier ARROW_TEXTURES = Identifier.parse("textures/entity/projectiles/arrow.png");
	private static final Identifier field_110798_h = Identifier.parse("textures/misc/enchanted_glint_item.png") /* 1.20 enchanted_item_glint.png */;

    private boolean crash = false;
    private boolean crash2 = false;

	public RenderProjectile(EntityRendererProvider.Context manager) {
		super(manager);
	}

    public void render(T projectile, float entityYaw, float partialTicks, PoseStack matrixStack, noppes.npcs.client.util.NopBufferSource buffer, int packedLight) {
        Minecraft mc = Minecraft.getInstance();
        matrixStack.pushPose();
        float scale = (float) projectile.getSize() / 10.0F;
        ItemStack item = projectile.getItemDisplay();
        matrixStack.scale(scale, scale, scale);

        if (projectile.isArrow()) {
            //RenderType type = RenderTypes.itemTranslucent(this.getTextureLocation(projectile));

            matrixStack.rotate(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, projectile.yRotO, projectile.getYRot()) - 90.0F));
            matrixStack.rotate(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, projectile.xRotO, projectile.getXRot())));

            float f9 = (float)projectile.arrowShake - partialTicks;
            if (f9 > 0.0F) {
                float f10 = -Mth.sin(f9 * 3.0F) * f9;
                matrixStack.rotate(Axis.ZP.rotationDegrees(f10));
            }

            matrixStack.rotate(Axis.XP.rotationDegrees(45.0F));
            matrixStack.scale(0.05625F, 0.05625F, 0.05625F);
            matrixStack.translate(-4.0D, 0.0D, 0.0D);
            VertexConsumer ivertexbuilder = buffer.getBuffer(RenderTypes.entityCutoutCull(this.getTextureLocation(projectile)));
            PoseStack.Pose matrixstack$entry = matrixStack.last();
            Matrix4f matrix4f = matrixstack$entry.pose();
            Matrix3f matrix3f = matrixstack$entry.normal();
            this.drawVertex(matrix4f, matrix3f, ivertexbuilder, -7, -2, -2, 0.0F, 0.15625F, -1, 0, 0, packedLight);
            this.drawVertex(matrix4f, matrix3f, ivertexbuilder, -7, -2, 2, 0.15625F, 0.15625F, -1, 0, 0, packedLight);
            this.drawVertex(matrix4f, matrix3f, ivertexbuilder, -7, 2, 2, 0.15625F, 0.3125F, -1, 0, 0, packedLight);
            this.drawVertex(matrix4f, matrix3f, ivertexbuilder, -7, 2, -2, 0.0F, 0.3125F, -1, 0, 0, packedLight);
            this.drawVertex(matrix4f, matrix3f, ivertexbuilder, -7, 2, -2, 0.0F, 0.15625F, 1, 0, 0, packedLight);
            this.drawVertex(matrix4f, matrix3f, ivertexbuilder, -7, 2, 2, 0.15625F, 0.15625F, 1, 0, 0, packedLight);
            this.drawVertex(matrix4f, matrix3f, ivertexbuilder, -7, -2, 2, 0.15625F, 0.3125F, 1, 0, 0, packedLight);
            this.drawVertex(matrix4f, matrix3f, ivertexbuilder, -7, -2, -2, 0.0F, 0.3125F, 1, 0, 0, packedLight);

            for(int j = 0; j < 4; ++j) {
                matrixStack.rotate(Axis.XP.rotationDegrees(90.0F));
                this.drawVertex(matrix4f, matrix3f, ivertexbuilder, -8, -2, 0, 0.0F, 0.0F, 0, 1, 0, packedLight);
                this.drawVertex(matrix4f, matrix3f, ivertexbuilder, 8, -2, 0, 0.5F, 0.0F, 0, 1, 0, packedLight);
                this.drawVertex(matrix4f, matrix3f, ivertexbuilder, 8, 2, 0, 0.5F, 0.15625F, 0, 1, 0, packedLight);
                this.drawVertex(matrix4f, matrix3f, ivertexbuilder, -8, 2, 0, 0.0F, 0.15625F, 0, 1, 0, packedLight);
            }
        } else if (projectile.is3D()) {
            matrixStack.rotate(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, projectile.yRotO, projectile.getYRot()) - 180.0F));
            matrixStack.rotate(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, projectile.xRotO, projectile.getXRot())));

            matrixStack.translate(0, -0.125f, 0.25f);
            if (item.getItem() instanceof BlockItem && Block.byItem(item.getItem()).defaultBlockState().getRenderShape() == RenderShape.INVISIBLE){
                matrixStack.translate(0.0F, 0.1875F, -0.3125F);
                matrixStack.rotate(Axis.XP.rotationDegrees(20.0F));
                matrixStack.rotate(Axis.YP.rotationDegrees(45.0F));
                float f8 = 0.375F;
                matrixStack.scale(-f8, -f8, f8);
            }
            if(!crash) {
                try {
                    noppes.npcs.client.util.WorldDraw.item(item, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, packedLight, OverlayTexture.NO_OVERLAY, matrixStack, projectile.level(), 0);
                }
                catch(Throwable e){
                    crash = true;
                }
            }
            else if(!crash2) {//some mods like techguns dont like to be rendered in THIRD_PERSON_RIGHT_HAND so try rendering NONE
                try {
                    noppes.npcs.client.util.WorldDraw.item(item, ItemDisplayContext.NONE, packedLight, OverlayTexture.NO_OVERLAY, matrixStack, projectile.level(), 0);
                }
                catch(Throwable ee){
                    crash2 = true;
                }
            }
            else {
                noppes.npcs.client.util.WorldDraw.item(new ItemStack(Blocks.DIRT), ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, matrixStack, projectile.level(), 0);
            }
        }
        else{
            matrixStack.scale(0.5F, 0.5F, 0.5F);
            matrixStack.rotate(cameraRotation);
            matrixStack.rotate(Axis.YP.rotationDegrees(180.0F));
            //mc.getItemRenderer().renderStatic(item, ItemTransforms.TransformType.NONE);
            noppes.npcs.client.util.WorldDraw.item(item, ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, matrixStack, projectile.level(), 0);

        }
        if (projectile.is3D() && projectile.glows()) {
            //RenderSystem.disableLighting();
        }
        matrixStack.popPose();
        //RenderSystem.enableLighting();
    }

    protected Identifier func_110779_a(EntityProjectile projectile) {
        return projectile.isArrow() ? ARROW_TEXTURES : TextureAtlas.LOCATION_BLOCKS;
    }

	public Identifier getTextureLocation(T par1Entity) {
        return par1Entity.isArrow() ? ARROW_TEXTURES : TextureAtlas.LOCATION_BLOCKS;
	}

    public void drawVertex(Matrix4f matrix, Matrix3f normals, VertexConsumer vertexBuilder, int offsetX, int offsetY, int offsetZ, float textureX, float textureY, int p_229039_9_, int p_229039_10_, int p_229039_11_, int packedLightIn) {
        vertexBuilder.addVertex(matrix, (float)offsetX, (float)offsetY, (float)offsetZ).setColor(255, 255, 255, 255).setUv(textureX, textureY).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLightIn).setNormal(noppes.npcs.client.util.NopBufferSource.normalX(normals, (float)p_229039_9_, (float)p_229039_11_, (float)p_229039_10_), noppes.npcs.client.util.NopBufferSource.normalY(normals, (float)p_229039_9_, (float)p_229039_11_, (float)p_229039_10_), noppes.npcs.client.util.NopBufferSource.normalZ(normals, (float)p_229039_9_, (float)p_229039_11_, (float)p_229039_10_));
    }
}
