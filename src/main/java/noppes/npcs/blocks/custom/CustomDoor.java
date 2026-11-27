package noppes.npcs.blocks.custom;

import noppes.npcs.NBTTags;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import noppes.npcs.api.ICustomElement;
import noppes.npcs.api.INbt;
import noppes.npcs.api.wrapper.NBTWrapper;

import javax.annotation.Nonnull;

public class CustomDoor extends DoorBlock implements ICustomElement {

    protected final @Nonnull CompoundTag nbtData;

    public CustomDoor(@Nonnull Properties property, @Nonnull BlockSetType setType, @Nonnull CompoundTag nbtBlock) {
        super(setType, property);
        nbtData = nbtBlock;
    }

    @Override
    public boolean isLadder(BlockState state, LevelReader level, BlockPos pos, LivingEntity entity) {
        return NBTTags.has(nbtData, "IsLadder", 1) ? nbtData.getBooleanOr("IsLadder", false) : super.isLadder(state, level, pos, entity);
    }

    
    public boolean isValidSpawn(BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.entity.SpawnPlacementType type, @javax.annotation.Nullable EntityType<?> entityType) {
        return NBTTags.has(nbtData, "IsValidSpawn", 1) ? nbtData.getBooleanOr("IsValidSpawn", false) : true;
    }

    @Override
    public String getCustomName() { return nbtData.getStringOr("RegistryName", ""); }

    @Override
    public INbt getCustomNbt() { return new NBTWrapper(nbtData); }

    @Override
    public int getElementType() {
        if (NBTTags.has(nbtData, "BlockType", 1)) { return nbtData.getByteOr("BlockType", (byte) 0); }
        return 2;
    }

    @Override
    public boolean showInCreative() { return !NBTTags.has(nbtData, "ShowInCreative", 1) || nbtData.getBooleanOr("ShowInCreative", false); }

}
