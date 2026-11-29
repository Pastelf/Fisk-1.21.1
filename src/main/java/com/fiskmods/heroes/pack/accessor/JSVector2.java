package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.mapper.Accessor;

@Accessor
public class JSVector2 {
   public static final JSVector2 ZERO = new JSVector2.Zero();
   private double xCoord;
   private double yCoord;

   private JSVector2(double x, double y) {
      this.xCoord = x;
      this.yCoord = y;
   }

   public static JSVector2 wrap(double x, double y) {
      return new JSVector2(x, y);
   }

   public double x() {
      return this.xCoord;
   }

   public double y() {
      return this.yCoord;
   }

   @Accessor.ParamNames({"x", "y"})
   @Accessor.ParamDescs({"X-component", "Y-component"})
   @Accessor.Desc("Checks if this vector is equal to the specified x- and y-components.")
   public boolean equals(double x, double y) {
      return this.xCoord == x && this.yCoord == y;
   }

   @Accessor.ParamNames({"vector"})
   @Accessor.ParamDescs({"Component vector"})
   @Accessor.Desc("Checks if this vector is equal to the x- and y-components of the specified vector.")
   public boolean equals(JSVector2 vector) {
      return this.equals(vector.xCoord, vector.yCoord);
   }

   @Accessor.ParamNames({"x", "y"})
   @Accessor.ParamDescs({"X-component", "Y-component"})
   @Accessor.Desc("Creates a new vector equal to this one plus the specified x- and y-components.")
   public JSVector2 add(double x, double y) {
      return new JSVector2(this.xCoord + x, this.yCoord + y);
   }

   @Accessor.ParamNames({"vector"})
   @Accessor.ParamDescs({"Component vector"})
   @Accessor.Desc("Creates a new vector equal to this one plus the x- and y-components of the specified vector.")
   public JSVector2 add(JSVector2 vector) {
      return this.add(vector.xCoord, vector.yCoord);
   }

   @Accessor.ParamNames({"x", "y"})
   @Accessor.ParamDescs({"X-component", "Y-component"})
   @Accessor.Desc("Creates a new vector equal to this one multiplied by the specified x- and y-factors.")
   public JSVector2 multiply(double x, double y) {
      return new JSVector2(this.xCoord * x, this.yCoord * y);
   }

   @Accessor.ParamNames({"factor"})
   @Accessor.Desc("Creates a new vector equal to this one multiplied by the specified factor.")
   public JSVector2 multiply(double factor) {
      return this.multiply(factor, factor);
   }

   @Accessor.ParamNames({"vector"})
   @Accessor.ParamDescs({"Component vector"})
   @Accessor.Desc("Creates a new vector equal to this one multiplied by the x- and y-components of the specified vector.")
   public JSVector2 multiply(JSVector2 vector) {
      return this.multiply(vector.xCoord, vector.yCoord);
   }

   @Accessor.ParamNames({"x", "y"})
   @Accessor.ParamDescs({"X-component", "Y-component"})
   @Accessor.Desc("Gets the square of the Euclidean distance between this and the vector of x,y components passed in.")
   public double squareDistanceTo(double x, double y) {
      double dx = x - this.xCoord;
      double dy = y - this.yCoord;
      return dx * dx + dy * dy;
   }

   @Accessor.ParamNames({"vector"})
   @Accessor.ParamDescs({"Specified vector"})
   @Accessor.Desc("Gets the square of the Euclidean distance between this and the specified vector.")
   public double squareDistanceTo(JSVector2 vector) {
      return this.squareDistanceTo(vector.xCoord, vector.yCoord);
   }

   @Accessor.ParamNames({"x", "y"})
   @Accessor.ParamDescs({"X-component", "Y-component"})
   @Accessor.Desc("Gets the Euclidean distance between this and the vector of x,y components passed in.")
   public double distanceTo(double x, double y) {
      return Math.sqrt(this.squareDistanceTo(x, y));
   }

   @Accessor.ParamNames({"vector"})
   @Accessor.ParamDescs({"Specified vector"})
   @Accessor.Desc("Gets the Euclidean distance between this and the specified vector.")
   public double distanceTo(JSVector2 vector) {
      return this.distanceTo(vector.xCoord, vector.yCoord);
   }

   @Accessor.ParamNames({"x", "y"})
   @Accessor.ParamDescs({"X-coordinate", "Y-coordinate"})
   @Accessor.Desc("Gets the angle in degrees between this vector and (x,y) in a coordinate system.")
   public double angleTo(double x, double y) {
      return Math.atan2(y - this.yCoord, x - this.xCoord) * 180.0 / Math.PI;
   }

   @Accessor.ParamNames({"vector"})
   @Accessor.ParamDescs({"Specified vector"})
   @Accessor.Desc("Gets the angle in degrees between this vector and point formed by the specified vector in a coordinate system.")
   public double angleTo(JSVector2 vector) {
      return this.angleTo(vector.xCoord, vector.yCoord);
   }

   @Accessor.Desc("Gets the length of the vector, i.e. the Euclidean distance between this vector and (0,0) in a coordinate system.")
   public double length() {
      return Math.sqrt(this.xCoord * this.xCoord + this.yCoord * this.yCoord);
   }

   private static class Zero extends JSVector2 {
      public Zero() {
         super(0.0, 0.0);
      }

      @Override
      public JSVector2 add(double x, double y) {
         return new JSVector2(x, y);
      }

      @Override
      public JSVector2 multiply(double x, double y) {
         return JSVector2.ZERO;
      }

      @Override
      public JSVector2 multiply(double factor) {
         return JSVector2.ZERO;
      }

      @Override
      public JSVector2 multiply(JSVector2 vector) {
         return JSVector2.ZERO;
      }

      @Override
      public double squareDistanceTo(double x, double y) {
         return x * x + y * y;
      }

      @Override
      public double squareDistanceTo(JSVector2 vector) {
         return this.squareDistanceTo(vector.xCoord, vector.yCoord);
      }

      @Override
      public double distanceTo(double x, double y) {
         return Math.sqrt(this.squareDistanceTo(x, y));
      }

      @Override
      public double distanceTo(JSVector2 vector) {
         return vector.length();
      }

      @Override
      public double angleTo(double x, double y) {
         return Math.atan2(y, x) * 180.0 / Math.PI;
      }

      @Override
      public double angleTo(JSVector2 vector) {
         return super.angleTo(vector);
      }

      @Override
      public double length() {
         return 0.0;
      }
   }
}
