package com.fiskmods.heroes.common.hero.power;

import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.UnmodifiableIterator;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.fiskmods.heroes.util.Phase;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.locale.Language;

public class Power implements Iterable<ModifierEntry>, Comparable<Power> {
   public static final Comparator<Power> COMPARATOR = Comparator.comparing(Power::getLocalizedName).thenComparing(Power::getUnlocalizedName);
   private final ImmutableMap<String, ModifierEntry> modifiers;
   private final ImmutableList<PowerHud> hudElements;
   private final ModifierEntry[] entries;
   private final String unlocalizedName;
   private String name;

   public Power(Map<String, ModifierEntry> map, List<PowerHud> list, String name) {
      this.modifiers = map != null ? ImmutableMap.copyOf(map) : ImmutableMap.of();
      this.hudElements = list != null ? ImmutableList.copyOf(list) : ImmutableList.of();
      this.unlocalizedName = name != null ? name : "power.unnamed";
      this.entries = (ModifierEntry[])this.modifiers.values().toArray(new ModifierEntry[0]);

      for (int i = 0; i < this.entries.length; i++) {
         this.entries[i].init(this, i);
      }
   }

   void register(ResourceLocation id) {
      if (this.name == null) {
         this.name = id.toString();
      }
   }

   public String getName() {
      return this.name;
   }

   public String getUnlocalizedName() {
      return this.unlocalizedName;
   }

   public String getLocalizedName() {
      return Language.getInstance().getOrDefault(this.getUnlocalizedName());
   }

   public Stream<PowerHud> getHudElements() {
      return this.hudElements.stream();
   }

   public int size() {
      return this.modifiers.size();
   }

   public boolean isEmpty() {
      return this.modifiers.isEmpty();
   }

   public boolean contains(Modifier modifier) {
      return this.entries().stream().anyMatch(t -> t.modifier == modifier);
   }

   public ImmutableCollection<ModifierEntry> entries() {
      return this.modifiers.values();
   }

   public ModifierEntry get(String id) {
      return (ModifierEntry)this.modifiers.get(id);
   }

   public ModifierEntry get(int index) {
      return index >= 0 && index < this.entries.length ? this.entries[index] : null;
   }

   public void updateModifiers(LivingEntity entity, Hero hero, Phase phase) {
      UnmodifiableIterator var4 = this.modifiers.values().iterator();

      while (var4.hasNext()) {
         ModifierEntry e = (ModifierEntry)var4.next();
         e.modifier.onUpdate(entity, hero, e, phase, hero.isModifierEnabled(entity, e));
      }
   }

   @Override
   public Iterator<ModifierEntry> iterator() {
      return this.entries().iterator();
   }

   public int compareTo(Power o) {
      return COMPARATOR.compare(this, o);
   }

   public static class Adapter extends JsonTypeDeserializer<Power> {
      public Power deserialize(JsonReader in) throws IOException {
         Map<String, ModifierEntry> modifiers = null;
         List<PowerHud> huds = null;
         String powerName = null;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("name") && in.peek() == JsonToken.STRING) {
                  powerName = in.nextString();
                  continue;
               }

               if (name.equals("modifiers") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  in.beginObject();
                  modifiers = new LinkedHashMap<>();
                  int index = -1;

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        name = in.nextName();
                        String id = name;
                        if (name.contains("|")) {
                           String[] astring = name.split("\\|");
                           name = astring[0];
                           id = astring[1];
                        }

                        Modifier modifier = Modifier.getModifierFromName(name);
                        if (modifier == null) {
                           HeroPackEngine.warnWithPath("Unknown Modifier '{}'", name);
                        } else if (in.peek() == JsonToken.BEGIN_OBJECT) {
                           HeroPackEngine.getNavigator().push(name);
                           Map<PowerProperty, Object> map = new HashMap<>();
                           in.beginObject();

                           while (in.hasNext()) {
                              if (in.peek() == JsonToken.NAME) {
                                 PowerProperty prop = PowerProperty.get(name = in.nextName());
                                 if (prop == null) {
                                    HeroPackEngine.warnWithPath("Unknown PowerProperty '{}'", name);
                                 } else if (modifier.getProperties().containsKey(prop)) {
                                    HeroPackEngine.getNavigator().push(name);
                                    Object value = prop.read(in);
                                    HeroPackEngine.getNavigator().back();
                                    if (value != null) {
                                       map.put(prop, value);
                                       continue;
                                    }
                                 }
                              }

                              in.skipValue();
                           }

                           modifiers.put(id, new ModifierEntry(modifier, id, map));
                           in.endObject();
                           HeroPackEngine.getNavigator().back();
                           continue;
                        }
                     }

                     in.skipValue();
                  }

                  modifiers = new TreeMap<>(modifiers);
                  in.endObject();
                  continue;
               }

               if (name.equals("hud") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  huds = new ArrayList<>();
                  in.beginArray();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.BEGIN_OBJECT) {
                        PowerHud hud = PowerHud.read(in);
                        if (hud != null) {
                           huds.add(hud);
                        }
                     } else {
                        in.skipValue();
                     }
                  }

                  in.endArray();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return new Power(modifiers, huds, powerName);
      }
   }
}
