package com.fiskmods.heroes.common.data.var;

import net.minecraft.world.entity.Entity;

public class DataVarWeaponSpin extends DataVarInterp<Float> {
   public DataVarWeaponSpin(Float defaultValue) {
      super(defaultValue);
   }

   @Override
   public void update(Entity entity) {
      super.update(entity);
      this.incr(entity, Vars.WEAPON_ANIMATION_TIMER.get(entity));
   }
}
