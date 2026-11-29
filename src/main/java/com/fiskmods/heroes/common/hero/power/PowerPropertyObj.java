package com.fiskmods.heroes.common.hero.power;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.common.hero.power.prop.IPowerProperty;

public abstract class PowerPropertyObj<T extends IPowerProperty> extends PowerProperty<T> {
   public PowerPropertyObj(String name, JsonType type) {
      super(name, type);
      this.getterFactory = PowerPropertyObj.Getter::new;
   }

   private static class Getter<T extends IPowerProperty<T>> extends PropertyGetter<T> {
      public Getter(ModifierEntry entry, PathJoiner key, T value) {
         super(entry, key, value);
      }

      protected T init(ModifierEntry entry, PathJoiner key, T value) {
         return (T)value.init(entry, key, this::getRule);
      }
   }
}
