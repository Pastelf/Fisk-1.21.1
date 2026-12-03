package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.Phase;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.LivingEntity;

/** A forma de sombra (Obsidian, Anti-Monitor): o herói fica invisível e o shadowform_timer apaga o traje. */
public class ModifierShadowForm extends Modifier {
   public static final String KEY = "SHADOWFORM";

   public ModifierShadowForm() {
      this.setIcon(new ModifierIcon(t -> Vars.SHADOWFORM.get(t), 6, 0));
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean flag = Vars.SHADOWFORM.get(entity);
         if (enabled) {
            if (entity.level().isClientSide && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
               boolean flag1 = hero.isKeyPressed(entity, "SHADOWFORM");
               Vars.SHADOWFORM.set(entity, flag1).sync();
               if (flag != flag1) {
                  FiskHeroes.proxy.reloadRenderers(); // Port: era SHClientUtils.reloadRenderers()
               }
            }

            if (flag) {
               entity.clearFire();
               // STUB(port): quem tem a visão do Caçador de Marte (SHHelper.canPlayerSeeMartianInvis) ainda vê o herói.
               entity.setInvisible(true);
            }
         }

         SHHelper.incr(Vars.SHADOWFORM_TIMER, entity, 5.0F, flag);
      }
   }

   @Override
   public boolean isActive(LivingEntity entity) {
      return !StatusEffect.has(entity, StatEffect.PHASE_SUPPRESSANT);
   }

   // STUB(port): canTakeDamage, damageTaken e damageDealt (o dano na forma de sombra) entram com o phasing.
}
