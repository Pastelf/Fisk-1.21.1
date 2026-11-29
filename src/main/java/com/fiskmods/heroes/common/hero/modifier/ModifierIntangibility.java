package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;

public class ModifierIntangibility extends Modifier {
   public static final String KEY = "INTANGIBILITY";

   public ModifierIntangibility() {
      this.setIcon(new ModifierIcon(t -> Vars.INTANGIBLE.get(t), 3, 0));
   }

   // STUB(port): comportamento ainda não portado: onUpdate, canTakeDamage, damageDealt, isActive
}
