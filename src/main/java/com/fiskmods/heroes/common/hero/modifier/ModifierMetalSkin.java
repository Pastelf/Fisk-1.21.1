package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * A pele de metal (Colosso, Cidadão de Aço...): esquenta com fontes de calor (metal_heat) e esfria na água e no ar.
 * STUB(port): o esfriar e esquentar no tick (onUpdateGlobal: água, ar, lava, partículas e sons) entra com o resto do
 * Metal Skin; por enquanto só o calor dos danos (applyHeat, usado pelo HEAT_TRANSFER dos perfis de dano).
 */
public class ModifierMetalSkin extends Modifier {
   public static final int WATER_COOLING_TICKS = 30;
   public static final int AIR_COOLING_TICKS = 300;
   public static final short COOLDOWN_TICKS = 200;

   public static void applyHeat(LivingEntity entity, Function<Entity, Integer> source, boolean withNotify) {
      if (Modifier.METAL_SKIN.test(entity) && Vars.METAL_HEAT.get(entity) < 1.0F) {
         float f = Vars.METAL_HEAT.get(entity) + 1.0F / (float)source.apply(entity).intValue();
         if (Vars.METAL_HEAT.set(entity, f).success()
            && (withNotify || f >= 1.0F && Vars.METAL_HEAT_COOLDOWN.get(entity) == 0)
            && entity instanceof Player) {
            Vars.METAL_HEAT.sync(entity);
         }
      }
   }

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

      public void applyHeat(LivingEntity entity) {
         ModifierMetalSkin.applyHeat(entity, this, false);
      }

      public void applyHeatWithNotify(LivingEntity entity) {
         ModifierMetalSkin.applyHeat(entity, this, true);
      }

      public void applyHeat(Entity entity) {
         if (entity instanceof LivingEntity living) {
            this.applyHeat(living);
         }
      }

      @Override
      public Integer apply(Entity t) {
         return this.ticks.apply(t);
      }
   }
}
