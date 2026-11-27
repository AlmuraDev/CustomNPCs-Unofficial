package noppes.npcs.blocks.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import noppes.npcs.CustomBlocks;

import javax.annotation.Nonnull;

public class TileMailbox extends TileNpcEntity {

   private int type = 0;

   public TileMailbox(BlockPos pos, BlockState state) { super(CustomBlocks.tile_mailbox, pos, state); }

   public TileMailbox setModel(int typeIn) {
      type = typeIn;
      return this;
   }

   public int getModel() { return type; }

   @Override
   protected void loadAdditional(@javax.annotation.Nonnull net.minecraft.world.level.storage.ValueInput input) {
      CompoundTag compound = noppes.npcs.util.Compat.readAll(input);
      super.loadAdditional(input);
      type = compound.getIntOr("Type", 0);
   }

   @Override
   protected void saveAdditional(@javax.annotation.Nonnull net.minecraft.world.level.storage.ValueOutput output) {
      CompoundTag compound = new CompoundTag();
      try {
      compound.putInt("Type", type);
      super.saveAdditional(output);
   }
      finally { noppes.npcs.util.Compat.writeAll(output, compound); }
   }

}
