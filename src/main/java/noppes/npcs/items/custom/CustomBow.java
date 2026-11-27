package noppes.npcs.items.custom;

import noppes.npcs.NBTTags;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.Projectile;
import noppes.npcs.NoppesUtilPlayer;
import noppes.npcs.api.ICustomElement;
import noppes.npcs.api.INbt;
import noppes.npcs.api.wrapper.NBTWrapper;

import javax.annotation.Nonnull;

public class CustomBow extends BowItem implements ICustomElement {

    protected final @Nonnull CompoundTag nbtData;

    protected final boolean isFlame;
    protected final float critChance;
    protected final double attackDamage;
    protected final float speed;

    public CustomBow(@Nonnull Item.Properties properties, @Nonnull CompoundTag nbtItem) {
        super(CustomItem.applyCommon(properties, nbtItem, 1));
        nbtData = nbtItem;
        isFlame = nbtItem.getBooleanOr("SetFlame", false);

        if (NBTTags.has(nbtItem, "CritChance", 5)) { critChance = nbtItem.getFloatOr("CritChance", 0.0F); }
        else { critChance = 0.0f; }
        if (NBTTags.has(nbtItem, "EntityDamage", 6)) { attackDamage = nbtItem.getDoubleOr("EntityDamage", 0.0D); }
        else { attackDamage = 2.0d; }
        if (NBTTags.has(nbtItem, "DrawstringSpeed", 5)) { speed = nbtItem.getFloatOr("DrawstringSpeed", 0.0F); }
        else { speed = 30.0f; }
    }

    @Override
    protected @Nonnull Projectile createProjectile(@Nonnull Level level, @Nonnull LivingEntity shooter, @Nonnull ItemStack weapon, @Nonnull ItemStack projectile, boolean isCrit) {
        // power, punch and flame enchantments are applied by vanilla; this adds the custom bow settings
        boolean crit = isCrit && (critChance <= 0.0f || critChance > 1.0f || level.getRandom().nextFloat() < critChance);
        Projectile entity = super.createProjectile(level, shooter, weapon, projectile, crit);
        if (entity instanceof AbstractArrow arrow) {
            if (attackDamage > 0.0d) { arrow.setBaseDamage(attackDamage); }
            if (isFlame) { arrow.igniteForSeconds(100.0F); }
        }
        return entity;
    }

    @Override
    public String getCustomName() { return nbtData.getStringOr("RegistryName", ""); }

    @Override
    public INbt getCustomNbt() { return new NBTWrapper(nbtData); }

    @Override
    public int getElementType() {
        if (NBTTags.has(nbtData, "ItemType", 1)) { return nbtData.getByteOr("ItemType", (byte) 0); }
        return 5;
    }

    @Override
    public boolean showInCreative() { return !NBTTags.has(nbtData, "ShowInCreative", 1) || nbtData.getBooleanOr("ShowInCreative", false); }

    public float getSpeed() { return speed; }

}
