package com.fiskmods.heroes.common.data.effect;

import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;

public class StatEffectStealth extends StatEffect {
   public StatEffectStealth(boolean negative) {
      super(negative);
   }

   @Override
   public void onUpdate(LivingEntity entity, StatusEffect status) {
      entity.setInvisible(true);
   }

   @Override
   public void onApplied(LivingEntity entity, StatusEffect status) {
      // Port: loadedEntityList + EntityLiving/EntityCreature viraram uma busca de Mob perto (as duas metas de ataque são o getTarget())
      for (Mob living : entity.level().getEntitiesOfClass(Mob.class, entity.getBoundingBox().inflate(64.0))) {
         if (living.getTarget() == entity) {
            living.setTarget(null);
         }
      }
   }

   @Override
   public void onRemoved(LivingEntity entity, StatusEffect status, boolean expired) {
      if (!SHHelper.shouldStayInvisible(entity)) {
         entity.setInvisible(false);
      }
   }
}
