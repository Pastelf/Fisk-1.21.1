package com.fiskmods.heroes.common.data.type;

public enum SplitShort {
   LEFT,
   RIGHT;

   public int get(short s) {
      return s >> 8 - 8 * this.ordinal() & 0xFF;
   }

   public static Number bake(int left, int right) {
      return right & 0xFF | (left & 0xFF) << 8;
   }
}
