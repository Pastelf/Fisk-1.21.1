package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.util.LegacyEnchantments;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

@Accessor
public class JSItem {
   public static final JSItem EMPTY = new JSItem.Empty();
   final ItemStack stack;

   private JSItem(ItemStack itemstack) {
      this.stack = itemstack;
   }

   public static JSItem wrap(ItemStack stack) {
      // Port: na 1.21 o slot vazio é ItemStack.EMPTY, não null.
      return stack != null && !stack.isEmpty() ? new JSItem(stack) : EMPTY;
   }

   @Accessor.ParamNames({"item"})
   @Accessor.Desc("Checks if this item is the same type, metadata, and NBT data as the specified item.")
   public boolean matches(JSItem t) {
      return ItemStack.matches(this.stack, t.stack);
   }

   @Accessor.Desc("Checks if this item is an empty slot.")
   public boolean isEmpty() {
      return false;
   }

   @Accessor.Desc("Gets the registry name of this item.")
   public String name() {
      return BuiltInRegistries.ITEM.getKey(this.stack.getItem()).toString();
   }

   @Accessor.Desc("Gets the number of items that are in this stack of items.")
   public int stackSize() {
      return this.stack.getCount();
   }

   @Accessor.Desc("Gets the number of items that can be stacked in a single slot for this item type.")
   public int maxStackSize() {
      return this.stack.getMaxStackSize();
   }

   @Accessor.Desc("Gets the damage (durability removed) of this item. Alternatively, its metadata if it has any.")
   public int damage() {
      // Port: na 1.21 não há mais metadata; fica só o dano (durabilidade gasta).
      return this.stack.getDamageValue();
   }

   @Accessor.Desc("Gets the max durability of this item, i.e. how much damage it can take before breaking.")
   public int maxDamage() {
      return this.stack.getMaxDamage();
   }

   @Accessor.Desc("Gets the display name of this item.")
   public String displayName() {
      return this.stack.getHoverName().getString();
   }

   @Accessor.Desc("Checks if this item has an added Attack Damage value greater than 0.")
   public boolean isWeapon() {
      return FiskServerUtils.isWeapon(this.stack);
   }

   @Accessor.Desc("Checks if this item is a two-handed rifle weapon, like Chronos' for example.")
   public boolean isRifle() {
      // STUB(port): as armas (Chronos, FiskTag) ainda não existem (Fase 6).
      return false;
   }

   @Accessor.Desc("Checks if this item is a traditional gun weapon, i.e. one that shoots bullets.")
   public boolean isGun() {
      // STUB(port): as armas de fogo (IProjectileWeapon) ainda não existem (Fase 6).
      return false;
   }

   @Accessor.Desc("Checks if this item is a laser gun weapon, i.e. one that shoots energy bolts.")
   public boolean isLaserGun() {
      // STUB(port): as armas de energia ainda não existem (Fase 6).
      return false;
   }

   @Accessor.Desc("Checks if this item needs two hands to be held, either by dual wielding or by holding it in both hands.")
   public boolean doesNeedTwoHands() {
      // STUB(port): IDualItem e as armas ainda não existem (Fase 6).
      return this.isRifle();
   }

   @Accessor.Desc("Checks if this item has been renamed in an anvil.")
   public boolean isRenamed() {
      return this.stack.has(DataComponents.CUSTOM_NAME);
   }

   @Accessor.Desc("Checks if this item has any enchantments.")
   public boolean isEnchanted() {
      return this.stack.isEnchanted();
   }

   @Accessor.ParamNames({"id"})
   @Accessor.ParamDescs({"The id of the enchantment"})
   @Accessor.Desc("Gets the level of the specified enchantment on this item, or 0 if the enchantment is not present.")
   public int getEnchantmentLevel(int id) {
      // Port: os encantamentos viraram dados (sem id numérico); o id é o da 1.7.10, traduzido pelo nome.
      ResourceKey<Enchantment> key = LegacyEnchantments.get(id);
      if (key == null) {
         return 0;
      }
      for (var e : this.stack.getEnchantments().entrySet()) {
         if (e.getKey().is(key)) {
            return e.getIntValue();
         }
      }
      return 0;
   }

   @Accessor.ParamNames({"id"})
   @Accessor.ParamDescs({"The id of the enchantment"})
   @Accessor.Desc("Checks if this item has the specified enchantment.")
   public boolean hasEnchantment(int id) {
      return this.getEnchantmentLevel(id) > 0;
   }

   @Accessor.Desc("Gets the suit type of this item, if it is a piece of superhero armor.")
   public String suitType() {
      return String.valueOf(HeroIteration.getName(HeroTracker.getHeroIterFromArmor(this.stack)));
   }

   @Accessor.Desc("Gets the NBT compound tag of this item.")
   public JSNBT nbt() {
      return JSNBT.wrap(this.stack);
   }

   @Override
   public String toString() {
      return this.name() + "@" + this.damage();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return obj instanceof String && this.name().equals(obj) ? true : this.toString().equals(String.valueOf(obj));
      }
   }

   private static class Empty extends JSItem {
      public Empty() {
         super(null);
      }

      @Override
      public boolean matches(JSItem t) {
         return t == EMPTY;
      }

      @Override
      public boolean isEmpty() {
         return true;
      }

      @Override
      public String name() {
         return "minecraft:air";
      }

      @Override
      public int stackSize() {
         return 0;
      }

      @Override
      public int maxStackSize() {
         return 0;
      }

      @Override
      public int damage() {
         return 0;
      }

      @Override
      public int maxDamage() {
         return 0;
      }

      @Override
      public String displayName() {
         return "null";
      }

      @Override
      public boolean isWeapon() {
         return false;
      }

      @Override
      public boolean isRifle() {
         return false;
      }

      @Override
      public boolean isGun() {
         return false;
      }

      @Override
      public boolean isLaserGun() {
         return false;
      }

      @Override
      public boolean doesNeedTwoHands() {
         return false;
      }

      @Override
      public boolean isRenamed() {
         return false;
      }

      @Override
      public boolean isEnchanted() {
         return false;
      }

      @Override
      public int getEnchantmentLevel(int id) {
         return 0;
      }

      @Override
      public boolean hasEnchantment(int id) {
         return false;
      }

      @Override
      public String suitType() {
         return "null";
      }

      @Override
      public JSNBT nbt() {
         return JSNBT.EMPTY;
      }
   }
}
