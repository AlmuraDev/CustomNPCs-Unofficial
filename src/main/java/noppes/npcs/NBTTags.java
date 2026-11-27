package noppes.npcs;

import java.util.*;
import java.util.List;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.item.IItemStack;
import noppes.npcs.api.wrapper.ItemStackWrapper;
import noppes.npcs.containers.inventories.NpcMiscInventory;
import noppes.npcs.controllers.scripts.IScriptHandler;
import noppes.npcs.controllers.scripts.ScriptContainer;
import noppes.npcs.util.Util;

public class NBTTags {
   /** 1.20 ListTag.getElementType(): 26.3 lists can mix types; the first element's type (0 when empty). */
   public static int listType(ListTag list) {
      return list == null || list.isEmpty() ? 0 : list.get(0).getId();
   }

   /** 1.20 CompoundTag.getTagType(key): 0 when absent. */
   public static int tagType(CompoundTag compound, String key) {
      net.minecraft.nbt.Tag tag = compound == null ? null : compound.get(key);
      return tag == null ? 0 : tag.getId();
   }

   /** 1.20's CompoundTag.contains(key, type): 26.3 only checks the key. Type 99 is any number. */
   public static boolean has(CompoundTag compound, String key, int type) {
      if (compound == null) { return false; }
      net.minecraft.nbt.Tag tag = compound.get(key);
      if (tag == null) { return false; }
      int id = tag.getId();
      return id == type || type == 99 && id >= 1 && id <= 6;
   }


   public static void getItemStackList(ListTag tagList, NpcMiscInventory inv) {
      inv.clearContent();
      for(int i = 0; i < tagList.size() && i < inv.getContainerSize(); ++i) {
         CompoundTag nbtStack = tagList.getCompoundOrEmpty(i);
         int slotId;
         if (NBTTags.has(nbtStack, "Slot", 3)) { slotId = nbtStack.getIntOr("Slot", 0); }
         else if (NBTTags.has(nbtStack, "Slot", 1)) { slotId = nbtStack.getByteOr("Slot", (byte) 0) & 0xFF; }
         else { continue; }
         if (slotId >= 0 && slotId < inv.getContainerSize()) { inv.setItem(slotId, noppes.npcs.util.Compat.loadStack(nbtStack)); }
      }
   }

   public static HashMap<Integer, IItemStack> getIItemStackMap(ListTag tagList) {
      HashMap<Integer, IItemStack> map = new HashMap<>();
      NpcAPI api = NpcAPI.Instance();
      for(int i = 0; i < tagList.size(); ++i) {
         CompoundTag nbtStack = tagList.getCompoundOrEmpty(i);
         int slotId;
         if (NBTTags.has(nbtStack, "Slot", 3)) { slotId = nbtStack.getIntOr("Slot", 0); }
         else if (NBTTags.has(nbtStack, "Slot", 1)) { slotId = nbtStack.getByteOr("Slot", (byte) 0) & 0xFF; }
         else { continue; }
         IItemStack iStack = api != null ? api.getIItemStack(noppes.npcs.util.Compat.loadStack(nbtStack)) : ItemStackWrapper.AIR;
         map.put(slotId, iStack);
      }
      return map;
   }

   /** Recipe slots as stack options (26.3 Ingredients can't hold counts or data, which carpentry recipes match on). */
   public static NonNullList<ItemStack[]> getIngredientList(ListTag tagList) {
      int size = 0;
      for (int i = 0; i < tagList.size(); ++i) { size = Math.max(size, (tagList.getCompoundOrEmpty(i).getByteOr("Slot", (byte) 0) & 0xFF) + 1); }
      NonNullList<ItemStack[]> list = NonNullList.withSize(size, new ItemStack[0]);
      for (int i = 0; i < tagList.size(); ++i) {
         CompoundTag compound = tagList.getCompoundOrEmpty(i);
         ItemStack[] stacks;
         Tag tag = compound.get("Ingredients");
         if (tag instanceof ListTag ingredientsNBT && noppes.npcs.NBTTags.listType(ingredientsNBT) == (byte) 10) {
            List<ItemStack> ings = new ArrayList<>();
            for (int j = 0; j < ingredientsNBT.size(); j++) {
               ItemStack stack = noppes.npcs.util.Compat.loadStack(ingredientsNBT.getCompoundOrEmpty(j));
               if (!stack.isEmpty()) { ings.add(stack); }
            }
            stacks = ings.toArray(new ItemStack[0]);
         }
         else {
            ItemStack stack = noppes.npcs.util.Compat.loadStack(compound);
            stacks = stack.isEmpty() ? new ItemStack[0] : new ItemStack[] { stack };
         }
         list.set(compound.getByteOr("Slot", (byte) 0) & 0xFF, stacks);
      }
      return list;
   }

