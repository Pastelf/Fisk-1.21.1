package com.fiskmods.heroes.common.data.effect;

import net.minecraft.world.entity.LivingEntity;

public class StatEffectSpeedSickness extends StatEffect {
   public StatEffectSpeedSickness(boolean negative) {
      super(negative);
   }

   @Override
   public boolean canRemain(LivingEntity entity, StatusEffect status) {
      return !StatusEffect.has(entity, StatEffect.VELOCITY_9);
   }
}
