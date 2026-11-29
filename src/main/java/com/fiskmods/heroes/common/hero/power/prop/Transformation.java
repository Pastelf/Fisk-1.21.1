package com.fiskmods.heroes.common.hero.power.prop;

import com.fiskmods.heroes.common.data.DataRequest;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

public class Transformation {
   public final DataRequest<Boolean> toggle;
   public final DataRequest<Float> timer;
   public final int time;

   public Transformation(DataRequest<Boolean> toggle, DataRequest<Float> timer, int time) {
      this.toggle = toggle;
      this.timer = timer;
      this.time = time;
   }

   public static Transformation read(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.BEGIN_OBJECT) {
         DataRequest<Boolean> toggle = null;
         DataRequest<Float> timer = null;
         int time = 10;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("time") && in.peek() == JsonToken.NUMBER) {
                  time = (int)in.nextDouble();
                  continue;
               }

               if (in.peek() == JsonToken.STRING) {
                  if (name.equals("toggleData")) {
                     toggle = DataVar.REGISTRY.request(in.nextString(), Boolean.class);
                     continue;
                  }

                  if (name.equals("timerData")) {
                     timer = DataVar.REGISTRY.request(in.nextString(), Float.class);
                     continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
         if (toggle != null && timer != null) {
            return new Transformation(toggle, timer, time);
         }
      }

      return null;
   }
}
