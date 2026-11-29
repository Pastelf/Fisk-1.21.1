package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.common.quiver.Quiver;
import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.world.entity.Entity;

@Accessor
public class JSQuiver {
   public static final JSQuiver EMPTY = new JSQuiver(new Quiver(0L), null);
   private final Quiver quiver;
   private final Entity entity;

   private JSQuiver(Quiver quiver, Entity entity) {
      this.quiver = quiver;
      this.entity = entity;
   }

   public static JSQuiver wrap(Quiver quiver, Entity entity) {
      return quiver != null ? new JSQuiver(quiver, entity) : EMPTY;
   }

   @Accessor.Desc("Checks if this quiver exists.")
   public boolean hasQuiver() {
      return this.entity != null;
   }

   @Accessor.ParamNames({"slot"})
   @Accessor.ParamDescs({"The number of the quiver slot to check. Must be an integer value from 0 to 4 (inclusive)"})
   @Accessor.Desc("Gets the registry name of the arrow in the specified quiver slot, or null if the slot is empty.")
   public String getType(int slot) {
      // STUB(port): comportamento ainda não portado: aljava e tipos de flecha (Fase 6).
      return null;
   }

   @Accessor.ParamNames({"slot"})
   @Accessor.ParamDescs({"The number of the quiver slot to check. Must be an integer value from 0 to 4 (inclusive)"})
   @Accessor.Desc("Gets a visual representation of the fullness of the specified quiver slot. Ranges from 0 to 4 (inclusive).")
   public int getAmount(int slot) {
      // STUB(port): comportamento ainda não portado: aljava e tipos de flecha (Fase 6).
      return 0;
   }

   @Accessor.Desc("Gets the slot number of the first non-empty slot in this quiver.")
   public int getFirstSlot() {
      // STUB(port): comportamento ainda não portado: aljava e tipos de flecha (Fase 6).
      return 0;
   }

   @Accessor.Desc("Gets the slot number of the current active slot in this quiver, from which the compound bow will pull arrows.")
   public int getActiveSlot() {
      // STUB(port): comportamento ainda não portado: aljava e tipos de flecha (Fase 6).
      return 0;
   }

   @Accessor.ParamNames({"slot"})
   @Accessor.ParamDescs({"The number of the quiver slot to check. Must be an integer value from 0 to 4 (inclusive)"})
   @Accessor.Desc("Checks if the specified quiver slot is empty.")
   public boolean isEmpty(int slot) {
      // STUB(port): comportamento ainda não portado: aljava e tipos de flecha (Fase 6).
      return false;
   }

   @Accessor.Desc("Checks if all slots in this quiver are empty.")
   public boolean isEmpty() {
      // STUB(port): comportamento ainda não portado: aljava e tipos de flecha (Fase 6).
      return false;
   }

   @Accessor.Desc("Checks if this quiver has any enchantments.")
   public boolean isEnchanted() {
      // STUB(port): comportamento ainda não portado: aljava e tipos de flecha (Fase 6).
      return false;
   }

   @Override
   public String toString() {
      return this.quiver.toString();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return obj instanceof String && this.toString().equals(obj) ? true : this.toString().equals(String.valueOf(obj));
      }
   }
}
