package noppes.npcs.potions;

import noppes.npcs.NBTTags;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.EventHooks;
import noppes.npcs.api.ICustomElement;
import noppes.npcs.api.INbt;
import noppes.npcs.api.event.CustomPotionEvent;
import noppes.npcs.api.wrapper.NBTWrapper;
import noppes.npcs.constants.EnumScriptType;
import noppes.npcs.shared.common.util.LogWriter;
import noppes.npcs.util.ValueUtil;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.UUID;

// MobEffects; OLD: PotionType
public class CustomMobEffect extends MobEffect implements ICustomElement {

    protected final @Nonnull CompoundTag nbtData;

    @SuppressWarnings("unused")
    public CustomMobEffect(@Nonnull MobEffectCategory category, @Nonnull Identifier location, @Nonnull CompoundTag nbtPotion) {
        super(category, nbtPotion.getIntOr("LiquidColor", 0));
        nbtData = nbtPotion;


        if (NBTTags.has(nbtPotion, "Modifiers", 9)) {
            for (int i = 0; i < nbtPotion.getListOrEmpty("Modifiers").size(); i++) {
                CompoundTag potionModifier = nbtPotion.getListOrEmpty("Modifiers").getCompoundOrEmpty(i);
                try {
                    double d = potionModifier.getDoubleOr("AttributeDefValue", 0.0D);
                    double m = potionModifier.getDoubleOr("AttributeMinValue", 0.0D);
                    double n = potionModifier.getDoubleOr("AttributeMaxValue", 0.0D);
                    // 26.3 modifiers need a registered attribute: the name is looked up (1.20 names like generic.maxHealth too)
                    String attributeName = potionModifier.getStringOr("AttributeName", "");
                    net.minecraft.core.Holder<Attribute> attribute = attributeByName(attributeName);
                    if (attribute == null) {
                        LogWriter.error("Custom potion \"" + getCustomName() + "\": unknown attribute \"" + attributeName + "\" (default " + ValueUtil.correctDouble(d, m, n) + ")");
                        continue;
                    }
                    addAttributeModifier(attribute, location.withSuffix("_" + i), potionModifier.getDoubleOr("Amount", 0.0D),
                            switch (potionModifier.getIntOr("Operation", 0)) {
                                case 1 -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
                                case 2 -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
                                default -> AttributeModifier.Operation.ADD_VALUE;
                            });
                }
                catch (Exception e) { LogWriter.error("Error create or added attribute modifier #" + i + " to custom potion: \"" + getCustomName() + "\"", e); }
            }
        }
    }

    @Nullable static net.minecraft.core.Holder<Attribute> attributeByName(String name) {
        if (name == null || name.isEmpty()) { return null; }
        String id = name;
        if (id.startsWith("generic.") || id.startsWith("player.") || id.startsWith("zombie.") || id.startsWith("horse.")) {
            id = id.substring(id.indexOf('.') + 1).replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
        }
        Identifier key = Identifier.tryParse(id);
        if (key == null) { return null; }
        return net.minecraft.core.registries.BuiltInRegistries.ATTRIBUTE.get(key).orElse(null);
    }

    // client effect rendering is registered by the client proxy (26.3: RegisterClientExtensionsEvent)

    @Override
    public void applyInstantaneousEffect(@Nonnull net.minecraft.server.level.ServerLevel level, @Nullable Entity source, @Nullable Entity indirectSource,
                                        @Nonnull LivingEntity entityLiving, int amplifier, double health) {
        EventHooks.onCustomPotionEvent(new CustomPotionEvent.AffectEntity(this, source, indirectSource,
                entityLiving, amplifier, health), EnumScriptType.POTION_AFFECT);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int step = NBTTags.has(nbtData, "Duration", 3) ? nbtData.getIntOr("Duration", 0) : 10;
        boolean isReady = duration % step == 0;
        if (isReady || duration % 10 == 0) {
            CustomPotionEvent.IsReadyEvent event = new CustomPotionEvent.IsReadyEvent(this, isReady, duration, amplifier);
            EventHooks.onCustomPotionEvent(event, EnumScriptType.POTION_IS_READY);
            isReady = event.isReady;
        }
        return isReady;
    }

    @Override
    public boolean applyEffectTick(@Nonnull net.minecraft.server.level.ServerLevel level, @Nonnull LivingEntity entityLiving, int amplifier) {
        EventHooks.onCustomPotionEvent(new CustomPotionEvent.PerformEffect(this, entityLiving, amplifier), EnumScriptType.POTION_PERFORM);
        return true;
    }

    @Override
    public void onMobRemoved(@Nonnull net.minecraft.server.level.ServerLevel level, @Nonnull LivingEntity entityLivingBaseIn, int amplifier, @Nonnull Entity.RemovalReason reason) {
        super.onMobRemoved(level, entityLivingBaseIn, amplifier, reason);
        EventHooks.onCustomPotionEvent(new CustomPotionEvent.EndEffect(this, entityLivingBaseIn, amplifier), EnumScriptType.POTION_END);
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
