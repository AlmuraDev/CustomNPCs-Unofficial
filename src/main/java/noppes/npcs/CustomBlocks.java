package noppes.npcs;

import net.minecraft.world.entity.EntityTypes;

import net.minecraft.core.registries.Registries;

import noppes.npcs.NBTTags;

import net.minecraft.core.Direction;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlagRegistry;
import net.minecraft.world.item.*;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.BlockEntitySupplier;

import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import noppes.npcs.blocks.custom.CustomBlockLiquid;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;
import noppes.npcs.api.ICustomElement;
import noppes.npcs.blocks.BlockBorder;
import noppes.npcs.blocks.BlockBuilder;
import noppes.npcs.blocks.BlockCarpentryBench;
import noppes.npcs.blocks.BlockCopy;
import noppes.npcs.blocks.BlockMailbox;
import noppes.npcs.blocks.BlockNpcRedstone;
import noppes.npcs.blocks.BlockScripted;
import noppes.npcs.blocks.BlockScriptedDoor;
import noppes.npcs.blocks.BlockWaypoint;
import noppes.npcs.blocks.custom.*;
import noppes.npcs.blocks.tiles.TileBlockAnvil;
import noppes.npcs.blocks.tiles.TileBorder;
import noppes.npcs.blocks.tiles.TileBuilder;
import noppes.npcs.blocks.tiles.TileCopy;
import noppes.npcs.blocks.tiles.TileMailbox;
import noppes.npcs.blocks.tiles.TileRedstoneBlock;
import noppes.npcs.blocks.tiles.TileScripted;
import noppes.npcs.blocks.tiles.TileScriptedDoor;
import noppes.npcs.blocks.tiles.TileWaypoint;
import noppes.npcs.blocks.custom.tiles.CustomTileEntityChest;
import noppes.npcs.blocks.custom.tiles.CustomTileEntityPortal;
import noppes.npcs.fluids.CustomFluid;
import noppes.npcs.fluids.CustomFluidType;
import noppes.npcs.items.ItemNpcBlock;
import noppes.npcs.items.custom.CustomBottleItem;
import noppes.npcs.shared.common.util.LogWriter;
import noppes.npcs.util.ModData;
import noppes.npcs.util.NBTJsonUtil;
import noppes.npcs.util.Util;
import noppes.npcs.util.ValueUtil;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;
import java.io.File;
import java.lang.reflect.Constructor;
import java.util.*;
import java.util.List;

@EventBusSubscriber(modid = CustomNpcs.MODID)
public class CustomBlocks {

   public static Block redstone;
   public static Item redstone_item;
   public static Block mailbox;
   public static Item mailbox_item;
   public static Block mailbox2;
   public static Item mailbox2_item;
   public static Block mailbox3;
   public static Item mailbox3_item;
   public static Block waypoint;
   public static Item waypoint_item;
   public static Block border;
   public static Item border_item;
   public static Block scripted;
   public static Item scripted_item;
   public static Block scripted_door;
   public static Item scripted_door_item;
   public static Block builder;
   public static Item builder_item;
   public static Block copy;
   public static Item copy_item;
   public static Block carpenty;
   public static Item carpenty_item;

   public static BlockEntityType<TileBlockAnvil> tile_anvil;
   public static BlockEntityType<TileBorder> tile_border;
   public static BlockEntityType<TileBuilder> tile_builder;
   public static BlockEntityType<TileCopy> tile_copy;
   public static BlockEntityType<TileMailbox> tile_mailbox;
   public static BlockEntityType<TileRedstoneBlock> tile_redstoneblock;
   public static BlockEntityType<TileScripted> tile_scripted;
   public static BlockEntityType<TileScriptedDoor> tile_scripteddoor;
   public static BlockEntityType<TileWaypoint> tile_waypoint;
   // custom
   public static BlockEntityType<CustomTileEntityPortal> tile_custom_portal;
   public static BlockEntityType<CustomTileEntityChest> tile_custom_chest;
   public static final Map<ICustomElement, Item> customblocks = new LinkedHashMap<>();
   /** The item id each custom block's item was made with (26.3 items must register under that id). */
   public static final Map<ICustomElement, Identifier> customblockItemIds = new HashMap<>();
   public static final Map<String, ICustomElement> customfluid = new TreeMap<>();
   public static CompoundTag registryNbt;

   /** Subsequence:
    * 0: minecraft:sound_event
    * 1: minecraft:fluid
    * 2: minecraft:block
    * 3: minecraft:attribute
    * 4: minecraft:mob_effect
    * 5: minecraft:particle_type
    * 6: minecraft:item
    * 7: minecraft:entity_type
    * 8: minecraft:sensor_type
    * 9: minecraft:memory_module_type
    * 10: minecraft:potion
    * 11: minecraft:enchantment
    * 12: minecraft:block_entity_type
    * 13: minecraft:painting_variant
    * 14: minecraft:stat_type
    * 15: minecraft:chunk_status
    * 16: minecraft:menu
    * 17: minecraft:recipe_type
    * 18: minecraft:recipe_serializer
    * 19: minecraft:command_argument_type
    * 20: minecraft:villager_profession
    * 21: minecraft:point_of_interest_type
    * 22: minecraft:schedule
    * 23: minecraft:activity
    * 24: minecraft:worldgen/carver
    * 25: minecraft:worldgen/feature
    * 26: minecraft:worldgen/block_state_provider_type
    * 27: minecraft:worldgen/foliage_placer_type
    * 28: minecraft:worldgen/tree_decorator_type
    * 29: forge:biome_modifier_serializers
    * 30: forge:display_contexts
    * 31: forge:entity_data_serializers
    * 32: forge:fluid_type
    * 33: forge:global_loot_modifier_serializers
    * 34: forge:holder_set_type
    * 35: forge:structure_modifier_serializers
    * 36: minecraft:worldgen/biome
    */
   /** Fluid source-conversion game rules from custom_blocks.js (1.20 added them from a GameRules mixin; 26.3 rules are a registry). */
   @SubscribeEvent
   public static void registerFluidGameRules(RegisterEvent event) {
      if (!event.getRegistryKey().equals(Registries.GAME_RULE)) { return; }
        File blocksFile = new File(CustomNpcs.Dir, "custom_blocks.js");
      CompoundTag nbtBlocks = new CompoundTag();
      try { if (blocksFile.exists()) { nbtBlocks = NBTJsonUtil.LoadFile(blocksFile); } }
      catch (Exception e) { LogWriter.error("Try Load custom_blocks.js: ", e); }
      boolean hEL = false;
      if (NBTTags.has(nbtBlocks, "Blocks", 9)) {
          for (int i = 0; i < nbtBlocks.getListOrEmpty("Blocks").size(); i++) {
              String name = nbtBlocks.getListOrEmpty("Blocks").getCompoundOrEmpty(i).getStringOr("RegistryName", "");
              if (name.equals("liquidexample")) {
                  hEL = true;
                  break;
              }
          }
      }
      if (!blocksFile.exists() || !NBTTags.has(nbtBlocks, "Blocks", 9) || !hEL) {
          if (!NBTTags.has(nbtBlocks, "Blocks", 9)) { nbtBlocks.put("Blocks", new ListTag()); }
          if (!hEL) {
              CompoundTag nbt = ModData.getExampleBlocks();
              for (int i = 0; i < nbt.getListOrEmpty("Blocks").size(); i++) {
                  String name = nbt.getListOrEmpty("Blocks").getCompoundOrEmpty(i).getStringOr("RegistryName", "");
                  if (name.equals("liquidexample")) {
                      nbtBlocks.getListOrEmpty("Blocks").add(nbt.getListOrEmpty("Blocks").getCompoundOrEmpty(i));
                  }
              }
          }
          try {
              Util.instance.saveFile(blocksFile, nbtBlocks);
          } catch (Exception e) { LogWriter.error(e); }
      }
      for (int i = 0; i < nbtBlocks.getListOrEmpty("Blocks").size(); i++) {
         CompoundTag nbtBlock = nbtBlocks.getListOrEmpty("Blocks").getCompoundOrEmpty(i);
         if (nbtBlock.getByteOr("BlockType", (byte) 0) == (byte) 1 &&
                 NBTTags.has(nbtBlock, "HasInGameRules", 1) && nbtBlock.getBooleanOr("HasInGameRules", false)) {
            String registryName = nbtBlock.getStringOr("RegistryName", "");
            String name = "custom_fluid_" + registryName.toLowerCase() + "_source_conversion";
            net.minecraft.world.level.gamerules.GameRule<Boolean> rule = new net.minecraft.world.level.gamerules.GameRule<>(
                    net.minecraft.world.level.gamerules.GameRuleCategory.UPDATES, net.minecraft.world.level.gamerules.GameRuleType.BOOL,
                    com.mojang.brigadier.arguments.BoolArgumentType.bool(), net.minecraft.world.level.gamerules.GameRuleTypeVisitor::visitBoolean,
                    com.mojang.serialization.Codec.BOOL, b -> b ? 1 : 0, true, net.minecraft.world.flag.FeatureFlagSet.of());
            event.register(Registries.GAME_RULE, helper -> helper.register(net.minecraft.resources.Identifier.fromNamespaceAndPath(CustomNpcs.MODID, name), rule));
            CustomBlockLiquid.gameRules.put(registryName, rule);
            LogWriter.info("Add Fluid GameRules \"" + name + "\"");
         }
      }
   }

