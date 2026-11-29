package com.fiskmods.heroes.common.config;

import com.google.common.base.Objects;
import com.google.common.collect.ImmutableSet;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public enum RuleHandler {
   INSTANCE;

   private Map<String, RuleSet> ruleSets;
   private RuleSet ruleSet;
   private RuleSet prevDef;

   public void tick() {
      if (this.ruleSet != null) {
         this.ruleSet.tick();
      }
   }

   public void load(File saveDir) {
      File dir = new File(saveDir, "rulesets");
      this.ruleSets = new HashMap<>();
      if (!dir.exists()) {
         dir.mkdirs();
      }

      String suffix = ".dat";
      File[] files = dir.listFiles((f, sx) -> sx.endsWith(suffix));
      if (files != null) {
         for (File file : files) {
            RuleSet set = new RuleSet();
            set.load(file);
            if (this.updateDefaults(set)) {
               try {
                  set.save(file);
               } catch (IOException var11) {
                  var11.printStackTrace();
               }
            }

            String s = file.getName();
            this.ruleSets.put(s.substring(0, s.length() - suffix.length()), set);
         }
      }
   }

   public ImmutableRuleSet copy(String key) {
      return this.ruleSets.containsKey(key) ? new ImmutableRuleSet(this.ruleSets.get(key)) : null;
   }

   public boolean load(String key) {
      if (this.ruleSets.containsKey(key)) {
         this.ruleSet = new RuleSet(this.ruleSets.get(key));
         this.ruleSet.markDirty();
         return true;
      } else {
         return false;
      }
   }

   public void save(Level world, File saveDir, String key) throws IOException {
      File file = new File(saveDir, "rulesets/" + key + ".dat");
      if (!file.exists()) {
         file.createNewFile();
      }

      this.ruleSet.save(file);
      this.ruleSets.put(key, new RuleSet(this.ruleSet));
   }

   public void readFromNBT(CompoundTag nbt) {
      this.prevDef = new RuleSet();
      this.ruleSet = new RuleSet();
      if (nbt.contains("DefaultRules", 10)) {
         this.prevDef.readFromNBT(nbt.getCompound("DefaultRules"));
      }

      if (nbt.contains("RuleSet", 10)) {
         this.updateDefaults(this.ruleSet.readFromNBT(nbt.getCompound("RuleSet")));
      }
   }

   public void writeToNBT(CompoundTag nbt) {
      nbt.put("DefaultRules", new RuleSet().writeToNBT(new CompoundTag()));
      if (this.ruleSet != null) {
         nbt.put("RuleSet", this.ruleSet.writeToNBT(new CompoundTag()));
      }
   }

   private boolean updateDefaults(RuleSet set) {
      boolean flag = false;

      for (Rule rule : Rule.REGISTRY) {
         if (Objects.equal(set.get(rule), this.prevDef.get(rule))) {
            set.put(rule, rule.defaultValue);
            flag = true;
         }
      }

      return flag;
   }

   public static ImmutableSet<String> getKeys() {
      return ImmutableSet.copyOf(INSTANCE.ruleSets.keySet());
   }

   public static RuleSet getGlobal() {
      if (INSTANCE.ruleSet == null) {
         INSTANCE.ruleSet = new RuleSet();
      }

      return INSTANCE.ruleSet;
   }
}
