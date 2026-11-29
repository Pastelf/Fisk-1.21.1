package com.fiskmods.heroes.common.hero.augment;

import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;

public class AugmentEntry {
   public final ArmorAttribute attribute;
   public final int index;
   public final int min;
   public final int max;

   public AugmentEntry(ArmorAttribute attribute, int index, int min, int max) {
      this.attribute = attribute;
      this.index = index;
      this.min = min;
      this.max = max;
   }

   public AugmentEntry(ArmorAttribute attribute, int index, float[] range) {
      this(attribute, index, (int)range[0], (int)range[1]);
   }
}
