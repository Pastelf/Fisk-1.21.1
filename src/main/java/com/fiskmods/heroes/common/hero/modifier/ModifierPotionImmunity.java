package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import com.fiskmods.heroes.common.data.effect.EffectRegistry;
import net.minecraft.locale.Language;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.util.Phase;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

public class ModifierPotionImmunity extends Modifier {
   public ModifierPotionImmunity() {
      this.setFormatting(
         e -> Stream.of(e.get(PowerProperty.POTION_EFFECTS))
               .map(t -> Language.getInstance().getOrDefault(EffectRegistry.byId(t).value().getDescriptionId()))
               .collect(Collectors.toList())
      );
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.START && enabled) {
         for (Integer id : entry.get(PowerProperty.POTION_EFFECTS)) {
            Holder<MobEffect> effect = EffectRegistry.byId(id);
            if (effect != null) {
               entity.removeEffect(effect);
            }
         }
      }
   }
}