   public static ArrayList<int[]> getIntegerArraySet(ListTag tagList) {
      ArrayList<int[]> set = new ArrayList<>();
      for(int i = 0; i < tagList.size(); ++i) { set.add(tagList.getCompoundOrEmpty(i).getIntArray("Array").orElse(new int[0])); }
      return set;
   }

   public static HashMap<Integer, Boolean> getBooleanList(ListTag tagList) {
      HashMap<Integer, Boolean> list = new HashMap<>();
      for(int i = 0; i < tagList.size(); ++i) {
         CompoundTag compound = tagList.getCompoundOrEmpty(i);
         list.put(compound.getIntOr("Slot", 0), compound.getBooleanOr("Boolean", false));
      }
      return list;
   }

   public static HashMap<Integer, Integer> getIntegerIntegerMap(ListTag tagList) {
      HashMap<Integer, Integer> list = new HashMap<>();
      for(int i = 0; i < tagList.size(); ++i) {
         CompoundTag compound = tagList.getCompoundOrEmpty(i);
         list.put(compound.getIntOr("Slot", 0), compound.getIntOr("Integer", 0));
      }
      return list;
   }

   public static HashMap<Integer, Long> getIntegerLongMap(ListTag tagList) {
      HashMap<Integer, Long> list = new HashMap<>();
      for(int i = 0; i < tagList.size(); ++i) {
         CompoundTag compound = tagList.getCompoundOrEmpty(i);
         list.put(compound.getIntOr("Slot", 0), compound.getLongOr("Long", 0L));
      }
      return list;
   }

   public static HashSet<Integer> getIntegerSet(ListTag tagList) {
      HashSet<Integer> list = new HashSet<>();
      for(int i = 0; i < tagList.size(); ++i) { list.add(tagList.getCompoundOrEmpty(i).getIntOr("Integer", 0)); }
      return list;
   }

   public static List<Integer> getIntegerList(ListTag tagList) {
      List<Integer> list = new ArrayList<>();
      for(int i = 0; i < tagList.size(); ++i) { list.add(tagList.getCompoundOrEmpty(i).getIntOr("Integer", 0)); }
      return list;
   }

   public static HashMap<Integer, String> getIntegerStringMap(ListTag tagList) {
      HashMap<Integer, String> list = new HashMap<>();
      for(int i = 0; i < tagList.size(); ++i) {
         CompoundTag compound = tagList.getCompoundOrEmpty(i);
         list.put(compound.getIntOr("Slot", 0), compound.getStringOr("Value", ""));
      }
      return list;
   }

   public static HashMap<String, Integer> getStringIntegerMap(ListTag tagList) {
      HashMap<String, Integer> list = new HashMap<>();
      for(int i = 0; i < tagList.size(); ++i) {
         CompoundTag compound = tagList.getCompoundOrEmpty(i);
         list.put(compound.getStringOr("Slot", ""), compound.getIntOr("Value", 0));
      }
      return list;
   }

   public static List<String> getStringList(ListTag tagList) {
      List<String> list = new ArrayList<>();
      for(int i = 0; i < tagList.size(); ++i) { list.add(tagList.getCompoundOrEmpty(i).getStringOr("Line", "")); }
      return list;
   }

   public static List<Identifier> getResourceLocationList(ListTag tagList) {
      List<Identifier> list = new ArrayList<>();
      for(int i = 0; i < tagList.size(); ++i) {
         CompoundTag compound = tagList.getCompoundOrEmpty(i);
         Identifier line = Identifier.tryParse(compound.getStringOr("Line", ""));
         list.add(line);
      }
      return list;
   }

   public static ListTag nbtIntegerArraySet(List<int[]> set) {
      ListTag nbtList = new ListTag();
      if (set != null) {
         for (int[] arr : set) {
            CompoundTag compound = new CompoundTag();
            compound.putIntArray("Array", arr);
            nbtList.add(compound);
         }
      }
      return nbtList;
   }

   public static ListTag nbtItemStackList(NonNullList<ItemStack> inventory) {
      ListTag nbtList = new ListTag();
      for(int slot = 0; slot < inventory.size(); ++slot) {
         ItemStack item = inventory.get(slot);
         if (!item.isEmpty()) {
            CompoundTag compound = new CompoundTag();
            compound.putByte("Slot", (byte)slot);
            noppes.npcs.util.Compat.saveStack(item);
            nbtList.add(compound);
         }
      }
      return nbtList;
   }

