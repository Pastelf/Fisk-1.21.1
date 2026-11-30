package com.fiskmods.heroes.client.pack.json.beam;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

public class BeamAspect {
   public final IBeamRenderer renderer;
   public final float opacityStart;
   public final float opacityEnd;
   public final float scale;

   public BeamAspect(IBeamRenderer renderer, float opacity0, float opacity1, float scale) {
      this.renderer = renderer;
      this.opacityStart = opacity0;
      this.opacityEnd = opacity1;
      this.scale = scale;
   }

   public static BeamAspect read(JsonReader in) throws IOException {
      IBeamRenderer renderer = null;
      float opacity0 = 1.0F;
      float opacity1 = 1.0F;
      float scale = 1.0F;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("type") && in.peek() == JsonToken.STRING) {
               try {
                  renderer = BeamRenderType.valueOf(name = in.nextString()).renderer.get();
               } catch (IllegalArgumentException var7) {
                  HeroPackEngine.warnWithPath("Unknown Beam Aspect '{}'", name);
               }
               continue;
            }

            if (name.equals("opacity")) {
               if (in.peek() == JsonToken.NUMBER) {
                  opacity0 = opacity1 = (float)in.nextDouble();
                  continue;
               }

               if (in.peek() == JsonToken.BEGIN_ARRAY) {
                  float[] array = JsonHelper.readArray(in, new float[2], t -> t);
                  opacity0 = array[0];
                  opacity1 = array[1];
                  continue;
               }

               if (in.peek() == JsonToken.BEGIN_OBJECT) {
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        name = in.nextName();
                        if (in.peek() == JsonToken.NUMBER) {
                           if (name.equals("start")) {
                              opacity0 = (float)in.nextDouble();
                              continue;
                           }

                           if (name.equals("end")) {
                              opacity1 = (float)in.nextDouble();
                              continue;
                           }
                        }
                     }

                     in.skipValue();
                  }

                  in.endObject();
                  continue;
               }
            } else {
               if (name.equals("scale") && in.peek() == JsonToken.NUMBER) {
                  scale = (float)in.nextDouble();
                  continue;
               }

               if (renderer != null) {
                  renderer.read(in, name, in.peek());
                  continue;
               }
            }
         }

         in.skipValue();
      }

      in.endObject();
      return renderer != null ? new BeamAspect(renderer, opacity0, opacity1, scale) : null;
   }
}
