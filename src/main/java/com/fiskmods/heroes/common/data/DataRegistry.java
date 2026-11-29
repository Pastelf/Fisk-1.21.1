package com.fiskmods.heroes.common.data;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.registry.FiskRegistryNumerical;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.IRestorableRegistry;
import com.fiskmods.heroes.pack.JSVarInterpreter;
import com.fiskmods.heroes.pack.ReloadContainer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;

public class DataRegistry extends FiskRegistryNumerical<DataVar<?>> implements IRestorableRegistry {
   private final DataBackupMap dataMap = new DataBackupMap();
   private final List<DataRequest<?>> dataRequests = new ArrayList<>();

   public DataRegistry() {
      super("fiskheroes", null);
   }

   public <T> DataRequest<T> request(String name, Class<T> type) {
      DataRequest<T> request = new DataRequest<>(name, type);
      this.dataRequests.add(request);
      return request;
   }

   /** Remove uma variável e renumera as restantes na mesma ordem (port: sem o ObjectIntIdentityMap do vanilla). */
   @SuppressWarnings("unchecked")
   void remove(String key) {
      Object value;
      if ((value = this.registryObjects.remove(key)) != null && this.getIDForObject((DataVar<?>)value) != -1) {
         List<Entry<String, DataVar<?>>> list = new LinkedList<>();
         for (Entry<String, Object> e : this.registryObjects.entrySet()) {
            list.add(java.util.Map.entry(e.getKey(), (DataVar<?>)e.getValue()));
         }
         list.sort(Comparator.comparing(t -> this.getIDForObject(t.getValue())));
         this.nextId = -1;
         this.idByObject.clear();
         this.objectById.clear();
         this.registryObjects.clear();

         for (Entry<String, DataVar<?>> e : list) {
            this.putObject(e.getKey(), e.getValue());
         }
      }
   }

   @Override
   public void inject(ReloadContainer reload) {
      this.dataMap.clearInternal();
      this.dataMap.putAll(reload.dataVars);
      this.dataRequests.forEach(DataRequest::process);
      this.dataRequests.clear();
      JSVarInterpreter.flush();
   }

   @Override
   public void reset() {
      this.dataMap.reset();
   }

   @Override
   public void restore() {
      this.dataMap.restore();
   }

   @Override
   public Iterator<DataVar<?>> iterator() {
      return HeroPackLoader.isReloading() ? Collections.emptyIterator() : super.iterator();
   }
}
