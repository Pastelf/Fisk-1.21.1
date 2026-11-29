package com.fiskmods.heroes.common.data.var;

public class DataHolderProxy extends DataContainer {
   private DataHolderProxy.Interface intf;

   public DataHolderProxy(DataSyncer syncer, DataHolderProxy.Interface i) {
      super(DataSyncer.NONE);
      this.intf = i;
   }

   @Override
   public <T> T get(DataVar<T> type) {
      return this.intf.get(type);
   }

   @Override
   public <T> void put(DataVar<T> type, T value) {
      this.intf.set(type, value);
   }

   public interface Interface {
      <T> void set(DataVar<T> var1, T var2);

      <T> T get(DataVar<T> var1);
   }
}
