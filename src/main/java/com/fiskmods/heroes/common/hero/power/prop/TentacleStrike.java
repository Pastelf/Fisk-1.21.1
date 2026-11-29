package com.fiskmods.heroes.common.hero.power.prop;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.hero.power.PowerPropertyObj;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.Function;

public class TentacleStrike implements IPowerProperty<TentacleStrike> {
   public static final TentacleStrike NULL = new TentacleStrike(null, 0) {
      @Override
      public int getChargeTime() {
         return 0;
      }
   };
   private DamageProfile profile;
   private final int chargeTime;
   private Rule<Float> chargeTimeRule;

   public TentacleStrike(DamageProfile profile, int chargeTime) {
      this.profile = profile;
      this.chargeTime = chargeTime;
   }

   public TentacleStrike init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      if (this.profile != null) {
         this.profile = this.profile.init(entry, key.add("damageProfile"), getter);
      }

      this.chargeTimeRule = getter.apply(key.add("chargeTime"));
      return this;
   }

   public DamageProfile getProfile() {
      return this.profile;
   }

   public int getChargeTime() {
      return Math.round((float)this.chargeTime * this.chargeTimeRule.get());
   }

   public static TentacleStrike read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         return null;
      } else {
         DamageProfile profile = DamageProfiles.TENTACLE_STRIKE;
         int chargeTime = 20;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("chargeTime") && in.peek() == JsonToken.NUMBER) {
                  chargeTime = (int)in.nextDouble();
                  continue;
               }

               if (name.equals("damageProfile")) {
                  DamageProfile profile1 = DamageProfile.read(in);
                  if (profile1 != null) {
                     profile = profile1;
                     continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
         return new TentacleStrike(profile, chargeTime);
      }
   }

   public static class Property extends PowerPropertyObj<TentacleStrike> {
      public Property(String name) {
         super(name, JsonType.TENTACLE_STRIKE);
      }

      @Override
      public void onRegister(Modifier modifier, PathJoiner key) {
         DamageProfile.registerRules(modifier, key.add("damageProfile"), this::registerRule);
         this.registerRule(key.add("chargeTime"), false);
      }
   }
}
