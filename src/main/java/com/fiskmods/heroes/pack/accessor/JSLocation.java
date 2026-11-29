package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

@Accessor
public class JSLocation {
   public static final JSLocation NULL = new JSLocation.Null();
   private final Level world;
   // Port: o BiomeGenBase virou Holder<Biome>.
   private final Holder<Biome> biome;
   private final int x;
   private final int y;
   private final int z;

   private JSLocation(Level worldObj, Holder<Biome> biomeGen, int xCoord, int yCoord, int zCoord) {
      this.world = worldObj;
      this.biome = biomeGen;
      this.x = xCoord;
      this.y = yCoord;
      this.z = zCoord;
   }

   public static JSLocation wrap(Level world, int x, int y, int z) {
      return world != null ? new JSLocation(world, world.getBiome(new BlockPos(x, y, z)), x, y, z) : NULL;
   }

   @Accessor.Desc("Gets the name of the biome in this location.")
   public String biome() {
      // Port: os nomes da 1.7.10 ("Plains", "Desert") viraram ids ("minecraft:plains").
      return this.biome.unwrapKey().map(k -> k.location().toString()).orElse("null");
   }

   @Accessor.Desc("Checks if it can snow in the biome in this location.")
   public boolean canSnow() {
      return this.biome.value().getPrecipitationAt(new BlockPos(this.x, this.y, this.z)) == Biome.Precipitation.SNOW;
   }

   @Accessor.Desc("Checks if it can rain in the biome in this location.")
   public boolean canRain() {
      // Port: no original era getEnableSnow() && canSpawnLightningBolt(), que na 1.7.10 nunca dava true (raio só sem
      // neve). Mantido igual: neve e chuva no mesmo lugar ao mesmo tempo.
      BlockPos pos = new BlockPos(this.x, this.y, this.z);
      return this.canSnow() && this.biome.value().getPrecipitationAt(pos) == Biome.Precipitation.RAIN;
   }

   @Accessor.Desc("Checks if the rainfall of the biome in this location is extremely high.")
   public boolean isHighHumidity() {
      return this.biome.value().getModifiedClimateSettings().downfall() > 0.85F; // era rainfall > 0.85 na 1.7.10
   }

   @Accessor.Desc("Gets the temperature of the biome in this location, as represented by a (seemingly) arbitrary number. Higher number means higher temperature, but it doesn't correspond to any specific unit of measurement.")
   public float getTemperature() {
      // Port: a temperatura por posição (com altitude) é privada na 1.21; fica a temperatura base do bioma.
      return this.biome.value().getBaseTemperature();
   }

   @Accessor.Desc("Gets the rainfall of the biome in this location, as represented by a (seemingly) arbitrary number. Higher number means higher rainfall, but it doesn't correspond to any specific unit of measurement.")
   public float getRainfall() {
      return this.biome.value().getModifiedClimateSettings().downfall();
   }

   @Accessor.Desc("Gets the id of the structure which exists in this location, if any. If none exists, \"null\" is returned.")
   public String getStructure() {
      // STUB(port): as estruturas do mod (SHMapData/StructureType) entram na Fase 6.
      return "null";
   }

   private static class Null extends JSLocation {
      public Null() {
         super(null, null, 0, 0, 0);
      }

      @Override
      public String biome() {
         return "null";
      }

      @Override
      public boolean canSnow() {
         return false;
      }

      @Override
      public boolean canRain() {
         return false;
      }

      @Override
      public boolean isHighHumidity() {
         return false;
      }

      @Override
      public float getTemperature() {
         return 0.0F;
      }

      @Override
      public float getRainfall() {
         return 0.0F;
      }

      @Override
      public String getStructure() {
         return "null";
      }
   }
}
