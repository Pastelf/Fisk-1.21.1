package com.fiskmods.heroes.common;

import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Utf8String;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Coordenadas de bloco com dimensão.
 * Port: o ChunkCoordinates do 1.7.10 sumiu, então os campos posX/posY/posZ ficam aqui; e a dimensão,
 * que era um int, virou uma {@link ResourceKey} (gravada como texto no NBT e na rede).
 */
public class DimensionalCoords implements SaveHelper.ISerializableObject<DimensionalCoords>, Comparable<DimensionalCoords> {
   public int posX;
   public int posY;
   public int posZ;
   public ResourceKey<Level> dimension = Level.OVERWORLD;

   public DimensionalCoords() {
   }

   public DimensionalCoords(int x, int y, int z, ResourceKey<Level> dim) {
      this.set(x, y, z, dim);
   }

   public DimensionalCoords(BlockPos pos, ResourceKey<Level> dim) {
      this(pos.getX(), pos.getY(), pos.getZ(), dim);
   }

   public DimensionalCoords(CompoundTag nbt) {
      this(nbt.getInt("x"), nbt.getInt("y"), nbt.getInt("z"), parseDim(nbt.getString("dim")));
   }

   public DimensionalCoords(ByteBuf buf) {
      this(buf.readInt(), buf.readInt(), buf.readInt(), parseDim(Utf8String.read(buf, 32767)));
   }

   public DimensionalCoords(BlockEntity tile) {
      this.set(tile);
   }

   private static ResourceKey<Level> parseDim(String s) {
      ResourceLocation id = s == null || s.isEmpty() ? null : ResourceLocation.tryParse(s);
      return id == null ? Level.OVERWORLD : ResourceKey.create(Registries.DIMENSION, id);
   }

   public static DimensionalCoords copy(DimensionalCoords coords) {
      return coords != null ? new DimensionalCoords().set(coords) : null;
   }

   public BlockPos toBlockPos() {
      return new BlockPos(this.posX, this.posY, this.posZ);
   }

   public boolean isZero() {
      return this.posX == 0 && this.posY == 0 && this.posZ == 0 && this.dimension == Level.OVERWORLD;
   }

   public DimensionalCoords set(int x, int y, int z, ResourceKey<Level> dim) {
      this.posX = x;
      this.posY = y;
      this.posZ = z;
      this.dimension = dim;
      return this;
   }

   public DimensionalCoords set(BlockEntity tile) {
      return tile.getLevel() != null ? this.set(tile.getBlockPos().getX(), tile.getBlockPos().getY(), tile.getBlockPos().getZ(), tile.getLevel().dimension()) : this;
   }

   public DimensionalCoords set(DimensionalCoords coords) {
      return this.set(coords.posX, coords.posY, coords.posZ, coords.dimension);
   }

   public DimensionalCoords set(int... args) {
      int[] aint = this.toArray();

      for (int i = 0; i < Math.min(args.length, aint.length); i++) {
         aint[i] = args[i];
      }

      return this.set(aint[0], aint[1], aint[2], this.dimension);
   }

   /** Port: só x, y e z (a dimensão não é mais um int). */
   public int[] toArray() {
      return new int[]{this.posX, this.posY, this.posZ};
   }

   public static DimensionalCoords fromArray(int[] aint) {
      int[] aint1 = new int[3];

      for (int i = 0; i < Math.min(aint.length, aint1.length); i++) {
         aint1[i] = aint[i];
      }

      return new DimensionalCoords(aint1[0], aint1[1], aint1[2], Level.OVERWORLD);
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.posX, this.posY, this.posZ, this.dimension);
   }

   @Override
   public boolean equals(Object obj) {
      if (!(obj instanceof DimensionalCoords coords)) {
         return false;
      } else {
         return this.posX == coords.posX && this.posY == coords.posY && this.posZ == coords.posZ && Objects.equals(this.dimension, coords.dimension);
      }
   }

   @Override
   public String toString() {
      return "Pos{x=" + this.posX + ", y=" + this.posY + ", z=" + this.posZ + ", dim=" + this.dimension.location() + "}";
   }

   @Override
   public int compareTo(DimensionalCoords coords) {
      int dim = this.dimension.location().compareTo(coords.dimension.location());
      return dim == 0
         ? (this.posY == coords.posY ? (this.posZ == coords.posZ ? this.posX - coords.posX : this.posZ - coords.posZ) : this.posY - coords.posY)
         : dim;
   }

   @Override
   public CompoundTag writeToNBT() {
      CompoundTag nbt = new CompoundTag();
      nbt.putInt("x", this.posX);
      nbt.putInt("y", this.posY);
      nbt.putInt("z", this.posZ);
      nbt.putString("dim", this.dimension.location().toString());
      return nbt;
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.posX);
      buf.writeInt(this.posY);
      buf.writeInt(this.posZ);
      Utf8String.write(buf, this.dimension.location().toString(), 32767);
   }

   /**
    * Port: os scripts dos heropacks ainda falam no id numérico da 1.7.10 (0 = mundo normal, -1 = Nether, 1 = End).
    * Dimensões sem id antigo (as do próprio mod entram na Fase 6) dão 0.
    */
   public static int getLegacyId(ResourceKey<Level> dim) {
      if (dim == Level.NETHER) {
         return -1;
      } else if (dim == Level.END) {
         return 1;
      }
      return 0;
   }

   public static ResourceKey<Level> fromLegacyId(int id) {
      return switch (id) {
         case -1 -> Level.NETHER;
         case 1 -> Level.END;
         default -> Level.OVERWORLD;
      };
   }
}
