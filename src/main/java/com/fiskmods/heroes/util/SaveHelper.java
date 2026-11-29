package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.data.ClassType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.Utf8String;
import net.minecraft.world.item.ItemStack;

/**
 * Serialização genérica dos valores das DataVars (NBT e bytes de rede).
 * Port: NBTBase → {@link Tag}; ItemStack agora precisa de {@link HolderLookup.Provider} no NBT
 * e de {@link RegistryFriendlyByteBuf} na rede.
 */
public class SaveHelper {
   private static final int MAX_STRING = 32767;
   private static final Map<Class<? extends SaveHelper.ISerializableObject>, SaveHelper.ISaveAdapter> ADAPTERS = new HashMap<>();

   public static List<Tag> getTags(ListTag nbttaglist) {
      return nbttaglist; // ListTag já é uma List<Tag> na 1.21 (antes era preciso reflexão)
   }

   @SuppressWarnings("unchecked")
   public static <T extends Tag> T merge(T source, T merging) {
      if (source != null && source != merging && (!(source instanceof CompoundTag) || !((CompoundTag)source).isEmpty())) {
         if (source instanceof CompoundTag && merging instanceof CompoundTag) {
            CompoundTag compound = (CompoundTag)merging;
            CompoundTag merged = (CompoundTag)source.copy();

            for (String key : compound.getAllKeys()) {
               merged.put(key, merge(((CompoundTag)source).get(key), compound.get(key)));
            }

            return (T)merged;
         } else {
            return (T)merging.copy();
         }
      } else {
         return merging;
      }
   }

   public static Tag writeToNBT(Object obj) {
      return writeToNBT(obj, null);
   }

   public static Tag writeToNBT(Object obj, HolderLookup.Provider provider) {
      if (obj instanceof SaveHelper.ISerializableObject) {
         return ((SaveHelper.ISerializableObject<?>)obj).writeToNBT();
      } else if (obj instanceof Byte) {
         return ByteTag.valueOf((Byte)obj);
      } else if (obj instanceof Short) {
         return ShortTag.valueOf((Short)obj);
      } else if (obj instanceof Integer) {
         return IntTag.valueOf((Integer)obj);
      } else if (obj instanceof Long) {
         return LongTag.valueOf((Long)obj);
      } else if (obj instanceof Float) {
         return FloatTag.valueOf((Float)obj);
      } else if (obj instanceof Double) {
         return DoubleTag.valueOf((Double)obj);
      } else if (obj instanceof Boolean) {
         return ByteTag.valueOf((byte)((Boolean)obj ? 1 : 0));
      } else if (obj instanceof String s) {
         return StringTag.valueOf(s);
      } else if (obj instanceof Enum) {
         return ShortTag.valueOf((short)((Enum<?>)obj).ordinal());
      } else if (obj instanceof List) {
         ListTag nbttaglist = new ListTag();

         for (Object element : (List<?>)obj) {
            Tag tag = writeToNBT(element, provider);
            if (tag != null) {
               nbttaglist.add(tag);
            }
         }

         return nbttaglist;
      } else if (obj instanceof ItemStack stack) {
         // 1.21: salvar ItemStack exige os registros; sem provider (ou vazio) não há o que gravar
         return provider == null || stack.isEmpty() ? null : stack.save(provider);
      }

      return null;
   }

   public static <T> T readFromNBT(Tag tag, Class<T> type) {
      return readFromNBT(tag, new ClassType<>(type), null);
   }

