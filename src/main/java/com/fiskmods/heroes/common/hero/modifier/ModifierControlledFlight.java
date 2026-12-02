package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.BarrelRoll;
import com.fiskmods.heroes.common.interaction.key.KeyIndex;
import com.fiskmods.heroes.util.Phase;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * O voo controlado (Superman, Homem de Ferro, Caçador de Marte...): pular duas vezes liga o voo; correndo (sprint), o
 * herói dispara na direção do olhar (boost), com o giro (barrel roll) ao tocar duas vezes para o lado; senão, paira.
 * A física substitui o movimento do vanilla pelo Mixin no LivingEntity.travel (era o gancho moveEntityWithHeading).
 * STUB(port): as animações do mergulho (FLIGHT_DIVE e FLIGHT_DIVE_ROLL na pilha PLAYER_ANIMATION) entram com as
 * animações de evento; a gravidade própria dos mundos do mod (Lua, Reino Quântico) e do poder de gravidade (SHMapData).
 */
public class ModifierControlledFlight extends Modifier {
   private final ToggleInputJump toggle = new ToggleInputJump();
   private final ToggleInput toggleRollR = new ToggleInput(t -> t.strafe() < 0.0F);
   private final ToggleInput toggleRollL = new ToggleInput(t -> t.strafe() > 0.0F);

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         boolean flying = Vars.FLYING.get(entity);
         boolean canBoost = entry.get(PowerProperty.CAN_BOOST);
         BarrelRoll roll = BarrelRoll.get(entry);
         if (flying && (!canBoost || !entity.isSprinting()) || entity.getDeltaMovement().y >= 0.0) {
            entity.fallDistance = 0.0F;
         }

         if (entity.level().isClientSide && FiskHeroes.proxy.isClientPlayer(entity) && entity instanceof Player player) {
            this.toggle.tick(player, this.shouldDisable(entity), true, result -> {
               if (Vars.FLYING.set(entity, result = result & !flying).sync().success()
                  && entry.get(PowerProperty.DIVE_SPEED_RETENTION) > 0.0F
                  && !result
                  && canBoost
                  && entity.isSprinting()
                  && Vars.FLIGHT_DIVING.set(entity, true).sync().success()) {
                  // STUB(port): as animações FLIGHT_DIVE (8) e FLIGHT_DIVE_ROLL (18) na PLAYER_ANIMATION.
                  entry.broadcastSoundAtEntity(entity, SoundTrigger.DIVE);
               }
            });

            // Port: era o keyBindSprint do cliente; o proxy responde pelo índice.
            if (flying && canBoost && !FiskHeroes.proxy.isKeyDown(KeyIndex.SPRINT)) {
               entity.setSprinting(false);
            }

            float rollTimer = Vars.BARREL_ROLL_TIMER.get(entity);
            boolean enable = rollTimer == 0.0F && flying && canBoost && entity.isSprinting() && roll.duration != 0;
            this.toggleRollR.tick(enable, () -> this.roll(entity, rollTimer, -1.0F));
            this.toggleRollL.tick(enable, () -> this.roll(entity, rollTimer, 1.0F));
         }

         if (Vars.FLIGHT_DIVING.get(entity)) {
            float f = 1.0F + 0.0989F * entry.get(PowerProperty.DIVE_SPEED_RETENTION);
            Vec3 motion = entity.getDeltaMovement();
            entity.setDeltaMovement(motion.x * (double)f, motion.y, motion.z * (double)f);
            motion = entity.getDeltaMovement();
            double vel = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            SHHelper.doFlightCollision(entity, hero, entry, Vars.FLIGHT_DIVING, vel);
         }

         if (roll.duration != 0) {
            float f = Vars.BARREL_ROLL_TIMER.get(entity);
            float step = 1.0F / (float)roll.duration;
            if (f > 0.0F) {
               f = f < step ? 0.0F : f - step;
            } else if (f < 0.0F) {
               f = -f < step ? 0.0F : f + step;
            }

            Vars.BARREL_ROLL_TIMER.set(entity, f);
         } else {
            Vars.BARREL_ROLL_TIMER.set(entity, 0.0F);
         }

