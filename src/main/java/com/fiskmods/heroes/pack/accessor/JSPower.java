package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.mapper.Accessor;

@Accessor
public class JSPower {
   private final Power power;

   private JSPower(Power power) {
      this.power = power;
   }

   public static JSPower wrap(Power power) {
      return new JSPower(power);
   }

   @Accessor.Desc("Gets the registry name of this power.")
   public String name() {
      return this.power.getName();
   }

   @Override
   public String toString() {
      return this.name();
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof String ? ((String)obj).equals(this.name()) : false;
   }
}
