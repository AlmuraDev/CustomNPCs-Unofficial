package noppes.npcs.potions;

import noppes.npcs.NBTTags;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectCategory;
import noppes.npcs.api.ICustomElement;
import noppes.npcs.api.INbt;
import noppes.npcs.api.wrapper.NBTWrapper;
import noppes.npcs.util.ValueUtil;

import javax.annotation.Nonnull;

public class PotionData implements ICustomElement {

    public final @Nonnull Identifier location;
    public final @Nonnull CompoundTag nbtData;

    public final @Nonnull CustomMobEffect EFFECT;
    public CustomPotion POTION;
    public CustomPotion LONG;
    public CustomPotion STRONG;

    public PotionData(@Nonnull Identifier locationIn, @Nonnull CompoundTag nbtPotionIn) {
        location = locationIn;
        nbtData = nbtPotionIn;
        EFFECT = new CustomMobEffect(getMobEffectCategory(nbtData), location, nbtData);

    }

    /** 26.3 effect instances need the effect's holder, so the potions are made once the effect is registered. */
    public void createPotions() {
        if (POTION != null) { return; }
        net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect = net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(EFFECT);
        int delay = nbtData.getBooleanOr("IsInstant", false) ? 0 :
                NBTTags.has(nbtData, "BaseDelay", 3) ? nbtData.getIntOr("BaseDelay", 0) : 200;
        POTION = new CustomPotion(location.getPath(), nbtData, new CustomMobEffectInstance(effect, ValueUtil.correctInt(delay, 20, Integer.MAX_VALUE), location, nbtData));
        LONG = new CustomPotion(location.getPath(), nbtData, new CustomMobEffectInstance(effect, ValueUtil.correctInt(delay * 3, 60, Integer.MAX_VALUE), location, nbtData));
        STRONG = new CustomPotion(location.getPath(), nbtData, new CustomMobEffectInstance(effect, ValueUtil.correctInt(delay / 2, 20, Integer.MAX_VALUE), location, nbtData));

        /*
        // PotionBrewing
        addMix(Potions.AWKWARD, Items.BLAZE_POWDER, POTION);
        addMix(POTION, Items.REDSTONE, LONG);
        addMix(POTION, Items.GLOWSTONE_DUST, STRONG);
        */
    }

    private MobEffectCategory getMobEffectCategory(CompoundTag nbtPotion) {
        return switch (nbtPotion.getStringOr("Category", "").toLowerCase()) {
            case "beneficial" -> MobEffectCategory.BENEFICIAL;
            case "harmful" -> MobEffectCategory.HARMFUL;
            default -> MobEffectCategory.NEUTRAL;
        };
    }

    @Override
    public String getCustomName() { return nbtData.getStringOr("RegistryName", ""); }

    @Override
    public INbt getCustomNbt() { return new NBTWrapper(nbtData); }

    @Override
    public int getElementType() {
        if (NBTTags.has(nbtData, "ItemType", 1)) { return nbtData.getByteOr("ItemType", (byte) 0); }
        return 7;
    }

    @Override
    public boolean showInCreative() { return !NBTTags.has(nbtData, "ShowInCreative", 1) || nbtData.getBooleanOr("ShowInCreative", false); }

}
