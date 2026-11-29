package com.fiskmods.heroes.pack.accessor;

import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

@Accessor
public class JSWorld {
   public static final JSWorld NULL = new JSWorld.Null();
   private final Level world;

   private JSWorld(Level worldObj) {
      this.world = worldObj;
   }

   public static JSWorld wrap(Level world) {
      return world != null ? new JSWorld(world) : NULL;
   }

   @Accessor.Desc("Gets the dimension id of this world.")
   public int getDimension() {
      return DimensionalCoords.getLegacyId(this.world.dimension()); // Port: id numérico da 1.7.10
   }

   @Accessor.Desc("Gets the name of this world.")
   public String name() {
      // Port: na 1.21 só o servidor sabe o nome do mundo; no cliente a 1.7.10 dava "MpServer".
      return this.world instanceof ServerLevel level ? level.getServer().getWorldData().getLevelName() : "MpServer";
   }

   @Accessor.Desc("Checks if it is currently daytime in this world.")
   public boolean isDaytime() {
      return this.world.isDay();
   }

   @Accessor.Desc("Checks if it is currently raining in this world.")
   public boolean isRaining() {
      return this.world.isRaining();
   }

   @Accessor.Desc("Checks if it is currently thundering in this world.")
   public boolean isThundering() {
      return this.world.isThundering();
   }

   @Accessor.ParamNames({"x", "y", "z"})
   @Accessor.ParamDescs({"X-coordinate", "Y-coordinate", "Z-coordinate"})
   @Accessor.Desc("Gets the block at the specified x-, y-, and z-coordinates.")
   public JSBlock blockAt(int x, int y, int z) {
      return JSBlock.wrap(this.world, x, y, z);
   }

   @Accessor.ParamNames({"vector"})
   @Accessor.ParamDescs({"Block coordinates"})
   @Accessor.Desc("Gets the block at the x-, y-, and z-coordinates represented by the specified vector.")
   public JSBlock blockAt(JSVector3 vector) {
      int[] i = vector.toIntArray();
      return this.blockAt(i[0], i[1], i[2]);
   }

   @Accessor.ParamNames({"x", "y", "z"})
   @Accessor.ParamDescs({"X-coordinate", "Y-coordinate", "Z-coordinate"})
   @Accessor.Desc("Gets the registry name of the block at the specified x-, y-, and z-coordinates.")
   public String getBlock(int x, int y, int z) {
      return BuiltInRegistries.BLOCK.getKey(this.world.getBlockState(new BlockPos(x, y, z)).getBlock()).toString();
   }

   @Accessor.ParamNames({"vector"})
   @Accessor.ParamDescs({"Block coordinates"})
   @Accessor.Desc("Gets the registry name of the block at the x-, y-, and z-coordinates represented by the specified vector.")
   public String getBlock(JSVector3 vector) {
      int[] i = vector.toIntArray();
      return this.getBlock(i[0], i[1], i[2]);
   }

   @Accessor.ParamNames({"x", "y", "z"})
   @Accessor.ParamDescs({"X-coordinate", "Y-coordinate", "Z-coordinate"})
   @Accessor.Desc("Gets the metadata of the block at the specified x-, y-, and z-coordinates.")
   public int getBlockMetadata(int x, int y, int z) {
      // Port: não há mais metadata de bloco na 1.21 (virou propriedades do blockstate).
      return 0;
   }

   @Accessor.ParamNames({"vector"})
   @Accessor.ParamDescs({"Block coordinates"})
   @Accessor.Desc("Gets the metadata of the block at the x-, y-, and z-coordinates represented by the specified vector.")
   public int getBlockMetadata(JSVector3 vector) {
      int[] i = vector.toIntArray();
      return this.getBlockMetadata(i[0], i[1], i[2]);
   }

