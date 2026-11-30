package com.fiskmods.heroes.client.pack.json.beam;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

public class Pulse {
   private double length = 1.0;
   private double size = 0.5;
   private double frequency = 0.25;

   public double getLength() {
      return this.length;
   }

   public double getSize() {
      return this.size;
   }

   public double getFrequency() {
      return this.frequency;
   }

   public static Pulse read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return null;
      } else {
         Pulse pulse = new Pulse();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("length") && in.peek() == JsonToken.NUMBER) {
                  pulse.length = in.nextDouble();
                  continue;
               }

               if (name.equals("size") && in.peek() == JsonToken.NUMBER) {
                  pulse.size = in.nextDouble();
                  continue;
               }

               if (name.equals("frequency") && in.peek() == JsonToken.NUMBER) {
                  pulse.frequency = in.nextDouble();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return pulse;
      }
   }
}
