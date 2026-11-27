package noppes.npcs.items.custom;

import noppes.npcs.NBTTags;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.api.ICustomElement;
import noppes.npcs.api.INbt;
import noppes.npcs.api.wrapper.NBTWrapper;
import noppes.npcs.util.ValueUtil;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;

public class CustomFood extends Item implements ICustomElement {

    protected final @Nonnull CompoundTag nbtData;
    protected final int itemUseDuration;

    public CustomFood(@Nonnull Item.Properties properties, @Nonnull CompoundTag nbtItem) {
        super(properties);
        nbtData = nbtItem;

        if (NBTTags.has(nbtItem, "UseDuration", 3)) { itemUseDuration = ValueUtil.correctInt(nbtItem.getIntOr("UseDuration", 0), 16, 1200); }
        else { itemUseDuration = 32; }

    }

    @Override
    public int getUseDuration(ItemStack foodStack, LivingEntity user) {
        @Nullable Consumable consumable = foodStack.get(DataComponents.CONSUMABLE);
        // fast food eats in 0.8 s instead of 1.6 s
        return itemUseDuration / (consumable != null && consumable.consumeSeconds() < 1.6F ? 2 : 1);
    }

    @Override
    public String getCustomName() { return nbtData.getStringOr("RegistryName", ""); }

    @Override
    public INbt getCustomNbt() { return new NBTWrapper(nbtData); }

    @Override
    public int getElementType() {
        if (NBTTags.has(nbtData, "ItemType", 1)) { return nbtData.getByteOr("ItemType", (byte) 0); }
        return 6;
    }

    @Override
    public boolean showInCreative() { return !NBTTags.has(nbtData, "ShowInCreative", 1) || nbtData.getBooleanOr("ShowInCreative", false); }

}
