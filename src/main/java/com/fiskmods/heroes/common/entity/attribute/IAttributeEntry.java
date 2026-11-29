package com.fiskmods.heroes.common.entity.attribute;

public interface IAttributeEntry extends Comparable<IAttributeEntry> {
   ArmorAttribute getAttribute();

   double value();

   int operator();

   default double diff() {
      return 0.0;
   }

   default int compareTo(IAttributeEntry o) {
      return this.getAttribute().compareTo(o.getAttribute());
   }
}
