package noppes.npcs.potions;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import javax.annotation.Nonnull;

// MobEffectInstance; OLD: PotionEffect
public class CustomMobEffectInstance extends MobEffectInstance {

    protected final @Nonnull CompoundTag nbtData;
    protected final @Nonnull Identifier location;

    public CustomMobEffectInstance(net.minecraft.core.Holder<MobEffect> effect, int durationIn, @Nonnull Identifier name, @Nonnull CompoundTag nbtPotion) {
        super(effect, durationIn);
        nbtData = nbtPotion;
        location = name;
    }

    public Identifier getName() { return location; }

}
