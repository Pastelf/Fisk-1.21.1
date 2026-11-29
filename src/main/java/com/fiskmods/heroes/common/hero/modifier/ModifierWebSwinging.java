package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;

public class ModifierWebSwinging extends Modifier {
   public static final String KEY = "WEB_SWINGING";

   public ModifierWebSwinging() {
      this.setIcon(new ModifierIcon(t -> Vars.WEB_SWINGING.get(t), 7, 0));
   }

   // STUB(port): comportamento ainda não portado: onScrollWheel, onUpdate
}
