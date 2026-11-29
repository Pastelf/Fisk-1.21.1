package com.fiskmods.heroes.common.data.effect;

import com.fiskmods.heroes.common.data.SHEntityData;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

public class StatusEffect implements Comparable<StatusEffect> {
   public StatEffect effect;
   public int duration;
   public int amplifier;

   public StatusEffect(StatEffect effect, int duration, int amplifier) {
      this.effect = effect;
      this.duration = duration;
      this.amplifier = amplifier & 0xFF;
   }

   public static StatusEffect fromBytes(ByteBuf buf) {
      StatEffect e = StatEffect.getEffectById(buf.readByte() & 255);
      short duration = buf.readShort();
      byte amplifier = buf.readByte();
      return e != null ? new StatusEffect(e, duration & '\uffff', amplifier & 255) : null;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(StatEffect.getIdFromEffect(this.effect));
      buf.writeShort(this.duration);
      buf.writeByte(this.amplifier);
   }

   public static StatusEffect readFromNBT(CompoundTag tag) {
      StatEffect effect = StatEffect.getEffectFromName(tag.getString("Id"));
      return effect != null ? new StatusEffect(effect, tag.getShort("Duration") & '\uffff', tag.getByte("Amplifier") & 255) : null;
   }

   public CompoundTag writeToNBT() {
      CompoundTag nbt = new CompoundTag();
      nbt.putString("Id", this.effect.delegate.name());
      nbt.putShort("Duration", (short)this.duration);
      nbt.putByte("Amplifier", (byte)this.amplifier);
      return nbt;
   }

   public boolean isMaxDuration() {
      return this.duration >= 32767;
   }

   public static void add(LivingEntity entity, StatEffect effect, int duration, int amplifier) {
      if (!entity.level().isClientSide) {
         List<StatusEffect> list = get(entity);
         duration = Mth.clamp(duration, 0, 32767);

         for (StatusEffect status : list) {
            if (status.effect == effect) {
               int prevDuration = status.duration;
               int prevAmplifier = status.amplifier;
               status.duration = Math.max(status.duration, duration) & 65535;
               status.amplifier = Math.max(status.amplifier, amplifier) & 0xFF;
               if (prevDuration != status.duration || prevAmplifier != status.amplifier) {
                  Collections.sort(list);
                  sync(entity, list);
               }

               return;
            }
         }

         if (entity instanceof Player) {
            boolean flag = true;

            for (StatEffect effect1 : StatEffect.REGISTRY) {
               if (effect1.isNegative() && !has(entity, effect1) && effect != effect1) {
                  flag = false;
                  break;
               }
            }

            if (flag) {
               // STUB(port): conquista SHAchievements.ALL_DEBUFFS (vira advancement na Fase 6)
            }
         }

         StatusEffect statusx = new StatusEffect(effect, duration, amplifier);
         list.add(statusx);
         Collections.sort(list);
         statusx.effect.onApplied(entity, statusx);
         sync(entity, list);
      }
   }

   private static void sync(LivingEntity entity, List<StatusEffect> list) {
      // STUB(port): SHNetworkManager.sendToDimension(new MessageUpdateEffects(entity, list), entity.level())
   }

   public static List<StatusEffect> get(LivingEntity entity) {
      return SHEntityData.getData(entity).activeEffects;
   }

   public static StatusEffect get(LivingEntity entity, StatEffect effect) {
      return get(entity).stream().filter(t -> t.effect == effect).findFirst().orElse(null);
   }

   public static boolean has(LivingEntity entity, StatEffect effect) {
      return get(entity, effect) != null;
   }

   public static boolean has(Entity entity, StatEffect effect) {
      return entity instanceof LivingEntity && get((LivingEntity)entity, effect) != null;
   }

   public static void clear(LivingEntity entity) {
      if (!entity.level().isClientSide) {
         List<StatusEffect> list = get(entity);
         if (!list.isEmpty()) {
            List<StatusEffect> removed = new ArrayList<>(list);
            list.clear();
            removed.forEach(t -> t.effect.onRemoved(entity, t, false));
            sync(entity, list);
         }
      }
   }

   public static void clear(LivingEntity entity, StatEffect effect) {
      if (!entity.level().isClientSide && has(entity, effect)) {
         List<StatusEffect> list = get(entity);
         List<StatusEffect> removed = new ArrayList<>();
         Iterator<StatusEffect> iter = list.iterator();

         while (iter.hasNext()) {
            StatusEffect status = iter.next();
            if (status.effect == effect) {
               iter.remove();
               removed.add(status);
               break;
            }
         }

         if (!list.isEmpty()) {
            Collections.sort(list);
         }

         sync(entity, list);
         removed.forEach(t -> t.effect.onRemoved(entity, t, false));
      }
   }

   public int compareTo(StatusEffect o) {
      return Integer.compare(o.duration, this.duration);
   }
}
