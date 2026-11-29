package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.world.entity.Entity;

@Accessor
public class JSTentacle extends JSEntityGeneric {
   public static final JSTentacle NULL = new JSTentacle.Null();
   private final Entity entity;

   private JSTentacle(Entity entity) {
      super(entity);
      this.entity = entity;
   }

   public static JSTentacle wrap(Entity entity) {
      // STUB(port): a entidade EntityTentacle ainda não existe (Fase 6); por enquanto nada é reconhecido como esse tipo.
      return NULL;
   }

   @Override
   public String type() {
      return AccessorType.TENTACLE.name();
   }

   @Override
   public boolean is(String type) {
      return AccessorType.TENTACLE.matches(type) || super.is(type);
   }

   @Override
   public JSEntity as(String type) {
      return (JSEntity)(AccessorType.TENTACLE.matches(type) ? this : super.as(type));
   }

   @Accessor.Desc("Gets the entity to whom this tentacle belongs.")
   public JSEntity getCaster() {
      // STUB(port): comportamento ainda não portado: a entidade ainda não existe (Fase 6).
      return null;
   }

   public int getIndex() {
      // STUB(port): comportamento ainda não portado: a entidade ainda não existe (Fase 6).
      return 0;
   }

   public float getAnchorTimer() {
      // STUB(port): comportamento ainda não portado: a entidade ainda não existe (Fase 6).
      return 0.0F;
   }

   public float getGrabTimer() {
      // STUB(port): comportamento ainda não portado: a entidade ainda não existe (Fase 6).
      return 0.0F;
   }

   public float getStrikeTimer() {
      // STUB(port): comportamento ainda não portado: a entidade ainda não existe (Fase 6).
      return 0.0F;
   }

   private static class Null extends JSTentacle {
      public Null() {
         super(null);
      }

      @Override
      public JSEntity getCaster() {
         return JSEntity.NULL;
      }

      @Override
      public int getIndex() {
         return 0;
      }

      @Override
      public float getAnchorTimer() {
         return 0.0F;
      }

      @Override
      public float getGrabTimer() {
         return 0.0F;
      }

      @Override
      public float getStrikeTimer() {
         return 0.0F;
      }
   }
}
