package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.Arrays;

public class ModifierWeakness extends Modifier {
   public ModifierWeakness() {
      this.setFormatting(
         e -> {
            double d = (double)(e.get(PowerProperty.FACTOR) * 100.0F - 100.0F);
            String s = "(" + e.get(PowerProperty.DAMAGE_TYPE).getLocalizedName() + ")";
            return Arrays.asList(
               SHFormatHelper.translateFormatted(
                  "attribute.modifier." + (d < 0.0 ? "take.1" : "plus.1"), new Object[]{SHFormatHelper.DECIMAL.format(d < 0.0 ? -d : d), s}
               )
            );
         }
      );
   }

   // STUB(port): comportamento ainda não portado: damageTaken
}
