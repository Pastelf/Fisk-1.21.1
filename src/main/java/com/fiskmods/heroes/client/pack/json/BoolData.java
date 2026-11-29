package com.fiskmods.heroes.client.pack.json;

import com.fiskmods.heroes.pack.JSVarInterpreter;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;

public class BoolData {
   public static final BoolData NULL = new BoolData() {
      @Override
      public boolean get(Entity entity, boolean defValue) {
         return defValue;
      }
   };
   private final String key;
   private JSVarInterpreter interpreter;

   private BoolData(String key) {
      this.key = key;
      this.interpreter = JSVarInterpreter.create(key, false);
   }

   private BoolData() {
      this.key = null;
   }

   public boolean get(Entity entity, Object context, boolean defValue) {
      return this.interpreter == null ? defValue : FiskServerUtils.getAsBoolean(this.interpreter.apply(entity, context), defValue);
   }

   public boolean get(Entity entity, boolean defValue) {
      return this.get(entity, null, defValue);
   }

   public static BoolData create(final Function<Entity, Boolean> func) {
      return new BoolData() {
         @Override
         public boolean get(Entity entity, Object context, boolean defValue) {
            return func.apply(entity);
         }
      };
   }

   public static BoolData create(boolean b) {
      return create(t -> b);
   }

   public static BoolData read(String s) {
      return s.matches("true|false") ? create(s.equals("true")) : new BoolData(s);
   }

   public static BoolData read(JsonReader in) throws IOException {
      switch (in.peek()) {
         case BOOLEAN:
            return create(in.nextBoolean());
         case STRING:
            return read(in.nextString());
         case NUMBER:
            return create(in.nextDouble() != 0.0);
         default:
            in.skipValue();
            return NULL;
      }
   }
}
