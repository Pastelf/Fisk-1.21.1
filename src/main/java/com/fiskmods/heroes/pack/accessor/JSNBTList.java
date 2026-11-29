package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.nbt.ListTag;

@Accessor
public class JSNBTList {
   public static final JSNBTList EMPTY = new JSNBTList(new ListTag());
   protected final ListTag list;
   private String type;

   private JSNBTList(ListTag tagList) {
      this.list = tagList;
   }

   private String parseId(int id) {
      switch (id) {
         case 5:
            return "FLOAT";
         case 6:
            return "DOUBLE";
         case 7:
         case 9:
         default:
            return null;
         case 8:
            return "STRING";
         case 10:
            return "COMPOUND";
         case 11:
            return "INT_ARRAY";
      }
   }

   public static JSNBTList wrap(ListTag list) {
      return list != null ? new JSNBTList(list) : EMPTY;
   }

   @Accessor.Desc("Gets a String representation of the data type of the keys stored within this list, or \"EMPTY\" if it has none.")
   public String type() {
      if (this.type == null) {
         this.type = this.parseId(this.list.getId());
         if (this.type == null) {
            return "EMPTY";
         }
      }

      return this.type;
   }

   @Accessor.Desc("Gets the number of tags contained within this list.")
   public int tagCount() {
      return this.list.size();
   }

   @Accessor.ParamNames({"index"})
   @Accessor.ParamDescs({"The index of the list entry to check"})
   @Accessor.Desc("Gets the (JSNBT) value of the sub-tag at the specified index, or a new empty NBT list if no such tag exists at that index. Validates that the tag type of this list is JSNBT.")
   public JSNBT getCompoundTag(int index) {
      return JSNBT.wrap(this.list.getCompound(index));
   }

   @Accessor.ParamNames({"index"})
   @Accessor.ParamDescs({"The index of the list entry to check"})
   @Accessor.Desc("Gets the (String) value of the sub-tag at the specified index, or an empty String if no such tag exists at that index. Validates that the tag type of this list is String.")
   public String getString(int index) {
      return this.list.getString(index);
   }

   @Accessor.ParamNames({"index"})
   @Accessor.ParamDescs({"The index of the list entry to check"})
   @Accessor.Desc("Gets the (Integer Array) value of the sub-tag at the specified index, or an empty Array if no such tag exists at that index. Validates that the tag type of this list is Array (Integer).")
   public int[] getIntArray(int index) {
      return this.list.getIntArray(index);
   }

   @Accessor.ParamNames({"index"})
   @Accessor.ParamDescs({"The index of the list entry to check"})
   @Accessor.Desc("Gets the (Double) value of the sub-tag at the specified index, or 0 if no such tag exists at that index. Validates that the tag type of this list is Double.")
   public double getDouble(int index) {
      return this.list.getDouble(index);
   }

   @Accessor.ParamNames({"index"})
   @Accessor.ParamDescs({"The index of the list entry to check"})
   @Accessor.Desc("Gets the (Float) value of the sub-tag at the specified index, or 0 if no such tag exists at that index. Validates that the tag type of this list is Float.")
   public float getFloat(int index) {
      return this.list.getFloat(index);
   }

   @Override
   public String toString() {
      return this.list.toString();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (!(obj instanceof JSNBTList)) {
         return this.toString().equals(String.valueOf(obj));
      } else {
         JSNBTList o = (JSNBTList)obj;
         return this.type == o.type && this.list.equals(o.list);
      }
   }
}
