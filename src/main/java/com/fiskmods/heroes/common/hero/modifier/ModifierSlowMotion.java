package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.Phase;
import net.minecraft.world.entity.LivingEntity;

public class ModifierSlowMotion extends Modifier {
   public static final String KEY = "SLOW_MOTION";

   public ModifierSlowMotion() {
      this.setIcon(new ModifierIcon(t -> Vars.SLOW_MOTION.get(t), 2, 0));
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled && entity.level().isClientSide && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)
         )
       {
         Vars.SLOW_MOTION.set(entity, hero.isKeyPressed(entity, "SLOW_MOTION")).sync();
      }
   }
}
