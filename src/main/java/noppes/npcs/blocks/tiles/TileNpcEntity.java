package noppes.npcs.blocks.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import noppes.npcs.api.wrapper.data.Data;

import javax.annotation.Nonnull;

public class TileNpcEntity extends BlockEntity {

   public Data tempData = new Data();
   public Data storedData = new Data();

   public TileNpcEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   protected void loadAdditional(@javax.annotation.Nonnull net.minecraft.world.level.storage.ValueInput input) {
      CompoundTag compound = noppes.npcs.util.Compat.readAll(input);
      super.loadAdditional(input);
      CompoundTag extraData = compound.getCompoundOrEmpty("CustomNPCsData");
      if (!extraData.isEmpty()) { storedData.setNbt(extraData); }
   }

   protected void saveAdditional(@javax.annotation.Nonnull net.minecraft.world.level.storage.ValueOutput output) {
      CompoundTag compound = new CompoundTag();
      try {
      super.saveAdditional(output);
      compound.put("CustomNPCsData", storedData.getNbt().getMCNBT());
   }
      finally { noppes.npcs.util.Compat.writeAll(output, compound); }
   }

}
