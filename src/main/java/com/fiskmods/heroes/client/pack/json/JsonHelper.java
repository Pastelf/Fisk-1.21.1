package com.fiskmods.heroes.client.pack.json;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import com.fiskmods.heroes.util.function.HandledConsumer;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

public class JsonHelper {
   public static int readInt(JsonReader in, int defValue) throws IOException {
      try {
         switch (in.peek()) {
            case NUMBER:
               return in.nextInt();
            case STRING:
               return Integer.decode(in.nextString());
            default:
               in.skipValue();
               return defValue;
         }
      } catch (NumberFormatException var3) {
         throw new IOException(var3);
      }
   }

   public static float[] readArray(JsonReader in, float[] array, Function<Float, Float> func) throws IOException {
      int index = -1;
      in.beginArray();

      while (in.hasNext()) {
         if (index + 1 < array.length && in.peek() == JsonToken.NUMBER) {
            index++;
            array[index] = func.apply((float)in.nextDouble());
         } else {
            in.skipValue();
         }
      }

      in.endArray();
      return array;
   }

   public static int[] readArray(JsonReader in, int[] array) throws IOException {
      int index = -1;
      in.beginArray();

      while (in.hasNext()) {
         if (index + 1 < array.length && in.peek() == JsonToken.NUMBER) {
            index++;
            array[index] = (int)in.nextDouble();
         } else {
            in.skipValue();
         }
      }

      in.endArray();
      return array;
   }

   public static float[] readArray2f(JsonReader in) throws IOException {
      return readArray(in, new float[2], f -> f);
   }

   public static float[] readArray3f(JsonReader in) throws IOException {
      return readArray(in, new float[3], f -> f);
   }

   public static float[] readArray(JsonReader in, Function<Float, Float> func) throws IOException {
      List<Float> list = new ArrayList<>();
      in.beginArray();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NUMBER) {
            list.add(func.apply((float)in.nextDouble()));
         } else {
            in.skipValue();
         }
      }

      in.endArray();
      float[] array = new float[list.size()];

      for (int i = 0; i < array.length; i++) {
         array[i] = list.get(i);
      }

      return array;
   }

   public static int[] readArrayi(JsonReader in) throws IOException {
      List<Integer> list = new ArrayList<>();
      in.beginArray();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NUMBER) {
            list.add((int)in.nextDouble());
         } else {
            in.skipValue();
         }
      }

      in.endArray();
      int[] array = new int[list.size()];

      for (int i = 0; i < array.length; i++) {
         array[i] = list.get(i);
      }

      return array;
   }

   public static <T extends Enum<T>, C extends Collection<T>> C readEnumCollection(JsonReader in, C collection, Function<String, T> func) throws IOException {
      in.beginArray();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.STRING) {
            try {
               collection.add(func.apply(in.nextString()));
            } catch (IllegalArgumentException var4) {
            }
         } else {
            in.skipValue();
         }
      }

      in.endArray();
      return collection;
   }

   public static <T extends Enum<T>> Set<T> readEnumSet(JsonReader in, Function<String, T> func) throws IOException {
      return readEnumCollection(in, new HashSet<>(), func);
   }

   public static <T extends Enum<T>> List<T> readEnumList(JsonReader in, Function<String, T> func) throws IOException {
      return readEnumCollection(in, new ArrayList<>(), func);
   }

   public static void iterateStrings(JsonReader in, HandledConsumer<String, IOException> c) throws IOException {
      in.beginArray();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.STRING) {
            c.accept(in.nextString());
         } else {
            in.skipValue();
         }
      }

      in.endArray();
   }

   public static <T extends Collection<String>> T readStringCollection(JsonReader in, T collection) throws IOException {
      iterateStrings(in, collection::add);
      return collection;
   }

   public static List<String> readStringList(JsonReader in) throws IOException {
      return readStringCollection(in, new ArrayList<>());
   }

   public static List<String> readStringList(JsonReader in, boolean includeSingletons) throws IOException {
      if (includeSingletons) {
         if (in.peek() == JsonToken.STRING) {
            return Collections.singletonList(in.nextString());
         }

         if (in.peek() != JsonToken.BEGIN_ARRAY) {
            return null;
         }
      }

      return readStringCollection(in, new ArrayList<>());
   }

   public static String[] readStringArray(JsonReader in) throws IOException {
      return readStringList(in).toArray(new String[0]);
   }

   public static Set<String> readStringSet(JsonReader in, boolean includeSingletons) throws IOException {
      if (includeSingletons) {
         if (in.peek() == JsonToken.STRING) {
            return Collections.singleton(in.nextString());
         }

         if (in.peek() != JsonToken.BEGIN_ARRAY) {
            return null;
         }
      }

      return readStringCollection(in, new HashSet<>());
   }

   public static JsonElement elementFromJS(Object obj) {
      return convertFromJS(new Gson().toJsonTree(obj));
   }

   public static String fromJS(Object obj) {
      return elementFromJS(obj).toString();
   }

   public static String fromJSSafe(Object obj) {
      return obj == null ? null : (obj instanceof String ? String.valueOf(obj) : fromJS(obj));
   }

   private static JsonElement convertFromJS(JsonElement element) {
      if (element instanceof JsonObject) {
         JsonObject obj = (JsonObject)element;
         if (obj.has("0")) {
            JsonArray array = new JsonArray();
            obj.entrySet().forEach(e -> array.add(convertFromJS((JsonElement)e.getValue())));
            return array;
         } else {
            JsonObject newObj = new JsonObject();
            obj.entrySet().forEach(e -> newObj.add((String)e.getKey(), convertFromJS((JsonElement)e.getValue())));
            return newObj;
         }
      } else {
         return element;
      }
   }

   /** Port: IChatComponent → Component; o JSON é lido sem os registros (componentes com itens/entidades não são resolvidos). */
   public static Component readChatComponent(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.STRING) {
         return Component.literal(in.nextString());
      } else if (in.peek() == JsonToken.BEGIN_OBJECT) {
         return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(JsonToString.toString(in))).result().orElse(null);
      } else {
         in.skipValue();
         return null;
      }
   }
}
