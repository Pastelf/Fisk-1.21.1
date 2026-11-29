package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.Arrays;

public class ModifierSizeManipulation extends Modifier {
   public static final String KEY = "SIZE_MANIPULATION";

   public ModifierSizeManipulation() {
      this.setFormatting(
         e -> {
            float min = e.get(PowerProperty.MIN_SIZE);
            float max = e.get(PowerProperty.MAX_SIZE);
            return Arrays.asList(
               SHFormatHelper.translateFormatted(
                  "power.property.scale", new Object[]{SHFormatHelper.DECIMAL.format((double)min), SHFormatHelper.DECIMAL.format((double)max)}
               )
            );
         }
      );
   }

   // STUB(port): comportamento ainda não portado: onUpdate, getHealthScale, onScrollWheel, canTakeDamage, damageDealt
}
