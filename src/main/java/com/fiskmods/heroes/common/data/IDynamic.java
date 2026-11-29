package com.fiskmods.heroes.common.data;

import com.fiskmods.heroes.common.data.var.DataVar;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

public interface IDynamic<T> {
   void init(ClassType<T> var1, ResourceLocation var2);

   void setFlags(int var1, int var2);

   default boolean isRegistered() {
      return DataVar.REGISTRY.getIDForObject((DataVar<?>)this) > -1;
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   static DataVar<?> parse(ResourceLocation id, Object value) {
      DataType type = null;
      Object defValue = null;
      boolean resetOnDeath = true;
      boolean resetWoSuit = false;
      if (value instanceof Map) {
         Map map = (Map)value;
         if ((type = DataType.get(String.valueOf(map.get("type")))) == null) {
            throw new IllegalArgumentException("Unknown data type: " + map.get("type"));
         }

         defValue = map.getOrDefault("default", type.defValue);
         resetOnDeath = Boolean.parseBoolean(String.valueOf(map.getOrDefault("resetOnDeath", resetOnDeath)));
         resetWoSuit = Boolean.parseBoolean(String.valueOf(map.getOrDefault("resetWithoutSuit", resetWoSuit)));
      } else {
         if ((type = DataType.get(String.valueOf(value))) == null) {
            throw new IllegalArgumentException("Unknown data type: " + value);
         }

         defValue = type.defValue;
      }

      DataVar<?> obj = type.create(defValue);
      ((IDynamic)obj).init(type.classType, id);
      int reset = 0;
      if (resetOnDeath) {
         reset |= 1;
      }

      if (resetWoSuit) {
         reset |= 2;
      }

      ((IDynamic)obj).setFlags(2, reset);
      return obj;
   }
}
