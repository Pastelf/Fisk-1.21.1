package com.fiskmods.heroes.util;

import com.google.common.base.Strings;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Utilitários gerais do núcleo.
 * STUB(port): só os métodos que o sistema de DataVars usa; o resto (cerca de 650 linhas) entra aos poucos.
 */
public class SHHelper {
   /** Armadura na ordem das peças do traje: capacete, peitoral, calça, botas. */
   public static ItemStack[] getEquipment(LivingEntity entity) {
      return new ItemStack[]{
         entity.getItemBySlot(EquipmentSlot.HEAD), entity.getItemBySlot(EquipmentSlot.CHEST), entity.getItemBySlot(EquipmentSlot.LEGS), entity.getItemBySlot(EquipmentSlot.FEET)
      };
   }

   public static ItemStack[] getEquipment(Container inventory, int slotOffset) {
      return new ItemStack[]{
         inventory.getItem(slotOffset), inventory.getItem(slotOffset + 1), inventory.getItem(slotOffset + 2), inventory.getItem(slotOffset + 3)
      };
   }

   public static void incr(DataVar<Float> data, Entity entity, float ticksIncr, float ticksDecr, boolean incr, boolean decr) {
      float f = data.get(entity);
      if (incr && f < 1.0F) {
         data.incr(entity, 1.0F / ticksIncr);
      } else if (decr && f > 0.0F) {
         data.incr(entity, -1.0F / ticksDecr);
      }

      data.clamp(entity, 0.0F, 1.0F);
   }

   public static void incr(DataVar<Float> data, Entity entity, float ticks, boolean incr, boolean decr) {
      incr(data, entity, ticks, ticks, incr, decr);
   }

   public static void incr(DataVar<Float> data, Entity entity, float ticksIncr, float ticksDecr, boolean condition) {
      incr(data, entity, ticksIncr, ticksDecr, condition, !condition);
   }

   public static void incr(DataVar<Float> data, Entity entity, float ticks, boolean condition) {
      incr(data, entity, ticks, ticks, condition);
   }

   public static boolean hasMaskToggle(Entity entity, HeroIteration iter) {
      return iter != null && !iter.disableMask && entity instanceof LivingEntity && iter.hero.hasProperty((LivingEntity)entity, Hero.Property.MASK_TOGGLE);
   }

   public static void dispatchSound(LivingEntity entity, SoundTrigger trigger, Modifier... modifiers) {
      if (entity.level().isClientSide) {
         Hero hero = HeroTracker.get(entity);
         if (hero != null) {
            if (modifiers.length == 1) {
               hero.dispatchSound(entity, trigger, modifiers[0]);
            } else {
               hero.dispatchSound(entity, trigger, modifiers);
            }
         }
      }
   }

   public static boolean shouldStayInvisible(LivingEntity entity) {
      return entity.hasEffect(MobEffects.INVISIBILITY) || StatusEffect.has(entity, StatEffect.STEALTH) || Vars.INVISIBLE.get(entity) || Vars.SHADOWFORM.get(entity);
   }

   public static ItemStack[] getEquippedWeapons(LivingEntity entity, Hero hero) {
      ItemStack stack = HeroTracker.getHeroCore(entity, hero);
      return stack != null ? ItemHeroArmor.getWeapons(stack) : null;
   }

   /** Port: a mão vazia era null na 1.7.10; aqui é ItemStack.EMPTY. */
   public static boolean canEquipWeapon(LivingEntity entity, Hero hero) {
      ItemStack[] weapons = getEquippedWeapons(entity, hero);
      if (weapons != null && weapons.length > 0 && !hero.getWeaponStacks().isEmpty()) {
         ItemStack held = entity.getMainHandItem();
         if (hero.getWeaponStacks().size() == 1) {
            return weapons[0] != null ? held.isEmpty() : !held.isEmpty() && hero.getWeaponStacks().isValid(0, held);
         } else {
            return held.isEmpty() || hero.isValidWeapon(held);
         }
      } else {
         return false;
      }
   }

   public static float getDefaultScale(LivingEntity entity, Hero hero) {
      if (hero != null) {
         float defScale = hero.getDefaultScale(entity);
         if (hero.hasEnabledModifier(entity, Modifier.SHAPE_SHIFTING)) {
            float f = Vars.SHAPE_SHIFT_TIMER.get(entity);
            String disguise = Vars.DISGUISE.get(entity);
            String from = Vars.SHAPE_SHIFTING_FROM.get(entity);
            String to = Vars.SHAPE_SHIFTING_TO.get(entity);
            if (Strings.isNullOrEmpty(from) && Strings.isNullOrEmpty(to) && Strings.isNullOrEmpty(disguise)) {
               return defScale;
            } else if (!Strings.isNullOrEmpty(from) && !Strings.isNullOrEmpty(to)) {
               return 1.0F;
            } else {
               if (!Strings.isNullOrEmpty(from) && Strings.isNullOrEmpty(to)) {
                  f = 1.0F - f;
               }

               return FiskMath.lerp(1.0F, defScale, f);
            }
         } else {
            return defScale;
         }
      } else {
         return 1.0F;
      }
   }
}
