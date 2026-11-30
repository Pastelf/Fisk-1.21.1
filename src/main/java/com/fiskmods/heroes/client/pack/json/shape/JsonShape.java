package com.fiskmods.heroes.client.pack.json.shape;

import com.fiskmods.heroes.client.pack.json.IJsonObject;
import com.fiskmods.heroes.client.pack.json.JsonObjectReader;
import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Uma forma (models/shapes/*.json) desenhada em linhas pelo efeito "lines": círculos, linhas soltas ou caixas (wireframe). */
public class JsonShape implements IJsonObject<JsonShape> {
   public static final String MODEL_DIR = "models/shapes/";
   public static final GsonBuilder GSON_FACTORY = new GsonBuilder().registerTypeAdapter(JsonShape.class, new JsonShape.Adapter());
   public static final JsonObjectReader<JsonShape> READER = new JsonObjectReader<>(JsonShape.class, "shape renderer", "models/shapes/", GSON_FACTORY);
   public String parent;
   public Float maxAngle;
   public ShapeDataFormat dataFormat = ShapeDataFormat.CIRCLES;
   public List<ShapeEntry> shapes = new ArrayList<>();

   @Override
   public String getParent() {
      return this.parent;
   }

   public void inherit(JsonShape parent) throws IOException {
      if (this.shapes == null && parent.shapes != null) {
         this.shapes = parent.shapes;
      }

      if (!parent.shapes.isEmpty()) {
         if (this.shapes.isEmpty()) {
            this.shapes = new ArrayList<>(parent.shapes);
         } else {
            List<ShapeEntry> list = this.shapes;
            this.shapes = new ArrayList<>(parent.shapes);
            this.shapes.addAll(list);
         }
      }

      if (this.maxAngle == null && parent.maxAngle != null) {
         this.maxAngle = parent.maxAngle;
      }
   }

   @Override
   public void init(ResourceProvider manager) throws IOException {
      if (this.shapes == null) {
         throw new IOException("Shape can't have no component shape data!");
      } else {
         if (this.maxAngle == null) {
            this.maxAngle = 360.0F;
         }
      }
   }

   public static class Adapter extends JsonTypeDeserializer<JsonShape> {
      public JsonShape deserialize(JsonReader in) throws IOException {
         JsonShape shape = new JsonShape();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("parent") && in.peek() == JsonToken.STRING) {
                  shape.parent = in.nextString();
                  continue;
               }

               if (name.equals("shapes") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  in.beginArray();

                  while (in.hasNext()) {
                     ShapeEntry entry = ShapeEntry.read(in, shape.dataFormat.format);
                     if (entry != null) {
                        shape.shapes.add(entry);
                     }
                  }

                  in.endArray();
                  continue;
               }

               if (name.equals("dataFormat") && in.peek() == JsonToken.STRING) {
                  try {
                     shape.dataFormat = ShapeDataFormat.valueOf(name = in.nextString());
                  } catch (IllegalArgumentException var5) {
                     HeroPackEngine.warnWithPath("Unknown ShapeDataFormat '{}'", name);
                  }
                  continue;
               }

               if (name.equals("maxAngle") && in.peek() == JsonToken.NUMBER) {
                  shape.maxAngle = (float)in.nextDouble();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return shape;
      }
   }
}
