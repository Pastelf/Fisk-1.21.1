package com.fiskmods.heroes.common;

import java.util.HashMap;
import java.util.Map;

public class BackupMap<K, V> extends HashMap<K, V> {
   private Map<K, V> backupMap;
   private final int capacity;
   private final float load;

   public BackupMap(int initialCapacity, float loadFactor) {
      super(initialCapacity, loadFactor);
      this.capacity = initialCapacity;
      this.load = loadFactor;
   }

   public BackupMap(int initialCapacity) {
      this(initialCapacity, 0.75F);
   }

   public BackupMap() {
      this(1, 0.75F);
   }

   public BackupMap(BackupMap<? extends K, ? extends V> m) {
      this(m.capacity, m.load);
      this.putAll(m);
   }

   public BackupMap(Map<? extends K, ? extends V> m) {
      super(m);
      this.capacity = 1;
      this.load = 0.75F;
   }

   public void backup() {
      this.backupMap = new HashMap<>(this);
   }

   public void reset() {
      this.backup();
      this.clearInternal();
   }

   public boolean restore() {
      if (this.backupMap != null) {
         this.clearInternal();
         this.putAll(this.backupMap);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public final void clear() {
      this.clearInternal();
      if (this.backupMap != null) {
         this.backupMap.clear();
         this.backupMap = null;
      }
   }

   protected void clearInternal() {
      super.clear();
   }

   @Override
   public Object clone() {
      return new BackupMap<>(this);
   }
}
