package com.fiskmods.heroes.common.equipment;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class EquipmentGrenade extends Equipment {
   private DamageProfile damageProfile = DamageProfiles.GRENADE;
   private boolean isInstant;
   private boolean affectsUser = true;
   private int fuseTime = 50;
   private float radius = 8.0F;
   private Rule<Float> fuseTimeRule;
   private Rule<Float> radiusRule;

   public EquipmentGrenade(EquipmentType type, EquipmentSet set) {
      super(type, set);
   }

   @Override
   public Equipment init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.damageProfile = this.damageProfile.init(entry, key.add("damageProfile"), getter);
      this.fuseTimeRule = getter.apply(key.add("fuseTime"));
      this.radiusRule = getter.apply(key.add("radius"));
      return super.init(entry, key, getter);
   }

   @Override
   public Function<LivingEntity, Entity> projectileFactory() {
      // STUB(port): new EntityGrenade(world, entity, damageProfile, isInstant, affectsUser, fuseTime, radius) quando a entidade existir
      return null;
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("damageProfile")) {
         DamageProfile profile = DamageProfile.read(in);
         if (profile != null) {
            this.damageProfile = profile;
         } else {
            in.skipValue();
         }
      } else if (name.equals("isInstant") && next == JsonToken.BOOLEAN) {
         this.isInstant = in.nextBoolean();
      } else if (name.equals("affectsUser") && next == JsonToken.BOOLEAN) {
         this.affectsUser = in.nextBoolean();
      } else if (name.equals("fuseTime") && next == JsonToken.NUMBER) {
         this.fuseTime = (int)in.nextDouble();
      } else if (name.equals("radius") && next == JsonToken.NUMBER) {
         this.radius = (float)in.nextDouble();
      } else {
         super.read(in, name, next);
      }
   }

   public static class Type extends EquipmentType {
      public Type(int uses, int cooldown) {
         super(uses, cooldown, (t, u) -> new EquipmentGrenade(t, u));
      }

      @Override
      public void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
         super.registerRules(modifier, key, factory);
         DamageProfile.registerRules(modifier, key.add("damageProfile"), factory);
         factory.apply(key.add("fuseTime"), false);
         factory.apply(key.add("radius"), false);
      }
   }
}
