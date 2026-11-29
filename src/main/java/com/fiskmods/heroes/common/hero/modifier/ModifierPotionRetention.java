package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import com.fiskmods.heroes.common.data.effect.EffectRegistry;
import net.minecraft.locale.Language;

public class ModifierPotionRetention extends Modifier {
   public ModifierPotionRetention() {
      this.setFormatting(
         e -> Stream.of(e.get(PowerProperty.POTION_EFFECTS))
               .map(t -> Language.getInstance().getOrDefault(EffectRegistry.byId(t).value().getDescriptionId()))
               .collect(Collectors.toList())
      );
   }

   // STUB(port): comportamento ainda não portado: onUpdate
}
