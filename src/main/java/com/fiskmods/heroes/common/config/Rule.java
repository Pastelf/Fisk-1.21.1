package com.fiskmods.heroes.common.config;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskRegistryNumerical;
import java.util.function.BiFunction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;

public class Rule<T> extends FiskRegistryEntry<Rule<?>> implements BiFunction<Entity, Hero, T> {
   public static final FiskRegistryNumerical<Rule<?>> REGISTRY = new FiskRegistryNumerical<>("fiskheroes", null);
   public static final Rule<Boolean> ALLOW_INTANGIBILITY = new Rule<>(true, true);
   public static final Rule<Boolean> ALLOW_QR = new Rule<>(true, true);
   public static final Rule<Boolean> ALLOW_SENTRYMODE = new Rule<>(true, true);
   public static final Rule<Boolean> DURABILITY_SCALED_PROT = new Rule<>(false, true);
   public static final Rule<Float> DAMAGE_REDUCTION_BASELINE = new Rule<>(75.0F, true);
   public static final Rule<Float> DAMAGE_REDUCTION_FACTOR = new Rule<>(1.3F, true);
   public static final Rule<Float> DMGMULT_ARROW = new Rule<>(1.25F);
   public static final Rule<Float> DMGMULT_BERETTA93R = new Rule<>(0.8F);
   public static final Rule<Float> DMGMULT_BULLET = new Rule<>(1.0F);
   public static final Rule<Float> DMGMULT_DESERTEAGLE = new Rule<>(1.2F);
   public static final Rule<Float> DMGMULT_LASERBOLT = new Rule<>(1.0F);
   public static final Rule<Float> DMG_COLDGUN = new Rule<>(7.0F);
   public static final Rule<Float> DMG_ENERGYCHARGEBONUS = new Rule<>(4.0F);
   public static final Rule<Float> DMG_FIREBALLARROW = new Rule<>(6.0F);
   public static final Rule<Float> DMG_HEATGUN = new Rule<>(5.0F);
   public static final Rule<Float> DMG_QR_SUFFOCATE = new Rule<>(2.0F);
   public static final Rule<Float> DMG_SNAKE = new Rule<>(3.0F);
   public static final Rule<Float> RADIUS_EXPLOSIVEARROW = new Rule<>(1.999F);
   public static final Rule<Float> RADIUS_FIREBALLARROW = new Rule<>(2.5F);
   public static final Rule<Float> RANGE_BERETTA93R = new Rule<>(75.0F, true);
   public static final Rule<Float> RANGE_COLDGUN = new Rule<>(32.0F, true);
   public static final Rule<Float> RANGE_DESERTEAGLE = new Rule<>(75.0F, true);
   public static final Rule<Float> RANGE_HEATGUN = new Rule<>(32.0F, true);
   public static final Rule<Float> RECOIL_BERETTA93R = new Rule<>(0.4F, true);
   public static final Rule<Float> RECOIL_DESERTEAGLE = new Rule<>(0.7F, true);
   public static final Rule<Float> SPREAD_BERETTA93R = new Rule<>(1.2F, true);
   public static final Rule<Float> SPREAD_DESERTEAGLE = new Rule<>(1.0F, true);
   public static final Rule<Float> VELMULT_ARROW = new Rule<>(2.5F, true);
   public static final Rule<Integer> AMMO_BERETTA93R = new Rule<>(15, true);
   public static final Rule<Integer> AMMO_DESERTEAGLE = new Rule<>(8, true);
   public static final Rule<Integer> COOLDOWN_BERETTA93R = new Rule<>(20, true);
   public static final Rule<Integer> COOLDOWN_CHRONOSRIFLE = new Rule<>(20, true);
   public static final Rule<Integer> COOLDOWN_COLDGUN = new Rule<>(20, true);
   public static final Rule<Integer> COOLDOWN_RIPSGUN = new Rule<>(5, true);
   public static final Rule<Integer> COOLDOWN_DESERTEAGLE = new Rule<>(8, true);
   public static final Rule<Integer> TICKS_CACTUSHEALRATE = new Rule<>(5);
   public static final Rule<Integer> TICKS_CACTUSLIFESPAN = new Rule<>(600);
   public static final Rule<Integer> TICKS_COLDGUN = new Rule<>(60);
   public static final Rule<Integer> TICKS_PHANTOMARROW = new Rule<>(1800);
   public static final Rule<Integer> TICKS_QRTIMER = new Rule<>(1200, true);
   public static final Rule<Integer> TICKS_TUTRIDIUMARROW = new Rule<>(300);
   public static final Rule<Integer> TICKS_RELOAD_BERETTA93R = new Rule<>(16, true);
   public static final Rule<Integer> TICKS_RELOAD_DESERT_EAGLE = new Rule<>(16, true);
   public static final Rule<Integer> TICKS_METALSKIN_BLAZEARROW = new Rule<>(4, true);
   public static final Rule<Integer> TICKS_METALSKIN_HEATGUN = new Rule<>(170, true);
   public static final Rule<Integer> TICKS_METALSKIN_LAVA = new Rule<>(120, true);
   public final T defaultValue;
   public final boolean requiresClientSync;

