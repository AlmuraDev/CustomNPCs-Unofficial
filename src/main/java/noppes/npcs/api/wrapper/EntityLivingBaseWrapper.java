package noppes.npcs.api.wrapper;

import java.util.Collection;

import noppes.npcs.api.constants.PotionEffectType;

import net.minecraft.core.Holder;

import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import noppes.npcs.api.CustomNPCsException;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.entity.IEntity;
import noppes.npcs.api.entity.IEntityLiving;
import noppes.npcs.api.entity.data.IMark;
import noppes.npcs.api.entity.data.INpcAttribute;
import noppes.npcs.api.item.IItemStack;
import noppes.npcs.api.wrapper.data.AttributeWrapper;
import noppes.npcs.controllers.data.MarkData;
import noppes.npcs.mixin.world.entity.ai.attributes.IAttributeMapMixin;
import noppes.npcs.mixin.world.entity.ai.attributes.IAttributeSupplierMixin;
import noppes.npcs.util.ValueUtil;

import java.util.*;

public class EntityLivingBaseWrapper<T extends LivingEntity>
        extends EntityWrapper<T>
        implements IEntityLiving<T> {

   public EntityLivingBaseWrapper(T entity) { super(entity); }

   @Override
   public float getHealth() { return entity.getHealth(); }

   @Override
   public void setHealth(float health) { entity.setHealth(health); }

   @Override
   public float getMaxHealth() { return entity.getMaxHealth(); }

   @Override
   public void setMaxHealth(float health) {
      if (!(health < 0.0F)) {
         Objects.requireNonNull(entity.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(health);
      }
   }

   @Override
   public boolean isAttacking() { return entity.getLastHurtByMob() != null; }

   @Override
   public void setAttackTarget(IEntityLiving<T> living) {
      if (living == null) { entity.setLastHurtByMob(null); }
      else { entity.setLastHurtByMob(living.getMCEntity()); }
   }

   @Override
   @SuppressWarnings("unchecked")
   public IEntityLiving<T> getAttackTarget() {
      return (IEntityLiving<T>) Objects.requireNonNull(NpcAPI.Instance()).getIEntity(entity.getLastHurtByMob());
   }

   @Override
   @SuppressWarnings("unchecked")
   public IEntityLiving<T> getLastAttacked() {
      return (IEntityLiving<T>) Objects.requireNonNull(NpcAPI.Instance()).getIEntity(entity.getLastHurtMob());
   }

   @Override
   public int getLastAttackedTime() { return entity.getLastHurtMobTimestamp(); }

   @Override
   public boolean canSeeEntity(IEntity<?> iEntity) { return entity.hasLineOfSight(iEntity.getMCEntity()); }

   @Override
   public void swingMainhand() { entity.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true); }

   @Override
   public void swingOffhand() { entity.swing(InteractionHand.OFF_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true); }

   @SuppressWarnings("unused")
   public void addPotionEffect(String effect, int duration, int strength, boolean hideParticles) {
      addPotionEffect(BuiltInRegistries.MOB_EFFECT.get(Identifier.parse(effect)).map(h -> (Holder<MobEffect>) h).orElse(null), duration, strength, hideParticles);
   }

   @Override
   public void addPotionEffect(int effect, int duration, int strength, boolean hideParticles) {
      addPotionEffect(PotionEffectType.getMCHolder(effect), duration, strength, hideParticles);
   }

   public void addPotionEffect(Holder<MobEffect> p, int duration, int strength, boolean hideParticles) {
      if (p != null) {
         if (!p.value().isInstantaneous()) { duration *= 20; }
         strength = ValueUtil.correctInt(strength, 0, 255);
         duration = ValueUtil.correctInt(duration, 0, 1000000);
         if (duration == 0) { entity.removeEffect(p); }
         else { entity.addEffect(new MobEffectInstance(p, duration, strength, false, hideParticles)); }
      }
   }

   @Override
   public void clearPotionEffects() {
      entity.removeAllEffects();
   }

   @Override
   public int getPotionEffect(int effect) {
      MobEffectInstance pf = entity.getEffect(Objects.requireNonNull(PotionEffectType.getMCHolder(effect)));
      return pf == null ? -1 : pf.getAmplifier();
   }

   @Override
   public IItemStack getMainhandItem() {
      return Objects.requireNonNull(NpcAPI.Instance()).getIItemStack(entity.getMainHandItem());
   }

   @Override
   public void setMainhandItem(IItemStack item) {
      entity.setItemInHand(InteractionHand.MAIN_HAND, item == null ? ItemStack.EMPTY : item.getMCItemStack());
   }

   @Override
   public IItemStack getOffhandItem() {
      return Objects.requireNonNull(NpcAPI.Instance()).getIItemStack(entity.getOffhandItem());
   }

   @Override
   public void setOffhandItem(IItemStack item) {
      entity.setItemInHand(InteractionHand.OFF_HAND, item == null ? ItemStack.EMPTY : item.getMCItemStack());
   }

   @Override
   public IItemStack getArmor(int slot) {
      if (slot < 0 || slot > 3) { throw new CustomNPCsException("Wrong slot id:" + slot); }
      EquipmentSlot s = getSlot(slot);
      if (s == null) { return ItemStackWrapper.AIR;}
      return Objects.requireNonNull(NpcAPI.Instance()).getIItemStack(entity.getItemBySlot(s));
   }

   @Override
   public void setArmor(int slot, IItemStack item) {
      if (slot < 0 || slot > 3) { throw new CustomNPCsException("Wrong slot id:" + slot); }
      EquipmentSlot s = getSlot(slot);
      if (s != null) { entity.setItemSlot(s, item == null ? ItemStack.EMPTY : item.getMCItemStack()); }
   }

   private EquipmentSlot getSlot(int slot) {
      return switch (slot) {
         case 1 -> EquipmentSlot.LEGS;
         case 2 -> EquipmentSlot.CHEST;
         case 3 -> EquipmentSlot.HEAD;
         case 0 -> EquipmentSlot.FEET;
         default -> null;
      };
   }

   @Override
   public float getRotation() { return entity.yBodyRot; }

   @Override
   public void setRotation(float rotation) { entity.yBodyRot = rotation; }

   @Override
   public int getType() { return 5; }

   @Override
   public boolean typeOf(int type) { return type == 5 || super.typeOf(type); }

   @Override
   public boolean isChild() { return entity.isBaby(); }

   @Override
   public IMark addMark(int type) {
      MarkData data = MarkData.get(entity);
      return data.addMark(type);
   }

   @Override
   public void removeMark(IMark mark) {
      MarkData data = MarkData.get(entity);
      data.marks.remove((MarkData.Mark) mark);
      data.syncClients();
   }

   @Override
   public IMark[] getMarks() {
      MarkData data = MarkData.get(entity);
      return data.marks.toArray(new IMark[0]);
   }

   @Override
   public float getMoveForward() { return entity.zza; }

   @Override
   public void setMoveForward(float move) { entity.zza = move; }

   @Override
   public float getMoveStrafing() { return entity.xxa; }

   @Override
   public void setMoveStrafing(float move) { entity.xxa = move; }

   @Override
   public float getMoveVertical() { return entity.yya; }

   @Override
   public void setMoveVertical(float move) { entity.yya = move; }

   // New from Unofficial (BetaZavr)
   @Override
   public INpcAttribute addAttribute(INpcAttribute attribute) {
      if (attribute == null || hasAttribute(attribute)) { return null; }
      if (attribute.getMCBaseAttribute() == null) { return null; }
      AttributeInstance attr = attribute.getMCAttribute();
      // 26.3: the map is keyed by holder; script attributes are direct holders, never synced to clients
      ((IAttributeMapMixin) entity.getAttributes()).getAttributes().put(attr.getAttribute(), attr);
      return attribute;
   }

   @Override
   public INpcAttribute addAttribute(String attributeName, double baseValue, double minValue, double maxValue) {
      if (attributeName == null || attributeName.isEmpty() || hasAttribute(attributeName)) { return null; }
      return addAttribute(new AttributeWrapper(this.entity, attributeName, baseValue, minValue, maxValue));
   }

   @Override
   public boolean hasAttribute(INpcAttribute attribute) {
      return attribute != null && attribute.getMCBaseAttribute() != null
              && ((IAttributeMapMixin) entity.getAttributes()).getAttributes().containsKey(attribute.getMCBaseAttribute());
   }

   private Collection<AttributeInstance> instances() {
      return ((IAttributeMapMixin) entity.getAttributes()).getAttributes().values();
   }

   @Override
   public boolean hasAttribute(String attributeName) {
      for (AttributeInstance attr : instances()) {
         if (attr.getAttribute().value().getDescriptionId().equals(attributeName)) { return true; }
      }
      return false;
   }

   @Override
   public INpcAttribute getIAttribute(String attributeName) {
      for (AttributeInstance attr : instances()) {
         if (attr.getAttribute().value().getDescriptionId().equals(attributeName)) {
            return Objects.requireNonNull(NpcAPI.Instance()).getIAttribute(attr);
         }
      }
      return null;
   }

   @Override
   public String[] getIAttributeNames() {
      List<String> list = new ArrayList<>();
      for (AttributeInstance attr : instances()) { list.add(attr.getAttribute().value().getDescriptionId()); }
      return list.toArray(new String[0]);
   }

   @Override
   public INpcAttribute[] getIAttributes() {
      List<INpcAttribute> list = new ArrayList<>();
      for (AttributeInstance attr : instances()) { list.add(Objects.requireNonNull(NpcAPI.Instance()).getIAttribute(attr)); }
      return list.toArray(new INpcAttribute[0]);
   }

   @Override
   public boolean removeAttribute(INpcAttribute attribute) {
      if (attribute == null || !attribute.isCustom() || !this.hasAttribute(attribute)) { return false; }
      ((IAttributeMapMixin) entity.getAttributes()).getAttributes().remove(attribute.getMCBaseAttribute());
      return true;
   }

   @Override
   public boolean removeAttribute(String attributeName) {
      return this.removeAttribute(getIAttribute(attributeName));
   }

}
