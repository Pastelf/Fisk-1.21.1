package com.fiskmods.heroes.common.hero;

import java.util.Collection;
import java.util.Iterator;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;

public class WeaponList implements Iterable<ItemStack> {
   private final WeaponList.Entry[] entries;

   public WeaponList(Collection<WeaponList.Candidate> c) {
      this.entries = new WeaponList.Entry[c.size()];
      int i = -1;

      for (WeaponList.Candidate candidate : c) {
         // Port: o decompilador juntou o ++i com o índice do array (que em Java é avaliado antes); o original incrementa primeiro
         ++i;
         this.entries[i] = new WeaponList.Entry(candidate.stack, i, candidate.included, candidate.predicate);
      }
   }

   public boolean isEmpty() {
      return this.entries.length == 0;
   }

   public int size() {
      return this.entries.length;
   }

   public WeaponList.Entry getEntry(int index) {
      return index >= 0 && index < this.entries.length ? this.entries[index] : null;
   }

   public ItemStack get(int index) {
      WeaponList.Entry e = this.getEntry(index);
      return e != null ? e.value : null;
   }

   public boolean isValid(int index, ItemStack other) {
      WeaponList.Entry e = this.getEntry(index);
      return e != null && e.isValid(other);
   }

   public int indexOf(ItemStack stack) {
      for (int i = 0; i < this.entries.length; i++) {
         if (this.entries[i].isValid(stack)) {
            return i;
         }
      }

      return -1;
   }

   public Stream<WeaponList.Entry> entries() {
      return Stream.of(this.entries);
   }

   public Stream<ItemStack> stream() {
      return this.entries().map(t -> t.value);
   }

   @Override
   public Iterator<ItemStack> iterator() {
      return this.stream().iterator();
   }

   public static class Candidate {
      public final ItemStack stack;
      public final Predicate<ItemStack> predicate;
      public final boolean included;

      public Candidate(ItemStack stack, Predicate<ItemStack> predicate, boolean included) {
         this.stack = stack;
         this.predicate = predicate;
         this.included = included;
      }
   }

   public static class Entry {
      public final ItemStack value;
      public final int index;
      public final Predicate<ItemStack> predicate;
      public final boolean included;

      public Entry(ItemStack value, int index, boolean included, Predicate<ItemStack> predicate) {
         this.value = value;
         this.index = index;
         this.predicate = predicate;
         this.included = included;
      }

      public boolean isValid(ItemStack other) {
         return (
               other == this.value
                  || other != null
                     && this.value != null
                     && other.getItem() == this.value.getItem()
                     /* port: sem metadata na 1.21, o item basta */
            )
            && this.predicate.test(other);
      }
   }
}