   public static ListTag nbtIItemStackMap(Map<Integer, IItemStack> inventory) {
      ListTag nbtList = new ListTag();
      if (inventory != null) {
         for (Map.Entry<Integer, IItemStack> entry : inventory.entrySet()) {
            if (!NoppesUtilServer.isItemStackNull(entry.getValue().getMCItemStack())) {
               CompoundTag compound = new CompoundTag();
               compound.putByte("Slot", entry.getKey().byteValue());
               noppes.npcs.util.Compat.saveStack(entry.getValue().getMCItemStack());
               nbtList.add(compound);
            }
         }
      }
      return nbtList;
   }

   public static ListTag nbtIngredientList(List<ItemStack[]> inventory) {
      ListTag nbtList = new ListTag();
      if (inventory != null) {
         for (int slot = 0; slot < inventory.size(); ++slot) {
            CompoundTag compound = new CompoundTag();
            compound.putByte("Slot", (byte) slot);
            ListTag ingredients = new ListTag();
            ItemStack[] stacks = inventory.get(slot);
            if (stacks != null) { for (ItemStack ing : stacks) { ingredients.add(noppes.npcs.util.Compat.saveStack(ing)); } }
            compound.put("Ingredients", ingredients);
            nbtList.add(compound);
         }
      }
      return nbtList;
   }

   public static ListTag nbtIntegerIntegerMap(Map<Integer, Integer> lines) {
      ListTag nbtList = new ListTag();
      if (lines != null) {
         for (int slot : lines.keySet()) {
            CompoundTag compound = new CompoundTag();
            compound.putInt("Slot", slot);
            compound.putInt("Integer", lines.get(slot));
            nbtList.add(compound);
         }
      }
      return nbtList;
   }

   public static ListTag nbtIntegerLongMap(HashMap<Integer, Long> lines) {
      ListTag nbtList = new ListTag();
      if (lines != null) {
         for (int slot : lines.keySet()) {
            CompoundTag compound = new CompoundTag();
            compound.putInt("Slot", slot);
            compound.putLong("Long", lines.get(slot));
            nbtList.add(compound);
         }
      }
      return nbtList;
   }

   public static ListTag nbtIntegerCollection(Collection<Integer> set) {
      ListTag nbtList = new ListTag();
      if (set != null) {
         for (int slot : set) {
            CompoundTag compound = new CompoundTag();
            compound.putInt("Integer", slot);
            nbtList.add(compound);
         }
      }
      return nbtList;
   }

   public static Tag nbtIntegerStringMap(Map<Integer, String> map) {
      ListTag nbtList = new ListTag();
      if (map != null) {
         for (int slot : map.keySet()) {
            CompoundTag compound = new CompoundTag();
            compound.putInt("Slot", slot);
            compound.putString("Value", map.get(slot));
            nbtList.add(compound);
         }
      }
      return nbtList;
   }

   @SuppressWarnings("unused")
   public static IntArrayTag nbtIntegerList(List<Integer> list) {
      int[] data = new int[0];
      if (list != null) {
         data = new int[list.size()];
         int i = 0;
         for (int s : list) { data[i++] = s; }
      }
      return new IntArrayTag(data);
   }

   public static ListTag nbtStringList(List<String> list) {
      ListTag nbtList = new ListTag();
      if (list != null) {
         for (String s : list) {
            CompoundTag compound = new CompoundTag();
            compound.putString("Line", s);
            nbtList.add(compound);
         }
      }
      return nbtList;
   }

   public static ListTag nbtResourceLocationList(List<Identifier> list) {
      ListTag nbtList = new ListTag();
      for (Identifier s : list) {
         CompoundTag compound = new CompoundTag();
         compound.putString("Line", s.toString());
         nbtList.add(compound);
      }
      return nbtList;
   }

   public static ListTag nbtDoubleList(double... doubles) {
      ListTag nbtList = new ListTag();
      if ( doubles != null) {
         for (double d1 : doubles) { nbtList.add(DoubleTag.valueOf(d1)); }
      }
      return nbtList;
   }

   public static CompoundTag nbtMerge(CompoundTag data, CompoundTag merge) {
      CompoundTag compound = data.copy();
      for (String name : merge.keySet()) {
         Tag tag = merge.get(name);
         if (tag != null) {
            if ( tag.getId() == 10) { tag = nbtMerge(compound.getCompoundOrEmpty(name), (CompoundTag) tag); }
            compound.put(name, tag);
         }
      }
      return compound;
   }

   public static List<ScriptContainer> getScript(ListTag list, IScriptHandler handler) {
      List<ScriptContainer> scripts = new ArrayList<>();
      for(int i = 0; i < list.size(); ++i) {
         CompoundTag compound = list.getCompoundOrEmpty(i);
         ScriptContainer script = new ScriptContainer(handler);
         script.load(compound);
         scripts.add(script);
      }
      return scripts;
   }

