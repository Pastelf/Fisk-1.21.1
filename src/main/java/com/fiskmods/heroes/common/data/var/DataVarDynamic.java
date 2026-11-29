package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.common.data.ClassType;
import com.fiskmods.heroes.common.data.IDynamic;
import net.minecraft.resources.ResourceLocation;

public class DataVarDynamic<T> extends DataVar<T> implements IDynamic<T> {
   public DataVarDynamic(T defaultVal) {
      super(defaultVal);
   }

   @Override
   public void setFlags(int save, int reset) {
      this.save(save).reset(reset);
   }

   @Override
   public void init(ClassType<T> type, ResourceLocation name) {
      this.typeClass = type;
   }

   @Override
   public boolean isRegistered() {
      return IDynamic.super.isRegistered();
   }
}
