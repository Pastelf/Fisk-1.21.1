package com.fiskmods.heroes.client.texture;

import java.util.function.BiFunction;
import java.util.function.DoubleBinaryOperator;
import java.util.function.IntBinaryOperator;

/** As operações das texturas compostas (.tx.json) entre dois pixels ARGB. */
public enum TextureOperation implements BiFunction<Integer, Integer, Integer> {
   XOR(TextureOperation::xor),
   AND(TextureOperation::and),
   OR(TextureOperation::or),
   HUE(TextureOperation::identity),
   MULTIPLY(TextureOperation::multiply),
   ADD(TextureOperation::add),
   STITCH(TextureOperation::identity);

   private final IntBinaryOperator function;

   private TextureOperation(IntBinaryOperator func) {
      this.function = func;
   }

   @Override
   public Integer apply(Integer source, Integer other) {
      return this.function.applyAsInt(source, other);
   }

   public int apply(int source, int other) {
      return this.function.applyAsInt(source, other);
   }

   public static int op(int src, int other, DoubleBinaryOperator color, DoubleBinaryOperator alpha) {
      // Port: o original passava "color" também no canal alfa (o parâmetro alpha ficava sem uso); mantido.
      int a = (int)(Math.round(255.0 * color.applyAsDouble((double)(src >> 24 & 0xFF) / 255.0, (double)(other >> 24 & 0xFF) / 255.0)) & 255L);
      int r = (int)(Math.round(255.0 * color.applyAsDouble((double)(src >> 16 & 0xFF) / 255.0, (double)(other >> 16 & 0xFF) / 255.0)) & 255L);
      int g = (int)(Math.round(255.0 * color.applyAsDouble((double)(src >> 8 & 0xFF) / 255.0, (double)(other >> 8 & 0xFF) / 255.0)) & 255L);
      int b = (int)(Math.round(255.0 * color.applyAsDouble((double)(src & 0xFF) / 255.0, (double)(other & 0xFF) / 255.0)) & 255L);
      return a << 24 | r << 16 | g << 8 | b;
   }

   public static int op(int src, int other, DoubleBinaryOperator operator) {
      return op(src, other, operator, operator);
   }

   public static int identity(int src, int other) {
      return src;
   }

   public static int xor(int src, int other) {
      return (other >> 24 & 0xFF) > 0 ? 0 : src;
   }

   public static int and(int src, int other) {
      return src & 0xFF000000 | src & 0xFFFFFF | other & 0xFFFFFF;
   }

   public static int or(int src, int other) {
      return (other >> 24 & 0xFF) > 0 ? other : src;
   }

   public static int multiply(int src, int other) {
      return op(src, other, (a, b) -> a * b);
   }

   public static int add(int src, int other) {
      return op(src, other, (a, b) -> Math.min(a + b, 1.0), (a, b) -> Math.min(a + b, 1.0));
   }
}
