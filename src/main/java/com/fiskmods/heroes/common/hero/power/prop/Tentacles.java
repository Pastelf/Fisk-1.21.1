package com.fiskmods.heroes.common.hero.power.prop;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;

public class Tentacles {
   public final Vec3[] positions;

   public Tentacles(Vec3[] positions) {
      this.positions = positions;
   }

   public static Tentacles read(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.BEGIN_ARRAY) {
         List<Vec3> list = new ArrayList<>();
         in.beginArray();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.BEGIN_ARRAY) {
               float[] f = JsonHelper.readArray3f(in);
               list.add(new Vec3(f[0], f[1], f[2])); // port: era Vectors.create
            } else {
               in.skipValue();
            }
         }

         in.endArray();
         if (!list.isEmpty()) {
            return new Tentacles(list.toArray(new Vec3[0]));
         }
      }

      return null;
   }
}
