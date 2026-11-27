package noppes.npcs.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * 1.20 drawing calls that 26.3 only offers through a {@link SubmitNodeCollector}: items, block models and text. They
 * use the collector of the pass being drawn ({@link GuiPip#currentCollector}: block entities, GUI scenes); outside
 * one they draw nothing.
 */
public final class WorldDraw {

   private WorldDraw() { }

   private static @Nullable SubmitNodeCollector collector() { return GuiPip.currentCollector; }

   /** 1.20 {@code ItemRenderer.renderStatic(stack, context, light, overlay, pose, buffers, level, seed)}. */
   public static void item(ItemStack stack, ItemDisplayContext context, int light, int overlay, PoseStack pose, @Nullable Level level, int seed) {
      SubmitNodeCollector collector = collector();
      if (collector == null || stack.isEmpty()) { return; }
      ItemStackRenderState state = new ItemStackRenderState();
      Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, stack, context, level, null, seed);
      state.submit(pose, collector, light, overlay, 0);
   }

   /** 1.20 {@code BlockRenderDispatcher.renderSingleBlock(state, pose, buffers, light, overlay)}. */
   public static void block(BlockState blockState, PoseStack pose, int light, int overlay) {
      SubmitNodeCollector collector = collector();
      if (collector == null) { return; }
      BlockModelRenderState state = new BlockModelRenderState();
      Minecraft.getInstance().getBlockModelResolver().update(state, blockState, TntRenderer.BLOCK_DISPLAY_CONTEXT);
      state.submit(pose, collector, light, overlay, 0);
   }

   /** 1.20 {@code Font.drawInBatch(text, x, y, color, shadow, pose, buffers, displayMode, background, light)}. */
   public static void text(Font font, Component text, float x, float y, int color, boolean shadow, PoseStack pose,
                           Font.DisplayMode displayMode, int background, int light) {
      SubmitNodeCollector collector = collector();
      if (collector == null) { return; }
      collector.submitText(pose, x, y, text.getVisualOrderText(), shadow, displayMode, light, color, background, 0);
   }

   public static void text(Font font, String text, float x, float y, int color, boolean shadow, PoseStack pose,
                           Font.DisplayMode displayMode, int background, int light) {
      text(font, Component.literal(text), x, y, color, shadow, pose, displayMode, background, light);
   }

}
