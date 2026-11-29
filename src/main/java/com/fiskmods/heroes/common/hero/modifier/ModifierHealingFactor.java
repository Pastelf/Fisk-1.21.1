package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.common.hero.power.PowerProperty;

public class ModifierHealingFactor extends Modifier {
   public ModifierHealingFactor() {
      this.setFormatting("power.property.delay", PowerProperty.DELAY, t -> SHFormatHelper.DECIMAL.format((double)((float)t.intValue() / 20.0F)));
   }

   // STUB(port): comportamento ainda não portado: onUpdate
}
