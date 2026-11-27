package noppes.npcs.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.Map;

/**
 * A 1.20 entity model that poses and draws itself (custom transforms between parts, parts drawn more than once).
 * 26.3 models only draw their part tree, so these keep 1.20's {@code setupAnim(entity, ...)},
 * {@code prepareMobModel} and {@code renderToBuffer(..., r, g, b, a)} and the NPC renderer calls them itself.
 * The 26.3 part tree is empty.
 */
public abstract class LegacyModel<T extends Entity> extends EntityModel<AvatarRenderState> {

   private static ModelPart emptyRoot() { return new ModelPart(List.of(), Map.of()); }

   /** 1.20 EntityModel state the renderer set before animating. */
   public float attackTime;
   public boolean riding;
   public boolean young;

   protected LegacyModel() { super(emptyRoot()); }

   public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) { }

   public abstract void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch);

   public abstract void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha);

}
