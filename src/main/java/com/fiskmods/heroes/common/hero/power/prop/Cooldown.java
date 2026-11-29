package com.fiskmods.heroes.common.hero.power.prop;

import com.fiskmods.heroes.common.data.DataRequest;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.pack.accessor.entity.JSEntityLiving;
import com.fiskmods.heroes.pack.js.JSScript;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.LivingEntity;

public class Cooldown {
   public final Cooldown.Toggle toggle;
   public final DataRequest<Float> cooldown;
   public final int duration;
   public final float recovery;

   public Cooldown(Cooldown.Toggle toggle, DataRequest<Float> cooldown, int duration, float recovery) {
      this.toggle = toggle;
      this.cooldown = cooldown;
      this.duration = duration;
      this.recovery = recovery;
   }

   public static Cooldown read(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.BEGIN_OBJECT) {
         Cooldown.Toggle toggle = null;
         DataRequest<Float> cooldown = null;
         int duration = 0;
         float recovery = 1.0F;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (in.peek() == JsonToken.NUMBER) {
                  if (name.equals("duration")) {
                     duration = (int)in.nextDouble();
                     continue;
                  }

                  if (name.equals("recovery")) {
                     recovery = (float)in.nextDouble();
                     continue;
                  }
               } else if (in.peek() == JsonToken.STRING) {
                  if (name.equals("toggleData")) {
                     String key = in.nextString();
                     if (key.matches("^\\w+?:\\w+$|^\\w+?:dyn\\/\\w+$")) {
                        toggle = new Cooldown.ToggleData(DataVar.REGISTRY.request(key, Boolean.class));
                     } else {
                        JSScript script = JSScript.compileSilently(key);
                        toggle = script != null ? e -> cast(script.bind("entity", JSEntityLiving.wrap(e)).evalSilently()) : e -> false;
                     }
                     continue;
                  }

                  if (name.equals("cooldownData")) {
                     cooldown = DataVar.REGISTRY.request(in.nextString(), Float.class);
                     continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
         if (toggle != null && cooldown != null) {
            return new Cooldown(toggle, cooldown, duration, recovery);
         }
      }

      return null;
   }

   private static boolean cast(Object obj) {
      return obj instanceof Boolean ? (Boolean)obj : "true".equals(String.valueOf(obj));
   }

   public interface Toggle {
      boolean get(LivingEntity var1);

      default boolean hasResult() {
         return true;
      }

      default boolean disable(LivingEntity entity) {
         return false;
      }
   }

   private static class ToggleData implements Cooldown.Toggle {
      private final DataRequest<Boolean> request;

      private ToggleData(DataRequest<Boolean> request) {
         this.request = request;
      }

      @Override
      public boolean get(LivingEntity entity) {
         return this.request.get().get(entity);
      }

      @Override
      public boolean hasResult() {
         return this.request.hasResult();
      }

      @Override
      public boolean disable(LivingEntity entity) {
         return this.request.get().set(entity, false).success();
      }
   }
}
