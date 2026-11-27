package noppes.npcs.api.wrapper;

import noppes.npcs.NBTTags;

import java.util.Objects;

import net.minecraft.nbt.*;
import noppes.npcs.api.CustomNPCsException;
import noppes.npcs.api.INbt;
import noppes.npcs.util.NBTJsonUtil;

public class NBTWrapper implements INbt {

   private final CompoundTag compound;
   /** Runs after every change: item stacks write their copy of the tag back (26.3 stack data is immutable). */
   private final Runnable onChange;

   public NBTWrapper(CompoundTag compoundIn) { this(compoundIn, null); }

   public NBTWrapper(CompoundTag compoundIn, Runnable onChangeIn) {
      compound = compoundIn;
      onChange = onChangeIn;
   }

   private void changed() { if (onChange != null) { onChange.run(); } }

   @Override
   public void remove(String key) {
      compound.remove(key);
      changed();
   }

   @Override
   public boolean has(String key) {
      return compound.contains(key);
   }

   @Override
   public boolean has(String key, int type) {
      return NBTTags.has(compound, key, type);
   }

   @Override
   public boolean getBoolean(String key) {
      return compound.getBooleanOr(key, false);
   }

   @Override
   public void setBoolean(String key, boolean value) {
      compound.putBoolean(key, value);
      changed();
   }

   @Override
   public short getShort(String key) {
      return compound.getShortOr(key, (short) 0);
   }

   @Override
   public void setShort(String key, short value) {
      compound.putShort(key, value);
      changed();
   }

   @Override
   public int getInteger(String key) {
      return compound.getIntOr(key, 0);
   }

   @Override
   public void setInteger(String key, int value) {
      compound.putInt(key, value);
      changed();
   }

   @Override
   public byte getByte(String key) {
      return compound.getByteOr(key, (byte) 0);
   }

   @Override
   public void setByte(String key, byte value) {
      compound.putByte(key, value);
      changed();
   }

   @Override
   public long getLong(String key) {
      return compound.getLongOr(key, 0L);
   }

   @Override
   public void setLong(String key, long value) {
      compound.putLong(key, value);
      changed();
   }

   @Override
   public double getDouble(String key) {
      return compound.getDoubleOr(key, 0.0D);
   }

   @Override
   public void setDouble(String key, double value) {
      compound.putDouble(key, value);
      changed();
   }

   @Override
   public float getFloat(String key) {
      return compound.getFloatOr(key, 0.0F);
   }

   @Override
   public void setFloat(String key, float value) {
      compound.putFloat(key, value);
      changed();
   }

   @Override
   public String getString(String key) {
      return compound.getStringOr(key, "");
   }

   @Override
   public void setString(String key, String value) {
      compound.putString(key, value);
      changed();
   }

   @Override
   public byte[] getByteArray(String key) {
      return compound.getByteArray(key).orElse(new byte[0]);
   }

   @Override
   public void setByteArray(String key, byte[] value) {
      compound.putByteArray(key, value);
      changed();
   }

   @Override
   public int[] getIntegerArray(String key) {
      return compound.getIntArray(key).orElse(new int[0]);
   }

   @Override
   public void setIntegerArray(String key, int[] value) {
      compound.putIntArray(key, value);
      changed();
   }

   @Override
   public Object[] getList(String key, int type) {
      ListTag list = compound.getListOrEmpty(key);
      Object[] nbts = new Object[list.size()];
      for(int i = 0; i < list.size(); ++i) {
         switch (NBTTags.listType(list)) {
            case 0: {
               nbts[i] = 0;
               break;
            }
            case 1: {
               nbts[i] = ((ByteTag) list.get(i)).value();
               break;
            }
            case 2: {
               nbts[i] = ((ShortTag) list.get(i)).value();
               break;
            }
            case 3: {
               nbts[i] = list.getIntOr(i, 0);
               break;
            }
            case 4: {
               nbts[i] = ((LongTag) list.get(i)).value();
               break;
            }
            case 5: {
               nbts[i] = list.getFloatOr(i, 0.0F);
               break;
            }
            case 6: {
               nbts[i] = list.getDoubleOr(i, 0.0D);
               break;
            }
            case 7: {
               nbts[i] = ((ByteArrayTag) list.get(i)).getAsByteArray();
               break;
            }
            case 8: {
               nbts[i] = list.getStringOr(i, "");
               break;
            }
            case 10: {
               nbts[i] = new NBTWrapper(list.getCompoundOrEmpty(i), onChange);
               break;
            }
            case 11: {
               nbts[i] = list.getIntArray(i).orElse(new int[0]);
               break;
            }
            case 12: {
               nbts[i] = ((LongArrayTag) list.get(i)).getAsLongArray();
               break;
            }
            case 99: {
               nbts[i] = ((NumericTag) list.get(i)).box();
               break;
            }
            default: { break; }
         }
      }
      return nbts;
   }

   @Override
   public int getListType(String key) {
      Tag b = compound.get(key);
      if (b == null) {
         return 0;
      } else if (b.getId() != 9) {
         throw new CustomNPCsException("NBT tag " + key + " isn't a list");
      } else {
         return NBTTags.listType((ListTag) b);
      }
   }

