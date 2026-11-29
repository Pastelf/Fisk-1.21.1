package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.hero.power.prop.WhipDamage;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.BiFunction;
import java.util.function.Function;

public class SpellWhip extends Spell {
   private WhipDamage whipDamage = new WhipDamage();

   public SpellWhip(SpellType type, SpellSet set) {
      super(type, set);
   }

   @Override
   public Spell init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.whipDamage.init(entry, key.add("whipDamage"), getter);
      return super.init(entry, key, getter);
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("whipBurn") && next == JsonToken.BEGIN_OBJECT) {
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               name = in.nextName();
               if (name.equals("frequency") && in.peek() == JsonToken.NUMBER) {
                  this.whipDamage.setBurnFrequency((int)in.nextDouble());
                  continue;
               }

               if (name.equals("damageProfile")) {
                  DamageProfile profile = DamageProfile.read(in);
                  if (profile != null) {
                     this.whipDamage.burnProfile = profile;
                     continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
      } else if (name.equals("damageProfile")) {
         DamageProfile profile = DamageProfile.read(in);
         if (profile != null) {
            this.whipDamage.damageProfile = profile;
         } else {
            in.skipValue();
         }
      } else {
         super.read(in, name, next);
      }
   }

   public static class Type extends SpellType {
      public Type(int useCooldown, String sequence, boolean duplicate) {
         super(useCooldown, sequence, duplicate, SpellWhip::new);
      }

      @Override
      public void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
         super.registerRules(modifier, key, factory);
         WhipDamage.registerRules(modifier, key.add("whipDamage"), factory);
      }
   }

   // STUB(port): comportamento ainda não portado: getWhipDamage, onTrigger
}
