package com.fiskmods.heroes.common.data.var;

import net.minecraft.world.entity.Entity;

public interface DataSyncer {
   DataSyncer NONE = (entity, data) -> DataVar.DataResult.NO_SYNC;
   DataSyncer PLAYER = (entity, data) -> () -> data.sync(entity);

   DataVar.DataResult sync(Entity var1, DataVar var2);
}