   @Override
   public void setList(String key, Object[] values) {
      ListTag list = new ListTag();
      int type = -1;
      for (int i = 0; i < values.length; i++) {
         Tag tag = getListTag(values[i], type);
         if (tag == null) {
            throw new CustomNPCsException("Value[" + i + "] \"" + values[i] + "\" - cannot be converted to a tag or does not match the storage type of the ListTag!");
         }
         if (type < 0) { type = tag.getId(); }
         list.add(tag);
      }
      compound.put(key, list);
      changed();
   }

   private Tag getListTag(Object value, int type) {
      if (value instanceof Tag) {
         if (type < 0 || ((Tag) value).getId() == type) { return (Tag) value; }
      } else if (value instanceof Boolean) {
         if (type < 0 || type == 1) { return ByteTag.valueOf((Boolean) value); }
      } else if (value instanceof Byte) {
         if (type < 0 || type == 2) { return ByteTag.valueOf((Byte) value); }
      } else if (value instanceof Integer) {
         if (type < 0 || type == 3) { return IntTag.valueOf((Integer) value); }
      } else if (value instanceof Short) {
         if (type < 0 || type == 4) { return ShortTag.valueOf((Short) value); }
      } else if (value instanceof Float) {
         if (type < 0 || type == 5) { return FloatTag.valueOf((Float) value); }
      } else if (value instanceof Double) {
         if (type < 0 || type == 6) { return DoubleTag.valueOf((Double) value); }
      } else if (value instanceof Byte[]) {
         if (type < 0 || type == 7) {
            byte[] data;
            if (value instanceof Byte[]) {
               data = new byte[((Byte[]) value).length];
               for (int i = 0; i < data.length; i++) { data[i] = ((Byte[]) value)[i]; }
            } else { data = (byte[]) value; }
            return new ByteArrayTag(data);
         }
      } else if (value instanceof String) {
         if (type < 0 || type == 8) { return StringTag.valueOf((String) value); }
      } else if (value instanceof INbt) {
         if (type < 0 || type == 10) { return ((INbt) value).getMCNBT(); }
      } else if (value instanceof int[] || value instanceof Integer[]) {
         if (type < 0 || type == 11) {
            int[] data;
            if (value instanceof Integer[]) {
               data = new int[((Integer[]) value).length];
               for (int i = 0; i < data.length; i++) { data[i] = ((Integer[]) value)[i]; }
            } else { data = (int[]) value; }
            return new IntArrayTag(data);
         }
      }
      else if (value instanceof long[] || value instanceof Long[]) {
         if (type < 0 || type == 12) {
            long[] data;
            if (value instanceof Long[]) {
               data = new long[((Long[]) value).length];
               for (int i = 0; i < data.length; i++) { data[i] = ((Long[]) value)[i]; }
            } else { data = (long[]) value; }
            return new LongArrayTag(data);
         }
      }
      return null;
   }

   @Override
   public void addToList(String keyList, Object value) {
      Tag list = compound.get(keyList);
      if (list == null) { compound.put(keyList, (list = new ListTag())); }
      else if (!(list instanceof ListTag)) { throw new CustomNPCsException("\"" + keyList + "\" - already exists and is not a \"" + keyList + "\" ListTag!"); }
      if (((ListTag) list).isEmpty()) {
         Tag tag = getListTag(value, -1);
         if (tag != null) { ((ListTag) list).add(tag); }
         changed();
         return;
      }
      Tag tag = getListTag(value, -1);
      if (tag == null) {
         throw new CustomNPCsException("Value \"" + value + "\" - cannot be converted to tag from \"" + keyList + "\" ListTag!");
      }
      if (tag.getId() != NBTTags.listType((ListTag) list)) {
         throw new CustomNPCsException("Value \"" + value + "\" - does not match storage type in \"" + keyList + "\"ListTag!");
      }
      ((ListTag) list).add(tag);
      changed();
   }

   @Override
   public INbt getCompound(String key) {
      return new NBTWrapper(compound.getCompoundOrEmpty(key), onChange);
   }

   @Override
   public void setCompound(String key, INbt value) {
      if (value == null) {
         throw new CustomNPCsException("Value cant be null");
      } else {
         compound.put(key, value.getMCNBT());
      }
      changed();
   }

   @Override
   public String[] getKeys() {
      return compound.keySet().toArray(new String[0]);
   }

   @Override
   public int getType(String key) {
      if (!compound.contains(key)) { return -1; }
      return Objects.requireNonNull(compound.get(key)).getId();
   }

   @Override
   public CompoundTag getMCNBT() {
      return compound;
   }

   @Override
   public String toJsonString() {
      return NBTJsonUtil.Convert(compound);
   }

   @Override
   public boolean isEqual(INbt nbt) {
      return nbt != null && compound.equals(nbt.getMCNBT());
   }

   @Override
   public void clear() {
      for (String name : new java.util.ArrayList<>(compound.keySet())) { compound.remove(name); }
      changed();
   }

   @Override
   public boolean isEmpty() {
      return compound.isEmpty();
   }

   @Override
   public void merge(INbt nbt) {
      compound.merge(nbt.getMCNBT());
      changed();
   }

   @Override
   public void mcSetTag(String key, Tag tag) {
      compound.put(key, tag);
      changed();
   }

   @Override
   public Tag mcGetTag(String key) {
      return compound.get(key);
   }

}
