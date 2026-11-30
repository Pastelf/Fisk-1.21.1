package com.fiskmods.heroes.common.predicate;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

@SuppressWarnings({"rawtypes", "unchecked"})
public class SHPredicates {
   public static final Map<Class, Map<String, Predicate>> METHODS = new HashMap<>();
   public static final String AND = " && ";
   public static final Predicate<LivingEntity> EMPTY_HAND = t -> t.getMainHandItem().isEmpty();
   public static final Predicate<Entity> IS_FLYING = t -> t instanceof Player && ((Player)t).getAbilities().flying;
   public static final Predicate<Entity> IS_INTANGIBLE = t -> Vars.INTANGIBLE.get(t)
         && (!(t instanceof LivingEntity) || Modifier.INTANGIBILITY.isActive((LivingEntity)t));
   public static final DataPredicate ABSOLUTE_INTANGIBILITY = (e, h) -> h != null
         && h.hero.getEnabledModifier(e, Modifier.INTANGIBILITY, PowerProperty.IS_ABSOLUTE.isValue(true)) != null;
   public static final DataPredicate GLIDING_FLIGHT_ANY = (e, h) -> h != null
         && h.hero.getEnabledModifier(e, Modifier.GLIDING, PowerProperty.IS_POWERED.isValue(true)) != null;
   public static final DataPredicate GLIDING_FLIGHT = (e, h) -> h != null
         && h.hero.getEnabledModifier(e, Modifier.GLIDING, PowerProperty.IS_POWERED.isValue(true).and(PowerProperty.IS_CONTROLLED.isValue(false))) != null;
   public static final DataPredicate GLIDING_FLIGHT2 = (e, h) -> h != null
         && h.hero.getEnabledModifier(e, Modifier.GLIDING, PowerProperty.IS_POWERED.isValue(true).and(PowerProperty.IS_CONTROLLED.isValue(true))) != null;
   public static final DataPredicate TENTACLES_CLIMBING = (e, h) -> h != null
         && h.hero.getEnabledModifier(e, Modifier.TENTACLES, t -> t.get(PowerProperty.CLIMBING).minAnchors > -1) != null;
   public static final DataPredicate WEB_SWINGING_ANY = Modifier.WEB_SWINGING.or(Modifier.WEB_ZIP);
   public static final DataPredicate CAN_USE_TREADMILL = (e, h) -> h != null
         && h.hero.getEnabledModifier(e, Modifier.SUPER_SPEED, PowerProperty.CAN_USE_TREADMILL.isValue(true)) != null;

   public static Predicate<LivingEntity> isHolding(Item item) {
      return t -> t.getMainHandItem().getItem() == item;
   }

   public static Predicate<Entity> isHolding(Class<?> c) {
      return t -> t instanceof LivingEntity && c.isInstance(((LivingEntity)t).getMainHandItem().getItem());
   }

   public static Predicate<Entity> entityPred(Predicate<LivingEntity> p) {
      return t -> t instanceof LivingEntity && p.test((LivingEntity)t);
   }

   public static Predicate<Entity> heroPred(Predicate<Hero> p) {
      return t -> {
         Hero hero = HeroTracker.get(t);
         return hero != null && p.test(hero);
      };
   }

   public static <T> Predicate<T> forInput(Class<T> clazz, String input) {
      String[] astring = input.split(" && ");
      Predicate<T> pred = t -> true;

      for (String s : astring) {
         boolean inverted;
         for (inverted = false; s.startsWith("!"); inverted = !inverted) {
            s = s.substring(1);
         }

         Predicate<T> p = getHook(clazz, s);
         if (p != null) {
            if (inverted) {
               p = p.negate();
            }

            pred = pred.and(p);
         }
      }

      return pred;
   }

   public static <T> void addHook(String key, Class<T> clazz, Predicate<T> p) {
      getHooks(clazz).put(key, p);
   }

   public static Map<String, Predicate> getHooks(Class clazz) {
      return METHODS.computeIfAbsent(clazz, k -> new HashMap<>());
   }

   public static Predicate getHook(Class clazz, String key) {
      Predicate p = getHooks(clazz).get(key);
      return p == null ? t -> false : p;
   }

   // STUB(port): register() (hooks isHeroArmor, hasTab, fromMod_*) entra junto com os itens de traje
}
