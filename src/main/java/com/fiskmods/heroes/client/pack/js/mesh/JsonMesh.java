package com.fiskmods.heroes.client.pack.js.mesh;

import com.fiskmods.heroes.client.pack.json.IJsonObject;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.JsonObjectReader;
import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Uma malha composta (.mesh.json): as camadas (malhas em JS) são aplicadas uma depois da outra. */
public class JsonMesh implements IJsonObject<JsonMesh> {
   public static final GsonBuilder GSON_FACTORY = new GsonBuilder().registerTypeAdapter(JsonMesh.class, new JsonMesh.Adapter());
   public static final JsonObjectReader<JsonMesh> READER = new JsonObjectReader<>(JsonMesh.class, "mesh.json mesh", "models/mesh/", GSON_FACTORY);
   private final List<String> layers = new ArrayList<>();
   private IMesh meshObject;

   @Override
   public String getParent() {
      return null;
   }

   @Override
   public void inherit(JsonMesh parent) throws IOException {
   }

   @Override
   public void init(ResourceProvider manager) throws IOException {
      if (this.layers.isEmpty()) {
         throw new IOException("Compound mesh can't have no layers!");
      } else if (this.layers.size() == 1) {
         this.meshObject = Mesh.read(manager, ResourceLocation.parse(this.layers.get(0)));
      } else {
         final List<IMesh> list = new ArrayList<>();
         for (String layer : this.layers) {
            list.add(Mesh.READER.read(manager, ResourceLocation.parse(layer)).object);
         }

         this.meshObject = new IMesh() {
            @Override
            public void loadData(JSEntity entity, Object data, float width, float length, MeshResolution res) {
               list.forEach(t -> t.loadData(entity, data, width, length, res));
            }

            @Override
            public void evaluate(MeshVertex mesh, float x, float y, float width, float length) {
               list.forEach(t -> t.evaluate(mesh, x, y, width, length));
            }
         };
      }
   }

   public IMesh get() {
      return this.meshObject;
   }

   public static class Adapter extends JsonTypeDeserializer<JsonMesh> {
      @Override
      public JsonMesh deserialize(JsonReader in) throws IOException {
         JsonMesh mesh = new JsonMesh();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("layers") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  JsonHelper.iterateStrings(in, s -> {
                     if (s.endsWith(".mesh.json")) {
                        throw new IllegalArgumentException("Cannot reference another mesh.json file as a layer: " + s);
                     } else {
                        mesh.layers.add(s);
                     }
                  });
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return mesh;
      }
   }
}
