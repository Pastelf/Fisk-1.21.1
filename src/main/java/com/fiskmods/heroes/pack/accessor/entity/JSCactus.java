package com.fiskmods.heroes.pack.accessor.entity;

import net.minecraft.world.entity.LivingEntity;
import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.world.entity.Entity;

@Accessor
public class JSCactus extends JSEntityLiving {
   public static final JSCactus NULL = new JSCactus.Null();
   private final LivingEntity entity;

   protected JSCactus(LivingEntity entity) {
      super(entity);
      this.entity = entity;
   }

   public static JSCactus wrap(Entity entity) {
      // STUB(port): a entidade EntityCactus ainda não existe (Fase 6); por enquanto nada é reconhecido como esse tipo.
      return NULL;
   }

   @Override
   public String type() {
      return AccessorType.CACTUS.name();
   }

   @Override
   public boolean is(String type) {
      return AccessorType.CACTUS.matches(type) || super.is(type);
   }

   @Override
   public JSEntity as(String type) {
      return (JSEntity)(AccessorType.CACTUS.matches(type) ? this : super.as(type));
   }

   @Accessor.Desc("Gets the size of this cactus. 1=smallest size")
   public int getCactusSize() {
      // STUB(port): comportamento ainda não portado: a entidade ainda não existe (Fase 6).
      return 0;
   }

   private static class Null extends JSCactus {
      public Null() {
         super(null);
      }

      @Override
      public int getCactusSize() {
         return 1;
      }
   }
}
