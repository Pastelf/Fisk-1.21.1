package com.fiskmods.heroes.common;

public class FloatArray {
   private float[] array;

   public FloatArray(int initialCapacity) {
      this.array = new float[initialCapacity];
   }

   public float[] array() {
      return this.array;
   }

   public void set(int index, float value) {
      if (index >= this.array.length) {
         float[] afloat = new float[index + 1];
         System.arraycopy(this.array, 0, afloat, 0, this.array.length);
         this.array = afloat;
      }

      this.array[index] = value;
   }
}
