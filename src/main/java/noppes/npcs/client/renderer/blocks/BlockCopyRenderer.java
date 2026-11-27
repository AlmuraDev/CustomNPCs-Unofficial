package noppes.npcs.client.renderer.blocks;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import noppes.npcs.CustomBlocks;
import noppes.npcs.blocks.tiles.TileCopy;
import noppes.npcs.schematics.Schematic;

public class BlockCopyRenderer extends BlockRendererInterface<TileCopy>{

	// made on first draw: item components aren't bound when renderers are created
	private static ItemStack item;
	public static Schematic schematic = null;
	public static BlockPos pos = null;

    public BlockCopyRenderer(BlockEntityRendererProvider.Context dispatcher) { super(dispatcher); }

    @Override
	public void render(TileCopy tile, float partialTicks, PoseStack matrixStack, noppes.npcs.client.util.NopBufferSource buffer, int light, int overlay) {
        matrixStack.pushPose();
        noppes.npcs.client.util.GuiDraw.setColor(1, 1, 1, 1);

        //RenderHelper.enableStandardItemLighting();
        // 26.3: GUI pipelines set this state: RenderSystem.disableBlend();
        drawSelectionBox(matrixStack, buffer, new BlockPos(tile.width, tile.height, tile.length));
        matrixStack.translate(0.5f, 0.5f, 0.5f);
        matrixStack.rotate(Axis.YP.rotationDegrees(180));
		if (item == null) { item = new ItemStack(CustomBlocks.copy); }
		noppes.npcs.client.util.WorldDraw.item(item, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, matrixStack, null, 0);
        matrixStack.popPose();
	}

	
    public void drawSelectionBox(PoseStack matrixStack, noppes.npcs.client.util.NopBufferSource buffer, BlockPos pos){
        AABB bb = new AABB(0.0D, 0.0D, 0.0D, pos.getX(), pos.getY(), pos.getZ());
        matrixStack.translate(0.001f, 0.001f, 0.001f);
        noppes.npcs.client.util.RenderUtil.renderLineBox(matrixStack, buffer.getBuffer(RenderTypes.lines()), bb, 1, 0, 0, 1);
    }
}
