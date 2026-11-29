package com.fiskmods.heroes.asm;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import net.minecraft.world.entity.Entity;

/**
 * Os ganchos que o coremod do original injetava no vanilla. Na 1.21 cada um vira atributo, evento ou Mixin (tabela no
 * PORTING). STUB(port): por enquanto só as contas de escala, que o resto do mod também usa.
 */
public class ASMHooks {
   public static float getStrengthScale(Entity entity) {
      if (DataVar.isTracking(entity)) {
         float scale = Vars.SCALE.get(entity);
         return scale > 1.0F ? (float)Math.pow((double)scale, 0.3333333333333333) : 1.0F;
      } else {
         return 1.0F;
      }
   }

   public static float getModifiedEntityScale(Entity entity) {
      return Math.max(Vars.SCALE.get(entity), 1.0F);
   }
}
