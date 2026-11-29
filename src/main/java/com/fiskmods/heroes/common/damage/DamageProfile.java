package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.property.DamageProperty;
import com.fiskmods.heroes.common.damage.type.DamageType;
import com.fiskmods.heroes.common.damage.type.DamageTypeRegistry;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.hero.power.PowerPropertyObj;
import com.fiskmods.heroes.common.hero.power.prop.IPowerProperty;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.common.collect.ImmutableMap;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.world.entity.Entity;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;

public class DamageProfile implements IPowerProperty<DamageProfile> {
   private final Map<DamageType, Float> types = new HashMap<>();
   private final Map<DamageProperty, Object> properties = new HashMap<>();
   private final float damage;
   private Rule<Float> damageRule;
   private Collection<Entry<DamageProperty, Object>> sortedProps;

   public DamageProfile(float damage) {
      this.damage = damage;
   }

   public static void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
      factory.apply(key.add("damage"), false);
   }

   public DamageProfile init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      DamageProfile profile = this.copy();
      profile.damageRule = getter.apply(key.add("damage"));
      return profile;
   }

   public DamageProfile copy() {
      DamageProfile profile = new DamageProfile(this.damage);
      profile.properties.putAll(this.properties);
      profile.types.putAll(this.types);
      return profile;
   }

   public DamageProfile put(DamageType type, float fraction) {
      this.types.put(type, fraction);
      return this;
   }

   public <T> DamageProfile put(DamageProperty<T> property, T value) {
      this.properties.put(property, value);
      this.sortedProps = null;
      return this;
   }

   public ImmutableMap<DamageType, Float> types() {
      return ImmutableMap.copyOf(this.types);
   }

   public float damage() {
      return this.damageRule != null ? this.damage * this.damageRule.get() : this.damage;
   }

   public <T extends DamageSource & IExtendedDamage<T>> boolean apply(Entity target, Entity attacker, T source, Supplier<Float> damage, boolean hasNotify) {
      source.getExtendedDamage().clear();
      this.types.forEach(source.getExtendedDamage()::put);
      if (this.sortedProps == null) {
         this.sortedProps = this.properties.entrySet().stream().sorted((o1, o2) -> o1.getKey().compareTo(o2.getKey())).collect(Collectors.toList());
      }

      ByteBuf buf = Unpooled.buffer();
      float dmg = damage.get();

      for (Entry<DamageProperty, Object> e : this.sortedProps) {
         if ((dmg = e.getKey().pre(target, attacker, e.getValue(), source, dmg, hasNotify, buf)) <= 0.0F) {
            return false;
         }
      }

      boolean flag = target.hurt(source, dmg);
      this.sortedProps.forEach(ex -> ((DamageProperty)ex.getKey()).post(target, attacker, ex.getValue(), source, flag, hasNotify, buf));
      return flag;
   }

   public <T extends DamageSource & IExtendedDamage<T>> boolean apply(Entity target, Entity attacker, T source, float multiplier, boolean hasNotify) {
      return this.apply(target, attacker, source, () -> this.damage() * multiplier, hasNotify);
   }

   public <T extends DamageSource & IExtendedDamage<T>> boolean apply(Entity target, Entity attacker, T source, boolean hasNotify) {
      return this.apply(target, attacker, source, 1.0F, hasNotify);
   }

   public <T extends DamageSource & IExtendedDamage<T>> boolean apply(
      Entity target, Entity attacker, T source, BiFunction<Entity, Hero, Float> multiplier, Hero hero, boolean hasNotify
   ) {
      return this.apply(target, attacker, source, multiplier.apply(attacker, hero), hasNotify);
   }

   public <T extends DamageSource & IExtendedDamage<T>> boolean apply(
      Entity target, Entity attacker, T source, BiFunction<Entity, Hero, Float> multiplier, boolean hasNotify
   ) {
      return this.apply(target, attacker, source, multiplier, HeroTracker.get(attacker), hasNotify);
   }

   public <T extends DamageSource & IExtendedDamage<T>> boolean apply(Entity target, Entity attacker, Function<Entity, T> source, boolean hasNotify) {
      return this.apply(target, attacker, source.apply(attacker), 1.0F, hasNotify);
   }

   public <T extends DamageSource & IExtendedDamage<T>> boolean apply(
      Entity target, Entity attacker, Function<Entity, T> source, BiFunction<Entity, Hero, Float> multiplier, Hero hero, boolean hasNotify
   ) {
      return this.apply(target, attacker, source.apply(attacker), multiplier.apply(attacker, hero), hasNotify);
   }

   public <T extends DamageSource & IExtendedDamage<T>> boolean apply(
      Entity target, Entity attacker, Function<Entity, T> source, BiFunction<Entity, Hero, Float> multiplier, boolean hasNotify
   ) {
      return this.apply(target, attacker, source, multiplier, HeroTracker.get(attacker), hasNotify);
   }

   public <T> T get(DamageProperty<T> property) {
      return (T)this.properties.get(property);
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      CompoundTag typesTag = new CompoundTag();
      CompoundTag propertiesTag = new CompoundTag();

      for (Entry<DamageType, Float> e : this.types.entrySet()) {
         typesTag.putFloat(e.getKey().key, e.getValue());
      }

      for (Entry<DamageProperty, Object> e : this.properties.entrySet()) {
         Tag tag;
         if (e.getValue() != null && (tag = e.getKey().write(e.getValue())) != null) {
            propertiesTag.put(e.getKey().getName(), tag);
         }
      }

      if (this.damageRule != null) {
         nbt.putString("DamageRule", this.damageRule.toString());
      }

      nbt.putFloat("Damage", this.damage);
      nbt.put("Types", typesTag);
      nbt.put("Properties", propertiesTag);
      return nbt;
   }

   public static DamageProfile readFromNBT(CompoundTag nbt) {
      DamageProfile profile = new DamageProfile(nbt.getFloat("Damage"));
      CompoundTag types = nbt.getCompound("Types");
      CompoundTag properties = nbt.getCompound("Properties");
      if (nbt.contains("DamageRule", 8)) {
         Rule<?> rule = Rule.REGISTRY.getObject(nbt.getString("DamageRule"));
         if (rule.ofType(Float.class)) {
            profile.damageRule = (Rule<Float>)rule;
         }
      }

      for (String s : types.getAllKeys()) {
         DamageType type = DamageTypeRegistry.get(s);
         if (type != null) {
            profile.put(type, types.getFloat(s));
         }
      }

      for (String sx : properties.getAllKeys()) {
         DamageProperty property = DamageProperty.get(sx);
         Tag tag = null;
         Object obj = null;
         if (property != null && (tag = properties.get(sx)) != null && (obj = property.read(tag)) != null) {
            profile.put(property, obj);
         }
      }

      return profile;
   }

   public static DamageProfile read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         return null;
      } else {
         Map<DamageType, Float> types = new HashMap<>();
         Map<DamageProperty, Object> properties = new HashMap<>();
         float damage = 1.0F;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("damage") && in.peek() == JsonToken.NUMBER) {
                  damage = (float)in.nextDouble();
                  continue;
               }

               if (name.equals("types") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        DamageType type = DamageTypeRegistry.get(name = in.nextName());
                        if (type == null) {
                           HeroPackEngine.warnWithPath("Unknown DamageType '{}'", name);
                        } else if (in.peek() == JsonToken.NUMBER) {
                           types.put(type, Mth.clamp((float)in.nextDouble(), 0.0F, 1.0F));
                           continue;
                        }
                     }

                     in.skipValue();
                  }

                  in.endObject();
                  continue;
               }

               if (name.equals("properties") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        DamageProperty prop = DamageProperty.get(name = in.nextName());
                        if (prop == null) {
                           HeroPackEngine.warn("Unknown DamageProperty '{}', ignoring entry", name);
                        } else {
                           Object value;
                           if ((value = prop.read(in)) != null) {
                              properties.put(prop, value);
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
         DamageProfile profile = new DamageProfile(damage);
         profile.types.putAll(types);
         profile.properties.putAll(properties);
         return profile;
      }
   }

   public static class Property extends PowerPropertyObj<DamageProfile> {
      public Property(String name) {
         super(name, JsonType.DAMAGE_PROFILE);
      }

      @Override
      public void onRegister(Modifier modifier, PathJoiner key) {
         DamageProfile.registerRules(modifier, key, this::registerRule);
      }
   }
}