   public static <T> T readFromNBT(Tag tag, ClassType<T> typeClass) {
      return readFromNBT(tag, typeClass, null);
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public static <T> T readFromNBT(Tag tag, ClassType<T> typeClass, HolderLookup.Provider provider) {
      if (SaveHelper.ISerializableObject.class.isAssignableFrom(typeClass.getType())) {
         return (T)(ADAPTERS.containsKey(typeClass.getType()) ? ADAPTERS.get(typeClass.getType()).readFromNBT(tag) : null);
      } else if (!(tag instanceof NumericTag) && !(tag instanceof StringTag)) {
         if (typeClass.getType() == List.class && tag instanceof ListTag) {
            List list = new ArrayList();

            for (Tag tag2 : getTags((ListTag)tag)) {
               Object entry = readFromNBT(tag2, typeClass.getParamSafe(), provider);
               if (entry != null) {
                  list.add(entry);
               }
            }

            return (T)list;
         } else {
            if (tag instanceof CompoundTag nbt && typeClass.getType() == ItemStack.class) {
               return provider == null ? null : (T)ItemStack.parseOptional(provider, nbt);
            }

            return null;
         }
      } else {
         return tag instanceof NumericTag && typeClass.getType().isEnum()
            ? FiskServerUtils.get(typeClass.getType().getEnumConstants(), ((NumericTag)tag).getAsInt())
            : getTagValue(tag, typeClass.getType());
      }
   }

   @SuppressWarnings("unchecked")
   public static <T> T getTagValue(Tag tag) {
      if (tag instanceof NumericTag nbt) {
         if (tag instanceof ByteTag) {
            return (T)(Byte)nbt.getAsByte();
         }

         if (tag instanceof ShortTag) {
            return (T)(Short)nbt.getAsShort();
         }

         if (tag instanceof IntTag) {
            return (T)(Integer)nbt.getAsInt();
         }

         if (tag instanceof LongTag) {
            return (T)(Long)nbt.getAsLong();
         }

         if (tag instanceof FloatTag) {
            return (T)(Float)nbt.getAsFloat();
         }

         if (tag instanceof DoubleTag) {
            return (T)(Double)nbt.getAsDouble();
         }
      } else if (tag instanceof StringTag) {
         return (T)tag.getAsString();
      }

      return null;
   }

   @SuppressWarnings("unchecked")
   public static <T> T getTagValue(Tag tag, Class<T> c) {
      if (tag instanceof NumericTag nbt) {
         if (c == Byte.class) {
            return (T)(Byte)nbt.getAsByte();
         }

         if (c == Short.class) {
            return (T)(Short)nbt.getAsShort();
         }

         if (c == Integer.class) {
            return (T)(Integer)nbt.getAsInt();
         }

         if (c == Long.class) {
            return (T)(Long)nbt.getAsLong();
         }

         if (c == Float.class) {
            return (T)(Float)nbt.getAsFloat();
         }

         if (c == Double.class) {
            return (T)(Double)nbt.getAsDouble();
         }

         if (c == Boolean.class) {
            return (T)(Boolean)(nbt.getAsByte() != 0);
         }
      } else if (c == String.class && tag instanceof StringTag) {
         return (T)tag.getAsString();
      }

      return null;
   }

   /**
    * Reescrito à mão a partir do bytecode (o Vineflower não decompilou este método).
    * Tipos primitivos vão direto; os demais levam um boolean "não nulo" antes do valor.
    */
   public static void toBytes(ByteBuf buf, Object obj) {
      if (obj instanceof Byte b) {
         buf.writeByte(b);
      } else if (obj instanceof Short s) {
         buf.writeShort(s);
      } else if (obj instanceof Integer i) {
         buf.writeInt(i);
      } else if (obj instanceof Long l) {
         buf.writeLong(l);
      } else if (obj instanceof Float f) {
         buf.writeFloat(f);
      } else if (obj instanceof Double d) {
         buf.writeDouble(d);
      } else if (obj instanceof Boolean b) {
         buf.writeBoolean(b);
      } else {
         buf.writeBoolean(obj != null);
         if (obj instanceof SaveHelper.ISerializableObject) {
            ((SaveHelper.ISerializableObject<?>)obj).toBytes(buf);
         } else if (obj instanceof String s) {
            Utf8String.write(buf, s, MAX_STRING);
         } else if (obj instanceof Enum<?> e) {
            if (e.getClass().getEnumConstants().length < 256) {
               buf.writeByte(e.ordinal());
            } else {
               buf.writeShort(e.ordinal());
            }
         } else if (obj instanceof List<?> list) {
            buf.writeInt(list.size());

            for (Object element : list) {
               toBytes(buf, element);
            }
         } else if (obj instanceof ItemStack stack) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(registryBuf(buf), stack);
         }
      }
   }

