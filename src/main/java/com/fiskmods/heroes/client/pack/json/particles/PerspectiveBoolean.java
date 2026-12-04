package com.fiskmods.heroes.client.pack.json.particles;

import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import com.fiskmods.heroes.pack.js.JSScript;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.BiPredicate;

/** Uma condição do emissor: true/false ou uma expressão em JS com {@code entity} e {@code firstPerson}. */
public class PerspectiveBoolean {
   private BiPredicate<JSEntity, Boolean> value;

   public PerspectiveBoolean(boolean defValue) {
      this.value = (e, fp) -> defValue;
   }

   public boolean get(JSEntity entity, boolean firstPerson) {
      return this.value.test(entity, firstPerson);
   }

   public void read(JsonReader in, JsonToken next) throws IOException {
      if (next == JsonToken.BOOLEAN) {
         boolean b = in.nextBoolean();
         this.value = (e, fp) -> b;
      } else if (next == JsonToken.STRING) {
         String s = in.nextString();
         if (!s.equals("true") && !s.equals("false")) {
            JSScript script = JSScript.compileSilently(s);
            this.value = script != null
               ? (e, fp) -> FiskServerUtils.getAsBoolean(script.bind("entity", e).bind("firstPerson", fp).evalSilently(), false)
               : (e, fp) -> false;
         } else {
            boolean b = s.equals("true");
            this.value = (e, fp) -> b;
         }
      } else {
         // Port: o original não consumia o valor de outro tipo (o JsonReader quebrava no próximo nome).
         in.skipValue();
      }
   }
}
