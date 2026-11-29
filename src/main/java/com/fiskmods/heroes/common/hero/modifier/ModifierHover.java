package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;

public class ModifierHover extends Modifier {
   public static final String KEY = "HOVER";

   public ModifierHover() {
      this.setIcon(new ModifierIcon(t -> Vars.HOVERING.get(t), 5, 0));
   }

   // STUB(port): comportamento ainda não portado: onUpdate
}