   public static ListTag nbtScript(List<ScriptContainer> scripts) {
      ListTag nbtList = new ListTag();
      for (ScriptContainer script : scripts) {
         CompoundTag compound = new CompoundTag();
         script.save(compound);
         nbtList.add(compound);
      }
      return nbtList;
   }

   public static TreeMap<Long, String> getLongStringMap(ListTag tagList) {
      TreeMap<Long, String> map = new TreeMap<>();
      for(int i = 0; i < tagList.size(); ++i) {
         CompoundTag compound = tagList.getCompoundOrEmpty(i);
         long time = compound.getLongOr("Long", 0L);
         if (NBTTags.has(compound, "String", 8)) {
            if (!compound.getStringOr("String", "").isEmpty()) { map.put(time, compound.getStringOr("String", "")); }
         } // OLD
         else {
            Tag tag = compound.get("String");
            if (tag instanceof ListTag list && noppes.npcs.NBTTags.listType(list) == 8) {
               StringBuilder totalStr = new StringBuilder();
               for (int j = 0; j < list.size(); j++) { totalStr.append(list.getStringOr(j, "")); }
               if (!totalStr.isEmpty()) { map.put(time, totalStr.toString()); }
            }
         } // NEW
      }
      return map;
   }

   public static ListTag nbtLongStringMap(Map<Long, String> map) {
      ListTag nbtList = new ListTag();
      if (map != null) {
         for (long slot : map.keySet()) {
            CompoundTag nbt = new CompoundTag();
            nbt.putLong("Long", slot);
            List<String> content = Util.splitString(map.get(slot));
            if (content.size() < 2) { nbt.putString("String", map.get(slot)); } // OLD
            else {
               ListTag list = new ListTag();
               for (String line : content) { list.add(StringTag.valueOf(line)); }
               nbt.put("String", list);
            } // NEW
            nbtList.add(nbt);
         }
      }
      return nbtList;
   }

   // New from Unofficial (BetaZavr)
   public static boolean compareNBT(CompoundTag compound1, CompoundTag compound2) {
      if (compound1.keySet().size() != compound2.keySet().size()) { return false; }
      for (String key : compound1.keySet()) {
         Tag tag1 = compound1.get(key);
         Tag tag2 = compound2.get(key);
         if (tag1 == null || tag2 == null || notCompareNBTBase(tag1, tag2)) { return false; }
      }
      return true;
   }

   private static boolean notCompareNBTBase(Tag tag1, Tag tag2) {
      if (tag1.getId() != tag2.getId()) { return true; }
      return switch (tag1.getId()) {
         case 1 -> // TAG_BYTE
                 ((ByteTag) tag1).byteValue() != ((ByteTag) tag2).byteValue();
         case 2 -> // TAG_SHORT
                 ((ShortTag) tag1).shortValue() != ((ShortTag) tag2).shortValue();
         case 3 -> // TAG_INT
                 ((IntTag) tag1).intValue() != ((IntTag) tag2).intValue();
         case 4 -> // TAG_LONG
                 ((LongTag) tag1).longValue() != ((LongTag) tag2).longValue();
         case 5 -> // TAG_FLOAT
                 Float.floatToIntBits(((FloatTag) tag1).floatValue()) != Float.floatToIntBits(((FloatTag) tag2).floatValue());
         case 6 -> // TAG_DOUBLE
                 Double.doubleToLongBits(((DoubleTag) tag1).doubleValue()) != Double.doubleToLongBits(((DoubleTag) tag2).doubleValue());
         case 7 -> // TAG_BYTE_ARRAY
                 !Arrays.equals(((ByteArrayTag) tag1).getAsByteArray(), ((ByteArrayTag) tag2).getAsByteArray());
         case 8 -> // TAG_STRING
                 !tag1.toString().equals(tag2.toString());
         case 9 -> // TAG_LIST
                 notCompareNBTLists((ListTag) tag1, (ListTag) tag2);
         case 10 -> // TAG_COMPOUND
                 !compareNBT((CompoundTag) tag1, (CompoundTag) tag2);
         case 11 -> // TAG_INT_ARRAY
                 !Arrays.equals(((IntArrayTag) tag1).getAsIntArray(), ((IntArrayTag) tag2).getAsIntArray());
         case 12 -> // TAG_LONG_ARRAY
                 !Arrays.equals(((LongArrayTag) tag1).getAsLongArray(), ((LongArrayTag) tag2).getAsLongArray());
         default -> true;
      };
   }

   private static boolean notCompareNBTLists(ListTag list1, ListTag list2) {
      if (list1.size() != list2.size()) { return true; }
      for (int i = 0; i < list1.size(); i++) {
         if (notCompareNBTBase(list1.get(i), list2.get(i))) { return true; }
      }
      return false;
   }

}
