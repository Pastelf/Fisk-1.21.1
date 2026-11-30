package com.fiskmods.heroes.client.pack.json.trail;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

public abstract class JsonConstantContainer {
   private final Map<String, JsonConstant<?>> map = new HashMap<>();

   protected <T> JsonConstant<T> init(String key, Class<T> type, T defVal) {
      JsonConstant<T> constant = new JsonConstant<>(key, type, defVal);
      this.map.put(key, constant);
      return constant;
   }

   public void inherit(JsonConstantContainer parent) throws IOException {
      for (Entry<String, JsonConstant<?>> e : this.map.entrySet()) {
         inheritUnchecked(e.getValue(), parent.map.get(e.getKey()));
      }
   }

   public void postInit(JsonTrail trail) throws IOException {
      for (JsonConstant<?> constant : this.map.values()) {
         constant.postInit(trail);
      }
   }

   public JsonConstantContainer read(JsonReader in) throws IOException {
      in.beginObject();
      String name = "";

      while (in.hasNext()) {
         JsonToken next = in.peek();
         if (next == JsonToken.NAME) {
            name = in.nextName();
         } else if ((next == JsonToken.BOOLEAN || next == JsonToken.NULL || next == JsonToken.NUMBER || next == JsonToken.STRING) && this.map.containsKey(name)
            )
          {
            this.map.get(name).read(in);
         } else {
            in.skipValue();
         }
      }

      in.endObject();
      return this;
   }

   // Port: o original usava o tipo cru JsonConstant; o helper genérico evita o aviso de tipo sem mudar o comportamento.
   @SuppressWarnings("unchecked")
   private static <T> void inheritUnchecked(JsonConstant<T> constant, JsonConstant<?> parent) {
      constant.inherit((JsonConstant<T>)parent);
   }
}