         SHHelper.incr(Vars.FLIGHT_TIMER, entity, 10.0F, flying);
         SHHelper.incr(Vars.FLIGHT_BOOST_TIMER, entity, 8.0F, flying && canBoost && entity.isSprinting());
      }
   }

   public void roll(LivingEntity entity, float roll, float amount) {
      float f = roll + amount;
      Vars.BARREL_ROLL_TIMER.set(entity, f).sync();
      Vars.BARREL_ROLL_TIMER.getPrevData().set(entity, f).sync();
   }

   public boolean shouldDisable(LivingEntity entity) {
      if (entity instanceof Player player && player.getAbilities().flying) {
         return true;
      }

      return entity.onGround() || entity.isShiftKeyDown() || entity.isPassenger();
   }

   /**
    * O movimento do voo, no lugar do LivingEntity.travel; devolve false para o vanilla seguir.
    * Port: o strafe e o forward são o x e o z do vetor do travel; o balanço dos membros é o calculateEntityAnimation
    * da 1.21, que faz a mesma conta do original (distância horizontal × 4, no máximo 1, aproximando 40% por tick).
    */
   public static boolean moveEntityWithHeading(LivingEntity entity, float strafe, float forward) {
      if (Vars.FLYING.get(entity)) {
         Hero hero = HeroTracker.get(entity);
         ModifierEntry e = hero != null ? hero.getEnabledModifier(entity, Modifier.CONTROLLED_FLIGHT) : null;
         if (entity.isSprinting() && PowerProperty.CAN_BOOST.getOr(e, true)) {
            handleBoost(entity, hero, e, strafe, forward);
         } else {
            handleHovering(entity, e, strafe, forward);
         }

         entity.calculateEntityAnimation(false);
         return true;
      } else {
         return false;
      }
   }

   public static void handleHovering(LivingEntity entity, ModifierEntry e, float strafe, float forward) {
      float g = getGravityFactor(entity);
      float f = PowerProperty.SPEED.getOr(e, 0.1F);
      float scale = Vars.SCALE.get(entity);
      if (entity.isSprinting() && !PowerProperty.CAN_BOOST.getOr(e, true)) {
         f = PowerProperty.BOOST_SPEED.getOr(e, f);
      }

      if (entity.isInWater() || entity.isInLava()) {
         f *= 0.7F;
      }

      f = (float)((double)f * Math.pow((double)scale, 0.25));
      Vec3 motion = entity.getDeltaMovement();
      double motionY = motion.y;
      if (forward != 0.0F) {
         float pitch = Mth.sin(-((float)Math.toRadians((double)entity.getXRot())));
         motionY += (double)(Math.abs(pitch) * pitch * forward * f) + 0.08 * (double)Math.min(g, 1.0F);
         motionY *= 0.95;
         forward *= 1.0F - Math.abs(pitch * pitch);
      } else {
         float f1 = Math.max(scale, 1.0F);
         if (motionY < (double)(-0.11F * f1)) {
            motionY += (double)(0.15F * f1);
         } else if (motionY > (double)(0.001F * f1)) {
            motionY -= (double)(0.001F * f1);
         } else {
            if (scale < 1.0F) {
               scale = (1.0F - scale) / 2.0F;
            }

            motionY = (double)(Mth.sin((float)entity.tickCount / 10.0F) * 0.025F * scale);
         }
      }

      entity.setDeltaMovement(motion.x, motionY, motion.z);
      entity.moveRelative(f, new Vec3((double)strafe, 0.0, (double)forward));
      entity.move(MoverType.SELF, entity.getDeltaMovement());
      motion = entity.getDeltaMovement();
      entity.setDeltaMovement(motion.x * 0.91, (motion.y - 0.08 * (double)g) * 0.98, motion.z * 0.91);
   }

   public static void handleBoost(LivingEntity entity, Hero hero, ModifierEntry e, float strafe, float forward) {
      Vec3 look = entity.getLookAngle();
      double speed = (double)PowerProperty.BOOST_SPEED.getOr(e, 0.2F).floatValue();
      double drag = 0.96;
      if (entity.isInWater() || entity.isInLava()) {
         drag = 0.9;
      }

      speed *= Math.pow((double)Vars.SCALE.get(entity).floatValue(), 0.25);
      Vec3 motion = entity.getDeltaMovement();
      if (motion.y > -5.0 * speed) {
         entity.fallDistance = 0.0F;
      }

      double motionX = motion.x * drag + look.x * speed;
      double motionY = motion.y * drag + look.y * speed;
      double motionZ = motion.z * drag + look.z * speed;
      double vel = Math.sqrt(motionX * motionX + motionZ * motionZ);
      float pitch = entity.getXRot() * 0.01745329F;
      float cosPitch = Mth.cos(pitch);
      float sinPitch = Mth.sin(pitch);
      if (cosPitch > 0.0F) {
         motionX += (look.x / (double)cosPitch * vel - motionX) * 0.1;
         motionZ += (look.z / (double)cosPitch * vel - motionZ) * 0.1;
      }

      if (sinPitch > 0.0F) {
         motionY += (look.y / (double)sinPitch * Math.abs(motionY) - motionY) * 0.1;
      }

      float rollTimer = Vars.BARREL_ROLL_TIMER.get(entity);
      if (rollTimer != 0.0F) {
         BarrelRoll roll = e != null ? BarrelRoll.get(e) : BarrelRoll.NULL;
         rollTimer = Mth.sin(rollTimer * (float)Math.PI);
         float f6 = 1.0F - roll.drag * Math.abs(rollTimer);
         motionX *= (double)f6;
         motionY *= (double)f6;
         motionZ *= (double)f6;
         float amt = roll.speed * rollTimer * (float)vel;
         float yaw = (float)(Math.atan2(motionZ, motionX) * 180.0 / Math.PI) - 90.0F;
         motionX += (double)(amt * Mth.cos(yaw * (float)Math.PI / 180.0F));
         motionZ += (double)(amt * Mth.sin(yaw * (float)Math.PI / 180.0F));
      }

      entity.setDeltaMovement(motionX, motionY, motionZ);
      entity.move(MoverType.SELF, entity.getDeltaMovement());
      motion = entity.getDeltaMovement();
      double accel = 0.08 - 0.08 * (double)getGravityFactor(entity); // era o ASMHooks.getEntityAcceleration
      entity.setDeltaMovement(motion.x * 0.99, (motion.y + accel) * 0.98, motion.z * 0.99);
      SHHelper.doFlightCollision(entity, hero, e, Vars.FLYING, vel);
   }

   /**
    * Era o WorldHelper.getGravityFactor × SHMapData.getGravity. Port: a gravidade da 1.21 é o atributo GRAVITY (0,08
    * normal), então o fator é a razão entre o atributo e 0,08; quem voa no criativo tem gravidade normal, como antes.
    */
   public static float getGravityFactor(LivingEntity entity) {
      if (entity instanceof Player player && player.getAbilities().flying) {
         return 1.0F;
      }

      return (float)(entity.getGravity() / 0.08);
   }
}
