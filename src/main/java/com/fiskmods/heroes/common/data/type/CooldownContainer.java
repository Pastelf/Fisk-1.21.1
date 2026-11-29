package com.fiskmods.heroes.common.data.type;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.predicate.DataPredicate;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public class CooldownContainer implements SaveHelper.ISerializableObject<CooldownContainer> {
   private final Map<CooldownContainer.Cooldown, CooldownContainer.CooldownEntry> values = new HashMap<>();

   public void tick(LivingEntity entity, HeroIteration iter) {
      this.values.entrySet().removeIf(e -> e.getValue().tick(entity, iter));
   }

   public static CooldownContainer getInstance(Entity entity) {
      CooldownContainer cooldowns = Vars.ABILITY_COOLDOWNS.get(entity);
      if (cooldowns == null) {
         Vars.ABILITY_COOLDOWNS.set(entity, cooldowns = Vars.ABILITY_COOLDOWNS.getDefault());
      }

      return cooldowns;
   }

   public static DataVar.IDataFactory<CooldownContainer> factory() {
      return DataVar.IDataFactory.create(CooldownContainer::new, false);
   }

   @Override
   public ListTag writeToNBT() {
      ListTag nbttaglist = new ListTag();

      for (Entry<CooldownContainer.Cooldown, CooldownContainer.CooldownEntry> e : this.values.entrySet()) {
         CompoundTag tag = new CompoundTag();
         tag.putString("K", e.getKey().name());
         tag.putInt("V", e.getValue().ticks);
         nbttaglist.add(tag);
      }

      return nbttaglist;
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.values.size());

      for (Entry<CooldownContainer.Cooldown, CooldownContainer.CooldownEntry> e : this.values.entrySet()) {
         buf.writeByte(e.getKey().ordinal());
         buf.writeInt(e.getValue().ticks);
      }
   }

   public static class Adapter implements SaveHelper.ISaveAdapter<CooldownContainer> {
      public CooldownContainer readFromNBT(Tag tag) {
         if (tag instanceof ListTag) {
            ListTag nbttaglist = (ListTag)tag;
            if (nbttaglist.getElementType() == Tag.TAG_COMPOUND) {
               CooldownContainer cooldowns = new CooldownContainer();

               for (int i = 0; i < nbttaglist.size(); i++) {
                  CompoundTag nbt = nbttaglist.getCompound(i);
                  CooldownContainer.Cooldown key = CooldownContainer.Cooldown.find(nbt.getString("K"));
                  if (key != null) {
                     cooldowns.values.put(key, new CooldownContainer.CooldownEntry(key, nbt.getInt("V")));
                  }
               }

               return cooldowns;
            }
         }

         return null;
      }

      public CooldownContainer fromBytes(ByteBuf buf) {
         CooldownContainer cooldowns = new CooldownContainer();
         int size = buf.readInt();

         for (int i = 0; i < size; i++) {
            int j = buf.readByte();
            if (j >= 0 & j < CooldownContainer.Cooldown.values().length) {
               CooldownContainer.Cooldown type = CooldownContainer.Cooldown.values()[j];
               cooldowns.values.put(type, new CooldownContainer.CooldownEntry(type, buf.readInt()));
            }
         }

         return cooldowns;
      }
   }

   public static enum Cooldown {
      CRYOBALL(Modifier.CRYOBALL),
      EARTHQUAKE(Modifier.EARTHQUAKE),
      ENERGY_BLAST(Modifier.ENERGY_BLAST),
      ENERGY_BOLT(Modifier.ENERGY_BOLT),
      FIREBALL(Modifier.FIREBALL),
      GROUND_SMASH(Modifier.GROUND_SMASH),
      ICICLES(Modifier.ICICLES),
      LIGHTNING(Modifier.LIGHTNING_CAST),
      REPULSOR(Modifier.REPULSOR_BLAST),
      SHIELD_THROW(Modifier.SHIELD_THROWING),
      SPIKE_BURST(Modifier.SPIKE_BURST),
      SPIKE_RING(Modifier.SPIKE_BURST),
      SUMMON_CACTUS(Modifier.CACTUS_RECRUITMENT),
      WEB_SWING(Modifier.WEB_SWINGING),
      WEB_ZIP(Modifier.WEB_ZIP);

      private final Modifier modifier;
      private final DataPredicate predicate;

      private Cooldown(Modifier modifier, DataPredicate predicate) {
         this.modifier = modifier;
         this.predicate = predicate;
      }

      private Cooldown(Modifier modifier) {
         this(modifier, null);
      }

      public DataPredicate getPredicate() {
         return this.predicate;
      }

      public static CooldownContainer.Cooldown find(String name) {
         try {
            return valueOf(name);
         } catch (IllegalArgumentException var2) {
            return null;
         }
      }

      public int get(LivingEntity entity) {
         CooldownContainer.CooldownEntry e = CooldownContainer.getInstance(entity).values.get(this);
         return e != null ? e.ticks : 0;
      }

      public boolean available(LivingEntity entity) {
         return this.get(entity) == 0;
      }

      public int getMax(LivingEntity entity, ModifierEntry e) {
         // STUB(port): e.get(PowerProperty.COOLDOWN_TIME) volta com as propriedades de poder (camada 3)
      return 1;
      }

      public int getMax(LivingEntity entity, Hero hero) {
         return hero != null ? this.getMax(entity, hero.getEnabledModifier(entity, this.modifier)) : 1;
      }

      public void set(LivingEntity entity, ModifierEntry e) {
         CooldownContainer.getInstance(entity).values.put(this, new CooldownContainer.CooldownEntry(this, this.getMax(entity, e)));
      }

      public void set(LivingEntity entity, Hero hero) {
         CooldownContainer.getInstance(entity).values.put(this, new CooldownContainer.CooldownEntry(this, this.getMax(entity, hero)));
      }

      public void set(LivingEntity entity) {
         this.set(entity, HeroTracker.get(entity));
      }

      public float getProgress(LivingEntity entity) {
         return (float)this.get(entity) / (float)this.getMax(entity, HeroTracker.get(entity));
      }
   }

   private static class CooldownEntry {
      private final CooldownContainer.Cooldown cooldown;
      private int ticks;

      public CooldownEntry(CooldownContainer.Cooldown cooldown) {
         this.cooldown = cooldown;
      }

      public CooldownEntry(CooldownContainer.Cooldown cooldown, int ticks) {
         this(cooldown);
         this.ticks = ticks;
      }

      public boolean tick(LivingEntity entity, HeroIteration iter) {
         return (this.cooldown.predicate == null || this.cooldown.predicate.test(entity, iter)) && --this.ticks <= 0;
      }
   }
}
