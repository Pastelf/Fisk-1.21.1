package com.fiskmods.heroes.client.pack.json.shape;

public enum ShapeDataFormat {
   CIRCLES(ShapeFormatCircles.INSTANCE),
   LINES(ShapeFormatLines.INSTANCE),
   WIREFRAME(ShapeFormatWireframe.INSTANCE);

   public final IShapeFormat format;

   private ShapeDataFormat(IShapeFormat format) {
      this.format = format;
   }
}
