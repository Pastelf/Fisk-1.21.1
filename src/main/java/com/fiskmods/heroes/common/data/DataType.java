package com.fiskmods.heroes.common.data;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.DataVarDynamic;
import com.fiskmods.heroes.common.data.var.DataVarInterpDynamic;
import java.util.function.Function;

public enum DataType {
   INTEGER(Integer.class, 0, DataVarDynamic::new),
   SHORT(Short.class, (short)0, DataVarDynamic::new),
   BYTE(Byte.class, (byte)0, DataVarDynamic::new),
   LONG(Long.class, 0L, DataVarDynamic::new),
   FLOAT(Float.class, 0.0F, DataVarDynamic::new),
   DOUBLE(Double.class, 0.0, DataVarDynamic::new),
   STRING(String.class, null, DataVarDynamic::new),
   BOOLEAN(Boolean.class, false, DataVarDynamic::new),
   FLOAT_INTERP(Float.class, 0.0F, DataVarInterpDynamic::new),
   DOUBLE_INTERP(Double.class, 0.0, DataVarInterpDynamic::new);

   public final ClassType classType;
   public final Object defValue;
   private final Function<Object, DataVar> function;

   private DataType(Class type, Object defVal, Function<Object, DataVar> func) {
      this.classType = new ClassType(type);
      this.defValue = defVal;
      this.function = func;
   }

   public DataVar<?> create(Object defVal) {
      return this.function.apply(defVal);
   }

   public static DataType get(String key) {
      try {
         return valueOf(key);
      } catch (IllegalArgumentException var2) {
         return null;
      }
   }
}
