package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.Gliding;
import com.fiskmods.heroes.common.interaction.key.KeyIndex;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.util.Phase;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * O planar (Batman, Homem-Aranha com as asas de teia, Falcão...): no ar, caindo, pular liga o planar (ou pular duas
 * vezes, em qualquer momento); o herói desce devagar e ganha velocidade inclinando o olhar. Com "isPowered" (asas com
 * propulsão), correndo ele acelera na direção do olhar; com "isControlled", parado no ar ele paira e segurando o pulo
 * ele sobe (jetpack). A física substitui o movimento do vanilla pelo Mixin no LivingEntity.travel, como o voo.
 * STUB(port): o Reino Quântico (ModDimensions.QUANTUM_REALM_ID) desliga o planar no original; entra com a dimensão.
 */
public class ModifierGliding extends Modifier {
   private boolean prevJumping;
   private int flyToggleTimer;

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean controlled = entry.get(PowerProperty.IS_CONTROLLED);
         boolean gliding = Vars.GLIDING.get(entity);
         if (enabled) {
            if (controlled) {
               Vec3 motion = entity.getDeltaMovement();
               if (Vars.JETPACKING.get(entity)) {
                  entity.setDeltaMovement(motion.x, motion.y + (motion.y < 0.0 ? 0.16F : 0.1F), motion.z);
                  entity.fallDistance = 0.0F;
               } else if (gliding && !Vars.GLIDE_FLYING.get(entity)) {
                  float scale = Vars.SCALE.get(entity);
                  float f = Math.max(scale, 1.0F);
                  double motionY = motion.y;
                  if (motionY < (double)(-0.11F * f)) {
                     motionY += (double)(0.11F * f);
                  } else if (motionY > (double)(0.001F * f)) {
                     motionY -= (double)(0.001F * f);
                  } else {
                     if (scale < 1.0F) {
                        scale = (1.0F - scale) / 2.0F;
                     }

                     motionY = (double)(Mth.sin((float)entity.tickCount / 10.0F) * 0.025F * scale);
                  }

                  entity.setDeltaMovement(motion.x, motionY, motion.z);
                  entity.fallDistance = 0.0F;
               }
            }

            if (entity.level().isClientSide && FiskHeroes.proxy.isClientPlayer(entity)) {
               boolean flag = this.shouldDisable(entity, entry.get(PowerProperty.IS_POWERED));
               boolean jump = FiskHeroes.proxy.getMovementInput().jump();
               if (this.flyToggleTimer > 0) {
                  this.flyToggleTimer--;
               }

               if (flag) {
                  Vars.GLIDING.set(entity, false).sync();
               } else if (jump && !this.prevJumping) {
                  if (this.flyToggleTimer > 0
                     || !gliding && (entity.getDeltaMovement().y < 0.0 || entity.isInWater()) && entry.get(PowerProperty.CAN_JUMP_ACTIVATE)) {
                     Vars.GLIDING.set(entity, !gliding).sync();
                  }

                  if (this.flyToggleTimer == 0) {
                     this.flyToggleTimer = 7;
                  }
               }

               this.prevJumping = jump;
               if (controlled) {
                  // Port: o moveForward virou o zza da 1.21 (o forward da entrada, de -1 a 1 no jogador).
                  boolean glideFlying = !flag && gliding && entity.zza > 0.0F;
                  Vars.GLIDE_FLYING.set(entity, glideFlying).sync();
                  Vars.JETPACKING.set(entity, gliding && !glideFlying && this.prevJumping).sync();
               }

               // Port: era o keyBindSprint do cliente; o proxy responde pelo índice.
               if (controlled && gliding && !FiskHeroes.proxy.isKeyDown(KeyIndex.SPRINT)) {
                  entity.setSprinting(false);
               } else if (gliding && entry.get(PowerProperty.IS_POWERED)) {
                  entity.setSprinting(entity.zza > 0.0F);
               }
            }
         }

