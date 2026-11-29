package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.ClassType;
import com.fiskmods.heroes.common.predicate.DataPredicate;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.function.TriConsumer;
import net.neoforged.fml.LogicalSide;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;

public class DataVarInterp<T> extends DataVar<T> {
   protected final DataVar<T> prevData;

   public DataVarInterp(T defaultValue) {
      super(defaultValue);
      this.prevData = this.createPrevData(defaultValue);
   }

   protected DataVar createPrevData(T defaultValue) {
      return new DataVar(defaultValue);
   }

   protected DataVarInterp revokePerms(LogicalSide side) {
      return (DataVarInterp)super.revokePerms(side);
   }

   protected DataVarInterp pred(Predicate<Entity> p) {
      return (DataVarInterp)super.pred(p);
   }

   protected DataVarInterp pred2(DataPredicate p) {
      return (DataVarInterp)super.pred2(p);
   }

   protected DataVarInterp save(int flags) {
      return (DataVarInterp)super.save(flags);
   }

   protected DataVarInterp reset(int flags) {
      return (DataVarInterp)super.reset(flags);
   }

   protected DataVarInterp setListener(TriConsumer<Entity, T, T> listener) {
      return (DataVarInterp)super.setListener(listener);
   }

   @Override
   public void update(Entity entity) {
      this.prevData.set(entity, this.get(entity));
   }

   public DataVar<T> getPrevData() {
      return this.prevData;
   }

   public T getPrev(Player player) {
      return this.prevData.get(player);
   }

   public T getPrev(Entity entity) {
      return this.prevData.get(entity);
   }

   public T interpolate(Entity entity, float progress) {
      // Port: (T)(Object) faz o boxing que o decompilador tinha omitido
      if (progress == 1.0F) {
         return this.get(entity);
      } else if (this.ofType(Float.class)) {
         return (T)(Object)FiskMath.lerp((Float)this.getPrev(entity), (Float)this.get(entity), progress);
      } else if (this.ofType(Double.class)) {
         return (T)(Object)FiskMath.lerp((Double)this.getPrev(entity), (Double)this.get(entity), (double)progress);
      } else {
         throw new RuntimeException("Cannot interpolate a non-floating-point data type!");
      }
   }

   public T interpolate(Entity entity) {
      return this.interpolate(entity, FiskHeroes.proxy.getRenderTick());
   }

   @Override
   protected void init(ClassType<T> type, ResourceLocation name) {
      super.init(type, name);
      this.prevData.init(type, ResourceLocation.fromNamespaceAndPath(name.getNamespace(), "prev_" + name.getPath()));
   }
}
