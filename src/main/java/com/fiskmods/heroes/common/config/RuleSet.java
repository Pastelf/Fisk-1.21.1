package com.fiskmods.heroes.common.config;

import com.fiskmods.heroes.util.SaveHelper;
import net.neoforged.fml.loading.FMLEnvironment;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;

public class RuleSet {
   protected final Map<Rule, Object> backingMap;
   protected final Map<Rule, Object> dirty = new HashMap<>();

   public RuleSet() {
      this.backingMap = new HashMap<>();

      for (Rule rule : Rule.REGISTRY) {
         this.backingMap.put(rule, rule.defaultValue);
      }
   }

   public RuleSet(RuleSet set) {
      this.backingMap = new HashMap<>(set.backingMap);
   }

   public void tick() {
      if (!this.dirty.isEmpty()) {
         // STUB(port): SHNetworkManager.sendToAll(new MessageSyncRules(this.dirty)) quando a mensagem for portada
         this.dirty.clear();
      }
   }

   void markDirty() {
      for (Rule rule : Rule.REGISTRY) {
         if (rule.requiresClientSync) {
            this.dirty.put(rule, this.get(rule));
         }
      }
   }

   public <T> T put(Rule<T> rule, T value) {
      Object obj = this.backingMap.put(rule, value);
      if (rule.requiresClientSync && FMLEnvironment.dist.isDedicatedServer() /* port: FMLCommonHandler.getSide() era o lado físico */ && !Objects.equals(obj, value)) {
         this.dirty.put(rule, value);
      }

      return value;
   }

   public <T> T get(Rule<T> rule) {
      return (T)this.backingMap.get(rule);
   }

   public CompoundTag writeToNBT(CompoundTag compound) {
      for (Entry<Rule, Object> e : this.backingMap.entrySet()) {
         compound.put(Rule.getNameFor(e.getKey()), SaveHelper.writeToNBT(e.getValue()));
      }

      return compound;
   }

   public RuleSet readFromNBT(CompoundTag compound) {
      for (Entry<Rule, Object> e : this.backingMap.entrySet()) {
         Tag nbt = compound.get(Rule.getNameFor(e.getKey()));
         if (nbt != null) {
            Object value = SaveHelper.readFromNBT(nbt, e.getKey().getType());
            e.setValue(value != null ? value : null);
         }
      }

      return this;
   }

   public void save(File file) throws IOException {
      NbtIo.writeCompressed(this.writeToNBT(new CompoundTag()), file.toPath());
   }

   public boolean load(File file) {
      if (file.exists()) {
         try {
            this.readFromNBT(NbtIo.readCompressed(file.toPath(), NbtAccounter.unlimitedHeap()));
            return true;
         } catch (Exception var3) {
            var3.printStackTrace();
         }
      }

      return false;
   }

   @Override
   public int hashCode() {
      return this.backingMap.hashCode();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && obj.getClass() == this.getClass()) {
         RuleSet other = (RuleSet)obj;
         if (this.backingMap == null) {
            if (other.backingMap != null) {
               return false;
            }
         } else if (!this.backingMap.equals(other.backingMap)) {
            return false;
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public String toString() {
      return "RuleSet" + this.backingMap;
   }
}
