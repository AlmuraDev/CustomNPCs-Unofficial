package noppes.npcs.items.custom;

import noppes.npcs.NBTTags;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.registries.BuiltInRegistries;
import noppes.npcs.NoppesUtilPlayer;
import noppes.npcs.api.ICustomElement;
import noppes.npcs.api.INbt;
import noppes.npcs.api.wrapper.NBTWrapper;

import javax.annotation.Nonnull;
import java.util.HashMap;
import java.util.Map;

public class CustomItem extends Item implements ICustomElement {

    protected final @Nonnull CompoundTag nbtData;
    protected final Map<Block, Float> collectionBlocks = new HashMap<>();
    protected final Map<TagKey<Block>, Float> collectionBlockTags = new HashMap<>();
    protected final double attackDamage;
    protected final double attackSpeed;

    public CustomItem(@Nonnull Item.Properties properties, @Nonnull CompoundTag nbtItem) {
        super(withAttributes(applyCommon(properties, nbtItem, 10), nbtItem));
        nbtData = nbtItem;

        if (NBTTags.has(nbtItem, "SpeedAttack", 6)) { attackSpeed = nbtItem.getDoubleOr("SpeedAttack", 0.0D); }
        else { attackSpeed = -2.4d; }
        if (NBTTags.has(nbtItem, "EntityDamage", 6)) { attackDamage = nbtItem.getDoubleOr("EntityDamage", 0.0D); }
        else { attackDamage = 0.0f; }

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

    /** 26.3 items carry enchantability and the repair item as components set on the properties. */
    public static Item.Properties applyCommon(Item.Properties properties, CompoundTag nbtItem, int defaultEnchantability) {
        int enchantability = NBTTags.has(nbtItem, "Enchantability", 3) && nbtItem.getIntOr("Enchantability", 0) > 0 ? nbtItem.getIntOr("Enchantability", 0) : defaultEnchantability;
        if (enchantability > 0) { properties.enchantable(enchantability); }
        if (NBTTags.has(nbtItem, "RepairItem", 10)) {
            // only the item id: stacks can't be built while items register, and repair compares items only
            Identifier id = Identifier.tryParse(nbtItem.getCompoundOrEmpty("RepairItem").getStringOr("id", ""));
            if (id != null) { BuiltInRegistries.ITEM.get(id).ifPresent(holder -> properties.repairable(holder.value())); }
        }
        return properties;
    }

    private static Item.Properties withAttributes(Item.Properties properties, CompoundTag nbtItem) {
        double damage = NBTTags.has(nbtItem, "EntityDamage", 6) ? nbtItem.getDoubleOr("EntityDamage", 0.0D) : 0.0D;
        if (damage > 0.0d) {
            double speed = NBTTags.has(nbtItem, "SpeedAttack", 6) ? nbtItem.getDoubleOr("SpeedAttack", 0.0D) : -2.4d;
            properties.attributes(ItemAttributeModifiers.builder()
                    .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, damage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, speed, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                    .build());
        }
        return properties;
    }

    @Override
    public float getDestroySpeed(@Nonnull ItemStack stack, @Nonnull BlockState state) {
        for (Map.Entry<Block, Float> entry : collectionBlocks.entrySet()) {
            if (state.is(entry.getKey())) { return entry.getValue(); }
        }
        for (Map.Entry<TagKey<Block>, Float> entry : collectionBlockTags.entrySet()) {
            if (state.is(entry.getKey())) { return entry.getValue(); }
        }
        // vanilla
        return super.getDestroySpeed(stack, state);
    }

    @Override
    @Deprecated
    public boolean isCorrectToolForDrops(@Nonnull ItemStack stack, @Nonnull BlockState state) {
        for (Map.Entry<Block, Float> entry : collectionBlocks.entrySet()) {
            if (state.is(entry.getKey())) { return true; }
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
        return 0;
    }

    @Override
    public boolean showInCreative() { return !NBTTags.has(nbtData, "ShowInCreative", 1) || nbtData.getBooleanOr("ShowInCreative", false); }

}
