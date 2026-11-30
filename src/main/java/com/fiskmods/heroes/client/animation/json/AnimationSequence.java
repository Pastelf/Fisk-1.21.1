package com.fiskmods.heroes.client.animation.json;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AnimationSequence {
   private AnimationSequence.Entry[] entries = new AnimationSequence.Entry[0];

   public boolean apply(AnimationInput input, float[] data) {
      if (this.entries.length == 0) {
         return true;
      } else {
         boolean flag = false;

         for (AnimationSequence.Entry e : this.entries) {
            if (e.key.equals(input.key)) {
               if (e.index >= 0 && e.index < data.length) {
                  float f = data[e.index];
                  data[e.index] = f >= e.min ? (f < e.max ? (f - e.min) / (e.max - e.min) : 1.0F) : 0.0F;
               }

               flag = true;
            }
         }

         return flag;
      }
   }

   public void read(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.STRING) {
         this.entries = new AnimationSequence.Entry[]{new AnimationSequence.Entry(in.nextString(), 0, 0.0F, 1.0F)};
      } else if (in.peek() == JsonToken.BEGIN_ARRAY) {
         List<AnimationSequence.Entry> list = new ArrayList<>();
         in.beginArray();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.BEGIN_OBJECT) {
               String key = null;
               int index = 0;
               float[] range = new float[]{0.0F, 1.0F};
               in.beginObject();

               while (in.hasNext()) {
                  if (in.peek() == JsonToken.NAME) {
                     String name = in.nextName();
                     if (name.equals("input") && in.peek() == JsonToken.STRING) {
                        key = in.nextString();
                        continue;
                     }

                     if (name.equals("data") && in.peek() == JsonToken.BEGIN_OBJECT) {
                        in.beginObject();

                        while (in.hasNext()) {
                           if (in.peek() == JsonToken.NAME) {
                              name = in.nextName();
                              if (name.equals("index") && in.peek() == JsonToken.NUMBER) {
                                 index = (int)in.nextDouble();
                                 continue;
                              }

                              if (name.equals("range")) {
                                 range = JsonHelper.readArray(in, new float[2], f -> f);
                                 continue;
                              }
                           }

                           in.skipValue();
                        }

                        in.endObject();
                        continue;
                     }
                  }

                  in.skipValue();
               }

               in.endObject();
               if (key != null) {
                  list.add(new AnimationSequence.Entry(key, index, range[0], range[1]));
               }
            } else {
               in.skipValue();
            }
         }

         in.endArray();
         this.entries = list.toArray(new AnimationSequence.Entry[0]);
      }
   }

   public static class Entry {
      public final String key;
      public final int index;
      public final float min;
      public final float max;

      public Entry(String key, int index, float min, float max) {
         this.key = key;
         this.index = index;
         this.min = min;
         this.max = max;
      }
   }
}
