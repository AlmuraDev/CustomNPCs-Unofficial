package noppes.npcs.client.renderer.items;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import noppes.npcs.CustomNpcs;
import noppes.npcs.client.renderer.blocks.BlockRendererInterface;
import noppes.npcs.client.util.GuiPip;
import noppes.npcs.client.util.NopBufferSource;
import noppes.npcs.items.ItemNpcBlock;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Item models of type {@code customnpcs:legacy_item} (inside a {@code minecraft:special} item model). 1.20 drew these
 * items with a BlockEntityWithoutLevelRenderer: NPC blocks show their block entity model, portal blocks their sky.
 */
public class LegacyItemSpecialRenderer implements SpecialModelRenderer<ItemStack> {

   public static final Identifier ID = Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "legacy_item");

   private static final Map<Block, BlockEntity> TILES = new HashMap<>();
   private static final BlockCustomPortalItemRenderer PORTAL = new BlockCustomPortalItemRenderer();

   private final String kind;

   public LegacyItemSpecialRenderer(String kind) { this.kind = kind; }

   @Override
   public @Nullable ItemStack extractArgument(ItemStack stack) { return stack.copyWithCount(1); }

   @Override
   public void submit(@Nullable ItemStack stack, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, int overlayCoords,
                      boolean hasFoil, int outlineColor) {
      if (stack == null || stack.isEmpty()) { return; }
      NopBufferSource buffers = new NopBufferSource();
      SubmitNodeCollector previous = GuiPip.currentCollector;
      GuiPip.currentCollector = collector;
      try {
         if ("portal".equals(kind)) { PORTAL.renderByItem(stack, ItemDisplayContext.NONE, poseStack, buffers, lightCoords, overlayCoords); }
         else { renderBlockEntity(stack, poseStack, buffers, lightCoords, overlayCoords); }
      }
      finally { GuiPip.currentCollector = previous; }
      buffers.submit(collector);
   }

   /** 1.20 CustomTileEntityItemStackRenderer: the item's block entity drawn by its renderer. */
   @SuppressWarnings({"unchecked", "rawtypes"})
   private static void renderBlockEntity(ItemStack stack, PoseStack poseStack, NopBufferSource buffers, int light, int overlay) {
      if (!(stack.getItem() instanceof ItemNpcBlock item) || !(item.block instanceof BaseEntityBlock entityBlock)) { return; }
      BlockEntity tile = TILES.computeIfAbsent(item.block, b -> entityBlock.newBlockEntity(BlockPos.ZERO, b.defaultBlockState()));
      if (tile == null) { return; }
      BlockEntityRenderer<?, ?> renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(tile);
      if (renderer instanceof BlockRendererInterface legacy) { legacy.render(tile, 0.0F, poseStack, buffers, light, overlay); }
   }

   @Override
   public void getExtents(Consumer<Vector3fc> output) {
      output.accept(new Vector3f(0.0F, 0.0F, 0.0F));
      output.accept(new Vector3f(1.0F, 1.0F, 1.0F));
   }

   public record Unbaked(String kind) implements SpecialModelRenderer.Unbaked<ItemStack> {

      public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
              Codec.STRING.optionalFieldOf("kind", "block_entity").forGetter(Unbaked::kind)
      ).apply(i, Unbaked::new));

      @Override
      public SpecialModelRenderer<ItemStack> bake(SpecialModelRenderer.BakingContext context) { return new LegacyItemSpecialRenderer(kind); }

      @Override
      public MapCodec<Unbaked> type() { return CODEC; }
   }

}
