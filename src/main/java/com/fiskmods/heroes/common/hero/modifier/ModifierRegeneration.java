package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.Arrays;

public class ModifierRegeneration extends Modifier {
   public ModifierRegeneration() {
      this.setFormatting(
         e -> {
            float f = e.get(PowerProperty.FACTOR) * 100.0F - 100.0F;
            return Arrays.asList(
               SHFormatHelper.translateFormatted(
                     "attribute.modifier." + (f < 0.0F ? "take.1" : "plus.1"),
                     new Object[]{SHFormatHelper.DECIMAL.format(f < 0.0F ? (double)(-f) : (double)f), ""}
                  )
                  .trim()
            );
         }
      );
   }
}
