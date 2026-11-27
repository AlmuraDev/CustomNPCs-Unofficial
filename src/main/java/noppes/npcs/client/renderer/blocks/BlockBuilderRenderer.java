package noppes.npcs.client.renderer.blocks;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import noppes.npcs.blocks.tiles.TileBuilder;
import noppes.npcs.schematics.Schematic;
import noppes.npcs.schematics.SchematicWrapper;
import org.jetbrains.annotations.NotNull;

public class BlockBuilderRenderer<T extends TileBuilder> extends BlockRendererInterface<T> {

    public static Schematic schematic = null;
    public static BlockPos pos = null;

    public BlockBuilderRenderer(Context dispatcher) { super(dispatcher); }

    public void render(@NotNull T tile, float partialTicks, @NotNull PoseStack matrixStack, @NotNull noppes.npcs.client.util.NopBufferSource buffer, int light, int overlay) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isCreative()) { return; }
        matrixStack.pushPose();
        noppes.npcs.client.util.GuiDraw.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        // 26.3: GUI pipelines set this state: RenderSystem.disableBlend();
        if (tile.getSchematic() == null) {
            drawSelectionBox(matrixStack, buffer, new BlockPos(2, 2, 2));
        }
        else {
            SchematicWrapper schem = tile.getSchematic();
            if (tile.rotation % 2 == 0) {
                drawSelectionBox(matrixStack, buffer, new BlockPos(schem.schema.getWidth(), schem.schema.getHeight(), schem.schema.getLength()));
            } else {
                drawSelectionBox(matrixStack, buffer, new BlockPos(schem.schema.getLength(), schem.schema.getHeight(), schem.schema.getWidth()));
            }
        }
        matrixStack.popPose();
    }

    private void drawSelectionBox(@NotNull PoseStack matrixStack, @NotNull noppes.npcs.client.util.NopBufferSource buffer, BlockPos blockPos) {
        AABB bb = new AABB(0.0D, 0.0D, 0.0D, blockPos.getX(), blockPos.getY(), blockPos.getZ());
        matrixStack.translate(1.0F, 0.0F, 1.0F);
        noppes.npcs.client.util.RenderUtil.renderLineBox(matrixStack, buffer.getBuffer(RenderTypes.lines()), bb, 1.0F, 0.0F, 0.0F, 1.0F);
    }

}
