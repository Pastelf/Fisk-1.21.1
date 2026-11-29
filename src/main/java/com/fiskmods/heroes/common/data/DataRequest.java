package com.fiskmods.heroes.common.data;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.pack.HeroPackEngine;

public class DataRequest<T> {
   public final String name;
   public final Class<T> type;
   private final String source;
   private DataVar<T> result;

   DataRequest(String name, Class<T> type) {
      this.name = name;
      this.type = type;
      this.source = HeroPackEngine.getNavigator().path();
   }

   @SuppressWarnings("unchecked")
   void process() {
      this.result = DataVar.getDataFromName(this.name);
      if (this.result == null || this.type != null && !this.result.ofType(this.type)) {
         HeroPackEngine.warnWithPath2(this.source, "Unknown data variable '{} {}'", this.type == null ? "any" : this.type, this.name);
      }
   }

   public boolean hasResult() {
      return this.result != null;
   }

   public DataVar<T> get() {
      if (this.result == null) {
         throw new IllegalStateException(
            String.format(
               "Illegal data fetch on request %s %s, either requests have not yet been processed or the variable is unknown! - %s",
               this.type == null ? "any" : null,
               this.name,
               this.source
            )
         );
      } else {
         return this.result;
      }
   }
}
