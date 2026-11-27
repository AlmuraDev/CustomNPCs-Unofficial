package noppes.npcs.mixin.server.packs;

import net.minecraft.server.packs.FilePackResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 26.3 zip packs keep their file in a shared access object (see ISharedZipFileAccessMixin). */
@Mixin(value = FilePackResources.class, priority = 502)
public interface IFilePackResourcesMixin {

    @Accessor FilePackResources.SharedZipFileAccess getZipFileAccess();

}
