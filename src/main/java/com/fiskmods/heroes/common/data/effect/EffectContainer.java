package com.fiskmods.heroes.common.data.effect;

import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public class EffectContainer {
   private final MobEffectInstance potionEffect; // port: PotionEffect → MobEffectInstance
   private final StatusEffect statusEffect;
   private final float chance;

   public EffectContainer(MobEffectInstance potion, StatusEffect status, float chance) {
      this.potionEffect = potion;
      this.statusEffect = status;
      this.chance = chance;
   }

   public void apply(LivingEntity entity) {
      if (!entity.level().isClientSide && Math.random() < (double)this.chance) {
         if (this.potionEffect != null) {
            entity.addEffect(new MobEffectInstance(this.potionEffect));
         } else if (this.statusEffect != null) {
            StatusEffect.add(entity, this.statusEffect.effect, this.statusEffect.duration, this.statusEffect.amplifier);
         }
      }
   }

   public CompoundTag writeToNBT() {
      if (this.potionEffect != null) {
         CompoundTag compound = new CompoundTag();
         compound.putByte("Type", (byte)0);
         compound.putFloat("Chance", this.chance);
         compound.put("Data", this.potionEffect.save());
         return compound;
      } else if (this.statusEffect != null) {
         CompoundTag compound = new CompoundTag();
         compound.putByte("Type", (byte)1);
         compound.putFloat("Chance", this.chance);
         compound.put("Data", this.statusEffect.writeToNBT());
         return compound;
      } else {
         return null;
      }
   }

   public static ListTag writeListToNBT(List<EffectContainer> list) {
      ListTag tagList = new ListTag();
      list.forEach(t -> tagList.add(t.writeToNBT()));
      return tagList;
   }

   public static List<EffectContainer> readListFromNBT(Tag tag) {
      if (tag instanceof ListTag) {
         ListTag tagList = (ListTag)tag;
         List<EffectContainer> list = new ArrayList<>();

         for (int i = 0; i < tagList.size(); i++) {
            EffectContainer c = readFromNBT(tagList.getCompound(i));
            if (c != null) {
               list.add(c);
            }
         }

         return list;
      } else {
         return null;
      }
   }

   public static EffectContainer readFromNBT(Tag tag) {
      if (tag instanceof CompoundTag) {
         CompoundTag compound = (CompoundTag)tag;
         CompoundTag data = compound.getCompound("Data");
         int type = compound.getByte("Type");
         float f = compound.getFloat("Chance");
         switch (type) {
            case 0:
               MobEffectInstance p = MobEffectInstance.load(data);
               if (p != null) {
                  return new EffectContainer(p, null, f);
               }
               break;
            case 1:
               StatusEffect e = StatusEffect.readFromNBT(data);
               if (e != null) {
                  return new EffectContainer(null, e, f);
               }
         }
      }

      return null;
   }

   public static List<EffectContainer> readList(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.BEGIN_ARRAY) {
         List<EffectContainer> list = new ArrayList<>();
         in.beginArray();

         while (in.hasNext()) {
            EffectContainer c = read(in);
            if (c != null) {
               list.add(c);
            } else {
               in.skipValue();
            }
         }

         in.endArray();
         return list;
      } else {
         return null;
      }
   }

   public static EffectContainer read(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.BEGIN_OBJECT) {
         Holder<MobEffect> potion = null;
         StatEffect status = null;
         int duration = 0;
         int amplifier = 0;
         float chance = 1.0F;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("id")) {
                  if (in.peek() == JsonToken.NUMBER) {
                     int id = (int)in.nextDouble();
                     if ((potion = EffectRegistry.getLegacy(id)) == null) { // port: IDs numéricos do 1.7.10
                        HeroPackEngine.warnWithPath("Unknown PotionEffect with id {}", id);
                     }
                     continue;
                  }

                  if (in.peek() == JsonToken.STRING) {
                     name = in.nextString();
                     if ((potion = EffectRegistry.get(name)) == null && (status = StatEffect.getEffectFromName(name)) == null) {
                        HeroPackEngine.warnWithPath("Unknown PotionEffect '{}'", name);
                     }
                     continue;
                  }
               } else if (in.peek() == JsonToken.NUMBER) {
                  if (name.equals("duration")) {
                     duration = (int)in.nextDouble();
                     continue;
                  }

                  if (name.equals("amplifier")) {
                     amplifier = (int)in.nextDouble();
                     continue;
                  }

                  if (name.equals("chance")) {
                     chance = (float)in.nextDouble();
                     continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
         if (potion != null) {
            return new EffectContainer(new MobEffectInstance(potion, duration, amplifier), null, chance);
         }

         if (status != null) {
            return new EffectContainer(null, new StatusEffect(status, duration, amplifier), chance);
         }
      }

      return null;
   }
}
