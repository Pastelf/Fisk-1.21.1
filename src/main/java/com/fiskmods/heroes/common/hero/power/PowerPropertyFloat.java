package com.fiskmods.heroes.common.hero.power;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import java.util.Arrays;
import java.util.function.Predicate;

public class PowerPropertyFloat extends PowerProperty<Float> {
   private final Predicate<Modifier> sync;

   public PowerPropertyFloat(String name, Predicate<Modifier> sync) {
      super(name, JsonType.FLOAT);
      this.sync = sync;
      this.getterFactory = PowerPropertyFloat.Getter::new;
   }

   public PowerPropertyFloat(String name, Modifier... sync) {
      this(name, Arrays.asList(sync)::contains);
   }

   public PowerPropertyFloat(String name, boolean sync) {
      this(name, t -> true);
   }

   public PowerPropertyFloat(String name) {
      this(name, false);
   }

   @Override
   public void onRegister(Modifier modifier, PathJoiner key) {
      this.registerRule(key, this.sync.test(modifier));
   }

   public static class Getter extends PropertyGetter<Float> {
      private Rule<Float> rule;

      public Getter(ModifierEntry entry, PathJoiner key, Float value) {
         super(entry, key, value);
      }

      protected Float init(ModifierEntry entry, PathJoiner key, Float value) {
         this.rule = this.getRule(key);
         return super.init(entry, key, value);
      }

      public Float get() {
         return this.value * this.rule.get();
      }
   }
}
