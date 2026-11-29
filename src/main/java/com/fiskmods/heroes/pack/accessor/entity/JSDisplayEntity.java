package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

@Accessor
public class JSDisplayEntity extends JSEntityLiving {
   public static final JSDisplayEntity NULL = new JSDisplayEntity.Null();
   private final DisplayEntity display;

   private JSDisplayEntity(LivingEntity entity, DisplayEntity display) {
      super(entity);
      this.display = display;
   }

   public static JSDisplayEntity wrap(Entity entity) {
      return entity instanceof DisplayEntity && entity instanceof LivingEntity
         ? new JSDisplayEntity((LivingEntity)entity, (DisplayEntity)entity)
         : NULL;
   }

   @Override
   public String type() {
      return AccessorType.DISPLAY.name();
   }

   @Override
   public boolean is(String type) {
      return AccessorType.DISPLAY.matches(type) || super.is(type);
   }

   @Override
   public JSEntity as(String type) {
      return (JSEntity)(AccessorType.DISPLAY.matches(type) ? this : super.as(type));
   }

   @Override
   public boolean isDisplayStand() {
      return this.isStatic();
   }

   @Override
   public boolean isBookPlayer() {
      return this.display.getDisplayType() == DisplayEntity.Type.BOOK_PREVIEW;
   }

   @Accessor.Desc("Checks if this display entity should remain static, and not have any arm or leg movement. Equivalent to the old entity.isDisplayStand()")
   public boolean isStatic() {
      return this.display.getDisplayType().isStatic();
   }

   @Accessor.Desc("Gets the name of the display type used by this display entity.")
   public String getDisplayType() {
      return this.display.getDisplayType().name();
   }

   @Accessor.Desc("Checks if this display entity is used for rendering a preview in a GUI.")
   public boolean isInGui() {
      switch (this.display.getDisplayType()) {
         case BOOK_PREVIEW:
         case DATABASE_PREVIEW:
         case FABRICATOR_PREVIEW:
         case ITERATOR_PREVIEW:
            return true;
         default:
            return false;
      }
   }

   @Accessor.Desc("Checks if this display entity has a skin shown underneath the armor it's wearing.")
   public boolean isSkinShown() {
      return this.display.getDisplayType() == DisplayEntity.Type.BOOK_PREVIEW;
   }

   private static class Null extends JSDisplayEntity {
      public Null() {
         super(null, null);
      }

      @Override
      public boolean isDisplayStand() {
         return false;
      }

      @Override
      public boolean isBookPlayer() {
         return false;
      }

      @Override
      public boolean isStatic() {
         return false;
      }

      @Override
      public String getDisplayType() {
         return "null";
      }

      @Override
      public boolean isInGui() {
         return false;
      }

      @Override
      public boolean isSkinShown() {
         return true;
      }
   }
}
