package noppes.npcs.mixin.world.entity.decoration;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.decoration.HangingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = HangingEntity.class, priority = 502)
public interface IHangingEntityMixin {

    /** 26.3 setDirection also sets the rotation and recalculates the bounding box. */
    @Invoker("setDirection") void npcs$setDirection(Direction newDirection);

}
