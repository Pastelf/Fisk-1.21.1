package com.fiskmods.heroes.common.hero.power;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.pack.IRestorableRegistry;
import com.fiskmods.heroes.pack.ReloadContainer;
import java.util.Collection;

public enum PowerRegistry implements IRestorableRegistry {
   INSTANCE;

   private final BackupMap<String, Power> registry = new BackupMap<>();

   public static Power get(String key) {
      return INSTANCE.registry.get(FiskHeroes.namespace(key));
   }

   public static Collection<Power> powers() {
      return INSTANCE.registry.values();
   }

   public static int size() {
      return INSTANCE.registry.size();
   }

   @Override
   public void inject(ReloadContainer reload) {
      reload.powers.forEach((k, v) -> {
         v.register(k);
         this.registry.put(k.toString(), v);
      });
   }

   @Override
   public void reset() {
      this.registry.reset();
   }

   @Override
   public void restore() {
      this.registry.restore();
   }
}
