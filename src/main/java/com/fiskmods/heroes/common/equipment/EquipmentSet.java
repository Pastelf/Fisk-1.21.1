package com.fiskmods.heroes.common.equipment;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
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

public class EquipmentSet extends ArrayList<Equipment> implements IPowerProperty<EquipmentSet> {
   public static final EquipmentSet ALL = new EquipmentSet();
   private ModifierEntry modifierEntry;

   public EquipmentSet init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.modifierEntry = entry;
      this.forEach(t -> {
         ResourceLocation name = t.equipmentType.getRegistryName();
         t.init(entry, key.restart(name.getNamespace() + ":equipment").add(name.getPath()), getter);
      });
      return this;
   }

   public ModifierEntry getModifierEntry() {
      return this.modifierEntry;
   }

   public Equipment get(int index) {
      return index >= 0 && index < this.size() ? (Equipment)super.get(index) : null;
   }

   public boolean add(Equipment e) {
      e.id = this.size();
      return super.add(e);
   }

   public Equipment getActive(LivingEntity entity) {
      int index;
      return (index = Vars.UTILITY_BELT_TYPE.get(entity)) >= 0 ? this.get(Math.min(index, this.size() - 1)) : EquipmentType.FISTS.getDefault();
   }

   public static EquipmentSet get(LivingEntity entity, Hero hero) {
      ModifierEntry e;
      return hero != null && (e = hero.getEnabledModifier(entity, Modifier.EQUIPMENT)) != null ? e.get(PowerProperty.EQUIPMENT) : ALL;
   }

   public static EquipmentSet read(JsonReader in) throws IOException {
      EquipmentSet set = new EquipmentSet();
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            EquipmentType type = EquipmentType.getEquipmentFromName(name);
            if (type == null) {
               HeroPackEngine.warnWithPath("Unknown Equipment '{}'", name);
            } else if (in.peek() == JsonToken.BEGIN_OBJECT) {
               HeroPackEngine.getNavigator().push(name);
               Equipment equipment = type.constructor.apply(set);
               in.beginObject();

               while (in.hasNext()) {
                  if (in.peek() == JsonToken.NAME) {
                     name = in.nextName();
                     equipment.read(in, name, in.peek());
                  } else {
                     in.skipValue();
                  }
               }

               in.endObject();
               set.add(equipment);
               HeroPackEngine.getNavigator().back();
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return set;
   }

   public static class Property extends PowerPropertyObj<EquipmentSet> {
      public Property(String name) {
         super(name, JsonType.EQUIPMENT);
      }

      @Override
      public void onRegister(Modifier modifier, PathJoiner key) {
         for (EquipmentType type : EquipmentType.REGISTRY) {
            ResourceLocation name = type.getRegistryName();
            type.registerRules(modifier, key.restart(name.getNamespace() + ":equipment").add(name.getPath()), this::registerRule);
         }
      }
   }
}
