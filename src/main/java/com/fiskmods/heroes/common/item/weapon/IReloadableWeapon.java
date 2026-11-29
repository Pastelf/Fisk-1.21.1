package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.hero.Hero;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public interface IReloadableWeapon {
   String TAG_AMMO = "Ammo";

   int getReloadTime(ItemStack var1, LivingEntity var2, Hero var3);

   int getMaxAmmo(ItemStack var1);

   default void consumeAmmo(ItemStack stack) {
      int ammo = getAmmo(stack);
      if (ammo > 0) {
         setAmmo(stack, ammo - 1);
      }
   }

   default boolean canReload(ItemStack stack, Player player, Hero hero) {
      return getAmmo(stack) < this.getMaxAmmo(stack);
   }

   default void reload(ItemStack stack, Player player, Hero hero) {
      setAmmo(stack, this.getMaxAmmo(stack));
   }

   // Port: a munição ficava no NBT do item; na 1.21 vai no componente minecraft:custom_data (mesma chave).
   // STUB(port): trocar por um data component próprio quando as armas forem portadas (Fase 6)
   static int getAmmo(ItemStack stack) {
      CustomData data = stack.get(DataComponents.CUSTOM_DATA);
      return data != null ? data.copyTag().getShort(TAG_AMMO) & 65535 : 0;
   }

   static ItemStack setAmmo(ItemStack stack, int ammo) {
      CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putShort(TAG_AMMO, (short)ammo));
      return stack;
   }
}
