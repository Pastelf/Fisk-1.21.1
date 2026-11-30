package com.fiskmods.heroes.common;

public class DoubleIterator {
   private final double[] array;
   private int index;

   private DoubleIterator(double[] array) {
      this.array = array;
   }

   public boolean hasNext() {
      return this.index < this.array.length;
   }

   public double peek() {
      return this.hasNext() ? this.array[this.index] : 0.0;
   }

   public double next() {
      return this.hasNext() ? this.array[++this.index - 1] : 0.0;
   }

   public static DoubleIterator of(double... array) {
      return new DoubleIterator(array);
   }
}
