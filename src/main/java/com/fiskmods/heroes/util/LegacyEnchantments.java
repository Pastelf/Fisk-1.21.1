package com.fiskmods.heroes.util;

import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/** Port: na 1.7.10 os encantamentos tinham id numérico (os scripts ainda usam); na 1.21 são dados com nome. */
public final class LegacyEnchantments {
   private static final Map<Integer, ResourceKey<Enchantment>> IDS = Map.ofEntries(
      Map.entry(0, Enchantments.PROTECTION),
      Map.entry(1, Enchantments.FIRE_PROTECTION),
      Map.entry(2, Enchantments.FEATHER_FALLING),
      Map.entry(3, Enchantments.BLAST_PROTECTION),
      Map.entry(4, Enchantments.PROJECTILE_PROTECTION),
      Map.entry(5, Enchantments.RESPIRATION),
      Map.entry(6, Enchantments.AQUA_AFFINITY),
      Map.entry(7, Enchantments.THORNS),
      Map.entry(16, Enchantments.SHARPNESS),
      Map.entry(17, Enchantments.SMITE),
      Map.entry(18, Enchantments.BANE_OF_ARTHROPODS),
      Map.entry(19, Enchantments.KNOCKBACK),
      Map.entry(20, Enchantments.FIRE_ASPECT),
      Map.entry(21, Enchantments.LOOTING),
      Map.entry(32, Enchantments.EFFICIENCY),
      Map.entry(33, Enchantments.SILK_TOUCH),
      Map.entry(34, Enchantments.UNBREAKING),
      Map.entry(35, Enchantments.FORTUNE),
      Map.entry(48, Enchantments.POWER),
      Map.entry(49, Enchantments.PUNCH),
      Map.entry(50, Enchantments.FLAME),
      Map.entry(51, Enchantments.INFINITY),
      Map.entry(61, Enchantments.LUCK_OF_THE_SEA),
      Map.entry(62, Enchantments.LURE)
   );

   private LegacyEnchantments() {
   }

   public static ResourceKey<Enchantment> get(int id) {
      return IDS.get(id);
   }
}
