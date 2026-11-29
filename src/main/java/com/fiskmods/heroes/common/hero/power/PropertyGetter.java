package com.fiskmods.heroes.common.hero.power;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class PropertyGetter<T> {
   protected final T value;
   public static final Rule<Float> CONST_1 = new Rule<Float>(1.0F) {
      public Float get() {
         return 1.0F;
      }

      public Float get(Entity entity, Hero hero) {
         return 1.0F;
      }

      public Float get(Entity entity, HeroIteration iter) {
         return 1.0F;
      }

      public Float get(LivingEntity entity, Hero hero) {
         return 1.0F;
      }

      public Float get(LivingEntity entity, HeroIteration iter) {
         return 1.0F;
      }

      public Float getHero(Entity entity) {
         return 1.0F;
      }

      public Float getHero(LivingEntity entity) {
         return 1.0F;
      }
   };

   public PropertyGetter(ModifierEntry entry, PathJoiner key, T value) {
      this.value = this.init(entry, key, value);
   }

   protected T init(ModifierEntry entry, PathJoiner key, T value) {
      return value;
   }

   public T get() {
      return this.value;
   }

   protected Rule<Float> getRule(PathJoiner key) {
      String s = key.toString();
      return Rule.REGISTRY.containsKey(s) ? (Rule)Rule.REGISTRY.getObject(s) : CONST_1;
   }

   @Override
   public String toString() {
      return String.valueOf(this.value);
   }
}
