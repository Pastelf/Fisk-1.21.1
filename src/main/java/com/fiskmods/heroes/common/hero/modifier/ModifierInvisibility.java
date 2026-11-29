package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;

public class ModifierInvisibility extends Modifier {
   public static final String KEY = "INVISIBILITY";

   public ModifierInvisibility() {
      this.setIcon(new ModifierIcon(t -> Vars.INVISIBLE.get(t), 4, 0));
   }

   // STUB(port): comportamento ainda não portado: onUpdate
}
