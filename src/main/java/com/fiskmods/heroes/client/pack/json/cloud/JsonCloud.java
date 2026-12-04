package com.fiskmods.heroes.client.pack.json.cloud;

import com.fiskmods.heroes.client.pack.json.IJsonObject;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.JsonObjectReader;
import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;

import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Uma nuvem de partículas (models/clouds): as cores da fumaça, do começo ao fim da vida de cada partícula. */
public class JsonCloud implements IJsonObject<JsonCloud> {
   public static final String MODEL_DIR = "models/clouds/";
   public static final GsonBuilder GSON_FACTORY = new GsonBuilder().registerTypeAdapter(JsonCloud.class, new JsonCloud.Adapter());
   public static final JsonObjectReader<JsonCloud> READER = new JsonObjectReader<>(JsonCloud.class, "particle cloud renderer", "models/clouds/", GSON_FACTORY);
   public String parent;
   public Integer fade;
   public ParticleColor[] color;

   @Override
   public String getParent() {
      return this.parent;
   }

   @Override
   public void inherit(JsonCloud parent) throws IOException {
      if (this.color == null && parent.color != null) {
         this.color = parent.color;
      }

      if (this.fade == null && parent.fade != null) {
         this.fade = parent.fade;
      }
   }

   @Override
   public void init(ResourceProvider manager) throws IOException {
      if (this.color == null) {
         throw new IOException("Particle cloud can't have no aspects!");
      } else {
         if (this.fade == null) {
            this.fade = 10;
         }
      }
   }

   public static class Adapter extends JsonTypeDeserializer<JsonCloud> {
      @Override
      public JsonCloud deserialize(JsonReader in) throws IOException {
         JsonCloud cloud = new JsonCloud();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("parent") && in.peek() == JsonToken.STRING) {
                  cloud.parent = in.nextString();
               } else if (name.equals("color")) {
                  if (in.peek() == JsonToken.BEGIN_OBJECT) {
                     ParticleColor r = null;
                     ParticleColor g = null;
                     ParticleColor b = null;
                     float[][] start = (float[][])null;
                     float[][] end = (float[][])null;
                     float[] base = null;
                     float[] rand = null;
                     in.beginObject();

                     while (in.hasNext()) {
                        if (in.peek() == JsonToken.NAME) {
                           name = in.nextName();
                           if (!name.matches("start|end|base|rand")) {
                              ParticleColor c = ParticleColor.read(in);
                              String[] as = name.split(",");
                              int i = 0;

                              for (String s : as) {
                                 if (s.equals("red")) {
                                    r = c;
                                    i |= 1;
                                 } else if (s.equals("green")) {
                                    g = c;
                                    i |= 2;
                                 } else if (s.equals("blue")) {
                                    b = c;
                                    i |= 4;
                                 }
                              }

                              c.link = i == 6 ? 1 : (i == 7 || i == 5 || i == 3 ? 0 : (i == 4 ? 2 : Integer.highestOneBit(i) - 1));
                              continue;
                           }

                           if (name.equals("start")) {
                              start = this.readFloats(in);
                              continue;
                           }

                           if (name.equals("end")) {
                              end = this.readFloats(in);
                              continue;
                           }

                           if (name.equals("base")) {
                              base = this.readRGB(in);
                              continue;
                           }

                           if (name.equals("rand")) {
                              rand = this.readRGB(in);
                              continue;
                           }
                        }

                        in.skipValue();
                     }

                     if (start != null && end != null) {
                        r = new ParticleColor(start, end, 0);
                        g = new ParticleColor(start, end, 1);
                        b = new ParticleColor(start, end, 2);
                     } else if (base != null && rand != null) {
                        r = new ParticleColor(base, rand, 0);
                        g = new ParticleColor(base, rand, 1);
                        b = new ParticleColor(base, rand, 2);
                     }

                     if (r != null && g != null && b != null) {
                        cloud.color = new ParticleColor[]{r, g, b};
                     }

                     in.endObject();
                     continue;
                  }

                  float[] rgb = this.readRGB(in);
                  if (rgb != null) {
                     cloud.color = new ParticleColor[]{new ParticleColor(rgb[0]), new ParticleColor(rgb[1]), new ParticleColor(rgb[2])};
                     continue;
                  }
               } else if (name.equals("fade") && in.peek() == JsonToken.NUMBER) {
                  cloud.fade = in.nextInt();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return cloud;
      }

      /** Port: era o SHRenderHelper.hexToRGB. */
      private static float[] hexToRGB(int hex) {
         return new float[]{(hex >> 16 & 0xFF) / 255.0F, (hex >> 8 & 0xFF) / 255.0F, (hex & 0xFF) / 255.0F};
      }

      private float[] readRGB(JsonReader in) throws IOException {
         if (in.peek() == JsonToken.NUMBER || in.peek() == JsonToken.STRING) {
            return hexToRGB(JsonHelper.readInt(in, 0));
         } else if (in.peek() == JsonToken.BEGIN_ARRAY) {
            return JsonHelper.readArray3f(in);
         } else {
            in.skipValue();
            return null;
         }
      }

      private float[][] readFloats(JsonReader in) throws IOException {
         if (in.peek() == JsonToken.BEGIN_OBJECT) {
            float[][] afloat = new float[3][2];
            in.beginObject();

            while (in.hasNext()) {
               if (in.peek() == JsonToken.NAME) {
                  String name = in.nextName();
                  float[] rgb = this.readRGB(in);
                  int i = name.equals("base") ? 0 : (name.equals("rand") ? 1 : -1);
                  if (rgb != null && i > -1) {
                     afloat[0][i] = rgb[0];
                     afloat[1][i] = rgb[1];
                     afloat[2][i] = rgb[2];
                  }
               } else {
                  in.skipValue();
               }
            }

            in.endObject();
            return afloat;
         } else {
            float[] rgb = this.readRGB(in);
            return rgb != null ? new float[][]{{rgb[0], 0.0F}, {rgb[1], 0.0F}, {rgb[2], 0.0F}} : new float[3][2];
         }
      }
   }
}
