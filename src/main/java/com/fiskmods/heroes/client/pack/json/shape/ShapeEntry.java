package com.fiskmods.heroes.client.pack.json.shape;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.Random;
import org.joml.Vector2f;
import net.minecraft.util.Mth;

/** Uma forma do arquivo: os dados no formato do JsonShape, rotação (em radianos), semente, giro e tamanho das linhas. Port: o Point2f virou o Vector2f do JOML. */
public class ShapeEntry {
   public final float[] data;
   public final float[] rotation;
   public final Long seed;
   public final Float spin;
   public final Vector2f size;

   public ShapeEntry(float[] data, float[] rotation, Long seed, Float spin, Vector2f size) {
      this.data = data;
      this.rotation = rotation;
      this.seed = seed == null ? new Random().nextLong() : seed;
      this.spin = spin;
      this.size = size;
   }

   public static ShapeEntry read(JsonReader in, IShapeFormat format) throws IOException {
      if (in.peek() == JsonToken.BEGIN_OBJECT) {
         float[] data = null;
         float[] rotation = null;
         Vector2f size = new Vector2f(0.5F, 0.5F);
         Float spin = null;
         Long seed = null;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("data") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  data = format.read(in);
                  continue;
               }

               if (name.equals("rotation") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  rotation = JsonHelper.readArray(in, new float[3], f -> (float)Math.toRadians((double)f.floatValue()));
                  continue;
               }

               if (name.equals("seed") && in.peek() == JsonToken.NUMBER) {
                  seed = (long)in.nextDouble();
                  continue;
               }

               if (name.equals("rotIndex") && in.peek() == JsonToken.NUMBER) {
                  spin = Mth.sin((float)(1 + (int)in.nextDouble()));
                  continue;
               }

               if (name.equals("spin") && in.peek() == JsonToken.NUMBER) {
                  spin = (float)in.nextDouble();
                  continue;
               }

               if (name.equals("size") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  float[] array = JsonHelper.readArray(in, new float[2], f -> f);
                  size.set(array[0], array[1]);
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         if (data != null) {
            return new ShapeEntry(data, rotation, seed, spin, size);
         }
      } else {
         if (in.peek() == JsonToken.BEGIN_ARRAY) {
            return new ShapeEntry(format.read(in), new float[3], null, null, new Vector2f(0.5F, 0.5F));
         }

         in.skipValue();
      }

      return null;
   }
}
