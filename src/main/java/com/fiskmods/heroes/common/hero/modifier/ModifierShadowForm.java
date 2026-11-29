package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;

public class ModifierShadowForm extends Modifier {
   public static final String KEY = "SHADOWFORM";

   public ModifierShadowForm() {
      this.setIcon(new ModifierIcon(t -> Vars.SHADOWFORM.get(t), 6, 0));
   }

   // STUB(port): comportamento ainda não portado: onUpdate, canTakeDamage, damageTaken, damageDealt, isActive
}
