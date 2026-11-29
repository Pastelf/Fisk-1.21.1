package com.fiskmods.heroes.common.data.var;

import net.minecraft.world.entity.Entity;

public class DataVarTicksSince extends DataVar<Short> {
   public DataVarTicksSince() {
      super((short)32767);
   }

   @Override
   public void update(Entity entity) {
      Short value = this.get(entity);
      if (value == 32767) {
         this.set(entity, Short.valueOf((short)0));
      } else if (value < 32766) {
         this.set(entity, Short.valueOf((short)(value + 1)));
      }
   }
}
