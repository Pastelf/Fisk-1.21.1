package com.fiskmods.heroes.util;

import java.util.List;
import java.util.Optional;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Raios (raytrace) de blocos e entidades a partir dos olhos de uma entidade.
 * Port:
 * - O MovingObjectPosition virou o HitResult (BlockHitResult/EntityHitResult). O "não acertou nada" continua null (na
 *   1.21 o clip devolve um BlockHitResult do tipo MISS, que aqui vira null).
 * - O hitInfo (a distância até o acerto) não existe mais: quem precisa usa {@link #distance}, a distância dos olhos
 *   até o ponto do acerto. No único caso em que o original guardava uma distância diferente (a entidade envolvendo os
 *   olhos, distância 0), o ponto do acerto passa a ser os próprios olhos.
 * - Os flags viram o ClipContext: LIQUIDS = parar em líquidos, NO_BB = considerar blocos sem caixa de colisão (o
 *   formato de contorno). O UNKNOWN (returnLastUncollidableBlock) não tem equivalente e é ignorado.
 * - O ponto de partida é o getEyePosition (no 1.7.10, o Vectors.getOffset compensava o posY do jogador, que no
 *   cliente já era o dos olhos).
 */
public interface Raytrace {
   int LIQUIDS = 1;
   int NO_BB = 2;
   int UNKNOWN = 4;

   static HitResult rayTrace(LivingEntity entity, double range, int flags, float partialTicks) {
      return rayTrace(entity, range, 0.0F, flags, partialTicks);
   }

   static HitResult rayTrace(Entity e, Vec3 src, Vec3 dir, float borderSize, int flags) {
      Vec3 dst = src.add(dir);
      HitResult mop = clip(e.level(), src, dst, flags, e);
      if (mop != null) {
         dst = mop.getLocation();
      }

      List<Entity> list = e.level().getEntities(e, e.getBoundingBox().expandTowards(e.getDeltaMovement()).inflate(1.0));
      Entity target = null;
      double newLength = 0.0;

      for (Entity entity : list) {
         if (entity.isPickable()) {
            AABB aabb = entity.getBoundingBox().inflate(borderSize);
            Optional<Vec3> hit = aabb.clip(src, dst);
            if (hit.isPresent()) {
               double dist = src.distanceTo(hit.get());
               if (dist < newLength || newLength == 0.0) {
                  target = entity;
                  newLength = dist;
               }
            }
         }
      }

      if (target != null) {
         mop = new EntityHitResult(target);
      }

      return mop;
   }

   static HitResult rayTrace(LivingEntity entity, double range, float borderSize, int flags, float partialTicks) {
      Vec3 look = entity.getViewVector(partialTicks);
      Vec3 src = entity.getEyePosition(partialTicks);
      Vec3 dest = src.add(look.scale(range));
      HitResult rayTrace = clip(entity.level(), src, dest, flags, entity);
      Entity pointedEntity = null;
      Vec3 hitVec = null;
      double length = rayTrace != null ? rayTrace.getLocation().distanceTo(src) : range;
      double newLength = length;

      for (Entity target : entity.level().getEntities(entity, entity.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0))) {
         if (target.isPickable()) {
            float border = target.getPickRadius() + borderSize;
            AABB aabb = target.getBoundingBox().inflate(border);
            Optional<Vec3> mop = aabb.clip(src, dest);
            if (aabb.contains(src)) {
               if (0.0 < newLength || newLength == 0.0) {
                  pointedEntity = target;
                  hitVec = src; // Port: era mop == null ? src : mop.hitVec, com distância 0 (ver o comentário da classe)
                  newLength = 0.0;
               }
            } else if (mop.isPresent()) {
               double distance = src.distanceTo(mop.get());
               if (distance < newLength || newLength == 0.0) {
                  if (target != entity.getVehicle() || target.canRiderInteract()) {
                     pointedEntity = target;
                     hitVec = mop.get();
                     newLength = distance;
                  } else if (newLength == 0.0) {
                     pointedEntity = target;
                     hitVec = mop.get();
                  }
               }
            }
         }
      }

      if (pointedEntity != null && (newLength < length || rayTrace == null)) {
         rayTrace = new EntityHitResult(pointedEntity, hitVec);
      }

      return rayTrace;
   }

   static HitResult rayTraceAll(LivingEntity entity, List<Entity> targets, double range, float borderSize, int flags, float partialTicks) {
      Vec3 look = entity.getViewVector(partialTicks);
      Vec3 src = entity.getEyePosition(partialTicks);
      Vec3 dest = src.add(look.scale(range));
      HitResult rayTrace = clip(entity.level(), src, dest, flags, entity);
      Entity pointedEntity = null;
      Vec3 hitVec = null;
      double length = rayTrace != null ? rayTrace.getLocation().distanceTo(src) : range;
      double newLength = length;

      for (Entity target : entity.level().getEntities(entity, entity.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0))) {
         if (target.isPickable()) {
            float border = target.getPickRadius() + borderSize;
            AABB aabb = target.getBoundingBox().inflate(border);
            Optional<Vec3> mop = aabb.clip(src, dest);
            if (aabb.contains(src)) {
               if (Math.max(target.getBbWidth(), target.getBbHeight()) >= borderSize) {
                  if (newLength >= 0.0) {
                     pointedEntity = target;
                     hitVec = src; // Port: ver o comentário da classe
                     newLength = 0.0;
                  }
               } else {
                  targets.add(target);
               }
            } else if (mop.isPresent()) {
               if (Math.max(target.getBbWidth(), target.getBbHeight()) >= borderSize) {
                  double distance = src.distanceTo(mop.get());
                  if (distance < newLength || newLength == 0.0) {
                     if (target != entity.getVehicle() || target.canRiderInteract()) {
                        pointedEntity = target;
                        hitVec = mop.get();
                        newLength = distance;
                     } else if (newLength == 0.0) {
                        pointedEntity = target;
                        hitVec = mop.get();
                     }
                  }
               } else {
                  targets.add(target);
               }
            }
         }
      }

      if (pointedEntity != null && (newLength < length || rayTrace == null)) {
         rayTrace = new EntityHitResult(pointedEntity, hitVec);
      }

      if (rayTrace instanceof EntityHitResult hit) {
         targets.add(hit.getEntity());
      }

      return rayTrace;
   }

   static HitResult rayTrace(LivingEntity entity, List<Entity> targets, float radius, double range) {
      if (radius > 0.0F) {
         return rayTraceAll(entity, targets, range, radius, UNKNOWN, 1.0F);
      } else {
         HitResult mop = rayTrace(entity, range, UNKNOWN, 1.0F);
         if (mop instanceof EntityHitResult hit) {
            targets.add(hit.getEntity());
         }

         return mop;
      }
   }

   static HitResult rayTraceBlocks(Level world, Vec3 src, Vec3 dst, int flags) {
      return clip(world, src, dst, flags, null);
   }

   static HitResult rayTraceBlocks(LivingEntity entity, double range, int flags, float partialTicks) {
      Vec3 look = entity.getViewVector(partialTicks);
      Vec3 src = entity.getEyePosition(partialTicks);
      return rayTraceBlocks(entity.level(), src, src.add(look.scale(range)), flags);
   }

   /** Port: era o hitInfo do MovingObjectPosition: a distância dos olhos até o acerto, ou {@code range} sem acerto. */
   static double distance(LivingEntity entity, HitResult mop, double range, float partialTicks) {
      return mop != null ? entity.getEyePosition(partialTicks).distanceTo(mop.getLocation()) : range;
   }

   /** Era o World.rayTraceBlocks(src, dst, liquids, !noBB, unknown). */
   private static HitResult clip(Level world, Vec3 src, Vec3 dst, int flags, Entity entity) {
      ClipContext.Block block = (flags & NO_BB) == 0 ? ClipContext.Block.COLLIDER : ClipContext.Block.OUTLINE;
      ClipContext.Fluid fluid = (flags & LIQUIDS) != 0 ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE;
      BlockHitResult hit = world.clip(entity != null
         ? new ClipContext(src, dst, block, fluid, entity)
         : new ClipContext(src, dst, block, fluid, net.minecraft.world.phys.shapes.CollisionContext.empty()));
      return hit.getType() == HitResult.Type.MISS ? null : hit;
   }
}
