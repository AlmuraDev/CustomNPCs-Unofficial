package noppes.npcs;

import net.minecraft.core.Holder;

import net.minecraft.tags.BlockTags;

import net.minecraft.world.item.ToolMaterial;

import noppes.npcs.NBTTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlagRegistry;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;
import noppes.npcs.api.ICustomElement;
import noppes.npcs.fluids.CustomFluid;
import noppes.npcs.items.*;
import noppes.npcs.items.custom.*;
import noppes.npcs.shared.common.util.LogWriter;
import noppes.npcs.util.ModData;
import noppes.npcs.util.NBTJsonUtil;
import noppes.npcs.util.Util;
import noppes.npcs.util.ValueUtil;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.io.File;
import java.util.*;

@EventBusSubscriber(modid = CustomNpcs.MODID)
public class CustomItems {

   public static ItemNpcWand wand;
   public static ItemNpcCloner cloner;
   public static ItemNpcScripter scripter;
   public static ItemNpcMovingPath moving;
   public static ItemMounter mount;
   public static ItemTeleporter teleporter;
   public static ItemScripted scripted_item;
   public static ItemNbtBook nbt_book;
   public static ItemSoulstoneEmpty soulstoneEmpty;
   public static ItemSoulstoneFilled soulstoneFull;
   // New from Unofficial (BetaZavr)
   public static ItemBoundary npcboundary;
   public static ItemBuilder npcbuilder;
   public static ItemRemover npcremover;
   public static ItemPlacer npcplacer;
   public static ItemReplacer npcreplacer;
   public static ItemSaver npcsaver;
   // custom
   public static List<ICustomElement> customitems = new ArrayList<>();
   public static CompoundTag registryNbt;

