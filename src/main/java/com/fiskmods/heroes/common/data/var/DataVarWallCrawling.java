package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.common.data.type.WallCrawling;
import net.minecraft.world.entity.Entity;

public class DataVarWallCrawling extends DataVar<WallCrawling> {
   public DataVarWallCrawling() {
      super(WallCrawling.factory());
   }

   @Override
   public void update(Entity entity) {
      WallCrawling crawling = this.get(entity);
      if (crawling != null) {
         crawling.onUpdate(entity);
      }
   }
}
