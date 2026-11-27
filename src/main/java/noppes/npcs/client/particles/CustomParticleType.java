package noppes.npcs.client.particles;

import noppes.npcs.NBTTags;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import noppes.npcs.api.ICustomElement;
import noppes.npcs.api.INbt;
import noppes.npcs.api.wrapper.NBTWrapper;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;

public class CustomParticleType extends ParticleType<CustomParticleType> implements ParticleOptions, ICustomElement {

    // 26.3 particle options are codecs; a custom type carries no data beyond its registry entry (as SimpleParticleType)
    private final com.mojang.serialization.MapCodec<CustomParticleType> codec = com.mojang.serialization.MapCodec.unit(this::getType);
    private final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, CustomParticleType> streamCodec = net.minecraft.network.codec.StreamCodec.unit(this);

    public final @Nonnull CompoundTag nbtData;

    public CustomParticleType(boolean overrideLimiter, @Nonnull CompoundTag nbtParticle) {
        super(overrideLimiter);
        nbtData = nbtParticle;
    }

    @Override
    public @Nonnull CustomParticleType getType() { return this; }

    @Override
    public @Nonnull com.mojang.serialization.MapCodec<CustomParticleType> codec() { return codec; }

    @Override
    public @Nonnull net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, CustomParticleType> streamCodec() { return streamCodec; }

    public @Nonnull String writeToString() {
        @Nullable Identifier location = BuiltInRegistries.PARTICLE_TYPE.getKey(this);
        return location != null ? location.toString() : "custom_particle";
    }

    @Override
    public String getCustomName() { return nbtData.getStringOr("RegistryName", "").toLowerCase(); }

    @Override
    public INbt getCustomNbt() { return new NBTWrapper(nbtData); }

    @Override
    public int getElementType() { return NBTTags.has(nbtData, "OBJModel", 8) && !nbtData.getStringOr("OBJModel", "").isEmpty() ? 1 : 0; }

    @Override
    public boolean showInCreative() { return false; }

}
