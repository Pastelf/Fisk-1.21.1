package com.fiskmods.heroes.common.equipment;

import com.fiskmods.heroes.client.pack.json.sound.DispatchTargetFormat;
import com.fiskmods.heroes.client.pack.json.sound.IDispatchTarget;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.IPowerProperty;
import com.fiskmods.heroes.common.spell.Spell;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.util.FiskMath;
import net.minecraft.world.InteractionHand;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import net.neoforged.fml.LogicalSide;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class Equipment implements IPowerProperty<Equipment>, IDispatchTarget<Spell> {
   public final EquipmentType equipmentType;
   public final EquipmentSet equipmentSet;
   private SoundDispatcher soundDispatcher = SoundDispatcher.EMPTY;
   private int maxCooldown;
   private int maxUses;
   public int cooldown;
   public int prevCooldown;
   public int usesRemaining;
   private Rule<Float>[] rules = new Rule[2];
   int id;

   private Equipment(EquipmentType type, EquipmentSet set, int maxUses, int maxCooldown) {
      this.equipmentType = type;
      this.equipmentSet = set;
      this.maxCooldown = maxCooldown;
      this.maxUses = this.usesRemaining = maxUses;
   }

   public Equipment(EquipmentType type, EquipmentSet set) {
      this(type, set, type.maxUses, type.maxCooldown);
   }

   public Equipment init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.rules[0] = getter.apply(key.add("cooldown"));
      this.rules[1] = getter.apply(key.add("uses"));
      return this;
   }

   @Override
   public SoundDispatcher getDispatcher() {
      return this.soundDispatcher;
   }

   @Override
   public DispatchTargetFormat getFormat() {
      return DispatchTargetFormat.EQUIPMENT;
   }

   @Override
   public void dispatchToBytes(ByteBuf buf) {
      this.toBytes(buf);
   }

   public void toBytes(ByteBuf buf) {
      if (this.equipmentSet != null && this.equipmentSet.getModifierEntry() != null) {
         buf.writeBoolean(true);
         this.equipmentSet.getModifierEntry().toBytes(buf);
         buf.writeByte(this.id & 0xFF);
      } else {
         buf.writeBoolean(false);
      }
   }

   public static Equipment fromBytes(ByteBuf buf) {
      if (buf.readBoolean()) {
         ModifierEntry e = ModifierEntry.fromBytes(buf);
         int id = buf.readByte() & 255;
         EquipmentSet set;
         if (e != null && (set = e.get(PowerProperty.EQUIPMENT)) != null) {
            return set.get(id);
         }
      }

      return null;
   }

   public void onUpdate() {
      this.prevCooldown = this.cooldown;
      if (this.cooldown > 0) {
         int uses = this.getMaxUses();
         if (this.usesRemaining < uses && --this.cooldown == 0 && ++this.usesRemaining < uses) {
            this.cooldown = this.getMaxCooldown();
         }
      }
   }

   public void triggerCooldown() {
      this.usesRemaining--;
      if (this.cooldown == 0) {
         this.cooldown = this.getMaxCooldown();
      }
   }

   public void doUseAnimation(Player player) {
      player.swing(InteractionHand.MAIN_HAND);
   }

   public void onUsed(LivingEntity entity) {
      if (!entity.level().isClientSide && this.projectileFactory() != null) {
         Entity e = this.projectileFactory().apply(entity);
         if (e != null) {
            entity.level().addFreshEntity(e);
         }
      }
   }

   public Function<LivingEntity, Entity> projectileFactory() {
      return null;
   }

   public int getMaxCooldown() {
      return this.maxCooldown > 0 ? Math.round((float)this.maxCooldown * this.rules[0].get()) : 0;
   }

   public int getMaxUses() {
      return Math.max(Math.round((float)this.maxUses * this.rules[1].get()), 1);
   }

   public float getRenderCooldown() {
      return FiskMath.lerp((float)this.prevCooldown, (float)this.cooldown, FiskHeroes.proxy.getRenderTick()) / (float)this.getMaxCooldown(); // port: era SHRenderHelper.interpolate
   }

   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("cooldown") && next == JsonToken.NUMBER) {
         this.maxCooldown = (int)in.nextDouble();
      } else if (name.equals("uses") && next == JsonToken.NUMBER) {
         this.maxUses = this.usesRemaining = (int)in.nextDouble();
      } else if (name.equals("soundEvents")) {
         this.soundDispatcher = SoundDispatcher.read(in);
      } else {
         in.skipValue();
      }
   }

   public static Equipment get(LivingEntity entity, Hero hero) {
      return EquipmentSet.get(entity, hero).getActive(entity);
   }
}
