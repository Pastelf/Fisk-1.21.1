package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.damage.type.DamageType;
import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.network.MessageSetTemperature;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;

public class TemperatureHelper {
   public static final float DEFAULT_BODY_TEMPERATURE = 36.0F;

   public static float getCurrentBiomeTemperature(LivingEntity entity) {
      return getCurrentBiomeTemperature(
         entity.level(),
         Mth.floor(entity.getX()),
         Mth.floor(entity.getBoundingBox().minY),
         Mth.floor(entity.getZ())
      );
   }

   public static float getCurrentBiomeTemperature(Level world, int x, int y, int z) {
      // Port: a temperatura por posição (com altitude) é privada na 1.21; fica a temperatura base do bioma.
      float f = world.getBiome(new BlockPos(x, y, z)).value().getBaseTemperature();
      return f * 70.0F / 2.0F - 10.0F;
   }

   public static float getCurrentBodyTemperature(LivingEntity entity) {
      return getTemperature(entity);
   }
   // STUB(port): getTemperatureForGui (só o HUD do cliente usa; volta com o HUD na Fase 5).

   public static void updateTemperature(LivingEntity entity) {
      float temp = getCurrentBodyTemperature(entity);
      float newTemp = temp;
      if (temp > 36.0F) {
         newTemp = temp - 0.01F;
      } else if (temp < 36.0F) {
         newTemp = temp + 0.01F;
      }

      if (newTemp < 0.0F) {
         newTemp = 0.0F;
      }

      newTemp = (float)Math.round(newTemp * 100.0F) / 100.0F;
      setTemperatureWithoutNotify(entity, newTemp);
   }

   public static boolean shouldFreeze(LivingEntity entity) {
      return getCurrentBodyTemperature(entity) < 36.0F;
   }

   public static void setTemperatureWithoutNotify(LivingEntity entity, float temperature) {
      float prevTemperature = SHEntityData.getData(entity).temperature;
      Hero hero = HeroTracker.get(entity);
      ModifierEntry e;
      if (hero != null
         && (e = hero.getEnabledModifier(entity, Modifier.DAMAGE_RESISTANCE, PowerProperty.DAMAGE_TYPE.isValue(DamageType.COLD))) != null
         && temperature < prevTemperature) {
         temperature = prevTemperature - (prevTemperature - temperature) * (1.0F - e.get(PowerProperty.FACTOR));
      }

      SHEntityData.getData(entity).temperature = temperature;
   }

   public static void setTemperature(LivingEntity entity, float temperature) {
      if (getTemperature(entity) != temperature) {
         if (!entity.level().isClientSide) {
            SHNetworkManager.sendToDimension(new MessageSetTemperature(entity, temperature), entity.level());
         }

         setTemperatureWithoutNotify(entity, temperature);
      }
   }

   public static float getTemperature(LivingEntity entity) {
      return SHEntityData.getData(entity).temperature;
   }
}
