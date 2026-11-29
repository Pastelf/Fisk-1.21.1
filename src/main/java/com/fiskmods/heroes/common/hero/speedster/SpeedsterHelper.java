package com.fiskmods.heroes.common.hero.speedster;

import com.fiskmods.heroes.common.hero.modifier.Modifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * STUB(port): só hasSuperSpeed, sem o efeito VELOCITY_9 (StatusEffect ainda não portado).
 * O resto do SpeedsterHelper entra com o Flash na Fase 4.
 */
public class SpeedsterHelper {
   public static boolean hasSuperSpeed(LivingEntity entity) {
      return Modifier.SUPER_SPEED.test(entity) && Modifier.SUPER_SPEED.isActive(entity);
   }

   public static boolean hasSuperSpeed(Entity entity) {
      return entity instanceof LivingEntity && hasSuperSpeed((LivingEntity)entity);
   }
}