   @SuppressWarnings("unchecked")
   @SubscribeEvent
   public static void registerBlocks(RegisterEvent event) {
      
      CustomNpcs.debugData.start("Mod");
      if (event.getRegistryKey().equals(Registries.FLUID)) {
         File blocksFile = new File(CustomNpcs.Dir, "custom_blocks.js");
         CompoundTag nbtBlocks = getBlocksNbt(blocksFile);
         boolean resave = nbtBlocks.getBooleanOr("resave", false);
         nbtBlocks.remove("resave");

         for (int i = 0; i < nbtBlocks.getListOrEmpty("Blocks").size(); i++) {
            CompoundTag nbtBlock = nbtBlocks.getListOrEmpty("Blocks").getCompoundOrEmpty(i);
            if (!NBTTags.has(nbtBlock, "RegistryName", 8) || !NBTTags.has(nbtBlock, "BlockType", 1)
                    || nbtBlock.getStringOr("RegistryName", "").isEmpty() || nbtBlock.getByteOr("BlockType", (byte) 0) < (byte) 0
                    || nbtBlock.getByteOr("BlockType", (byte) 0) > (byte) 6) {
               LogWriter.error("Attempt to load block pos: " + i + "; name: \"" + nbtBlock.getStringOr("RegistryName", "") + "\" - failed");
               continue;
            }
            if (nbtBlock.getByteOr("BlockType", (byte) 0) == (byte) 1) {
               String preName = "custom_fluid_" + nbtBlock.getStringOr("RegistryName", "");
               String name = NoppesUtilServer.validPath(preName);
               if (!preName.equals(name)) {
                  nbtBlock.putString("RegistryName", name);
                  resave = true;
               }
               if (!NBTTags.has(nbtBlock, "Properties", 10)) {
                  nbtBlock.put("Properties", new CompoundTag());
                  resave = true;
               }
               if (NBTTags.has(nbtBlock, "IsOBJModel", 1)) {
                  nbtBlock.remove("IsOBJModel");
                  resave = true;
               }
               CompoundTag propertyNbt = nbtBlock.getCompoundOrEmpty("Properties");
               if (!NBTTags.has(propertyNbt, "liquid", 1) || !propertyNbt.getBooleanOr("liquid", false)) {
                  propertyNbt.putBoolean("liquid", true);
                  resave = true;
               }
               if (!NBTTags.has(propertyNbt, "replaceable", 1) || !propertyNbt.getBooleanOr("replaceable", false)) {
                  propertyNbt.putBoolean("replaceable", true);
                  resave = true;
               }
               if (!NBTTags.has(propertyNbt, "noCollission", 1) || !propertyNbt.getBooleanOr("noCollission", false)) {
                  propertyNbt.putBoolean("noCollission", true);
                  resave = true;
               }
               if (!NBTTags.has(propertyNbt, "noLootTable", 1) || !propertyNbt.getBooleanOr("noLootTable", false)) {
                  propertyNbt.putBoolean("noLootTable", true);
                  resave = true;
               }
               if (!NBTTags.has(propertyNbt, "sound", 8)) {
                  propertyNbt.putString("sound", "empty");
                  resave = true;
               }
               if (!NBTTags.has(propertyNbt, "pushReaction", 8)) {
                  propertyNbt.putString("pushReaction", "DESTROY");
                  resave = true;
               }
               Identifier location = Identifier.fromNamespaceAndPath(CustomNpcs.MODID, name);
               CustomFluidType fluidType = CustomFluidTypes.getFluidType(location);
               if (fluidType != null) { // register fluid
                  registryNbt = nbtBlock;
                  CompoundTag nbtType = nbtBlock.getCompoundOrEmpty("FluidType");
                  CompoundTag nbtProperties = nbtBlock.getCompoundOrEmpty("Properties");
                  int tickRate = NBTTags.has(nbtType, "tickRate", 3) ? nbtType.getIntOr("tickRate", 0) : 5;
                  int slopeFindDistance = NBTTags.has(nbtType, "slopeFindDistance", 3) ? nbtType.getIntOr("slopeFindDistance", 0) : 4;
                  int levelDecreasePerBlock = NBTTags.has(nbtType, "levelDecreasePerBlock", 3) ? nbtType.getIntOr("levelDecreasePerBlock", 0) : 1;
                  float explosionResistance = Math.max(0.0F, NBTTags.has(nbtProperties, "explosionResistance", 5) ? nbtProperties.getFloatOr("explosionResistance", 1.0f) : 1.0f);
                  CustomFluid source = new CustomFluid.Source(location, nbtBlock, fluidType,
                          slopeFindDistance, levelDecreasePerBlock, explosionResistance, tickRate);
                  CustomFluid flowing = new CustomFluid.Flowing(Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "flowing_" + location.getPath()), nbtBlock,
                          fluidType, slopeFindDistance, levelDecreasePerBlock, explosionResistance, tickRate);
                  BucketItem bucket = noppes.npcs.util.Reg.withId(Registries.ITEM, Identifier.fromNamespaceAndPath(CustomNpcs.MODID, location.getPath().replace("fluid_", "") + "_bucket"),
                          () -> new BucketItem(source, (noppes.npcs.util.Reg.itemProps()).craftRemainder(Items.BUCKET).stacksTo(1)));
                  CustomBottleItem bottle = noppes.npcs.util.Reg.withId(Registries.ITEM, Identifier.fromNamespaceAndPath(CustomNpcs.MODID, location.getPath().replace("fluid_", "") + "_bottle"),
                          () -> new CustomBottleItem(source, (noppes.npcs.util.Reg.itemProps()).craftRemainder(Items.GLASS_BOTTLE).stacksTo(LayeredCauldronBlock.MAX_FILL_LEVEL)));
                  Identifier blockId = Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "custom_" + nbtBlock.getStringOr("RegistryName", ""));
                  // 26.3 LiquidBlock asks its fluid for the source while being built: link the fluids first
                  flowing.setLinks(source, flowing, null, bucket, bottle);
                  source.setLinks(source, flowing, null, bucket, bottle);
                  CustomBlockLiquid block = new CustomBlockLiquid(location, () -> source, getProperty(nbtBlock).setId(ResourceKey.create(Registries.BLOCK, blockId)), nbtBlock);
                  flowing.setLinks(source, flowing, block, bucket, bottle);
                  source.setLinks(source, flowing, block, bucket, bottle);
                  noppes.npcs.util.Reg.register(event, flowing.getLocation(), () -> flowing);
                  noppes.npcs.util.Reg.register(event, source.getLocation(), () -> source);
                  LogWriter.debug("Load Custom Fluid: \"" + location + "\"");
                  customfluid.put(location.toString(), source);
               }
            } // Liquid
         }
         registryNbt = null;
         if (resave) { Util.instance.saveFile(blocksFile, nbtBlocks); }
      } // 1
      if (event.getRegistryKey().equals(Registries.BLOCK)) {
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcredstoneblock", () -> redstone = new BlockNpcRedstone());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcmailbox", () -> mailbox = new BlockMailbox(0));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcmailbox2", () -> mailbox2 = new BlockMailbox(1));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcmailbox3", () -> mailbox3 = new BlockMailbox(2));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcwaypoint", () -> waypoint = new BlockWaypoint());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcborder", () -> border = new BlockBorder());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcscripted", () -> scripted = new BlockScripted());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcscripteddoor", () -> scripted_door = new BlockScriptedDoor());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npcbuilderblock", () -> builder = new BlockBuilder());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npccopyblock", () -> copy = new BlockCopy());
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":npccarpentybench", () -> carpenty = new BlockCarpentryBench());

         // Custom Blocks
         List<String> names = new ArrayList<>();
         names.add(CustomNpcs.MODID + ":npcredstoneblock");
         names.add(CustomNpcs.MODID + ":npcmailbox");
         names.add(CustomNpcs.MODID + ":npcmailbox2");
         names.add(CustomNpcs.MODID + ":npcmailbox3");
         names.add(CustomNpcs.MODID + ":npcwaypoint");
         names.add(CustomNpcs.MODID + ":npcborder");
         names.add(CustomNpcs.MODID + ":npcscripted");
         names.add(CustomNpcs.MODID + ":npcscripteddoor");
         names.add(CustomNpcs.MODID + ":npcbuilderblock");
         names.add(CustomNpcs.MODID + ":npccopyblock");
         names.add(CustomNpcs.MODID + ":npccarpentybench");
         File blocksFile = new File(CustomNpcs.Dir, "custom_blocks.js");
         CompoundTag nbtBlocks = getBlocksNbt(blocksFile);
         boolean resave = nbtBlocks.getBooleanOr("resave", false);
         nbtBlocks.remove("resave");

         for (int i = 0; i < nbtBlocks.getListOrEmpty("Blocks").size(); i++) {
            CompoundTag nbtBlock = nbtBlocks.getListOrEmpty("Blocks").getCompoundOrEmpty(i);
            if (!NBTTags.has(nbtBlock, "RegistryName", 8) || !NBTTags.has(nbtBlock, "BlockType", 1)
                    || nbtBlock.getStringOr("RegistryName", "").isEmpty() || nbtBlock.getByteOr("BlockType", (byte) 0) < (byte) 0
                    || nbtBlock.getByteOr("BlockType", (byte) 0) > (byte) 6) {
               LogWriter.error("Attempt to load block pos: " + i + "; name: \"" + nbtBlock.getStringOr("RegistryName", "") + "\" - failed");
               continue;
            }
            String preName = nbtBlock.getStringOr("RegistryName", "");
            String name = NoppesUtilServer.validPath(preName);
            if (!preName.equals(name)) {
               nbtBlock.putString("RegistryName", name);
               resave = true;
            }
            String location = CustomNpcs.MODID + ":custom_" + name;
            if (!NBTTags.has(nbtBlock, "Properties", 10)) {
               nbtBlock.put("Properties", new CompoundTag());
               resave = true;
            }
            if (nbtBlock.getByteOr("BlockType", (byte) 0) != (byte) 1 &&
                    NBTTags.has(nbtBlock.getCompoundOrEmpty("Properties"), "liquid", 1) &&
                    nbtBlock.getCompoundOrEmpty("Properties").getBooleanOr("liquid", false)) {
               nbtBlock.getCompoundOrEmpty("Properties").putBoolean("liquid", false);
               resave = true;
            }
            registryNbt = nbtBlock;
            BlockBehaviour.Properties prop = getProperty(nbtBlock).setId(ResourceKey.create(Registries.BLOCK, Identifier.parse(location)));
            switch (nbtBlock.getByteOr("BlockType", (byte) 0)) {
               case (byte) 1: {
                  if (name.equals("liquidexample") && !NBTTags.has(nbtBlock, "-Description", 8)) {
                     nbtBlock.putString("-Description", ModData.getExampleLiquid().getStringOr("-Description", ""));
                     resave = true;
                  }
                  ICustomElement element = customfluid.get(CustomNpcs.MODID + ":custom_fluid_" + name);
                  if (element instanceof CustomFluid fluid && fluid.getBlock() != null) {
                     registryBlock(location, fluid.getBlock(), names, nbtBlock.getBooleanOr("CreateDefaultFiles", false), event);
                     registryBlock(location + "_cauldron",
                             new CustomCauldronBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WATER_CAULDRON).setId(ResourceKey.create(Registries.BLOCK, Identifier.parse(location + "_cauldron"))),
                                     new CauldronInteraction.Dispatcher(), fluid, nbtBlock),
                             names, nbtBlock.getBooleanOr("CreateDefaultFiles", false), event);

                  }
                  break;
               } // Liquid
               case (byte) 2: {
                  if (NBTTags.has(nbtBlock, "SoundOpen", 8)) {
                     String n = nbtBlock.getStringOr("SoundOpen", "");
                     String v = NoppesUtilServer.validPath(n);
                     if (!n.equals(v)) {
                        nbtBlock.putString("SoundOpen", v);
                        resave = true;
                     }
                  }
                  if (NBTTags.has(nbtBlock, "SoundClose", 8)) {
                     String n = nbtBlock.getStringOr("SoundClose", "");
                     String v = NoppesUtilServer.validPath(n);
                     if (!n.equals(v)) {
                        nbtBlock.putString("SoundClose", v);
                        resave = true;
                     }
                  }
                  if (NBTTags.has(nbtBlock, "-Description", 8)) {
                     if (name.equals("chestexample")) {
                        nbtBlock.putString("-Description", ModData.getExampleChest().getStringOr("-Description", ""));
                        nbtBlock.putBoolean("IsChest", true);
                     }
                     else {
                        nbtBlock.putString("-Description", ModData.getExampleContainer().getStringOr("-Description", ""));
                        nbtBlock.remove("IsChest");
                     }
                     resave = true;
                  }
                  registryBlock(location, new CustomChest(prop, nbtBlock), names, nbtBlock.getBooleanOr("CreateDefaultFiles", false), event);
                  break;
               } // Chest
               case (byte) 3: {
                  if (name.equals("stairsexample") && !NBTTags.has(nbtBlock, "-Description", 8)) {
                     nbtBlock.putString("-Description", ModData.getExampleStairs().getStringOr("-Description", ""));
                     resave = true;
                  }
                  Block planks = null;
                  if (NBTTags.has(nbtBlock, "Planks", 8)) {
                     planks = BuiltInRegistries.BLOCK.getValue(Identifier.parse(nbtBlock.getStringOr("Planks", "")));
                  }
                  if (planks == null) { planks = Blocks.OAK_PLANKS; }
                  registryBlock(location, new CustomBlockStairs(planks.defaultBlockState(), prop, nbtBlock), names,
                          nbtBlock.getBooleanOr("CreateDefaultFiles", false), event);
                  break;
               } // Stairs
               case (byte) 4: {
                  if (name.equals("slabexample") && !NBTTags.has(nbtBlock, "-Description", 8)) {
                     nbtBlock.putString("-Description", ModData.getExampleSlab().getStringOr("-Description", ""));
                     resave = true;
                  }
                  registryBlock(location, new CustomBlockSlab(prop, nbtBlock), names,
                          nbtBlock.getBooleanOr("CreateDefaultFiles", false), event);
                  break;
               } // Slab
               case (byte) 5: {
                  if (NBTTags.has(nbtBlock, "DimensionID", 8)) {
                     String n = nbtBlock.getStringOr("DimensionID", "");
                     String v = NoppesUtilServer.validPath(n);
                     if (!n.equals(v)) {
                        nbtBlock.putString("DimensionID", v);
                        resave = true;
                     }
                  }
                  if (NBTTags.has(nbtBlock, "HomeDimensionID", 8)) {
                     String n = nbtBlock.getStringOr("HomeDimensionID", "");
                     String v = NoppesUtilServer.validPath(n);
                     if (!n.equals(v)) {
                        nbtBlock.putString("HomeDimensionID", v);
                        resave = true;
                     }
                  }
                  if (NBTTags.has(nbtBlock, "RenderData", 10) && nbtBlock.getCompoundOrEmpty("RenderData").contains("SpawnParticle")) {
                     String n = nbtBlock.getCompoundOrEmpty("RenderData").getStringOr("SpawnParticle", "");
                     String v = NoppesUtilServer.validPath(n);
                     if (!n.equals(v)) {
                        nbtBlock.getCompoundOrEmpty("RenderData").putString("SpawnParticle", v);
                        resave = true;
                     }
                  }
                  if (name.equals("portalexample") && !NBTTags.has(nbtBlock, "-Description", 8)) {
                     nbtBlock.putString("-Description", ModData.getExamplePortal().getStringOr("-Description", ""));
                     resave = true;
                  }
                  registryBlock(location, new CustomBlockPortal(prop, nbtBlock), names,
                          nbtBlock.getBooleanOr("CreateDefaultFiles", false), event);
                  break;
               } // Portal
               case (byte) 6: {
                  if (name.equals("doorexample") && !NBTTags.has(nbtBlock, "-Description", 8)) {
                     nbtBlock.putString("-Description", ModData.getExampleDoor().getStringOr("-Description", ""));
                     resave = true;
                  }
                  registryBlock(location, new CustomDoor(prop, getSetType(nbtBlock), nbtBlock), names,
                          nbtBlock.getBooleanOr("CreateDefaultFiles", false), event);
                  break;
               } // Door
               default: {
                  if (name.equals("blockexample") && NBTTags.has(nbtBlock, "-Description", 8)) {
                     nbtBlock.putString("-Description", ModData.getExampleBlock().getStringOr("-Description", ""));
                     resave = true;
                  }
                  registryBlock(location, new CustomBlock(prop, nbtBlock), names,
                          nbtBlock.getBooleanOr("CreateDefaultFiles", false), event);
                  break;
               } // Simple
            }
            if (nbtBlock.getBooleanOr("CreateDefaultFiles", false)) {
               nbtBlock.remove("CreateDefaultFiles");
               resave = true;
            }
         }
         if (resave) { Util.instance.saveFile(blocksFile, nbtBlocks); }
         registryNbt = null;
         // Sorting:
         List<Map.Entry<ICustomElement, Item>> entries = new ArrayList<>(customblocks.entrySet());
         entries.sort(Comparator.comparing((Map.Entry<ICustomElement, Item> entry) -> entry.getKey().getElementType())
                 .thenComparing((entry) -> entry.getKey().getCustomName()));
         customblocks.clear();
         for (Map.Entry<ICustomElement, Item> entry : entries) { customblocks.put(entry.getKey(), entry.getValue()); }
      } // 2
      if (event.getRegistryKey().equals(Registries.BLOCK_ENTITY_TYPE)) {
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":tileblockanvil", () -> tile_anvil = (BlockEntityType<TileBlockAnvil>) createTile(TileBlockAnvil::new, carpenty));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":tilenpcborder", () -> tile_border = (BlockEntityType<TileBorder>) createTile(TileBorder::new, border));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":tilenpcbuilder", () -> tile_builder = (BlockEntityType<TileBuilder>) createTile(TileBuilder::new, builder));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":tilenpccopy", () -> tile_copy = (BlockEntityType<TileCopy>) createTile(TileCopy::new, copy));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":tilemailbox", () -> tile_mailbox = (BlockEntityType<TileMailbox>) createTile(TileMailbox::new, mailbox, mailbox2, mailbox3));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":tileredstoneblock", () -> tile_redstoneblock = (BlockEntityType<TileRedstoneBlock>) createTile(TileRedstoneBlock::new, redstone));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":tilenpcscripted", () -> tile_scripted = (BlockEntityType<TileScripted>) createTile(TileScripted::new, scripted));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":tilenpcscripteddoor", () -> tile_scripteddoor = (BlockEntityType<TileScriptedDoor>) createTile(TileScriptedDoor::new, scripted_door));
         noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":tilewaypoint", () -> tile_waypoint = (BlockEntityType<TileWaypoint>) createTile(TileWaypoint::new, waypoint));
         // custom
         List<CustomBlockPortal> portals = new ArrayList<>();
         List<CustomChest> chests = new ArrayList<>();
         for (ICustomElement element : customblocks.keySet()) {
            if (element instanceof CustomBlockPortal portal) { portals.add(portal); }
            else if (element instanceof CustomChest chest) { chests.add(chest); }
         }
         if (!portals.isEmpty()) {
            noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":tilecustomportal", () -> tile_custom_portal = (BlockEntityType<CustomTileEntityPortal>) createTile(CustomTileEntityPortal::new, portals.toArray(new Block[0])));
         }
         if (!chests.isEmpty()) {
            noppes.npcs.util.Reg.register(event, CustomNpcs.MODID + ":tilecustomchest", () -> tile_custom_chest = (BlockEntityType<CustomTileEntityChest>) createTile(CustomTileEntityChest::new, chests.toArray(new Block[0])));
         }
      } // 12
      CustomNpcs.debugData.end("Mod");
   }

   public static CompoundTag getBlocksNbt(File file) {
      CompoundTag compound = ModData.getExampleBlocks().copy();
      ListTag listBlocks = compound.getListOrEmpty("Blocks");

      CompoundTag nbtInFile = new CompoundTag();
      boolean resave = false;
      try { if (file.exists()) { nbtInFile = NBTJsonUtil.LoadFile(file); } }
      catch (Exception e) { LogWriter.error("Try Load " + file.getName() + ": ", e); }

      List<String> names = new ArrayList<>();
      ListTag listInFile = nbtInFile.getListOrEmpty("Blocks");
      ListTag exampleBlocks = listBlocks.copy();
      for (int i = 0; i < listInFile.size(); i++) {
         CompoundTag nbtBlock = listInFile.getCompoundOrEmpty(i);
         String name = nbtBlock.getStringOr("RegistryName", "");
         boolean isExample = false;
         for (int j = 0; j < exampleBlocks.size(); j++) {
            if (name.equals(exampleBlocks.getCompoundOrEmpty(j).getStringOr("RegistryName", ""))) {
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
            nbtBlock.putString("RegistryName", name);
            resave = true;
         }
         names.add(name);
         if (!isExample) { listBlocks.add(nbtBlock); }
      }
      compound.putBoolean("resave", resave);
      return compound;
   }

   private static void registryBlock(String location, Block block, List<String> names, boolean defFiles, RegisterEvent registry) {
      if (names.contains(location) || Block.getId(block.defaultBlockState()) > 0 || !(block instanceof ICustomElement element)) {
         LogWriter.error("Attempt to load a registered block \"" + location + "\"");
         return;
      }
      boolean isExample = location.endsWith(":custom_blockexample") || location.endsWith(":custom_liquidexample") ||
              location.endsWith(":custom_facingblockexample") || location.endsWith(":custom_stairsexample") ||
              location.endsWith(":custom_slabexample") || location.endsWith(":custom_portalexample") || location.endsWith(":custom_chestexample")
              || location.endsWith(":custom_containerexample") || location.endsWith(":custom_doorexample");
      if (isExample || defFiles) { CustomNpcs.proxy.createAllFiles((ICustomElement) block); }
      LogWriter.info("Load Custom Block \"" + location + "\"");
      if (!(block instanceof CustomBlockLiquid)) {
         Identifier itemId = Identifier.parse(location);
         customblockItemIds.put(element, itemId);
         if (block instanceof CustomDoor door) { customblocks.put(element, noppes.npcs.util.Reg.withId(Registries.ITEM, itemId, () -> new DoubleHighBlockItem(door, noppes.npcs.util.Reg.itemProps().useBlockDescriptionPrefix()))); }
         else { customblocks.put(element, noppes.npcs.util.Reg.withId(Registries.ITEM, itemId, () -> new ItemNpcBlock(block, noppes.npcs.util.Reg.itemProps().useBlockDescriptionPrefix()))); }
      }
      names.add(location);
      registry.register(Registries.BLOCK, Identifier.parse(location), () -> block);
   }

   @SuppressWarnings("deprecation")
   public static BlockBehaviour.Properties getProperty(CompoundTag nbtBlock) {
      BlockBehaviour.Properties properties = noppes.npcs.util.Reg.blockProps();
      CompoundTag nbtProperties = nbtBlock.getCompoundOrEmpty("Properties");

      if (NBTTags.has(nbtProperties, "noCollission", 1) && nbtProperties.getBooleanOr("noCollission", false)) { properties.noCollision(); }
      if (NBTTags.has(nbtProperties, "noOcclusion", 1) && nbtProperties.getBooleanOr("noOcclusion", false)) { properties.noOcclusion(); }
      if (NBTTags.has(nbtProperties, "randomTicks", 1) && nbtProperties.getBooleanOr("randomTicks", false)) { properties.randomTicks(); }
      if (NBTTags.has(nbtProperties, "dynamicShape", 1) && nbtProperties.getBooleanOr("dynamicShape", false)) { properties.dynamicShape(); }
      if (NBTTags.has(nbtProperties, "ignitedByLava", 1) && nbtProperties.getBooleanOr("ignitedByLava", false)) { properties.ignitedByLava(); }
      if (NBTTags.has(nbtProperties, "liquid", 1) && nbtProperties.getBooleanOr("liquid", false)) { properties.liquid(); }
      if (NBTTags.has(nbtProperties, "forceSolidOn", 1) && nbtProperties.getBooleanOr("forceSolidOn", false)) { properties.forceSolidOn(); }
      if (NBTTags.has(nbtProperties, "forceSolidOff", 1) && nbtProperties.getBooleanOr("forceSolidOff", false)) { properties.forceSolidOff(); }
      if (NBTTags.has(nbtProperties, "isAir", 1) && nbtProperties.getBooleanOr("isAir", false)) { properties.air(); }
      if (NBTTags.has(nbtProperties, "noParticlesOnBreak", 1) && nbtProperties.getBooleanOr("noParticlesOnBreak", false)) { properties.noTerrainParticles(); }
      if (NBTTags.has(nbtProperties, "replaceable", 1) && nbtProperties.getBooleanOr("replaceable", false)) { properties.replaceable(); }
      if (NBTTags.has(nbtProperties, "noLootTable", 1) && nbtProperties.getBooleanOr("noLootTable", false)) { properties.noLootTable(); }
      if (NBTTags.has(nbtProperties, "requiresCorrectToolForDrops", 1) && nbtProperties.getBooleanOr("requiresCorrectToolForDrops", false)) { properties.requiresCorrectToolForDrops(); }

      if (NBTTags.has(nbtProperties, "lightLevel", 3)) { properties.lightLevel((state) -> nbtProperties.getIntOr("lightLevel", 0)); }

      if (NBTTags.has(nbtProperties, "friction", 5)) { properties.friction(ValueUtil.correctFloat(nbtProperties.getFloatOr("friction", 0.0F), 0.0f, 1.0f)); }
      if (NBTTags.has(nbtProperties, "speedFactor", 5)) { properties.speedFactor(ValueUtil.correctFloat(nbtProperties.getFloatOr("speedFactor", 0.0F), 0.05f, 10.0f)); }
      if (NBTTags.has(nbtProperties, "jumpFactor", 5)) { properties.jumpFactor(ValueUtil.correctFloat(nbtProperties.getFloatOr("jumpFactor", 0.0F), 0.05f, 10.0f)); }
      if (NBTTags.has(nbtProperties, "destroyTime", 5)) { properties.destroyTime(nbtProperties.getFloatOr("destroyTime", 0.0F)); }
      if (NBTTags.has(nbtProperties, "explosionResistance", 5)) { properties.explosionResistance(nbtProperties.getFloatOr("explosionResistance", 0.0F)); }

      if (NBTTags.has(nbtProperties, "mapColor", 8)) { properties.mapColor(getMapColor(nbtProperties.getStringOr("mapColor", "").toLowerCase())); }
      if (NBTTags.has(nbtProperties, "mapColor", 3)) {
         try {
            Constructor<MapColor> constructor = MapColor.class.getDeclaredConstructor(int.class, int.class);
            constructor.trySetAccessible();
            properties.mapColor(constructor.newInstance(62, nbtProperties.getIntOr("mapColor", 0)));
         }
         catch (Exception e) { LogWriter.error(e); }
      }

      if (NBTTags.has(nbtProperties, "sound", 8)) { properties.sound(getSound(nbtProperties.getStringOr("sound", "").toLowerCase())); }
      if (NBTTags.has(nbtProperties, "sound", 10)) {
         CompoundTag nbt = nbtProperties.getCompoundOrEmpty("sound");
         SoundEvent breakSound = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(nbt.getStringOr("breakSound", "")));
         if (breakSound == null) { breakSound = SoundEvents.EMPTY; }
         SoundEvent stepSound = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(nbt.getStringOr("stepSound", "")));
         if (stepSound == null) { stepSound = SoundEvents.EMPTY; }
         SoundEvent placeSound = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(nbt.getStringOr("placeSound", "")));
         if (placeSound == null) { placeSound = SoundEvents.EMPTY; }
         SoundEvent hitSound = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(nbt.getStringOr("hitSound", "")));
         if (hitSound == null) { hitSound = SoundEvents.EMPTY; }
         SoundEvent fallSound = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(nbt.getStringOr("fallSound", "")));
         if (fallSound == null) { fallSound = SoundEvents.EMPTY; }
         properties.sound(new SoundType(NBTTags.has(nbt, "volume", 5) ? ValueUtil.correctFloat(nbt.getFloatOr("volume", 0.0F), 0.05f, 5.0f) : 1.0f,
                 NBTTags.has(nbt, "pitch", 5) ? ValueUtil.correctFloat(nbt.getFloatOr("volume", 0.0F), 0.05f, 5.0f) : 1.0f,
                 breakSound,
                 stepSound,
                 placeSound,
                 hitSound,
                 fallSound));
      }
      if (NBTTags.has(nbtProperties, "pushReaction", 8)) { properties.pushReaction(getPushReaction(nbtProperties.getStringOr("pushReaction", "").toLowerCase())); }

      if (NBTTags.has(nbtProperties, "isValidSpawn", 8)) {
         switch (nbtProperties.getStringOr("isValidSpawn", "").toLowerCase()) {
            case "always" -> properties.isValidSpawn((state, level, pos, entityType) -> true);
            case "never" -> properties.isValidSpawn((state, level, pos, entityType) -> false);
            case "ocelotorparrot" -> properties.isValidSpawn((state, level, pos, entityType) -> entityType == EntityTypes.OCELOT || entityType == EntityTypes.PARROT);
            case "polarbear" -> properties.isValidSpawn((state, level, pos, entityType) -> entityType == EntityTypes.POLAR_BEAR);
            case "fireimmune" -> properties.isValidSpawn((state, level, pos, entityType) -> entityType.fireImmune());
            default -> properties.isValidSpawn((state, level, pos, entityType) -> {
               String name = NoppesUtilServer.validPath(nbtProperties.getStringOr("isValidSpawn", ""));
               EntityType<?> eType = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(name));
               return eType != null ? entityType == eType : state.isFaceSturdy(level, pos, Direction.UP) && state.getLightEmission(level, pos) < 14;
            });
         }
      }
      if (NBTTags.has(nbtProperties, "isRedstoneConductor", 8)) {
         switch (nbtProperties.getStringOr("isRedstoneConductor", "").toLowerCase()) {
            case "always" -> properties.isRedstoneConductor((state, level, pos) -> true);
            case "never" -> properties.isRedstoneConductor((state, level, pos) -> false);
         }
      }
      if (NBTTags.has(nbtProperties, "isSuffocating", 8)) {
         switch (nbtProperties.getStringOr("isSuffocating", "").toLowerCase()) {
            case "never" -> properties.isSuffocating((state, level, pos) -> false);
            case "pistonbase" -> properties.isSuffocating((state, level, pos) -> !state.getValue(PistonBaseBlock.EXTENDED));
            case "shulkerbox" -> properties.isSuffocating((state, level, pos) -> {
               if (level.getBlockEntity(pos) instanceof ShulkerBoxBlockEntity tile) {
                  return tile.isClosed();
               }
               return true;
            });
         }
      }
      if (NBTTags.has(nbtProperties, "isViewBlocking", 8)) {
         switch (nbtProperties.getStringOr("isViewBlocking", "").toLowerCase()) {
            case "always" -> properties.isViewBlocking((state, level, pos, box) -> true);
            case "never" -> properties.isViewBlocking((state, level, pos, box) -> false);
            case "snowlayers" -> properties.isViewBlocking((state, level, pos, box) -> state.getValue(SnowLayerBlock.LAYERS) >= 8);
            case "pistonbase" -> properties.isViewBlocking((state, level, pos, box) -> !state.getValue(PistonBaseBlock.EXTENDED));
            case "shulkerbox" -> properties.isViewBlocking((state, level, pos, box) -> {
               if (level.getBlockEntity(pos) instanceof ShulkerBoxBlockEntity tile) {
                  return tile.isClosed();
               }
               return true;
            });
         }
      }
      if (NBTTags.has(nbtProperties, "hasPostProcess", 8) && nbtProperties.getStringOr("hasPostProcess", "").equalsIgnoreCase("always")) {
         properties.postProcess((state, level, pos) -> pos);
      }
      if (NBTTags.has(nbtProperties, "emissiveRendering", 8)) {
         switch (nbtProperties.getStringOr("emissiveRendering", "").toLowerCase()) {
            case "always" -> properties.emissiveRendering(state -> true);
            case "sculksensorblock" -> properties.emissiveRendering(state -> SculkSensorBlock.getPhase(state) == SculkSensorPhase.ACTIVE);
         }
      }
      if (NBTTags.has(nbtProperties, "offsetType", 8)) {
         switch (nbtProperties.getStringOr("offsetType", "").toLowerCase()) {
            case "xz" -> properties.offsetType(BlockBehaviour.OffsetType.XZ);
            case "xyz" -> properties.offsetType(BlockBehaviour.OffsetType.XYZ);
            default ->  properties.offsetType(BlockBehaviour.OffsetType.NONE);
         }
      }
      if (NBTTags.has(nbtProperties, "instrument", 8)) {
         switch (nbtProperties.getStringOr("instrument", "").toLowerCase()) {
            case "harp" -> properties.instrument(NoteBlockInstrument.HARP);
            case "basedrum" -> properties.instrument(NoteBlockInstrument.BASEDRUM);
            case "snare" -> properties.instrument(NoteBlockInstrument.SNARE);
            case "hat" -> properties.instrument(NoteBlockInstrument.HAT);
            case "bass" -> properties.instrument(NoteBlockInstrument.BASS);
            case "flute" -> properties.instrument(NoteBlockInstrument.FLUTE);
            case "bell" -> properties.instrument(NoteBlockInstrument.BELL);
            case "guitar" -> properties.instrument(NoteBlockInstrument.GUITAR);
            case "chime" -> properties.instrument(NoteBlockInstrument.CHIME);
            case "xylophone" -> properties.instrument(NoteBlockInstrument.XYLOPHONE);
            case "iron_xylophone" -> properties.instrument(NoteBlockInstrument.IRON_XYLOPHONE);
            case "cow_bell" -> properties.instrument(NoteBlockInstrument.COW_BELL);
            case "didgeridoo" -> properties.instrument(NoteBlockInstrument.DIDGERIDOO);
            case "bit" -> properties.instrument(NoteBlockInstrument.BIT);
            case "banjo" -> properties.instrument(NoteBlockInstrument.BANJO);
            case "pling" -> properties.instrument(NoteBlockInstrument.PLING);
            case "zombie" -> properties.instrument(NoteBlockInstrument.ZOMBIE);
            case "skeleton" -> properties.instrument(NoteBlockInstrument.SKELETON);
            case "creeper" -> properties.instrument(NoteBlockInstrument.CREEPER);
            case "dragon" -> properties.instrument(NoteBlockInstrument.DRAGON);
            case "wither_skeleton" -> properties.instrument(NoteBlockInstrument.WITHER_SKELETON);
            case "piglin" -> properties.instrument(NoteBlockInstrument.PIGLIN);
            case "custom_head" -> properties.instrument(NoteBlockInstrument.CUSTOM_HEAD);
         }
      }
      if (NBTTags.has(nbtProperties, "lootFrom", 8)) {
         // 26.3: a block's loot table is named by its id; lootFrom becomes that block's table
         Identifier lootFrom = Identifier.parse(nbtProperties.getStringOr("lootFrom", ""));
         properties.overrideLootTable(Optional.of(ResourceKey.create(Registries.LOOT_TABLE, lootFrom.withPrefix("blocks/"))));
      }
      if (NBTTags.has(nbtProperties, "lootTable", 8)) {
         properties.overrideLootTable(Optional.of(ResourceKey.create(Registries.LOOT_TABLE, Identifier.parse(nbtProperties.getStringOr("lootTable", "")))));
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

      return properties;
   }

   private static BlockSetType getSetType(CompoundTag nbtBlock) {
      CompoundTag blockSetType = nbtBlock.getCompoundOrEmpty("BlockSetType");
      if (NBTTags.has(blockSetType, "Name", 8)) {
         String name = blockSetType.getStringOr("Name", "");
         Optional<BlockSetType> bst = BlockSetType.values().filter(setType -> setType.name().equals(name)).findAny();
         if (bst.isPresent()) { return bst.get(); }

         SoundType soundType = getSound(blockSetType.getStringOr("SoundType", ""));
         if (soundType == SoundType.EMPTY) { soundType = SoundType.WOOD; }
         SoundEvent doorClose = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(blockSetType.getStringOr("SoundDoorClose", "")));
         if (doorClose == null) { doorClose = SoundEvents.WOODEN_DOOR_CLOSE; }
         SoundEvent doorOpen = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(blockSetType.getStringOr("SoundDoorOpen", "")));
         if (doorOpen == null) { doorOpen = SoundEvents.WOODEN_DOOR_OPEN; }
         SoundEvent trapDoorClose = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(blockSetType.getStringOr("SoundTrapDoorClose", "")));
         if (trapDoorClose == null) { trapDoorClose = SoundEvents.WOODEN_TRAPDOOR_CLOSE; }
         SoundEvent trapDoorOpen = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(blockSetType.getStringOr("SoundTrapDoorOpen", "")));
         if (trapDoorOpen == null) { trapDoorOpen = SoundEvents.WOODEN_TRAPDOOR_OPEN; }
         SoundEvent plateClickOff = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(blockSetType.getStringOr("SoundPlateClickOff", "")));
         if (plateClickOff == null) { plateClickOff = SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_OFF; }
         SoundEvent plateClickOn = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(blockSetType.getStringOr("SoundPlateClickOn", "")));
         if (plateClickOn == null) { plateClickOn = SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_ON; }
         SoundEvent buttonClickOff = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(blockSetType.getStringOr("SoundButtonClickOff", "")));
         if (buttonClickOff == null) { buttonClickOff = SoundEvents.WOODEN_BUTTON_CLICK_OFF; }
         SoundEvent buttonClickOn = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(blockSetType.getStringOr("SoundButtonClickOn", "")));
         if (buttonClickOn == null) { buttonClickOn = SoundEvents.WOODEN_BUTTON_CLICK_ON; }
         boolean byHand = !NBTTags.has(blockSetType, "CanOpenByHand", 1) || blockSetType.getBooleanOr("CanOpenByHand", false);
         return new BlockSetType(name, byHand, byHand, true, BlockSetType.PressurePlateSensitivity.EVERYTHING,
                 soundType, doorClose, doorOpen, trapDoorClose, trapDoorOpen, plateClickOff, plateClickOn, buttonClickOff, buttonClickOn);
      }
      return BlockSetType.OAK;
   }

   @SuppressWarnings("ConstantConditions")
   private static BlockEntityType<?> createTile(BlockEntitySupplier<?> factoryIn, Block... blocks) {
      return new BlockEntityType<>(factoryIn, blocks);
   }

   private static MapColor getMapColor(@Nonnull String name) {
      return switch (name) {
         case "grass" -> MapColor.GRASS;
         case "sand" -> MapColor.SAND;
         case "wool" -> MapColor.WOOL;
         case "fire" -> MapColor.FIRE;
         case "ice" -> MapColor.ICE;
         case "metal" -> MapColor.METAL;
         case "plant" -> MapColor.PLANT;
         case "snow" -> MapColor.SNOW;
         case "clay" -> MapColor.CLAY;
         case "dirt" -> MapColor.DIRT;
         case "stone" -> MapColor.STONE;
         case "water" -> MapColor.WATER;
         case "wood" -> MapColor.WOOD;
         case "quartz" -> MapColor.QUARTZ;
         case "color_light_blue" -> MapColor.COLOR_LIGHT_BLUE;
         case "color_light_green" -> MapColor.COLOR_LIGHT_GREEN;
         case "color_light_gray" -> MapColor.COLOR_LIGHT_GRAY;
         case "color_orange" -> MapColor.COLOR_ORANGE;
         case "color_magenta" -> MapColor.COLOR_MAGENTA;
         case "color_yellow" -> MapColor.COLOR_YELLOW;
         case "color_pink" -> MapColor.COLOR_PINK;
         case "color_gray" -> MapColor.COLOR_GRAY;
         case "color_cyan" -> MapColor.COLOR_CYAN;
         case "color_purple" -> MapColor.COLOR_PURPLE;
         case "color_blue" -> MapColor.COLOR_BLUE;
         case "color_brown" -> MapColor.COLOR_BROWN;
         case "color_green" -> MapColor.COLOR_GREEN;
         case "color_red" -> MapColor.COLOR_RED;
         case "color_black" -> MapColor.COLOR_BLACK;
         case "gold" -> MapColor.GOLD;
         case "diamond" -> MapColor.DIAMOND;
         case "lapis" -> MapColor.LAPIS;
         case "emerald" -> MapColor.EMERALD;
         case "podzol" -> MapColor.PODZOL;
         case "nether" -> MapColor.NETHER;
         case "terracotta_light_blue" -> MapColor.TERRACOTTA_LIGHT_BLUE;
         case "terracotta_light_green" -> MapColor.TERRACOTTA_LIGHT_GREEN;
         case "terracotta_light_gray" -> MapColor.TERRACOTTA_LIGHT_GRAY;
         case "terracotta_white" -> MapColor.TERRACOTTA_WHITE;
         case "terracotta_orange" -> MapColor.TERRACOTTA_ORANGE;
         case "terracotta_magenta" -> MapColor.TERRACOTTA_MAGENTA;
         case "terracotta_yellow" -> MapColor.TERRACOTTA_YELLOW;
         case "terracotta_pink" -> MapColor.TERRACOTTA_PINK;
         case "terracotta_gray" -> MapColor.TERRACOTTA_GRAY;
         case "terracotta_cyan" -> MapColor.TERRACOTTA_CYAN;
         case "terracotta_purple" -> MapColor.TERRACOTTA_PURPLE;
         case "terracotta_blue" -> MapColor.TERRACOTTA_BLUE;
         case "terracotta_brown" -> MapColor.TERRACOTTA_BROWN;
         case "terracotta_green" -> MapColor.TERRACOTTA_GREEN;
         case "terracotta_red" -> MapColor.TERRACOTTA_RED;
         case "terracotta_black" -> MapColor.TERRACOTTA_BLACK;
         case "crimson_nylium" -> MapColor.CRIMSON_NYLIUM;
         case "crimson_stem" -> MapColor.CRIMSON_STEM;
         case "crimson_hyphae" -> MapColor.CRIMSON_HYPHAE;
         case "warped_nylium" -> MapColor.WARPED_NYLIUM;
         case "warped_stem" -> MapColor.WARPED_STEM;
         case "warped_hyphae" -> MapColor.WARPED_HYPHAE;
         case "warped_wart_block" -> MapColor.WARPED_WART_BLOCK;
         case "deepslate" -> MapColor.DEEPSLATE;
         case "raw_iron" -> MapColor.RAW_IRON;
         case "glow_lichen" -> MapColor.GLOW_LICHEN;
         default -> MapColor.NONE;
      };
   }

   private static SoundType getSound(@Nonnull String name) {
      return switch (name) {
         case "wood" -> SoundType.WOOD;
         case "gravel" -> SoundType.GRAVEL;
         case "grass" -> SoundType.GRASS;
         case "lily_pad" -> SoundType.LILY_PAD;
         case "stone" -> SoundType.STONE;
         case "metal" -> SoundType.METAL;
         case "glass" -> SoundType.GLASS;
         case "wool" -> SoundType.WOOL;
         case "sand" -> SoundType.SAND;
         case "snow" -> SoundType.SNOW;
         case "powder_snow" -> SoundType.POWDER_SNOW;
         case "ladder" -> SoundType.LADDER;
         case "anvil" -> SoundType.ANVIL;
         case "slime_block" -> SoundType.SLIME_BLOCK;
         case "honey_block" -> SoundType.HONEY_BLOCK;
         case "wet_grass" -> SoundType.WET_GRASS;
         case "coral_block" -> SoundType.CORAL_BLOCK;
         case "bamboo" -> SoundType.BAMBOO;
         case "bamboo_sapling" -> SoundType.BAMBOO_SAPLING;
         case "scaffolding" -> SoundType.SCAFFOLDING;
         case "sweet_berry_bush" -> SoundType.SWEET_BERRY_BUSH;
         case "crop" -> SoundType.CROP;
         case "hard_crop" -> SoundType.HARD_CROP;
         case "vine" -> SoundType.VINE;
         case "nether_wart" -> SoundType.NETHER_WART;
         case "lantern" -> SoundType.LANTERN;
         case "stem" -> SoundType.STEM;
         case "nylium" -> SoundType.NYLIUM;
         case "fungus" -> SoundType.FUNGUS;
         case "roots" -> SoundType.ROOTS;
         case "shroomlight" -> SoundType.SHROOMLIGHT;
         case "weeping_vines" -> SoundType.WEEPING_VINES;
         case "twisting_vines" -> SoundType.TWISTING_VINES;
         case "soul_sand" -> SoundType.SOUL_SAND;
         case "soul_soil" -> SoundType.SOUL_SOIL;
         case "basalt" -> SoundType.BASALT;
         case "wart_block" -> SoundType.WART_BLOCK;
         case "netherrack" -> SoundType.NETHERRACK;
         case "nether_bricks" -> SoundType.NETHER_BRICKS;
         case "nether_sprouts" -> SoundType.NETHER_SPROUTS;
         case "nether_ore" -> SoundType.NETHER_ORE;
         case "bone_block" -> SoundType.BONE_BLOCK;
         case "netherite_block" -> SoundType.NETHERITE_BLOCK;
         case "ancient_debris" -> SoundType.ANCIENT_DEBRIS;
         case "lodestone" -> SoundType.LODESTONE;
         case "chain" -> SoundType.CHAIN;
         case "nether_gold_ore" -> SoundType.NETHER_GOLD_ORE;
         case "gilded_blackstone" -> SoundType.GILDED_BLACKSTONE;
         case "candle" -> SoundType.CANDLE;
         case "amethyst" -> SoundType.AMETHYST;
         case "amethyst_cluster" -> SoundType.AMETHYST_CLUSTER;
         case "small_amethyst_bud" -> SoundType.SMALL_AMETHYST_BUD;
         case "medium_amethyst_bud" -> SoundType.MEDIUM_AMETHYST_BUD;
         case "large_amethyst_bud" -> SoundType.LARGE_AMETHYST_BUD;
         case "tuff" -> SoundType.TUFF;
         case "calcite" -> SoundType.CALCITE;
         case "dripstone_block" -> SoundType.DRIPSTONE_BLOCK;
         case "pointed_dripstone" -> SoundType.POINTED_DRIPSTONE;
         case "copper" -> SoundType.COPPER;
         case "cave_vines" -> SoundType.CAVE_VINES;
         case "spore_blossom" -> SoundType.SPORE_BLOSSOM;
         case "azalea" -> SoundType.AZALEA;
         case "flowering_azalea" -> SoundType.FLOWERING_AZALEA;
         case "moss_carpet" -> SoundType.MOSS_CARPET;
         case "pink_petals" -> SoundType.PINK_PETALS;
         case "moss" -> SoundType.MOSS;
         case "big_dripleaf" -> SoundType.BIG_DRIPLEAF;
         case "small_dripleaf" -> SoundType.SMALL_DRIPLEAF;
         case "rooted_dirt" -> SoundType.ROOTED_DIRT;
         case "hanging_roots" -> SoundType.HANGING_ROOTS;
         case "azalea_leaves" -> SoundType.AZALEA_LEAVES;
         case "sculk_sensor" -> SoundType.SCULK_SENSOR;
         case "sculk_catalyst" -> SoundType.SCULK_CATALYST;
         case "sculk" -> SoundType.SCULK;
         case "sculk_vein" -> SoundType.SCULK_VEIN;
         case "sculk_shrieker" -> SoundType.SCULK_SHRIEKER;
         case "glow_lichen" -> SoundType.GLOW_LICHEN;
         case "deepslate" -> SoundType.DEEPSLATE;
         case "deepslate_bricks" -> SoundType.DEEPSLATE_BRICKS;
         case "deepslate_tiles" -> SoundType.DEEPSLATE_TILES;
         case "polished_deepslate" -> SoundType.POLISHED_DEEPSLATE;
         case "froglight" -> SoundType.FROGLIGHT;
         case "frogspawn" -> SoundType.FROGSPAWN;
         case "mangrove_roots" -> SoundType.MANGROVE_ROOTS;
         case "muddy_mangrove_roots" -> SoundType.MUDDY_MANGROVE_ROOTS;
         case "mud" -> SoundType.MUD;
         case "mud_bricks" -> SoundType.MUD_BRICKS;
         case "packed_mud" -> SoundType.PACKED_MUD;
         case "hanging_sing" -> SoundType.HANGING_SIGN;
         case "nether_wood_hanging_sing" -> SoundType.NETHER_WOOD_HANGING_SIGN;
         case "bamboo_wood_hanging_sing" -> SoundType.BAMBOO_WOOD_HANGING_SIGN;
         case "bamboo_wood" -> SoundType.BAMBOO_WOOD;
         case "nether_wood" -> SoundType.NETHER_WOOD;
         case "cherry_wood" -> SoundType.CHERRY_WOOD;
         case "cherry_sapling" -> SoundType.CHERRY_SAPLING;
         case "cherry_leaves" -> SoundType.CHERRY_LEAVES;
         case "cherry_wood_hanging_sing" -> SoundType.CHERRY_WOOD_HANGING_SIGN;
         case "chiseled_bookshelf" -> SoundType.CHISELED_BOOKSHELF;
         case "suspicious_sand" -> SoundType.SUSPICIOUS_SAND;
         case "suspicious_gravel" -> SoundType.SUSPICIOUS_GRAVEL;
         case "decorated_pot" -> SoundType.DECORATED_POT;
         case "decorated_pot_cracked" -> SoundType.DECORATED_POT_CRACKED;
         default -> SoundType.EMPTY;
      };
   }

   private static PushReaction getPushReaction(@Nonnull String name) {
      return switch (name) {
         case "destroy" -> PushReaction.POPPED;
         case "block" -> PushReaction.IMMOVEABLE;
         case "ignore" -> PushReaction.IGNORE_ENTITY;
         case "push_only" -> PushReaction.PUSH;
         default -> PushReaction.PUSH_PULL;
      };
   }

   public static Rarity getRrarity(@Nonnull String rarity) {
      return switch (rarity.toLowerCase()) {
         case "uncommon" -> Rarity.UNCOMMON;
         case "rare" -> Rarity.RARE;
         case "epic" -> Rarity.EPIC;
         default -> Rarity.COMMON;
      };
   }

}
