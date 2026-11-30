package com.fiskmods.heroes.client.pack.json.trail;

import com.google.gson.stream.JsonReader;
import java.io.IOException;

public class JsonConstant<T> {
   public final Class<T> type;
   public final String name;
   public final T defVal;
   private String key;
   private T value;

   public JsonConstant(String s, Class<T> c, T def) {
      this.name = s;
      this.type = c;
      this.defVal = def;
   }

   public T get() {
      return this.value == null ? this.defVal : this.value;
   }

   @SuppressWarnings("unchecked")
   public JsonConstant<T> set(Object obj) {
      if (obj != null) {
         if (obj instanceof String) {
            if (this.type == Integer.class) {
               obj = Integer.decode(String.valueOf(obj));
            } else if (this.type == Long.class) {
               obj = Long.decode(String.valueOf(obj));
            } else if (Number.class.isAssignableFrom(this.type)) {
               obj = Double.valueOf(String.valueOf(obj));
            } else if (this.type == Boolean.class) {
               obj = Boolean.valueOf(String.valueOf(obj));
            }
         }

         if (Number.class.isAssignableFrom(this.type) && !this.type.isAssignableFrom(obj.getClass())) {
            Number num = (Number)obj;
            if (this.type == Integer.class) {
               obj = num.intValue();
            } else if (this.type == Long.class) {
               obj = num.longValue();
            } else if (this.type == Byte.class) {
               obj = num.byteValue();
            } else if (this.type == Short.class) {
               obj = num.shortValue();
            } else if (this.type == Float.class) {
               obj = num.floatValue();
            }
         }

         if (!this.type.isInstance(obj)) {
            throw new ClassCastException(String.format("Field %s of type %s cannot be cast to %s!", this.name, this.type.getName(), obj.getClass().getName()));
         }
      }

      this.value = (T)obj; // checado pelo isInstance acima
      return this;
   }

   public void load(String k) {
      this.key = k;
   }

   public void inherit(JsonConstant<T> parent) {
      if (this.key == null && this.value == null) {
         this.key = parent.key;
         this.set(parent.get());
      }
   }

   public void postInit(JsonTrail trail) throws IOException {
      if (this.key != null) {
         if (!trail.constants.containsKey(this.key)) {
            throw new IOException(String.format("Unresolved variable '%s'", this.key));
         }

         this.set(trail.constants.get(this.key));
      }
   }

   public void read(JsonReader in) throws IOException {
      switch (in.peek()) {
         case BOOLEAN:
            this.set(in.nextBoolean());
            break;
         case NUMBER:
            if (Number.class.isAssignableFrom(this.type)) {
               this.set(in.nextDouble());
            } else {
               in.skipValue();
            }
            break;
         case STRING:
            String s = in.nextString();
            if (this.type == String.class) {
               this.set(s);
            } else if (s.startsWith("@")) {
               this.load(s.substring(1));
            } else if (this.type == Integer.class || this.type == Long.class || this.type == Boolean.class) {
               this.set(s);
            }
            break;
         default:
            in.skipValue();
      }
   }
}
