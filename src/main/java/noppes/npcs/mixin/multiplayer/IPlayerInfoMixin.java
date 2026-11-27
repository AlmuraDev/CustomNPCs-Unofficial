package noppes.npcs.mixin.multiplayer;

import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.function.Supplier;

/** 26.3 player infos look their skin up through a supplier (1.20 kept a texture map). */
@Mixin(value = PlayerInfo.class, priority = 502)
public interface IPlayerInfoMixin {

    @Accessor Supplier<PlayerSkin> getSkinLookup();

    @Accessor void setSkinLookup(Supplier<PlayerSkin> skinLookup);

}
