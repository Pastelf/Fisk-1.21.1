package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.common.hero.power.PowerProperty;

public class ModifierChargedPunch extends Modifier {
   public static final String KEY = "CHARGED_PUNCH";

   public ModifierChargedPunch() {
      this.setFormatting("power.property.charge_time", PowerProperty.CHARGE_TIME, t -> SHFormatHelper.DECIMAL.format((double)((float)t.intValue() / 20.0F)));
   }

   // STUB(port): comportamento ainda não portado: onUpdate, damageDealt
}
