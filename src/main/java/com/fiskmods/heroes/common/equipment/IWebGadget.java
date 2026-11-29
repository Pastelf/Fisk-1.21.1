package com.fiskmods.heroes.common.equipment;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.Vars;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public interface IWebGadget {
   default void doUseAnimation(Entity entity) {
      short s = Vars.TICKS_SINCE_WEBSHOOT.get(entity);
      int l = SplitShort.LEFT.get(s);
      int r = SplitShort.RIGHT.get(s);
      if (r < 8 && r < l) {
         l = 0;
      } else {
         r = 0;
      }

      Vars.TICKS_SINCE_WEBSHOOT.set(entity, SplitShort.bake(l, r).shortValue());
      // STUB(port): animação WEB_SHOOT_RIGHT/WEB_SHOOT_LEFT (Vars.PLAYER_ANIMATION) entra com as animações na Fase 5
   }

   default int getShootSide(Entity entity) {
      short s = Vars.TICKS_SINCE_WEBSHOOT.get(entity);
      int l = SplitShort.LEFT.get(s);
      int r = SplitShort.RIGHT.get(s);
      return r < 8 && r < l ? 1 : 0;
   }

   public interface WebFunc {
      Entity apply(Level var1, LivingEntity var2, DamageProfile var3, int var4);
   }
}
