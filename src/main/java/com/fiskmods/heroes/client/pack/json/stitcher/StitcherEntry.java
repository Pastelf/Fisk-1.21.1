package com.fiskmods.heroes.client.pack.json.stitcher;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.List;
import java.util.function.BiConsumer;

/** Um pedaço de textura a recosturar: o tamanho, de onde sai, para onde vai e as transformações. */
public class StitcherEntry {
   public final int[] size;
   public final int[] from;
   public final int[] to;
   public final BiConsumer<int[], int[]> transform;

   public StitcherEntry(int[] size, int[] from, int[] to, BiConsumer<int[], int[]> transform) {
      this.size = size;
      this.from = from;
      this.to = to;
      this.transform = transform;
   }

   public static StitcherEntry read(JsonReader in) throws IOException {
      BiConsumer<int[], int[]> transform = null;
      int[] size = null;
      int[] from = null;
      int[] to = null;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (in.peek() == JsonToken.BEGIN_ARRAY) {
               if (name.equals("size")) {
                  size = JsonHelper.readArray(in, new int[2]);
                  continue;
               }

               if (name.equals("from")) {
                  from = JsonHelper.readArray(in, new int[2]);
                  continue;
               }

               if (name.equals("to")) {
                  to = JsonHelper.readArray(in, new int[2]);
                  continue;
               }

               if (name.equals("transforms")) {
                  List<TextureTransform> list = JsonHelper.readEnumList(in, TextureTransform::valueOf);
                  for (TextureTransform d : list) {
                     transform = transform == null ? d : transform.andThen(d);
                  }

                  continue;
               }
            }
         }

         in.skipValue();
      }

      in.endObject();
      return size != null && from != null && to != null ? new StitcherEntry(size, from, to, transform) : null;
   }
}
