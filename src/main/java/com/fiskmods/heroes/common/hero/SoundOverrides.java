package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerRegistry;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class SoundOverrides {
   public final Map<SoundTrigger, Set<String>> suit;
   public final Map<SoundOverrides.ModifierTarget, Map<SoundTrigger, Set<String>>> powers;

   public SoundOverrides(Map<SoundTrigger, Set<String>> suit, Map<SoundOverrides.ModifierTarget, Map<SoundTrigger, Set<String>>> powers) {
      this.suit = suit;
      this.powers = powers;
   }

   public static SoundOverrides read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         return null;
      } else {
         Map<SoundTrigger, Set<String>> suit = new EnumMap<>(SoundTrigger.class);
         Map<SoundOverrides.ModifierTarget, Map<SoundTrigger, Set<String>>> powers = new HashMap<>();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (in.peek() == JsonToken.BEGIN_OBJECT) {
                  if (name.equals("suit")) {
                     readTriggers(in, suit);
                     continue;
                  }

                  if (name.equals("powers")) {
                     in.beginObject();

                     while (in.hasNext()) {
                        if (in.peek() == JsonToken.NAME) {
                           String powerName = in.nextName();
                           if (in.peek() == JsonToken.BEGIN_OBJECT) {
                              in.beginObject();

                              while (in.hasNext()) {
                                 if (in.peek() == JsonToken.NAME) {
                                    name = in.nextName();
                                    String id = name;
                                    if (name.contains("|")) {
                                       String[] astring = name.split("\\|");
                                       name = astring[0];
                                       id = astring[1];
                                    }

                                    if (in.peek() == JsonToken.BEGIN_OBJECT) {
                                       SoundOverrides.ModifierTarget target = new SoundOverrides.ModifierTarget(powerName, name, id);
                                       readTriggers(in, powers.computeIfAbsent(target, k -> new EnumMap<>(SoundTrigger.class)));
                                       continue;
                                    }
                                 }

                                 in.skipValue();
                              }

                              in.endObject();
                              continue;
                           }
                        }

                        in.skipValue();
                     }

                     in.endObject();
                     continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
         return new SoundOverrides(suit, powers);
      }
   }

   public static void readTriggers(JsonReader in, Map<SoundTrigger, Set<String>> map) throws IOException {
      in.beginObject();

      while (true) {
         while (true) {
            if (!in.hasNext()) {
               in.endObject();
               return;
            }

            if (in.peek() != JsonToken.NAME) {
               break;
            }

            String name = in.nextName();

            try {
               SoundTrigger trigger = SoundTrigger.valueOf(name);
               Set<String> set = JsonHelper.readStringSet(in, true);
               if (set == null) {
                  break;
               }

               map.put(trigger, set);
            } catch (IllegalArgumentException var5) {
               HeroPackEngine.warnWithPath("Unknown sound event trigger '{}'", name);
               break;
            }
         }

         in.skipValue();
      }
   }

   public static class ModifierTarget {
      public final String power;
      public final String modifier;
      public final String id;

      public ModifierTarget(String power, String modifier, String id) {
         this.power = power;
         this.modifier = modifier;
         this.id = id;
      }

      public boolean matches(ModifierEntry e) {
         return this.power.equals(e.getPower().getName()) && this.modifier.equals(e.modifier.getName()) && Objects.equals(this.id, e.id);
      }

      public boolean verify() {
         if (PowerRegistry.get(this.power) == null) {
            HeroPackEngine.warnWithPath("Unknown Power '{}'", this.power);
            return false;
         } else if (Modifier.getModifierFromName(this.modifier) == null) {
            HeroPackEngine.warnWithPath("Unknown Modifier '{}'", this.modifier);
            return false;
         } else {
            return true;
         }
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.id, this.modifier, this.power);
      }

      @Override
      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         } else if (!(obj instanceof SoundOverrides.ModifierTarget)) {
            return false;
         } else {
            SoundOverrides.ModifierTarget other = (SoundOverrides.ModifierTarget)obj;
            return Objects.equals(this.id, other.id) && Objects.equals(this.modifier, other.modifier) && Objects.equals(this.power, other.power);
         }
      }
   }
}
