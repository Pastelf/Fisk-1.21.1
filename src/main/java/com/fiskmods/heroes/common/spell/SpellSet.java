package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.PowerPropertyObj;
import com.fiskmods.heroes.common.hero.power.prop.IPowerProperty;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.function.Function;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.ResourceLocation;

public class SpellSet extends ArrayList<Spell> implements IPowerProperty<SpellSet> {
   public static final SpellSet ALL = new SpellSet();
   private ModifierEntry modifierEntry;

   public SpellSet init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.modifierEntry = entry;
      this.forEach(t -> {
         ResourceLocation name = t.spellType.getRegistryName();
         t.init(entry, key.restart(name.getNamespace() + ":spells").add(name.getPath()), getter);
      });
      return this;
   }

   public ModifierEntry getModifierEntry() {
      return this.modifierEntry;
   }

   public Spell get(int index) {
      return index >= 0 && index < this.size() ? (Spell)super.get(index) : null;
   }

   public boolean add(Spell e) {
      e.id = this.size();
      return super.add(e);
   }

   public static SpellSet get(LivingEntity entity, Hero hero) {
      ModifierEntry e;
      return hero != null && (e = hero.getEnabledModifier(entity, Modifier.SPELLCASTING)) != null ? e.get(PowerProperty.SPELLS) : ALL;
   }

   public static SpellSet read(JsonReader in) throws IOException {
      SpellSet set = new SpellSet();
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            SpellType type = SpellType.getSpellFromName(name);
            if (type == null) {
               HeroPackEngine.warnWithPath("Unknown SpellType '{}'", name);
            } else if (in.peek() == JsonToken.BEGIN_OBJECT) {
               HeroPackEngine.getNavigator().push(name);
               Spell spell = type.constructor.apply(set);
               in.beginObject();

               while (in.hasNext()) {
                  if (in.peek() == JsonToken.NAME) {
                     name = in.nextName();
                     spell.read(in, name, in.peek());
                  } else {
                     in.skipValue();
                  }
               }

               in.endObject();
               set.add(spell);
               HeroPackEngine.getNavigator().back();
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return set;
   }

   public static class Property extends PowerPropertyObj<SpellSet> {
      public Property(String name) {
         super(name, JsonType.SPELLS);
      }

      @Override
      public void onRegister(Modifier modifier, PathJoiner key) {
         for (SpellType type : SpellType.REGISTRY) {
            ResourceLocation name = type.getRegistryName();
            type.registerRules(modifier, key.restart(name.getNamespace() + ":spells").add(name.getPath()), this::registerRule);
         }
      }
   }
}
