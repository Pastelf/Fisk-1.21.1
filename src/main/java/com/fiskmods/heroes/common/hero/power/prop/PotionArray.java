package com.fiskmods.heroes.common.hero.power.prop;

import com.fiskmods.heroes.common.data.effect.EffectRegistry;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

/** Port: os números nos heropacks são os IDs do 1.7.10; o array guarda os IDs do registro da 1.21 ({@link EffectRegistry#getId}). */
public class PotionArray {
   public static Integer[] read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_ARRAY) {
         return null;
      } else {
         List<Integer> list = new ArrayList<>();
         in.beginArray();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NUMBER) {
               int id = (int)in.nextDouble();
               Holder<MobEffect> potion;
               if ((potion = EffectRegistry.getLegacy(id)) != null) {
                  list.add(EffectRegistry.getId(potion));
               } else {
                  HeroPackEngine.warnWithPath("Unknown PotionEffect with id {}", id);
               }
            } else if (in.peek() == JsonToken.STRING) {
               String name = in.nextString();
               Holder<MobEffect> potion;
               if ((potion = EffectRegistry.get(name)) != null) {
                  list.add(EffectRegistry.getId(potion));
               } else {
                  HeroPackEngine.warnWithPath("Unknown PotionEffect '{}'", name);
               }
            } else {
               in.skipValue();
            }
         }

         in.endArray();
         return list.toArray(new Integer[0]);
      }
   }
}
