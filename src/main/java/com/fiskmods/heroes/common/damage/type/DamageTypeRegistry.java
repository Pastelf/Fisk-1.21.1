package com.fiskmods.heroes.common.damage.type;

import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.pack.IRestorableRegistry;
import com.fiskmods.heroes.pack.ReloadContainer;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public enum DamageTypeRegistry implements IRestorableRegistry {
   INSTANCE;

   final BackupMap<String, DamageType> registry = new BackupMap<>();
   private Set<String> changes;

   public static DamageType get(String key) {
      return INSTANCE.registry.get(key);
   }

   public static Collection<DamageType> types() {
      return INSTANCE.registry.values();
   }

   public static int size() {
      return INSTANCE.registry.size();
   }

   public void process(Map<?, ?> map) {
      this.changes = new HashSet<>();
      if (map != null) {
         for (Entry e : map.entrySet()) {
            String key = String.valueOf(e.getKey());
            if (!key.isEmpty() && !this.registry.containsKey(key)) {
               this.registry.put(key, new DamageType(key, String.valueOf(e.getValue())));
               this.changes.add(key);
            }
         }
      }
   }

   public void revert() {
      this.changes.forEach(this.registry::remove);
      this.changes = null;
   }

   @Override
   public void inject(ReloadContainer reload) {
   }

   @Override
   public void reset() {
      this.registry.reset();
      DamageType.registerDefaults();
   }

   @Override
   public void restore() {
      this.registry.restore();
   }
}
