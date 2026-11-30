package com.fiskmods.heroes.client.pack.json.beam;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

public class Bloom {
   private float strength = 0.75F;
   private double spread = 2.5;
   private double dropoff = 1.0;
   private double quality = 1.0;
   private boolean scaleToSize = false;

   public float getStrength() {
      return this.strength;
   }

   public double getSpread() {
      return this.spread;
   }

   public double getDropoff() {
      return this.dropoff;
   }

   public double getQuality() {
      return this.quality;
   }

   public boolean scaleToSize() {
      return this.scaleToSize;
   }

   public static Bloom read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return null;
      } else {
         Bloom bloom = new Bloom();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("strength") && in.peek() == JsonToken.NUMBER) {
                  bloom.strength = (float)in.nextDouble();
                  continue;
               }

               if (name.equals("spread") && in.peek() == JsonToken.NUMBER) {
                  bloom.spread = in.nextDouble();
                  continue;
               }

               if (name.equals("dropoff") && in.peek() == JsonToken.NUMBER) {
                  bloom.dropoff = in.nextDouble();
                  continue;
               }

               if (name.equals("quality") && in.peek() == JsonToken.NUMBER) {
                  bloom.quality = in.nextDouble();
                  continue;
               }

               if (name.equals("scaleToSize") && in.peek() == JsonToken.BOOLEAN) {
                  bloom.scaleToSize = in.nextBoolean();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return bloom;
      }
   }
}
