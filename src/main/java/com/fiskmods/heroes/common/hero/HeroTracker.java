package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Descobre qual traje (iteração de herói) uma entidade está usando.
 * Port: o ItemStack nulo do 1.7.10 é o ItemStack.EMPTY; os índices de slot seguem os do original:
 * em {@link #getHeroSignature} e no ItemHeroArmor, 0 = capacete ... 3 = botas; em {@link #getHeroFromArmor(LivingEntity, int)},
 * o "slot de armadura" do vanilla antigo, 0 = botas ... 3 = capacete.
 */
public class HeroTracker {
   /** Slot de armadura do 1.7.10 (0 = botas) → EquipmentSlot. */
   private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

   public static boolean isTracking(Entity entity) {
      return entity instanceof Player || entity instanceof IHeroTrackedEntity;
   }

   /** Bits 0-3: peças do mesmo herói em cada posição (0 = capacete); bit 4: alguma peça é de sobrevivência. 0 se misturar heróis. */
   public static byte getHeroSignature(ItemStack[] stacks) {
      HeroIteration prev = null;
      byte b = 0;

      for (int i = 0; i < stacks.length; i++) {
         HeroIteration iter = getHeroIterFromArmor(stacks[i]);
         if (iter != null) {
            if (prev != null && prev != iter) {
               return 0;
            }

            if (ItemHeroArmor.isSurvival(stacks[i])) {
               b = (byte)(b | 16);
            }

            b = (byte)(b | 1 << i);
            prev = iter;
         } else if (stacks[i] != null && !stacks[i].isEmpty()) {
            return 0;
         }
      }

      return prev != null ? b : 0;
   }

   public static Hero getPartialHero(Container inventory) {
      Hero hero = null;

      for (int i = 0; i < 4; i++) {
         ItemStack stack = inventory.getItem(i);
         if (!stack.isEmpty()) {
            Hero hero1 = getHeroFromArmor(stack);
            if (hero1 == null || hero != hero1 && hero != null) {
               return null;
            }

            hero = hero1;
         }
      }

      return hero;
   }

   public static Hero getHeroFromArmor(LivingEntity entity, int slot) {
      return getHeroFromArmor(entity.getItemBySlot(ARMOR_SLOTS[slot]));
   }

   public static HeroIteration getHeroIterFromArmor(LivingEntity entity, int slot) {
      return getHeroIterFromArmor(entity.getItemBySlot(ARMOR_SLOTS[slot]));
   }

   public static HeroIteration getHeroIterFromArmor(ItemStack stack) {
      return stack != null && stack.getItem() instanceof ItemHeroArmor ? ItemHeroArmor.get(stack) : null;
   }

   public static Hero getHeroFromArmor(ItemStack stack) {
      HeroIteration iter = getHeroIterFromArmor(stack);
      return iter != null ? iter.hero : null;
   }

   public static HeroIteration getHeroIter(ItemStack[] stacks, Predicate<Hero> survivalPred) {
      HeroIteration iter = null;
      for (ItemStack stack : stacks) {
         if ((iter = getHeroIterFromArmor(stack)) != null) {
            break; // port: era FiskServerUtils.nonNull(stacks), que no 1.7.10 achava a primeira peça
         }
      }

      byte sig;
      return iter == null
            || ((sig = getHeroSignature(stacks)) & 15) != iter.hero.getArmorSignature()
            || survivalPred != null && (sig & 16) != 0 && !survivalPred.test(iter.hero)
         ? null
         : iter;
   }

   public static boolean isHeroCore(ItemStack stack) {
      HeroIteration iter = getHeroIterFromArmor(stack);
      return iter != null && ((ItemHeroArmor)stack.getItem()).armorType == iter.hero.getCorePieceOfSet();
   }

   public static ItemStack getHeroCore(LivingEntity entity, Hero hero) {
      return entity.getItemBySlot(ARMOR_SLOTS[3 - hero.getCorePieceOfSet()]);
   }

   public static ItemStack getHeroCore(LivingEntity entity) {
      HeroIteration iter = iter(entity);
      return iter != null ? getHeroCore(entity, iter.hero) : ItemStack.EMPTY;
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
