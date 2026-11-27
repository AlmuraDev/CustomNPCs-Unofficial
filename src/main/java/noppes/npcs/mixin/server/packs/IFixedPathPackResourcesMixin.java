package noppes.npcs.mixin.server.packs;

import net.minecraft.server.packs.FixedPathPackResources;
import net.minecraft.server.packs.PackType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@Mixin(value = FixedPathPackResources.class, priority = 502)
public interface IFixedPathPackResourcesMixin {

    @Accessor Map<PackType, List<Path>> getPathsForType();

}