   public static void register(String key, Rule value) {
      REGISTRY.putObject(key, value);
   }

   public static Rule getFromName(String key) {
      return REGISTRY.getObject(key);
   }

   public static String getNameFor(Rule value) {
      return REGISTRY.getNameForObject(value);
   }

   public Rule(T defaultVal, boolean sync) {
      this.defaultValue = defaultVal;
      this.requiresClientSync = sync;
   }

   public Rule(T defaultVal) {
      this(defaultVal, false);
   }

   /** Port: o original usava CommandBase.parse* (com o ICommandSender para as mensagens de erro); o comando vira Brigadier na Fase 6. */
   public T parse(String s) throws NumberFormatException {
      if (this.ofType(Integer.class)) {
         return (T)(Object)Integer.parseInt(s);
      } else if (this.ofType(Boolean.class)) {
         if (!s.equals("true") && !s.equals("false")) {
            throw new NumberFormatException(s);
         }
         return (T)(Object)Boolean.parseBoolean(s);
      } else if (this.ofType(Double.class)) {
         return (T)(Object)Double.parseDouble(s);
      } else {
         return (T)(this.ofType(Float.class) ? (Object)Float.parseFloat(s) : null);
      }
   }

   public T add(T value, T amount) {
      if (this.ofType(Integer.class)) {
         return (T)(Object)((Integer)value + (Integer)amount); // port: precedência dos casts corrigida (decompilador)
      } else if (this.ofType(Double.class)) {
         return (T)(Object)((Double)value + (Double)amount); // port: precedência dos casts corrigida (decompilador)
      } else if (this.ofType(Float.class)) {
         return (T)(Object)((Float)value + (Float)amount); // port: precedência dos casts corrigida (decompilador)
      } else {
         throw new ClassCastException();
      }
   }

   public T mult(T value, T factor) {
      if (this.ofType(Integer.class)) {
         return (T)(Object)((Integer)value * (Integer)factor); // port: precedência dos casts corrigida (decompilador)
      } else if (this.ofType(Double.class)) {
         return (T)(Object)((Double)value * (Double)factor); // port: precedência dos casts corrigida (decompilador)
      } else if (this.ofType(Float.class)) {
         return (T)(Object)((Float)value * (Float)factor); // port: precedência dos casts corrigida (decompilador)
      } else {
         throw new ClassCastException();
      }
   }

   public T clamp(T value, T min, T max) {
      if (this.ofType(Integer.class)) {
         return (T)(Object)Mth.clamp((Integer)value, (Integer)min, (Integer)max);
      } else if (this.ofType(Double.class)) {
         return (T)(Object)Mth.clamp((Double)value, (Double)min, (Double)max);
      } else if (this.ofType(Float.class)) {
         return (T)(Object)Mth.clamp((Float)value, (Float)min, (Float)max);
      } else {
         throw new ClassCastException();
      }
   }

   public T get() {
      return RuleHandler.getGlobal().get(this);
   }

   public T get(LivingEntity entity, Hero hero) {
      T obj = this.get();
      if (entity != null && hero != null) {
         if (this.ofType(Float.class)) {
            return (T)(Object)((Number)hero.modifyRuleValue(entity, this, obj)).floatValue();
         }

         if (this.ofType(Integer.class)) {
            return (T)(Object)((Number)hero.modifyRuleValue(entity, this, obj)).intValue();
         }

         if (this.ofType(Boolean.class)) {
            return (T)(Boolean)hero.modifyRuleValue(entity, this, obj);
         }
      }

      return obj;
   }

   public T get(LivingEntity entity, HeroIteration iter) {
      return this.get(entity, iter != null ? iter.hero : null);
   }

   public T getHero(LivingEntity entity) {
      return this.get(entity, entity != null ? HeroTracker.get(entity) : null);
   }

   public T get(Entity entity, Hero hero) {
      return entity instanceof LivingEntity ? this.get((LivingEntity)entity, hero) : this.get();
   }

   public T get(Entity entity, HeroIteration iter) {
      return this.get(entity, iter != null ? iter.hero : null);
   }

   public T getHero(Entity entity) {
      return this.get(entity, HeroTracker.get(entity));
   }

   public boolean ofType(Class clazz) {
      return clazz.isInstance(this.defaultValue);
   }

   public Class<T> getType() {
      return (Class<T>)this.defaultValue.getClass();
   }

   public T apply(Entity t, Hero u) {
      return this.get(t, u);
   }

   public static void init() {
      REGISTRY.registerAll(Rule.class, Rule.class);
      GriefRules.register();
   }
}
