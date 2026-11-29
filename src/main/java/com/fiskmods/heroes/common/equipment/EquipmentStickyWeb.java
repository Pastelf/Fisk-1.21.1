package com.fiskmods.heroes.common.equipment;

import com.fiskmods.heroes.common.config.Rule;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class EquipmentStickyWeb extends Equipment implements IWebGadget {
   private final EquipmentStickyWeb.StickyWebFunc constructor;
   private int dissolveTime = 120;
   private Rule<Float> dissolveTimeRule;

   public EquipmentStickyWeb(EquipmentType type, EquipmentSet set, EquipmentStickyWeb.StickyWebFunc func) {
      super(type, set);
      this.constructor = func;
   }

   @Override
   public Equipment init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.dissolveTimeRule = getter.apply(key.add("dissolveTime"));
      return super.init(entry, key, getter);
   }

   @Override
   public void doUseAnimation(Player player) {
      IWebGadget.super.doUseAnimation(player);
   }

   @Override
   public Function<LivingEntity, Entity> projectileFactory() {
      return this.constructor == null ? null : t -> this.constructor.apply(t.level(), t, Math.round((float)this.dissolveTime * this.dissolveTimeRule.get()), this.getShootSide(t));
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("dissolveTime") && next == JsonToken.NUMBER) {
         this.dissolveTime = (int)in.nextDouble();
      } else {
         super.read(in, name, next);
      }
   }

   interface StickyWebFunc {
      Entity apply(Level var1, LivingEntity var2, int var3, int var4);
   }

   public static class Type extends EquipmentType {
      public Type(int uses, int cooldown, EquipmentStickyWeb.StickyWebFunc func) {
         super(uses, cooldown, (t, u) -> new EquipmentStickyWeb(t, u, func));
      }

      @Override
      public void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
         super.registerRules(modifier, key, factory);
         factory.apply(key.add("dissolveTime"), false);
      }
   }
}
