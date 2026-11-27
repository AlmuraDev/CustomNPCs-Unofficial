package noppes.npcs.shared.client.model.util;

import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import noppes.npcs.CustomNpcs;
import org.joml.Vector4f;

import java.util.function.Function;

/**
 * Render types of the 2D item-like models (Model2DRenderer). 1.20 drew them as triangles with its own shader and
 * vertex format; 26.3 draws them with the entity cutout pipeline set to triangles, registered by the client
 * (RegisterRenderPipelinesEvent). The 1.20 OBJ render types here had no users and are gone.
 */
public final class CustomRenderStates {

   public static final Vector4f WHITE = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);

   /** pipeline/entity_cutout drawing triangles. */
   public static final RenderPipeline ENTITY_CUTOUT_TRIANGLES = RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
           .withLocation(Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "pipeline/entity_cutout_triangles"))
           .withShaderDefine("ALPHA_CUTOUT", 0.1F)
           .withShaderDefine("PER_FACE_LIGHTING")
           .withBindGroupLayout(net.minecraft.client.renderer.BindGroupLayouts.SAMPLER1)
           .withCull(false)
           .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
           .build();

   private static final Function<Identifier, RenderType> ENTITY_CUTOUT = Util.memoize(texture -> RenderType.create("nop_entity_cutout",
           RenderSetup.builder(ENTITY_CUTOUT_TRIANGLES).withTexture("Sampler0", texture).useLightmap().useOverlay().createRenderSetup()));

   private CustomRenderStates() { }

   /** A triangle cutout render type for the texture. */
   public static RenderType entityCutout(Identifier location) { return ENTITY_CUTOUT.apply(location); }

   public enum BLEND {
      NORMAL(0),
      ADD(1),
      SUB(2);

      public final int id;

      BLEND(int value) { this.id = value; }

      public int getValue() { return this.id; }
   }

}
