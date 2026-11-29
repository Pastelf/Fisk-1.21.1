package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.common.data.ClassType;
import com.fiskmods.heroes.common.data.IDynamic;
import net.minecraft.resources.ResourceLocation;

public class DataVarInterpDynamic<T> extends DataVarInterp<T> implements IDynamic<T> {
   public DataVarInterpDynamic(T defaultValue) {
      super(defaultValue);
   }

   @Override
   public void setFlags(int save, int reset) {
      this.save(save).reset(reset);
   }

   @Override
   protected DataVar createPrevData(T defaultValue) {
      return new DataVarDynamic(defaultValue);
   }

   @Override
   public void init(ClassType<T> type, ResourceLocation name) {
      this.typeClass = type;
      this.prevData.init(type, ResourceLocation.fromNamespaceAndPath(name.getNamespace(), "dyn/prev_" + name.getPath().substring(4)));
   }

   @Override
   public boolean isRegistered() {
      return IDynamic.super.isRegistered();
   }
}
