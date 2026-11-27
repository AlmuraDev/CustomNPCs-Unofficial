package noppes.npcs.api.wrapper;

import com.google.common.collect.Multimap;
import com.google.gson.JsonParseException;

import java.util.*;
import java.util.Map.Entry;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraft.world.item.WritableBookItem;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import net.minecraft.core.registries.BuiltInRegistries;
import noppes.npcs.CustomNpcs;
import noppes.npcs.NoppesUtilPlayer;
import noppes.npcs.api.CustomNPCsException;
import noppes.npcs.api.INbt;
import noppes.npcs.api.constants.ItemType;
import noppes.npcs.api.entity.IEntity;
import noppes.npcs.api.entity.IMob;
import noppes.npcs.api.entity.data.IData;
import noppes.npcs.api.item.IItemStack;
import noppes.npcs.api.wrapper.data.Data;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.items.ItemScripted;
import org.jetbrains.annotations.NotNull;

public class ItemStackWrapper implements IItemStack {

   protected static final EquipmentSlot[] VALID_EQUIPMENT_SLOTS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   protected static final Identifier key = Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "itemscripteddata");

   /**
    * 1.20 kept a stack's wrapper in a capability; 26.3 stacks have none, so wrappers are cached by stack identity and
    * their data (1.20's capability NBT) lives in the stack's custom data under {@link #DATA_KEY}, which saves, copies
    * and syncs with the stack.
    */
   public static final String DATA_KEY = "CustomNPCsData";
   private static final java.util.Map<ItemStack, ItemStackWrapper> WRAPPERS = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
   public static ItemStackWrapper AIR = new ItemStackWrapper(ItemStack.EMPTY);

   protected final Data tempdata;
   protected final Data storeddata;
   protected IEntity<?> owner = null;

   public final ItemStack item;

   protected ItemStackWrapper(ItemStack stack) {
      if (stack.isEmpty()) {
         tempdata = null;
         storeddata = null;
      } else {
         tempdata = new Data();
         storeddata = new Data();
         storeddata.onChange = this::saveData;
      }
      item = stack;
   }

   @Override
   public IData getTempdata() { return tempdata; }

   @Override
   public IData getStoreddata() { return storeddata; }

   @Override
   public int getStackSize() { return item.getCount(); }

   @Override
   public void setStackSize(int size) {
      if (size > getMaxStackSize()) { throw new CustomNPCsException("Can't set the stack size bigger than Max Stack size"); }
      item.setCount(size);
   }

   @Override
   public void setAttribute(String name, double value) { setAttribute(name, value, -1); }

   /** A 1.20 attribute name ("generic.attack_damage", "minecraft:attack_damage" or a translation key) as a 26.3 attribute. */
   protected static Holder<Attribute> attribute(String name) {
      String path = name;
      if (path.startsWith("attribute.name.")) { path = path.substring("attribute.name.".length()); }
      int dot = path.indexOf('.');
      if (!path.contains(":") && dot >= 0) { path = path.substring(dot + 1); }
      Identifier id = Identifier.tryParse(path);
      if (id == null) { return null; }
      return BuiltInRegistries.ATTRIBUTE.get(id).map(h -> (Holder<Attribute>) h).orElse(null);
   }

   protected static Identifier modifierId(String name) {
      return Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "script/" + name.toLowerCase().replaceAll("[^a-z0-9/._-]", "_"));
   }

   @Override
   public void setAttribute(String name, double value, int slot) {
      if (slot < -1 || slot > 5) { throw new CustomNPCsException("Slot has to be between -1 and 5, given was: " + slot); }
      Holder<Attribute> attribute = attribute(name);
      if (attribute == null) { throw new CustomNPCsException("Unknown attribute: " + name); }
      Identifier id = modifierId(name);
      ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
      for (ItemAttributeModifiers.Entry entry : item.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers()) {
         if (!entry.matches(attribute, id)) { builder.add(entry.attribute(), entry.modifier(), entry.slot()); }
      }
      if (value != 0.0D) {
         EquipmentSlotGroup group = slot < 0 ? EquipmentSlotGroup.ANY : EquipmentSlotGroup.bySlot(EquipmentSlot.values()[slot]);
         builder.add(attribute, new AttributeModifier(id, value, AttributeModifier.Operation.ADD_VALUE), group);
      }
      item.set(DataComponents.ATTRIBUTE_MODIFIERS, builder.build());
   }

   @Override
   public double getAttribute(String name) {
      Holder<Attribute> attribute = attribute(name);
      if (attribute == null) { return 0.0D; }
      for (ItemAttributeModifiers.Entry entry : item.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers()) {
         if (entry.attribute().equals(attribute)) { return entry.modifier().amount(); }
      }
      return 0.0D;
   }

   @Override
   public boolean hasAttribute(String name) {
      Holder<Attribute> attribute = attribute(name);
      if (attribute == null) { return false; }
      Identifier id = modifierId(name);
      for (ItemAttributeModifiers.Entry entry : item.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers()) {
         if (entry.matches(attribute, id)) { return true; }
      }
      return false;
   }

   /** 26.3 enchantments are data: looked up in the current registries. */
   protected static Holder<Enchantment> enchantment(String id) {
      Identifier key = Identifier.tryParse(id);
      if (key == null) { return null; }
      return noppes.npcs.util.Compat.registries().lookupOrThrow(Registries.ENCHANTMENT)
              .get(net.minecraft.resources.ResourceKey.create(Registries.ENCHANTMENT, key)).map(h -> (Holder<Enchantment>) h).orElse(null);
   }

   @Override
   public void addEnchantment(String id, int strenght) {
      Holder<Enchantment> ench = enchantment(id);
      if (ench == null) { throw new CustomNPCsException("Unknown enchant id:" + id); }
      item.enchant(ench, strenght);
   }

   @Override
   public boolean isEnchanted() { return item.isEnchanted(); }

   @Override
   public boolean hasEnchant(String id) {
      Holder<Enchantment> ench = enchantment(id);
      if (ench == null) { throw new CustomNPCsException("Unknown enchant id:" + id); }
      return item.getEnchantments().getLevel(ench) > 0;
   }

   @Override
   public boolean removeEnchant(String id) {
      Holder<Enchantment> ench = enchantment(id);
      if (ench == null) { throw new CustomNPCsException("Unknown enchant id:" + id); }
      if (item.getEnchantments().getLevel(ench) <= 0) { return false; }
      EnchantmentHelper.updateEnchantments(item, mutable -> mutable.removeIf(h -> h.equals(ench)));
      return true;
   }

   @Override
   public boolean isBlock() { return Block.byItem(item.getItem()) != Blocks.AIR; }

   @Override
   public boolean hasCustomName() { return item.has(DataComponents.CUSTOM_NAME); }

   @Override
   public void setCustomName(String name) { item.set(DataComponents.CUSTOM_NAME, Component.translatable(name)); }

   @Override
   public String getDisplayName() { return item.getHoverName().getString(); }

   @Override
   public String getItemName() { return item.getItem().getName(item).getString(); }

   @Override
   public String getName() {
      return Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item.getItem())).toString();
   }

   @Override
   public INbt getNbt() {
      // the stack's custom data as a copy that writes itself back on every change
      CompoundTag compound = noppes.npcs.util.Compat.getOrCreateTag(item);
      return new NBTWrapper(compound, () -> noppes.npcs.util.Compat.setTag(item, compound));
   }

   @Override
   public boolean hasNbt() {
      CompoundTag compound = noppes.npcs.util.Compat.getTag(item);
      return compound != null && !compound.isEmpty();
   }

   @Override
   public ItemStack getMCItemStack() { return item; }

   public static ItemStack MCItem(IItemStack item) { return item == null ? ItemStack.EMPTY : item.getMCItemStack(); }

   @Override
   public void damageItem(int damage, IMob<?> living) {
      if (living != null) {
         item.hurtAndBreak(damage, living.getMCEntity(), EquipmentSlot.MAINHAND);
      }
      else if (item.isDamageableItem()) {
         if (item.getDamageValue() <= damage) {
            item.shrink(1);
            item.setDamageValue(0);
         } else {
            item.setDamageValue(item.getDamageValue() - damage);
         }
      }
   }

   @Override
   public boolean isBook() { return false; }

   @Override
   @SuppressWarnings("deprecation")
   public int getFoodLevel() {
      net.minecraft.world.food.FoodProperties food = item.get(DataComponents.FOOD);
      return food != null ? food.nutrition() : 0;
   }

   @Override
   public IItemStack copy() { return createNew(item.copy()); }

   @Override
   public int getMaxStackSize() { return item.getMaxStackSize(); }

   @Override
   public boolean isDamageable() { return item.isDamageableItem(); }

   @Override
   public int getDamage() { return getItemDamage(); }

   @Override
   public void setDamage(int value) { setItemDamage(value); }

   public int getItemDamage() { return item.getDamageValue(); }

   public void setItemDamage(int value) { item.setDamageValue(value); }

   @Override
   public int getMaxDamage() {
      return item.getMaxDamage();
   }

   @Override
   public INbt getItemNbt() {
      return new NBTWrapper(noppes.npcs.util.Compat.saveStack(item));
   }

   @Override
   public double getAttackDamage() {
      // the held item's attack damage on top of the base 1, as 1.20 reported it (enchantment bonuses need a target in 26.3)
      return item.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY)
              .compute(Attributes.ATTACK_DAMAGE, 0.0D, EquipmentSlot.MAINHAND);
   }

   @Override
   public boolean isEmpty() { return item.isEmpty(); }

   @Override
   public int getType() {
      if (item.getItem() instanceof net.minecraft.world.item.BlockItem bi && bi.getBlock() instanceof net.minecraft.world.level.block.BonemealableBlock
              && item.is(net.minecraft.tags.ItemTags.VILLAGER_PLANTABLE_SEEDS)) { return ItemType.SEEDS.get(); }
      return item.is(net.minecraft.tags.ItemTags.SWORDS) ? ItemType.SWORD.get() : ItemType.NORMAL.get();
   }

   @Override
   public boolean isWearable() {
      for (EquipmentSlot slot : VALID_EQUIPMENT_SLOTS) {
         net.minecraft.world.item.equipment.Equippable equippable = item.get(DataComponents.EQUIPPABLE);
         if (equippable != null && equippable.slot() == slot) { return true; }
      }
      return false;
   }

   /** The stack's wrapper (1.20: its capability). */
   public static ItemStackWrapper of(ItemStack stack) {
      if (stack == null || stack.isEmpty()) { return AIR; }
      return WRAPPERS.computeIfAbsent(stack, s -> {
         ItemStackWrapper wrapper = createNew(s);
         CompoundTag tag = noppes.npcs.util.Compat.getTag(s);
         if (wrapper != AIR && tag != null && tag.contains(DATA_KEY)) { wrapper.setMCNbt(tag.getCompoundOrEmpty(DATA_KEY)); }
         return wrapper;
      });
   }

   /** Writes this wrapper's data into the stack (1.20 saved the capability with the stack). */
   public void saveData() {
      if (item.isEmpty()) { return; }
      CompoundTag data = getMCNbt();
      noppes.npcs.util.Compat.updateTag(item, tag -> {
         if (data.isEmpty()) { tag.remove(DATA_KEY); }
         else { tag.put(DATA_KEY, data); }
      });
   }

   private static ItemStackWrapper createNew(ItemStack item) {
      if (item != null && !item.isEmpty()) {
         if (item.getItem() instanceof ItemScripted) { return new ItemScriptedWrapper(item); }
         if (item.getItem() != Items.WRITTEN_BOOK && item.getItem() != Items.WRITABLE_BOOK && !(item.getItem() instanceof WritableBookItem) && !(item.getItem() instanceof WrittenBookItem)) {
            if (item.has(DataComponents.EQUIPPABLE) && item.get(DataComponents.EQUIPPABLE).slot().isArmor()) { return new ItemArmorWrapper(item); }
            Block block = Block.byItem(item.getItem());
            return block != Blocks.AIR ? new ItemBlockWrapper(item) : new ItemStackWrapper(item);
         }
         return new ItemBookWrapper(item);
      }
      return AIR;
   }

   @Override
   public String[] getLore() {
      // 1.20 returned the lore lines as JSON text
      ItemLore lore = item.get(DataComponents.LORE);
      if (lore == null || lore.lines().isEmpty()) { return new String[0]; }
      List<String> lines = new ArrayList<>();
      for (Component line : lore.lines()) { lines.add(noppes.npcs.util.Compat.componentToJson(line)); }
      return lines.toArray(new String[0]);
   }

   @Override
   public void setLore(String[] lore) {
      if (lore == null || lore.length == 0) {
         item.remove(DataComponents.LORE);
         return;
      }
      List<Component> lines = new ArrayList<>();
      for (String line : lore) {
         // JSON text as 1.20 took it, anything else as a translation key
         String trimmed = line == null ? "" : line.trim();
         lines.add(trimmed.startsWith("{") || trimmed.startsWith("[") || trimmed.startsWith("\"")
                 ? noppes.npcs.util.Compat.componentFromJson(line) : Component.translatable(line));
      }
      item.set(DataComponents.LORE, new ItemLore(lines));
   }

   public CompoundTag serializeNBT() {
      return getMCNbt();
   }

   public void deserializeNBT(CompoundTag nbt) {
      setMCNbt(nbt);
   }

   public CompoundTag getMCNbt() {
      CompoundTag compound = new CompoundTag();
      if (storeddata != null && !storeddata.getNbt().isEmpty()) {
         compound.put("StoredData", storeddata.getNbt().getMCNBT());
      }
      return compound;
   }

   public void setMCNbt(CompoundTag compound) {
      if (storeddata == null) { return; }
      if (compound == null) { storeddata.clear(); }
      else { storeddata.setNbt(compound.getCompoundOrEmpty("StoredData")); }
   }

   @Override
   public void removeNbt() { noppes.npcs.util.Compat.setTag(item, null); }

   @Override
   public boolean compare(IItemStack item, boolean ignoreNBT) {
      if (item == null) { item = AIR; }
      return NoppesUtilPlayer.compareItems(getMCItemStack(), item.getMCItemStack(), false, ignoreNBT);
   }

   // New from Unofficial (BetaZavr)
   @Override
   public IEntity<?> getOwner() { return owner; }

   @Override
   public void setOwner(IEntity<?> iEntity) { owner = iEntity; }

}
