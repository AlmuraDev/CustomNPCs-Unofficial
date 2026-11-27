package noppes.npcs.items.custom;

import net.minecraft.world.InteractionResult;

import noppes.npcs.NBTTags;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import noppes.npcs.CustomNpcs;
import noppes.npcs.NoppesUtilPlayer;
import noppes.npcs.api.ICustomElement;
import noppes.npcs.api.INbt;
import noppes.npcs.api.wrapper.NBTWrapper;

import javax.annotation.Nonnull;

public class CustomFishingRod extends FishingRodItem implements ICustomElement {

    protected final @Nonnull CompoundTag nbtData;
    protected final int fishingLineColor;
    protected final Identifier fishingLineTexture;

    public CustomFishingRod(@Nonnull Item.Properties properties, @Nonnull CompoundTag nbtItem) {
        super(CustomItem.applyCommon(properties, nbtItem, 1));
        nbtData = nbtItem;

        fishingLineColor = NBTTags.has(nbtData, "FishingLineColor", 3) ? nbtData.getIntOr("FishingLineColor", 0) : 0;
        fishingLineTexture = NBTTags.has(nbtData, "FishingHookTexture", 8) ?
                Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "textures/entity/" + nbtData.getStringOr("FishingHookTexture", "") + ".png") : null;
    }

    @Override
    public @Nonnull InteractionResult use(@Nonnull Level level, @Nonnull Player player, @Nonnull InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (player.fishing != null) {
            if (!level.isClientSide()) {
                int i = player.fishing.retrieve(itemstack);
                itemstack.hurtAndBreak(i, player, hand.asEquipmentSlot());
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.NEUTRAL, 1.0F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
            itemstack.causeUseVibration(player, GameEvent.ITEM_INTERACT_FINISH);
        }
        else {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
            if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                // one lure level was 5 seconds; 26.3 counts the reduction in ticks
                int speedBonus = (int)(EnchantmentHelper.getFishingTimeReduction(serverLevel, itemstack, player) * 20.0F) + nbtData.getIntOr("AddSpeedBonus", 0) * 100;
                int luckBonus = EnchantmentHelper.getFishingLuckBonus(serverLevel, itemstack, player) + nbtData.getIntOr("AddLuckBonus", 0);
                net.minecraft.world.entity.projectile.Projectile.spawnProjectile(new FishingHook(player, level, luckBonus, speedBonus), serverLevel, itemstack);
            }
            player.awardStat(Stats.ITEM_USED.get(this));
            itemstack.causeUseVibration(player, GameEvent.ITEM_INTERACT_START);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public String getCustomName() { return nbtData.getStringOr("RegistryName", ""); }

    @Override
    public INbt getCustomNbt() { return new NBTWrapper(nbtData); }

    @Override
    public int getElementType() {
        if (NBTTags.has(nbtData, "ItemType", 1)) { return nbtData.getByteOr("ItemType", (byte) 0); }
        return 8;
    }

    @Override
    public boolean showInCreative() { return !NBTTags.has(nbtData, "ShowInCreative", 1) || nbtData.getBooleanOr("ShowInCreative", false); }

    public int getFishingLineColor() { return fishingLineColor; }

    public Identifier getFishingHookTexture() { return fishingLineTexture; }

}
