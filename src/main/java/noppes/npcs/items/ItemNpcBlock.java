package noppes.npcs.items;

import java.util.function.Consumer;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import noppes.npcs.CustomBlocks;

import javax.annotation.Nonnull;

public class ItemNpcBlock extends BlockItem {

   public final Block block;

   public ItemNpcBlock(Block blockIn, Properties builder) {
      super(blockIn, builder);
      block = blockIn;
   }

   // 26.3: the client item extensions are registered in ClientProxy (RegisterClientExtensionsEvent)

}
