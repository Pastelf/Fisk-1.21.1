package com.fiskmods.heroes.common.hero.power.prop;

import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

public class BarrelRoll {
   public static final BarrelRoll NULL = new BarrelRoll(0, 0.0F, 0.0F);
   public static final BarrelRoll DEFAULT = new BarrelRoll(10, 0.15F, 0.06F);
   public final int duration;
   public final float speed;
   public final float drag;

   public BarrelRoll(int duration, float speed, float drag) {
      this.duration = duration;
      this.speed = speed;
      this.drag = drag;
   }

   public static BarrelRoll get(ModifierEntry e) {
      BarrelRoll roll = e.get(PowerProperty.BARREL_ROLL);
      return roll != NULL ? roll : (e.get(PowerProperty.CAN_ROLL) ? DEFAULT : NULL);
   }

   public static BarrelRoll read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         return null;
      } else {
         int duration = 10;
         float speed = 0.15F;
         float drag = 0.06F;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (in.peek() == JsonToken.NUMBER) {
                  switch (name) {
                     case "duration":
                        duration = (int)in.nextDouble();
                        continue;
                     case "speed":
                        speed = (float)in.nextDouble();
                        continue;
                     case "drag":
                        drag = (float)in.nextDouble();
                        continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
         return new BarrelRoll(duration, speed, drag);
      }
   }
}
