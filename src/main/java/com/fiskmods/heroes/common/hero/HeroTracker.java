package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Descobre qual traje (iteração de herói) uma entidade está usando.
 * STUB(port): só a leitura do traje já resolvido; a leitura da armadura (assinatura, peça central...)
 * volta junto com o ItemHeroArmor e os data components dos trajes.
 */
public class HeroTracker {
   public static boolean isTracking(Entity entity) {
      return entity instanceof Player || entity instanceof IHeroTrackedEntity;
   }

   public static net.minecraft.world.item.ItemStack getHeroCore(net.minecraft.world.entity.LivingEntity entity, Hero hero) {
      return entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.values()[5 - hero.getCorePieceOfSet()]); // STUB(port): peça central do traje (HEAD=5 ... FEET=2)
   }

   public static HeroIteration iter(Player player) {
      return player instanceof IHeroTrackedEntity ? ((IHeroTrackedEntity)player).getWornSuit() : SHPlayerData.getData(player).getWornSuit();
   }

   public static HeroIteration iter(Entity entity) {
      if (entity instanceof IHeroTrackedEntity) {
         return ((IHeroTrackedEntity)entity).getWornSuit();
      } else {
         return entity instanceof Player ? SHPlayerData.getData((Player)entity).getWornSuit() : null;
      }
   }

   public static boolean has(Player player) {
      return iter(player) != null;
   }

   public static boolean has(Entity entity) {
      return iter(entity) != null;
   }

   public static Hero get(Player player) {
      HeroIteration iter = iter(player);
      return iter != null ? iter.hero : null;
   }

   public static Hero get(Entity entity) {
      HeroIteration iter = iter(entity);
      return iter != null ? iter.hero : null;
   }
}
