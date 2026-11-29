package com.fiskmods.heroes.common.data.var;

import net.minecraft.world.entity.Entity;

public class DataVarTentacleExtend extends DataVarInterp<Float> {
   public DataVarTentacleExtend(Float defaultValue) {
      super(defaultValue);
      this.setListener(DataVarTentacleExtend::onValueChanged);
   }

   private static void onValueChanged(Entity entity, Float prev, Float value) {
      if (value <= 0.0F && prev > 0.0F) {
         Vars.TENTACLES.set(entity, null);
      }
   }
}
