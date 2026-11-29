package com.fiskmods.heroes.pack.accessor.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * STUB(port): wrapper mínimo; os métodos que os scripts usam (ver a tabela "API de JS" no PORTING) entram depois do
 * carregamento dos heróis. Por enquanto só guarda o objeto embrulhado.
 */
public class JSEntityLiving extends JSEntity {
   protected JSEntityLiving(LivingEntity entity) {
      super(entity);
   }

   public static JSEntityLiving wrap(LivingEntity entity) {
      if (entity == null) {
         return null;
      }
      return entity instanceof Player player ? JSPlayer.wrapPlayer(player) : new JSEntityLiving(entity);
   }
}
