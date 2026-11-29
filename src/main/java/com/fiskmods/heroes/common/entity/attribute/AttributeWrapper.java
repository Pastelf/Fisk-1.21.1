package com.fiskmods.heroes.common.entity.attribute;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.List;

public class AttributeWrapper {
   private final List<AttributePair> modifiers = new ArrayList<>();
   public final ArmorAttribute attribute;

   public AttributeWrapper(ArmorAttribute attribute) {
      this.attribute = attribute;
   }

   protected List<Double> getModifiers(int operation) {
      List<Double> list = new ArrayList<>();

      for (AttributePair pair : this.modifiers) {
         if (operation == pair.operation) {
            list.add(pair.amount);
         }
      }

      return list;
   }

   public ImmutableList<AttributePair> getModifiers() {
      return ImmutableList.copyOf(this.modifiers);
   }

   public void apply(double amount, int operation) {
      this.modifiers.add(new AttributePair(amount, operation));
   }

   public void apply(IAttributeEntry attributeEntry) {
      this.apply(attributeEntry.value(), attributeEntry.operator());
   }

   public boolean isEmpty() {
      return this.modifiers.isEmpty();
   }

   public double getValue(double baseValue) {
      List<Double> list = new ArrayList<>(this.getModifiers(1));
      list.addAll(this.getModifiers(2));

      for (double amount : list) {
         baseValue *= 1.0 + amount;
      }

      for (double amount : this.getModifiers(0)) {
         baseValue += amount;
      }

      return this.attribute.clampValue(baseValue);
   }

   public float getValue(float baseValue) {
      return (float)this.getValue((double)baseValue);
   }
}