   @Accessor.ParamNames({"id"})
   @Accessor.ParamDescs({"The temporary id of the entity"})
   @Accessor.Desc("Gets the entity with the specified id, if it exists.")
   public JSEntity getEntityById(int id) {
      return JSEntity.wrap(this.world.getEntity(id));
   }

   @Accessor.ParamNames({"x", "y", "z"})
   @Accessor.ParamDescs({"X-coordinate", "Y-coordinate", "Z-coordinate"})
   @Accessor.Desc("Gets an object representing the location data at the specified coordinates.")
   public JSLocation getLocation(int x, int y, int z) {
      return JSLocation.wrap(this.world, x, y, z);
   }

   @Accessor.ParamNames({"vector"})
   @Accessor.ParamDescs({"Block coordinates"})
   @Accessor.Desc("Gets an object representing the location data at the specified coordinates.")
   public JSLocation getLocation(JSVector3 vector) {
      int[] i = vector.toIntArray();
      return JSLocation.wrap(this.world, i[0], i[1], i[2]);
   }

   @Accessor.ParamNames({"pos", "radius"})
   @Accessor.Desc("Gets a list of all the entities currently within the specified radius around the given point.")
   public List<JSEntity> getEntitiesInRangeOf(JSVector3 pos, float radius) {
      AABB aabb = new AABB(
         pos.x() - (double)radius,
         pos.y() - (double)radius,
         pos.z() - (double)radius,
         pos.x() + (double)radius,
         pos.y() + (double)radius,
         pos.z() + (double)radius
      );
      List<Entity> list = this.world.getEntities((Entity)null, aabb);
      return !list.isEmpty()
         ? list.stream().filter(t -> t.distanceToSqr(pos.x(), pos.y(), pos.z()) < (double)(radius * radius)).map(JSEntity::wrap).collect(Collectors.toList())
         : Collections.emptyList();
   }

   @Accessor.ParamNames({"from", "to"})
   @Accessor.ParamDescs({"The start coordinates to check from", "The end coordinates to check up to"})
   @Accessor.Desc("Checks whether there is an unobstructed line of sight from one set of coordinates to another.")
   public boolean isUnobstructed(JSVector3 from, JSVector3 to) {
      return this.world.clip(new ClipContext(new Vec3(from.x(), from.y(), from.z()), new Vec3(to.x(), to.y(), to.z()), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()))
         .getType() == HitResult.Type.MISS;
   }

   private static class Null extends JSWorld {
      public Null() {
         super(null);
      }

      @Override
      public int getDimension() {
         return 0;
      }

      @Override
      public String name() {
         return "null";
      }

      @Override
      public boolean isDaytime() {
         return false;
      }

      @Override
      public boolean isRaining() {
         return false;
      }

      @Override
      public boolean isThundering() {
         return false;
      }

      @Override
      public JSBlock blockAt(int x, int y, int z) {
         return JSBlock.EMPTY;
      }

      @Override
      public JSBlock blockAt(JSVector3 vector) {
         return JSBlock.EMPTY;
      }

      @Override
      public String getBlock(int x, int y, int z) {
         return "minecraft:air";
      }

      @Override
      public String getBlock(JSVector3 vector) {
         return "minecraft:air";
      }

      @Override
      public int getBlockMetadata(int x, int y, int z) {
         return 0;
      }

      @Override
      public int getBlockMetadata(JSVector3 vector) {
         return 0;
      }

      @Override
      public JSEntity getEntityById(int id) {
         return JSEntity.NULL;
      }

      @Override
      public JSLocation getLocation(int x, int y, int z) {
         return JSLocation.NULL;
      }

      @Override
      public JSLocation getLocation(JSVector3 vector) {
         return JSLocation.NULL;
      }

      @Override
      public List<JSEntity> getEntitiesInRangeOf(JSVector3 pos, float radius) {
         return Collections.emptyList();
      }

      @Override
      public boolean isUnobstructed(JSVector3 from, JSVector3 to) {
         return true;
      }
   }
}
