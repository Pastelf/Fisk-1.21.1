package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.mapper.Accessor;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.entity.Entity;

@Accessor
public class JSShadowDome extends JSEntityGeneric {
   public static final JSShadowDome NULL = new JSShadowDome.Null();
   private final Entity entity;

   private JSShadowDome(Entity entity) {
      super(entity);
      this.entity = entity;
   }

   public static JSShadowDome wrap(Entity entity) {
      // STUB(port): a entidade EntityShadowDome ainda não existe (Fase 6); por enquanto nada é reconhecido como esse tipo.
      return NULL;
   }

   @Override
   public String type() {
      return AccessorType.SHADOWDOME.name();
   }

   @Override
   public boolean is(String type) {
      return AccessorType.SHADOWDOME.matches(type) || super.is(type);
   }

   @Override
   public JSEntity as(String type) {
      return (JSEntity)(AccessorType.SHADOWDOME.matches(type) ? this : super.as(type));
   }

   @Accessor.Desc("Gets the entity who created this shadow dome.")
   public JSEntity getCaster() {
      // STUB(port): comportamento ainda não portado: a entidade ainda não existe (Fase 6).
      return null;
   }

   @Accessor.Desc("Gets the radius of this shadow dome, in blocks.")
   public float getRadius() {
      // STUB(port): comportamento ainda não portado: a entidade ainda não existe (Fase 6).
      return 0.0F;
   }

   @Accessor.Desc("Gets the maximum amount of time that this shadow dome can last starting from the moment it's created, in ticks.")
   public int getMaxDuration() {
      // STUB(port): comportamento ainda não portado: a entidade ainda não existe (Fase 6).
      return 0;
   }

   @Accessor.Desc("Checks if this shadow dome is currently dissolving.")
   public boolean isDissolving() {
      // STUB(port): comportamento ainda não portado: a entidade ainda não existe (Fase 6).
      return false;
   }

   @Accessor.Desc("Gets a list of all the entities currently within this shadow dome, if any.\nNOTE: This is a computationally expensive lookup, so use it sparingly. Calling it every tick or every frame is NOT a good idea.")
   public List<JSEntity> getContainedEntities() {
      // STUB(port): comportamento ainda não portado: a entidade ainda não existe (Fase 6).
      return null;
   }

   private static class Null extends JSShadowDome {
      public Null() {
         super(null);
      }

      @Override
      public JSEntity getCaster() {
         return JSEntity.NULL;
      }

      @Override
      public float getRadius() {
         return 0.0F;
      }

      @Override
      public int getMaxDuration() {
         return 0;
      }

      @Override
      public boolean isDissolving() {
         return false;
      }

      @Override
      public List<JSEntity> getContainedEntities() {
         return Collections.emptyList();
      }
   }
}
