package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.common.FloatArray;
import com.fiskmods.heroes.mapper.Accessor;

@Accessor("JS Renderer Resources")
public class DataLoader {
   final FloatArray array = new FloatArray(1);

   @Accessor.ParamNames({"index", "data"})
   @Accessor.ParamDescs({"The index to insert this data at", "The data to insert"})
   @Accessor.Desc("Supplies this data loader with the specified data into the specified index. In FSK files, this is reflected as {data_0}, {data_1}, etc. where 0 and 1 are the specified indices.")
   public void load(int index, double data) {
      this.array.set(index, (float)data);
   }

   @Accessor.ParamNames({"data"})
   @Accessor.ParamDescs({"The data to insert"})
   @Accessor.Desc("Convenience function identical to load(0, <data>).")
   public void load(double data) {
      this.load(0, data);
   }
}
