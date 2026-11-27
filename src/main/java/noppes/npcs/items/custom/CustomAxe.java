package noppes.npcs.items.custom;

import noppes.npcs.NBTTags;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.registries.BuiltInRegistries;
import noppes.npcs.api.ICustomElement;
import noppes.npcs.api.INbt;
import noppes.npcs.api.wrapper.NBTWrapper;

import javax.annotation.Nonnull;
import java.util.HashMap;
import java.util.Map;

public class CustomAxe extends Item implements ICustomElement {

    protected final @Nonnull CompoundTag nbtData;
    protected final Map<Block, Float> collectionBlocks = new HashMap<>();
    protected final Map<TagKey<Block>, Float> collectionBlockTags = new HashMap<>();

    public CustomAxe(@Nonnull ToolMaterial tier, @Nonnull Properties properties, @Nonnull CompoundTag nbtItem) {
        super(properties.axe(tier, 0.0F, NBTTags.has(nbtItem, "SpeedAttack", 6) ? (float) nbtItem.getDoubleOr("SpeedAttack", 0.0D) : -2.8f));
        nbtData = nbtItem;

        if (NBTTags.has(nbtItem, "CollectionBlocks", 9)) {
            ListTag list = nbtItem.getListOrEmpty("CollectionBlocks");
            for (int i = 0; i < list.size(); i++) {
                CompoundTag nbt = list.getCompoundOrEmpty(i);
                if (NBTTags.has(nbt, "Name", 8)) {
                    Block block = BuiltInRegistries.BLOCK.getValue(Identifier.parse(nbt.getStringOr("Name", "")));
                    if (block != null && NBTTags.has(nbt, "Speed", 5)) {
                        collectionBlocks.put(block, nbt.getFloatOr("Speed", 0.0F));
                    }
                }
            }
        }
        if (NBTTags.has(nbtItem, "CollectionBlockTags", 9)) {
            ListTag list = nbtItem.getListOrEmpty("CollectionBlockTags");
            for (int i = 0; i < list.size(); i++) {
                CompoundTag nbt = list.getCompoundOrEmpty(i);
                if (NBTTags.has(nbt, "Name", 8) && NBTTags.has(nbt, "Speed", 5)) {
                    collectionBlockTags.put(TagKey.create(Registries.BLOCK, Identifier.parse(nbt.getStringOr("Name", ""))),
                            nbt.getFloatOr("Speed", 0.0F));
                }
            }
        }
    }

    @Override
    public float getDestroySpeed(@Nonnull ItemStack stack, @Nonnull BlockState state) {
        for (Map.Entry<Block, Float> entry : collectionBlocks.entrySet()) {
            if (state.is(entry.getKey())) {
                return entry.getValue();
            }
        }
        for (Map.Entry<TagKey<Block>, Float> entry : collectionBlockTags.entrySet()) {
            if (state.is(entry.getKey())) {
                return entry.getValue();
            }
        }
        // vanilla
        return super.getDestroySpeed(stack, state);
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isCorrectToolForDrops(@Nonnull ItemStack stack, @Nonnull BlockState state) {
        for (Map.Entry<Block, Float> entry : collectionBlocks.entrySet()) {
            if (state.is(entry.getKey())) {
                return true;
            }
        }
        // vanilla
        return super.isCorrectToolForDrops(stack, state);
    }

    @Override
    public String getCustomName() { return nbtData.getStringOr("RegistryName", ""); }

    @Override
    public INbt getCustomNbt() { return new NBTWrapper(nbtData); }

    @Override
    public int getElementType() {
        if (NBTTags.has(nbtData, "ItemType", 1)) { return nbtData.getByteOr("ItemType", (byte) 0); }
        return 2;
    }

    @Override
    public boolean showInCreative() { return !NBTTags.has(nbtData, "ShowInCreative", 1) || nbtData.getBooleanOr("ShowInCreative", false); }

}
