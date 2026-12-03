package com.fiskmods.heroes.client.pack.js.mesh;

import com.fiskmods.heroes.mapper.Accessor;

/** Quantas divisões a malha pede (a maior entre as camadas). */
@Accessor("JS Renderer Resources")
public class MeshResolution {
   float widthSegs;
   float lengthSegs;

   @Accessor.ParamNames({"width", "length"})
   public void requestResolution(float width, float length) {
      if (this.widthSegs < width / 2.0F) {
         this.widthSegs = width / 2.0F;
      }

      if (this.lengthSegs < length) {
         this.lengthSegs = length;
      }
   }
}
