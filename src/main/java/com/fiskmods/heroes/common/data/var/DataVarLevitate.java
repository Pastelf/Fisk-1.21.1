package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.Entity;

public class DataVarLevitate extends DataVarInterp<Float> {
   public DataVarLevitate(Float defaultValue) {
      super(defaultValue);
   }

   @Override
   public void update(Entity entity) {
      super.update(entity);
      SHHelper.incr(this, entity, 6.0F, !entity.isSprinting() && Vars.FLYING.get(entity));
   }
}
