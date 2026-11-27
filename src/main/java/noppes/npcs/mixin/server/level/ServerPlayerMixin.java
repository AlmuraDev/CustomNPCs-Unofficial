package noppes.npcs.mixin.server.level;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.util.GameProfileAlt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(value = ServerPlayer.class, priority = 498)
public class ServerPlayerMixin {

    @Inject(
            method = {"adjustSpawnLocation"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void npcs$fudgeSpawnLocation(ServerLevel level, net.minecraft.core.BlockPos spawnSuggestion, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<net.minecraft.core.BlockPos> ci) {
        // NPC fake players spawn where they are put
        if (GameProfileAlt.isFake(((Player) (Object) this).getGameProfile())) {
            ci.setReturnValue(spawnSuggestion);
        }
    }

}
