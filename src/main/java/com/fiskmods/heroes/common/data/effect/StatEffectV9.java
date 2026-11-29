package com.fiskmods.heroes.common.data.effect;

import net.minecraft.world.entity.LivingEntity;

public class StatEffectV9 extends StatEffect {
   public StatEffectV9(boolean negative) {
      super(negative);
   }

   @Override
   public void onRemoved(LivingEntity entity, StatusEffect status, boolean expired) {
      if (expired) {
         StatusEffect.add(entity, StatEffect.SPEED_SICKNESS, 32767, status.amplifier);
      }
   }
}
