package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;

public class ModifierSlowMotion extends Modifier {
   public static final String KEY = "SLOW_MOTION";

   public ModifierSlowMotion() {
      this.setIcon(new ModifierIcon(t -> Vars.SLOW_MOTION.get(t), 2, 0));
   }

   // STUB(port): comportamento ainda não portado: onUpdate
}
