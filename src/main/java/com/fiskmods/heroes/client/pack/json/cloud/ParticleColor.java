package com.fiskmods.heroes.client.pack.json.cloud;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ParticleColor {
   private static final Pattern PATTERN = Pattern.compile("(red|green|blue) *(\\+|-|\\*|\\/) *(.+)");
   final float[][] data;
   int link;
   Function<Integer, Integer> getter = i -> i;
   Function<Float, Float> operation = f -> f;

   public ParticleColor(float[] start, float[] end) {
      this.data = new float[][]{start, end};
   }

   public ParticleColor(float[][] start, float[][] end, int index) {
      this.data = new float[][]{start[index], end[index]};
      this.link = index;
   }

   public ParticleColor(float base, float rand) {
      this.data = new float[][]{{base, rand}, {base, rand}};
   }

   public ParticleColor(float[] base, float[] rand, int index) {
      this.data = new float[][]{{base[index], rand[index]}, {base[index], rand[index]}};
      this.link = index;
   }

   public ParticleColor(float startBase, float startRand, float endBase, float endRand) {
      this(new float[]{startBase, startRand}, new float[]{endBase, endRand});
   }

   public ParticleColor(float factor) {
      this(factor, 0.0F, factor, 0.0F);
   }

   public static ParticleColor read(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.NUMBER) {
         return new ParticleColor((float)in.nextDouble());
      } else if (in.peek() == JsonToken.STRING) {
         ParticleColor c = new ParticleColor(0.0F);
         Matcher m = PATTERN.matcher(in.nextString());

         try {
            if (m.matches()) {
               String s = m.group(1);
               String s1 = m.group(2);
               int i = "blue".equals(s) ? 2 : ("green".equals(s) ? 1 : 0);
               float f = Float.valueOf(m.group(3));
               c.getter = t -> i;
               c.operation = t -> "/".equals(s1) ? t / f : ("*".equals(s1) ? t * f : ("-".equals(s1) ? t - f : t + f));
            }
         } catch (Exception var7) {
            var7.printStackTrace();
         }

         return c;
      } else if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return null;
      } else {
         float[] start = null;
         float[] end = null;
         float base = 0.0F;
         float rand = 0.0F;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("start")) {
                  start = readFloats(in);
                  continue;
               }

               if (name.equals("end")) {
                  end = readFloats(in);
                  continue;
               }

               if (in.peek() == JsonToken.NUMBER) {
                  if (name.equals("base")) {
                     base = (float)in.nextDouble();
                     continue;
                  }

                  if (name.equals("rand")) {
                     rand = (float)in.nextDouble();
                     continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
         return start != null && end != null ? new ParticleColor(start, end) : new ParticleColor(base, rand);
      }
   }

   private static float[] readFloats(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.NUMBER) {
         return new float[]{(float)in.nextDouble(), 0.0F};
      } else if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return new float[2];
      } else {
         float[] afloat = new float[2];
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (in.peek() == JsonToken.NUMBER) {
                  if (name.equals("base")) {
                     afloat[0] = (float)in.nextDouble();
                     continue;
                  }

                  if (name.equals("rand")) {
                     afloat[1] = (float)in.nextDouble();
                     continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
         return afloat;
      }
   }
}
