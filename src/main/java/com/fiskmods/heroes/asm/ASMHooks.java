package com.fiskmods.heroes.asm;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.OptionalDouble;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.common.hero.modifier.ModifierSuperSpeed;

/**
 * Os ganchos que o coremod do original injetava no vanilla. Na 1.21 cada um vira atributo, evento ou Mixin (tabela no
 * PORTING). STUB(port): por enquanto só as contas de escala, o intervalo de cura (MixinFoodData) e a descida do speedster (MixinEntity).
 */
public class ASMHooks {
   public static float getStrengthScale(Entity entity) {
      if (DataVar.isTracking(entity)) {
         float scale = Vars.SCALE.get(entity);
         return scale > 1.0F ? (float)Math.pow((double)scale, 0.3333333333333333) : 1.0F;
      } else {
         return 1.0F;
      }
   }

   public static float getModifiedEntityScale(Entity entity) {
      return Math.max(Vars.SCALE.get(entity), 1.0F);
   }

   /** Usado pelo MixinEntity, no fim de Entity.collide. */
   public static Vec3 moveEntityStepDown(Entity entity, Vec3 movement, Vec3 collided) {
      return ModifierSuperSpeed.moveEntityStepDown(entity, movement, collided);
   }

   /** Usado pelo MixinFoodData. */
   public static int getHealRate(Player player, int rate) {
      Hero hero = HeroTracker.get(player);
      if (hero != null) {
         OptionalDouble o = hero.getEnabledModifiers(player, Modifier.REGENERATION).mapToDouble(t -> (double)t.get(PowerProperty.FACTOR).floatValue()).max();
         return o.isPresent() ? (o.getAsDouble() <= 0.0 ? Integer.MAX_VALUE : Mth.ceil((double)rate / o.getAsDouble())) : rate;
      } else {
         return rate;
      }
   }
}
