package com.fiskmods.heroes.common.hero.speedster;

import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.pack.json.trail.ITrailAspect;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.client.render.hero.property.RenderPropTrail;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.TemperatureHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public class SpeedsterHelper {
   public static void updateEntity(LivingEntity entity, HeroIteration iter) {
      ModifierEntry e = null;
      StatusEffect v9 = StatusEffect.get(entity, StatEffect.VELOCITY_9);
      int maxSpeed = getMaxSpeedSetting(entity);
      if (iter != null) {
         e = iter.hero.getEnabledModifier(entity, Modifier.SUPER_SPEED);
      }

      if (Vars.SPEED.get(entity) < 1) {
         Vars.SPEED.set(entity, (byte)maxSpeed);
      }

      if (v9 != null && e == null) {
         Vars.SPEEDING.set(entity, true);
         if (Vars.SPEED.get(entity) < maxSpeed) {
            Vars.SPEED.set(entity, (byte)maxSpeed);
         }
      }

      if ((v9 != null || e != null) && Modifier.SUPER_SPEED.isActive(entity) && Vars.SPEED.get(entity) > maxSpeed) {
         Vars.SPEED.set(entity, (byte)Math.max(maxSpeed, 0));
      }

      SHHelper.incr(Vars.VEL9_CONVERT, entity, 10.0F, v9 != null);
      if (entity instanceof Player) {
         Player player = (Player)entity;
         updateTachyon(player, iter, e);
         updateTreadmill(player);
         // STUB(port): conquistas KMPH_1000 e MAX_SPEED (viram advancements na Fase 6).
      }

      // STUB(port): SpeedsterSoundHandler.update no cliente (sons de corrida, Fase 5).
   }

   public static void updateTachyon(Player player, HeroIteration iter, ModifierEntry e) {
      // STUB(port): o dispositivo de táquions (ItemTachyonDevice) e a carga nas peças do traje entram na Fase 6.
      // Sem dispositivo, o original caía sempre nestes dois ramos.
      if (!player.level().isClientSide) {
         Vars.TACHYON_DEVICE_ON.set(player, false).sync();
      }

      Vars.TACHYON_CHARGE.set(player, Float.valueOf(0.0F));
   }

   public static void updateTreadmill(Player player) {
      if (isOnTreadmill(player)) {
         if (Vars.TREADMILL_DECREASING.get(player)) {
            Vars.TREADMILL_LIMB_FACTOR.set(player, Float.valueOf(Vars.TREADMILL_LIMB_FACTOR.get(player) * 0.9F));
         } else {
            Vars.TREADMILL_LIMB_FACTOR.incr(player, Float.valueOf(0.05F));
         }

         Vars.TREADMILL_LIMB_FACTOR.clamp(player, Float.valueOf(0.0F), Float.valueOf(1.0F));
         Vars.TREADMILL_LIMB_PROGRESS.incr(player, Vars.TREADMILL_LIMB_FACTOR.get(player));
      }
   }

   public static int getSuitBaseSpeed(LivingEntity entity, Hero hero) {
      return Mth.floor((double)ArmorAttribute.BASE_SPEED_LEVELS.get(entity, hero, 0.0F));
   }

   public static List<SpeedsterHelper.SpeedBar> getSpeedSettingList(LivingEntity entity) {
      Hero hero = HeroTracker.get(entity);
      ModifierEntry e = hero != null ? hero.getEnabledModifier(entity, Modifier.SUPER_SPEED) : null;
      StatusEffect vel9 = StatusEffect.get(entity, StatEffect.VELOCITY_9);
      StatusEffect sickness = StatusEffect.get(entity, StatEffect.SPEED_SICKNESS);
      List<SpeedsterHelper.SpeedBar> list = new ArrayList<>();
      if (e != null) {
         int levels = getSuitBaseSpeed(entity, hero);

         for (int i = 0; i < levels; i++) {
            list.add(SpeedsterHelper.SpeedBar.SUIT);
         }

         if (e.get(PowerProperty.CAN_USE_TREADMILL) || vel9 != null) {
            int var9 = Vars.SPEED_EXPERIENCE_LEVEL.get(entity);

            for (int i = 0; i < var9; i++) {
               list.add(SpeedsterHelper.SpeedBar.NATURAL);
            }
         }
      }

      if (vel9 != null) {
         for (int i = 0; i < (vel9.amplifier + 1) * 3; i++) {
            list.add(SpeedsterHelper.SpeedBar.VELOCITY9);
         }
      }

      if (sickness != null && !list.isEmpty()) {
         for (int i = 0; i <= sickness.amplifier && !list.isEmpty(); i++) {
            list.remove(0);
         }
      }

      if (e != null) {
         if (hasTachyonDevice(entity)) {
            int i = Mth.floor((double)(4.0F * Vars.TACHYON_CHARGE.get(entity)));

            for (int j = 0; j < i; j++) {
               list.add(SpeedsterHelper.SpeedBar.TACHYON);
            }
         }

         if (getTachyonCharge(entity, hero) > 0.0F && (e == null || e.get(PowerProperty.CAN_USE_TACHYONS))) {
            float f = Math.min(getTachyonCharge(entity, hero) * 2.0F, 1.0F);
            int i = Mth.floor((double)(f * 3.0F + 1.0F));

            for (int j = 0; j < i; j++) {
               list.add(SpeedsterHelper.SpeedBar.TACHYON);
            }
         }
      }

      return list;
   }

   public static int getMaxSpeedSetting(LivingEntity entity) {
      return getSpeedSettingList(entity).size();
   }

   public static int getMaxSpeedSetting(LivingEntity entity, SpeedsterHelper.SpeedBar bar) {
      return getSpeedSettingList(entity).stream().filter(t -> t == bar).mapToInt(t -> 1).sum();
   }

   public static int getFilteredMaxSpeedSetting(LivingEntity entity, SpeedsterHelper.SpeedBar bar) {
      return getSpeedSettingList(entity).stream().filter(t -> t != bar).mapToInt(t -> 1).sum();
   }

   public static float getPlayerTopSpeed(LivingEntity entity) {
      float f = (float)(Vars.SPEED.get(entity) * 50) * Math.min(TemperatureHelper.getCurrentBodyTemperature(entity) / 36.0F, 1.0F);
      return Math.max(f, 20.0F);
   }

   /** Só do cliente (era @SideOnly(CLIENT)): o rastro do renderer do traje, ou o do Velocity 9. */
   public static JsonTrail getJsonTrail(LivingEntity entity) {
      HeroRenderer renderer = HeroRenderer.get(HeroTracker.iter(entity), entity);
      RenderPropTrail prop = renderer.getProp(RenderPropTrail.class, entity);
      if (prop == null) {
         prop = renderer.getAnyProp(RenderPropTrail.class);
      }

      if (prop != null) {
         JsonTrail trail = PropAccess.getTrail(prop);
         if (trail != null) {
            return trail;
         }
      }

      return SHResourceHandler.getV9Trail();
   }

   /** Só do cliente (era @SideOnly(CLIENT)). */
   public static ITrailAspect getTrailLightning(LivingEntity entity) {
      return getJsonTrail(entity).getTrailLightning();
   }

   public static boolean hasSuperSpeed(LivingEntity entity) {
      return (Modifier.SUPER_SPEED.test(entity) || StatusEffect.has(entity, StatEffect.VELOCITY_9)) && Modifier.SUPER_SPEED.isActive(entity);
   }

   public static boolean hasSuperSpeed(Entity entity) {
      return entity instanceof LivingEntity && hasSuperSpeed((LivingEntity)entity);
   }

   public static boolean areAllPlayersSlowMotion(Level world) {
      for (Player player : world.players()) {
         if (!player.isAlive() || !Vars.SLOW_MOTION.get(player)) {
            return false;
         }
      }

      return true;
   }

   public static Object getTreadmill(Player player) {
      // STUB(port): a esteira (TileEntityTreadmill) entra na Fase 6.
      return null;
   }

   public static boolean isOnTreadmill(Player player) {
      return getTreadmill(player) != null;
   }

   public static byte locateEquippedTachyonDevice(Player player) {
      // STUB(port): o dispositivo de táquions entra na Fase 6.
      return -1;
   }

   public static float getTachyonCharge(LivingEntity entity, Hero hero) {
      // STUB(port): a carga de táquions nas peças do traje (era a tag TachyonCharge) entra na Fase 6.
      return 0.0F;
   }

   public static float getTachyonCharge(LivingEntity entity, HeroIteration iter) {
      return iter != null ? getTachyonCharge(entity, iter.hero) : 0.0F;
   }

   public static ItemStack getEquippedTachyonDevice(Player player) {
      return FiskServerUtils.getStackInSlot(player, Vars.EQUIPPED_TACHYON_DEVICE_SLOT.get(player));
   }

   public static boolean hasTachyonDevice(LivingEntity entity) {
      // STUB(port): sem o item de táquions, só o slot equipado conta (o original também excluía o item na mão).
      return Vars.EQUIPPED_TACHYON_DEVICE_SLOT.get(entity) >= 0;
   }

   public static enum SpeedBar {
      SUIT(-1),
      NATURAL(8434176),
      TACHYON(11678515),
      VELOCITY9(3355520);

      private final Vec3 color;

      private SpeedBar(int hex) {
         float r = (float)(hex >> 16 & 0xFF) / 255.0F;
         float g = (float)(hex >> 8 & 0xFF) / 255.0F;
         float b = (float)(hex & 0xFF) / 255.0F;
         this.color = new Vec3((double)r, (double)g, (double)b);
      }

      public Vec3 getColor(LivingEntity entity) {
         // STUB(port): a barra do traje usava a cor do raio do rastro (Fase 5); por enquanto branca.
         return this == SUIT ? new Vec3(1.0, 1.0, 1.0) : this.color;
      }
   }
}
