package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.config.Rule;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;

public class ModifierMetalSkin extends Modifier {
   public static final int WATER_COOLING_TICKS = 30;
   public static final int AIR_COOLING_TICKS = 300;
   public static final short COOLDOWN_TICKS = 200;

   public static enum HeatSource implements Function<Entity, Integer> {
      LAVA(Rule.TICKS_METALSKIN_LAVA),
      HEAT_GUN(Rule.TICKS_METALSKIN_HEATGUN),
      BLAZE_ARROW(Rule.TICKS_METALSKIN_BLAZEARROW);

      private final Function<Entity, Integer> ticks;

      private HeatSource(Function<Entity, Integer> func) {
         this.ticks = func;
      }

      private HeatSource(Rule<Integer> rule) {
         this(t -> rule.get());
      }

      public Integer apply(Entity t) {
         return this.ticks.apply(t);
      }

   // STUB(port): comportamento ainda não portado: applyHeat, applyHeatWithNotify
}

   // STUB(port): comportamento ainda não portado: onUpdateGlobal, applyHeat
}
