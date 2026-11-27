package noppes.npcs.mixin.world.level.block.entity;

import noppes.npcs.NBTTags;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.api.mixin.world.level.block.entity.ITileEntityBanner;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BannerBlockEntity.class, priority = 498)
public class BannerBlockEntityMixin implements ITileEntityBanner {

    @Shadow @Final @Mutable private DyeColor baseColor;
    @Shadow private BannerPatternLayers patterns;

    @Unique public int npcs$factionId = -1;
    @Unique public Identifier npcs$resourceFlag = null;

    @Override
    public int npcs$getFactionId() { return npcs$factionId; }

    @Override
    public void npcs$setFactionId(int newFactionId) {
        if (newFactionId < 0) { newFactionId = -1; }
        npcs$factionId = newFactionId;
        if (npcs$factionId > -1) { npcs$clearMain(); }
    }

    @Override
    public Identifier npcs$getResourceFlag() { return npcs$resourceFlag; }

    @Override
    public void npcs$setResourceFlag(Identifier newResourceFlag) {
        npcs$resourceFlag = newResourceFlag;
        if (npcs$resourceFlag != null) { npcs$clearMain(); }
    }

    /**
     * @author BetaZavr
     * @reason Added faction ID for flag display
     */
    @Inject(method = "loadAdditional", at = @At("TAIL"))
    public void npcs$load(ValueInput input, CallbackInfo ci) {
        boolean needClear = false;
        int factionId = input.getIntOr("FactionID", -1);
        if (factionId > -1) {
            npcs$factionId = factionId;
            needClear = true;
        }
        String flag = input.getStringOr("FlagResource", "");
        if (!flag.isEmpty()) {
            npcs$resourceFlag = Identifier.parse(NoppesUtilServer.validLocation(flag));
            needClear = true;
        }
        if (needClear) { npcs$clearMain(); }
    }

    /**
     * @author BetaZavr
     * @reason Added faction ID for flag display
     */
    @Inject(method = "saveAdditional", at = @At("TAIL"))
    public void npcs$saveAdditional(ValueOutput output, CallbackInfo ci) {
        output.putInt("FactionID", npcs$factionId);
        if (npcs$resourceFlag != null) { output.putString("FlagResource", npcs$resourceFlag.toString()); }
    }

    @Unique
    private void npcs$clearMain() {
        baseColor = DyeColor.WHITE;
        patterns = BannerPatternLayers.EMPTY;
    }

}
