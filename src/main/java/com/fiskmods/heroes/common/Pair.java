package com.fiskmods.heroes.common;

import java.util.Objects;

public class Pair<K, V> {
   private final K key;
   private final V value;

   private Pair(K k, V v) {
      this.key = k;
      this.value = v;
   }

   public K getKey() {
      return this.key;
   }

   public V getValue() {
      return this.value;
   }

   public static <K, V> Pair<K, V> of(K key, V value) {
      return new Pair<>(key, value);
   }

   @Override
   public String toString() {
      return String.format("Pair[k=%s,v=%s]", this.key, this.value);
   }

   @Override
   public int hashCode() {
      int result = 1;
      result = 31 * result + (this.key == null ? 0 : this.key.hashCode());
      return 31 * result + (this.value == null ? 0 : this.value.hashCode());
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass() == obj.getClass()) {
         Pair p = (Pair)obj;
         return Objects.equals(this.key, p.key) && Objects.equals(this.value, p.value);
      } else {
         return false;
      }
   }
}
