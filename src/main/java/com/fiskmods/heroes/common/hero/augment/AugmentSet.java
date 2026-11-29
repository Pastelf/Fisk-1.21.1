package com.fiskmods.heroes.common.hero.augment;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableMap;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;

public class AugmentSet implements Iterable<AugmentEntry> {
   private final ImmutableMap<ArmorAttribute, AugmentEntry> augmentMap;
   private final AugmentEntry[] augmentArray;

   public AugmentSet(Map<ArmorAttribute, AugmentEntry> map) {
      this.augmentMap = map != null ? ImmutableMap.copyOf(map) : ImmutableMap.of();
      this.augmentArray = new AugmentEntry[this.augmentMap.size()];
      this.augmentMap.values().forEach(t -> this.augmentArray[t.index] = t);
   }

   public int size() {
      return this.augmentMap.size();
   }

   public boolean isEmpty() {
      return this.augmentMap.isEmpty();
   }

   public boolean isMaxed(AugmentContainer container) {
      for (int i = 0; i < this.augmentArray.length; i++) {
         if (container.get(i) < this.augmentArray[i].max - this.augmentArray[i].min) {
            return false;
         }
      }

      return true;
   }

   public ImmutableCollection<AugmentEntry> getAugments() {
      return this.augmentMap.values();
   }

   public AugmentEntry get(ArmorAttribute attribute) {
      return (AugmentEntry)this.augmentMap.get(attribute);
   }

   public AugmentEntry get(int index) {
      return index < this.augmentArray.length ? this.augmentArray[index] : null;
   }

   public int get(ArmorAttribute attribute, AugmentContainer c) {
      AugmentEntry e = this.get(attribute);
      return e != null ? c.get(e.index) : 0;
   }

   @Override
   public Iterator<AugmentEntry> iterator() {
      return this.getAugments().iterator();
   }

   public static class Adapter extends JsonTypeDeserializer<AugmentSet> {
      public AugmentSet deserialize(JsonReader in) throws IOException {
         Map<ArmorAttribute, AugmentEntry> map = null;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("attributes") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  in.beginObject();
                  map = new TreeMap<>();
                  int index = -1;

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME && map.size() < 6) {
                        ArmorAttribute attribute = ArmorAttribute.get(name = in.nextName());
                        if (attribute == null) {
                           HeroPackEngine.warnWithPath("Unknown Attribute '{}'", name);
                        } else {
                           if (in.peek() == JsonToken.BEGIN_ARRAY) {
                              map.put(attribute, new AugmentEntry(attribute, ++index, JsonHelper.readArray(in, new float[2], f -> f)));
                              continue;
                           }

                           if (in.peek() == JsonToken.NUMBER) {
                              map.put(attribute, new AugmentEntry(attribute, ++index, 0, (int)in.nextDouble()));
                              continue;
                           }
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
         return new AugmentSet(map);
      }
   }
}
