package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.common.hero.power.PowerProperty;

public class ModifierThorns extends Modifier {
   public ModifierThorns() {
      this.setFormatting("power.property.generic.percent", PowerProperty.FACTOR, t -> SHFormatHelper.DECIMAL.format((double)(t * 100.0F)));
   }

   // STUB(port): comportamento ainda não portado: damageTaken
}
