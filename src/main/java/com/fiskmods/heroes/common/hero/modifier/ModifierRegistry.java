package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.registry.FiskSimpleRegistry;

public class ModifierRegistry extends FiskSimpleRegistry<Modifier> {
   public ModifierRegistry() {
      super("fiskheroes", null);
   }

   public void putObject(String key, Modifier value) {
      super.putObject(key, value);

      for (PowerProperty prop : value.getProperties().keySet()) {
         prop.onRegister(value, new PathJoiner('.').add(value.getName()).add(prop.name));
      }
   }
}
