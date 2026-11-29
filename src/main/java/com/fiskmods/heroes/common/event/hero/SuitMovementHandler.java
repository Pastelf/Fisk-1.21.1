package com.fiskmods.heroes.common.event.hero;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class SuitMovementHandler {
   private final WeakHashMap<UUID, Vec3> lastPos = new WeakHashMap<>();

   public void tick(LivingEntity entity) {
      // Port: era Vectors.centerOf (centro da caixa de colisão na altura, x/z da posição).
      Vec3 pos = new Vec3(entity.getX(), entity.getBoundingBox().minY + (double)(entity.getBbHeight() / 2.0F), entity.getZ());
      Vec3 prev = this.lastPos.put(entity.getUUID(), pos);
      if (prev != null) {
         Vars.MOVING.set(entity, pos.distanceToSqr(prev) > 1.0E-6F);
      }
   }

   public static Vec3 getLastPos(Entity entity) {
      return FiskHeroes.proxy.getMovementHandler(entity.level().isClientSide).lastPos.get(entity.getUUID());
   }
}
