package com.fiskmods.heroes.common.hero.power.prop;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

public class Telekinesis {
   public static final Telekinesis ALL = new Telekinesis(true, true, true, true, true);
   public final boolean melons;
   public final boolean throwables;
   public final boolean chickens;
   public final boolean creepers;
   public final boolean inanimates;

   public Telekinesis(boolean melons, boolean throwables, boolean chickens, boolean creepers, boolean inanimates) {
      this.melons = melons;
      this.throwables = throwables;
      this.chickens = chickens;
      this.creepers = creepers;
      this.inanimates = inanimates;
   }

   public static Telekinesis read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         return null;
      } else {
         boolean melons = true;
         boolean throwables = true;
         boolean chickens = true;
         boolean creepers = true;
         boolean inanimates = true;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (in.peek() == JsonToken.BOOLEAN) {
                  switch (name) {
                     case "crushMelons":
                        melons = in.nextBoolean();
                        continue;
                     case "crushThrowables":
                        throwables = in.nextBoolean();
                        continue;
                     case "squeezeChickens":
                        chickens = in.nextBoolean();
                        continue;
                     case "explodeCreepers":
                        creepers = in.nextBoolean();
                        continue;
                     case "destroyInanimates":
                        inanimates = in.nextBoolean();
                        continue;
                     default:
                        in.skipValue();
                        continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
         return new Telekinesis(melons, throwables, chickens, creepers, inanimates);
      }
   }
}
