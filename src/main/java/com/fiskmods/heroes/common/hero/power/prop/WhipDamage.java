package com.fiskmods.heroes.common.hero.power.prop;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.hero.power.PropertyGetter;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;

public class WhipDamage implements IPowerProperty<WhipDamage> {
   public DamageProfile damageProfile = DamageProfiles.ELDRITCH_WHIP;
   public DamageProfile burnProfile = DamageProfiles.ELDRITCH_WHIP_BURN;
   private Rule<Float> burnFrequencyRule;
   private int burnFrequency = 20;

   public static void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
      DamageProfile.registerRules(modifier, key.add("damageProfile"), factory);
      DamageProfile.registerRules(modifier, key.add("whipBurn").add("damageProfile"), factory);
      factory.apply(key.add("whipBurn").add("frequency"), false);
   }

   public WhipDamage init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.damageProfile = this.damageProfile.init(entry, key.add("damageProfile"), getter);
      this.burnProfile = this.burnProfile.init(entry, key.add("whipBurn").add("damageProfile"), getter);
      this.burnFrequencyRule = getter.apply(key.add("whipBurn").add("frequency"));
      return this;
   }

   public void readEntityFromNBT(CompoundTag nbt) {
      if (nbt.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompound("DamageProfile"));
      }

      if (nbt.contains("Burn", 10)) {
         CompoundTag tag = nbt.getCompound("Burn");
         this.burnFrequencyRule = PropertyGetter.CONST_1;
         this.burnFrequency = tag.getInt("Frequency");
         if (tag.contains("DamageProfile", 10)) {
            this.burnProfile = DamageProfile.readFromNBT(tag.getCompound("DamageProfile"));
         }

         if (tag.contains("FrequencyRule", 8)) {
            Rule<Float> rule = Rule.getFromName(tag.getString("FrequencyRule"));
            if (rule != null) {
               this.burnFrequencyRule = rule;
            }
         }
      }
   }

   public CompoundTag writeEntityToNBT(CompoundTag nbt) {
      if (this.damageProfile != null) {
         nbt.put("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }

      CompoundTag tag = new CompoundTag();
      if (this.burnProfile != null) {
         tag.put("DamageProfile", this.burnProfile.writeToNBT(new CompoundTag()));
      }

      tag.putString("FrequencyRule", this.burnFrequencyRule.delegate.name());
      tag.putInt("Frequency", this.burnFrequency);
      nbt.put("Burn", tag);
      return nbt;
   }

   public void setBurnFrequency(int burnFrequency) {
      this.burnFrequency = burnFrequency;
   }

   public int getBurnFrequency() {
      return Math.round((float)this.burnFrequency * this.burnFrequencyRule.get());
   }
}
