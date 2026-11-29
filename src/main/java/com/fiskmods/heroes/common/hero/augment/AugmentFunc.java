package com.fiskmods.heroes.common.hero.augment;

import java.util.function.BiFunction;

public class AugmentFunc {
   public static final AugmentFunc EMPTY = builder().create(0);
   private final BiFunction<Double, Integer, Double>[] valueFunc;
   public final int defaultOperator;

   private AugmentFunc(int defaultOp, BiFunction<Double, Integer, Double>[] func) {
      this.defaultOperator = defaultOp;
      this.valueFunc = func;
   }

   public double apply(double value, int operator, int level) {
      operator = Math.min(operator, 1);
      return this.valueFunc[operator] != null ? this.valueFunc[operator].apply(value, level) : value;
   }

   public static AugmentFunc.Builder builder() {
      return new AugmentFunc.Builder();
   }

   public static class Builder {
      private BiFunction<Double, Integer, Double>[] valueFunc = new BiFunction[2];

      public AugmentFunc.Builder set(int op, BiFunction<Double, Integer, Double> func) {
         this.valueFunc[Math.min(op, 1)] = func;
         return this;
      }

      public AugmentFunc.Builder set(int op, double factor) {
         return this.set(op, (d, l) -> d + (double)l.intValue() * factor);
      }

      public AugmentFunc create(int defaultOp) {
         return new AugmentFunc(defaultOp, this.valueFunc);
      }
   }
}
