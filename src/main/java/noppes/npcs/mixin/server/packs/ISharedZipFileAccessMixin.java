package noppes.npcs.mixin.server.packs;

import net.minecraft.server.packs.FilePackResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.io.File;
import java.util.zip.ZipFile;

@Mixin(value = FilePackResources.SharedZipFileAccess.class, priority = 502)
public interface ISharedZipFileAccessMixin {

    @Accessor File getFile();

    @Invoker("getOrCreateZipFile") ZipFile invokeGetOrCreateZipFile();

}
