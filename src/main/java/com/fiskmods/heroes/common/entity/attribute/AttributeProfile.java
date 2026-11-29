package com.fiskmods.heroes.common.entity.attribute;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.hero.Tier;
import com.fiskmods.heroes.common.hero.augment.AugmentContainer;
import com.fiskmods.heroes.common.hero.augment.AugmentEntry;
import com.fiskmods.heroes.common.hero.augment.AugmentSet;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.common.collect.Multimap;
import com.google.common.collect.Ordering;
import com.google.common.collect.TreeMultimap;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class AttributeProfile implements IAttributeProfile {
   private Multimap<ArmorAttribute, IAttributeEntry> attributes = TreeMultimap.create(Ordering.natural(), Ordering.natural());
   AugmentContainer augments;
   AugmentSet augmentSet;
   LivingEntity entityObj;
   Tier suitTier;
   private boolean inheritor;
   private boolean augmentable = true;

   public AttributeProfile() {
      this.init();
   }

   protected void init() {
      this.attributes.put(ArmorAttribute.DAMAGE_REDUCTION, new AttributeProfile.Augmented(new AttributeProfile.DamageReduction()));
   }

   @Override
   public void postInit(Hero hero, IAttributeProfile defaultProfile) {
      if (this.inheritor && defaultProfile != null) {
         defaultProfile.forEach(t -> this.attributes.put(t.getAttribute(), t));
         this.inheritor = false;
      }

      for (AugmentEntry e : hero.getAugmentSet()) {
         if (!this.attributes.containsKey(e.attribute)) {
            this.attributes
               .put(e.attribute, new AttributeProfile.Augmented(new AttributeProfile.Entry(e.attribute, 0.0, e.attribute.augmentFunc.defaultOperator)));
         }
      }
   }

   @Override
   public void addAttribute(String key, double value, int operator) {
      ArmorAttribute attribute = ArmorAttribute.get(key);
      if (attribute == null) {
         HeroPackEngine.warnWithPath("Unknown Attribute '{}'", key);
      } else {
         if (operator < 0 || operator > 2) {
            throw new IllegalArgumentException("Operator may not be lesser than 0 or greater than 2: " + operator);
         }

         if (attribute != ArmorAttribute.DAMAGE_REDUCTION) {
            this.attributes.put(attribute, new AttributeProfile.Augmented(new AttributeProfile.Entry(attribute, value, operator)));
         }
      }
   }

   @Override
   public void inheritDefaults() {
      this.inheritor = true;
   }

   @Override
   public void revokeAugments() {
      this.augmentable = false;
   }

   @Override
   public IAttributeProfile supply(LivingEntity entity, ItemStack stack, Hero hero, Tier tier) {
      if (entity != null && stack == null) {
         stack = HeroTracker.getHeroCore(entity, hero);
      }

      this.augments = ItemHeroArmor.getUpgrades(stack);
      this.augmentSet = hero.getAugmentSet();
      this.entityObj = entity;
      this.suitTier = tier;
      return this;
   }

   @Override
   public Collection<IAttributeEntry> get(ArmorAttribute attribute) {
      return this.attributes.get(attribute);
   }

   @Override
   public Iterator<IAttributeEntry> iterator() {
      return this.attributes.values().iterator();
   }

   private class Augmented implements IAttributeEntry {
      private final IAttributeEntry entry;

      public Augmented(IAttributeEntry entry) {
         this.entry = entry;
      }

      @Override
      public ArmorAttribute getAttribute() {
         return this.entry.getAttribute();
      }

      @Override
      public double value() {
         if (AttributeProfile.this.augmentable && AttributeProfile.this.augmentSet != null && AttributeProfile.this.augments != AugmentContainer.EMPTY) {
            int l = AttributeProfile.this.augmentSet.get(this.getAttribute(), AttributeProfile.this.augments);
            if (l > 0) {
               return this.getAttribute().augmentFunc.apply(this.entry.value(), this.operator(), l);
            }
         }

         return this.entry.value();
      }

      @Override
      public int operator() {
         return this.entry.operator();
      }

      @Override
      public double diff() {
         return this.value() - this.entry.value();
      }
   }

   private class DamageReduction implements IAttributeEntry {
      private DamageReduction() {
      }

      @Override
      public ArmorAttribute getAttribute() {
         return ArmorAttribute.DAMAGE_REDUCTION;
      }

      @Override
      public double value() {
         return AttributeProfile.this.suitTier != null ? AttributeProfile.this.suitTier.getProtection() : 0.0;
      }

      @Override
      public int operator() {
         return 1;
      }
   }

   private static class Entry implements IAttributeEntry {
      private final ArmorAttribute attribute;
      private final double value;
      private final int operator;

      public Entry(ArmorAttribute attribute, double value, int operator) {
         this.attribute = attribute;
         this.value = value;
         this.operator = operator;
      }

      @Override
      public ArmorAttribute getAttribute() {
         return this.attribute;
      }

      @Override
      public double value() {
         return this.value;
      }

      @Override
      public int operator() {
         return this.operator;
      }
   }
}
