package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;

@Accessor
public class JSControlPoint {
   public static final JSControlPoint EMPTY = new JSControlPoint.Empty();
   // STUB(port): era o ControlPoint do FiskTag, que fica de fora.
   private final Object point;

   private JSControlPoint(Object point) {
      this.point = point;
   }

   public static JSControlPoint wrap(Object point) {
      return point != null ? new JSControlPoint(point) : EMPTY;
   }

   @Accessor.ParamNames({"point"})
   @Accessor.Desc("Checks if this control point is the same as the specified control point.")
   public boolean matches(JSControlPoint t) {
      // STUB(port): FiskTag fica de fora.
      return false;
   }

   @Accessor.Desc("Checks if this control point is actually a real control point that exists in the world.")
   public boolean exists() {
      // STUB(port): FiskTag fica de fora.
      return false;
   }

   @Accessor.Desc("Gets the index of this control point, or -1 if it does not exist.")
   public int index() {
      // STUB(port): FiskTag fica de fora.
      return 0;
   }

   @Accessor.Desc("Checks if this control point is empty; i.e. it has no players inside it.")
   public boolean isEmpty() {
      // STUB(port): FiskTag fica de fora.
      return false;
   }

   @Accessor.ParamNames({"entity"})
   @Accessor.Desc("Checks if this control point has the specified entity inside it.")
   public boolean contains(JSEntity entity) {
      // STUB(port): FiskTag fica de fora.
      return false;
   }

   @Accessor.Desc("Gets the range (or radius) of this control point.")
   public float getRange() {
      // STUB(port): FiskTag fica de fora.
      return 0.0F;
   }

   @Accessor.Desc("Gets the capture progress of this control point, where 0.0 is neutral, -1.0 is fully blue, and 1.0 is fully red.")
   public float getProgress() {
      // STUB(port): FiskTag fica de fora.
      return 0.0F;
   }

   @Accessor.Desc("Gets the net collective power of the players within this control point, i.e. the difference in players present of each team. A negative balance skews in the favor of blue team, while a positive balance skews in the favor of red team. If the balance is 0, either both teams have an equal number of players present, or no players are present at all.")
   public int getBalance() {
      // STUB(port): FiskTag fica de fora.
      return 0;
   }

   @Accessor.Desc("Checks if this control point is currently captured by neither team.")
   public boolean isNeutral() {
      // STUB(port): FiskTag fica de fora.
      return false;
   }

   @Accessor.Desc("Checks if this control point is currently captured by the red team.")
   public boolean isRed() {
      // STUB(port): FiskTag fica de fora.
      return false;
   }

   @Accessor.Desc("Checks if this control point is currently captured by the blue team.")
   public boolean isBlue() {
      // STUB(port): FiskTag fica de fora.
      return false;
   }

   private static class Empty extends JSControlPoint {
      public Empty() {
         super(null);
      }

      @Override
      public boolean matches(JSControlPoint t) {
         return t == EMPTY;
      }

      @Override
      public int index() {
         return -1;
      }

      @Override
      public boolean exists() {
         return false;
      }

      @Override
      public boolean contains(JSEntity entity) {
         return false;
      }

      @Override
      public float getRange() {
         return 0.0F;
      }

      @Override
      public float getProgress() {
         return 0.0F;
      }

      @Override
      public int getBalance() {
         return 0;
      }

      @Override
      public boolean isNeutral() {
         return true;
      }

      @Override
      public boolean isRed() {
         return false;
      }

      @Override
      public boolean isBlue() {
         return false;
      }
   }
}
