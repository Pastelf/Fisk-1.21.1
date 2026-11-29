package com.fiskmods.heroes.client.pack.json;

import com.fiskmods.heroes.pack.JSVarInterpreter;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;

public class FloatData {
   public static final FloatData NULL = new FloatData() {
      @Override
      public float get(Entity entity, float defValue) {
         return defValue;
      }
   };
   private final String key;
   private JSVarInterpreter interpreter;

   private FloatData(String key) {
      this.key = key;
      this.interpreter = JSVarInterpreter.create(key, true);
   }

   private FloatData() {
      this.key = null;
   }

   public float get(Entity entity, Object context, float defValue) {
      if (this.interpreter == null) {
         return defValue;
      } else {
         Object obj = this.interpreter.apply(entity, context);
         return obj instanceof Number ? ((Number)obj).floatValue() : defValue;
      }
   }

   public float get(Entity entity, float defValue) {
      return this.get(entity, null, defValue);
   }

   public static FloatData create(final Function<Entity, Float> func) {
      return new FloatData() {
         @Override
         public float get(Entity entity, Object context, float defValue) {
            return func.apply(entity);
         }
      };
   }

   public static FloatData create(float f) {
      return create(t -> f);
   }

   public static FloatData read(String s) {
      return new FloatData(s);
   }

   public static FloatData read(JsonReader in) throws IOException {
      switch (in.peek()) {
         case STRING:
            return read(in.nextString());
         case NUMBER:
            return create((float)in.nextDouble());
         default:
            in.skipValue();
            return NULL;
      }
   }
}
