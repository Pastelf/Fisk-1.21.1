package com.fiskmods.heroes.common.config;

import java.io.File;
import java.io.IOException;
import net.minecraft.nbt.CompoundTag;

public class ImmutableRuleSet extends RuleSet {
   public ImmutableRuleSet(RuleSet set) {
      super(set);
   }

   @Override
   public void tick() {
   }

   @Override
   void markDirty() {
   }

   @Deprecated
   @Override
   public <T> T put(Rule<T> rule, T value) {
      throw new UnsupportedOperationException();
   }

   @Deprecated
   @Override
   public CompoundTag writeToNBT(CompoundTag compound) {
      throw new UnsupportedOperationException();
   }

   @Deprecated
   @Override
   public RuleSet readFromNBT(CompoundTag compound) {
      throw new UnsupportedOperationException();
   }

   @Deprecated
   @Override
   public void save(File file) throws IOException {
      throw new UnsupportedOperationException();
   }

   @Deprecated
   @Override
   public boolean load(File file) {
      throw new UnsupportedOperationException();
   }

   @Override
   public String toString() {
      return "ImmutableRuleSet" + this.backingMap;
   }
}
