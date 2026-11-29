package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.common.hero.power.PowerProperty;

public class ModifierFireResistance extends Modifier {
   public ModifierFireResistance() {
      this.setFormatting("power.property.generic.time", PowerProperty.DURATION, t -> SHFormatHelper.DECIMAL.format((double)((float)t.intValue() / 20.0F)));
   }

   // STUB(port): comportamento ainda não portado: onUpdate, onRemoved
}
