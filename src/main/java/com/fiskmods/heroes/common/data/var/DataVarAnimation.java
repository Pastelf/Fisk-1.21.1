package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.animation.AnimationState;
import net.minecraft.world.entity.Entity;

public class DataVarAnimation extends DataVar<AnimationState> {
   public DataVarAnimation() {
      super(AnimationState.factory());
   }

   @Override
   public void update(Entity entity) {
      this.get(entity).update(entity);
   }
}
