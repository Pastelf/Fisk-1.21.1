package com.fiskmods.heroes.common;

import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.Random;

/** Números aleatórios que mudam a cada tick e são interpolados pelo partial tick (para tremores suaves). */
public class RandFunc {
   public static final RandFunc INSTANCE = new RandFunc();
   private final long randSeed;
   private final Random curr;
   private final Random prev;

   public RandFunc(long seed) {
      this.randSeed = seed;
      this.curr = new Random(seed);
      this.prev = new Random(seed);
   }

   public RandFunc() {
      this(new Random().nextLong());
   }

   public void set(Long seed, long ticks, double rate) {
      if (seed == null) {
         seed = this.randSeed;
      }

      this.curr.setSeed(seed + (long)((double)ticks * rate) * 44133L);
      this.prev.setSeed(seed + (long)((double)(ticks - 1L) * rate) * 44133L);
   }

   public void set(long ticks, double rate) {
      this.set(this.randSeed, ticks, rate);
   }

   public void set(long ticks) {
      this.set(ticks, 1.0);
   }

   public float next() {
      return SHRenderHelper.interpolate(this.curr.nextFloat(), this.prev.nextFloat()) * 2.0F - 1.0F;
   }
}
