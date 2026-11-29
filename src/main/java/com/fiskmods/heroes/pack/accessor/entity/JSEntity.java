package com.fiskmods.heroes.pack.accessor.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * STUB(port): wrapper mínimo; os métodos que os scripts usam (ver a tabela "API de JS" no PORTING) entram depois do
 * carregamento dos heróis. Por enquanto só guarda o objeto embrulhado.
 */
public class JSEntity {
   protected final Entity entity;

   protected JSEntity(Entity entity) {
      this.entity = entity;
   }

   public static JSEntity wrap(Entity entity) {
      if (entity == null) {
         return null;
      }
      return entity instanceof LivingEntity living ? JSEntityLiving.wrap(living) : new JSEntity(entity);
   }

   public Entity unwrap() {
      return this.entity;
   }
}
