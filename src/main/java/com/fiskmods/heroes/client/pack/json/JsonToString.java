package com.fiskmods.heroes.client.pack.json;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.io.StringWriter;

public class JsonToString {
   private final StringWriter out = new StringWriter();
   private final JsonWriter writer = new JsonWriter(this.out);
   private final JsonReader in;

   public JsonToString(JsonReader reader) {
      this.in = reader;
   }

   public static String toString(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT && in.peek() != JsonToken.BEGIN_ARRAY) {
         switch (in.peek()) {
            case BOOLEAN:
               return String.valueOf(in.nextBoolean());
            case NUMBER:
               return String.valueOf(in.nextDouble());
            case STRING:
               return in.nextString();
            default:
               in.skipValue();
               return "null";
         }
      } else {
         JsonToString s = new JsonToString(in);
         s.read();
         return s.toString();
      }
   }

   public void read() throws IOException {
      switch (this.in.peek()) {
         case BOOLEAN:
            this.writer.value(this.in.nextBoolean());
            break;
         case NUMBER:
            this.writer.value(this.in.nextDouble());
            break;
         case STRING:
            this.writer.value(this.in.nextString());
            break;
         case BEGIN_ARRAY:
            this.in.beginArray();
            this.writer.beginArray();

            while (this.in.hasNext()) {
               this.read();
            }

            this.read();
            break;
         case BEGIN_OBJECT:
            this.in.beginObject();
            this.writer.beginObject();

            while (this.in.hasNext()) {
               this.read();
            }

            this.read();
            break;
         case END_ARRAY:
            this.in.endArray();
            this.writer.endArray();
            break;
         case END_OBJECT:
            this.in.endObject();
            this.writer.endObject();
            break;
         case NAME:
            this.writer.name(this.in.nextName());
            break;
         case NULL:
            this.in.nextNull();
            this.writer.nullValue();
            break;
         default:
            this.in.skipValue();
      }
   }

   @Override
   public String toString() {
      return this.out.toString();
   }
}
