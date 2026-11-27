package noppes.npcs.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import javax.annotation.Nullable;
import java.util.function.Consumer;

/** 1.20 calls that 26.3 dropped, kept as one-liners so the 1.20 code reads the same. */
public final class Compat {

   private Compat() { }

   // ItemStack NBT: 26.3 keeps it in the minecraft:custom_data component

   /** A copy of the stack's custom data, or null when it has none (1.20 getTag). Changes need setTag. */
   public static @Nullable CompoundTag getTag(ItemStack stack) {
      CustomData data = stack.get(DataComponents.CUSTOM_DATA);
      return data == null ? null : data.copyTag();
   }

   public static boolean hasTag(ItemStack stack) { return stack.has(DataComponents.CUSTOM_DATA); }

   /** Replaces the stack's custom data; null or empty removes it. */
   public static void setTag(ItemStack stack, @Nullable CompoundTag tag) {
      if (tag == null || tag.isEmpty()) { stack.remove(DataComponents.CUSTOM_DATA); }
      else { stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag)); }
   }

   /** Edits the stack's custom data in place (1.20 getOrCreateTag + changes). */
   public static void updateTag(ItemStack stack, Consumer<CompoundTag> changes) {
      CustomData.update(DataComponents.CUSTOM_DATA, stack, changes);
   }

   /** The stack's custom data or a new tag; write it back with setTag. */
   public static CompoundTag getOrCreateTag(ItemStack stack) {
      CompoundTag tag = getTag(stack);
      return tag == null ? new CompoundTag() : tag;
   }

   /** 1.20 BlockItem.getBlockEntityData(stack) ("BlockEntityTag"): a copy of the stack's block entity data, or null. */
   public static @Nullable CompoundTag getBlockEntityData(ItemStack stack) {
      net.minecraft.world.item.component.TypedEntityData<net.minecraft.world.level.block.entity.BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
      return data == null ? null : data.copyTagWithoutId();
   }

   /** Edits the stack's block entity data (1.20 "BlockEntityTag"), applied to the block entity when it is placed. */
   public static void updateBlockEntityData(ItemStack stack, net.minecraft.world.level.block.entity.BlockEntityType<?> type, Consumer<CompoundTag> changes) {
      CompoundTag tag = getBlockEntityData(stack);
      if (tag == null) { tag = new CompoundTag(); }
      changes.accept(tag);
      stack.set(DataComponents.BLOCK_ENTITY_DATA, net.minecraft.world.item.component.TypedEntityData.of(type, tag));
   }

   // Permissions: 26.3 replaced operator levels with permission sets

   public static Permission permissionLevel(int level) {
      return switch (level) {
         case 0, 1 -> Permissions.COMMANDS_MODERATOR;
         case 2 -> Permissions.COMMANDS_GAMEMASTER;
         case 3 -> Permissions.COMMANDS_ADMIN;
         default -> Permissions.COMMANDS_OWNER;
      };
   }

   /** 1.20 hasPermission(level) for players and command sources. */
   public static boolean hasPermission(net.minecraft.server.permissions.PermissionSetSupplier source, int level) {
      if (level <= 0) { return true; }
      PermissionSet set = source.permissions();
      return set != null && set.hasPermission(permissionLevel(level));
   }

   public static boolean hasPermission(net.minecraft.world.entity.player.Player player, int level) {
      if (level <= 0) { return true; }
      PermissionSet set = player.permissions();
      return set != null && set.hasPermission(permissionLevel(level));
   }

   // Entity

   /** 1.20 cleared swingTime/attackAnim/swinging; 26.3 keeps a private swing state, so a fresh one stops the swing. */
   public static void stopSwing(net.minecraft.world.entity.LivingEntity entity) {
      try {
         java.lang.reflect.Field field = net.minecraft.world.entity.LivingEntity.class.getDeclaredField("swingState");
         field.setAccessible(true);
         java.lang.reflect.Constructor<?> constructor = field.getType().getDeclaredConstructor();
         constructor.setAccessible(true);
         field.set(entity, constructor.newInstance());
      }
      catch (ReflectiveOperationException | RuntimeException ignored) { }
   }

   /** 1.20 noppes.npcs.util.Compat.getSharedSpawnPos(Level): the level's respawn point. */
   public static net.minecraft.core.BlockPos getSharedSpawnPos(net.minecraft.world.level.Level level) {
      return level.getRespawnData().globalPos().pos();
   }

   public static float getSharedSpawnAngle(net.minecraft.world.level.Level level) { return level.getRespawnData().yaw(); }

   /** 1.20 "is an ArmorItem": the stack is worn in an armor slot. */
   public static boolean isArmor(ItemStack stack) {
      net.minecraft.world.item.equipment.Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
      return equippable != null && equippable.slot().isArmor();
   }

   /** The armor slot a stack is worn in, or null. */
   public static @Nullable net.minecraft.world.entity.EquipmentSlot armorSlot(ItemStack stack) {
      net.minecraft.world.item.equipment.Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
      return equippable != null && equippable.slot().isArmor() ? equippable.slot() : null;
   }

   public static @Nullable MinecraftServer getServer(Entity entity) { return entity.level().getServer(); }

   // Entity and block entity saves: 26.3 hands out ValueInput/ValueOutput; Custom NPCs keeps its CompoundTag code

   /** Every key of the map being read or written, as one flat CompoundTag (no nesting, same layout as 1.20). */
   public static final com.mojang.serialization.MapCodec<CompoundTag> WHOLE_TAG = new com.mojang.serialization.MapCodec<>() {
      @Override
      public <T> java.util.stream.Stream<T> keys(com.mojang.serialization.DynamicOps<T> ops) { return java.util.stream.Stream.empty(); }

      @Override
      public <T> com.mojang.serialization.DataResult<CompoundTag> decode(com.mojang.serialization.DynamicOps<T> ops, com.mojang.serialization.MapLike<T> input) {
         CompoundTag tag = new CompoundTag();
         input.entries().forEach(pair -> ops.getStringValue(pair.getFirst()).result()
                 .ifPresent(key -> tag.put(key, ops.convertTo(net.minecraft.nbt.NbtOps.INSTANCE, pair.getSecond()))));
         return com.mojang.serialization.DataResult.success(tag);
      }

      @Override
      public <T> com.mojang.serialization.RecordBuilder<T> encode(CompoundTag tag, com.mojang.serialization.DynamicOps<T> ops, com.mojang.serialization.RecordBuilder<T> prefix) {
         for (String key : tag.keySet()) {
            net.minecraft.nbt.Tag value = tag.get(key);
            if (value != null) { prefix.add(key, net.minecraft.nbt.NbtOps.INSTANCE.convertTo(ops, value)); }
         }
         return prefix;
      }
   };

   /** Everything in a save being read, as a CompoundTag. */
   public static CompoundTag readAll(net.minecraft.world.level.storage.ValueInput input) {
      return input.read(WHOLE_TAG).orElseGet(CompoundTag::new);
   }

   /** Writes every key of tag into a save at its top level. */
   public static void writeAll(net.minecraft.world.level.storage.ValueOutput output, CompoundTag tag) {
      output.store(WHOLE_TAG, tag);
   }

   // Packet buffers: every Custom NPCs payload is read and written with a RegistryFriendlyByteBuf

   private static net.minecraft.network.RegistryFriendlyByteBuf registryBuf(net.minecraft.network.FriendlyByteBuf buf) {
      if (buf instanceof net.minecraft.network.RegistryFriendlyByteBuf r) { return r; }
      return new net.minecraft.network.RegistryFriendlyByteBuf(buf, registries(), net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE);
   }

   public static void writeComponent(net.minecraft.network.FriendlyByteBuf buf, net.minecraft.network.chat.Component component) {
      net.minecraft.network.chat.ComponentSerialization.TRUSTED_STREAM_CODEC.encode(registryBuf(buf), component);
   }

   public static net.minecraft.network.chat.Component readComponent(net.minecraft.network.FriendlyByteBuf buf) {
      return net.minecraft.network.chat.ComponentSerialization.TRUSTED_STREAM_CODEC.decode(registryBuf(buf));
   }

   public static void writeItem(net.minecraft.network.FriendlyByteBuf buf, ItemStack stack) {
      ItemStack.OPTIONAL_STREAM_CODEC.encode(registryBuf(buf), stack == null ? ItemStack.EMPTY : stack);
   }

   public static ItemStack readItem(net.minecraft.network.FriendlyByteBuf buf) {
      return ItemStack.OPTIONAL_STREAM_CODEC.decode(registryBuf(buf));
   }

   // NBT files (26.3 takes paths and a size accounter)

   public static CompoundTag readCompressed(java.io.File file) throws java.io.IOException {
      return net.minecraft.nbt.NbtIo.readCompressed(file.toPath(), net.minecraft.nbt.NbtAccounter.unlimitedHeap());
   }

   public static CompoundTag readCompressed(java.io.InputStream stream) throws java.io.IOException {
      return net.minecraft.nbt.NbtIo.readCompressed(stream, net.minecraft.nbt.NbtAccounter.unlimitedHeap());
   }

   public static void writeCompressed(CompoundTag tag, java.io.File file) throws java.io.IOException {
      net.minecraft.nbt.NbtIo.writeCompressed(tag, file.toPath());
   }

   public static void writeCompressed(CompoundTag tag, java.io.OutputStream stream) throws java.io.IOException {
      net.minecraft.nbt.NbtIo.writeCompressed(tag, stream);
   }

   public static CompoundTag readNbt(java.io.DataInput input) throws java.io.IOException {
      return net.minecraft.nbt.NbtIo.read(input, net.minecraft.nbt.NbtAccounter.unlimitedHeap());
   }

   public static void writeNbt(CompoundTag tag, java.io.DataOutput output) throws java.io.IOException {
      net.minecraft.nbt.NbtIo.write(tag, output);
   }

   public static CompoundTag readNbt(java.io.File file) throws java.io.IOException {
      return net.minecraft.nbt.NbtIo.read(file.toPath());
   }

   public static void writeNbt(CompoundTag tag, java.io.File file) throws java.io.IOException {
      net.minecraft.nbt.NbtIo.write(tag, file.toPath());
   }

   // Events: 1.20 IEventBus.post returned whether the event was cancelled

   public static boolean post(net.neoforged.bus.api.IEventBus bus, net.neoforged.bus.api.Event event) {
      bus.post(event);
      return event instanceof net.neoforged.bus.api.ICancellableEvent c && c.isCanceled();
   }

   // Tags, names and levels

   /** 1.20 Tag.getAsString(): a string tag's text, any other tag's SNBT. */
   public static String tagString(net.minecraft.nbt.Tag tag) {
      if (tag == null) { return ""; }
      return tag instanceof net.minecraft.nbt.StringTag(String value) ? value : tag.toString();
   }

   public static boolean hasCustomName(ItemStack stack) { return stack.has(DataComponents.CUSTOM_NAME); }

   /** 1.20 ItemStack.setHoverName: null removes the custom name. */
   public static ItemStack setCustomName(ItemStack stack, @Nullable net.minecraft.network.chat.Component name) {
      if (name == null) { stack.remove(DataComponents.CUSTOM_NAME); }
      else { stack.set(DataComponents.CUSTOM_NAME, name); }
      return stack;
   }

   /** 1.20 Level.dimensionTypeId(): the key of the level's dimension type. */
   public static net.minecraft.resources.ResourceKey<net.minecraft.world.level.dimension.DimensionType> dimensionTypeId(net.minecraft.world.level.Level level) {
      return level.dimensionTypeRegistration().unwrapKey().orElse(net.minecraft.world.level.dimension.BuiltinDimensionTypes.OVERWORLD);
   }

   // Registries: 26.3 needs them to read and write stacks, components and block entities

   /** The running server's registries, else the client's (in a client-only holder), else the built-in ones. */
   public static net.minecraft.core.RegistryAccess registries() {
      if (noppes.npcs.CustomNpcs.Server != null) { return noppes.npcs.CustomNpcs.Server.registryAccess(); }
      if (net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT) {
         net.minecraft.core.RegistryAccess client = ClientRegistries.get();
         if (client != null) { return client; }
      }
      return net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(net.minecraft.core.registries.BuiltInRegistries.REGISTRY);
   }

   private static final class ClientRegistries {
      static net.minecraft.core.RegistryAccess get() {
         net.minecraft.client.multiplayer.ClientLevel level = net.minecraft.client.Minecraft.getInstance().level;
         return level == null ? null : level.registryAccess();
      }
   }

   /** 1.20 ItemStack.save(CompoundTag); an empty stack saves as an empty tag. */
   /** A saved stack of one item without making an ItemStack (usable before item components are bound). */
   public static CompoundTag stackTag(net.minecraft.world.level.ItemLike item) {
      CompoundTag tag = new CompoundTag();
      tag.putString("id", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item.asItem()).toString());
      tag.putInt("count", 1);
      return tag;
   }

   public static CompoundTag saveStack(ItemStack stack) {
      if (stack == null || stack.isEmpty()) { return new CompoundTag(); }
      return (CompoundTag) ItemStack.CODEC.encodeStart(registries().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), stack)
              .result().orElseGet(CompoundTag::new);
   }

   /** 1.20 ContainerHelper.saveAllItems(tag, items): an "Items" list of slotted stacks. */
   public static CompoundTag saveItems(CompoundTag tag, net.minecraft.core.NonNullList<ItemStack> items) {
      net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
      for (int i = 0; i < items.size(); i++) {
         ItemStack stack = items.get(i);
         if (stack.isEmpty()) { continue; }
         CompoundTag entry = saveStack(stack);
         entry.putByte("Slot", (byte) i);
         list.add(entry);
      }
      tag.put("Items", list);
      return tag;
   }

   /** 1.20 ContainerHelper.loadAllItems(tag, items). */
   public static void loadItems(CompoundTag tag, net.minecraft.core.NonNullList<ItemStack> items) {
      net.minecraft.nbt.ListTag list = tag.getListOrEmpty("Items");
      for (int i = 0; i < list.size(); i++) {
         CompoundTag entry = list.getCompoundOrEmpty(i);
         int slot = entry.getByteOr("Slot", (byte) 0) & 255;
         if (slot < items.size()) { items.set(slot, loadStack(entry)); }
      }
   }

   /** 1.20 ItemStack.of(CompoundTag); anything unreadable is an empty stack. */
   public static ItemStack loadStack(CompoundTag tag) {
      if (tag == null || tag.isEmpty()) { return ItemStack.EMPTY; }
      var context = registries().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
      java.util.Optional<ItemStack> stack = ItemStack.OPTIONAL_CODEC.parse(context, tag).result();
      if (stack.isPresent()) { return stack.get(); }
      CompoundTag upgraded = upgradeLegacyStack(tag);
      if (upgraded == null) { return ItemStack.EMPTY; }
      stack = ItemStack.OPTIONAL_CODEC.parse(context, upgraded).result();
      if (stack.isPresent()) { return stack.get(); }
      upgraded.remove("components"); // keep at least the item and count when some converted data doesn't parse
      return ItemStack.OPTIONAL_CODEC.parse(context, upgraded).result().orElse(ItemStack.EMPTY);
   }

   /** 1.12 numeric enchantment ids (1.13 made them names). */
   private static final java.util.Map<Integer, String> LEGACY_ENCHANTMENTS = java.util.Map.ofEntries(
           java.util.Map.entry(0, "protection"), java.util.Map.entry(1, "fire_protection"), java.util.Map.entry(2, "feather_falling"), java.util.Map.entry(3, "blast_protection"),
           java.util.Map.entry(4, "projectile_protection"), java.util.Map.entry(5, "respiration"), java.util.Map.entry(6, "aqua_affinity"), java.util.Map.entry(7, "thorns"),
           java.util.Map.entry(8, "depth_strider"), java.util.Map.entry(9, "frost_walker"), java.util.Map.entry(10, "binding_curse"), java.util.Map.entry(16, "sharpness"),
           java.util.Map.entry(17, "smite"), java.util.Map.entry(18, "bane_of_arthropods"), java.util.Map.entry(19, "knockback"), java.util.Map.entry(20, "fire_aspect"),
           java.util.Map.entry(21, "looting"), java.util.Map.entry(22, "sweeping_edge"), java.util.Map.entry(32, "efficiency"), java.util.Map.entry(33, "silk_touch"),
           java.util.Map.entry(34, "unbreaking"), java.util.Map.entry(35, "fortune"), java.util.Map.entry(48, "power"), java.util.Map.entry(49, "punch"), java.util.Map.entry(50, "flame"),
           java.util.Map.entry(51, "infinity"), java.util.Map.entry(61, "luck_of_the_sea"), java.util.Map.entry(62, "lure"), java.util.Map.entry(70, "mending"),
           java.util.Map.entry(71, "vanishing_curse"));

   /**
    * An item stack saved by 1.12.2 (id + Count + Damage beside it: Almura 3.5's CustomNPCs) or 1.20.1 (id + Count + tag)
    * in the current format, or null when the tag is not an old stack. Converted here rather than with Minecraft's data
    * fixer: the fixer only has rules built for the data types the game asked for at start-up, and asking it for item
    * stacks waits forever (that hung the dedicated server). Kept: item id (1.12 ids through vanilla's 1.13 rename table),
    * count, wear, enchantments and custom name; other item data goes into custom data. Other mods' ids are kept as they are.
    */
   public static @Nullable CompoundTag upgradeLegacyStack(CompoundTag tag) {
      boolean legacy112 = tag.contains("Damage") && !tag.contains("components");
      if (!legacy112 && !tag.contains("Count") && !tag.contains("tag")) { return null; }
      String id = tag.getStringOr("id", "");
      if (id.isEmpty()) { return null; }
      int damage = legacy112 ? tag.getShortOr("Damage", (short) 0) : 0;
      if (legacy112) {
         String flattened = net.minecraft.util.datafix.fixes.ItemStackTheFlatteningFix.updateItem(id, damage);
         if (flattened != null) { id = flattened; damage = 0; }
      }
      CompoundTag out = new CompoundTag();
      out.putString("id", id);
      out.putInt("count", Math.max(1, tag.getByteOr("Count", (byte) 1)));
      CompoundTag components = new CompoundTag();
      CompoundTag data = tag.getCompoundOrEmpty("tag").copy();
      if (!legacy112 && data.contains("Damage")) { damage = data.getIntOr("Damage", 0); }
      data.remove("Damage");
      if (damage > 0 && isDamageable(id)) { components.putInt("minecraft:damage", damage); }
      // enchantments: 1.12 "ench" [{id: short, lvl}], 1.20 "Enchantments" [{id: "minecraft:x", lvl}]
      CompoundTag enchantments = new CompoundTag();
      for (String key : new String[] { "ench", "Enchantments" }) {
         net.minecraft.nbt.ListTag list = data.getListOrEmpty(key);
         for (int i = 0; i < list.size(); i++) {
            CompoundTag e = list.getCompoundOrEmpty(i);
            String name = e.getStringOr("id", "");
            if (name.isEmpty()) { name = LEGACY_ENCHANTMENTS.getOrDefault((int) e.getShortOr("id", (short) -1), ""); }
            if (name.isEmpty()) { continue; }
            if (!name.contains(":")) { name = "minecraft:" + name; }
            enchantments.putInt(name, e.getShortOr("lvl", (short) 1));
         }
         data.remove(key);
      }
      if (!enchantments.isEmpty()) { components.put("minecraft:enchantments", enchantments); }
      // custom name: 1.12 plain text, 1.20 JSON text
      CompoundTag display = data.getCompoundOrEmpty("display");
      String name = display.getStringOr("Name", "");
      if (!name.isEmpty()) {
         net.minecraft.nbt.Tag nameTag = net.minecraft.nbt.StringTag.valueOf(name);
         if (!legacy112) {
            try {
               com.google.gson.JsonElement json = com.google.gson.JsonParser.parseString(name);
               nameTag = net.minecraft.network.chat.ComponentSerialization.CODEC
                       .parse(registries().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE), json)
                       .flatMap(c -> net.minecraft.network.chat.ComponentSerialization.CODEC.encodeStart(
                               registries().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), c))
                       .result().orElse(nameTag);
            }
            catch (Exception ignored) { }
         }
         components.put("minecraft:custom_name", nameTag);
         display.remove("Name");
         if (display.isEmpty()) { data.remove("display"); }
      }
      if (!data.isEmpty()) { components.put("minecraft:custom_data", data); }
      if (!components.isEmpty()) { out.put("components", components); }
      return out;
   }

   private static boolean isDamageable(String id) {
      net.minecraft.resources.Identifier key = net.minecraft.resources.Identifier.tryParse(id);
      if (key == null) { return false; }
      return net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(key)
              .map(item -> item.components().has(net.minecraft.core.component.DataComponents.MAX_DAMAGE)).orElse(false);
   }

   /** 1.20 Entity.saveAsPassenger(CompoundTag): false when the entity can't be saved (players, passengers). */
   public static boolean saveEntity(Entity entity, CompoundTag target) {
      net.minecraft.world.level.storage.TagValueOutput output = net.minecraft.world.level.storage.TagValueOutput
              .createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, entity.registryAccess());
      if (!entity.saveAsPassenger(output)) { return false; }
      target.merge(output.buildResult());
      return true;
   }

   /** 1.20 Entity.saveWithoutId(CompoundTag). */
   public static CompoundTag saveEntityWithoutId(Entity entity, CompoundTag target) {
      net.minecraft.world.level.storage.TagValueOutput output = net.minecraft.world.level.storage.TagValueOutput
              .createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, entity.registryAccess());
      entity.saveWithoutId(output);
      target.merge(output.buildResult());
      return target;
   }

   /** 1.20 Entity.load(CompoundTag). */
   public static void loadEntity(Entity entity, CompoundTag tag) {
      entity.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, entity.registryAccess(), tag));
   }

   /** 1.20 EntityType.loadEntityRecursive(tag, level, e -> e) for a spawn by a command or tool. */
   public static @Nullable Entity createEntity(CompoundTag tag, net.minecraft.world.level.Level level) {
      return net.minecraft.world.entity.EntityType.loadEntityRecursive(tag, level,
              new net.minecraft.world.entity.EntitySpawnRequest(net.minecraft.world.entity.EntitySpawnReason.COMMAND, true), e -> e);
   }

   /** 1.20 BlockEntity.load(CompoundTag), with the block entity's components. */
   public static void loadBlockEntity(net.minecraft.world.level.block.entity.BlockEntity tile, CompoundTag tag) {
      net.minecraft.core.HolderLookup.Provider provider = tile.getLevel() != null ? tile.getLevel().registryAccess() : registries();
      tile.loadWithComponents(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, provider, tag));
   }

   /** 1.20 BlockEntity.saveWithFullMetadata(). */
   public static CompoundTag saveBlockEntity(net.minecraft.world.level.block.entity.BlockEntity tile) {
      return tile.saveWithFullMetadata(tile.getLevel() != null ? tile.getLevel().registryAccess() : registries());
   }

   /** 1.20 Component.Serializer.toJson. */
   public static String componentToJson(net.minecraft.network.chat.Component component) {
      if (component == null) { return ""; }
      return net.minecraft.network.chat.ComponentSerialization.CODEC
              .encodeStart(registries().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE), component)
              .result().map(Object::toString).orElse("");
   }

   /** 1.20 Component.Serializer.fromJson; plain text when it isn't JSON. */
   public static net.minecraft.network.chat.MutableComponent componentFromJson(String json) {
      if (json == null || json.isEmpty()) { return net.minecraft.network.chat.Component.empty(); }
      try {
         com.google.gson.JsonElement element = com.google.gson.JsonParser.parseString(json);
         return net.minecraft.network.chat.ComponentSerialization.CODEC
                 .parse(registries().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE), element)
                 .result().map(c -> c.copy()).orElseGet(() -> net.minecraft.network.chat.Component.literal(json));
      }
      catch (Exception e) { return net.minecraft.network.chat.Component.literal(json); }
   }

   // CompoundTag UUIDs: 26.3 stores them through UUIDUtil.CODEC (the same int array 1.20 wrote)

   public static void putUUID(CompoundTag tag, String key, java.util.UUID uuid) {
      tag.store(key, net.minecraft.core.UUIDUtil.CODEC, uuid);
   }

   /** The UUID under key; a zero UUID when absent, as 1.20's getUUID never returned null for an int array. */
   public static java.util.UUID getUUID(CompoundTag tag, String key) {
      return tag.read(key, net.minecraft.core.UUIDUtil.CODEC).orElse(new java.util.UUID(0L, 0L));
   }

   public static boolean hasUUID(CompoundTag tag, String key) {
      return tag.read(key, net.minecraft.core.UUIDUtil.CODEC).isPresent();
   }


   public static net.minecraft.nbt.ListTag doubleList(double... values) {
      net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
      for (double v : values) { list.add(net.minecraft.nbt.DoubleTag.valueOf(v)); }
      return list;
   }

   public static net.minecraft.nbt.ListTag floatList(float... values) {
      net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
      for (float v : values) { list.add(net.minecraft.nbt.FloatTag.valueOf(v)); }
      return list;
   }

   /** 1.20 ArmorItem.getDefense: the armor points the stack's attribute modifiers give in its own slot. */
   public static int armorDefense(ItemStack stack) {
      net.minecraft.world.entity.EquipmentSlot slot = armorSlot(stack);
      if (slot == null) { return 0; }
      double[] total = { 0.0D };
      stack.forEachModifier(slot, (attribute, modifier) -> {
         if (attribute.is(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR) && modifier.operation() == net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE) {
            total[0] += modifier.amount();
         }
      });
      return (int) total[0];
   }

   /** 1.20 ArmorMaterial durability multiplier, from the max damage and the slot's unit durability. */
   public static int armorDurabilityMultiplier(ItemStack stack) {
      net.minecraft.world.entity.EquipmentSlot slot = armorSlot(stack);
      if (slot == null || !stack.isDamageableItem()) { return 1; }
      int unit = switch (slot) {
         case HEAD -> 11;
         case CHEST -> 16;
         case LEGS -> 15;
         default -> 13;
      };
      return Math.max(1, stack.getMaxDamage() / unit);
   }

   /** 1.20 Entity.serializeNBT: the entity's data with its type id. */
   public static CompoundTag serializeEntity(Entity entity) {
      CompoundTag tag = saveEntityWithoutId(entity, new CompoundTag());
      net.minecraft.resources.Identifier id = net.minecraft.world.entity.EntityType.getKey(entity.getType());
      if (id != null) { tag.putString("id", id.toString()); }
      return tag;
   }
}
