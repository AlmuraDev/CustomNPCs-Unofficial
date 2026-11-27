package noppes.npcs.client.renderer.blocks;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import noppes.npcs.blocks.BlockCarpentryBench;
import noppes.npcs.blocks.tiles.TileBlockAnvil;
import noppes.npcs.client.model.blocks.ModelCarpentryBench;

public class BlockCarpentryBenchRenderer extends BlockRendererInterface<TileBlockAnvil> {

	private final ModelCarpentryBench model = new ModelCarpentryBench();
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("customnpcs", "textures/models/carpentrybench.png");
	private static final RenderType type = RenderTypes.entityCutoutCull(TEXTURE);

	public BlockCarpentryBenchRenderer(BlockEntityRendererProvider.Context dispatcher) {
		super(dispatcher);
		
	}

	@Override
	public void render(TileBlockAnvil te, float partialTicks, PoseStack matrixStack, noppes.npcs.client.util.NopBufferSource buffer, int light, int overlay) {
		int rotation = 0;
		if(te.getBlockPos() != BlockPos.ZERO){
			rotation = te.getBlockState().getValue(BlockCarpentryBench.ROTATION);
		}
		matrixStack.pushPose();
		// 26.3: GUI pipelines set this state: RenderSystem.disableBlend();
		//RenderSystem.enableLighting();
		matrixStack.translate((float) 0.5f, (float) 1.4f, (float) 0.5f);
		matrixStack.scale(0.95f, 0.95f, 0.95f);
		matrixStack.rotate(Axis.ZP.rotationDegrees(180));
		matrixStack.rotate(Axis.YP.rotationDegrees(90 * rotation));
		model.renderToBuffer(matrixStack, buffer.getBuffer(type), light, overlay, 1, 1, 1, 1);
		matrixStack.popPose();
	}
}
