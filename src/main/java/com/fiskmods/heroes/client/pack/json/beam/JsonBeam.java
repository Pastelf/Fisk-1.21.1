package com.fiskmods.heroes.client.pack.json.beam;

import com.fiskmods.heroes.client.pack.json.IJsonObject;
import com.fiskmods.heroes.client.pack.json.JsonObjectReader;
import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Um renderizador de feixe (models/beams/*.json): uma lista de aspectos (laser, raio, linha) desenhados um depois do outro. */
public class JsonBeam implements IJsonObject<JsonBeam> {
   public static final String MODEL_DIR = "models/beams/";
   public static final GsonBuilder GSON_FACTORY = new GsonBuilder().registerTypeAdapter(JsonBeam.class, new JsonBeam.Adapter());
   public static final JsonObjectReader<JsonBeam> READER = new JsonObjectReader<>(JsonBeam.class, "beam renderer", "models/beams/", GSON_FACTORY);
   public String parent;
   public List<BeamAspect> aspects = new ArrayList<>();

   @Override
   public String getParent() {
      return this.parent;
   }

   public void inherit(JsonBeam parent) throws IOException {
      if (!parent.aspects.isEmpty()) {
         if (this.aspects.isEmpty()) {
            this.aspects = new ArrayList<>(parent.aspects);
         } else {
            List<BeamAspect> list = this.aspects;
            this.aspects = new ArrayList<>(parent.aspects);
            this.aspects.addAll(list);
         }
      }
   }

   @Override
   public void init(ResourceProvider manager) throws IOException {
      if (this.aspects.isEmpty()) {
         throw new IOException(String.format("Beam can't have no aspects!"));
      }
   }

   public static class Adapter extends JsonTypeDeserializer<JsonBeam> {
      public JsonBeam deserialize(JsonReader in) throws IOException {
         JsonBeam beam = new JsonBeam();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("parent") && in.peek() == JsonToken.STRING) {
                  beam.parent = in.nextString();
                  continue;
               }

               if (name.equals("aspects") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  in.beginArray();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.BEGIN_OBJECT) {
                        BeamAspect aspect = BeamAspect.read(in);
                        if (aspect != null) {
                           beam.aspects.add(aspect);
                        }
                     } else {
                        in.skipValue();
                     }
                  }

                  in.endArray();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return beam;
      }
   }
}
