package com.fiskmods.heroes.common.data.var;

import net.minecraft.world.entity.Entity;

public class DataVarWebRope extends DataVar<Integer> {
   public DataVarWebRope(Integer defaultValue) {
      super(defaultValue);
      this.setListener(DataVarWebRope::onValueChanged);
   }

   private static void onValueChanged(Entity entity, Integer prev, Integer value) {
      if (value == null && prev != null && !entity.level().isClientSide) {
         Entity e = entity.level().getEntity(prev);
         if (e != null) {
            e.discard();
         }
      }
   }
}
