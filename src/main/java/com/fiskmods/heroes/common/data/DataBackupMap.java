package com.fiskmods.heroes.common.data;

import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.common.data.var.DataVar;
import java.util.Map;

public class DataBackupMap extends BackupMap<String, DataVar> {
   public DataVar put(String key, DataVar value) {
      DataVar.REGISTRY.remove(key);
      DataVar.REGISTRY.putObject(key, value);
      return super.put(key, value);
   }

   @Override
   public void putAll(Map<? extends String, ? extends DataVar> m) {
      m.keySet().forEach(DataVar.REGISTRY::remove);
      m.forEach(DataVar.REGISTRY::putObject);
      super.putAll(m);
   }

   @Override
   protected void clearInternal() {
      this.keySet().forEach(DataVar.REGISTRY::remove);
      super.clearInternal();
   }
}
