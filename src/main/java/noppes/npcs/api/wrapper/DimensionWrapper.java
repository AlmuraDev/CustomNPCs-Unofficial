package noppes.npcs.api.wrapper;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.dimension.DimensionType;
import noppes.npcs.api.IDimension;

public class DimensionWrapper implements IDimension {

   private final Identifier id;
   private final DimensionType type;

   public DimensionWrapper(Identifier idIn, DimensionType typeIn) {
      id = idIn;
      type = typeIn;
   }

   @Override
   public String getId() {
      return id.toString();
   }

   @Override
   public String getEffectsLocation() {
      // 26.3 dimension types have no effects id; the dimension id names its sky and fog
      return id.toString();
   }

}
