package com.fiskmods.heroes.client.pack.json;

import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.type.DamageType;
import com.fiskmods.heroes.common.damage.type.DamageTypeRegistry;
import com.fiskmods.heroes.common.data.effect.EffectContainer;
import com.fiskmods.heroes.common.equipment.EquipmentSet;
import com.fiskmods.heroes.common.hero.power.prop.BarrelRoll;
import com.fiskmods.heroes.common.hero.power.prop.Climbing;
import com.fiskmods.heroes.common.hero.power.prop.Collision;
import com.fiskmods.heroes.common.hero.power.prop.Cooldown;
import com.fiskmods.heroes.common.hero.power.prop.DamageBonus;
import com.fiskmods.heroes.common.hero.power.prop.Gliding;
import com.fiskmods.heroes.common.hero.power.prop.Grabbables;
import com.fiskmods.heroes.common.hero.power.prop.Leaping;
import com.fiskmods.heroes.common.hero.power.prop.PotionArray;
import com.fiskmods.heroes.common.hero.power.prop.Telekinesis;
import com.fiskmods.heroes.common.hero.power.prop.TentacleStrike;
import com.fiskmods.heroes.common.hero.power.prop.Tentacles;
import com.fiskmods.heroes.common.hero.power.prop.Transformation;
import com.fiskmods.heroes.common.shield.Coverage;
import com.fiskmods.heroes.common.shield.Shield;
import com.fiskmods.heroes.common.spell.SpellSet;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public enum JsonType {
   FLOAT(in -> in.peek() == JsonToken.NUMBER ? (float)in.nextDouble() : null),
   INTEGER(in -> in.peek() == JsonToken.NUMBER ? (int)in.nextDouble() : null),
   BOOLEAN(in -> in.peek() == JsonToken.BOOLEAN ? in.nextBoolean() : null),
   STRING(in -> in.peek() == JsonToken.STRING ? in.nextString() : null),
   INT_ARRAY(in -> {
      if (in.peek() == JsonToken.BEGIN_ARRAY) {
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
         return list.toArray(new Integer[0]);
      } else {
         return null;
      }
   }),
   FLOAT_ARRAY(in -> {
      if (in.peek() == JsonToken.BEGIN_ARRAY) {
         List<Float> list = new ArrayList<>();
         in.beginArray();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NUMBER) {
               list.add((float)in.nextDouble());
            } else {
               in.skipValue();
            }
         }

         in.endArray();
         return list.toArray(new Float[0]);
      } else {
         return null;
      }
   }),
   DAMAGE_TYPE(in -> {
      if (in.peek() == JsonToken.STRING) {
         String s = in.nextString();
         DamageType type = DamageTypeRegistry.get(s);
         if (type != null) {
            return type;
         }

         HeroPackEngine.warnWithPath("Unknown DamageType '{}'", s);
      }

      return null;
   }),
   DAMAGE_PROFILE(DamageProfile::read),
   TRANSFORMATION(Transformation::read),
   COOLDOWN(Cooldown::read),
   EQUIPMENT(EquipmentSet::read),
   SPELLS(SpellSet::read),
   TELEKINESIS(Telekinesis::read),
   GRABBABLES(Grabbables::read),
   EFFECT_LIST(EffectContainer::readList),
   SOUND_DISPATCHER(SoundDispatcher::read),
   TENTACLES(Tentacles::read),
   CLIMBING(Climbing::read),
   TENTACLE_STRIKE(TentacleStrike::read),
   DAMAGE_BONUS(DamageBonus::read),
   COVERAGE(Coverage::read),
   LEAPING(Leaping::read),
   GLIDING(Gliding::read),
   POTION_ARRAY(PotionArray::read),
   SHIELD(Shield::read),
   COLLISION(Collision::read),
   BARREL_ROLL(BarrelRoll::read);

   private final JsonType.Reader reader;

   private JsonType(JsonType.Reader reader) {
      this.reader = reader;
   }

   public Object read(JsonReader in) throws IOException {
      return this.reader.read(in);
   }

   private interface Reader {
      Object read(JsonReader var1) throws IOException;
   }
}