   @SubscribeEvent
   public static void registerItems(RegisterEvent event) {
      if (event.getRegistryKey().equals(Registries.ITEM)) {
         CustomNpcs.debugData.start("Mod");
         // mod block items
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcredstoneblock", () -> CustomBlocks.redstone_item = createItem(CustomBlocks.redstone));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcmailbox", () -> CustomBlocks.mailbox_item = createItem(CustomBlocks.mailbox));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcmailbox2", () -> CustomBlocks.mailbox2_item = new ItemNpcBlock(CustomBlocks.mailbox2, noppes.npcs.util.Reg.itemProps().overrideDescription("block." + CustomNpcs.MODID + ".npcmailbox")));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcmailbox3", () -> CustomBlocks.mailbox3_item = new ItemNpcBlock(CustomBlocks.mailbox3, noppes.npcs.util.Reg.itemProps().overrideDescription("block." + CustomNpcs.MODID + ".npcmailbox")));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcwaypoint", () -> CustomBlocks.waypoint_item = createItem(CustomBlocks.waypoint));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcborder", () -> CustomBlocks.border_item = createItem(CustomBlocks.border));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcscripted", () -> CustomBlocks.scripted_item = createItem(CustomBlocks.scripted));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcscripteddoortool", () -> CustomBlocks.scripted_door_item = new ItemScriptedDoor(CustomBlocks.scripted_door));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcbuilderblock", () -> CustomBlocks.builder_item = createItem(CustomBlocks.builder));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npccopyblock", () -> CustomBlocks.copy_item = createItem(CustomBlocks.copy));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npccarpentybench", () -> CustomBlocks.carpenty_item = createItem(CustomBlocks.carpenty));
         // mod items
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcwand", () -> wand = new ItemNpcWand());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcmobcloner", () -> cloner = new ItemNpcCloner());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcscripter", () -> scripter = new ItemNpcScripter());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcmovingpath", () -> moving = new ItemNpcMovingPath());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcmounter", () -> mount = new ItemMounter());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcteleporter", () -> teleporter = new ItemTeleporter());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcsoulstoneempty", () -> soulstoneEmpty = new ItemSoulstoneEmpty());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcsoulstonefilled", () -> soulstoneFull = new ItemSoulstoneFilled());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":scripted_item", () -> scripted_item = new ItemScripted((noppes.npcs.util.Reg.itemProps()).stacksTo(1)));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":nbt_book", () -> nbt_book = new ItemNbtBook());
         // New from Unofficial (BetaZavr)
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcboundary", () -> npcboundary = new ItemBoundary());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcbuilder", () -> npcbuilder = new ItemBuilder());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcremover", () -> npcremover = new ItemRemover());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcplacer", () -> npcplacer = new ItemPlacer());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcreplacer", () -> npcreplacer = new ItemReplacer());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcsaver", () -> npcsaver = new ItemSaver());

         List<String> names = new ArrayList<>();
         // mod block items
         names.add(CustomNpcs.MODID + ":npcredstoneblock");
         names.add(CustomNpcs.MODID + ":npcmailbox");
         names.add(CustomNpcs.MODID + ":npcmailbox2");
         names.add(CustomNpcs.MODID + ":npcmailbox3");
         names.add(CustomNpcs.MODID + ":npcwaypoint");
         names.add(CustomNpcs.MODID + ":npcborder");
         names.add(CustomNpcs.MODID + ":npcscripted");
         names.add(CustomNpcs.MODID + ":npcscripteddoortool");
         names.add(CustomNpcs.MODID + ":npcbuilderblock");
         names.add(CustomNpcs.MODID + ":npccopyblock");
         names.add(CustomNpcs.MODID + ":npccarpentybench");
         // mod items
         names.add(CustomNpcs.MODID + ":npcwand");
         names.add(CustomNpcs.MODID + ":npcmobcloner");
         names.add(CustomNpcs.MODID + ":npcscripter");
         names.add(CustomNpcs.MODID + ":npcmovingpath");
         names.add(CustomNpcs.MODID + ":npcmounter");
         names.add(CustomNpcs.MODID + ":npcteleporter");
         names.add(CustomNpcs.MODID + ":npcsoulstoneempty");
         names.add(CustomNpcs.MODID + ":npcsoulstonefilled");
         names.add(CustomNpcs.MODID + ":scripted_item");
         names.add(CustomNpcs.MODID + ":nbt_book");
         names.add(CustomNpcs.MODID + ":npcboundary");
         names.add(CustomNpcs.MODID + ":npcbuilder");
         names.add(CustomNpcs.MODID + ":npcremover");
         names.add(CustomNpcs.MODID + ":npcplacer");
         names.add(CustomNpcs.MODID + ":npcreplacer");
         names.add(CustomNpcs.MODID + ":npcsaver");

         // Custom Items
         File itemsFile = new File(CustomNpcs.Dir, "custom_items.js");
         CompoundTag nbtItems = getItemsNbt(itemsFile);
         boolean resave = nbtItems.getBooleanOr("resave", false);
         nbtItems.remove("resave");

         for (int i = 0; i < nbtItems.getListOrEmpty("Items").size(); i++) {
            CompoundTag nbtItem = nbtItems.getListOrEmpty("Items").getCompoundOrEmpty(i);
            if (!NBTTags.has(nbtItem, "RegistryName", 8) || !NBTTags.has(nbtItem, "ItemType", 1)
                    || nbtItem.getStringOr("RegistryName", "").isEmpty() || nbtItem.getByteOr("ItemType", (byte) 0) < (byte) 0
                    || nbtItem.getByteOr("ItemType", (byte) 0) > (byte) 8) {
               LogWriter.error("Attempt to load item pos: " + i + "; name: \"" + nbtItem.getStringOr("RegistryName", "") + "\" - failed");
               continue;
            }
            String preName = nbtItem.getStringOr("RegistryName", "");
            String name = NoppesUtilServer.validPath(preName);
            if (!preName.equals(name)) {
               nbtItem.putString("RegistryName", name);
               resave = true;
            }
            if (NBTTags.has(nbtItem, "CollectionBlocks", 9)) {
               ListTag list = nbtItem.getListOrEmpty("CollectionBlocks");
               for (int j = 0; j < list.size(); j++) {
                  CompoundTag nbt = list.getCompoundOrEmpty(j);
                  if (NBTTags.has(nbt, "Name", 8)) {
                     String n = nbt.getStringOr("Name", "");
                     String v = NoppesUtilServer.validPath(n);
                     if (!n.equals(v)) {
                        nbt.putString("Name", v);
                        resave = true;
                     }
                  }
               }
            }
            if (NBTTags.has(nbtItem, "CollectionBlockTags", 9)) {
               ListTag list = nbtItem.getListOrEmpty("CollectionBlockTags");
               for (int j = 0; j < list.size(); j++) {
                  CompoundTag nbt = list.getCompoundOrEmpty(j);
                  if (NBTTags.has(nbt, "Name", 8)) {
                     String n = nbt.getStringOr("Name", "");
                     String v = NoppesUtilServer.validPath(n);
                     if (!n.equals(v)) {
                        nbt.putString("Name", v);
                        resave = true;
                     }
                  }
               }
            }
            String location = CustomNpcs.MODID + ":custom_" + name;
            registryNbt = nbtItem;
            net.minecraft.resources.ResourceKey<?> previousId = noppes.npcs.util.Reg.begin(Registries.ITEM, Identifier.parse(location));
            try {
            switch (nbtItem.getByteOr("ItemType", (byte) 0)) {
               case (byte) 1: {
                  registryItem(location, new CustomWeapon(getTier(nbtItem), getProperty(nbtItem), nbtItem), names,
                          nbtItem.getBooleanOr("CreateDefaultFiles", false), event);
                  break;
               } // Weapon
               case (byte) 2: {
                  ToolMaterial tier = getTier(nbtItem);
                  Properties property = getProperty(nbtItem);
                  Item item = switch (nbtItem.getStringOr("ToolClass", "").toLowerCase()) {
                     case "axe" -> new CustomAxe(tier, property, nbtItem);
                     case "hoe" -> new CustomHoe(tier, property, nbtItem);
                     case "shovel" -> new CustomShovel(tier, property, nbtItem);
                     default -> new CustomPickaxe(tier, property, nbtItem);
                  };
                  registryItem(location, item, names, nbtItem.getBooleanOr("CreateDefaultFiles", false), event);
                  break;
               } // Tool
               case (byte) 3: {
                  //Items.IRON_BOOTS
                  /*ArmorMaterial mat = CustomArmor.getMaterialArmor(nbtItem.getStringOr("Material", ""));
                  for (int a = 0; a < nbtItem.getList("EquipmentSlots", 10).size(); a++) {
                     CompoundTag part = nbtItem.getList("EquipmentSlots", 8).getCompound(a);
                     ArmorItem.Type itemType = CustomArmor.getSlotEquipment(part.getStringOr("Slot", ""));
                     registryItem(location + "_" + itemType.getName().toLowerCase(),
                             new CustomArmor(mat, itemType, getProperty(nbtItem),
                                     ValueUtil.correctInt(part.getIntOr("MaxStackDamage", 0), 0, Integer.MAX_VALUE),
                                     ValueUtil.correctInt(part.getIntOr("Defense", 0), 0, Integer.MAX_VALUE),
                                     ValueUtil.correctInt(part.getIntOr("Enchantability", 0), 0, Integer.MAX_VALUE),
                                     ValueUtil.correctFloat(part.getFloatOr("Toughness", 0.0F), 0.0f, Float.MAX_VALUE),
                                     ValueUtil.correctFloat(part.getFloatOr("KnockbackResistance", 0.0F), 0.0f, Float.MAX_VALUE), nbtItem),
                             names, nbtItem.getBooleanOr("CreateDefaultFiles", false), event);
                  }*/
                  break;
               } // Armor
               case (byte) 4: {
                  registryItem(location, new CustomShield(getProperty(nbtItem), nbtItem), names,
                          nbtItem.getBooleanOr("CreateDefaultFiles", false), event);
                  break;
               } // Shield
               case (byte) 5: {
                  registryItem(location, new CustomBow(getProperty(nbtItem), nbtItem), names,
                          nbtItem.getBooleanOr("CreateDefaultFiles", false), event);
                  break;
               } // Bow
               case (byte) 6: {
                  if (!NBTTags.has(nbtItem, "FoodData", 10)) {
                     nbtItem.put("FoodData", new CompoundTag());
                     resave = true;
                  }
                  registryItem(location, new CustomFood(getProperty(nbtItem), nbtItem), names,
                          nbtItem.getBooleanOr("CreateDefaultFiles", false), event);
                  break;
               } // Food
               case (byte) 7: continue; // Potion
               case (byte) 8: {
                  registryItem(location, new CustomFishingRod(getProperty(nbtItem), nbtItem), names,
                          nbtItem.getBooleanOr("CreateDefaultFiles", false), event);
                  break;
               } // Fishing Rod
               default: {
                  if (nbtItem.getByteOr("ItemType", (byte) 0) == 0) {
                     if (NBTTags.has(nbtItem, "FoodData", 10)) {
                        nbtItem.remove("FoodData");
                        resave = true;
                     }
                     registryItem(location, new CustomItem(getProperty(nbtItem), nbtItem), names,
                             nbtItem.getBooleanOr("CreateDefaultFiles", false), event);
                  }
                  break;
               } // 0: Simple
            }
            }
            finally { noppes.npcs.util.Reg.end(previousId); }
            if (nbtItem.getBooleanOr("CreateDefaultFiles", false)) {
               nbtItem.remove("CreateDefaultFiles");
               resave = true;
            }
         }
         registryNbt = null;
         if (resave) { Util.instance.saveFile(itemsFile, nbtItems); }
         // Custom Blocks
         for (Map.Entry<ICustomElement, Item> entry : CustomBlocks.customblocks.entrySet()) {
            if (entry.getValue() != null) {
               Identifier itemId = CustomBlocks.customblockItemIds.get(entry.getKey());
               String location = itemId != null ? itemId.toString() : CustomNpcs.MODID + ":custom_" + entry.getKey().getCustomName();
               if (!names.contains(location)) {
                  names.add(location);
                  noppes.npcs.util.Reg.register(event, location, () -> entry.getValue());
               }
            }
         }
         // custom fluids
         for (Map.Entry<String, ICustomElement> entry : CustomBlocks.customfluid.entrySet()) {
            if (entry.getValue() instanceof CustomFluid fluid) {
               if (fluid.getBucket() instanceof BucketItem bucket) {
                  noppes.npcs.util.Reg.register(event, entry.getKey().replace("fluid_", "") + "_bucket", () -> bucket);
               }
               if (fluid.getBottle() instanceof CustomBottleItem bottle) {
                  noppes.npcs.util.Reg.register(event, entry.getKey().replace("fluid_", "") + "_bottle", () -> bottle);
               }
            }
         }
         // Sorting:
         customitems.sort(Comparator.comparing(ICustomElement::getElementType)
                 .thenComparing(ICustomElement::getCustomName));
         CustomNpcs.debugData.end("Mod");
      }
   }

   public static CompoundTag getItemsNbt(File file) {
      CompoundTag nbtInFile = new CompoundTag();
      CompoundTag compound = ModData.getExampleItems().copy();
      try {
         if (file.exists()) { nbtInFile = NBTJsonUtil.LoadFile(file); }
      }
      catch (Exception e) { LogWriter.error("Try Load " + file.getName() + ": ", e); }

      List<String> names = new ArrayList<>();
      ListTag listInFile = nbtInFile.getListOrEmpty("Items");
      ListTag listItems = compound.getListOrEmpty("Items");
      ListTag exampleItems = listItems.copy();
      boolean resave = false;
      for (int i = 0; i < listInFile.size(); i++) {
         CompoundTag nbtItem = listInFile.getCompoundOrEmpty(i);
         String name = nbtItem.getStringOr("RegistryName", "");
         boolean isExample = false;
         for (int j = 0; j < exampleItems.size(); j++) {
            if (name.equals(exampleItems.getCompoundOrEmpty(j).getStringOr("RegistryName", ""))) {
               isExample = true;
               break;
            }
         }
         if (names.contains(name)) {
            if (isExample) {
               name = name.replace("example", "custom");
               isExample = false;
            }
            while (names.contains(name)) { name += "_"; }
            nbtItem.putString("RegistryName", name);
            resave = true;
         }
         names.add(name);
         if (!isExample) { listItems.add(nbtItem); }
      }
      compound.putBoolean("resave", resave);
      return compound;
   }

   @SuppressWarnings("deprecation")
   private static Properties getProperty(CompoundTag nbtItem) {
      Properties properties = noppes.npcs.util.Reg.itemProps();
      CompoundTag nbtProperties = nbtItem.getCompoundOrEmpty("Properties");
      if (NBTTags.has(nbtProperties, "MaxStackDamage", 3)) { properties.durability(nbtProperties.getIntOr("MaxStackDamage", 0)); }
      else { properties.stacksTo(NBTTags.has(nbtProperties, "MaxStackSize", 3) ? nbtProperties.getIntOr("MaxStackSize", 0) : 64); }
      if (NBTTags.has(nbtProperties, "Rarity", 8)) {
         properties.rarity(switch (nbtProperties.getStringOr("Rarity", "").toLowerCase()) {
            case "uncommon" -> Rarity.UNCOMMON;
            case "rare" -> Rarity.RARE;
            case "epic" -> Rarity.EPIC;
            default -> Rarity.COMMON;
         });
      }
      if (NBTTags.has(nbtProperties, "FireResistant", 1) && nbtProperties.getBooleanOr("FireResistant", false)) { properties.fireResistant(); }
      if (NBTTags.has(nbtProperties, "CanRepair", 1) && !nbtProperties.getBooleanOr("CanRepair", false)) { properties.setNoCombineRepair(); }
      if (NBTTags.has(nbtProperties, "RepairItem", 8)) {
         Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(nbtProperties.getStringOr("RepairItem", "")));
         if (item != null) { properties.craftRemainder(item); }
      }

      if (NBTTags.has(nbtProperties, "requiredFeatures", 9)) {
         ListTag list = nbtProperties.getListOrEmpty("requiredFeatures");
         List<FeatureFlag> featureFlags = new ArrayList<>();
         for (int i = 0; i < list.size(); i++) {
            CompoundTag nbt = list.getCompoundOrEmpty(i);
            if (NBTTags.has(nbt, "UniverseId", 8) && NBTTags.has(nbt, "Name", 8)) {
               FeatureFlagRegistry.Builder b = new FeatureFlagRegistry.Builder(nbt.getStringOr("UniverseId", ""));
               featureFlags.add(b.create(Identifier.fromNamespaceAndPath(CustomNpcs.MODID, nbt.getStringOr("Name", ""))));
            }
         }
         if (!featureFlags.isEmpty()) { properties.requiredFeatures(featureFlags.toArray(new FeatureFlag[0])); }
      }

      if (NBTTags.has(nbtProperties, "FoodData", 10)) {
         CompoundTag food = nbtProperties.getCompoundOrEmpty("FoodData");
         FoodProperties.Builder builder = new FoodProperties.Builder();
         builder.nutrition(NBTTags.has(food, "Nutrition", 3) ? food.getIntOr("Nutrition", 0) : 3);
         builder.saturationModifier(NBTTags.has(food, "Saturation", 5) ? food.getFloatOr("Saturation", 0.3f) : 0.3f);
         if (NBTTags.has(food, "AlwaysEdible", 1) && food.getBooleanOr("AlwaysEdible", false)) { builder.alwaysEdible(); }
         // 26.3: eating time and effects belong to the consumable component (IsMeat is the meat item tag now)
         net.minecraft.world.item.component.Consumable.Builder consumable = net.minecraft.world.item.component.Consumables.defaultFood();
         if (NBTTags.has(food, "IsFastFood", 1) && food.getBooleanOr("IsFastFood", false)) { consumable.consumeSeconds(0.8F); }
         if (NBTTags.has(food, "Effects", 9)) {
            ListTag list = food.getListOrEmpty("Effects");
            for (int i = 0; i < list.size(); i++) {
               CompoundTag nbt = list.getCompoundOrEmpty(i);
               Holder<MobEffect> effect = null;
               if (NBTTags.has(nbt, "Name", 8)) {
                  effect = BuiltInRegistries.MOB_EFFECT.get(Identifier.parse(nbt.getStringOr("Name", ""))).map(h -> (Holder<MobEffect>) h).orElse(null);
               }
               if (effect == null && NBTTags.has(nbt, "Id", 3)) {
                  int id = nbt.getIntOr("Id", 0);
                  effect = id == 33 ? MobEffects.DARKNESS : noppes.npcs.api.constants.PotionEffectType.getMCHolder(id);
               }
               if (effect != null) {
                  consumable.onConsume(new net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect(new MobEffectInstance(effect,
                          NBTTags.has(nbt, "DurationTicks", 3) ? ValueUtil.correctInt(nbt.getIntOr("DurationTicks", 0), 0, Integer.MAX_VALUE) : 100,
                          NBTTags.has(nbt, "Amplifier", 3) ? ValueUtil.correctInt(nbt.getIntOr("Amplifier", 0), 0, Integer.MAX_VALUE) : 0,
                          NBTTags.has(nbt, "Ambient", 1) && nbt.getBooleanOr("Ambient", false),
                          !NBTTags.has(nbt, "ShowParticles", 1) || nbt.getBooleanOr("ShowParticles", false),
                          !NBTTags.has(nbt, "ShowIcon", 1) || nbt.getBooleanOr("ShowIcon", false)),
                          ValueUtil.correctFloat(nbt.getFloatOr("Probability", 1.0F), 0.0f, 1.0f)));
               }
            }
         }
         properties.food(builder.build(), consumable.build());
      }
      return properties;
   }

   /** 1.20's Tier as a 26.3 tool material; the harvest level picks the vanilla "incorrect for" block tag. */
   private static ToolMaterial getTier(CompoundTag nbtItem) {
      CompoundTag tier = nbtItem.getCompoundOrEmpty("Tier");
      int uses = NBTTags.has(tier, "MaxStackDamage", 3) ? tier.getIntOr("MaxStackDamage", 0) : 250;
      int level = NBTTags.has(tier, "HarvestLevel", 3) ? tier.getIntOr("HarvestLevel", 0) : 0;
      int enchantability = NBTTags.has(tier, "Enchantability", 3) ? tier.getIntOr("Enchantability", 0) : 15;
      float speed = NBTTags.has(tier, "Efficiency", 5) ? tier.getFloatOr("Efficiency", 0.0F) : 2.0f;
      float damage = NBTTags.has(tier, "EntityDamage", 5) ? tier.getFloatOr("EntityDamage", 0.0F) : 0.0f;
      TagKey<Item> repair = NBTTags.has(tier, "RepairItemTag", 8)
              ? TagKey.create(Registries.ITEM, Identifier.parse(tier.getStringOr("RepairItemTag", ""))) : ItemTags.PLANKS;
      TagKey<Block> incorrect = switch (level) {
         case 0 -> BlockTags.INCORRECT_FOR_WOODEN_TOOL;
         case 1 -> BlockTags.INCORRECT_FOR_STONE_TOOL;
         case 2 -> BlockTags.INCORRECT_FOR_IRON_TOOL;
         case 3 -> BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
         default -> BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      };
      return new ToolMaterial(incorrect, uses, speed, damage, enchantability, repair);
   }

   public static void registerDispenser() {
      if (soulstoneFull == null) { return; }
      DispenserBlock.registerBehavior(soulstoneFull, new DefaultDispenseItemBehavior() {
         public @NotNull ItemStack execute(@NotNull BlockSource source, @NotNull ItemStack item) {
            Direction enumFacing = source.state().getValue(DispenserBlock.FACING);
            BlockPos at = source.pos().relative(enumFacing);
            ItemSoulstoneFilled.Spawn(null, item, source.level(), at);
            item.split(1);
            return item;
         }
      });
   }

   private static Item createItem(Block block) { return new ItemNpcBlock(block, noppes.npcs.util.Reg.itemProps().useBlockDescriptionPrefix()); }

   private static void registryItem(String location, Item item, List<String> names, boolean defFiles, RegisterEvent registry) {
      if (names.contains(location) || Item.getId(item) > 0 || !(item instanceof ICustomElement element)) {
         LogWriter.error("Attempt to load a registered item \"" + location + "\"");
         return;
      }
      boolean isExample = location.endsWith(":custom_itemexample") || location.endsWith(":custom_weaponexample") ||
              location.endsWith(":custom_armorexample") || location.endsWith(":custom_armorobjexample") ||
              location.endsWith(":custom_shieldexample") || location.endsWith(":custom_bowexample") || location.endsWith(":custom_toolexample") ||
              location.endsWith(":custom_axeexample") || location.endsWith(":custom_foodexample") || location.endsWith(":custom_fishingrodexample");
      if (isExample || defFiles) { CustomNpcs.proxy.createAllFiles((ICustomElement) item); }
      LogWriter.info("Load Custom Item \"" + location + "\"");
      customitems.add(element);
      names.add(location);
      registry.register(Registries.ITEM, Identifier.parse(location), () -> item);
   }

}
