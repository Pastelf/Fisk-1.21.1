package com.fiskmods.heroes.client.pack.json;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;

public abstract class JsonTypeDeserializer<T> extends TypeAdapter<T> {
   public final void write(JsonWriter out, T value) throws IOException {
      throw new IllegalStateException(String.format("Type %s cannot be JSON serialized!", this.getClass().getName()));
   }

   public T read(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.NULL) {
         in.nextNull();
         return null;
      } else {
         return this.deserialize(in);
      }
   }

   public abstract T deserialize(JsonReader var1) throws IOException;
}
