package noppes.npcs.api.wrapper;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import noppes.npcs.api.block.IBlockFluidContainer;

/** A liquid block (26.3 has no IFluidBlock: the block's fluid state carries the fluid). */
public class BlockFluidContainerWrapper extends BlockWrapper implements IBlockFluidContainer {

   public BlockFluidContainerWrapper(Level level, BlockState state, BlockPos pos) {
      super(level, state, pos);
   }

   private FluidState fluid() {
      return level == null ? getMCBlockState().getFluidState() : level.getMCLevel().getFluidState(iPos.blockPos);
   }

   @Override
   public float getFluidPercentage() { return fluid().getOwnHeight(); }

   @Override
   public float getFluidDensity() {
      return level == null ? 0.0f : (float) fluid().getFluidType().getDensity(fluid(), level.getMCLevel(), iPos.blockPos);
   }

   @Override
   public float getFluidTemperature() {
      return level == null ? 0.0f : (float) fluid().getFluidType().getTemperature(fluid(), level.getMCLevel(), iPos.blockPos);
   }

   @Override
   public String getFluidName() {
      Identifier registerName = NeoForgeRegistries.FLUID_TYPES.getKey(fluid().getFluidType());
      return registerName != null ? registerName.toString() : "minecraft:air";
   }

}
