package com.fiskmods.heroes.common.equipment;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class EquipmentProjectileWeb extends Equipment implements IWebGadget {
   private final IWebGadget.WebFunc constructor;
   private DamageProfile damageProfile = DamageProfiles.IMPACT_WEB;

   public EquipmentProjectileWeb(EquipmentType type, EquipmentSet set, IWebGadget.WebFunc func, DamageProfile profile) {
      super(type, set);
      this.constructor = func;
      this.damageProfile = profile;
   }

   @Override
   public void doUseAnimation(Player player) {
      IWebGadget.super.doUseAnimation(player);
   }

   @Override
   public Function<LivingEntity, Entity> projectileFactory() {
      return this.constructor == null ? null : t -> this.constructor.apply(t.level(), t, this.damageProfile, this.getShootSide(t));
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
      } else {
         super.read(in, name, next);
      }
   }

   public static class Type extends EquipmentType {
      public Type(int uses, int cooldown, IWebGadget.WebFunc func, DamageProfile profile) {
         super(uses, cooldown, (t, u) -> new EquipmentProjectileWeb(t, u, func, profile));
      }

      @Override
      public void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
         super.registerRules(modifier, key, factory);
         DamageProfile.registerRules(modifier, key.add("damageProfile"), factory);
      }
   }
}
