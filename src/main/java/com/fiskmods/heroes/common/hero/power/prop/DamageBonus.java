package com.fiskmods.heroes.common.hero.power.prop;

import com.fiskmods.heroes.common.data.DataRequest;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.pack.accessor.entity.JSEntityLiving;
import com.fiskmods.heroes.pack.js.JSScript;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.LivingEntity;

public class DamageBonus {
   public final DamageBonus.Fraction data;
   public final int uses;

   public DamageBonus(DamageBonus.Fraction data, int uses) {
      this.data = data;
      this.uses = uses;
   }

   public static DamageBonus read(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.BEGIN_OBJECT) {
         DamageBonus.Fraction data = null;
         int uses = -1;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("data") && in.peek() == JsonToken.STRING) {
                  String key = in.nextString();
                  if (key.matches("^\\w+?:\\w+$|^\\w+?:dyn\\/\\w+$")) {
                     data = new DamageBonus.FractionData(DataVar.REGISTRY.request(key, Float.class));
                  } else {
                     JSScript script = JSScript.compileSilently(key);
                     data = script != null ? e -> cast(script.bind("entity", JSEntityLiving.wrap(e)).evalSilently()) : e -> 0.0F;
                  }
                  continue;
               }

               if (name.equals("uses") && in.peek() == JsonToken.NUMBER) {
                  uses = (int)in.nextDouble();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         if (data != null) {
            return new DamageBonus(data, uses);
         }
      }

      return null;
   }

   private static float cast(Object obj) {
      return obj instanceof Number ? ((Number)obj).floatValue() : 0.0F;
   }

   public interface Fraction {
      float get(LivingEntity var1);

      default boolean hasResult() {
         return true;
      }

      default DataVar.DataResult set(LivingEntity entity, float value) {
         return DataVar.DataResult.NO_RESULT;
      }
   }

   private static class FractionData implements DamageBonus.Fraction {
      private final DataRequest<Float> request;

      private FractionData(DataRequest<Float> request) {
         this.request = request;
      }

      @Override
      public float get(LivingEntity entity) {
         return this.request.get().get(entity);
      }

      @Override
      public boolean hasResult() {
         return this.request.hasResult();
      }

      @Override
      public DataVar.DataResult set(LivingEntity entity, float value) {
         return this.request.get().set(entity, value);
      }
   }
}
