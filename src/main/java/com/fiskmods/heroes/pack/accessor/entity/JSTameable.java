package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;

@Accessor
public class JSTameable extends JSOwnable {
   public static final JSTameable NULL = new JSTameable.Null();
   private final TamableAnimal entity;

   private JSTameable(TamableAnimal entity) {
      super(entity);
      this.entity = entity;
   }

   public static JSTameable wrap(Entity entity) {
      return entity instanceof TamableAnimal ? new JSTameable((TamableAnimal)entity) : NULL;
   }

   @Override
   public String type() {
      return AccessorType.TAMEABLE.name();
   }

   @Override
   public boolean is(String type) {
      return AccessorType.TAMEABLE.matches(type) || super.is(type);
   }

   @Override
   public JSEntity as(String type) {
      return (JSEntity)(AccessorType.TAMEABLE.matches(type) ? this : super.as(type));
   }

   public boolean isTamed() {
      return this.entity.isTame();
   }

   public boolean isSitting() {
      return this.entity.isOrderedToSit();
   }

   private static class Null extends JSTameable {
      public Null() {
         super(null);
      }

      @Override
      public JSEntity getOwner() {
         return JSEntity.NULL;
      }

      @Override
      public boolean isTamed() {
         return false;
      }

      @Override
      public boolean isSitting() {
         return false;
      }
   }
}
