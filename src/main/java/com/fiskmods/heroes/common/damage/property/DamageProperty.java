package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.data.effect.EffectContainer;
import com.google.common.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.nbt.Tag;
import net.minecraft.world.damagesource.DamageSource;

public class DamageProperty<T> implements Comparable<DamageProperty<?>> {
   private static final Comparator<DamageProperty<?>> COMPARATOR = Comparator.comparing(DamageProperty::priority);
   public static final Map<String, DamageProperty<?>> REGISTRY = new HashMap<>();
   public static final DamageProperty<Boolean> COOK_ENTITY = new DamagePropertyCookEntity();
   public static final DamageProperty<Float> LIGHTNING_STRIKE = new DamagePropertyLightning();
   public static final DamageProperty<Float> REDUCE_KNOCKBACK = new DamagePropertyReduceKnockback();
   public static final DamageProperty<Integer> HEAT_TRANSFER = new DamagePropertyHeat();
   public static final DamageProperty<Integer> IGNITE = new DamagePropertyIgnite();
   public static final DamageProperty<List<EffectContainer>> EFFECTS = new DamagePropertyEffects();
   public static final DamageProperty<Float> DAMAGE_DROPOFF = new DamagePropertyDropoff();
   public static final DamageProperty<Integer> HIT_COOLDOWN = new DamagePropertyCooldown();
   public static final DamageProperty<Float> ADD_KNOCKBACK = new DamagePropertyKnockback();
   private final JsonType jsonType;
   private final NBTType nbtType;
   private String name;
   private final TypeToken<T> token = new TypeToken<T>(this.getClass()) {
   };

   public DamageProperty(JsonType jsonType, NBTType nbtType) {
      this.jsonType = jsonType;
      this.nbtType = nbtType;
   }

   public String getName() {
      return this.name;
   }

   public Object read(JsonReader in) throws IOException {
      return this.jsonType.read(in);
   }

   public Object read(Tag tag) {
      return this.nbtType.read(tag);
   }

   public Tag write(Object obj) {
      return this.nbtType.write(obj);
   }

   public Predicate<DamageProfile> isValue(T value) {
      return t -> t.<T>get(this) == value;
   }

   public int priority() {
      return 0;
   }

   public float pre(Entity target, Entity attacker, T value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      return damage;
   }

   public void post(Entity target, Entity attacker, T value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
   }

   public Class<T> getType() {
      return (Class<T>)this.token.getRawType();
   }

   @Override
   public String toString() {
      return this.jsonType + " " + this.name;
   }

   public int compareTo(DamageProperty<?> o) {
      return COMPARATOR.compare(this, o);
   }

   public static DamageProperty get(String key) {
      return REGISTRY.get(key);
   }

   static {
      for (Field field : DamageProperty.class.getFields()) {
         if (DamageProperty.class.isAssignableFrom(field.getType())) {
            try {
               DamageProperty property = (DamageProperty)field.get(null);
               REGISTRY.put(property.name = field.getName(), property);
            } catch (Exception var5) {
               var5.printStackTrace();
            }
         }
      }
   }
}