         boolean flag = !controlled || Vars.GLIDE_FLYING.get(entity);
         SHHelper.incr(Vars.JETPACKING_TIMER, entity, 2.0F, gliding && (!flag || entity.isSprinting()));
         SHHelper.incr(Vars.WING_ANIMATION_TIMER, entity, 6.0F, gliding);
         SHHelper.incr(Vars.GLIDING_TIMER, entity, 10.0F, 6.0F, controlled ? flag : gliding);
      }
   }

   public boolean shouldDisable(LivingEntity entity, boolean powered) {
      if (entity instanceof Player player && player.getAbilities().flying) {
         return true;
      }

      // STUB(port): || no Reino Quântico (ModDimensions.QUANTUM_REALM_ID).
      return entity.onGround() || entity.isShiftKeyDown() || entity.isPassenger() || !powered && entity.isInWater();
   }

   /**
    * O movimento do planar, no lugar do LivingEntity.travel; devolve false para o vanilla seguir (e para o voo
    * controlado ser tentado depois, como no ASMHooks original).
    * Port: o handleLavaMovement virou o isInLava; o balanço dos membros é o calculateEntityAnimation(false) da 1.21, que
    * faz a mesma conta do original. A gravidade base (0,08) é a do original: o planar não seguia o getGravityFactor.
    */
   public static boolean moveEntityWithHeading(LivingEntity entity, float strafe, float forward) {
      // STUB(port): && fora do Reino Quântico.
      if (!entity.isInLava() && Vars.GLIDING.get(entity)) {
         HeroIteration iter = HeroTracker.iter(entity);
         boolean flight = SHPredicates.GLIDING_FLIGHT2.test(entity, iter);
         if (flight && !Vars.GLIDE_FLYING.get(entity)) {
            return false;
         } else {
            ModifierEntry e = iter != null ? iter.hero.getEnabledModifier(entity, Modifier.GLIDING) : null;
            boolean powered = e != null && e.get(PowerProperty.IS_POWERED);
            Vec3 motion = entity.getDeltaMovement();
            double motionX = motion.x;
            double motionY = motion.y;
            double motionZ = motion.z;
            double prevMY = motionY;
            float speed = 1.0F;
            float lift = 1.0F;
            float gravity = 1.0F;
            float stall = 0.0F;
            if (e != null) {
               Gliding g = e.get(PowerProperty.GLIDING);
               speed = g.getSpeed();
               lift = g.getLift();
               gravity = g.getGravity();
               stall = g.getStall();
            }

            Vec3 look = entity.getLookAngle();
            float pitch = entity.getXRot() * 0.01745329F;
            float cosPitch = Mth.cos(pitch);
            if (powered && entity.isSprinting()) {
               double d = 0.98;
               double d1 = (double)e.get(PowerProperty.BOOST_SPEED).floatValue();
               if (pitch < 0.0F) {
                  d1 += (double)(1.0F - cosPitch) * 0.1;
               }

               motionX = motionX * d + look.x * d1;
               motionY = motionY * d + look.y * d1;
               motionZ = motionZ * d + look.z * d1;
            }

            double vel = Math.sqrt(motionX * motionX + motionZ * motionZ);
            if (stall > 0.0F) {
               double v0 = Math.min(vel / 2.0, 1.0);
               lift = (float)((double)lift * (1.0 - (1.0 - v0) * (double)stall));
               gravity = (float)((double)gravity * ((double)stall * (1.0 - v0) + 1.0));
            }

            if (prevMY > -0.5 * (double)gravity) {
               entity.fallDistance = 0.0F;
            }

            motionY -= 0.08 - (double)(cosPitch * cosPitch) * (0.08 - 0.02 * (double)gravity);
            if (cosPitch > 0.0F) {
               if (motionY < 0.0) {
                  double d = motionY * -0.1 * (double)cosPitch;
                  motionY += d * (double)cosPitch;
                  motionX += look.x * d;
                  motionZ += look.z * d;
               }

               if (pitch < 0.0F) {
                  double d = vel * (double)Mth.sin(pitch) * 0.04 * (double)lift;
                  motionY -= d * 3.2;
                  motionX += look.x * d / (double)cosPitch * (double)speed;
                  motionZ += look.z * d / (double)cosPitch * (double)speed;
               }

               motionX += (look.x / (double)cosPitch * vel - motionX) * 0.1 * (double)speed;
               motionZ += (look.z / (double)cosPitch * vel - motionZ) * 0.1 * (double)speed;
            }

            entity.setDeltaMovement(motionX * 0.99, motionY * 0.98, motionZ * 0.99);
            entity.move(MoverType.SELF, entity.getDeltaMovement());
            if (iter != null) {
               SHHelper.doFlightCollision(entity, iter.hero, e, Vars.GLIDING, vel);
            }

            entity.calculateEntityAnimation(false);
            return true;
         }
      } else {
         return false;
      }
   }
}
