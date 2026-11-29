package com.fiskmods.heroes.common.hero.augment;

public class AugmentContainer {
   public static final AugmentContainer EMPTY = new AugmentContainer.Empty();
   private final int[] levels = new int[6];

   public AugmentContainer(int hash) {
      for (int slot = 0; slot < this.levels.length; slot++) {
         this.levels[slot] = hash & 15;
         hash >>= 4;
      }
   }

   public AugmentContainer set(int index, int level) {
      this.levels[index] = level;
      return this;
   }

   public int get(int index) {
      return this.levels[index];
   }

   @Override
   public int hashCode() {
      int hash = 0;

      for (int i = this.levels.length - 1; i >= 0; i--) {
         hash <<= 4;
         hash |= this.levels[i] & 15;
      }

      return hash;
   }

   private static class Empty extends AugmentContainer {
      public Empty() {
         super(0);
      }

      @Override
      public AugmentContainer set(int index, int level) {
         return new AugmentContainer(0).set(index, level);
      }

      @Override
      public int get(int index) {
         return 0;
      }

      @Override
      public int hashCode() {
         return 0;
      }
   }
}