   public static <T> T fromBytes(ByteBuf buf, Class<T> type) {
      return fromBytes(buf, new ClassType<>(type));
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public static <T> T fromBytes(ByteBuf buf, ClassType<T> typeClass) {
      if (typeClass.getType() == Byte.class) {
         return (T)(Byte)buf.readByte();
      } else if (typeClass.getType() == Short.class) {
         return (T)(Short)buf.readShort();
      } else if (typeClass.getType() == Integer.class) {
         return (T)(Integer)buf.readInt();
      } else if (typeClass.getType() == Long.class) {
         return (T)(Long)buf.readLong();
      } else if (typeClass.getType() == Float.class) {
         return (T)(Float)buf.readFloat();
      } else if (typeClass.getType() == Double.class) {
         return (T)(Double)buf.readDouble();
      } else if (typeClass.getType() == Boolean.class) {
         return (T)(Boolean)buf.readBoolean();
      } else {
         if (buf.readBoolean()) {
            if (SaveHelper.ISerializableObject.class.isAssignableFrom(typeClass.getType())) {
               if (ADAPTERS.containsKey(typeClass.getType())) {
                  return (T)ADAPTERS.get(typeClass.getType()).fromBytes(buf);
               }
            } else {
               if (typeClass.getType() == String.class) {
                  return (T)Utf8String.read(buf, MAX_STRING);
               }

               if (typeClass.getType().isEnum()) {
                  T[] enums = typeClass.getType().getEnumConstants();
                  return FiskServerUtils.get(enums, enums.length < 256 ? buf.readByte() & 255 : buf.readShort());
               }

               if (typeClass.getType() == List.class) {
                  List list = new ArrayList();
                  int size = buf.readInt();

                  for (int i = 0; i < size; i++) {
                     Object entry = fromBytes(buf, typeClass.getParamSafe());
                     if (entry != null) {
                        list.add(entry);
                     }
                  }

                  return (T)list;
               }

               if (typeClass.getType() == ItemStack.class) {
                  return (T)ItemStack.OPTIONAL_STREAM_CODEC.decode(registryBuf(buf));
               }
            }
         }

         return null;
      }
   }

   private static RegistryFriendlyByteBuf registryBuf(ByteBuf buf) {
      if (buf instanceof RegistryFriendlyByteBuf rbuf) {
         return rbuf;
      }
      throw new IllegalArgumentException("ItemStack na rede exige um RegistryFriendlyByteBuf");
   }

   public static <T> List<T> readNBTList(CompoundTag compound, String name, Function<String, T> getter) {
      List<T> list = null;
      if (compound.contains(name, Tag.TAG_LIST)) {
         ListTag tagList = compound.getList(name, Tag.TAG_STRING);
         list = new ArrayList<>();

         for (int i = 0; i < tagList.size(); i++) {
            T entry = getter.apply(tagList.getString(i));
            if (entry != null) {
               list.add(entry);
            }
         }
      }

      return list;
   }

   public static CompoundTag fromJson(String s) {
      try {
         return TagParser.parseTag(s);
      } catch (CommandSyntaxException e) {
         e.printStackTrace();
      }

      return new CompoundTag();
   }

   public static ListTag listFromJson(String s) {
      CompoundTag nbt = fromJson("{l:" + s + "}");
      Tag tag = nbt.get("l");
      return tag instanceof ListTag ? (ListTag)tag : new ListTag();
   }

   public static <T extends SaveHelper.ISerializableObject<T>> void registerAdapter(Class<? extends T> c, SaveHelper.ISaveAdapter<T> adapter) {
      ADAPTERS.put(c, adapter);
   }

   public interface ISaveAdapter<T extends SaveHelper.ISerializableObject<T>> {
      T readFromNBT(Tag var1);

      T fromBytes(ByteBuf var1);

      static <T> Function<Tag, T> asCompound(Function<CompoundTag, T> func) {
         return t -> t instanceof CompoundTag ? func.apply((CompoundTag)t) : null;
      }

      static <T> Function<Tag, T> asString(Function<String, T> func) {
         return t -> t instanceof StringTag ? func.apply(t.getAsString()) : null;
      }

      static <T> Function<Tag, T> asLong(Function<Long, T> func) {
         return t -> t instanceof NumericTag ? func.apply(((NumericTag)t).getAsLong()) : null;
      }

      static <T> Function<ByteBuf, T> byteString(Function<String, T> func) {
         return t -> func.apply(Utf8String.read(t, MAX_STRING));
      }

      static <T extends SaveHelper.ISerializableObject<T>> SaveHelper.ISaveAdapter<T> create(
         final Function<Tag, T> nbtFunc, final Function<ByteBuf, T> byteFunc
      ) {
         return new SaveHelper.ISaveAdapter<T>() {
            @Override
            public T readFromNBT(Tag tag) {
               return nbtFunc.apply(tag);
            }

            @Override
            public T fromBytes(ByteBuf buf) {
               return byteFunc.apply(buf);
            }
         };
      }
   }

   public interface ISerializableObject<T extends SaveHelper.ISerializableObject<T>> {
      Tag writeToNBT();

      void toBytes(ByteBuf var1);
   }
}
