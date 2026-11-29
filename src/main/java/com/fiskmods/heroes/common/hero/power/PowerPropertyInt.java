package com.fiskmods.heroes.common.hero.power;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import java.util.Arrays;
import java.util.function.Predicate;

public class PowerPropertyInt extends PowerProperty<Integer> {
   private final Predicate<Modifier> sync;

   public PowerPropertyInt(String name, Predicate<Modifier> sync) {
      super(name, JsonType.INTEGER);
      this.sync = sync;
      this.getterFactory = PowerPropertyInt.Getter::new;
   }

   public PowerPropertyInt(String name, Modifier... sync) {
      this(name, Arrays.asList(sync)::contains);
   }

   public PowerPropertyInt(String name, boolean sync) {
      this(name, t -> true);
   }

   public PowerPropertyInt(String name) {
      this(name, false);
   }

   @Override
   public void onRegister(Modifier modifier, PathJoiner key) {
      this.registerRule(key, this.sync.test(modifier));
   }

   public static class Getter extends PropertyGetter<Integer> {
      private Rule<Float> rule;

      public Getter(ModifierEntry entry, PathJoiner key, Integer value) {
         super(entry, key, value);
      }

      protected Integer init(ModifierEntry entry, PathJoiner key, Integer value) {
         this.rule = this.getRule(key);
         return super.init(entry, key, value);
      }

      public Integer get() {
         return Math.round((float)this.value.intValue() * this.rule.get());
      }
   }
}
