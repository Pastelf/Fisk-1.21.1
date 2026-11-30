package com.fiskmods.heroes.client.pack.json.beam;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

public class CoreRender {
   private int color = 16777215;
   private boolean additiveBlending = true;

   public int getColor() {
      return this.color;
   }

   public boolean isAdditive() {
      return this.additiveBlending;
   }

   public static CoreRender read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return null;
      } else {
         CoreRender core = new CoreRender();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("color")) {
                  core.color = JsonHelper.readInt(in, -1);
                  continue;
               }

               if (name.equals("additiveBlending") && in.peek() == JsonToken.BOOLEAN) {
                  core.additiveBlending = in.nextBoolean();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return core;
      }
   }
}
