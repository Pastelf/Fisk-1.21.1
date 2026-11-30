package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.Phase;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.LivingEntity;

/** A lâmina (Agent Liberty, Arraia Negra...): o blade_timer abre e fecha a lâmina em 8 ticks, e sem toggle ela segue a tecla. */
public class ModifierBlade extends Modifier {
   public static final String KEY = "BLADE";

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         SHHelper.incr(Vars.BLADE_TIMER, entity, 8.0F, Vars.BLADE.get(entity));
         if (enabled && entity.level().isClientSide && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
            Vars.BLADE.set(entity, hero.isKeyPressed(entity, "BLADE")).sync();
         }
      }
   }
}
