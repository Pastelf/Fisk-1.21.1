package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.world.item.ItemStack;

public interface IScopeWeapon {
   IScopeWeapon NULL = new IScopeWeapon() {
      @Override
      public boolean canUseScope(ItemStack stack) {
         return false;
      }

      @Override
      public float getScopeZoom(ItemStack stack) {
         return 0.0F;
      }
   };

   default boolean canUseScope(ItemStack stack) {
      return true;
   }

   float getScopeZoom(ItemStack var1);

   /** Só tem sentido no cliente (era @SideOnly). */
   default boolean hasScopeOverlay(ItemStack stack) {
      return false;
   }

   static IScopeWeapon get(ItemStack stack) {
      return stack.getItem() instanceof IScopeWeapon ? (IScopeWeapon)stack.getItem() : NULL;
   }

   static boolean hasScope(ItemStack stack) {
      return stack != null && stack.getItem() instanceof IScopeWeapon && ((IScopeWeapon)stack.getItem()).canUseScope(stack);
   }
}
