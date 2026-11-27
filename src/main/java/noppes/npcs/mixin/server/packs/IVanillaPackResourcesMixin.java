package noppes.npcs.mixin.server.packs;

import net.minecraft.server.packs.FixedPathPackResources;
import net.minecraft.server.packs.VanillaPackResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 26.3 vanilla resources keep their paths in a FixedPathPackResources (see IFixedPathPackResourcesMixin). */
@Mixin(value = VanillaPackResources.class, priority = 502)
public interface IVanillaPackResourcesMixin {

    @Accessor FixedPathPackResources getFullResources();

}
