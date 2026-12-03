package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.Phase;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.LivingEntity;

/** A intangibilidade (Visão, Caçador de Marte...): o intangibility_timer, que deixa o traje meio transparente. */
public class ModifierIntangibility extends Modifier {
   public static final String KEY = "INTANGIBILITY";

   public ModifierIntangibility() {
      this.setIcon(new ModifierIcon(t -> Vars.INTANGIBLE.get(t), 3, 0));
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         boolean flag = Vars.INTANGIBLE.get(entity);
         if (flag) {
            flag = this.isActive(entity);
            // STUB(port): atravessar blocos (entity.noClip = flag) e não se afogar (setAir + 1) entram com o phasing
            // (o CTEntity, noClipCollide), que precisa de um Mixin no movimento.
         }

         SHHelper.incr(Vars.INTANGIBILITY_TIMER, entity, 10.0F, flag);
         if (entity.level().isClientSide && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
            boolean flag1 = hero.isKeyPressed(entity, "INTANGIBILITY");
            Vars.INTANGIBLE.set(entity, flag1).sync();
            if (flag != flag1) {
               FiskHeroes.proxy.reloadRenderers(); // Port: era SHClientUtils.reloadRenderers()
            }
         }
      }
   }

   @Override
   public boolean isActive(LivingEntity entity) {
      return !StatusEffect.has(entity, StatEffect.PHASE_SUPPRESSANT) && Rule.ALLOW_INTANGIBILITY.getHero(entity);
   }

   // STUB(port): canTakeDamage e damageDealt (imune e sem bater enquanto intangível) entram com o phasing.
}
